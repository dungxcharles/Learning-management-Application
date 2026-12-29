import { formatScore } from '../utils/formatScore.js'

/**
 * Pure notification data normalization, score formatting, masking, and safe target routing
 * aligned 1:1 with STAB-06.02 / STAB-10 backend contract.
 */

export const NOTIFICATION_TYPES = Object.freeze([
  'DOCUMENT_UPLOADED',
  'QUIZ_PUBLISHED',
  'ASSIGNMENT_PUBLISHED',
  'ASSIGNMENT_GRADED',
  'ASSIGNMENT_GRADE_UPDATED',
  'ASSIGNMENT_SUBMITTED',
  'CLASS_MEMBER_JOINED',
])

export const NOTIFICATION_TARGET_KINDS = Object.freeze([
  'DOCUMENT',
  'QUIZ',
  'ASSIGNMENT',
  'CLASS',
])

export const NOTIFICATION_TARGET_STATES = Object.freeze([
  'AVAILABLE',
  'UNAVAILABLE',
])

export const UNAVAILABLE_TITLE = 'Content unavailable'

export const NOTIFICATION_TYPE_META = Object.freeze({
  DOCUMENT_UPLOADED: {
    badge: 'Document',
    summary: 'New document uploaded',
    variant: 'info',
    asset: 'nav-documents',
  },
  QUIZ_PUBLISHED: {
    badge: 'Quiz',
    summary: 'New quiz published',
    variant: 'warning',
    asset: 'nav-quizzes',
  },
  ASSIGNMENT_PUBLISHED: {
    badge: 'Assignment',
    summary: 'New assignment published',
    variant: 'accent',
    asset: 'nav-assignments',
  },
  ASSIGNMENT_GRADED: {
    badge: 'Graded',
    summary: 'Assignment graded',
    variant: 'success',
    asset: 'ui-check-circle',
  },
  ASSIGNMENT_GRADE_UPDATED: {
    badge: 'Grade Updated',
    summary: 'Assignment grade updated',
    variant: 'success',
    asset: 'ui-edit',
  },
  ASSIGNMENT_SUBMITTED: {
    badge: 'Submission',
    summary: 'Student submitted assignment',
    variant: 'accent',
    asset: 'nav-assignments',
  },
  CLASS_MEMBER_JOINED: {
    badge: 'New Member',
    summary: 'Student joined class',
    variant: 'info',
    asset: 'nav-members',
  },
})

const TARGET_ROUTE_SEGMENT = Object.freeze({
  DOCUMENT: { segment: 'documents', param: 'documentId' },
  QUIZ: { segment: 'quizzes', param: 'quizId' },
  ASSIGNMENT: { segment: 'assignments', param: 'assignmentId' },
})

function parsePositiveId(value) {
  if (typeof value === 'number') {
    if (!Number.isSafeInteger(value) || value <= 0) return null
    return String(value)
  }
  if (typeof value === 'string') {
    const trimmed = value.trim()
    if (!/^[1-9]\d*$/.test(trimmed)) return null
    return trimmed
  }
  return null
}

function parseOptionalScore(value) {
  if (value === null || value === undefined || value === '') return null
  if (typeof value === 'boolean') return null
  const num = Number(value)
  if (!Number.isFinite(num) || num < 0 || num > 10) return null
  return num
}

/**
 * Formats a score strictly distinguishing 0 from null/undefined.
 * Example: 0 -> "0/10", 8.00 -> "8/10", 7.50 -> "7.5/10", null -> null.
 */
export function formatScoreValue(value) {
  const num = parseOptionalScore(value)
  if (num === null) return null
  return `${formatScore(num)}/10`
}

/**
 * Builds an internal class target route strictly from server-validated enum kind and positive IDs.
 * Never accepts arbitrary redirect URLs.
 */
export function buildNotificationTargetPath(target) {
  if (!target || typeof target !== 'object') return null
  const classId = parsePositiveId(target.classId)
  const resourceId = parsePositiveId(target.resourceId)
  if (!classId || !resourceId) return null
  if (target.kind === 'CLASS') {
    return `/classes/${classId}/members`
  }
  const mapping = TARGET_ROUTE_SEGMENT[target.kind]
  if (!mapping) return null
  return `/classes/${classId}/${mapping.segment}?${mapping.param}=${resourceId}`
}

