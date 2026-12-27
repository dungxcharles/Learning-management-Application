import test from 'node:test'
import assert from 'node:assert/strict'
import {
  NOTIFICATION_TARGET_KINDS,
  NOTIFICATION_TYPES,
  UNAVAILABLE_TITLE,
  applyMarkAllReadResult,
  applyMarkReadResult,
  buildNotificationAriaLabel,
  buildNotificationTargetPath,
  executeMarkAllReadFlow,
  executeNotificationOpenFlow,
  formatScoreValue,
  isAbortError,
  mapNotificationActionError,
  markNotificationUnavailable,
  mergeNotificationPages,
  normalizeNotificationItem,
  normalizeNotificationListResponse,
  normalizeNotificationReadAllResponse,
} from '../src/services/notificationData.js'

const ts = (sec) => `2026-12-20T15:40:${String(sec).padStart(2, '0')}.123456Z`

test('NOTI-01/02/03: maps all five backend notification types with English labels and safe target routes', () => {
  const payload = {
    unreadCount: 5,
    nextCursor: 'opaque-cursor-v1',
    serverTime: ts(59),
    items: [
      {
        id: 15,
        type: 'ASSIGNMENT_GRADE_UPDATED',
        occurredAt: ts(50),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Assignment 1',
        className: 'Class A',
        target: { kind: 'ASSIGNMENT', classId: 10, resourceId: 30 },
        scoreBefore: 8,
        scoreAfter: 0,
      },
      {
        id: 14,
        type: 'ASSIGNMENT_GRADED',
        occurredAt: ts(40),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Assignment 1',
        className: 'Class A',
        target: { kind: 'ASSIGNMENT', classId: 10, resourceId: 30 },
        scoreBefore: null,
        scoreAfter: 0,
      },
      {
        id: 13,
        type: 'ASSIGNMENT_PUBLISHED',
        occurredAt: ts(30),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Assignment 1',
        className: 'Class A',
        target: { kind: 'ASSIGNMENT', classId: 10, resourceId: 30 },
        scoreBefore: null,
        scoreAfter: null,
      },
      {
        id: 12,
        type: 'QUIZ_PUBLISHED',
        occurredAt: ts(20),
        readAt: ts(25),
        read: true,
        targetState: 'AVAILABLE',
        title: 'Quiz 1',
        className: 'Class A',
        target: { kind: 'QUIZ', classId: 10, resourceId: 20 },
        scoreBefore: null,
        scoreAfter: null,
      },
      {
        id: 11,
        type: 'DOCUMENT_UPLOADED',
        occurredAt: ts(10),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Lecture Notes',
        className: 'Class A',
        target: { kind: 'DOCUMENT', classId: 10, resourceId: 5 },
        scoreBefore: null,
        scoreAfter: null,
      },
    ],
  }

  const normalized = normalizeNotificationListResponse(payload)
  assert.equal(normalized.unreadCount, 5)
  assert.equal(normalized.nextCursor, 'opaque-cursor-v1')
  assert.equal(normalized.items.length, 5)

  assert.deepEqual(
    normalized.items.map((item) => item.badge),
    ['Grade Updated', 'Graded', 'Assignment', 'Quiz', 'Document']
  )
  assert.deepEqual(
    normalized.items.map((item) => item.targetPath),
    [
      '/classes/10/assignments?assignmentId=30',
      '/classes/10/assignments?assignmentId=30',
      '/classes/10/assignments?assignmentId=30',
      '/classes/10/quizzes?quizId=20',
      '/classes/10/documents?documentId=5',
    ]
  )
  assert.equal(normalized.items[0].scoreText, 'Score updated: 8/10 → 0/10')
  assert.equal(normalized.items[1].scoreText, 'Score: 0/10')
  assert.equal(normalized.items[2].scoreText, null)
  assert.equal(normalized.items[3].read, true)
  assert.equal(normalized.items[4].read, false)
})

