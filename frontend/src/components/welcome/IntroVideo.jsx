import { useState, useRef, useEffect, useCallback } from 'react'
import MediaSlot from '../MediaSlot.jsx'
import { STRINGS } from '../../constants/strings.js'
import { subscribeScroll } from '../../utils/scrollScheduler.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

const STAGE_SCROLL_PX = 760

function clamp(v, min, max) {
  return v < min ? min : v > max ? max : v
}

function smoothstep(edge0, edge1, x) {
  const t = clamp((x - edge0) / (edge1 - edge0), 0, 1)
  return t * t * (3 - 2 * t)
}

/**
 * Computes continuous Hero + IntroVideo parameters (FE-D-35, 1 detent ≈ 100px):
 * - No static pop-up: as soon as video glides up from below (~150px), it is ALREADY growing continuously
 * - 150..300px (entering through detent 3): scale grows smoothly 0.45 -> 0.68 while gliding to center
 * - 300..500px (detent 3 -> detent 5): scale grows smoothly 0.68 -> 0.95 (exact 95% at 500px)
 * - 500..600px (detent 5 -> detent 6): scale grows smoothly 0.95 -> 1.00 (full-bleed at 600px)
 * - 600..760px: Brief full-bleed hold before TestimonialsMarquee
 */
function computeStageMetrics(scrolledPx) {
  const heroAlpha = 1 - smoothstep(130, 270, scrolledPx)
  const heroY = -44 * smoothstep(110, 270, scrolledPx)

  const videoAlpha = smoothstep(140, 210, scrolledPx)
  const videoY = (1 - smoothstep(150, 320, scrolledPx)) * 220

  let scale = 0.45
  if (scrolledPx <= 150) {
    scale = 0.45
  } else if (scrolledPx <= 300) {
    const t = (scrolledPx - 150) / 150
    scale = 0.45 + 0.23 * t // continuous growth: 0.45 -> 0.68 at detent 3
  } else if (scrolledPx <= 500) {
    const t = (scrolledPx - 300) / 200
    const eased = 0.25 * (t * (2 - t)) + 0.75 * t
    scale = 0.68 + 0.27 * eased // exact 0.95 at detent 5 (500px)
  } else if (scrolledPx < 600) {
    const t = (scrolledPx - 500) / 100
    scale = 0.95 + 0.05 * smoothstep(0, 1, t) // exact 1.00 at detent 6 (600px)
  } else {
    scale = 1.0
  }

  const radiusProgress = clamp((scale - 0.45) / 0.55, 0, 1)
  const borderRadius = (24 * (1 - radiusProgress)) / scale
  const shadowAlpha = (1 - radiusProgress) * 22

  return { heroAlpha, heroY, videoAlpha, videoY, scale, borderRadius, shadowAlpha }
}

/**
 * IntroVideo — FE-WEL-10 §3, FE-D-27, FE-D-34, FE-D-35
 * Coupled with WelcomeHero in `.hero-intro-stage` on desktop (>=1024x720, no reduced motion)
 * so video glides up already scaling smoothly through detents 3 / 5 / 6.
 */