export function normalizeNotificationItem(raw) {
  if (!raw || typeof raw !== 'object') {
    throw new Error('Invalid notification item payload')
  }
  const idStr = parsePositiveId(raw.id)
  if (!idStr) {
    throw new Error('Invalid notification id')
  }
  if (!NOTIFICATION_TYPES.includes(raw.type)) {
    throw new Error(`Unsupported notification type: ${raw.type}`)
  }
  if (!NOTIFICATION_TARGET_STATES.includes(raw.targetState)) {
    throw new Error(`Unsupported notification targetState: ${raw.targetState}`)
  }
  if (typeof raw.occurredAt !== 'string' || !Number.isFinite(Date.parse(raw.occurredAt))) {
    throw new Error('Invalid notification occurredAt timestamp')
  }

  const meta = NOTIFICATION_TYPE_META[raw.type]
  const readAt = typeof raw.readAt === 'string' && raw.readAt ? raw.readAt : null
  const read = Boolean(raw.read === true || readAt !== null)
  const unavailable = raw.targetState === 'UNAVAILABLE'

  if (unavailable) {
    return {
      id: Number(idStr),
      type: raw.type,
      badge: meta.badge,
      summary: meta.summary,
      variant: meta.variant,
      asset: meta.asset,
      occurredAt: raw.occurredAt,
      readAt,
      read,
      targetState: 'UNAVAILABLE',
      unavailable: true,
      title: UNAVAILABLE_TITLE,
      className: null,
      target: null,
      targetPath: null,
      scoreBefore: null,
      scoreAfter: null,
      scoreText: null,
    }
  }

  const title = typeof raw.title === 'string' && raw.title.trim() ? raw.title.trim() : 'Untitled'
  const className = typeof raw.className === 'string' && raw.className.trim() ? raw.className.trim() : null
  const targetPath = buildNotificationTargetPath(raw.target)
  const target = targetPath
    ? {
        kind: raw.target.kind,
        classId: Number(parsePositiveId(raw.target.classId)),
        resourceId: Number(parsePositiveId(raw.target.resourceId)),
      }
    : null

  let scoreBefore = null
  let scoreAfter = null
  let scoreText = null

  if (raw.type === 'ASSIGNMENT_GRADED') {
    scoreAfter = parseOptionalScore(raw.scoreAfter)
    if (scoreAfter !== null) {
      scoreText = `Score: ${formatScoreValue(scoreAfter)}`
    }
  } else if (raw.type === 'ASSIGNMENT_GRADE_UPDATED') {
    scoreBefore = parseOptionalScore(raw.scoreBefore)
    scoreAfter = parseOptionalScore(raw.scoreAfter)
    if (scoreBefore !== null && scoreAfter !== null) {
      scoreText = `Score updated: ${formatScoreValue(scoreBefore)} → ${formatScoreValue(scoreAfter)}`
    }
  }

  return {
    id: Number(idStr),
    type: raw.type,
    badge: meta.badge,
    summary: meta.summary,
    variant: meta.variant,
    asset: meta.asset,
    occurredAt: raw.occurredAt,
    readAt,
    read,
    targetState: 'AVAILABLE',
    unavailable: false,
    title,
    className,
    target,
    targetPath,
    scoreBefore,
    scoreAfter,
    scoreText,
  }
}

export function normalizeNotificationListResponse(payload) {
  if (!payload || typeof payload !== 'object' || !Array.isArray(payload.items)) {
    throw new Error('Invalid notification list response')
  }
  const unreadCount = Number(payload.unreadCount)
  if (!Number.isSafeInteger(unreadCount) || unreadCount < 0) {
    throw new Error('Invalid unreadCount in notification list response')
  }
  const items = payload.items.map(normalizeNotificationItem)
  const nextCursor = typeof payload.nextCursor === 'string' && payload.nextCursor.length > 0
    ? payload.nextCursor
    : null
  const serverTime = typeof payload.serverTime === 'string' && payload.serverTime.length > 0
    ? payload.serverTime
    : null

  return { items, unreadCount, nextCursor, serverTime }
}

