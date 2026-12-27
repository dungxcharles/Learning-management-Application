import test from 'node:test'
import assert from 'node:assert/strict'

import {
  CLASS_VIEWS,
  applyClassVisibilityChange,
  createInitialVisibilityState,
  formatDescriptionPreview,
  getSessionScopeKey,
  getVisibleClasses,
  partitionClasses,
  shouldAcceptVisibilityResponse,
} from '../src/services/classVisibility.js'

test('partitionClasses separates Active and Hidden classes while preserving order', () => {
  const input = [
    { id: 10, name: 'Algorithms', hidden: false },
    { id: 11, name: 'Operating Systems', hidden: true },
    { id: 12, name: 'Databases' },
    { id: 13, name: 'Networks', hidden: true },
  ]

  const result = partitionClasses(input)
  assert.equal(result.totalCount, 4)
  assert.equal(result.activeCount, 2)
  assert.equal(result.hiddenCount, 2)
  assert.deepEqual(
    result.active.map((c) => [c.id, c.hidden]),
    [[10, false], [12, false]],
  )
  assert.deepEqual(
    result.hidden.map((c) => [c.id, c.hidden]),
    [[11, true], [13, true]],
  )
})

test('applyClassVisibilityChange toggles Hide and Unhide immutably and getVisibleClasses follows selected view', () => {
  const initial = [
    { id: 1, name: 'Class A', hidden: false },
    { id: 2, name: 'Class B', hidden: false },
  ]

  const afterHide = applyClassVisibilityChange(initial, '1', true)
  assert.equal(initial[0].hidden, false, 'original list must not be mutated')
  assert.deepEqual(
    getVisibleClasses(afterHide, CLASS_VIEWS.ACTIVE).map((c) => c.id),
    [2],
  )
  assert.deepEqual(
    getVisibleClasses(afterHide, CLASS_VIEWS.HIDDEN).map((c) => c.id),
    [1],
  )

  const afterUnhide = applyClassVisibilityChange(afterHide, 1, false)
  assert.deepEqual(
    getVisibleClasses(afterUnhide, CLASS_VIEWS.ACTIVE).map((c) => c.id),
    [1, 2],
  )
  assert.deepEqual(getVisibleClasses(afterUnhide, CLASS_VIEWS.HIDDEN), [])
})

test('switching accounts resets visibility state and rejects stale responses from previous session', () => {
  const studentOne = { id: 101, role: 'STUDENT' }
  const studentTwo = { id: 202, role: 'STUDENT' }
  const scopeOne = getSessionScopeKey(studentOne)
  const scopeTwo = getSessionScopeKey(studentTwo)

  assert.notEqual(scopeOne, scopeTwo)
  assert.equal(getSessionScopeKey(null), '')

  const freshState = createInitialVisibilityState(studentTwo)
  assert.equal(freshState.scopeKey, scopeTwo)
  assert.equal(freshState.view, CLASS_VIEWS.ACTIVE)
  assert.deepEqual(freshState.classes, [])
  assert.deepEqual(freshState.pendingIds, [])

  // Response from Student 1 arriving after Student 2 logged in must be rejected.
  assert.equal(shouldAcceptVisibilityResponse(scopeTwo, scopeOne, 1, 1), false)
  // Superseded sequence within same session must also be rejected.
  assert.equal(shouldAcceptVisibilityResponse(scopeTwo, scopeTwo, 1, 2), false)
  // Current session + latest sequence is accepted.
  assert.equal(shouldAcceptVisibilityResponse(scopeTwo, scopeTwo, 2, 2), true)
  // Logged-out empty scope rejects everything.
  assert.equal(shouldAcceptVisibilityResponse('', scopeOne, 1, 1), false)
})

test('formatDescriptionPreview collapses blank descriptions and normalizes whitespace safely', () => {
  assert.equal(formatDescriptionPreview(null), '')
  assert.equal(formatDescriptionPreview(undefined), '')
  assert.equal(formatDescriptionPreview('   \n\t  '), '')
  assert.equal(
    formatDescriptionPreview('  First line\n   second   line  '),
    'First line second line',
  )
  const unbroken = 'D'.repeat(200)
  assert.equal(formatDescriptionPreview(unbroken), unbroken)
})
