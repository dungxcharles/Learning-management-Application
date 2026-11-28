import test from 'node:test'
import assert from 'node:assert/strict'
import {
  buildAttemptDraftKey,
  clearAttemptDraft,
  clearPendingAnswer,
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

test('QZ-06.05: draft storage keys isolate data strictly by studentId, quizId, and attemptId', () => {
  const storage = createMemoryStorage()
  const scopeS1Q1A1 = { studentId: 1, quizId: 10, attemptId: 100 }
  const scopeS2Q1A2 = { studentId: 2, quizId: 10, attemptId: 101 }
  const scopeS1Q2A3 = { studentId: 1, quizId: 11, attemptId: 102 }
  const scopeS1Q1NewAttempt = { studentId: 1, quizId: 10, attemptId: 103 }

  assert.equal(buildAttemptDraftKey(scopeS1Q1A1), 'learnclass:quiz-draft:s1:q10:a100')

  writePendingAnswer(scopeS1Q1A1, 501, 1001, storage)
  writePendingAnswer(scopeS2Q1A2, 501, 1002, storage)
  writePendingAnswer(scopeS1Q2A3, 601, 2001, storage)

  assert.deepEqual(readAttemptDraft(scopeS1Q1A1, storage), { '501': 1001 })
  assert.deepEqual(readAttemptDraft(scopeS2Q1A2, storage), { '501': 1002 })
  assert.deepEqual(readAttemptDraft(scopeS1Q2A3, storage), { '601': 2001 })
  assert.deepEqual(readAttemptDraft(scopeS1Q1NewAttempt, storage), {})

  clearAttemptDraft(scopeS1Q1A1, storage)
  assert.deepEqual(readAttemptDraft(scopeS1Q1A1, storage), {})
  assert.deepEqual(readAttemptDraft(scopeS2Q1A2, storage), { '501': 1002 })
})

test('QZ-06.05: clearPendingAnswer only removes entry when confirmed optionId matches latest pending choice', () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 100 }

  writePendingAnswer(scope, 501, 1001, storage) // A
  writePendingAnswer(scope, 501, 1002, storage) // B supersedes A

  // Stale confirmation of A must NOT clear pending B
  clearPendingAnswer(scope, 501, 1001, storage)
  assert.deepEqual(readAttemptDraft(scope, storage), { '501': 1002 })

  // Confirmation of B removes the entry and cleans up the empty key
  clearPendingAnswer(scope, 501, 1002, storage)
  assert.deepEqual(readAttemptDraft(scope, storage), {})
  assert.equal(storage.size(), 0)
})

test('QZ-06.05: reconcileRecoveredAnswers restores server answers and queues only valid unsaved local deltas', () => {
  const validQuestions = [
    { id: 501, options: [{ id: 1001 }, { id: 1002 }, { id: 1003 }, { id: 1004 }] },
    { id: 502, options: [{ id: 2001 }, { id: 2002 }, { id: 2003 }, { id: 2004 }] },
  ]

  // 1. Server-only recovery (TC-QZ-06-01: saved on server before disconnect/reload)
  const serverOnly = reconcileRecoveredAnswers({
    serverAnswers: { '501': 1001 },
    pendingDraft: {},
    validQuestions,
  })
  assert.deepEqual(serverOnly.mergedAnswers, { 501: 1001 })
  assert.deepEqual(serverOnly.toSync, [])

  // 2. Server + unsaved offline local choice on Q2 + invalid foreign option ignored
  const withPending = reconcileRecoveredAnswers({
    serverAnswers: { '501': 1001 },
    pendingDraft: { '501': 1001, '502': 2003, '999': 9999, '502_bad': 1001 },
    validQuestions,
  })
  assert.deepEqual(withPending.mergedAnswers, { 501: 1001, 502: 2003 })
  assert.deepEqual(withPending.toSync, [{ questionId: 502, optionId: 2003 }])
})

test('QZ-06.05: readAttemptDraft tolerates corrupt JSON gracefully', () => {
  const storage = createMemoryStorage()
  const scope = { studentId: 1, quizId: 10, attemptId: 100 }
  storage.setItem(buildAttemptDraftKey(scope), '{not-valid-json')
  assert.deepEqual(readAttemptDraft(scope, storage), {})
})
