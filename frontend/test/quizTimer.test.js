import test from 'node:test'
import assert from 'node:assert/strict'
import {
  computeRemainingSeconds,
  formatCountdown,
  isCountdownExpired,
} from '../src/components/class/quizTimer.js'
import { reconcileAttemptStatusAfterSubmit } from '../src/components/class/quizSubmitSnapshot.js'

test('QZ-07.01: computeRemainingSeconds uses Math.ceil so sub-second remaining time does NOT prematurely expire', () => {
  const endMs = Date.parse('2026-11-26T10:10:00.000Z')

  // 10 minutes left (TC-QZ-07-01: min(deadline in 10m, start + 30m) = 10m)
  assert.equal(computeRemainingSeconds(endMs, endMs - 600_000), 600)
  assert.equal(formatCountdown(600), '10:00')

  // 1.5s left -> 2s (00:02)
  assert.equal(computeRemainingSeconds(endMs, endMs - 1_500), 2)
  // 1.0s left -> 1s (00:01)
  assert.equal(computeRemainingSeconds(endMs, endMs - 1_000), 1)
  // 999ms left -> STILL 1s (00:01), NOT prematurely 0
  assert.equal(computeRemainingSeconds(endMs, endMs - 999), 1)
  assert.equal(isCountdownExpired(endMs, endMs - 999), false)
  // 1ms left -> STILL 1s (00:01), NOT prematurely 0
  assert.equal(computeRemainingSeconds(endMs, endMs - 1), 1)
  assert.equal(isCountdownExpired(endMs, endMs - 1), false)

  // Exact Effective End Time (diffMs === 0) -> 0s (00:00), locks UI immediately
  assert.equal(computeRemainingSeconds(endMs, endMs), 0)
  assert.equal(isCountdownExpired(endMs, endMs), true)
  assert.equal(formatCountdown(0), '00:00')

  // Past Effective End Time -> clamped to 0s (00:00)
  assert.equal(computeRemainingSeconds(endMs, endMs + 2_500), 0)
  assert.equal(isCountdownExpired(endMs, endMs + 2_500), true)
})

test('QZ-07.01: formatCountdown handles null and multi-minute values cleanly', () => {
  assert.equal(formatCountdown(null), '--:--')
  assert.equal(formatCountdown(undefined), '--:--')
  assert.equal(formatCountdown(0), '00:00')
  assert.equal(formatCountdown(5), '00:05')
  assert.equal(formatCountdown(65), '01:05')
  assert.equal(formatCountdown(180 * 60), '180:00')
})

test('QZ-07.01 regression: reconcileAttemptStatusAfterSubmit does not mark EXPIRED when < 1s remains before Effective End Time', async () => {
  const reconciled = await reconcileAttemptStatusAfterSubmit({
    quizId: 10,
    fetchQuizStatusFn: async () => ({
      id: 10,
      studentStatus: 'IN_PROGRESS',
      attemptId: 55,
      serverTime: '2026-11-26T10:04:59.250Z',
      effectiveEndTime: '2026-11-26T10:05:00.000Z',
    }),
  })

  assert.equal(reconciled.state, 'IN_PROGRESS')
  assert.equal(reconciled.remainingSeconds, 1)
})
