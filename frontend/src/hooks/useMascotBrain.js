import { useEffect, useRef, useState, useCallback } from 'react'
import {
  IDLE_BEHAVIORS,
  SLEEP_VARIANTS,
  RADIUS_NEAR,
  RADIUS_FAR,
  RADIUS_NEAR_EXIT,
  RADIUS_FAR_EXIT,
  IDLE_MIN_MS,
  IDLE_MAX_MS,
  SLEEP_AFTER_MS,
  WAKE_DURATION_MS,
  HISS_MAX_MS,
  TAP_DURATION_MS,
  TAP_COOLDOWN_MS,
} from '../constants/mascot.js'

function randomRange(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min
}

function pickDifferent(list, last) {
  if (list.length <= 1) return list[0]
  const pool = list.filter((item) => item !== last)
  const candidates = pool.length > 0 ? pool : list
  return candidates[Math.floor(Math.random() * candidates.length)]
}

function isModalOpen() {
  if (typeof document === 'undefined') return false
  return Boolean(document.querySelector('[aria-modal="true"], .modal'))
}

/**
 * useMascotBrain — State machine for the orange cat mascot (FE-MO-03 §4–§7, §10, §11).
 * Handles idle behavior frames (5-10s), sleep (30s inactivity) and wake,
 * mouse pointer zones (r2 <= 400px watch, r1 <= 150px swat-hiss with hysteresis & 3s fatigue),
 * pupil eye-tracking via CSS custom properties without React re-renders,
 * and touch/click swat-hiss reaction.
 */
