import { useEffect, useRef } from 'react'
import { useLocation } from 'react-router-dom'

/**
 * PointerFx — ui-spec §4.5, FE-D-11, FE-MO-04 §10, FE-D-22, FE-D-34
 * Global pointer effects orchestrator using event delegation.
 * Adds glow, lean, tilt, magnet-far, and smooth rAF-lerped magnet-strong pull via CSS variables.
 * Only runs on fine pointer devices (mouse) when reduced-motion is not preferred.
 */
export default function PointerFx() {
  const location = useLocation()
  const magnetsRef = useRef([])
  const magnetStateRef = useRef(new WeakMap())
  const currentTargetRef = useRef(null)
  const rafIdRef = useRef(null)
  const mousePosRef = useRef({ x: -9999, y: -9999, active: false })

  // Refresh magnet elements when route changes or DOM mounts
  useEffect(() => {
    const updateMagnets = () => {
      magnetsRef.current = Array.from(
        document.querySelectorAll('[data-fx~="magnet-far"], [data-fx~="magnet-strong"]')
      )
    }
    updateMagnets()
    const timer = setTimeout(updateMagnets, 200)
    return () => clearTimeout(timer)
  }, [location.pathname])

  useEffect(() => {
    const hoverMq = window.matchMedia('(hover: hover) and (pointer: fine)')
    const motionMq = window.matchMedia('(prefers-reduced-motion: reduce)')

    let isEnabled = hoverMq.matches && !motionMq.matches

    const clearTargetProps = (el) => {
      if (!el || !el.style) return
      el.style.removeProperty('--fx-x')
      el.style.removeProperty('--fx-y')
      const fx = el.getAttribute('data-fx') || ''
      if (!fx.includes('magnet-far') && !fx.includes('magnet-strong')) {
        el.style.removeProperty('--fx-tx')
        el.style.removeProperty('--fx-ty')
      }
      el.style.removeProperty('--fx-rx')
      el.style.removeProperty('--fx-ry')
    }

    const clearAll = () => {
      if (currentTargetRef.current) {
        clearTargetProps(currentTargetRef.current)
        currentTargetRef.current = null
      }
      for (const magnet of magnetsRef.current) {
        magnet.style.removeProperty('--fx-tx')
        magnet.style.removeProperty('--fx-ty')
        magnetStateRef.current.delete(magnet)
      }
      mousePosRef.current.active = false
    }

    const scheduleFrame = () => {
      if (rafIdRef.current === null) {
        rafIdRef.current = requestAnimationFrame(updateFrame)
      }
    }

    const onPointerMove = (e) => {
      if (!isEnabled || (e.pointerType && e.pointerType !== 'mouse')) return
      mousePosRef.current = { x: e.clientX, y: e.clientY, active: true }
      scheduleFrame()
    }

    const updateFrame = () => {
      rafIdRef.current = null
      if (!isEnabled) return

      const { x, y, active } = mousePosRef.current
      let needsAnotherFrame = false

      // 1. Process magnet-far and magnet-strong elements
      for (const magnet of magnetsRef.current) {
        if (
          !magnet.isConnected ||
          magnet.closest('[data-fx="off"]') ||
          magnet.disabled ||
          magnet.getAttribute('aria-disabled') === 'true'
        ) {
          continue
        }

        const fx = magnet.getAttribute('data-fx') || ''
        const isStrong = fx.includes('magnet-strong')
        const radius = isStrong ? 120 : 56
        const maxX = isStrong ? 18 : 10
        const maxY = isStrong ? 14 : 10
        const factor = isStrong ? 0.42 : 0.3

        const rect = magnet.getBoundingClientRect()
        if (rect.width === 0 || rect.height === 0) continue

        const isNear =
          active &&
          x >= rect.left - radius &&
          x <= rect.right + radius &&
          y >= rect.top - radius &&
          y <= rect.bottom + radius

        let targetTx = 0
        let targetTy = 0
        if (isNear) {
          const cx = rect.left + rect.width / 2
          const cy = rect.top + rect.height / 2
          targetTx = Math.max(-maxX, Math.min(maxX, factor * (x - cx)))
          targetTy = Math.max(-maxY, Math.min(maxY, factor * (y - cy)))
        }

        if (isStrong) {
          // Smooth rAF lerp for strong Hero CTA magnet
          let state = magnetStateRef.current.get(magnet)
          if (!state) {
            state = { tx: 0, ty: 0 }
            magnetStateRef.current.set(magnet, state)
          }
          const lerp = isNear ? 0.22 : 0.14
          state.tx += (targetTx - state.tx) * lerp
          state.ty += (targetTy - state.ty) * lerp

          if (Math.abs(targetTx - state.tx) > 0.08 || Math.abs(targetTy - state.ty) > 0.08) {
            needsAnotherFrame = true
          } else {
            state.tx = targetTx
            state.ty = targetTy
          }

          if (Math.abs(state.tx) < 0.05 && Math.abs(state.ty) < 0.05 && !isNear) {
            magnet.style.removeProperty('--fx-tx')
            magnet.style.removeProperty('--fx-ty')
          } else {
            magnet.style.setProperty('--fx-tx', `${state.tx.toFixed(2)}px`)
            magnet.style.setProperty('--fx-ty', `${state.ty.toFixed(2)}px`)
          }
        } else if (isNear) {
          magnet.style.setProperty('--fx-tx', `${targetTx.toFixed(1)}px`)
          magnet.style.setProperty('--fx-ty', `${targetTy.toFixed(1)}px`)
        } else if (magnet.style.getPropertyValue('--fx-tx')) {
          magnet.style.removeProperty('--fx-tx')
          magnet.style.removeProperty('--fx-ty')
        }
      }

      // 2. Process element under pointer (scoped to Welcome buttons & explicit [data-fx] opt-ins)
      if (active) {
        const rawEl = document.elementFromPoint(x, y)
        let target = rawEl
          ? rawEl.closest('[data-fx], .welcome-page button, .welcome-page .btn, .welcome-page a.btn')
          : null

        // Check exclusions (disabled or data-fx="off")
        if (
          target &&
          (target.closest('[data-fx="off"]') ||
            target.disabled ||
            target.getAttribute('aria-disabled') === 'true')
        ) {
          target = null
        }

        if (currentTargetRef.current && currentTargetRef.current !== target) {
          clearTargetProps(currentTargetRef.current)
          currentTargetRef.current = null
        }

        if (target) {
          currentTargetRef.current = target
          const rect = target.getBoundingClientRect()
          const fxX = x - rect.left
          const fxY = y - rect.top

          target.style.setProperty('--fx-x', `${fxX.toFixed(1)}px`)
          target.style.setProperty('--fx-y', `${fxY.toFixed(1)}px`)

          // Tilt for Welcome cards [data-fx~="card"]
          const fx = target.getAttribute('data-fx') || ''
          if (fx.includes('card')) {
            const cx = rect.width / 2
            const cy = rect.height / 2
            const rx = Math.max(-8, Math.min(8, -((fxY - cy) / cy) * 8))
            const ry = Math.max(-8, Math.min(8, ((fxX - cx) / cx) * 8))
            target.style.setProperty('--fx-rx', `${rx.toFixed(1)}deg`)
            target.style.setProperty('--fx-ry', `${ry.toFixed(1)}deg`)
          }
        }
      }

      if (needsAnotherFrame) {
        rafIdRef.current = requestAnimationFrame(updateFrame)
      }
    }

    const onPointerOut = (e) => {
      if (!e.relatedTarget) {
        clearAll()
        if (rafIdRef.current) {
          cancelAnimationFrame(rafIdRef.current)
          rafIdRef.current = null
        }
      }
    }

    const checkState = () => {
      const next = hoverMq.matches && !motionMq.matches
      if (next !== isEnabled) {
        isEnabled = next
        if (!isEnabled) {
          clearAll()
        }
      }
    }

    document.addEventListener('pointermove', onPointerMove, { passive: true })
    document.addEventListener('pointerout', onPointerOut, { passive: true })
    hoverMq.addEventListener('change', checkState)
    motionMq.addEventListener('change', checkState)

    return () => {
      document.removeEventListener('pointermove', onPointerMove)
      document.removeEventListener('pointerout', onPointerOut)
      hoverMq.removeEventListener('change', checkState)
      motionMq.removeEventListener('change', checkState)
      if (rafIdRef.current) {
        cancelAnimationFrame(rafIdRef.current)
      }
      clearAll()
    }
  }, [])

  return null
}
