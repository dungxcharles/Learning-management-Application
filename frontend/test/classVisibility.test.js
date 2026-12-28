import test from 'node:test'
import assert from 'node:assert/strict'

import {
  CLASS_ERROR_ACTIONS,
  CLASS_VIEWS,
  applyClassVisibilityChange,
  createInitialVisibilityState,
  formatDescriptionPreview,
  getSessionScopeKey,
  getVisibleClasses,
  mapClassActionError,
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

const VIETNAMESE_CHAR_RE = /[àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]/i

test('mapClassActionError maps 409 CLASS_NOT_EMPTY and MEMBER_HAS_ACTIVITY to 100% English', () => {
  const deleteErr = {
    status: 409,
    code: 'CLASS_NOT_EMPTY',
    message: 'Không thể xóa lớp vì còn 2 thành viên; còn 1 tài liệu',
  }
  const deleteMsg = mapClassActionError(deleteErr, CLASS_ERROR_ACTIONS.DELETE_CLASS)
  assert.equal(
    deleteMsg,
    'Cannot delete this class because it still has members, documents, quizzes, or assignments.',
  )
  assert.equal(VIETNAMESE_CHAR_RE.test(deleteMsg), false)

  const leaveErr = {
    status: 409,
    code: 'MEMBER_HAS_ACTIVITY',
    message: 'Thành viên đã có Quiz Attempt hoặc Assignment Submission trong lớp này',
  }
  const leaveMsg = mapClassActionError(leaveErr, CLASS_ERROR_ACTIONS.LEAVE_CLASS)
  assert.equal(
    leaveMsg,
    'You cannot leave this class because you already have quiz attempts or assignment submissions.',
  )
  assert.equal(VIETNAMESE_CHAR_RE.test(leaveMsg), false)

  const removeMsg = mapClassActionError(leaveErr, CLASS_ERROR_ACTIONS.REMOVE_MEMBER)
  assert.equal(
    removeMsg,
    'Cannot remove this student because they already have quiz attempts or assignment submissions in this class.',
  )
  assert.equal(VIETNAMESE_CHAR_RE.test(removeMsg), false)
})

test('mapClassActionError maps 400, 403, 404, network, and unknown errors without leaking Vietnamese text', () => {
  const badNameMsg = mapClassActionError(
    {
      status: 400,
      code: 'VALIDATION_ERROR',
      message: 'Dữ liệu không hợp lệ',
      fieldErrors: { name: 'Tên lớp không được để trống' },
    },
    CLASS_ERROR_ACTIONS.UPDATE_CLASS,
  )
  assert.equal(badNameMsg, 'Please enter a valid class name (1–150 characters).')
  assert.equal(VIETNAMESE_CHAR_RE.test(badNameMsg), false)

  const badDescMsg = mapClassActionError(
    {
      status: 400,
      code: 'VALIDATION_ERROR',
      message: 'Dữ liệu không hợp lệ',
      fieldErrors: { description: 'Mô tả quá dài' },
    },
    CLASS_ERROR_ACTIONS.UPDATE_CLASS,
  )
  assert.equal(badDescMsg, 'Class description is invalid or exceeds the allowed length.')
  assert.equal(VIETNAMESE_CHAR_RE.test(badDescMsg), false)

  const forbiddenMsg = mapClassActionError(
    { status: 403, code: 'FORBIDDEN', message: 'Bạn không có quyền truy cập' },
    CLASS_ERROR_ACTIONS.LOAD_MEMBERS,
  )
  assert.equal(forbiddenMsg, 'You do not have permission to view the class roster.')
  assert.equal(VIETNAMESE_CHAR_RE.test(forbiddenMsg), false)

  const notFoundMsg = mapClassActionError(
    { status: 404, code: 'NOT_FOUND', message: 'Không tìm thấy thành viên' },
    CLASS_ERROR_ACTIONS.REMOVE_MEMBER,
  )
  assert.equal(notFoundMsg, 'This student is no longer enrolled in the class.')
  assert.equal(VIETNAMESE_CHAR_RE.test(notFoundMsg), false)

  const networkMsg = mapClassActionError(
    { code: 'ERR_NETWORK', message: 'Lỗi mạng không xác định' },
    CLASS_ERROR_ACTIONS.LOAD_CLASS,
  )
  assert.equal(networkMsg, 'Unable to reach the server. Please check your connection and try again.')
  assert.equal(VIETNAMESE_CHAR_RE.test(networkMsg), false)

  const fallbackMsg = mapClassActionError(
    { status: 500, message: 'Lỗi hệ thống nghiêm trọng từ backend' },
    CLASS_ERROR_ACTIONS.DELETE_CLASS,
  )
  assert.equal(fallbackMsg, 'Failed to delete class. Please try again.')
  assert.equal(VIETNAMESE_CHAR_RE.test(fallbackMsg), false)
})