test('NOTI-03: distinguishes numeric 0 from null/undefined and preserves 0 -> 8 -> 0 as three separate items', () => {
  assert.equal(formatScoreValue(0), '0/10')
  assert.equal(formatScoreValue('0.00'), '0/10')
  assert.equal(formatScoreValue(8.0), '8/10')
  assert.equal(formatScoreValue(7.5), '7.5/10')
  assert.equal(formatScoreValue(null), null)
  assert.equal(formatScoreValue(undefined), null)
  assert.equal(formatScoreValue(''), null)

  const sequence = normalizeNotificationListResponse({
    unreadCount: 3,
    nextCursor: null,
    serverTime: ts(50),
    items: [
      {
        id: 103,
        type: 'ASSIGNMENT_GRADE_UPDATED',
        occurredAt: ts(30),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Homework 1',
        className: 'Class A',
        target: { kind: 'ASSIGNMENT', classId: 1, resourceId: 2 },
        scoreBefore: 8.0,
        scoreAfter: 0.0,
      },
      {
        id: 102,
        type: 'ASSIGNMENT_GRADE_UPDATED',
        occurredAt: ts(20),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Homework 1',
        className: 'Class A',
        target: { kind: 'ASSIGNMENT', classId: 1, resourceId: 2 },
        scoreBefore: 0.0,
        scoreAfter: 8.0,
      },
      {
        id: 101,
        type: 'ASSIGNMENT_GRADED',
        occurredAt: ts(10),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Homework 1',
        className: 'Class A',
        target: { kind: 'ASSIGNMENT', classId: 1, resourceId: 2 },
        scoreBefore: null,
        scoreAfter: 0.0,
      },
    ],
  })

  assert.equal(sequence.items.length, 3)
  assert.deepEqual(
    sequence.items.map((x) => x.scoreText),
    [
      'Score updated: 8/10 → 0/10',
      'Score updated: 0/10 → 8/10',
      'Score: 0/10',
    ]
  )
  assert.equal(sequence.items[2].scoreBefore, null)
  assert.equal(sequence.items[2].scoreAfter, 0)
})

test('NOTI-10 masking: UNAVAILABLE item forces generic title and strips className, target, and scores', () => {
  const masked = normalizeNotificationItem({
    id: 77,
    type: 'ASSIGNMENT_GRADE_UPDATED',
    occurredAt: ts(12),
    readAt: null,
    read: false,
    targetState: 'UNAVAILABLE',
    title: 'Secret Assignment Title',
    className: 'Secret Class',
    target: { kind: 'ASSIGNMENT', classId: 9, resourceId: 4 },
    scoreBefore: 5,
    scoreAfter: 9,
  })

  assert.equal(masked.unavailable, true)
  assert.equal(masked.targetState, 'UNAVAILABLE')
  assert.equal(masked.title, UNAVAILABLE_TITLE)
  assert.equal(masked.className, null)
  assert.equal(masked.target, null)
  assert.equal(masked.targetPath, null)
  assert.equal(masked.scoreBefore, null)
  assert.equal(masked.scoreAfter, null)
  assert.equal(masked.scoreText, null)
})

test('Target route builder accepts valid enum/ids and rejects arbitrary URLs or invalid IDs', () => {
  assert.equal(
    buildNotificationTargetPath({ kind: 'DOCUMENT', classId: 4, resourceId: 99 }),
    '/classes/4/documents?documentId=99'
  )
  assert.equal(
    buildNotificationTargetPath({ kind: 'QUIZ', classId: 4, resourceId: 12 }),
    '/classes/4/quizzes?quizId=12'
  )
  assert.equal(
    buildNotificationTargetPath({ kind: 'ASSIGNMENT', classId: 4, resourceId: 18 }),
    '/classes/4/assignments?assignmentId=18'
  )

  assert.equal(buildNotificationTargetPath(null), null)
  assert.equal(buildNotificationTargetPath({ kind: 'URL', classId: 1, resourceId: 2 }), null)
  assert.equal(buildNotificationTargetPath({ kind: 'DOCUMENT', classId: 0, resourceId: 2 }), null)
  assert.equal(buildNotificationTargetPath({ kind: 'DOCUMENT', classId: -1, resourceId: 2 }), null)
  assert.equal(buildNotificationTargetPath({ kind: 'DOCUMENT', classId: '1/../../admin', resourceId: 2 }), null)
  assert.equal(buildNotificationTargetPath({ kind: 'ASSIGNMENT', classId: 1, resourceId: 'https://evil.example' }), null)
})

