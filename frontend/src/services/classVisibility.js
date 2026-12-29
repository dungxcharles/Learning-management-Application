/**
 * Pure visibility & session-isolation logic for /classes (PB-04 / G08).
 * Testable directly with `node --test` without DOM/React dependencies.
 */

import { STRINGS } from '../constants/strings.js'

export const CLASS_VIEWS = Object.freeze({
  ACTIVE: 'active',
  HIDDEN: 'hidden',
})

/**
 * Build a stable per-account scope key so account switches reset class state
 * and drop any in-flight responses belonging to the previous session.
 */
export function getSessionScopeKey(user) {
  if (!user || user.id === undefined || user.id === null) return ''
  return `${String(user.id)}:${String(user.role || '')}`
}

/**
 * Clean initial state for a session — guarantees zero leakage when switching accounts.
 */
export function createInitialVisibilityState(user) {
  return {
    scopeKey: getSessionScopeKey(user),
    view: CLASS_VIEWS.ACTIVE,
    classes: [],
    pendingIds: [],
  }
}

/**
 * Partition classes returned by GET /classes?includeHidden=true into active & hidden lists,
 * preserving server order and normalizing `hidden` to a strict boolean.
 */
export function partitionClasses(classes) {
  if (!Array.isArray(classes) || classes.length === 0) {
    return {
      active: [],
      hidden: [],
      activeCount: 0,
      hiddenCount: 0,
      totalCount: 0,
    }
  }

  const active = []
  const hidden = []
  for (const item of classes) {
    if (!item) continue
    const normalized = { ...item, hidden: Boolean(item.hidden) }
    if (normalized.hidden) {
      hidden.push(normalized)
    } else {
      active.push(normalized)
    }
  }

  return {
    active,
    hidden,
    activeCount: active.length,
    hiddenCount: hidden.length,
    totalCount: active.length + hidden.length,
  }
}

/**
 * Return the list of classes for the selected view ('active' or 'hidden').
 */
export function getVisibleClasses(classes, view = CLASS_VIEWS.ACTIVE) {
  const { active, hidden } = partitionClasses(classes)
  return view === CLASS_VIEWS.HIDDEN ? hidden : active
}

/**
 * Immutably apply a Hide (hidden=true) or Unhide (hidden=false) transition for one class.
 */
export function applyClassVisibilityChange(classes, classId, hidden) {
  if (!Array.isArray(classes)) return []
  const targetId = String(classId)
  const nextHidden = Boolean(hidden)
  return classes.map((item) => {
    if (!item || String(item.id) !== targetId) return item
    return { ...item, hidden: nextHidden }
  })
}

/**
 * Determine the UX outcome after POST /classes/join succeeds (idempotent 200 OK).
 * - New enrollment (including rejoin after leave/remove): stay on /classes and refresh Active list.
 * - Already enrolled (active or hidden): preserve hidden state and navigate straight to class stream.
 * The server's `alreadyJoined` decides; the loaded list may be stale and is only the fallback (SUP-09).
 */
export function resolveJoinClassOutcome(existingClasses, joinedClass) {
  const joinedId = joinedClass?.id
  if (joinedId === undefined || joinedId === null || String(joinedId).trim() === '') {
    return { alreadyJoined: false, wasHidden: false, navigateTo: null }
  }
  const targetId = String(joinedId).trim()
  const list = Array.isArray(existingClasses) ? existingClasses : []
  const existing = list.find(
    (item) => item && item.id !== undefined && item.id !== null && String(item.id) === targetId,
  )
  const alreadyJoined = typeof joinedClass.alreadyJoined === 'boolean'
    ? joinedClass.alreadyJoined
    : Boolean(existing)
  if (!alreadyJoined) {
    return { alreadyJoined: false, wasHidden: false, navigateTo: null }
  }
  const wasHidden = typeof joinedClass.hidden === 'boolean'
    ? joinedClass.hidden
    : Boolean(existing?.hidden)
  return {
    alreadyJoined: true,
    wasHidden,
    navigateTo: `/classes/${encodeURIComponent(targetId)}/stream`,
  }
}

/**
 * Guard against stale async responses after an account switch or a newer reload.
 */
export function shouldAcceptVisibilityResponse(
  currentScopeKey,
  requestScopeKey,
  requestSeq,
  activeSeq,
) {
  if (!currentScopeKey || currentScopeKey !== requestScopeKey) return false
  return requestSeq === activeSeq
}

/**
 * Normalize class description for compact card preview; CSS handles line-clamping & wrapping.
 */
export function formatDescriptionPreview(description) {
  if (typeof description !== 'string') return ''
  return description.replace(/\s+/g, ' ').trim()
}

/** Class name rule of Spec §5.1 (3–150 characters after trimming). Returns the message to show, or ''. */
export function validateClassName(name) {
  const length = String(name ?? '').trim().length
  if (length === 0) return STRINGS.classes.nameRequired
  return length < 3 || length > 150 ? STRINGS.classes.nameLength : ''
}

export const CLASS_ERROR_ACTIONS = Object.freeze({
  LOAD_CLASSES: 'loadClasses',
  CREATE_CLASS: 'createClass',
  JOIN_CLASS: 'joinClass',
  HIDE_CLASS: 'hideClass',
  UNHIDE_CLASS: 'unhideClass',
  LOAD_CLASS: 'loadClass',
  UPDATE_CLASS: 'updateClass',
  DELETE_CLASS: 'deleteClass',
  LEAVE_CLASS: 'leaveClass',
  LOAD_MEMBERS: 'loadMembers',
  REMOVE_MEMBER: 'removeMember',
})

