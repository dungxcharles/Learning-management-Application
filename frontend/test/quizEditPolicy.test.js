import test from 'node:test'
import assert from 'node:assert/strict'
import { toQuizDeadlineInput, resolveQuizDeadline, isQuizDeadlineLocked } from '../src/components/class/quizEditPolicy.js'

test('QZ-11: editor always uses GMT+7 and preserves unchanged seconds and fractions', () => {
  const original = '2026-12-05T13:20:47.123456Z'
  assert.equal(toQuizDeadlineInput(original), '2026-12-05T20:20')
  assert.equal(resolveQuizDeadline('2026-12-05T20:20', original), original)
  assert.equal(resolveQuizDeadline('2026-12-06T00:00', original), '2026-12-05T17:00:00.000Z')
  assert.equal(toQuizDeadlineInput(null), '')
  assert.equal(resolveQuizDeadline('', null), null)
})

test('QZ-11: deadline lock trusts server time and includes the exact old deadline', () => {
  const deadline = '2026-12-05T13:20:00Z'
  assert.equal(isQuizDeadlineLocked({ isLocked: true, deadline, serverTime: deadline }), false)
  assert.equal(isQuizDeadlineLocked({ isLocked: true, deadline, serverTime: '2026-12-05T13:20:00.001Z' }), true)
  assert.equal(isQuizDeadlineLocked({ isLocked: false, deadline, serverTime: '2026-12-06T00:00:00Z' }), false)
  assert.equal(isQuizDeadlineLocked({ isLocked: true, deadline }), true)
})