test('mergeNotificationPages preserves distinct IDs with identical title/timestamp and avoids duplicate IDs', () => {
  const first = normalizeNotificationItem({
    id: 20,
    type: 'DOCUMENT_UPLOADED',
    occurredAt: ts(10),
    readAt: null,
    read: false,
    targetState: 'AVAILABLE',
    title: 'Same Title',
    className: 'Class A',
    target: { kind: 'DOCUMENT', classId: 1, resourceId: 2 },
  })
  const second = normalizeNotificationItem({
    id: 19,
    type: 'DOCUMENT_UPLOADED',
    occurredAt: ts(10),
    readAt: null,
    read: false,
    targetState: 'AVAILABLE',
    title: 'Same Title',
    className: 'Class A',
    target: { kind: 'DOCUMENT', classId: 1, resourceId: 3 },
  })

  const merged = mergeNotificationPages([first], [first, second])
  assert.deepEqual(merged.map((x) => x.id), [20, 19])
})

test('applyMarkReadResult updates only target item and decrements unreadCount idempotently', () => {
  const initial = normalizeNotificationListResponse({
    unreadCount: 2,
    nextCursor: null,
    serverTime: ts(30),
    items: [
      {
        id: 2,
        type: 'DOCUMENT_UPLOADED',
        occurredAt: ts(20),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Doc 2',
        className: 'Class A',
        target: { kind: 'DOCUMENT', classId: 1, resourceId: 2 },
      },
      {
        id: 1,
        type: 'DOCUMENT_UPLOADED',
        occurredAt: ts(10),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Doc 1',
        className: 'Class A',
        target: { kind: 'DOCUMENT', classId: 1, resourceId: 1 },
      },
    ],
  })

  const afterFirst = applyMarkReadResult(initial, { id: 2, readAt: ts(25), read: true })
  assert.equal(afterFirst.unreadCount, 1)
  assert.equal(afterFirst.items[0].read, true)
  assert.equal(afterFirst.items[0].readAt, ts(25))
  assert.equal(afterFirst.items[1].read, false)
  assert.equal(afterFirst.items[1].readAt, null)

  // Repeat mark-read on already read item keeps unreadCount at 1
  const afterRepeat = applyMarkReadResult(afterFirst, { id: 2, readAt: ts(25), read: true })
  assert.equal(afterRepeat.unreadCount, 1)
})

test('malformed API payloads throw explicitly instead of turning into false Empty', () => {
  assert.throws(() => normalizeNotificationListResponse(null))
  assert.throws(() => normalizeNotificationListResponse({ items: 'bad', unreadCount: 0 }))
  assert.throws(() => normalizeNotificationListResponse({ items: [], unreadCount: -1 }))
  assert.throws(() => normalizeNotificationItem({ id: 1, type: 'UNKNOWN', occurredAt: ts(1), targetState: 'AVAILABLE' }))
  assert.throws(() => normalizeNotificationItem({ id: 1, type: 'DOCUMENT_UPLOADED', occurredAt: 'not-a-date', targetState: 'AVAILABLE' }))
})

test('NOTI-09: PATCH /read failure keeps read state unchanged and returns English retryable error without leaking Vietnamese', async () => {
  const item = normalizeNotificationItem({
    id: 41,
    type: 'DOCUMENT_UPLOADED',
    occurredAt: ts(10),
    readAt: null,
    read: false,
    targetState: 'AVAILABLE',
    title: 'Architecture Overview',
    className: 'Web Architecture 301',
    target: { kind: 'DOCUMENT', classId: 1, resourceId: 2 },
  })
  let readSavedCalled = false
  let targetCalled = false

  const outcome = await executeNotificationOpenFlow({
    item,
    markAsRead: async () => {
      const err = new Error('Lỗi kết nối máy chủ')
      err.status = 500
      throw err
    },
    resolveTarget: async () => {
      targetCalled = true
      return { kind: 'DOCUMENT', classId: 1, resourceId: 2 }
    },
    onReadSaved: () => {
      readSavedCalled = true
    },
  })

  assert.equal(outcome.status, 'READ_ERROR')
  assert.equal(outcome.readResult, null)
  assert.equal(readSavedCalled, false)
  assert.equal(targetCalled, false)
  assert.equal(outcome.error.retryable, true)
  assert.equal(outcome.error.message, 'Could not mark this notification as read. Please try again.')
  assert.equal(/[^\x00-\x7F]/.test(outcome.error.message), false)
})

