import test from 'node:test'
import assert from 'node:assert/strict'
import { canDismissModal, getFocusRecovery, getTabTarget } from '../src/components/modalBehavior.js'

test('KT-003: a modal cannot be dismissed while its request is running', () => {
  assert.equal(canDismissModal({ busy: false }), true)
  assert.equal(canDismissModal(), true)
  assert.equal(canDismissModal({ busy: true }), false)
  assert.equal(canDismissModal({ busy: false, isComposing: true }), false)
})

test('KT-012: Tab wraps only at the edges and lets the browser move focus in between', () => {
  const at = (index, backward) => getTabTarget({ count: 4, index, backward })
  assert.deepEqual([0, 1, 2, 3].map((i) => at(i, false)), [null, null, null, 0])
  assert.deepEqual([0, 1, 2, 3].map((i) => at(i, true)), [3, null, null, null])
  assert.equal(getTabTarget({ count: 1, index: 0 }), 0)
  assert.equal(getTabTarget({ count: 1, index: 0, backward: true }), 0)
})

test('KT-012: Tab brings focus back when it is outside, on the dialog itself, or nothing is focusable', () => {
  assert.equal(getTabTarget({ count: 3, inside: false }), 0)
  assert.equal(getTabTarget({ count: 3, inside: false, backward: true }), 2)
  // Dialog container focused while busy ends: forward is native, backward would leave the modal.
  assert.equal(getTabTarget({ count: 3, preceding: 0 }), null)
  assert.equal(getTabTarget({ count: 3, preceding: 0, backward: true }), 2)
  // An element that is focused but not in the list, for example a disabled button in Firefox.
  assert.equal(getTabTarget({ count: 3, preceding: 3 }), 0)
  assert.equal(getTabTarget({ count: 3, preceding: 2, backward: true }), null)
  assert.equal(getTabTarget({ count: 0 }), -1)
})

test('KT-012: focus is parked on the dialog while busy and then returns to the button that was used', () => {
  assert.equal(getFocusRecovery({ focusUsable: true }), 'keep')
  assert.equal(getFocusRecovery({ busy: true, focusUsable: false }), 'dialog')
  assert.equal(getFocusRecovery({ busy: true, focusUsable: true, parked: true }), 'keep')
  assert.equal(getFocusRecovery({ focusUsable: true, parked: true, previousUsable: true }), 'previous')
  assert.equal(getFocusRecovery({ focusUsable: true, parked: true }), 'first')
  assert.equal(getFocusRecovery({ focusUsable: false }), 'first')
})
