import { useState, useEffect, useRef, useCallback } from 'react'
import { subscribeScroll } from '../utils/scrollScheduler.js'

/**
 * usePinnedSteps — FE-WEL-09 §4, FE-MO-04 §5
 * Discrete scroll-driven step calculation with 8% hysteresis buffer for pinned sticky sections.
 * Uses the shared scrollScheduler so no extra window scroll listener is created.
 *
 * @param {React.RefObject<HTMLElement>} pinRef
 * @param {number} count
 * @param {Object} [options]
 * @param {number} [options.stepScroll=0.7] Step height ratio relative to window.innerHeight
 * @param {number} [options.stickTop=84] Sticky top offset in pixels
 * @param {boolean} [options.enabled=true]
 * @returns {{ activeIndex: number, setActiveIndex: Function, scrollToStep: (idx: number) => void }}
 */
export function usePinnedSteps(pinRef, count, options = {}) {
  const { stepScroll = 0.7, stickTop = 84, enabled = true } = options
  const [activeIndex, setActiveIndex] = useState(0)
  const activeIndexRef = useRef(0)
  activeIndexRef.current = activeIndex

  const calculateStepFromScroll = useCallback(() => {
    if (!pinRef.current || count <= 1) return 0

    const rect = pinRef.current.getBoundingClientRect()
    const S = stepScroll * (window.innerHeight || 1)
    if (S <= 0) return activeIndexRef.current

    const offset = stickTop - rect.top
    const rawStep = offset / S

    const hysteresis = 0.08
    const cur = activeIndexRef.current
    let next = cur

    if (rawStep > cur + 0.5 + hysteresis) {
      next = Math.min(count - 1, Math.floor(rawStep + 0.5 - hysteresis))
    } else if (rawStep < cur - 0.5 - hysteresis) {
      next = Math.max(0, Math.ceil(rawStep - 0.5 + hysteresis))
    }

    const clamped = Math.max(0, Math.min(count - 1, next))

    // Write intra-step progress --step-p [0..1] directly on pinRef without setState
    const stepLocalP = Math.max(0, Math.min(1, rawStep - clamped + 0.5))
    pinRef.current.style.setProperty('--step-p', stepLocalP.toFixed(4))

    return clamped
  }, [pinRef, count, stepScroll, stickTop])

  useEffect(() => {
    const el = pinRef.current
    if (!enabled || !el || typeof window === 'undefined') return

    let unsubscribe = null

    const onScrollTick = () => {
      const nextStep = calculateStepFromScroll()
      if (nextStep !== activeIndexRef.current) {
        activeIndexRef.current = nextStep
        setActiveIndex(nextStep)
      }
    }

    if (!('IntersectionObserver' in window)) {
      unsubscribe = subscribeScroll(onScrollTick)
      onScrollTick()
      return () => unsubscribe?.()
    }

    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          if (!unsubscribe) {
            unsubscribe = subscribeScroll(onScrollTick)
          }
          onScrollTick()
        } else if (unsubscribe) {
          unsubscribe()
          unsubscribe = null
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
    }
  }, [pinRef, enabled, calculateStepFromScroll])

  const scrollToStep = useCallback(
    (index) => {
      const clamped = Math.max(0, Math.min(count - 1, index))
      if (enabled && pinRef.current && typeof window !== 'undefined') {
        const rect = pinRef.current.getBoundingClientRect()
        const S = stepScroll * (window.innerHeight || 1)
        const targetOffset = clamped * S
        const pinAbsoluteTop = rect.top + window.scrollY
        const targetScrollY = pinAbsoluteTop - stickTop + targetOffset

        window.scrollTo({
          top: targetScrollY,
          behavior: 'smooth',
        })
      }
      activeIndexRef.current = clamped
      setActiveIndex(clamped)
    },
    [pinRef, count, stepScroll, stickTop, enabled]
  )

  return { activeIndex, setActiveIndex, scrollToStep }
}
