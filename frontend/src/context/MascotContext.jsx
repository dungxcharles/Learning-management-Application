import { createContext, useContext, useState, useRef, useEffect, useCallback } from 'react'
import {
  EFFECTS,
  MASCOT_DOCK_QUERY,
  CHIP_DISMISS_MS,
  EFFECT_FALLBACK_MS,
  ENTRANCE_DELAY_MS,
  pickEffect,
  getEffectMeta,
  isMascotHidden,
} from '../constants/mascot.js'
import { useMascotSection } from '../hooks/useMascotSection.js'
import { useMediaQuery } from '../hooks/useMediaQuery.js'
import { usePrefersReducedMotion } from '../hooks/usePrefersReducedMotion.js'
import { subscribeScroll } from '../utils/scrollScheduler.js'

const STROLL_IN_MS = 2200
const STROLL_OUT_MS = 1700

const MascotContext = createContext(null)

/**
 * useMascot — Access mascot state, event effects, and DEV preview controls.
 */
export function useMascot() {
  const context = useContext(MascotContext)
  if (!context) {
    throw new Error('useMascot must be used within MascotProvider')
  }
  return context
}

/**
 * MascotProvider — Manages mascot visibility, entrance lifecycle, event effect timeline,
 * and DEV preview overrides (FE-MO-03 §8, §9, §12).
 */
