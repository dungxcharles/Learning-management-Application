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
  if (secs === null || secs === undefined) return '--:--'
  const clamped = Math.max(0, Math.floor(secs))
  const m = Math.floor(clamped / 60)
  const s = clamped % 60
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}