export function normalizeNotificationReadAllResponse(payload) {
  if (!payload || typeof payload !== 'object') {
    throw new Error('Invalid mark-all-read response')
  }
  const updatedCount = Number(payload.updatedCount)
  const unreadCount = Number(payload.unreadCount)
  if (!Number.isSafeInteger(updatedCount) || updatedCount < 0) {
    throw new Error('Invalid updatedCount in mark-all-read response')
  }
  if (!Number.isSafeInteger(unreadCount) || unreadCount < 0) {
    throw new Error('Invalid unreadCount in mark-all-read response')
  }
  const serverTime = typeof payload.serverTime === 'string' && Number.isFinite(Date.parse(payload.serverTime))
    ? payload.serverTime
    : null

  return { updatedCount, unreadCount, serverTime }
}

/**
 * Appends next-page items while preserving backend keyset order and never merging distinct IDs.
 */
export function mergeNotificationPages(existingItems, incomingItems) {
  const seen = new Set(existingItems.map((item) => item.id))
  const merged = [...existingItems]
  for (const item of incomingItems) {
    if (!seen.has(item.id)) {
      seen.add(item.id)
      merged.push(item)
    }
  }
  return merged
}

/**
 * Applies a server PATCH /notifications/{id}/read response to only the matching item.
 */
export function applyMarkReadResult(state, readResult) {
  if (!state || !readResult || !parsePositiveId(readResult.id)) return state
  const targetId = Number(readResult.id)
  let transitionedFromUnread = false
  const items = state.items.map((item) => {
    if (item.id !== targetId) return item
    if (!item.read) transitionedFromUnread = true
    return {
      ...item,
      read: true,
      readAt: readResult.readAt ?? item.readAt,
    }
  })
  const unreadCount = transitionedFromUnread
    ? Math.max(0, state.unreadCount - 1)
    : state.unreadCount
  return { ...state, items, unreadCount }
}

/**
 * Applies a server PATCH /notifications/read-all response to loaded items.
 * Preserves existing readAt timestamps on already-read items and stamps only unread items.
 */
export function applyMarkAllReadResult(state, readAllResult) {
  if (!state || !readAllResult) return state
  const stampedAt = readAllResult.serverTime ?? null
  const items = state.items.map((item) => {
    if (item.read) return item
    return {
      ...item,
      read: true,
      readAt: item.readAt ?? stampedAt,
    }
  })
  const unreadCount = Number.isSafeInteger(readAllResult.unreadCount) && readAllResult.unreadCount >= 0
    ? readAllResult.unreadCount
    : 0
  return {
    ...state,
    items,
    unreadCount,
    serverTime: stampedAt ?? state.serverTime,
  }
}

/**
 * Masks a single notification item as UNAVAILABLE after a 403/404 target check
 * while strictly preserving its saved read/readAt state and unreadCount.
 */
export function markNotificationUnavailable(state, id) {
  if (!state || !parsePositiveId(id)) return state
  const targetId = Number(id)
  const items = state.items.map((item) => {
    if (item.id !== targetId) return item
    return {
      ...item,
      targetState: 'UNAVAILABLE',
      unavailable: true,
      title: UNAVAILABLE_TITLE,
      className: null,
      target: null,
      targetPath: null,
      scoreBefore: null,
      scoreAfter: null,
      scoreText: null,
    }
  })
  return { ...state, items }
}

export function isAbortError(error) {
  return Boolean(
    error &&
      (error.name === 'AbortError' ||
        error.name === 'CanceledError' ||
        error.code === 'ERR_CANCELED')
  )
}

/**
 * Maps HTTP/network errors strictly to standardized English UI messages.
 * Never surfaces raw backend Vietnamese error strings to the user interface.
 */
