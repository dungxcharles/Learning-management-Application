import test from 'node:test'
import assert from 'node:assert/strict'
import { createPerQuestionAutosaveQueue, deriveAutosaveStatus } from '../src/components/class/quizAutosaveQueue.js'

function createDeferred() {
  let resolve
  let reject
  const promise = new Promise((res, rej) => {
    resolve = res
    reject = rej
  })
  return { promise, resolve, reject }
}

async function flushMicrotasks() {
  await Promise.resolve()
  await Promise.resolve()
  await Promise.resolve()
}

test('serializes updates on the same question so B waits for A and ends as final choice (TC-QZ-06-02)', async () => {
  const calls = []
  const deferreds = []
  let active = 0
  let maxActive = 0
  const savedEvents = []

  const queue = createPerQuestionAutosaveQueue(
    (questionId, optionId) => {
      active += 1
      maxActive = Math.max(maxActive, active)
      calls.push({ questionId, optionId })
      const d = createDeferred()
      deferreds.push(d)
      return d.promise.finally(() => {
        active -= 1
      })
    },
    {
      onSaved: (questionId, optionId) => savedEvents.push({ questionId, optionId }),
    }
  )

  // Select A, then switch to B while A is still in-flight
  queue.enqueue(101, 1)
  queue.enqueue(101, 2)
  await flushMicrotasks()

  assert.equal(calls.length, 1, 'B must not fire in parallel while A is still in-flight')
  assert.deepEqual(calls[0], { questionId: 101, optionId: 1 })
  assert.equal(maxActive, 1)

  // Finish A -> B starts immediately after A settles; stale A must not emit onSaved
  deferreds[0].resolve({ optionId: 1 })
  await flushMicrotasks()

  assert.equal(calls.length, 2)
  assert.deepEqual(calls[1], { questionId: 101, optionId: 2 })
  assert.equal(savedEvents.length, 0, 'Superseded A must not report saved before B settles')

  // Finish B -> B is confirmed saved
  deferreds[1].resolve({ optionId: 2 })
  await flushMicrotasks()

  assert.equal(maxActive, 1)
  assert.deepEqual(savedEvents, [{ questionId: 101, optionId: 2 }])
})

test('failed older choice A never retries or overwrites newer choice B (TC-QZ-06-02)', async () => {
  const calls = []
  const deferreds = []
  const savedEvents = []
  const errorEvents = []

  const queue = createPerQuestionAutosaveQueue(
    (questionId, optionId) => {
      calls.push({ questionId, optionId })
      const d = createDeferred()
      deferreds.push(d)
      return d.promise
    },
    {
      onSaved: (questionId, optionId) => savedEvents.push({ questionId, optionId }),
      onError: (questionId, optionId, err) => errorEvents.push({ questionId, optionId, message: err.message }),
    }
  )

  queue.enqueue(101, 1) // A
  queue.enqueue(101, 2) // B while A is in-flight
  await flushMicrotasks()

  // A fails with network error -> must drop stale A error and immediately send B
  deferreds[0].reject(new Error('Network timeout'))
  await flushMicrotasks()

  assert.equal(errorEvents.length, 0, 'Stale failure for superseded A must not surface as current error')
  assert.equal(calls.length, 2)
  assert.deepEqual(calls[1], { questionId: 101, optionId: 2 })

  deferreds[1].resolve({ optionId: 2 })
  await flushMicrotasks()

  assert.deepEqual(savedEvents, [{ questionId: 101, optionId: 2 }])
})

