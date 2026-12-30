import { useCallback, useEffect, useRef, useState } from 'react'
import { usePrefersReducedMotion } from './usePrefersReducedMotion.js'
import { SPOTLIGHT_TIMINGS, resolveSpotlightEvaluation } from './itemSpotlightLogic.js'

const {
  delayMs: DELAY_MS,
  popInMs: POP_IN_MS,
  holdMs: HOLD_MS,
  popOutMs: POP_OUT_MS,
  reducedHoldMs: REDUCED_HOLD_MS,
} = SPOTLIGHT_TIMINGS

/**
 * useItemSpotlight — FE-STR-01
 * Scrolls to a deep-linked item in a class tab (Documents / Quizzes), waits 100ms at rest,
 * then pops it up & out with an orange halo (240ms) -> Hold (650ms) -> drops back down (260ms).
 * Refetches once if a valid ID arrives on an already-loaded tab before showing a missing-item notice.
 */
export function useItemSpotlight({
  targetId,
  items,
  loading,
  loadError,
  scopeKey = '',
  onRefetch,
  onClearParam,
}) {
  const prefersReduced = usePrefersReducedMotion()
  const [spotlightId, setSpotlightId] = useState(null)
  const [phase, setPhase] = useState(null) // 'idle' | 'pop-in' | 'hold' | 'pop-out' | 'reduced' | null
  const [missingNotice, setMissingNotice] = useState(false)

  const timersRef = useRef([])
  const activeKeyRef = useRef(null)
  const refetchedKeyRef = useRef(null)
  const onRefetchRef = useRef(onRefetch)
  onRefetchRef.current = onRefetch

  const clearTimers = useCallback(() => {
    for (const id of timersRef.current) clearTimeout(id)
    timersRef.current = []
  }, [])

  const finishSpotlight = useCallback(() => {
    clearTimers()
    setSpotlightId(null)
    setPhase(null)
    activeKeyRef.current = null
    onClearParam?.()
  }, [clearTimers, onClearParam])

  const dismissSpotlight = useCallback(() => {
    if (!spotlightId || phase === 'pop-out') return
    clearTimers()
    if (prefersReduced || phase === 'idle') {
      finishSpotlight()
      return
    }
    setPhase('pop-out')
    timersRef.current.push(setTimeout(finishSpotlight, POP_OUT_MS))
  }, [spotlightId, phase, clearTimers, prefersReduced, finishSpotlight])

  const dismissMissing = useCallback(() => {
    setMissingNotice(false)
  }, [])

  // If a load is already in flight while targetId is present (e.g. fresh tab mount),
  // mark this targetKey as freshly fetched so a deleted ID does not trigger a duplicate load.
  useEffect(() => {
    if (loading && targetId) {
      const idStr = String(targetId).trim()
      if (idStr) refetchedKeyRef.current = `${scopeKey}:${idStr}`
    }
  }, [loading, targetId, scopeKey])

  useEffect(() => {
    const decision = resolveSpotlightEvaluation({
      targetId,
      items,
      loading,
      loadError,
      activeKey: activeKeyRef.current,
      refetchedKey: refetchedKeyRef.current,
      scopeKey,
      canRefetch: typeof onRefetchRef.current === 'function',
    })

    if (decision.action === 'wait') return

    if (decision.action === 'refetch') {
      refetchedKeyRef.current = decision.targetKey
      onRefetchRef.current?.()
      return
    }

    if (decision.action === 'missing') {
      clearTimers()
      setSpotlightId(null)
      setPhase(null)
      setMissingNotice(true)
      onClearParam?.()
      return
    }

    const { idStr, targetKey } = decision
    activeKeyRef.current = targetKey
    setMissingNotice(false)
    clearTimers()
    setSpotlightId(idStr)
    setPhase(prefersReduced ? 'reduced' : 'idle')

    const rafId = window.requestAnimationFrame(() => {
      const targetEl = document.querySelector(`[data-spotlight-id="${CSS.escape(idStr)}"]`)
      if (targetEl && typeof targetEl.scrollIntoView === 'function') {
        targetEl.scrollIntoView({
          behavior: prefersReduced ? 'auto' : 'smooth',
          block: 'center',
        })
      }
    })

    if (prefersReduced) {
      timersRef.current.push(setTimeout(finishSpotlight, REDUCED_HOLD_MS))
    } else {
      timersRef.current.push(setTimeout(() => setPhase('pop-in'), DELAY_MS))
      timersRef.current.push(setTimeout(() => setPhase('hold'), DELAY_MS + POP_IN_MS))
      timersRef.current.push(setTimeout(() => setPhase('pop-out'), DELAY_MS + POP_IN_MS + HOLD_MS))
      timersRef.current.push(setTimeout(finishSpotlight, DELAY_MS + POP_IN_MS + HOLD_MS + POP_OUT_MS))
    }

    return () => {
      window.cancelAnimationFrame(rafId)
    }
  }, [targetId, items, loading, loadError, scopeKey, prefersReduced, clearTimers, finishSpotlight, onClearParam])

  useEffect(() => clearTimers, [clearTimers])

  return {
    spotlightId,
    phase,
    missingNotice,
    dismissMissing,
    dismissSpotlight,
  }
}
