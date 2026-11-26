import test from 'node:test'
import assert from 'node:assert/strict'
import { createPerQuestionAutosaveQueue } from '../src/components/class/quizAutosaveQueue.js'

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
