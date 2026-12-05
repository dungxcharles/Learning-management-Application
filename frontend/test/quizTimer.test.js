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

test('QZ-07.05: formatCountdown guards NaN and non-finite inputs safely', () => {
  assert.equal(formatCountdown(Number.NaN), '--:--')
  assert.equal(formatCountdown(Number.POSITIVE_INFINITY), '--:--')
  assert.equal(formatCountdown(Number.NEGATIVE_INFINITY), '--:--')
})

test('QZ-07.05: createAutoSubmitPoller polls through EXPIRED and UNREACHABLE until SUBMITTED, then stops', async () => {
  const { createAutoSubmitPoller } = await import('../src/components/class/quizTimer.js')
  const responses = [
    { state: 'EXPIRED', remainingSeconds: 0 },
    { state: 'UNREACHABLE', error: new Error('Offline') },
    { state: 'SUBMITTED', statusData: { studentStatus: 'SUBMITTED', score: 6.67 } },
  ]
  let calls = 0
  let submittedOutcome = null
  const scheduled = []

  const poller = createAutoSubmitPoller({
    intervalMs: 10,
    pollFn: async () => responses[calls++],
    onSubmitted: (outcome) => {
      submittedOutcome = outcome
    },
    scheduleFn: (callback) => { scheduled.push(callback); return callback },
    clearScheduleFn: (callback) => {
      const index = scheduled.indexOf(callback)
      if (index >= 0) scheduled.splice(index, 1)
    },
  })

  poller.start()
  await Promise.resolve()
  assert.equal(calls, 1)
  for (let retry = 0; retry < 2; retry++) {
    assert.equal(scheduled.length, 1, 'A non-terminal response must schedule exactly one retry')
    scheduled.shift()()
    await Promise.resolve()
  }

  assert.equal(calls, 3)
  assert.equal(submittedOutcome?.state, 'SUBMITTED')
  assert.equal(poller.isStopped(), true)
  assert.equal(scheduled.length, 0, 'SUBMITTED must not schedule another retry')
  poller.triggerNow()
  await Promise.resolve()
  assert.equal(calls, 3, 'A stopped poller must ignore subsequent triggers')
})

test('QZ-07.05: createAutoSubmitPoller stops immediately on deterministic 403/404 ERROR and on unmount stop()', async () => {
  const { createAutoSubmitPoller } = await import('../src/components/class/quizTimer.js')
  let calls = 0
  let errOutcome = null

  const poller = createAutoSubmitPoller({
    intervalMs: 10,
    pollFn: async () => {
      calls += 1
      return { state: 'ERROR', status: 403 }
    },
    onDeterministicError: (outcome) => {
      errOutcome = outcome
    },
  })

  poller.start()
  await new Promise((r) => setTimeout(r, 40))

  assert.equal(calls, 1, 'Deterministic 403/404 must stop polling immediately without retrying')
  assert.equal(errOutcome?.status, 403)
  assert.equal(poller.isStopped(), true)

  // Verify stop() suppresses late callback after unmount
  let lateCalled = false
  let resolvePoll
  const pendingPoller = createAutoSubmitPoller({
    intervalMs: 10,
    pollFn: () => new Promise((resolve) => { resolvePoll = resolve }),
    onSubmitted: () => { lateCalled = true },
  })
  pendingPoller.start()
  pendingPoller.stop()
  resolvePoll({ state: 'SUBMITTED' })
  await new Promise((r) => setTimeout(r, 10))
  assert.equal(lateCalled, false)
})