export function MascotProvider({ children }) {
  const section = useMascotSection()
  const prefersReduced = usePrefersReducedMotion()

  const [isCollapsed, setIsCollapsed] = useState(false)
  const [hasEntered, setHasEntered] = useState(() => prefersReduced)
  const [effect, setEffect] = useState(null) // { event, id, active, leaving, playKey }
  // Welcome scroll presence: hidden on Hero & IntroVideo, lazily strolls in at #testimonials
  const [welcomePresence, setWelcomePresence] = useState(() =>
    section === 'welcome' ? 'offscreen' : 'present'
  )

  // DEV preview controls (only used by DemoStatesPage in DEV)
  const [forcedPose, setForcedPose] = useState(null)
  const [sleepNowNonce, setSleepNowNonce] = useState(0)

  const lastEffectByEvent = useRef({})
  const playKeyCounter = useRef(0)
  const effectEndTimer = useRef(null)
  const chipDismissTimer = useRef(null)
  const removeDomTimer = useRef(null)
  const entranceTimer = useRef(null)
  const strollTimer = useRef(null)
  const welcomePresenceRef = useRef(welcomePresence)
  welcomePresenceRef.current = welcomePresence

  const isHidden = isMascotHidden(section, useMediaQuery(MASCOT_DOCK_QUERY))

  // On Welcome ('/'): hide on Hero & IntroVideo, saunter in at #testimonials, saunter out when scrolling back up
  useEffect(() => {
    if (strollTimer.current) {
      clearTimeout(strollTimer.current)
      strollTimer.current = null
    }

    if (section !== 'welcome') {
      welcomePresenceRef.current = 'present'
      setWelcomePresence('present')
      return
    }

    const evaluateWelcomeScroll = () => {
      const target = document.getElementById('testimonials')
      if (!target) return
      const rect = target.getBoundingClientRect()
      const vh = window.innerHeight || 800
      const cur = welcomePresenceRef.current
      const isCurrentlyShown = cur === 'present' || cur === 'stroll-in'

      // Hysteresis: enter when Testimonials top reaches 88% of viewport, exit when pushed below 95%
      const shouldShow = isCurrentlyShown ? rect.top <= vh * 0.95 : rect.top <= vh * 0.88

      if (shouldShow && !isCurrentlyShown) {
        if (strollTimer.current) {
          clearTimeout(strollTimer.current)
          strollTimer.current = null
        }
        if (prefersReduced) {
          welcomePresenceRef.current = 'present'
          setWelcomePresence('present')
          setHasEntered(true)
        } else {
          welcomePresenceRef.current = 'stroll-in'
          setWelcomePresence('stroll-in')
          strollTimer.current = setTimeout(() => {
            strollTimer.current = null
            if (welcomePresenceRef.current === 'stroll-in') {
              welcomePresenceRef.current = 'present'
              setWelcomePresence('present')
              setHasEntered(true)
            }
          }, STROLL_IN_MS)
        }
      } else if (!shouldShow && isCurrentlyShown) {
        if (strollTimer.current) {
          clearTimeout(strollTimer.current)
          strollTimer.current = null
        }
        if (prefersReduced) {
          welcomePresenceRef.current = 'offscreen'
          setWelcomePresence('offscreen')
        } else {
          welcomePresenceRef.current = 'stroll-out'
          setWelcomePresence('stroll-out')
          strollTimer.current = setTimeout(() => {
            strollTimer.current = null
            if (welcomePresenceRef.current === 'stroll-out') {
              welcomePresenceRef.current = 'offscreen'
              setWelcomePresence('offscreen')
            }
          }, STROLL_OUT_MS)
        }
      }
    }

    welcomePresenceRef.current = 'offscreen'
    setWelcomePresence('offscreen')

    const rafId = window.requestAnimationFrame(evaluateWelcomeScroll)
    const unsubscribe = subscribeScroll(evaluateWelcomeScroll)

    return () => {
      window.cancelAnimationFrame(rafId)
      unsubscribe()
      if (strollTimer.current) {
        clearTimeout(strollTimer.current)
        strollTimer.current = null
      }
    }
  }, [section, prefersReduced])

  // Complete first-mount entrance once visible outside hidden sections (non-Welcome)
  useEffect(() => {
    if (section === 'welcome' || hasEntered || isHidden || isCollapsed) return

    if (prefersReduced) {
      setHasEntered(true)
      return
    }

    // 1500ms delay + 500ms mo-pop entrance
    entranceTimer.current = setTimeout(() => {
      setHasEntered(true)
      entranceTimer.current = null
    }, ENTRANCE_DELAY_MS + 500)

    return () => {
      if (entranceTimer.current) {
        clearTimeout(entranceTimer.current)
        entranceTimer.current = null
      }
    }
  }, [hasEntered, isHidden, isCollapsed, prefersReduced])

  const clearEffectTimers = useCallback(() => {
    if (effectEndTimer.current) {
      clearTimeout(effectEndTimer.current)
      effectEndTimer.current = null
    }
    if (chipDismissTimer.current) {
      clearTimeout(chipDismissTimer.current)
      chipDismissTimer.current = null
    }
    if (removeDomTimer.current) {
      clearTimeout(removeDomTimer.current)
      removeDomTimer.current = null
    }
  }, [])

  const dismissEffect = useCallback(() => {
    if (effectEndTimer.current) {
      clearTimeout(effectEndTimer.current)
      effectEndTimer.current = null
    }
    if (chipDismissTimer.current) {
      clearTimeout(chipDismissTimer.current)
      chipDismissTimer.current = null
    }

    setEffect((current) => {
      if (!current || current.leaving) return current
      return { ...current, active: false, leaving: true }
    })

    if (removeDomTimer.current) {
      clearTimeout(removeDomTimer.current)
    }

    // --dur-fast (200ms) + 50ms buffer
    removeDomTimer.current = setTimeout(() => {
      setEffect(null)
      removeDomTimer.current = null
    }, 250)
  }, [])

  const play = useCallback(
    (event, options = {}) => {
      if (event !== 'submit' && event !== 'assign') {
        if (import.meta.env.DEV) {
          console.warn(`[Mascot] Unsupported event: "${event}". Expected "submit" or "assign".`)
        }
        return
      }

      if (isCollapsed || isHidden) return

      const pool = EFFECTS[event]
      let chosenId = null

      if (options && typeof options.effect === 'string') {
        const match = getEffectMeta(event, options.effect)
        if (match) {
          chosenId = match.id
        }
      }

      if (!chosenId) {
        chosenId = pickEffect(pool, lastEffectByEvent.current[event])
      }

      if (!chosenId) return

      lastEffectByEvent.current[event] = chosenId
      clearEffectTimers()

      const meta = getEffectMeta(event, chosenId)
      const durationMs = meta ? meta.durationMs : EFFECT_FALLBACK_MS
      const nextKey = ++playKeyCounter.current

      // Clear any forced preview pose when an event effect plays
      setForcedPose(null)

      setEffect({
        event,
        id: chosenId,
        active: !prefersReduced,
        leaving: false,
        playKey: nextKey,
      })

      if (!prefersReduced) {
        effectEndTimer.current = setTimeout(() => {
          setEffect((current) => {
            if (!current || current.playKey !== nextKey) return current
            return { ...current, active: false }
          })
          effectEndTimer.current = null
        }, durationMs)
      }

      chipDismissTimer.current = setTimeout(() => {
        dismissEffect()
      }, CHIP_DISMISS_MS)
    },
    [isCollapsed, isHidden, prefersReduced, clearEffectTimers, dismissEffect]
  )

  // Cancel effect immediately when the mascot becomes hidden (section or window size)
  useEffect(() => {
    if (isHidden) {
      clearEffectTimers()
      setEffect(null)
    }
  }, [isHidden, clearEffectTimers])

  // Escape key dismisses active label/effect
  useEffect(() => {
    if (!effect || effect.leaving) return

    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        dismissEffect()
      }
    }

    window.addEventListener('keydown', handleKeyDown)
    return () => {
      window.removeEventListener('keydown', handleKeyDown)
    }
  }, [effect, dismissEffect])

  // Cleanup all timers on unmount
  useEffect(() => {
    return () => {
      clearEffectTimers()
      if (entranceTimer.current) clearTimeout(entranceTimer.current)
      if (strollTimer.current) clearTimeout(strollTimer.current)
    }
  }, [clearEffectTimers])

  const toggleCollapse = useCallback(() => {
    setIsCollapsed((prev) => {
      const next = !prev
      if (next) {
        clearEffectTimers()
        setEffect(null)
      }
      return next
    })
  }, [clearEffectTimers])

  const collapse = useCallback(() => {
    setIsCollapsed(true)
    clearEffectTimers()
    setEffect(null)
  }, [clearEffectTimers])

  const expand = useCallback(() => {
    setIsCollapsed(false)
  }, [])

  const triggerSleepNow = useCallback(() => {
    setForcedPose(null)
    setSleepNowNonce((n) => n + 1)
  }, [])

  const value = {
    isCollapsed,
    toggleCollapse,
    collapse,
    expand,
    hasEntered,
    effect,
    play,
    dismissEffect,
    section,
    isHidden,
    welcomePresence,
    prefersReduced,
    forcedPose,
    setForcedPose,
    sleepNowNonce,
    triggerSleepNow,
  }

  return <MascotContext.Provider value={value}>{children}</MascotContext.Provider>
}