export default function IntroVideo({ hero = null }) {
  const stageRef = useRef(null)
  const heroLayerRef = useRef(null)
  const videoLayerRef = useRef(null)
  const frameRef = useRef(null)
  const prefersReduced = usePrefersReducedMotion()
  const [isDesktopLarge, setIsDesktopLarge] = useState(false)
  const [isExpanded, setIsExpanded] = useState(false)
  const [userPaused, setUserPaused] = useState(false)
  const expandedRef = useRef(false)

  const isScrubMode = isDesktopLarge && !prefersReduced

  useEffect(() => {
    if (typeof window === 'undefined') return
    const mq = window.matchMedia('(min-width: 1024px) and (min-height: 720px)')
    const update = () => setIsDesktopLarge(mq.matches)
    update()
    mq.addEventListener('change', update)
    return () => mq.removeEventListener('change', update)
  }, [])

  useEffect(() => {
    if (!isScrubMode || typeof window === 'undefined') return

    const update = () => {
      const stage = stageRef.current
      const heroLayer = heroLayerRef.current
      const videoLayer = videoLayerRef.current
      const frame = frameRef.current
      if (!stage || !heroLayer || !videoLayer || !frame) return

      const rect = stage.getBoundingClientRect()
      const scrolledPx = clamp(-rect.top, 0, STAGE_SCROLL_PX)
      const { heroAlpha, heroY, videoAlpha, videoY, scale, borderRadius, shadowAlpha } =
        computeStageMetrics(scrolledPx)

      heroLayer.style.opacity = heroAlpha.toFixed(4)
      heroLayer.style.transform = `translate3d(0, ${heroY.toFixed(1)}px, 0)`
      heroLayer.style.visibility = heroAlpha <= 0.01 ? 'hidden' : 'visible'
      heroLayer.style.pointerEvents = heroAlpha <= 0.05 ? 'none' : 'auto'

      videoLayer.style.opacity = videoAlpha.toFixed(4)
      videoLayer.style.transform = `translate3d(0, ${videoY.toFixed(1)}px, 0)`
      videoLayer.style.visibility = videoAlpha <= 0.01 ? 'hidden' : 'visible'
      videoLayer.style.pointerEvents = videoAlpha <= 0.05 ? 'none' : 'auto'

      frame.style.transform = `scale(${scale.toFixed(4)})`
      frame.style.borderRadius = `${borderRadius.toFixed(2)}px`
      frame.style.setProperty('--intro-shadow-pct', `${shadowAlpha.toFixed(1)}%`)

      if (scale >= 0.99 && !expandedRef.current) {
        expandedRef.current = true
        setIsExpanded(true)
      } else if (scale < 0.93 && expandedRef.current) {
        expandedRef.current = false
        setIsExpanded(false)
      }
    }

    update()
    const unsubscribe = subscribeScroll(update)
    return () => unsubscribe()
  }, [isScrubMode])

  const handleUserInteract = useCallback((evt) => {
    if (evt.type === 'pause') {
      setUserPaused(true)
    } else if (evt.type === 'play') {
      setUserPaused(false)
    }
  }, [])

  const { label, placeholder } = STRINGS.welcome.intro

  if (!isScrubMode) {
    return (
      <>
        {hero}
        <section id="intro" className="intro-video intro-video--static">
          <div className="intro-video-static-inner">
            <MediaSlot
              slot="media-intro"
              title={label}
              ariaLabel={label}
              placeholderText={placeholder}
              controls
              autoPlay={!prefersReduced}
              isActive={!prefersReduced && !userPaused}
              objectFit="cover"
              onUserInteract={handleUserInteract}
              style={{
                width: '100%',
                aspectRatio: '16/9',
                borderRadius: 'var(--radius-md)',
              }}
            />
          </div>
        </section>
      </>
    )
  }

  return (
    <section
      id="intro"
      ref={stageRef}
      className="hero-intro-stage"
      style={{ '--stage-scroll': `${STAGE_SCROLL_PX}px` }}
    >
      <div className="hero-intro-sticky">
        {/* Layer 1: Centered Hero */}
        <div ref={heroLayerRef} className="hero-stage-layer">
          {hero}
        </div>

        {/* Layer 2: Continuously growing IntroVideo */}
        <div ref={videoLayerRef} className="intro-video-layer">
          <div ref={frameRef} className="intro-video-frame">
            <MediaSlot
              slot="media-intro"
              title={label}
              ariaLabel={label}
              placeholderText={placeholder}
              controls={isExpanded}
              autoPlay={isExpanded && !userPaused}
              isActive={isExpanded && !userPaused}
              preload="metadata"
              objectFit="cover"
              onUserInteract={handleUserInteract}
              style={{
                width: '100%',
                height: '100%',
                aspectRatio: 'unset',
                borderRadius: 'inherit',
              }}
            />
          </div>
        </div>
      </div>
    </section>
  )
}
