/**
 * QZ-06.04: Derive UI save indicator strictly from server-confirmed queue summary and connectivity.
 * Never returns 'saved' while offline, while any question is in-flight/pending, or while any
 * question still has an unacknowledged save error.
 */
export function deriveAutosaveStatus({
  inFlightCount = 0,
  pendingCount = 0,
  failedCount = 0,
  hasSavedAny = false,
  isOnline = true,
}) {
  if (!isOnline) return 'offline'
  if (inFlightCount > 0 || pendingCount > 0) return 'saving'
  if (failedCount > 0) return 'offline'
  if (hasSavedAny) return 'saved'
  return 'idle'
}

/**
 * QZ-06.03 & QZ-06.04: Per-question serialized autosave queue within a single browser tab (Spec QZ-06, TC-QZ-06-01/02).
 *
 * Guarantees:
 *  - At most 1 in-flight request per questionId at any time.
 *  - Rapid updates on the same question (e.g. A -> B -> C while A is in-flight) coalesce to the
 *    latest choice (C) and send strictly after the current request settles.
 *  - If an older request fails after a newer choice has already been selected, the stale failure
 *    is ignored and never retried or allowed to overwrite the newer choice.
 *  - Tracks per-question unacknowledged failures (`failedCount`) so 'saved' is never shown while
 *    another question still has an unsaved error.
 *  - Different questions execute independently without blocking each other.
 */
export function createPerQuestionAutosaveQueue(saveFn, hooks = {}) {
  const states = new Map()
  let cancelled = false
  let hasSavedAny = false

  function getOrCreateState(questionId) {
    const key = String(questionId)
    let state = states.get(key)
    if (!state) {
      state = {
        questionId,
        inFlight: false,
        hasPending: false,
        pendingOptionId: null,
        failed: false,
        failedOptionId: null,
        version: 0,
      }
      states.set(key, state)
    }
    return state
  }

  function getSummary() {
    let inFlightCount = 0
    let pendingCount = 0
    let failedCount = 0
    for (const s of states.values()) {
      if (s.inFlight) inFlightCount += 1
      if (s.hasPending) pendingCount += 1
      if (s.failed) failedCount += 1
    }
    return { inFlightCount, pendingCount, failedCount, hasSavedAny }
  }

  async function drain(state) {
    if (state.inFlight || cancelled) return
    state.inFlight = true
    hooks.onStateChange?.(getSummary())

    try {
      while (state.hasPending && !cancelled) {
        const optionId = state.pendingOptionId
        const sentVersion = state.version
        state.hasPending = false

        try {
          const result = await saveFn(state.questionId, optionId)
          if (cancelled) break
          if (state.version === sentVersion) {
            state.failed = false
            state.failedOptionId = null
            hasSavedAny = true
            hooks.onSaved?.(state.questionId, optionId, result)
          }
        } catch (err) {
          if (cancelled) break
          // If a newer choice already superseded this failed request, drop the stale error and send the newer one.
          if (state.version !== sentVersion || state.hasPending) {
            continue
          }
          state.failed = true
          state.failedOptionId = optionId
          hooks.onError?.(state.questionId, optionId, err)
          break
        }
      }
    } finally {
      state.inFlight = false
      if (!cancelled) {
        hooks.onStateChange?.(getSummary())
      }
    }
  }

  return {
    enqueue(questionId, optionId) {
      if (cancelled) return
      const state = getOrCreateState(questionId)
      state.version += 1
      state.pendingOptionId = optionId
      state.hasPending = true
      state.failed = false
      state.failedOptionId = null
      hooks.onStateChange?.(getSummary())
      void drain(state)
    },

    retryFailed() {
      if (cancelled) return
      for (const state of states.values()) {
        if (state.failed && !state.inFlight && state.failedOptionId !== null) {
          state.pendingOptionId = state.failedOptionId
          state.hasPending = true
          state.failed = false
          state.failedOptionId = null
          void drain(state)
        }
      }
      hooks.onStateChange?.(getSummary())
    },

    getSummary,

    isCancelled() {
      return cancelled
    },

    cancel() {
      cancelled = true
      for (const s of states.values()) {
        s.hasPending = false
      }
    },
  }
}