test('coalesces rapid A -> B -> C on the same question so only A then C are sent', async () => {
  const calls = []
  const deferreds = []

  const queue = createPerQuestionAutosaveQueue((questionId, optionId) => {
    calls.push({ questionId, optionId })
    const d = createDeferred()
    deferreds.push(d)
    return d.promise
  })

  queue.enqueue(101, 1) // A (starts immediately)
  queue.enqueue(101, 2) // B (queued)
  queue.enqueue(101, 3) // C (supersedes B in queue)
  await flushMicrotasks()

  assert.equal(calls.length, 1)
  deferreds[0].resolve({ optionId: 1 })
  await flushMicrotasks()

  assert.equal(calls.length, 2)
  assert.deepEqual(calls[1], { questionId: 101, optionId: 3 })

  deferreds[1].resolve({ optionId: 3 })
  await flushMicrotasks()
  assert.equal(calls.length, 2)
})

test('different questions save independently without blocking each other', async () => {
  const calls = []
  const deferreds = []

  const queue = createPerQuestionAutosaveQueue((questionId, optionId) => {
    calls.push({ questionId, optionId })
    const d = createDeferred()
    deferreds.push(d)
    return d.promise
  })

  queue.enqueue(101, 1)
  queue.enqueue(102, 5)
  await flushMicrotasks()

  assert.equal(calls.length, 2)
  assert.deepEqual(calls[0], { questionId: 101, optionId: 1 })
  assert.deepEqual(calls[1], { questionId: 102, optionId: 5 })

  deferreds[0].resolve({ optionId: 1 })
  deferreds[1].resolve({ optionId: 5 })
  await flushMicrotasks()
})

test('cancel stops pending queued saves from firing after unmount or lock', async () => {
  const calls = []
  const deferreds = []

  const queue = createPerQuestionAutosaveQueue((questionId, optionId) => {
    calls.push({ questionId, optionId })
    const d = createDeferred()
    deferreds.push(d)
    return d.promise
  })

  queue.enqueue(101, 1)
  queue.enqueue(101, 2)
  await flushMicrotasks()
  assert.equal(calls.length, 1)

  queue.cancel()
  deferreds[0].resolve({ optionId: 1 })
  await flushMicrotasks()

  assert.equal(calls.length, 1, 'Cancelled queue must not dispatch pending B')
})

test('QZ-06.04: never shows saved while another question has an unacknowledged error, then recovers on retryFailed', async () => {
  const deferreds = []
  const observedStatuses = []

  const queue = createPerQuestionAutosaveQueue(
    (questionId, optionId) => {
      const d = createDeferred()
      deferreds.push({ questionId, optionId, ...d })
      return d.promise
    },
    {
      onStateChange: (summary) => {
        observedStatuses.push(deriveAutosaveStatus({ ...summary, isOnline: true }))
      },
    }
  )

  // Q1 starts saving -> status is 'saving' (never 'saved' before server confirms)
  queue.enqueue(101, 1)
  await flushMicrotasks()
  assert.equal(deriveAutosaveStatus({ ...queue.getSummary(), isOnline: true }), 'saving')

  // Q1 fails -> status becomes 'offline' (failedCount === 1)
  deferreds[0].reject(new Error('Network down'))
  await flushMicrotasks()
  assert.equal(queue.getSummary().failedCount, 1)
  assert.equal(deriveAutosaveStatus({ ...queue.getSummary(), isOnline: true }), 'offline')

  // Q2 saves successfully while Q1 is still failed -> MUST NOT report 'saved'
  queue.enqueue(102, 5)
  await flushMicrotasks()
  deferreds[1].resolve({ optionId: 5 })
  await flushMicrotasks()

  assert.equal(queue.getSummary().failedCount, 1)
  assert.equal(queue.getSummary().hasSavedAny, true)
  assert.equal(
    deriveAutosaveStatus({ ...queue.getSummary(), isOnline: true }),
    'offline',
    'Must not show saved while Q1 still has an unsaved error'
  )

  // Reconnect triggers retryFailed() -> retries Q1 with its latest optionId (1)
  queue.retryFailed()
  await flushMicrotasks()
  assert.equal(deferreds.length, 3)
  assert.equal(deferreds[2].questionId, 101)
  assert.equal(deferreds[2].optionId, 1)
  assert.equal(deriveAutosaveStatus({ ...queue.getSummary(), isOnline: true }), 'saving')

  deferreds[2].resolve({ optionId: 1 })
  await flushMicrotasks()
  assert.equal(queue.getSummary().failedCount, 0)
  assert.equal(deriveAutosaveStatus({ ...queue.getSummary(), isOnline: true }), 'saved')
  assert.equal(observedStatuses.at(-1), 'saved')
})