test('QZ-07.05 regression: waiting-state polling preserves queued autosave draining during grace window and cancels only on terminal SUBMITTED', async () => {
  const { createAutoSubmitPoller } = await import('../src/components/class/quizTimer.js')
  const { createPerQuestionAutosaveQueue } = await import('../src/components/class/quizAutosaveQueue.js')

  let releaseFirstSave
  const saved = []
  const queue = createPerQuestionAutosaveQueue(async (qId, optId) => {
    if (saved.length === 0) {
      await new Promise((resolve) => { releaseFirstSave = resolve })
    }
    saved.push({ qId, optId })
    return { qId, optId }
  })

  // Student chose A then B right before 00:00: A is in-flight, B is queued behind A
  queue.enqueue(101, 1001)
  queue.enqueue(101, 1002)

  const serverResponses = [
    // Poll 1: inside 5s grace window (IN_PROGRESS, serverTime = effectiveEnd + 2s)
    { id: 10, studentStatus: 'IN_PROGRESS', serverTime: '2026-11-26T10:05:02Z', effectiveEndTime: '2026-11-26T10:05:00Z' },
    // Poll 2: server finalized SUBMITTED after grace
    { id: 10, studentStatus: 'SUBMITTED', score: 10.0 },
  ]
  let pollIdx = 0
  let submitted = false

  const poller = createAutoSubmitPoller({
    intervalMs: 25,
    pollFn: () =>
      reconcileAttemptStatusAfterSubmit({
        quizId: 10,
        fetchQuizStatusFn: async () => serverResponses[Math.min(pollIdx++, serverResponses.length - 1)],
        autosaveQueue: queue,
      }),
    onSubmitted: () => {
      submitted = true
    },
  })

  poller.start()
  // Let Poll 1 complete (EXPIRED while IN_PROGRESS during grace)
  await new Promise((r) => setTimeout(r, 10))
  assert.equal(queue.isCancelled(), false, 'Polling during grace window must NOT cancel autosave queue')

  // Release first in-flight save so queued choice B drains during grace
  releaseFirstSave()
  await new Promise((r) => setTimeout(r, 50))

  assert.deepEqual(saved, [
    { qId: 101, optId: 1001 },
    { qId: 101, optId: 1002 },
  ])
  assert.equal(submitted, true)
  assert.equal(queue.isCancelled(), true, 'Queue must be cancelled once terminal SUBMITTED arrives')
})

test('QZ-07.05 regression: autosave queue remains usable if attempt resumes IN_PROGRESS after expiry poll', async () => {
  const { createAutoSubmitPoller } = await import('../src/components/class/quizTimer.js')
  const { createPerQuestionAutosaveQueue } = await import('../src/components/class/quizAutosaveQueue.js')

  const saved = []
  const queue = createPerQuestionAutosaveQueue(async (qId, optId) => {
    saved.push({ qId, optId })
    return { qId, optId }
  })

  const serverResponses = [
    // Poll 1: at 00:00 (IN_PROGRESS, 0s left)
    { id: 10, studentStatus: 'IN_PROGRESS', serverTime: '2026-11-26T10:05:00Z', effectiveEndTime: '2026-11-26T10:05:00Z' },
    // Poll 2: deadline extended / clock resynced -> IN_PROGRESS with 120s remaining
    { id: 10, studentStatus: 'IN_PROGRESS', serverTime: '2026-11-26T10:05:01Z', effectiveEndTime: '2026-11-26T10:07:01Z' },
  ]
  let pollIdx = 0
  let resumedOutcome = null

  const poller = createAutoSubmitPoller({
    intervalMs: 10,
    pollFn: () =>
      reconcileAttemptStatusAfterSubmit({
        quizId: 10,
        fetchQuizStatusFn: async () => serverResponses[Math.min(pollIdx++, serverResponses.length - 1)],
        autosaveQueue: queue,
      }),
    onResumed: (outcome) => {
      resumedOutcome = outcome
    },
  })

  poller.start()
  await new Promise((r) => setTimeout(r, 40))

  assert.equal(resumedOutcome?.state, 'IN_PROGRESS')
  assert.equal(resumedOutcome?.remainingSeconds, 120)
  assert.equal(poller.isStopped(), true)
  assert.equal(queue.isCancelled(), false, 'Autosave queue must remain alive after resume')

  // Enqueuing a new answer after resume still saves cleanly
  queue.enqueue(102, 2003)
  await new Promise((r) => setTimeout(r, 10))
  assert.deepEqual(saved, [{ qId: 102, optId: 2003 }])
})