test('NOTI-10 (404): PATCH /read succeeds then GET /target 404 preserves read state, masks UNAVAILABLE, and maps English message', async () => {
  let state = normalizeNotificationListResponse({
    unreadCount: 2,
    nextCursor: null,
    serverTime: ts(30),
    items: [
      {
        id: 51,
        type: 'DOCUMENT_UPLOADED',
        occurredAt: ts(20),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Temporary Handout',
        className: 'Web Architecture 301',
        target: { kind: 'DOCUMENT', classId: 1, resourceId: 9 },
      },
      {
        id: 50,
        type: 'QUIZ_PUBLISHED',
        occurredAt: ts(10),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Quiz 1',
        className: 'Web Architecture 301',
        target: { kind: 'QUIZ', classId: 1, resourceId: 3 },
      },
    ],
  })

  const outcome = await executeNotificationOpenFlow({
    item: state.items[0],
    markAsRead: async (id) => ({ id, readAt: ts(25), read: true }),
    resolveTarget: async () => {
      const err = new Error('Nội dung không tồn tại')
      err.status = 404
      throw err
    },
    onReadSaved: (res) => {
      state = applyMarkReadResult(state, res)
    },
  })

  assert.equal(outcome.status, 'TARGET_ERROR')
  assert.equal(outcome.error.code, 'TARGET_NOT_FOUND')
  assert.equal(outcome.error.markUnavailable, true)
  assert.equal(outcome.error.message, 'This content is no longer available.')
  assert.equal(/[^\x00-\x7F]/.test(outcome.error.message), false)

  state = markNotificationUnavailable(state, 51)
  assert.equal(state.unreadCount, 1)
  assert.equal(state.items[0].read, true)
  assert.equal(state.items[0].readAt, ts(25))
  assert.equal(state.items[0].unavailable, true)
  assert.equal(state.items[0].title, UNAVAILABLE_TITLE)
  assert.equal(state.items[0].className, null)
  assert.equal(state.items[0].target, null)
  assert.equal(state.items[1].read, false)
})

test('NOTI-10 (403): lost class access preserves saved read state, masks UNAVAILABLE, and returns pure English 403 message', async () => {
  let state = normalizeNotificationListResponse({
    unreadCount: 1,
    nextCursor: null,
    serverTime: ts(30),
    items: [
      {
        id: 61,
        type: 'ASSIGNMENT_GRADED',
        occurredAt: ts(20),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Secret Lab',
        className: 'Restricted Class',
        target: { kind: 'ASSIGNMENT', classId: 2, resourceId: 7 },
        scoreBefore: null,
        scoreAfter: 9,
      },
    ],
  })

  const outcome = await executeNotificationOpenFlow({
    item: state.items[0],
    markAsRead: async (id) => ({ id, readAt: ts(26), read: true }),
    resolveTarget: async () => {
      const err = new Error('Bạn không có quyền truy cập nội dung này')
      err.status = 403
      throw err
    },
    onReadSaved: (res) => {
      state = applyMarkReadResult(state, res)
    },
  })

  assert.equal(outcome.status, 'TARGET_ERROR')
  assert.equal(outcome.error.code, 'TARGET_FORBIDDEN')
  assert.equal(outcome.error.markUnavailable, true)
  assert.equal(outcome.error.message, 'You no longer have permission to view this content.')
  assert.equal(/[^\x00-\x7F]/.test(outcome.error.message), false)

  state = markNotificationUnavailable(state, 61)
  assert.equal(state.unreadCount, 0)
  assert.equal(state.items[0].read, true)
  assert.equal(state.items[0].title, UNAVAILABLE_TITLE)
  assert.equal(state.items[0].scoreAfter, null)
  assert.equal(state.items[0].scoreText, null)
})

