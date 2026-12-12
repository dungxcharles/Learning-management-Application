import test from 'node:test'
import assert from 'node:assert/strict'
import { collectClassStream, projectStreamSource, sortStreamEvents } from '../src/services/streamData.js'

const createdAt = '2026-12-09T08:00:00.000001Z'
const publishedAt = '2026-12-11T08:00:00.123456Z'
const row = (id = 1, classId = 10, extra = {}) => ({ id, classId, title: `Item ${id}`, status: 'PUBLISHED', createdAt, publishedAt, deadline: '2026-12-30T08:00:00Z', ...extra })
const sourceRows = (source, classId = 10) => [row(1, classId, source === 'documents' ? { createdAt: publishedAt, originalFileName: 'actual.pdf' } : {})]

test('STREAM-01: real resources keep distinct kind identities and exact read-only targets', async () => {
  const result = await collectClassStream(10, async (source) => sourceRows(source))
  assert.equal(result.events.length, 3)
  assert.equal(new Set(result.events.map((x) => x.key)).size, 3)
  assert.deepEqual(result.events.map((x) => x.targetPath), ['/classes/10/documents?documentId=1', '/classes/10/quizzes?quizId=1', '/classes/10/assignments?assignmentId=1'])
  assert.deepEqual(result.events[0].target, { kind: 'DOCUMENT', classId: 10, resourceId: 1 })
  assert.equal(result.events[0].fileName, 'actual.pdf')
  assert.equal('isCorrect' in result.events[1], false)
})

test('STREAM-01: owner Draft rows are not Stream posts; Student eligibility is not broadened', () => {
  const allowed = [row(2), row(3, 10, { status: 'DRAFT' })]
  assert.deepEqual(projectStreamSource('quizzes', allowed, 10).map((x) => x.id), [2])
  assert.deepEqual(projectStreamSource('assignments', allowed, 10).map((x) => x.id), [2])
})

test('STREAM-02/04: Publish wins over Draft creation; legacy Created never uses Deadline', () => {
  const events = projectStreamSource('quizzes', [row(1), row(2, 10, { publishedAt: null })], 10)
  assert.deepEqual(events.map((x) => [x.timeLabel, x.occurredAt]), [['Published', publishedAt], ['Created', createdAt]])
  assert.equal(projectStreamSource('documents', [row()], 10)[0].timeLabel, 'Posted')
})

test('STREAM-04: equal timestamps use Document, Quiz, Assignment then descending resource ID', () => {
  const events = ['assignments', 'quizzes', 'documents'].flatMap((kind) => projectStreamSource(kind, [row(1, 10, { createdAt: publishedAt }), row(2, 10, { createdAt: publishedAt })], 10))
  assert.deepEqual(sortStreamEvents(events).map((x) => x.key), ['DOCUMENT:2', 'DOCUMENT:1', 'QUIZ:2', 'QUIZ:1', 'ASSIGNMENT:2', 'ASSIGNMENT:1'])
  assert.equal(events[0].key, 'ASSIGNMENT:1')
})

test('STREAM-02: a one-microsecond newer Assignment precedes an older Document', () => {
  const oldDoc = projectStreamSource('documents', [row(1, 10, { createdAt: '2026-12-11T08:00:00.123455Z' })], 10)
  const newerAssignment = projectStreamSource('assignments', [row()], 10)
  assert.deepEqual(sortStreamEvents([...oldDoc, ...newerAssignment]).map((x) => x.kind), ['ASSIGNMENT', 'DOCUMENT'])
})

test('STREAM-01: fresh load requests exactly three sources; real empty is successful empty', async () => {
  const calls = []
  const result = await collectClassStream(10, async (source) => { calls.push(source); return [] })
  assert.deepEqual(calls, ['documents', 'quizzes', 'assignments'])
  assert.deepEqual(result.failures, [])
  assert.deepEqual(result.events, [])
})

test('STREAM-03: partial failure is explicit and Retry fetches only its failed source', async () => {
  const calls = []
  const fetch = async (source) => { calls.push(source); if (source === 'quizzes' && calls.filter((x) => x === source).length === 1) throw { status: 503 }; return sourceRows(source) }
  const first = await collectClassStream(10, fetch)
  assert.deepEqual(first.failures, ['quizzes'])
  assert.equal(first.events.length, 2)
  const second = await collectClassStream(10, fetch, { previous: first })
  assert.deepEqual(calls, ['documents', 'quizzes', 'assignments', 'quizzes'])
  assert.deepEqual(second.failures, [])
  assert.equal(second.events.length, 3)
  assert.equal(new Set(second.events.map((x) => x.key)).size, 3)
})

test('STREAM-03: permission or missing-class errors discard the entire class result', async () => {
  for (const status of [401, 403, 404]) {
    await assert.rejects(collectClassStream(10, async (source) => { if (source === 'quizzes') throw { status }; return sourceRows(source) }), (error) => error.status === status)
  }
})

test('STREAM-03: changing class cannot reuse successful sources from the previous class', async () => {
  const first = await collectClassStream(10, async (source) => sourceRows(source))
  const calls = []
  const next = await collectClassStream(20, async (source) => { calls.push(source); return sourceRows(source, 20) }, { previous: first })
  assert.equal(calls.length, 3)
  assert.ok(next.events.every((event) => event.classId === 20 && event.targetPath.startsWith('/classes/20/')))
})

test('STREAM-03: aborted delayed responses are rejected rather than becoming visible', async () => {
  const controller = new AbortController()
  let release
  const held = new Promise((resolve) => { release = resolve })
  const pending = collectClassStream(10, async (source) => { await held; return sourceRows(source) }, { signal: controller.signal })
  controller.abort(); release()
  await assert.rejects(pending, { name: 'AbortError' })
})

test('STREAM-03: wrong-class payload is a failed source, never leaked or presented as a complete list', async () => {
  const result = await collectClassStream(10, async (source) => sourceRows(source, source === 'documents' ? 20 : 10))
  assert.deepEqual(result.failures, ['documents'])
  assert.equal(result.events.length, 2)
  assert.ok(result.events.every((x) => x.classId === 10))
})

test('STREAM-04: malformed metadata or publication status is an error rather than false Empty', async () => {
  const result = await collectClassStream(10, async (source) => source === 'documents' ? [row(1, 10, { createdAt: 'bad time' })] : [row(1, 10, { status: 'UNKNOWN' })])
  assert.deepEqual(result.failures, ['documents', 'quizzes', 'assignments'])
  assert.deepEqual(result.events, [])
})
