/**
 * QZ-07.01: Server-synced countdown helpers for Effective End Time (Spec QZ-07, TC-QZ-07-01).
 *
 * Uses Math.ceil for positive remaining durations so that 1ms..999ms before Effective End Time
 * still renders as 00:01 and does NOT prematurely expire/lock the UI before 00:00.
 * Reaches 0 (and locks UI) at exact Effective End Time (effectiveEndMs - nowMs <= 0).
 */
export function computeRemainingSeconds(effectiveEndMs, nowMs) {
  if (
    effectiveEndMs == null ||
    Number.isNaN(effectiveEndMs) ||
    nowMs == null ||
    Number.isNaN(nowMs)
  ) {
    return null
  }
  const diffMs = effectiveEndMs - nowMs
  if (diffMs <= 0) return 0
  return Math.ceil(diffMs / 1000)
}

export function isCountdownExpired(effectiveEndMs, nowMs) {
  const remaining = computeRemainingSeconds(effectiveEndMs, nowMs)
  return remaining !== null && remaining <= 0
}

export function formatCountdown(secs) {
  if (secs === null || secs === undefined || !Number.isFinite(secs)) return '--:--'
  const clamped = Math.max(0, Math.floor(secs))
  const m = Math.floor(clamped / 60)
  const s = clamped % 60
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

/**
 * QZ-07.05: Polling controller for the waiting-for-collection state after 00:00 (Spec QZ-07, TC-QZ-07-01).
 *  - Stops immediately on SUBMITTED (opens results), IN_PROGRESS (clock skew/deadline extended),
 *    or deterministic ERROR (403/404).
 *  - Continues polling on EXPIRED (within 5s grace / in-flight autosave) and UNREACHABLE (offline)
 *    until the server finalizes SUBMITTED or stop() is called on unmount.
 */
export function createAutoSubmitPoller({
  pollFn,
  intervalMs = 2000,
  onSubmitted,
  onResumed,
  onDeterministicError,
  scheduleFn = setTimeout,
  clearScheduleFn = clearTimeout,
}) {
  let stopped = false
  let inFlight = false
  let timerId = null

  const clearScheduled = () => {
    if (timerId != null) {
      clearScheduleFn(timerId)
      timerId = null
    }
  }

  const scheduleNext = () => {
    if (stopped) return
    clearScheduled()
    timerId = scheduleFn(() => {
      timerId = null
      void pollNow()
    }, intervalMs)
  }

  async function pollNow() {
    if (stopped || inFlight) return
    clearScheduled()
    inFlight = true
    try {
      const outcome = await pollFn()
      if (stopped || !outcome) return
      if (outcome.state === 'SUBMITTED') {
        stopped = true
        onSubmitted?.(outcome)
        return
      }
      if (outcome.state === 'IN_PROGRESS') {
        stopped = true
        onResumed?.(outcome)
        return
      }
      if (outcome.state === 'ERROR') {
        stopped = true
        onDeterministicError?.(outcome)
        return
      }
      // EXPIRED (still in grace/in-flight) or UNREACHABLE (transient offline): keep polling
      scheduleNext()
    } finally {
      inFlight = false
    }
  }

  return {
    start() {
      if (stopped) return
      void pollNow()
    },
    triggerNow() {
      if (stopped) return
      void pollNow()
    },
    stop() {
      stopped = true
      clearScheduled()
    },
    isStopped() {
      return stopped
    },
  }
}
