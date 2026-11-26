import { clearAttemptDraft } from './quizDraftStorage.js'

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
