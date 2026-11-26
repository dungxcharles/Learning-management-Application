import test from 'node:test'
import assert from 'node:assert/strict'
import {
  buildSubmitSnapshot,
  countUnansweredQuestions,
  executeManualSubmit,
} from '../src/components/class/quizSubmitSnapshot.js'
import { createPerQuestionAutosaveQueue } from '../src/components/class/quizAutosaveQueue.js'
import {
  clearAttemptDraft,
  readAttemptDraft,
  reconcileRecoveredAnswers,
  writePendingAnswer,
} from '../src/components/class/quizDraftStorage.js'

function createMemoryStorage() {
  const store = new Map()
  return {
    getItem: (k) => (store.has(k) ? store.get(k) : null),
    setItem: (k, v) => store.set(k, String(v)),
    removeItem: (k) => store.delete(k),
    size: () => store.size,
  }
}

test('QZ-08.05: countUnansweredQuestions counts missing/null answers accurately against attempt questions', () => {
  const questions = [{ id: 101 }, { id: 102 }, { id: 103 }]
  assert.equal(countUnansweredQuestions(questions, {}), 3)
  assert.equal(countUnansweredQuestions(questions, { 101: 1001, 102: null, 999: 9999 }), 2)
  assert.equal(countUnansweredQuestions(questions, { 101: 1001, 102: 2002, 103: 3003 }), 0)
})

test('QZ-08.05: buildSubmitSnapshot captures current on-screen choices including unconfirmed autosave and explicit null blanks', () => {
  const questions = [{ id: 101 }, { id: 102 }, { id: 103 }]
  // Server autosave still holds 1001 (A), screen already switched to 1002 (B), Q102 blank, Q103 answered
  const onScreenAnswers = { 101: 1002, 103: 3004 }
  assert.deepEqual(buildSubmitSnapshot(questions, onScreenAnswers), [
    { questionId: 101, optionId: 1002 },
    { questionId: 102, optionId: null },
    { questionId: 103, optionId: 3004 },
  ])
})

test('QZ-08.05: executeManualSubmit cancels autosave queue and clears local draft on success', async () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 55 }
  writePendingAnswer(scope, 101, 1002, storage)

  const queue = createPerQuestionAutosaveQueue(async () => ({ ok: true }))
  const sentPayloads = []

  const outcome = await executeManualSubmit({
    attemptId: 55,
    questions: [{ id: 101 }, { id: 102 }],
    answers: { 101: 1002 },
    submitFn: async (attemptId, snapshot) => {
      sentPayloads.push({ attemptId, snapshot })
      return { attemptId, status: 'SUBMITTED', score: 5.0 }
    },
    autosaveQueue: queue,
    draftScope: scope,
    clearDraftFn: (s) => clearAttemptDraft(s, storage),
  })

  assert.equal(outcome.ok, true)
  assert.equal(outcome.expired, false)
  assert.deepEqual(sentPayloads, [
    {
      attemptId: 55,
      snapshot: [
        { questionId: 101, optionId: 1002 },
        { questionId: 102, optionId: null },
      ],
    },
  ])
  assert.equal(queue.isCancelled(), true)
  assert.deepEqual(readAttemptDraft(scope, storage), {})
})

test('QZ-08.05: failed submit preserves unsaved local draft, keeps autosave queue alive, and allows recovery + retry', async () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 55 }
  const questions = [
    { id: 101, options: [{ id: 1001 }, { id: 1002 }] },
    { id: 102, options: [{ id: 2001 }, { id: 2002 }] },
  ]

  // Student chose 1002 on screen while offline (autosave failed)
  writePendingAnswer(scope, 101, 1002, storage)
  let autosaveOnline = false
  const savedCalls = []
  const queue = createPerQuestionAutosaveQueue(async (qId, optId) => {
    if (!autosaveOnline) throw new Error('Network offline')
    savedCalls.push({ qId, optId })
    return { questionId: qId, optionId: optId }
  })
  queue.enqueue(101, 1002)
  await new Promise((r) => setTimeout(r, 10))
  assert.equal(queue.getSummary().failedCount, 1)

  // Manual submit fails due to network error
  const failedOutcome = await executeManualSubmit({
    attemptId: 55,
    questions,
    answers: { 101: 1002 },
    submitFn: async () => {
      throw new Error('Network Error')
    },
    autosaveQueue: queue,
    draftScope: scope,
    clearDraftFn: (s) => clearAttemptDraft(s, storage),
  })

  assert.equal(failedOutcome.ok, false)
  assert.equal(failedOutcome.expired, false)
  // Autosave queue MUST remain alive (not cancelled)
  assert.equal(queue.isCancelled(), false)
  // Local draft MUST remain intact for reload recovery
  assert.deepEqual(readAttemptDraft(scope, storage), { '101': 1002 })

  // Reload recovery still reconciles unsaved choice 1002 over stale server answer 1001
  const recovered = reconcileRecoveredAnswers({
    serverAnswers: { '101': 1001 },
    pendingDraft: readAttemptDraft(scope, storage),
    validQuestions: questions,
  })
  assert.deepEqual(recovered.mergedAnswers, { 101: 1002 })
  assert.deepEqual(recovered.toSync, [{ questionId: 101, optionId: 1002 }])

  // When network returns, retryFailed still works on the live queue
  autosaveOnline = true
  queue.retryFailed()
  await new Promise((r) => setTimeout(r, 10))
  assert.deepEqual(savedCalls, [{ qId: 101, optId: 1002 }])
  assert.equal(queue.getSummary().failedCount, 0)

  // Retrying submit succeeds and then cleans up queue and draft
  const retryOutcome = await executeManualSubmit({
    attemptId: 55,
    questions,
    answers: { 101: 1002, 102: 2001 },
    submitFn: async (attemptId, snapshot) => ({ attemptId, status: 'SUBMITTED', snapshot }),
    autosaveQueue: queue,
    draftScope: scope,
    clearDraftFn: (s) => clearAttemptDraft(s, storage),
  })
  assert.equal(retryOutcome.ok, true)
  assert.equal(queue.isCancelled(), true)
  assert.deepEqual(readAttemptDraft(scope, storage), {})
})

test('QZ-08.05: ATTEMPT_TIME_EXPIRED cancels autosave queue without clearing local draft', async () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 55 }
  writePendingAnswer(scope, 101, 1002, storage)
  const queue = createPerQuestionAutosaveQueue(async () => ({ ok: true }))

  const outcome = await executeManualSubmit({
    attemptId: 55,
    questions: [{ id: 101 }],
    answers: { 101: 1002 },
    submitFn: async () => {
      const err = new Error('Expired')
      err.status = 409
      err.code = 'ATTEMPT_TIME_EXPIRED'
      throw err
    },
    autosaveQueue: queue,
    draftScope: scope,
    clearDraftFn: (s) => clearAttemptDraft(s, storage),
  })

  assert.equal(outcome.ok, false)
  assert.equal(outcome.expired, true)
  assert.equal(queue.isCancelled(), true)
  assert.deepEqual(readAttemptDraft(scope, storage), { '101': 1002 })
})
