import test from 'node:test'
import assert from 'node:assert/strict'
import {
  buildQuestionNavItems,
  buildSubmitSnapshot,
  countUnansweredQuestions,
  describeLeftSubmit,
  executeManualSubmit,
  isLostResponseError,
  reconcileAttemptStatusAfterSubmit,
} from '../src/components/class/quizSubmitSnapshot.js'
import { STRINGS } from '../src/constants/strings.js'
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

test('Quiz UX enhancement: buildQuestionNavItems follows shuffled presentation order, marks current/answered/unanswered, and never leaks correctness', () => {
  const shuffledQuestions = [
    { id: 303, text: 'Third in DB, first in attempt', isCorrect: true },
    { id: 101, text: 'First in DB, second in attempt', isCorrect: false },
    { id: 202, text: 'Second in DB, third in attempt' },
  ]
  const answers = { 303: 9001, 101: null }
  const items = buildQuestionNavItems(shuffledQuestions, answers, 1)

  assert.deepEqual(items, [
    { index: 0, number: 1, questionId: 303, isCurrent: false, isAnswered: true },
    { index: 1, number: 2, questionId: 101, isCurrent: true, isAnswered: false },
    { index: 2, number: 3, questionId: 202, isCurrent: false, isAnswered: false },
  ])
  assert.equal(
    items.filter((i) => !i.isAnswered).length,
    countUnansweredQuestions(shuffledQuestions, answers)
  )
  for (const item of items) {
    assert.equal('isCorrect' in item, false)
    assert.equal('correct' in item, false)
  }
})

test('Quiz UX enhancement: buildQuestionNavItems reflects recovered local draft merged with server savedAnswers', () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 7, quizId: 12, attemptId: 99 }
  const shuffledQuestions = [
    { id: 502, options: [{ id: 5021 }, { id: 5022 }] },
    { id: 501, options: [{ id: 5011 }, { id: 5012 }] },
  ]
  writePendingAnswer(scope, 501, 5012, storage)
  const recovered = reconcileRecoveredAnswers({
    validQuestions: shuffledQuestions,
    serverAnswers: { 502: 5021 },
    pendingDraft: readAttemptDraft(scope, storage),
  })

  const items = buildQuestionNavItems(shuffledQuestions, recovered.mergedAnswers, 0)
  assert.deepEqual(items, [
    { index: 0, number: 1, questionId: 502, isCurrent: true, isAnswered: true },
    { index: 1, number: 2, questionId: 501, isCurrent: false, isAnswered: true },
  ])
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

test('QZ-08.06: isLostResponseError classifies network/timeout/5xx as lost response and 4xx as deterministic', () => {
  assert.equal(isLostResponseError(new Error('Network Error')), true)
  assert.equal(isLostResponseError({ code: 'ERR_NETWORK' }), true)
  assert.equal(isLostResponseError({ code: 'ECONNABORTED' }), true)
  assert.equal(isLostResponseError({ status: 504 }), true)
  assert.equal(isLostResponseError({ status: 400, code: 'INVALID_ANSWER' }), false)
  assert.equal(isLostResponseError({ status: 409, code: 'ATTEMPT_TIME_EXPIRED' }), false)
  assert.equal(isLostResponseError({ status: 403 }), false)
})

test('QZ-08.06: reconcileAttemptStatusAfterSubmit opens results and cleans draft/queue when server already SUBMITTED (TC-QZ-08-02)', async () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 55 }
  writePendingAnswer(scope, 101, 1002, storage)
  const queue = createPerQuestionAutosaveQueue(async () => ({ ok: true }))

  const reconciled = await reconcileAttemptStatusAfterSubmit({
    quizId: 10,
    fetchQuizStatusFn: async () => ({
      id: 10,
      studentStatus: 'SUBMITTED',
      attemptId: 55,
      score: 10.0,
    }),
    autosaveQueue: queue,
    draftScope: scope,
    clearDraftFn: (s) => clearAttemptDraft(s, storage),
  })

  assert.equal(reconciled.state, 'SUBMITTED')
  assert.equal(queue.isCancelled(), true)
  assert.deepEqual(readAttemptDraft(scope, storage), {})
})