export function useMascotBrain({
  catRef,
  isActive,
  hasEntered,
  activeEffectId,
  prefersReduced,
  forcedPose,
  sleepNowNonce,
  section,
}) {
  const [pose, setPose] = useState('sit')
  const [zone, setZone] = useState('far')

  // Mutable refs for zero-rerender pointer tracking & timer coordination
  const poseRef = useRef('sit')
  const zoneRef = useRef('far')
  const swatSideRef = useRef('left')
  const lastIdleRef = useRef(null)
  const lastSleepRef = useRef(null)
  const r1FatiguedRef = useRef(false)
  const tapActiveRef = useRef(false)
  const tapCooldownUntilRef = useRef(0)
  const wakingRef = useRef(false)
  const sleepingRef = useRef(false)

  // Cached mascot center coordinates (recomputed on mount, expand, resize only)
  const centerRef = useRef({ cx: 0, cy: 0, valid: false })
  const lastPointerRef = useRef({ x: 0, y: 0, active: false })
  const rafIdRef = useRef(null)
  const pendingPointerRef = useRef(null)

  // Single-shot timeouts (never setInterval)
  const idleTimerRef = useRef(null)
  const stretchEndTimerRef = useRef(null)
  const sleepTimerRef = useRef(null)
  const wakeTimerRef = useRef(null)
  const hissFatigueTimerRef = useRef(null)
  const tapTimerRef = useRef(null)
  const switchClassTimerRef = useRef(null)

  const activeEffectRef = useRef(activeEffectId)
  const forcedPoseRef = useRef(forcedPose)
  const prefersReducedRef = useRef(prefersReduced)
  const isActiveRef = useRef(isActive)
  const hasEnteredRef = useRef(hasEntered)

  activeEffectRef.current = activeEffectId
  forcedPoseRef.current = forcedPose
  prefersReducedRef.current = prefersReduced
  isActiveRef.current = isActive
  hasEnteredRef.current = hasEntered

  const updateDomAttributes = useCallback((nextPose, nextZone) => {
    const el = catRef.current
    if (!el) return
    el.setAttribute('data-pose', nextPose)
    el.setAttribute('data-zone', nextZone)
    el.setAttribute('data-swat-side', swatSideRef.current)
  }, [catRef])

  const triggerSwitchPop = useCallback(() => {
    const el = catRef.current
    if (!el || prefersReducedRef.current) return
    el.classList.remove('mascot-cat--switch')
    // Trigger reflow only on discrete idle switch (not in pointermove)
    void el.getBoundingClientRect()
    el.classList.add('mascot-cat--switch')
    if (switchClassTimerRef.current) clearTimeout(switchClassTimerRef.current)
    switchClassTimerRef.current = setTimeout(() => {
      if (catRef.current) {
        catRef.current.classList.remove('mascot-cat--switch')
      }
      switchClassTimerRef.current = null
    }, 220)
  }, [catRef])

  const commitPose = useCallback((nextPose, { pop = false } = {}) => {
    if (poseRef.current !== nextPose) {
      poseRef.current = nextPose
      setPose(nextPose)
      if (pop) {
        triggerSwitchPop()
      }
    }
    updateDomAttributes(poseRef.current, zoneRef.current)
  }, [triggerSwitchPop, updateDomAttributes])

  const commitZone = useCallback((nextZone) => {
    if (zoneRef.current !== nextZone) {
      zoneRef.current = nextZone
      setZone(nextZone)
    }
    updateDomAttributes(poseRef.current, zoneRef.current)
  }, [updateDomAttributes])

  const clearTimer = (ref) => {
    if (ref.current) {
      clearTimeout(ref.current)
      ref.current = null
    }
  }

  const clearAllTimers = useCallback(() => {
    clearTimer(idleTimerRef)
    clearTimer(stretchEndTimerRef)
    clearTimer(sleepTimerRef)
    clearTimer(wakeTimerRef)
    clearTimer(hissFatigueTimerRef)
    clearTimer(tapTimerRef)
    clearTimer(switchClassTimerRef)
    if (rafIdRef.current) {
      cancelAnimationFrame(rafIdRef.current)
      rafIdRef.current = null
    }
  }, [])

  const measureCenter = useCallback(() => {
    const el = catRef.current
    if (!el) {
      centerRef.current.valid = false
      return
    }
    const rect = el.getBoundingClientRect()
    if (rect.width > 0 && rect.height > 0) {
      centerRef.current = {
        cx: rect.left + rect.width / 2,
        cy: rect.top + rect.height / 2,
        valid: true,
      }
    }
  }, [catRef])

  const resetLook = useCallback(() => {
    const el = catRef.current
    if (!el) return
    el.style.setProperty('--look-x', '0px')
    el.style.setProperty('--look-y', '0px')
  }, [catRef])

  // Forward declarations via refs so timers can cross-call cleanly
  const scheduleIdleRef = useRef(() => {})
  const scheduleSleepRef = useRef(() => {})
  const evaluatePointerRef = useRef(() => {})

  scheduleIdleRef.current = () => {
    clearTimer(idleTimerRef)
    clearTimer(stretchEndTimerRef)

    if (
      !isActiveRef.current ||
      !hasEnteredRef.current ||
      prefersReducedRef.current ||
      document.hidden ||
      activeEffectRef.current ||
      forcedPoseRef.current ||
      sleepingRef.current ||
      wakingRef.current ||
      tapActiveRef.current ||
      zoneRef.current !== 'far'
    ) {
      return
    }

    const delay = randomRange(IDLE_MIN_MS, IDLE_MAX_MS)
    idleTimerRef.current = setTimeout(() => {
      idleTimerRef.current = null
      if (
        !isActiveRef.current ||
        prefersReducedRef.current ||
        document.hidden ||
        activeEffectRef.current ||
        forcedPoseRef.current ||
        sleepingRef.current ||
        wakingRef.current ||
        tapActiveRef.current ||
        zoneRef.current !== 'far'
      ) {
        return
      }

      const nextIdle = pickDifferent(IDLE_BEHAVIORS, lastIdleRef.current)
      lastIdleRef.current = nextIdle
      commitPose(nextIdle, { pop: true })

      // Stretch plays once (3s) then returns to sit until end of frame
      if (nextIdle === 'stretch') {
        clearTimer(stretchEndTimerRef)
        stretchEndTimerRef.current = setTimeout(() => {
          stretchEndTimerRef.current = null
          if (poseRef.current === 'stretch') {
            commitPose('sit')
          }
        }, 3000)
      }

      scheduleIdleRef.current()
    }, delay)
  }

  scheduleSleepRef.current = () => {
    clearTimer(sleepTimerRef)

    if (
      !isActiveRef.current ||
      !hasEnteredRef.current ||
      prefersReducedRef.current ||
      document.hidden ||
      forcedPoseRef.current
    ) {
      return
    }

    sleepTimerRef.current = setTimeout(() => {
      sleepTimerRef.current = null
      if (
        !isActiveRef.current ||
        prefersReducedRef.current ||
        document.hidden ||
        forcedPoseRef.current
      ) {
        return
      }

      // Only sleep if at sit or idle (not during watch, swat-hiss, tap, or effect)
      if (
        activeEffectRef.current ||
        tapActiveRef.current ||
        wakingRef.current ||
        zoneRef.current !== 'far'
      ) {
        // Wait until returning to sit, then restart 30s countdown
        return
      }

      clearTimer(idleTimerRef)
      clearTimer(stretchEndTimerRef)
      sleepingRef.current = true
      const nextSleep = pickDifferent(SLEEP_VARIANTS, lastSleepRef.current)
      lastSleepRef.current = nextSleep
      commitPose(nextSleep, { pop: true })
    }, SLEEP_AFTER_MS)
  }

  const startWake = useCallback(() => {
    if (!sleepingRef.current || wakingRef.current) return
    sleepingRef.current = false
    wakingRef.current = true
    clearTimer(idleTimerRef)
    clearTimer(stretchEndTimerRef)
    clearTimer(wakeTimerRef)

    commitPose('wake', { pop: true })

    wakeTimerRef.current = setTimeout(() => {
      wakeTimerRef.current = null
      wakingRef.current = false

      if (activeEffectRef.current || forcedPoseRef.current || !isActiveRef.current) {
        return
      }

      // If pointer is inside a radius now, transition straight to pointer reaction
      if (lastPointerRef.current.active && !isModalOpen()) {
        evaluatePointerRef.current(lastPointerRef.current.x, lastPointerRef.current.y)
        if (zoneRef.current !== 'far') {
          return
        }
      }

      commitPose('sit')
      scheduleIdleRef.current()
      scheduleSleepRef.current()
    }, WAKE_DURATION_MS)
  }, [commitPose])

  const exitToSit = useCallback(() => {
    clearTimer(hissFatigueTimerRef)
    r1FatiguedRef.current = false
    commitZone('far')
    resetLook()
    if (!activeEffectRef.current && !forcedPoseRef.current && !tapActiveRef.current && !sleepingRef.current && !wakingRef.current) {
      commitPose('sit')
      scheduleIdleRef.current()
      scheduleSleepRef.current()
    }
  }, [commitPose, commitZone, resetLook])

  evaluatePointerRef.current = (clientX, clientY) => {
    if (
      !isActiveRef.current ||
      !hasEnteredRef.current ||
      prefersReducedRef.current ||
      document.hidden ||
      activeEffectRef.current ||
      forcedPoseRef.current ||
      tapActiveRef.current
    ) {
      return
    }

    if (isModalOpen()) {
      if (zoneRef.current !== 'far') {
        exitToSit()
      }
      return
    }

    if (sleepingRef.current) {
      startWake()
      return
    }

    if (wakingRef.current) {
      return
    }

    if (!centerRef.current.valid) {
      measureCenter()
    }
    if (!centerRef.current.valid) return

    const dx = clientX - centerRef.current.cx
    const dy = clientY - centerRef.current.cy
    const dist = Math.hypot(dx, dy)

    const prevZone = zoneRef.current
    let nextZone = prevZone

    if (prevZone === 'far') {
      if (dist < RADIUS_NEAR) nextZone = 'r1'
      else if (dist < RADIUS_FAR) nextZone = 'r2'
      else nextZone = 'far'
    } else if (prevZone === 'r2') {
      if (dist < RADIUS_NEAR) nextZone = 'r1'
      else if (dist > RADIUS_FAR_EXIT) nextZone = 'far'
      else nextZone = 'r2'
    } else if (prevZone === 'r1') {
      if (dist > RADIUS_FAR_EXIT) nextZone = 'far'
      else if (dist > RADIUS_NEAR_EXIT) nextZone = 'r2'
      else nextZone = 'r1'
    }

    // Update pupil look CSS vars directly on DOM ref (no React state update)
    if (nextZone === 'r2' || (nextZone === 'r1' && r1FatiguedRef.current)) {
      const el = catRef.current
      if (el) {
        const clamped = Math.min(dist, RADIUS_FAR)
        const scale = dist > 0.001 ? (clamped / RADIUS_FAR) * 3 : 0
        const lx = dist > 0.001 ? (dx / dist) * scale : 0
        const ly = dist > 0.001 ? (dy / dist) * scale : 0
        el.style.setProperty('--look-x', `${lx.toFixed(2)}px`)
        el.style.setProperty('--look-y', `${ly.toFixed(2)}px`)
      }
    }

    if (nextZone === prevZone) return

    // Zone changed
    if (prevZone === 'r1' && nextZone !== 'r1') {
      clearTimer(hissFatigueTimerRef)
      r1FatiguedRef.current = false
    }

    commitZone(nextZone)

    if (nextZone === 'far') {
      resetLook()
      commitPose('sit')
      scheduleIdleRef.current()
      scheduleSleepRef.current()
      return
    }

    // Entering r2 or r1 cancels idle and pauses sleep
    clearTimer(idleTimerRef)
    clearTimer(stretchEndTimerRef)
    clearTimer(sleepTimerRef)

    if (nextZone === 'r2') {
      commitPose('watch', { pop: prevZone === 'far' })
      return
    }

    if (nextZone === 'r1') {
      if (r1FatiguedRef.current) {
        commitPose('watch')
      } else {
        // Choose swat side only upon entering swat-hiss
        swatSideRef.current = dx > 0 ? 'right' : 'left'
        commitPose('swat-hiss', { pop: true })
        clearTimer(hissFatigueTimerRef)
        hissFatigueTimerRef.current = setTimeout(() => {
          hissFatigueTimerRef.current = null
          if (zoneRef.current === 'r1' && !tapActiveRef.current && !activeEffectRef.current && !forcedPoseRef.current) {
            r1FatiguedRef.current = true
            commitPose('watch')
          }
        }, HISS_MAX_MS)
      }
    }
  }

  // Handle tap / click directly on .mascot-cat (FE-MO-03 §7.5)
  const handleCatPointerDown = useCallback((e) => {
    if (
      prefersReducedRef.current ||
      !isActiveRef.current ||
      activeEffectRef.current ||
      forcedPoseRef.current ||
      isModalOpen()
    ) {
      return
    }

    const now = Date.now()
    if (tapActiveRef.current || now < tapCooldownUntilRef.current) {
      return
    }

    // Reset sleep timer on interaction
    scheduleSleepRef.current()

    if (sleepingRef.current) {
      sleepingRef.current = false
      clearTimer(wakeTimerRef)
      wakingRef.current = false
    }

    clearTimer(idleTimerRef)
    clearTimer(stretchEndTimerRef)
    clearTimer(hissFatigueTimerRef)

    if (!centerRef.current.valid) {
      measureCenter()
    }
    const dx = centerRef.current.valid ? e.clientX - centerRef.current.cx : -1
    swatSideRef.current = dx > 0 ? 'right' : 'left'

    tapActiveRef.current = true
    tapCooldownUntilRef.current = now + TAP_DURATION_MS + TAP_COOLDOWN_MS

    // On touch/pen keep data-zone as 'far' per TC-FE-MO-03-24
    if (e.pointerType !== 'mouse') {
      commitZone('far')
    }

    commitPose('swat-hiss', { pop: true })

    clearTimer(tapTimerRef)
    tapTimerRef.current = setTimeout(() => {
      tapTimerRef.current = null
      tapActiveRef.current = false

      if (activeEffectRef.current || forcedPoseRef.current || !isActiveRef.current) {
        return
      }

      if (e.pointerType === 'mouse' && lastPointerRef.current.active && !isModalOpen()) {
        // Re-evaluate mouse zone
        zoneRef.current = 'far'
        evaluatePointerRef.current(lastPointerRef.current.x, lastPointerRef.current.y)
        if (zoneRef.current !== 'far') {
          return
        }
      }

      commitPose('sit')
      scheduleIdleRef.current()
      scheduleSleepRef.current()
    }, TAP_DURATION_MS)
  }, [commitPose, commitZone, measureCenter])

  // Sync effect & forcedPose overrides (highest priority)
  useEffect(() => {
    if (!isActive) return

    if (activeEffectId) {
      clearTimer(idleTimerRef)
      clearTimer(stretchEndTimerRef)
      clearTimer(hissFatigueTimerRef)
      clearTimer(tapTimerRef)
      clearTimer(wakeTimerRef)
      tapActiveRef.current = false
      sleepingRef.current = false
      wakingRef.current = false
      r1FatiguedRef.current = false
      commitZone('far')
      resetLook()
      commitPose(`effect-${activeEffectId}`)
      return
    }

    if (forcedPose) {
      clearTimer(idleTimerRef)
      clearTimer(stretchEndTimerRef)
      clearTimer(sleepTimerRef)
      clearTimer(hissFatigueTimerRef)
      clearTimer(tapTimerRef)
      sleepingRef.current = forcedPose === 'loaf' || forcedPose === 'sleep-curl'
      wakingRef.current = false
      commitPose(forcedPose, { pop: true })
      return
    }

    // Returning from effect or cleared forcedPose -> sit and restart idle + sleep
    if (poseRef.current.startsWith('effect-') || (!sleepingRef.current && !wakingRef.current && zoneRef.current === 'far')) {
      commitPose('sit')
      scheduleIdleRef.current()
      scheduleSleepRef.current()
    }
  }, [activeEffectId, forcedPose, isActive, commitPose, commitZone, resetLook])

  // DEV "Sleep now" trigger
  useEffect(() => {
    if (!sleepNowNonce || !isActive || prefersReduced || activeEffectId) return
    clearTimer(idleTimerRef)
    clearTimer(stretchEndTimerRef)
    clearTimer(sleepTimerRef)
    clearTimer(hissFatigueTimerRef)
    tapActiveRef.current = false
    wakingRef.current = false
    r1FatiguedRef.current = false
    sleepingRef.current = true
    commitZone('far')
    resetLook()
    const nextSleep = pickDifferent(SLEEP_VARIANTS, lastSleepRef.current)
    lastSleepRef.current = nextSleep
    commitPose(nextSleep, { pop: true })
  }, [sleepNowNonce, isActive, prefersReduced, activeEffectId, commitPose, commitZone, resetLook])

  // Re-measure mascot center after route/section transitions (e.g. Welcome bottom-right <-> App sidebar dock)
  useEffect(() => {
    if (!isActive) return
    const id = requestAnimationFrame(() => {
      measureCenter()
    })
    return () => cancelAnimationFrame(id)
  }, [isActive, section, measureCenter])

  // Main lifecycle: listeners, visibility, resize, modal observer, timers
  useEffect(() => {
    if (!isActive || prefersReduced) {
      clearAllTimers()
      sleepingRef.current = false
      wakingRef.current = false
      tapActiveRef.current = false
      r1FatiguedRef.current = false
      lastPointerRef.current.active = false
      commitZone('far')
      resetLook()
      commitPose('sit')
      return
    }

    measureCenter()
    updateDomAttributes(poseRef.current, zoneRef.current)

    if (hasEntered && !activeEffectRef.current && !forcedPoseRef.current) {
      scheduleIdleRef.current()
      scheduleSleepRef.current()
    }

    const handleActivity = (e) => {
      if (document.hidden || forcedPoseRef.current) return

      if (e && e.type === 'pointermove' && e.pointerType === 'mouse') {
        lastPointerRef.current = { x: e.clientX, y: e.clientY, active: true }
        pendingPointerRef.current = { x: e.clientX, y: e.clientY }
        if (!rafIdRef.current) {
          rafIdRef.current = requestAnimationFrame(() => {
            rafIdRef.current = null
            const pt = pendingPointerRef.current
            pendingPointerRef.current = null
            if (pt) {
              evaluatePointerRef.current(pt.x, pt.y)
            }
          })
        }
      }

      if (sleepingRef.current) {
        startWake()
      } else if (!activeEffectRef.current) {
        scheduleSleepRef.current()
      }
    }

    const handlePointerLeave = () => {
      lastPointerRef.current.active = false
      if (zoneRef.current !== 'far') {
        exitToSit()
      }
    }

    const handleResize = () => {
      measureCenter()
    }

    const handleVisibilityChange = () => {
      if (document.hidden) {
        clearAllTimers()
        sleepingRef.current = false
        wakingRef.current = false
        tapActiveRef.current = false
        r1FatiguedRef.current = false
        lastPointerRef.current.active = false
        commitZone('far')
        resetLook()
      } else {
        measureCenter()
        if (!activeEffectRef.current && !forcedPoseRef.current) {
          commitPose('sit')
          scheduleIdleRef.current()
          scheduleSleepRef.current()
        }
      }
    }

    // Re-evaluate pointer zone when a modal opens or closes (FE-MO-03 §7.4, TC-21)
    let hadModal = isModalOpen()
    const modalObserver = new MutationObserver(() => {
      const nowModal = isModalOpen()
      if (nowModal === hadModal) return
      hadModal = nowModal
      if (nowModal) {
        if (zoneRef.current !== 'far') {
          exitToSit()
        }
      } else if (lastPointerRef.current.active) {
        evaluatePointerRef.current(lastPointerRef.current.x, lastPointerRef.current.y)
      }
    })
    modalObserver.observe(document.body, { childList: true, subtree: true })

    window.addEventListener('pointermove', handleActivity, { passive: true })
    window.addEventListener('pointerdown', handleActivity, { passive: true })
    window.addEventListener('keydown', handleActivity, { passive: true })
    window.addEventListener('wheel', handleActivity, { passive: true })
    window.addEventListener('scroll', handleActivity, { passive: true })
    window.addEventListener('touchstart', handleActivity, { passive: true })
    window.addEventListener('resize', handleResize, { passive: true })
    window.addEventListener('blur', handlePointerLeave)
    document.documentElement.addEventListener('pointerleave', handlePointerLeave)
    document.addEventListener('visibilitychange', handleVisibilityChange)

    return () => {
      clearAllTimers()
      modalObserver.disconnect()
      window.removeEventListener('pointermove', handleActivity)
      window.removeEventListener('pointerdown', handleActivity)
      window.removeEventListener('keydown', handleActivity)
      window.removeEventListener('wheel', handleActivity)
      window.removeEventListener('scroll', handleActivity)
      window.removeEventListener('touchstart', handleActivity)
      window.removeEventListener('resize', handleResize)
      window.removeEventListener('blur', handlePointerLeave)
      document.documentElement.removeEventListener('pointerleave', handlePointerLeave)
      document.removeEventListener('visibilitychange', handleVisibilityChange)
    }
  }, [
    isActive,
    hasEntered,
    prefersReduced,
    clearAllTimers,
    commitPose,
    commitZone,
    exitToSit,
    measureCenter,
    resetLook,
    startWake,
    updateDomAttributes,
  ])

  return {
    pose,
    zone,
    handleCatPointerDown,
  }
}