test('NOTI-10 (200 & 500): valid target navigates safely; 5xx target failure keeps read state without falsely masking unavailable', async () => {
  const item = normalizeNotificationItem({
    id: 71,
    type: 'QUIZ_PUBLISHED',
    occurredAt: ts(15),
    readAt: null,
    read: false,
    targetState: 'AVAILABLE',
    title: 'Architecture Quiz 1',
    className: 'Web Architecture 301',
    target: { kind: 'QUIZ', classId: 3, resourceId: 12 },
  })
  assert.equal(
    buildNotificationAriaLabel(item),
    'Quiz, Unread, Architecture Quiz 1, in Web Architecture 301'
  )

  const okOutcome = await executeNotificationOpenFlow({
    item,
    markAsRead: async (id) => ({ id, readAt: ts(20), read: true }),
    resolveTarget: async () => ({ kind: 'QUIZ', classId: 3, resourceId: 12, targetPath: '/classes/3/quizzes?quizId=12' }),
  })
  assert.equal(okOutcome.status, 'NAVIGATE')
  assert.equal(okOutcome.targetPath, '/classes/3/quizzes?quizId=12')

  const netErr = mapNotificationActionError({ status: 503, message: 'Dịch vụ tạm thời gián đoạn' }, 'target')
  assert.equal(netErr.markUnavailable, false)
  assert.equal(netErr.retryable, true)
  assert.equal(/[^\x00-\x7F]/.test(netErr.message), false)
})

test('NAV-04: stale session guard drops delayed markRead/resolveTarget responses when account changes mid-flight', async () => {
  const item = normalizeNotificationItem({
    id: 81,
    type: 'DOCUMENT_UPLOADED',
    occurredAt: ts(15),
    readAt: null,
    read: false,
    targetState: 'AVAILABLE',
    title: 'Doc 1',
    className: 'Class A',
    target: { kind: 'DOCUMENT', classId: 1, resourceId: 1 },
  })
  let switched = false
  let saved = false

  const outcome = await executeNotificationOpenFlow({
    item,
    markAsRead: async (id) => {
      switched = true
      return { id, readAt: ts(22), read: true }
    },
    resolveTarget: async () => ({ kind: 'DOCUMENT', classId: 1, resourceId: 1 }),
    onReadSaved: () => {
      saved = true
    },
    isStale: () => switched,
  })

  assert.equal(outcome.status, 'STALE')
  assert.equal(saved, false)
})

test('NOTI-13: list network/500/503/malformed errors map to retryable English error and never turn into Empty', () => {
  const err500 = Object.assign(new Error('Lỗi hệ thống nội bộ'), { status: 500 })
  const err503 = Object.assign(new Error('Dịch vụ tạm gián đoạn'), { status: 503 })
  const errNet = new Error('Network Error')

  for (const err of [err500, err503, errNet]) {
    const mapped = mapNotificationActionError(err, 'list')
    assert.equal(mapped.code, 'LIST_FAILED')
    assert.equal(mapped.retryable, true)
    assert.equal(mapped.message, 'Unable to load notifications. Please try again.')
    assert.equal(/[^\x00-\x7F]/.test(mapped.message), false)
  }

  assert.throws(() => normalizeNotificationListResponse(null))
  assert.throws(() => normalizeNotificationListResponse({ items: 'bad', unreadCount: 0 }))
})

test('NOTI-11: valid Teacher 200 empty response normalizes cleanly as empty with zero unread', () => {
  const normalized = normalizeNotificationListResponse({
    items: [],
    unreadCount: 0,
    nextCursor: null,
    serverTime: ts(45),
  })
  assert.deepEqual(normalized.items, [])
  assert.equal(normalized.unreadCount, 0)
  assert.equal(normalized.nextCursor, null)
  assert.equal(normalized.serverTime, ts(45))
})

test('NOTI-13 & NAV-04: aborted or stale failures during account switch are ignored cleanly', async () => {
  assert.equal(isAbortError(Object.assign(new Error('aborted'), { name: 'AbortError' })), true)
  assert.equal(isAbortError(Object.assign(new Error('canceled'), { name: 'CanceledError', code: 'ERR_CANCELED' })), true)
  assert.equal(isAbortError(new Error('Network Error')), false)

  const item = normalizeNotificationItem({
    id: 92,
    type: 'QUIZ_PUBLISHED',
    occurredAt: ts(12),
    readAt: null,
    read: false,
    targetState: 'AVAILABLE',
    title: 'Cloud Quiz 1',
    className: 'Cloud Systems 302',
    target: { kind: 'QUIZ', classId: 1, resourceId: 1 },
  })
  let switched = false
  const outcome = await executeNotificationOpenFlow({
    item,
    markAsRead: async () => {
      switched = true
      throw Object.assign(new Error('canceled'), { name: 'CanceledError', code: 'ERR_CANCELED' })
    },
    resolveTarget: async () => ({ kind: 'QUIZ', classId: 1, resourceId: 1 }),
    isStale: () => switched,
  })
  assert.equal(outcome.status, 'STALE')
  assert.equal(outcome.readResult, null)
})

