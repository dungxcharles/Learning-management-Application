import { useState, useRef, useEffect, useCallback } from 'react'
import MediaSlot from '../MediaSlot.jsx'
import { STRINGS } from '../../constants/strings.js'
import { subscribeScroll } from '../../utils/scrollScheduler.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

const STAGE_SCROLL_PX = 1220

function clamp(v, min, max) {
  return v < min ? min : v > max ? max : v
}

function smoothstep(edge0, edge1, x) {
  const t = clamp((x - edge0) / (edge1 - edge0), 0, 1)
  return t * t * (3 - 2 * t)
}

/**
 * Computes continuous symmetric Hero + IntroVideo parameters (FE-D-35):
 * - Enter (140..600px): glides up (+220px -> 0), fades in (0 -> 1), grows 0.45 -> 1.00
 * - Hold  (600..820px): full-bleed 100% viewport (navbar auto-hidden)
 * - Exit  (820..1180px): exact reverse — shrinks 1.00 -> 0.45, glides up & out (0 -> -220px),
 *   fades out (1 -> 0) right as TestimonialsMarquee glides up immediately into view.
 */
function computeStageMetrics(scrolledPx) {
  const heroAlpha = 1 - smoothstep(130, 270, scrolledPx)
  const heroY = -44 * smoothstep(110, 270, scrolledPx)

  const enterAlpha = smoothstep(140, 210, scrolledPx)
  const exitAlpha = 1 - smoothstep(1090, 1185, scrolledPx)
  const videoAlpha = enterAlpha * exitAlpha

  const enterY = (1 - smoothstep(150, 320, scrolledPx)) * 220
  const exitY = -smoothstep(1020, 1190, scrolledPx) * 220
  const videoY = enterY + exitY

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
  } else if (scrolledPx <= 820) {
    scale = 1.0 // full-bleed hold
  } else if (scrolledPx < 1180) {
    const t = (scrolledPx - 820) / 360
    scale = 1.0 - 0.55 * smoothstep(0, 1, t) // exact mirror shrink: 1.00 -> 0.45
  } else {
    scale = 0.45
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
  const [isVisible, setIsVisible] = useState(false)
  const [userPaused, setUserPaused] = useState(false)
  const visibleRef = useRef(false)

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
    if (!isScrubMode || typeof window === 'undefined') {
      if (typeof document !== 'undefined') {
        delete document.documentElement.dataset.welcomeNavHidden
      }
      return
    }

    let navHidden = false
    const setNavHidden = (next) => {
      if (next === navHidden) return
      navHidden = next
      if (next) {
        document.documentElement.dataset.welcomeNavHidden = 'true'
      } else {
        delete document.documentElement.dataset.welcomeNavHidden
      }
    }

    const update = () => {
      const stage = stageRef.current
      const heroLayer = heroLayerRef.current
      const videoLayer = videoLayerRef.current
      const frame = frameRef.current
      if (!stage || !heroLayer || !videoLayer || !frame) return

      const rect = stage.getBoundingClientRect()
      const vh = window.innerHeight || 800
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

      // Auto-hide Welcome navbar when video reaches near full-screen so it fills 100% of viewport;
      // reveal again when scrolling back up or past the video stage.
      const inVideoView = rect.bottom > vh * 0.35
      const shouldHideNav = inVideoView && (navHidden ? scale >= 0.84 : scale >= 0.88)
      setNavHidden(shouldHideNav)

      if (videoAlpha > 0.02 && !visibleRef.current) {
        visibleRef.current = true
        setIsVisible(true)
      } else if (videoAlpha <= 0.01 && visibleRef.current) {
        visibleRef.current = false
        setIsVisible(false)
      }
    }

    update()
    const unsubscribe = subscribeScroll(update)
    return () => {
      unsubscribe()
      delete document.documentElement.dataset.welcomeNavHidden
    }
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

        {/* Layer 2: Continuously growing IntroVideo (plays immediately as soon as visible) */}
        <div ref={videoLayerRef} className="intro-video-layer">
          <div ref={frameRef} className="intro-video-frame">
            <MediaSlot
              slot="media-intro"
              title={label}
              ariaLabel={label}
              placeholderText={placeholder}
              controls={isVisible}
              autoPlay={isVisible && !userPaused}
              isActive={isVisible && !userPaused}
              preload="auto"
              threshold={0.05}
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
