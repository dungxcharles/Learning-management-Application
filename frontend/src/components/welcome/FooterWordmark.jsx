import { useRef, useState, useEffect } from 'react'
import { STRINGS } from '../../constants/strings.js'
import { subscribeScroll } from '../../utils/scrollScheduler.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

const LIFT_CONFIG = [
  { lift: '-0.22em', rot: '-4.5deg', floatDur: '2.7s', floatDelay: '0s' },   // L
  { lift: '-0.32em', rot: '3deg', floatDur: '3.3s', floatDelay: '0.45s' },   // e
  { lift: '-0.16em', rot: '-2.2deg', floatDur: '2.9s', floatDelay: '0.9s' }, // a
]

const ANTICIPATION_DELAY_MS = 150
const SMOOTH_FACTOR = 0.05

function clamp(v, min, max) {
  return v < min ? min : v > max ? max : v
}

/**
 * FooterWordmark — FE-WEL-14 §2, FE-D-31, FE-D-34
 * Oversized "LearnClass" footer wordmark where only the first 3 letters ("Lea")
 * wait briefly (~150ms) after a scroll detent, then lift gently (smooth 0.05) and
 * float continuously in place while lifted. Returns smoothly when scrolling back up.
 */
export default function FooterWordmark() {
  const ref = useRef(null)
  const prefersReduced = usePrefersReducedMotion()
  const [isDesktop, setIsDesktop] = useState(false)

  useEffect(() => {
    if (typeof window === 'undefined') return
    const mq = window.matchMedia('(min-width: 768px)')
    const update = () => setIsDesktop(mq.matches)
    update()
    mq.addEventListener('change', update)
    return () => mq.removeEventListener('change', update)
  }, [])

  useEffect(() => {
    const el = ref.current
    if (!el || typeof window === 'undefined') return

    const enabled = isDesktop && !prefersReduced
    if (!enabled) {
      el.style.setProperty('--p', '0')
      el.classList.remove('is-floating')
      return
    }

    let currentP = 0
    let targetP = 0
    let pendingP = 0
    let delayTimer = null
    let rafId = null
    let unsubscribe = null

    const applyP = (val) => {
      el.style.setProperty('--p', val.toFixed(4))
      el.classList.toggle('is-floating', val > 0.08)
    }

    const tick = () => {
      rafId = null
      const diff = targetP - currentP
      if (Math.abs(diff) < 0.0006) {
        currentP = targetP
        applyP(currentP)
        return
      }
      currentP += diff * SMOOTH_FACTOR
      applyP(currentP)
      rafId = window.requestAnimationFrame(tick)
    }

    const startLerp = () => {
      if (rafId === null && Math.abs(targetP - currentP) >= 0.0006) {
        rafId = window.requestAnimationFrame(tick)
      }
    }

    const measure = () => {
      if (!ref.current) return
      const rect = ref.current.getBoundingClientRect()
      const denom = rect.height || 1
      const next = clamp((window.innerHeight - rect.top) / denom, 0, 1)

      if (Math.abs(next - pendingP) < 0.0005) return
      pendingP = next

      // Short anticipation pause (~150ms) before letters begin lifting after a scroll detent
      if (delayTimer === null) {
        delayTimer = window.setTimeout(() => {
          delayTimer = null
          targetP = pendingP
          startLerp()
        }, ANTICIPATION_DELAY_MS)
      }
    }

    // Initialize immediately at mount position without lag
    const initRect = el.getBoundingClientRect()
    const initP = clamp((window.innerHeight - initRect.top) / (initRect.height || 1), 0, 1)
    currentP = initP
    targetP = initP
    pendingP = initP
    applyP(currentP)

    if (!('IntersectionObserver' in window)) {
      unsubscribe = subscribeScroll(measure)
    } else {
      const observer = new IntersectionObserver(
        ([entry]) => {
          if (entry.isIntersecting) {
            if (!unsubscribe) {
              unsubscribe = subscribeScroll(measure)
            }
            measure()
          } else {
            measure()
            if (unsubscribe) {
              unsubscribe()
              unsubscribe = null
            }
          }
        },
        { rootMargin: '220px 0px' }
      )
      observer.observe(el)

      return () => {
        observer.disconnect()
        if (unsubscribe) unsubscribe()
        if (delayTimer !== null) window.clearTimeout(delayTimer)
        if (rafId !== null) window.cancelAnimationFrame(rafId)
      }
    }

    return () => {
      if (unsubscribe) unsubscribe()
      if (delayTimer !== null) window.clearTimeout(delayTimer)
      if (rafId !== null) window.cancelAnimationFrame(rafId)
    }
  }, [isDesktop, prefersReduced])

  const brand = STRINGS.brand.name // 'LearnClass'
  const letters = Array.from(brand)

  return (
    <div ref={ref} className="footer-wordmark-wrap">
      <span className="sr-only">{brand}</span>
      <div className="footer-wordmark" aria-hidden="true">
        {letters.map((ch, idx) => {
          const isAccent = idx >= 5 // 'Class'
          const lift = LIFT_CONFIG[idx]
          if (lift) {
            return (
              <span
                key={`${ch}-${idx}`}
                className="wm-letter wm-letter--fly"
                style={{ '--lift': lift.lift, '--rot': lift.rot }}
              >
                <span
                  className="wm-letter-float"
                  style={{
                    '--float-dur': lift.floatDur,
                    '--float-delay': lift.floatDelay,
                  }}
                >
                  {ch}
                </span>
              </span>
            )
          }
          return (
            <span
              key={`${ch}-${idx}`}
              className={`wm-letter${isAccent ? ' wm-letter--accent' : ''}`}
            >
              {ch}
            </span>
          )
        })}
      </div>
    </div>
  )
}