test('PB-05 (AC-PB-NOTI-01): supports Teacher ASSIGNMENT_SUBMITTED and CLASS_MEMBER_JOINED with English copy, CLASS -> members route, and UNAVAILABLE masking', () => {
  assert.equal(NOTIFICATION_TYPES.length, 7)
  assert.equal(NOTIFICATION_TYPES.includes('ASSIGNMENT_SUBMITTED'), true)
  assert.equal(NOTIFICATION_TYPES.includes('CLASS_MEMBER_JOINED'), true)
  assert.equal(NOTIFICATION_TARGET_KINDS.includes('CLASS'), true)

  const list = normalizeNotificationListResponse({
    unreadCount: 2,
    nextCursor: null,
    serverTime: ts(59),
    items: [
      {
        id: 202,
        type: 'ASSIGNMENT_SUBMITTED',
        occurredAt: ts(45),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Assignment 1',
        className: 'Class A',
        target: { kind: 'ASSIGNMENT', classId: 10, resourceId: 30 },
        scoreBefore: null,
        scoreAfter: null,
      },
      {
        id: 201,
        type: 'CLASS_MEMBER_JOINED',
        occurredAt: ts(40),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Student One',
        className: 'Class A',
        target: { kind: 'CLASS', classId: 10, resourceId: 10 },
        scoreBefore: null,
        scoreAfter: null,
      },
      {
        id: 200,
        type: 'CLASS_MEMBER_JOINED',
        occurredAt: ts(30),
        readAt: ts(35),
        read: true,
        targetState: 'UNAVAILABLE',
        title: 'Should Be Masked',
        className: 'Deleted Class',
        target: { kind: 'CLASS', classId: 99, resourceId: 99 },
        scoreBefore: null,
        scoreAfter: null,
      },
    ],
  })

  assert.equal(list.items[0].badge, 'Submission')
  assert.equal(list.items[0].summary, 'Student submitted assignment')
  assert.equal(list.items[0].asset, 'nav-assignments')
  assert.equal(list.items[0].targetPath, '/classes/10/assignments?assignmentId=30')
  assert.equal(/[^\x00-\x7F]/.test(list.items[0].badge + list.items[0].summary), false)

  assert.equal(list.items[1].badge, 'New Member')
  assert.equal(list.items[1].summary, 'Student joined class')
  assert.equal(list.items[1].asset, 'nav-members')
  assert.equal(list.items[1].targetPath, '/classes/10/members')
  assert.equal(/[^\x00-\x7F]/.test(list.items[1].badge + list.items[1].summary), false)

  assert.equal(list.items[2].unavailable, true)
  assert.equal(list.items[2].title, UNAVAILABLE_TITLE)
  assert.equal(list.items[2].className, null)
  assert.equal(list.items[2].target, null)
  assert.equal(list.items[2].targetPath, null)
  assert.equal(list.items[2].read, true)
  assert.equal(list.items[2].readAt, ts(35))

  // Safe CLASS route validation rejects invalid classId / resourceId
  assert.equal(buildNotificationTargetPath({ kind: 'CLASS', classId: 10, resourceId: 10 }), '/classes/10/members')
  assert.equal(buildNotificationTargetPath({ kind: 'CLASS', classId: 0, resourceId: 10 }), null)
  assert.equal(buildNotificationTargetPath({ kind: 'CLASS', classId: 10, resourceId: 0 }), null)
  assert.equal(buildNotificationTargetPath({ kind: 'CLASS', classId: '10/evil', resourceId: 10 }), null)
})