export function mapNotificationActionError(error, phase = 'target') {
  const status = error?.status ?? error?.response?.status ?? null

  if (phase === 'read') {
    if (status === 403) {
      return {
        code: 'READ_FORBIDDEN',
        message: 'You do not have permission to update this notification.',
        markUnavailable: false,
        retryable: false,
      }
    }
    if (status === 404) {
      return {
        code: 'READ_NOT_FOUND',
        message: 'This notification is no longer available.',
        markUnavailable: true,
        retryable: false,
      }
    }
    return {
      code: 'READ_FAILED',
      message: 'Could not mark this notification as read. Please try again.',
      markUnavailable: false,
      retryable: true,
    }
  }

  if (phase === 'markAll') {
    if (status === 403) {
      return {
        code: 'MARK_ALL_FORBIDDEN',
        message: 'You do not have permission to update notifications.',
        markUnavailable: false,
        retryable: false,
      }
    }
    return {
      code: 'MARK_ALL_FAILED',
      message: 'Could not mark all notifications as read. Please try again.',
      markUnavailable: false,
      retryable: true,
    }
  }

  if (phase === 'list') {
    if (status === 403) {
      return {
        code: 'LIST_FORBIDDEN',
        message: 'You do not have permission to view notifications.',
        markUnavailable: false,
        retryable: false,
      }
    }
    return {
      code: 'LIST_FAILED',
      message: 'Unable to load notifications. Please try again.',
      markUnavailable: false,
      retryable: true,
    }
  }

  if (status === 404) {
    return {
      code: 'TARGET_NOT_FOUND',
      message: 'This content is no longer available.',
      markUnavailable: true,
      retryable: false,
    }
  }
  if (status === 403) {
    return {
      code: 'TARGET_FORBIDDEN',
      message: 'You no longer have permission to view this content.',
      markUnavailable: true,
      retryable: false,
    }
  }
  return {
    code: 'TARGET_FAILED',
    message: 'Unable to open this item right now. Your read status was saved; please try again.',
    markUnavailable: false,
    retryable: true,
  }
}

export function buildNotificationAriaLabel(item) {
  const stateLabel = item.read ? 'Read' : 'Unread'
  if (item.unavailable) {
    return `${item.badge}, ${stateLabel}, ${UNAVAILABLE_TITLE}`
  }
  const parts = [item.badge, stateLabel, item.title]
  if (item.className) parts.push(`in ${item.className}`)
  if (item.scoreText) parts.push(item.scoreText)
  return parts.join(', ')
}

/**
 * Contract-compliant click sequence (docs/api.md §STAB-06.02 #3):
 * 1. PATCH /notifications/{id}/read (if it fails -> no read change, no navigation).
 * 2. Commit saved read state immediately via onReadSaved (never rolled back).
 * 3. GET /notifications/{id}/target -> navigate on 200 valid targetPath, or map 403/404/error to English.
 * 4. Drops any result if isStale() becomes true (account switch, logout, unmount).
 */
export async function executeNotificationOpenFlow({
  item,
  markAsRead,
  resolveTarget,
  onReadSaved,
  isStale = () => false,
}) {
  let readResult
  try {
    readResult = await markAsRead(item.id)
  } catch (error) {
    if (isStale() || isAbortError(error)) {
      return { status: 'STALE', readResult: null }
    }
    return {
      status: 'READ_ERROR',
      readResult: null,
      error: mapNotificationActionError(error, 'read'),
    }
  }

  if (isStale()) {
    return { status: 'STALE', readResult }
  }

  if (typeof onReadSaved === 'function') {
    onReadSaved(readResult)
  }

  try {
    const resolved = await resolveTarget(item.id)
    if (isStale()) {
      return { status: 'STALE', readResult }
    }
    const targetPath = resolved?.targetPath || buildNotificationTargetPath(resolved)
    if (!targetPath) {
      return {
        status: 'TARGET_ERROR',
        readResult,
        error: mapNotificationActionError(new Error('Invalid target route'), 'target'),
      }
    }
    return { status: 'NAVIGATE', readResult, targetPath }
  } catch (error) {
    if (isStale() || isAbortError(error)) {
      return { status: 'STALE', readResult }
    }
    return {
      status: 'TARGET_ERROR',
      readResult,
      error: mapNotificationActionError(error, 'target'),
    }
  }
}

/**
 * Contract-compliant Mark all as read flow (docs/api.md §PART-B.3):
 * 1. No-op when unreadCount <= 0.
 * 2. PATCH /notifications/read-all; on error keep state unchanged and return English message.
 * 3. Drop delayed responses when isStale() becomes true (account switch, logout, unmount).
 */
export async function executeMarkAllReadFlow({
  unreadCount,
  markAllAsRead,
  isStale = () => false,
}) {
  if (!Number.isSafeInteger(unreadCount) || unreadCount <= 0) {
    return { status: 'NOOP', result: null }
  }
  try {
    const result = await markAllAsRead()
    if (isStale()) {
      return { status: 'STALE', result: null }
    }
    return { status: 'SUCCESS', result }
  } catch (error) {
    if (isStale() || isAbortError(error)) {
      return { status: 'STALE', result: null }
    }
    return {
      status: 'ERROR',
      result: null,
      error: mapNotificationActionError(error, 'markAll'),
    }
  }
}
