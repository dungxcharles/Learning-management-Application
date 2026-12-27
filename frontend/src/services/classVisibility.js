/**
 * Pure visibility & session-isolation logic for /classes (PB-04 / G08).
 * Testable directly with `node --test` without DOM/React dependencies.
 */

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