test('PB-05 (AC-PB-NOTI-02): normalizeNotificationReadAllResponse and applyMarkAllReadResult preserve prior readAt and zero unreadCount', () => {
  const readAll = normalizeNotificationReadAllResponse({
    updatedCount: 2,
    unreadCount: 0,
    serverTime: ts(55),
  })
  assert.deepEqual(readAll, { updatedCount: 2, unreadCount: 0, serverTime: ts(55) })

  assert.throws(() => normalizeNotificationReadAllResponse(null))
  assert.throws(() => normalizeNotificationReadAllResponse({ updatedCount: -1, unreadCount: 0 }))
  assert.throws(() => normalizeNotificationReadAllResponse({ updatedCount: 1, unreadCount: -1 }))

  const initial = normalizeNotificationListResponse({
    unreadCount: 2,
    nextCursor: null,
    serverTime: ts(40),
    items: [
      {
        id: 303,
        type: 'DOCUMENT_UPLOADED',
        occurredAt: ts(30),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Unread 2',
        className: 'Class A',
        target: { kind: 'DOCUMENT', classId: 1, resourceId: 3 },
      },
      {
        id: 302,
        type: 'QUIZ_PUBLISHED',
        occurredAt: ts(20),
        readAt: null,
        read: false,
        targetState: 'AVAILABLE',
        title: 'Unread 1',
        className: 'Class A',
        target: { kind: 'QUIZ', classId: 1, resourceId: 2 },
      },
      {
        id: 301,
        type: 'DOCUMENT_UPLOADED',
        occurredAt: ts(10),
        readAt: '2026-12-20T15:40:15.654321Z',
        read: true,
        targetState: 'AVAILABLE',
        title: 'Already Read',
        className: 'Class A',
        target: { kind: 'DOCUMENT', classId: 1, resourceId: 1 },
      },
    ],
  })

  const updated = applyMarkAllReadResult(initial, readAll)
  assert.equal(updated.unreadCount, 0)
  assert.equal(updated.items[0].read, true)
  assert.equal(updated.items[0].readAt, ts(55))
  assert.equal(updated.items[1].read, true)
  assert.equal(updated.items[1].readAt, ts(55))
  // Already-read item preserves its original microsecond readAt unchanged
  assert.equal(updated.items[2].read, true)
  assert.equal(updated.items[2].readAt, '2026-12-20T15:40:15.654321Z')
})

test('PB-05 (AC-PB-NOTI-02): executeMarkAllReadFlow handles unreadCount=0 no-op, 500 error (pure English, state unchanged), stale guard, and success', async () => {
  let called = false
  const noop = await executeMarkAllReadFlow({
    unreadCount: 0,
    markAllAsRead: async () => {
      called = true
      return { updatedCount: 0, unreadCount: 0, serverTime: ts(50) }
    },
  })
  assert.equal(noop.status, 'NOOP')
  assert.equal(called, false)

  const failOutcome = await executeMarkAllReadFlow({
    unreadCount: 3,
    markAllAsRead: async () => {
      const err = new Error('Lỗi hệ thống khi cập nhật')
      err.status = 500
      throw err
    },
  })
  assert.equal(failOutcome.status, 'ERROR')
  assert.equal(failOutcome.result, null)
  assert.equal(failOutcome.error.code, 'MARK_ALL_FAILED')
  assert.equal(failOutcome.error.retryable, true)
  assert.equal(failOutcome.error.message, 'Could not mark all notifications as read. Please try again.')
  assert.equal(/[^\x00-\x7F]/.test(failOutcome.error.message), false)

  let switched = false
  const staleOutcome = await executeMarkAllReadFlow({
    unreadCount: 2,
    markAllAsRead: async () => {
      switched = true
      return { updatedCount: 2, unreadCount: 0, serverTime: ts(51) }
    },
    isStale: () => switched,
  })
  assert.equal(staleOutcome.status, 'STALE')
  assert.equal(staleOutcome.result, null)

  const okOutcome = await executeMarkAllReadFlow({
    unreadCount: 2,
    markAllAsRead: async () => ({ updatedCount: 2, unreadCount: 0, serverTime: ts(52) }),
  })
  assert.equal(okOutcome.status, 'SUCCESS')
  assert.equal(okOutcome.result.updatedCount, 2)
  assert.equal(okOutcome.result.unreadCount, 0)
})
