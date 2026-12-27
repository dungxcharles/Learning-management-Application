import test from 'node:test'
import assert from 'node:assert/strict'
import { execFileSync } from 'node:child_process'
import { fileURLToPath } from 'node:url'
import {
  createSaveAndPublishCoordinator,
  gmt7DateTimeParts,
  resolveAssignmentDeadline,
} from '../src/components/class/assignmentSavePublish.js'

const moduleUrl = new URL('../src/components/class/assignmentSavePublish.js', import.meta.url).href
const testDir = fileURLToPath(new URL('.', import.meta.url))

test('Save & Publish creates draft once, transitions to edit on Publish failure, and retries via saveDraft without duplicating', async () => {
  const coordinator = createSaveAndPublishCoordinator()
  let createCalls = 0
  let saveCalls = 0
  let publishCalls = 0
  let uiDraft = null

  const createDraft = async (classId, payload) => {
    createCalls += 1
    return { id: 42, classId, status: 'DRAFT', ...payload }
  }
  const saveDraft = async (id, payload) => {
    saveCalls += 1
    assert.equal(id, 42)
    return { id, status: 'DRAFT', ...payload }
  }
  const publishDraft = async (id) => {
    publishCalls += 1
    assert.equal(id, 42)
    if (publishCalls === 1) {
      throw Object.assign(new Error('Validation error'), {
        status: 400,
        fieldErrors: { deadline: 'Deadline is required' },
      })
    }
    return { id, status: 'PUBLISHED', deadline: '2027-01-10T10:00:00.000000Z' }
  }

  // Attempt 1: missing deadline -> creates draft 42, publish fails, form switches to editing draft 42
  const first = await coordinator.run({
    currentDraft: uiDraft,
    classId: 1,
    payload: { title: 'Essay 1', instructions: 'Write essay', deadline: null },
    createDraft,
    saveDraft,
    publishDraft,
    onDraftPersisted: (saved) => { uiDraft = saved },
  })
  assert.equal(first.status, 'publish_failed')
  assert.equal(first.draft.id, 42)
  assert.equal(uiDraft.id, 42)
  assert.equal(createCalls, 1)
  assert.equal(saveCalls, 0)
  assert.equal(publishCalls, 1)

  // Attempt 2: add valid deadline -> MUST call saveDraft(42) + publishDraft(42), NEVER createDraft again
  const second = await coordinator.run({
    currentDraft: uiDraft,
    classId: 1,
    payload: { title: 'Essay 1', instructions: 'Write essay', deadline: '2027-01-10T10:00:00.000Z' },
    createDraft,
    saveDraft,
    publishDraft,
    onDraftPersisted: (saved) => { uiDraft = saved },
  })
  assert.equal(second.status, 'published')
  assert.equal(second.published.id, 42)
  assert.equal(createCalls, 1)
  assert.equal(saveCalls, 1)
  assert.equal(publishCalls, 2)
})

test('Save & Publish coordinator blocks concurrent double-submit clicks', async () => {
  const coordinator = createSaveAndPublishCoordinator()
  let createCalls = 0
  let releaseCreate

  const createDraft = () => {
    createCalls += 1
    return new Promise((resolve) => {
      releaseCreate = () => resolve({ id: 77, status: 'DRAFT' })
    })
  }
  const publishDraft = async (id) => ({ id, status: 'PUBLISHED' })

  const p1 = coordinator.run({
    currentDraft: null,
    classId: 1,
    payload: { title: 'Lab 2', instructions: 'Complete lab', deadline: '2027-02-01T10:00:00Z' },
    createDraft,
    saveDraft: async () => { throw new Error('should not saveDraft') },
    publishDraft,
  })
  const p2 = coordinator.run({
    currentDraft: null,
    classId: 1,
    payload: { title: 'Lab 2', instructions: 'Complete lab', deadline: '2027-02-01T10:00:00Z' },
    createDraft,
    saveDraft: async () => { throw new Error('should not saveDraft') },
    publishDraft,
  })

  assert.equal(coordinator.isInFlight(), true)
  const r2 = await p2
  assert.equal(r2.status, 'ignored_in_flight')

  releaseCreate()
  const r1 = await p1
  assert.equal(r1.status, 'published')
  assert.equal(createCalls, 1)
  assert.equal(coordinator.isInFlight(), false)
})

test('resolveAssignmentDeadline preserves UTC microseconds when unchanged and rejects incomplete date/time', () => {
  const original = '2027-01-15T16:30:45.123456Z' // 23:30 GMT+7
  const parts = gmt7DateTimeParts(original)
  assert.deepEqual(parts, { date: '2027-01-15', time: '23:30' })

  const kept = resolveAssignmentDeadline({
    deadlineDate: parts.date,
    deadlineTime: parts.time,
    originalDeadline: original,
    deadlineTouched: true,
  })
  assert.deepEqual(kept, { error: null, deadline: original })

  const incomplete = resolveAssignmentDeadline({ deadlineDate: '2027-01-15', deadlineTime: '' })
  assert.equal(incomplete.error, 'deadlineIncomplete')

  const updated = resolveAssignmentDeadline({
    deadlineDate: '2027-01-16',
    deadlineTime: '00:15',
    originalDeadline: original,
    deadlineTouched: true,
  })
  assert.deepEqual(updated, { error: null, deadline: '2027-01-15T17:15:00.000Z' })
})

test('Assignment GMT+7 deadline conversion is identical across UTC, Asia/Ho_Chi_Minh, and America/Los_Angeles', () => {
  const iso = '2026-12-27T17:30:45.654321Z'
  for (const tz of ['UTC', 'Asia/Ho_Chi_Minh', 'America/Los_Angeles']) {
    const out = execFileSync(
      process.execPath,
      [
        '--input-type=module',
        '-e',
        `import { gmt7DateTimeParts, resolveAssignmentDeadline } from ${JSON.stringify(moduleUrl)};
         const p = gmt7DateTimeParts(${JSON.stringify(iso)});
         const r = resolveAssignmentDeadline({ deadlineDate: p.date, deadlineTime: p.time, originalDeadline: ${JSON.stringify(iso)}, deadlineTouched: false });
         console.log(JSON.stringify({ p, r }));`,
      ],
      { cwd: testDir, env: { ...process.env, TZ: tz }, encoding: 'utf8' },
    ).trim()
    assert.deepEqual(JSON.parse(out), {
      p: { date: '2026-12-28', time: '00:30' },
      r: { error: null, deadline: iso },
    })
  }
})
