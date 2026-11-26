/**
 * QZ-06.03: Per-question serialized autosave queue within a single browser tab (Spec QZ-06, TC-QZ-06-02).
 *
 * Guarantees:
 *  - At most 1 in-flight request per questionId at any time.
 *  - Rapid updates on the same question (e.g. A -> B -> C while A is in-flight) coalesce to the
 *    latest choice (C) and send strictly after the current request settles.
 *  - If an older request fails after a newer choice has already been selected, the stale failure
 *    is ignored and never retried or allowed to overwrite the newer choice.
 *  - Different questions execute independently without blocking each other.
 */
export function createPerQuestionAutosaveQueue(saveFn, hooks = {}) {
  const states = new Map()
  let cancelled = false

  function getOrCreateState(questionId) {
    const key = String(questionId)
    let state = states.get(key)
    if (!state) {
      state = {
        questionId,
        inFlight: false,
        hasPending: false,
        pendingOptionId: null,
        version: 0,
      }
      states.set(key, state)
    }
    return state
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
            hooks.onSaved?.(state.questionId, optionId, result)
          }
        } catch (err) {
          if (cancelled) break
          // If a newer choice already superseded this failed request, drop the stale error and send the newer one.
          if (state.version !== sentVersion || state.hasPending) {
            continue
          }
          hooks.onError?.(state.questionId, optionId, err)
          break
        }
      }
    } finally {
      state.inFlight = false
      hooks.onStateChange?.(getSummary())
    }
  }

  function getSummary() {
    let inFlightCount = 0
    let pendingCount = 0
    for (const s of states.values()) {
      if (s.inFlight) inFlightCount += 1
      if (s.hasPending) pendingCount += 1
    }
    return { inFlightCount, pendingCount }
  }

  return {
    enqueue(questionId, optionId) {
      if (cancelled) return
      const state = getOrCreateState(questionId)
      state.version += 1
      state.pendingOptionId = optionId
      state.hasPending = true
      hooks.onStateChange?.(getSummary())
      void drain(state)
    },

    getSummary,

    cancel() {
      cancelled = true
      for (const s of states.values()) {
        s.hasPending = false
      }
    },
  }
}
