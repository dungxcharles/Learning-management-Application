import { useCallback, useEffect, useRef, useState } from 'react'
import { usePrefersReducedMotion } from './usePrefersReducedMotion.js'

const DELAY_MS = 100
const POP_IN_MS = 240
const HOLD_MS = 650
const POP_OUT_MS = 260
const REDUCED_HOLD_MS = 800

/**
 * useItemSpotlight — FE-STR-01
 * Scrolls to a deep-linked item in a class tab (Documents / Quizzes), waits 100ms at rest,
 * then pops it up & out with an orange halo (240ms) -> Hold (650ms) -> drops back down (260ms).
 * Shows a missing-item notice if the linked ID is invalid or no longer in the class.
 */
export function useItemSpotlight({ targetId, items, loading, loadError, onClearParam }) {
  const prefersReduced = usePrefersReducedMotion()
  const [spotlightId, setSpotlightId] = useState(null)
  const [phase, setPhase] = useState(null) // 'idle' | 'pop-in' | 'hold' | 'pop-out' | 'reduced' | null
  const [missingNotice, setMissingNotice] = useState(false)

  const timersRef = useRef([])
  const activeKeyRef = useRef(null)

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

  useEffect(() => {
    if (!targetId || loading || loadError) return

    const idStr = String(targetId).trim()
    if (activeKeyRef.current === idStr) return

    const isValidNumericId = /^[1-9]\d*$/.test(idStr)
    const exists = isValidNumericId && items.some((item) => String(item.id) === idStr)

    if (!exists) {
      clearTimers()
      setSpotlightId(null)
      setPhase(null)
      setMissingNotice(true)
      onClearParam?.()
      return
    }

    activeKeyRef.current = idStr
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
  }, [targetId, items, loading, loadError, prefersReduced, clearTimers, finishSpotlight, onClearParam])

  useEffect(() => clearTimers, [clearTimers])

  return {
    spotlightId,
    phase,
    missingNotice,
    dismissMissing,
    dismissSpotlight,
  }
}
