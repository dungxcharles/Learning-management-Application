/**
 * QZ-06.05: Attempt-scoped localStorage backup & server recovery reconciliation (Spec QZ-06, TC-QZ-06-01).
 *
 * Key format strictly isolates backups per (studentId, quizId, attemptId):
 *   learnclass:quiz-draft:s{studentId}:q{quizId}:a{attemptId}
 * so answers never leak across students, quizzes, or attempts.
 */

function getDefaultStorage() {
  try {
    return typeof globalThis !== 'undefined' ? globalThis.localStorage ?? null : null
  } catch {
    return null
  }
}

export function buildAttemptDraftKey(scope) {
  if (!scope || scope.studentId == null || scope.quizId == null || scope.attemptId == null) {
    return null
  }
  return `learnclass:quiz-draft:s${scope.studentId}:q${scope.quizId}:a${scope.attemptId}`
}

export function readAttemptDraft(scope, storage = getDefaultStorage()) {
  const key = buildAttemptDraftKey(scope)
  if (!key || !storage) return {}
  try {
    const raw = storage.getItem(key)
    if (!raw) return {}
    const parsed = JSON.parse(raw)
    if (!parsed || typeof parsed !== 'object' || typeof parsed.pending !== 'object' || parsed.pending === null) {
      return {}
    }
    const clean = {}
    for (const [qId, optId] of Object.entries(parsed.pending)) {
      if (optId !== null && optId !== undefined && optId !== '') {
        clean[String(qId)] = optId
      }
    }
    return clean
  } catch {
    return {}
  }
}

export function writePendingAnswer(scope, questionId, optionId, storage = getDefaultStorage()) {
  const key = buildAttemptDraftKey(scope)
  if (!key || !storage || questionId == null || optionId == null) return
  try {
    const pending = readAttemptDraft(scope, storage)
    pending[String(questionId)] = optionId
    storage.setItem(key, JSON.stringify({ pending }))
  } catch {
    // Ignore storage quota/private-mode errors; server autosave still runs.
  }
}

export function clearPendingAnswer(scope, questionId, confirmedOptionId, storage = getDefaultStorage()) {
  const key = buildAttemptDraftKey(scope)
  if (!key || !storage || questionId == null) return
  try {
    const pending = readAttemptDraft(scope, storage)
    const qKey = String(questionId)
    if (!(qKey in pending)) return
    // Only clear if the confirmed optionId matches the latest locally pending optionId.
    if (String(pending[qKey]) !== String(confirmedOptionId)) return
    delete pending[qKey]
    if (Object.keys(pending).length === 0) {
      storage.removeItem(key)
    } else {
      storage.setItem(key, JSON.stringify({ pending }))
    }
  } catch {
    // Ignore storage access errors.
  }
}

export function clearAttemptDraft(scope, storage = getDefaultStorage()) {
  const key = buildAttemptDraftKey(scope)
  if (!key || !storage) return
  try {
    storage.removeItem(key)
  } catch {
    // Ignore storage access errors.
  }
}

/**
 * Reconcile server-confirmed savedAnswers with any locally pending unsaved choices for the SAME attempt.
 *  - Server answers are the authoritative base.
 *  - Only valid (questionId, optionId) pairs belonging to `validQuestions` are accepted.
 *  - Any valid local pending choice that differs from serverAnswers is overlaid and returned in `toSync`
 *    so the autosave queue retries sending it once online.
 */
export function reconcileRecoveredAnswers({ serverAnswers = {}, pendingDraft = {}, validQuestions = [] }) {
  const validOptionIdsByQuestion = new Map()
  const questionIdByKey = new Map()
  for (const q of validQuestions || []) {
    const qKey = String(q.id)
    questionIdByKey.set(qKey, q.id)
    const optMap = new Map()
    for (const o of q.options || []) {
      optMap.set(String(o.id), o.id)
    }
    validOptionIdsByQuestion.set(qKey, optMap)
  }

  const mergedAnswers = {}
  for (const [rawQId, rawOptId] of Object.entries(serverAnswers || {})) {
    const qKey = String(rawQId)
    const optMap = validOptionIdsByQuestion.get(qKey)
    if (!optMap) continue
    const canonicalOptId = optMap.get(String(rawOptId))
    if (canonicalOptId !== undefined) {
      mergedAnswers[questionIdByKey.get(qKey)] = canonicalOptId
    }
  }

  const toSync = []
  for (const [rawQId, rawOptId] of Object.entries(pendingDraft || {})) {
    const qKey = String(rawQId)
    const optMap = validOptionIdsByQuestion.get(qKey)
    if (!optMap) continue
    const canonicalOptId = optMap.get(String(rawOptId))
    if (canonicalOptId === undefined) continue
    const canonicalQId = questionIdByKey.get(qKey)
    if (mergedAnswers[canonicalQId] !== canonicalOptId) {
      mergedAnswers[canonicalQId] = canonicalOptId
      toSync.push({ questionId: canonicalQId, optionId: canonicalOptId })
    }
  }

  return { mergedAnswers, toSync }
}
