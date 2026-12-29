import { clearAttemptDraft } from './quizDraftStorage.js'
import { computeRemainingSeconds } from './quizTimer.js'

/**
 * QZ-08.05: Count unanswered questions strictly against the attempt's question list.
 * Treats missing, undefined, and null selections as unanswered.
 */
export function countUnansweredQuestions(questions = [], answers = {}) {
  let unanswered = 0
  for (const q of questions || []) {
    const selected = answers?.[q.id]
    if (selected === undefined || selected === null) {
      unanswered += 1
    }
  }
  return unanswered
}

/**
 * Build numbered question navigation items in the attempt's saved presentation order.
 * Never reads or exposes correctness fields.
 */
export function buildQuestionNavItems(questions = [], answers = {}, currentIndex = 0) {
  return (questions || []).map((q, index) => {
    const selected = answers?.[q.id]
    const isAnswered = selected !== undefined && selected !== null
    return {
      index,
      number: index + 1,
      questionId: q.id,
      isCurrent: index === currentIndex,
      isAnswered,
    }
  })
}

/**
 * QZ-08.05: Build the full on-screen snapshot payload for POST /api/v1/attempts/{attemptId}/submit.
 * Includes every question in the attempt with its current on-screen optionId (even if autosave
 * has not yet confirmed it or failed) and explicit optionId: null for blank questions.
 */
export function buildSubmitSnapshot(questions = [], answers = {}) {
  return (questions || []).map((q) => {
    const selected = answers?.[q.id]
    return {
      questionId: q.id,
      optionId: selected === undefined || selected === null ? null : selected,
    }
  })
}

/**
 * QZ-08.05: Execute manual submit while preserving unsaved answers and recovery on failure.
 *  - On success: cancels the autosave queue and clears the attempt's localStorage draft.
 *  - On ATTEMPT_TIME_EXPIRED: cancels the autosave queue (no more writes allowed) without clearing draft.
 *  - On transient/network/other failure: keeps autosave queue active and localStorage draft intact
 *    so the student does not lose unsaved answers and can keep editing, retrying, or recovering.
 */
export async function executeManualSubmit({
  attemptId,
  questions = [],
  answers = {},
  submitFn,
  autosaveQueue = null,
  draftScope = null,
  clearDraftFn = clearAttemptDraft,
}) {
  const snapshot = buildSubmitSnapshot(questions, answers)
  try {
    const result = await submitFn(attemptId, snapshot)
    autosaveQueue?.cancel?.()
    if (draftScope) {
      clearDraftFn(draftScope)
    }
    return { ok: true, expired: false, result }
  } catch (err) {
    if (err?.code === 'ATTEMPT_TIME_EXPIRED') {
      autosaveQueue?.cancel?.()
      return { ok: false, expired: true, error: err }
    }
    return { ok: false, expired: false, error: err }
  }
}

/**
 * QZ-08.06: Determine whether a submit error may represent a lost response
 * (network drop, timeout, or 5xx gateway error where the server may have already committed SUBMITTED).
 */
export function isLostResponseError(err) {
  if (!err) return false
  if (err.code === 'ERR_NETWORK' || err.code === 'ECONNABORTED') return true
  const status = err.status ?? err.response?.status
  if (status == null) return true
  return status >= 500
}

/**
 * QZ-08.06 & QZ-07.05: Reconcile authoritative Attempt/Quiz status from the server after a lost submit response
 * or while polling in the waiting-for-collection state (Spec §11 case 7, TC-QZ-08-02, TC-QZ-08-03, TC-QZ-07-01).
 *  - SUBMITTED: terminal — cancels autosave queue, clears localStorage draft -> caller opens results.
 *  - studentStatus === 'EXPIRED': terminal — cancels autosave queue -> caller shows expired/collecting state.
 *  - IN_PROGRESS with remainingSeconds <= 0: non-terminal (5s grace window or awaiting collection/extension) —
 *    preserves autosave queue so queued saves finish draining and resume stays usable.
 *  - IN_PROGRESS with remainingSeconds > 0: preserves autosave queue & draft -> caller resumes same attempt.
 *  - ERROR (deterministic 403/404): terminal — cancels autosave queue -> caller stops retrying.
 *  - UNREACHABLE (transient connectivity/5xx): preserves autosave queue & draft -> caller retries on reconnect.
 */
export async function reconcileAttemptStatusAfterSubmit({
  quizId,
  fetchQuizStatusFn,
  autosaveQueue = null,
  draftScope = null,
  clearDraftFn = clearAttemptDraft,
  nowMs = Date.now(),
}) {
  try {
    const statusData = await fetchQuizStatusFn(quizId)
    if (statusData?.studentStatus === 'SUBMITTED') {
      autosaveQueue?.cancel?.()
      if (draftScope) {
        clearDraftFn(draftScope)
      }
      return { state: 'SUBMITTED', statusData }
    }

    const serverNowMs = statusData?.serverTime ? new Date(statusData.serverTime).getTime() : nowMs
    const effectiveEndMs = statusData?.effectiveEndTime ? new Date(statusData.effectiveEndTime).getTime() : null
    const remainingSeconds = computeRemainingSeconds(effectiveEndMs, serverNowMs)

    if (statusData?.studentStatus === 'EXPIRED') {
      autosaveQueue?.cancel?.()
      return {
        state: 'EXPIRED',
        statusData,
        remainingSeconds: 0,
        serverNowMs,
        effectiveEndMs,
      }
    }

    if (remainingSeconds !== null && remainingSeconds <= 0) {
      // Attempt is still IN_PROGRESS on the server (within 5s grace window or awaiting collection/extension):
      // keep autosaveQueue alive so queued saves can finish draining and resume remains usable.
      return {
        state: 'EXPIRED',
        statusData,
        remainingSeconds: 0,
        serverNowMs,
        effectiveEndMs,
      }
    }

    return {
      state: 'IN_PROGRESS',
      statusData,
      remainingSeconds,
      serverNowMs,
      effectiveEndMs,
    }
  } catch (err) {
    const status = err?.status ?? err?.response?.status
    if (status === 403 || status === 404) {
      autosaveQueue?.cancel?.()
      return { state: 'ERROR', status, error: err }
    }
    return { state: 'UNREACHABLE', error: err }
  }
}

/**
 * PM-02: what to tell a student whose submit finished after they left the quiz.
 * `reconciled` is the result of reconcileAttemptStatusAfterSubmit, read once when isLostResponseError is true.
 * Returns { type, message } with `message` a key of STRINGS.quizzes, or null when nothing should be shown.
 */
export function describeLeftSubmit(outcome, reconciled = null) {
  const err = outcome?.error
  const status = err?.status ?? err?.response?.status ?? null
  if (outcome?.ok || reconciled?.state === 'SUBMITTED' || err?.code === 'ATTEMPT_ALREADY_SUBMITTED') {
    return { type: 'success', message: 'submitSuccess' }
  }
  // The session ended: the axios interceptor already sends the student to the login page.
  if (status === 401) return null
  if (outcome?.expired || reconciled?.state === 'EXPIRED') return { type: 'error', message: 'leftTimeExpired' }
  if (!isLostResponseError(err)) return { type: 'error', message: 'leftNotSubmitted' }
  // Without the server's own answer (network drop, 502/504 gateway) the submit may still be running there.
  const answeredByServer = status !== null && status !== 502 && status !== 504
  return answeredByServer && reconciled?.state === 'IN_PROGRESS'
    ? { type: 'error', message: 'leftNotSubmitted' }
    : { type: 'error', message: 'leftUnconfirmed' }
}
