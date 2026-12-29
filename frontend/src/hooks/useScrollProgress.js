import { useEffect, useRef } from 'react'
import { subscribeScroll } from '../utils/scrollScheduler.js'
import { usePrefersReducedMotion } from './usePrefersReducedMotion.js'

function clamp(v, min, max) {
  return v < min ? min : v > max ? max : v
}

function computeProgress(rect, innerHeight, mode) {
  if (mode === 'pin') {
    const denom = rect.height - innerHeight
    if (denom <= 0) return rect.top <= 0 ? 1 : 0
    return clamp(-rect.top / denom, 0, 1)
  }
  if (mode === 'enter') {
    const denom = rect.height
    if (denom <= 0) return 1
    return clamp((innerHeight - rect.top) / denom, 0, 1)
  }
  // default: 'pass'
  const denom = innerHeight + rect.height
  if (denom <= 0) return 0
  return clamp((innerHeight - rect.top) / denom, 0, 1)
}

/**
 * useScrollProgress — FE-WEL-09 §3, FE-D-26
 * Tracks normalized scroll progress [0..1] for `ref` and writes `--p` directly to `ref.current.style`
 * without triggering React re-renders.
 *
 * @param {React.RefObject<HTMLElement>} ref
 * @param {Object} [options]
 * @param {'pin'|'pass'|'enter'} [options.mode='pass']
 * @param {(p: number) => void} [options.onProgress]
 * @param {number} [options.smooth=0] Smoothing factor (0..1); 0 disables lerp
 * @param {number} [options.reducedValue=1] Fixed value when prefers-reduced-motion is enabled
 * @param {boolean} [options.enabled=true]
 */
export function useScrollProgress(ref, options = {}) {
  const {
    mode = 'pass',
    onProgress,
    smooth = 0,
    reducedValue = 1,
    enabled = true,
  } = options

  const prefersReduced = usePrefersReducedMotion()
  const onProgressRef = useRef(onProgress)
  onProgressRef.current = onProgress

  useEffect(() => {
    const el = ref.current
    if (!el || typeof window === 'undefined') return

    if (prefersReduced || !enabled) {
      const val = clamp(reducedValue, 0, 1)
      el.style.setProperty('--p', val.toFixed(4))
      onProgressRef.current?.(val)
      return
    }

    let currentP = null
    let targetP = 0
    let smoothRafId = null
    let unsubscribe = null

    const applyValue = (val) => {
      el.style.setProperty('--p', val.toFixed(4))
      onProgressRef.current?.(val)
    }

    const stepSmooth = () => {
      smoothRafId = null
      if (currentP === null) {
        currentP = targetP
        applyValue(currentP)
        return
      }
      const diff = targetP - currentP
      if (Math.abs(diff) < 0.0005) {
        currentP = targetP
        applyValue(currentP)
        return
      }
      currentP += diff * smooth
      applyValue(currentP)
      smoothRafId = window.requestAnimationFrame(stepSmooth)
    }

    const measure = () => {
      if (!ref.current) return
      const rect = ref.current.getBoundingClientRect()
      const next = computeProgress(rect, window.innerHeight || 1, mode)
      targetP = next

      if (smooth > 0) {
        if (currentP === null) {
          currentP = next
          applyValue(currentP)
        } else if (smoothRafId === null && Math.abs(targetP - currentP) >= 0.0005) {
          smoothRafId = window.requestAnimationFrame(stepSmooth)
        }
      } else {
        if (currentP !== next) {
          currentP = next
          applyValue(next)
        }
      }
    }

    // Measure initial state immediately
    measure()

    if (!('IntersectionObserver' in window)) {
      unsubscribe = subscribeScroll(measure)
      return () => {
        unsubscribe?.()
        if (smoothRafId !== null) window.cancelAnimationFrame(smoothRafId)
      }
    }

    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          if (!unsubscribe) {
            unsubscribe = subscribeScroll(measure)
          }
          measure()
        } else {
          // Final boundary update when leaving viewport
          measure()
          if (unsubscribe) {
            unsubscribe()
            unsubscribe = null
          }
        }
      },
      { rootMargin: '200px 0px' }
    )

    observer.observe(el)

    return () => {
      observer.disconnect()
      if (unsubscribe) {
        unsubscribe()
        unsubscribe = null
      }
      if (smoothRafId !== null) {
        window.cancelAnimationFrame(smoothRafId)
      }
    }
  }, [ref, mode, smooth, reducedValue, enabled, prefersReduced])
}