const FALLBACK_MESSAGES = Object.freeze({
  [CLASS_ERROR_ACTIONS.LOAD_CLASSES]: 'Failed to load classes. Please try again.',
  [CLASS_ERROR_ACTIONS.CREATE_CLASS]: 'Failed to create class. Please try again.',
  [CLASS_ERROR_ACTIONS.JOIN_CLASS]: 'Failed to join class. Please try again.',
  [CLASS_ERROR_ACTIONS.HIDE_CLASS]: 'Failed to hide class. Please try again.',
  [CLASS_ERROR_ACTIONS.UNHIDE_CLASS]: 'Failed to restore class. Please try again.',
  [CLASS_ERROR_ACTIONS.LOAD_CLASS]: 'Failed to load class details. Please try again.',
  [CLASS_ERROR_ACTIONS.UPDATE_CLASS]: 'Failed to update class. Please try again.',
  [CLASS_ERROR_ACTIONS.DELETE_CLASS]: 'Failed to delete class. Please try again.',
  [CLASS_ERROR_ACTIONS.LEAVE_CLASS]: 'Failed to leave class. Please try again.',
  [CLASS_ERROR_ACTIONS.LOAD_MEMBERS]: 'Failed to load class members. Please try again.',
  [CLASS_ERROR_ACTIONS.REMOVE_MEMBER]: 'Failed to remove student. Please try again.',
})

/**
 * Map backend/network errors on class list, detail, and roster actions to 100% English UI copy.
 * Never echoes raw backend `err.message` or `fieldErrors` text (Spec §9.6 / FE-D-02).
 */
export function mapClassActionError(err, action) {
  const status = err?.status ?? err?.response?.status ?? null
  const code = String(
    err?.code || err?.errorCode || err?.response?.data?.errorCode || '',
  ).toUpperCase()
  const fieldErrors = err?.fieldErrors || err?.response?.data?.fieldErrors || null

  if (code === 'CLASS_NOT_EMPTY' || (action === CLASS_ERROR_ACTIONS.DELETE_CLASS && status === 409)) {
    return 'Cannot delete this class because it still has members, documents, quizzes, or assignments.'
  }

  if (code === 'MEMBER_HAS_ACTIVITY' || status === 409) {
    if (action === CLASS_ERROR_ACTIONS.LEAVE_CLASS) {
      return 'You cannot leave this class because you already have quiz attempts or assignment submissions.'
    }
    if (action === CLASS_ERROR_ACTIONS.REMOVE_MEMBER) {
      return 'Cannot remove this student because they already have quiz attempts or assignment submissions in this class.'
    }
  }

  if (status === 400 || code === 'VALIDATION_ERROR') {
    if (action === CLASS_ERROR_ACTIONS.JOIN_CLASS) {
      return 'Join code must be exactly 6 uppercase letters or digits.'
    }
    if (
      action === CLASS_ERROR_ACTIONS.UPDATE_CLASS
      || action === CLASS_ERROR_ACTIONS.CREATE_CLASS
    ) {
      if (fieldErrors?.name) {
        return STRINGS.classes.nameLength
      }
      if (fieldErrors?.description) {
        return 'Class description is invalid or exceeds the allowed length.'
      }
      return 'Please check the class name and description and try again.'
    }
    return 'Invalid request. Please check your input and try again.'
  }

  if (status === 403 || code === 'FORBIDDEN') {
    switch (action) {
      case CLASS_ERROR_ACTIONS.LOAD_CLASSES:
        return 'You do not have permission to view classes.'
      case CLASS_ERROR_ACTIONS.CREATE_CLASS:
        return 'Only teachers can create a class.'
      case CLASS_ERROR_ACTIONS.JOIN_CLASS:
        return 'Only students can join a class using a join code.'
      case CLASS_ERROR_ACTIONS.HIDE_CLASS:
        return 'You do not have permission to hide this class.'
      case CLASS_ERROR_ACTIONS.UNHIDE_CLASS:
        return 'You do not have permission to restore this class.'
      case CLASS_ERROR_ACTIONS.DELETE_CLASS:
        return 'You do not have permission to delete this class.'
      case CLASS_ERROR_ACTIONS.UPDATE_CLASS:
        return 'You do not have permission to edit this class.'
      case CLASS_ERROR_ACTIONS.LEAVE_CLASS:
        return 'You do not have permission to leave this class.'
      case CLASS_ERROR_ACTIONS.LOAD_MEMBERS:
        return 'You do not have permission to view the class roster.'
      case CLASS_ERROR_ACTIONS.REMOVE_MEMBER:
        return 'You do not have permission to remove students from this class.'
      default:
        return 'You do not have permission to perform this action.'
    }
  }

  if (status === 404 || code === 'NOT_FOUND') {
    if (action === CLASS_ERROR_ACTIONS.JOIN_CLASS) {
      return 'No class found with that join code.'
    }
    if (action === CLASS_ERROR_ACTIONS.REMOVE_MEMBER) {
      return 'This student is no longer enrolled in the class.'
    }
    if (action === CLASS_ERROR_ACTIONS.LEAVE_CLASS) {
      return 'Class not found or you are no longer a member.'
    }
    return 'Class not found.'
  }

  if (code === 'ERR_NETWORK' || code === 'ECONNABORTED' || (!status && err?.request)) {
    return 'Unable to reach the server. Please check your connection and try again.'
  }

  return FALLBACK_MESSAGES[action] || 'Something went wrong. Please try again.'
}