test('QZ-06.04: deriveAutosaveStatus enforces offline precedence over saved', () => {
  assert.equal(deriveAutosaveStatus({ inFlightCount: 0, pendingCount: 0, failedCount: 0, hasSavedAny: false, isOnline: true }), 'idle')
  assert.equal(deriveAutosaveStatus({ inFlightCount: 0, pendingCount: 0, failedCount: 0, hasSavedAny: true, isOnline: true }), 'saved')
  assert.equal(deriveAutosaveStatus({ inFlightCount: 0, pendingCount: 0, failedCount: 0, hasSavedAny: true, isOnline: false }), 'offline')
  assert.equal(deriveAutosaveStatus({ inFlightCount: 1, pendingCount: 0, failedCount: 0, hasSavedAny: true, isOnline: true }), 'saving')
  assert.equal(deriveAutosaveStatus({ inFlightCount: 0, pendingCount: 0, failedCount: 1, hasSavedAny: true, isOnline: true }), 'offline')
})

test('QZ-06.04 regression: cancel() inside onError (ATTEMPT_TIME_EXPIRED) suppresses post-cancel onStateChange', async () => {
  const deferreds = []
  let saveStatus = 'idle'
  let onStateChangeAfterCancel = 0
  let cancelledTriggered = false

  const queue = createPerQuestionAutosaveQueue(
    () => {
      const d = createDeferred()
      deferreds.push(d)
      return d.promise
    },
    {
      onStateChange: (summary) => {
        if (cancelledTriggered) {
          onStateChangeAfterCancel += 1
        }
        saveStatus = deriveAutosaveStatus({ ...summary, isOnline: true })
      },
      onError: (_qId, _optId, err) => {
        if (err.code === 'ATTEMPT_TIME_EXPIRED') {
          cancelledTriggered = true
          queue.cancel()
          saveStatus = 'idle'
        }
      },
    }
  )

  queue.enqueue(101, 1)
  await flushMicrotasks()
  assert.equal(saveStatus, 'saving')

  const expiredErr = new Error('Time expired')
  expiredErr.code = 'ATTEMPT_TIME_EXPIRED'
  deferreds[0].reject(expiredErr)
  await flushMicrotasks()

  assert.equal(queue.isCancelled(), true)
  assert.equal(onStateChangeAfterCancel, 0, 'drain() finally must not fire onStateChange after cancel()')
  assert.equal(saveStatus, 'idle', 'ATTEMPT_TIME_EXPIRED idle status must not be overwritten to offline')
})

test('QZ-06.04 regression: settling an in-flight request after cancel() (unmount) fires no callbacks', async () => {
  const deferreds = []
  let callbacksAfterCancel = 0
  let cancelled = false

  const queue = createPerQuestionAutosaveQueue(
    () => {
      const d = createDeferred()
      deferreds.push(d)
      return d.promise
    },
    {
      onStateChange: () => {
        if (cancelled) callbacksAfterCancel += 1
      },
      onSaved: () => {
        if (cancelled) callbacksAfterCancel += 1
      },
      onError: () => {
        if (cancelled) callbacksAfterCancel += 1
      },
    }
  )

  queue.enqueue(101, 1)
  queue.enqueue(102, 2)
  await flushMicrotasks()

  cancelled = true
  queue.cancel()
  deferreds[0].resolve({ optionId: 1 })
  deferreds[1].reject(new Error('Aborted'))
  await flushMicrotasks()

  assert.equal(callbacksAfterCancel, 0, 'No callbacks should fire after cancel()')
})