test('QZ-08.06: reconcileAttemptStatusAfterSubmit resumes IN_PROGRESS with remaining time and preserves draft/queue (TC-QZ-08-03)', async () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 55 }
  writePendingAnswer(scope, 101, 1002, storage)
  const queue = createPerQuestionAutosaveQueue(async () => ({ ok: true }))

  const reconciled = await reconcileAttemptStatusAfterSubmit({
    quizId: 10,
    fetchQuizStatusFn: async () => ({
      id: 10,
      studentStatus: 'IN_PROGRESS',
      attemptId: 55,
      serverTime: '2026-11-26T10:00:00Z',
      effectiveEndTime: '2026-11-26T10:02:30Z',
    }),
    autosaveQueue: queue,
    draftScope: scope,
    clearDraftFn: (s) => clearAttemptDraft(s, storage),
  })

  assert.equal(reconciled.state, 'IN_PROGRESS')
  assert.equal(reconciled.remainingSeconds, 150)
  assert.equal(queue.isCancelled(), false)
  assert.deepEqual(readAttemptDraft(scope, storage), { '101': 1002 })
})

test('QZ-08.06 / QZ-07.05: reconcileAttemptStatusAfterSubmit enters EXPIRED collecting state without cancelling queue while attempt is still IN_PROGRESS at 00:00 (TC-QZ-08-03)', async () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 55 }
  writePendingAnswer(scope, 101, 1002, storage)
  const queue = createPerQuestionAutosaveQueue(async () => ({ ok: true }))

  const reconciled = await reconcileAttemptStatusAfterSubmit({
    quizId: 10,
    fetchQuizStatusFn: async () => ({
      id: 10,
      studentStatus: 'IN_PROGRESS',
      attemptId: 55,
      serverTime: '2026-11-26T10:05:00Z',
      effectiveEndTime: '2026-11-26T10:05:00Z',
    }),
    autosaveQueue: queue,
    draftScope: scope,
    clearDraftFn: (s) => clearAttemptDraft(s, storage),
  })

  assert.equal(reconciled.state, 'EXPIRED')
  assert.equal(reconciled.remainingSeconds, 0)
  // Queue must stay alive during the 5s grace window while attempt is still IN_PROGRESS
  assert.equal(queue.isCancelled(), false)
  assert.deepEqual(readAttemptDraft(scope, storage), { '101': 1002 })
})

test('QZ-07.05 regression: terminal studentStatus EXPIRED cancels autosave queue', async () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 55 }
  writePendingAnswer(scope, 101, 1002, storage)
  const queue = createPerQuestionAutosaveQueue(async () => ({ ok: true }))

  const reconciled = await reconcileAttemptStatusAfterSubmit({
    quizId: 10,
    fetchQuizStatusFn: async () => ({
      id: 10,
      studentStatus: 'EXPIRED',
      attemptId: null,
      serverTime: '2026-11-26T10:06:00Z',
      effectiveEndTime: null,
    }),
    autosaveQueue: queue,
    draftScope: scope,
    clearDraftFn: (s) => clearAttemptDraft(s, storage),
  })

  assert.equal(reconciled.state, 'EXPIRED')
  assert.equal(queue.isCancelled(), true)
})

test('QZ-08.06: reconcileAttemptStatusAfterSubmit returns UNREACHABLE without losing draft/queue when still offline', async () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 55 }
  writePendingAnswer(scope, 101, 1002, storage)
  const queue = createPerQuestionAutosaveQueue(async () => ({ ok: true }))

  const reconciled = await reconcileAttemptStatusAfterSubmit({
    quizId: 10,
    fetchQuizStatusFn: async () => {
      throw new Error('Network Error')
    },
    autosaveQueue: queue,
    draftScope: scope,
    clearDraftFn: (s) => clearAttemptDraft(s, storage),
  })

  assert.equal(reconciled.state, 'UNREACHABLE')
  assert.equal(queue.isCancelled(), false)
  assert.deepEqual(readAttemptDraft(scope, storage), { '101': 1002 })
})

test('QZ-08.06 regression: reconcileAttemptStatusAfterSubmit distinguishes deterministic 403/404 from UNREACHABLE', async () => {
  for (const status of [403, 404]) {
    const storage = createMemoryStorage()
    const scope = { studentId: 1, quizId: 10, attemptId: 55 }
    writePendingAnswer(scope, 101, 1002, storage)
    const queue = createPerQuestionAutosaveQueue(async () => ({ ok: true }))

    const reconciled = await reconcileAttemptStatusAfterSubmit({
      quizId: 10,
      fetchQuizStatusFn: async () => {
        const err = new Error(`HTTP ${status}`)
        err.status = status
        throw err
      },
      autosaveQueue: queue,
      draftScope: scope,
      clearDraftFn: (s) => clearAttemptDraft(s, storage),
    })

    assert.equal(reconciled.state, 'ERROR')
    assert.equal(reconciled.status, status)
    assert.equal(queue.isCancelled(), true)
    assert.deepEqual(readAttemptDraft(scope, storage), { '101': 1002 })
  }
})

