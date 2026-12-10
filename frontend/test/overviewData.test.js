import test from 'node:test'
import assert from 'node:assert/strict'
import { collectResources, compareResources, resourceTarget, statusLabel, resourceScore, mergeResourceBatches } from '../src/services/overviewData.js'

test('global order: deadline first, null last, class ascending and resource descending', () => {
  const rows = [{ id: 1, classId: 1, deadline: null }, { id: 2, classId: 2, deadline: '2027-01-01' }, { id: 3, classId: 1, deadline: '2027-01-01' }, { id: 4, classId: 1, deadline: '2027-01-01' }]
  assert.deepEqual(rows.sort(compareResources).map((r) => r.id), [4, 3, 2, 1])
})
test('status and exact link preserve server state without client eligibility calculations', () => {
  assert.equal(statusLabel({ studentStatus: 'IN_PROGRESS' }, 'STUDENT'), 'In Progress')
  assert.equal(statusLabel({ status: 'DRAFT' }, 'TEACHER'), 'Draft')
  assert.equal(statusLabel({ studentStatus: null }, 'STUDENT'), 'Not required')
  assert.equal(resourceTarget('quizzes', { id: 42, classId: 8 }), '/classes/8/quizzes?quizId=42')
  assert.throws(() => resourceTarget('quizzes', { id: '../42', classId: 8 }))
})
test('fan-out limits concurrency to four and keeps failures distinct from empty results', async () => {
  let active = 0, peak = 0, count = 0
  const classes = Array.from({ length: 9 }, (_, n) => ({ id: n + 1, name: `Class ${n + 1}` }))
  const result = await collectResources(classes, async (id) => {
    count++; active++; peak = Math.max(peak, active)
    await new Promise((resolve) => setTimeout(resolve, 2))
    active--
    if (id === 3) throw new Error('network')
    return id === 2 ? [] : [{ id: 1, classId: id, score: 0, studentStatus: 'SUBMITTED' }]
  })
  assert.equal(count, 9); assert.equal(peak, 4)
  assert.equal(result[2].error.message, 'network')
  assert.deepEqual(result[1].items, [])
  assert.equal(result[0].items[0].score, 0)
  assert.equal(result[0].items[0].className, 'Class 1')
})
test('zero classes performs zero resource calls; aborted work starts no more requests', async () => {
  let count = 0
  assert.deepEqual(await collectResources([], () => { count++ }), [])
  const controller = new AbortController(); controller.abort()
  assert.deepEqual(await collectResources([{ id: 1 }], () => { count++ }, controller.signal), [])
  assert.equal(count, 0)
})

test('assignment score uses only own submission and keeps zero distinct from ungraded or absent', () => {
  assert.equal(resourceScore('assignments', { ownSubmission: { score: 0 } }), 0)
  assert.equal(resourceScore('assignments', { ownSubmission: { score: 8 } }), 8)
  assert.equal(resourceScore('assignments', { ownSubmission: { score: null }, score: 9 }), null)
  assert.equal(resourceScore('assignments', {}), null)
  assert.equal(resourceScore('quizzes', { score: 0 }), 0)
  assert.equal(resourceTarget('assignments', { classId: 3, id: 7 }), '/classes/3/assignments?assignmentId=7')
})

test('retry replaces failed classes only, preserving successful rows without duplicate batches', () => {
  const successful = { classId: 2, items: [{ id: 9, classId: 2, ownSubmission: { score: 0 } }] }
  const previous = [{ classId: 1, error: new Error('network') }, successful]
  const merged = mergeResourceBatches(previous, [{ classId: 1, items: [{ id: 3, classId: 1 }] }], [{ id: 1 }])
  assert.equal(merged.length, 2)
  assert.equal(merged[0], successful)
  assert.equal(merged[0].items[0].ownSubmission.score, 0)
  assert.deepEqual(merged.map((batch) => batch.classId).sort(), [1, 2])
})

test('a malformed or mismatched class payload stays an explicit failure instead of an empty or rewritten list', async () => {
  const result = await collectResources([{ id: 1, name: 'Authorized class' }], async () => [{ id: 9, classId: 2 }])
  assert.equal(result[0].className, 'Authorized class')
  assert.equal(result[0].error.message, 'Invalid class resource response')
  assert.equal(result[0].items, undefined)
})
