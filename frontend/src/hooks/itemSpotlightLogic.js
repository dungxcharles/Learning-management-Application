export const SPOTLIGHT_TIMINGS = Object.freeze({
  delayMs: 100,
  popInMs: 240,
  holdMs: 650,
  popOutMs: 260,
  reducedHoldMs: 800,
})

/**
 * Pure decision helper for FE-STR-01 deep-link spotlighting.
 * - Waits while loading or when loadError/empty targetId is present.
 * - Rejects non-positive / non-numeric IDs immediately as 'missing' (no refetch).
 * - Spotlights matching IDs immediately.
 * - When a valid ID is missing from an already-loaded list on the same class tab,
 *   requests at most one fresh reload per (scopeKey, idStr) before reporting 'missing'.
 */
export function resolveSpotlightEvaluation({
  targetId,
  items = [],
  loading = false,
  loadError = '',
  activeKey = null,
  refetchedKey = null,
  scopeKey = '',
  canRefetch = false,
} = {}) {
  if (!targetId || loading || loadError) {
    return { action: 'wait', idStr: null, targetKey: null }
  }

  const idStr = String(targetId).trim()
  if (!idStr) {
    return { action: 'wait', idStr: null, targetKey: null }
  }

  const targetKey = `${scopeKey}:${idStr}`
  if (activeKey === targetKey) {
    return { action: 'wait', idStr, targetKey }
  }

  if (!/^[1-9]\d*$/.test(idStr)) {
    return { action: 'missing', idStr, targetKey }
  }

  const list = Array.isArray(items) ? items : []
  const exists = list.some((item) => String(item?.id) === idStr)
  if (exists) {
    return { action: 'spotlight', idStr, targetKey }
  }

  if (canRefetch && refetchedKey !== targetKey) {
    return { action: 'refetch', idStr, targetKey }
  }

  return { action: 'missing', idStr, targetKey }
}