test('QZ-08.06 regression: lost-response flow stays locked until immediate reconciliation settles', async () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 55 }
  writePendingAnswer(scope, 101, 1002, storage)
  const queue = createPerQuestionAutosaveQueue(async () => ({ ok: true }))

  let locked = true
  let resolveStatus
  const statusPromise = new Promise((resolve) => {
    resolveStatus = resolve
  })

  const flowPromise = (async () => {
    const outcome = await executeManualSubmit({
      attemptId: 55,
      questions: [{ id: 101 }],
      answers: { 101: 1002 },
      submitFn: async () => {
        throw new Error('Network Error')
      },
      autosaveQueue: queue,
      draftScope: scope,
      clearDraftFn: (s) => clearAttemptDraft(s, storage),
    })
    assert.equal(outcome.ok, false)
    assert.equal(isLostResponseError(outcome.error), true)
    // Must stay locked while immediate reconciliation is in-flight
    const reconciled = await reconcileAttemptStatusAfterSubmit({
      quizId: 10,
      fetchQuizStatusFn: () => statusPromise,
      autosaveQueue: queue,
      draftScope: scope,
      clearDraftFn: (s) => clearAttemptDraft(s, storage),
    })
    if (reconciled.state !== 'SUBMITTED') {
      locked = false
    }
    return reconciled
  })()

  // Yield microtasks so executeManualSubmit finishes and reconciliation is awaiting statusPromise
  await new Promise((r) => setTimeout(r, 10))
  assert.equal(locked, true, 'UI must remain locked while immediate reconciliation is still pending')

  resolveStatus({ id: 10, studentStatus: 'SUBMITTED', attemptId: 55, score: 10.0 })
  const finalResult = await flowPromise
  assert.equal(finalResult.state, 'SUBMITTED')
  assert.equal(locked, true, 'UI remains locked on SUBMITTED while transitioning to results')
  assert.equal(queue.isCancelled(), true)
  assert.deepEqual(readAttemptDraft(scope, storage), {})
})

test('PM-02: a submit that finished after the student left is reported without a false claim', () => {
  const failed = (error, expired = false) => ({ ok: false, expired, error })
  const network = failed({ code: 'ERR_NETWORK', request: {} })
  const key = (outcome, state) => describeLeftSubmit(outcome, state && { state })?.message ?? null

  assert.deepEqual(describeLeftSubmit({ ok: true }), { type: 'success', message: 'submitSuccess' })
  assert.equal(key(failed({ status: 500 }), 'IN_PROGRESS'), 'leftNotSubmitted')
  assert.equal(key(failed({ status: 400 })), 'leftNotSubmitted')
  assert.equal(key(failed({ status: 409, code: 'ATTEMPT_TIME_EXPIRED' }, true)), 'leftTimeExpired')
  assert.equal(key(network, 'EXPIRED'), 'leftTimeExpired')

  // The server has the quiz: never an error.
  assert.equal(describeLeftSubmit(network, { state: 'SUBMITTED' }).type, 'success')
  assert.equal(describeLeftSubmit(failed({ status: 500 }), { state: 'SUBMITTED' }).type, 'success')
  assert.equal(describeLeftSubmit(failed({ status: 409, code: 'ATTEMPT_ALREADY_SUBMITTED' })).type, 'success')

  // No answer from the server itself: never claim that the quiz was not submitted.
  for (const state of ['IN_PROGRESS', 'UNREACHABLE', 'ERROR']) assert.equal(key(network, state), 'leftUnconfirmed')
  for (const status of [502, 504]) assert.equal(key(failed({ status }), 'IN_PROGRESS'), 'leftUnconfirmed')
  assert.equal(key(failed({ status: 500 }), 'UNREACHABLE'), 'leftUnconfirmed')
  assert.match(STRINGS.quizzes.leftUnconfirmed, /may already have been submitted/)

  // An ended session is handled by the login redirect.
  assert.equal(describeLeftSubmit(failed({ status: 401 })), null)
})
