import test from 'node:test'
import assert from 'node:assert/strict'
import { confirmUnsavedLeave, registerUnsavedLeaveGuard } from '../src/hooks/unsavedChangesRegistry.js'
import { formatDateTimeGmt7 } from '../src/utils/dateTime.js'

test('QA-11: confirmUnsavedLeave proceeds immediately when no unsaved guard is registered', () => {
  let called = false
  confirmUnsavedLeave(() => { called = true })
  assert.equal(called, true)
})

test('QA-11: confirmUnsavedLeave holds sign-out/switch until active guard confirms or stays', () => {
  let proceeded = 0
  let pending = null
  const unregister = registerUnsavedLeaveGuard((leave) => { pending = leave })
  try {
    confirmUnsavedLeave(() => { proceeded += 1 })
    assert.equal(proceeded, 0, 'action must pause while unsaved guard asks confirmation')
    assert.equal(typeof pending, 'function')

    // User clicks Discard -> action proceeds
    pending()
    assert.equal(proceeded, 1)
  } finally {
    unregister()
  }

  // After unregister, action runs immediately again
  confirmUnsavedLeave(() => { proceeded += 1 })
  assert.equal(proceeded, 2)
})

test('QA-03: formatDateTimeGmt7 formats joinedAt in fixed GMT+7 regardless of host timezone', () => {
  // 2026-12-29T17:30:00Z == 2026-12-30 00:30 GMT+7 (crosses midnight in GMT+7!)
  assert.equal(formatDateTimeGmt7('2026-12-29T17:30:00Z'), '30/12/2026 00:30')
  assert.equal(formatDateTimeGmt7('2026-01-05T02:05:00Z'), '05/01/2026 09:05')
  assert.equal(formatDateTimeGmt7(null), '—')
})
