import { useState, useRef, useEffect, useCallback } from 'react'
import { ASSET_MANIFEST } from '../assets/manifest.js'

/**
 * MediaSlot — ui-spec §4.3, §6.1 (FE-WEL-02, FE-MO-04, FE-WEL-10, FE-WEL-14)
 * Minimal product-demo video player:
 * - Zero native browser controls (no speed/volume/fullscreen chrome)
 * - Click anywhere on video to pause/play with a centered pure-CSS pause emblem
 * - Hover reveals only a slim bottom progress bar (click or drag to scrub)
 * - Keyboard accessible (Space/Enter play-pause, Left/Right seek ±2s)
 */
export default function MediaSlot({
  slot,
  className = '',
  style = {},
  title = '',
  ariaLabel = '',
  isActive = true,
  controls = true,
  autoPlay = true,
  preload,
  objectFit = 'contain',
  placeholderText = '',
  onUserInteract,
  threshold = 0.3,
}) {
  const [failed, setFailed] = useState(false)
  const [userPaused, setUserPaused] = useState(false)
  const [isPaused, setIsPaused] = useState(!autoPlay)
  const [progress, setProgress] = useState(0)
  const [isScrubbing, setIsScrubbing] = useState(false)
  const [isFullscreen, setIsFullscreen] = useState(false)

  const playerRef = useRef(null)
  const videoRef = useRef(null)
  const scrubTrackRef = useRef(null)
  const inViewRef = useRef(false)
  const isScrubbingRef = useRef(false)
  const onUserInteractRef = useRef(onUserInteract)
  onUserInteractRef.current = onUserInteract

  const meta = ASSET_MANIFEST[slot]

  // Sync smooth progress bar via rAF while playing
  useEffect(() => {
    const video = videoRef.current
    if (!video || failed) return

    let rafId = 0
    const tick = () => {
      if (!isScrubbingRef.current && video.duration > 0 && Number.isFinite(video.duration)) {
        setProgress(Math.min(1, Math.max(0, video.currentTime / video.duration)))
      }
      if (!video.paused && !video.ended) {
        rafId = requestAnimationFrame(tick)
      }
    }

    const onPlay = () => {
      setIsPaused(false)
      cancelAnimationFrame(rafId)
      rafId = requestAnimationFrame(tick)
    }
    const onPause = () => {
      setIsPaused(true)
      cancelAnimationFrame(rafId)
      if (video.duration > 0 && Number.isFinite(video.duration)) {
        setProgress(Math.min(1, Math.max(0, video.currentTime / video.duration)))
      }
    }
    const onTimeUpdate = () => {
      if (!isScrubbingRef.current && video.duration > 0 && Number.isFinite(video.duration)) {
        setProgress(Math.min(1, Math.max(0, video.currentTime / video.duration)))
      }
    }

    video.addEventListener('play', onPlay)
    video.addEventListener('pause', onPause)
    video.addEventListener('timeupdate', onTimeUpdate)
    video.addEventListener('loadedmetadata', onTimeUpdate)

    if (!video.paused) {
      rafId = requestAnimationFrame(tick)
    }

    return () => {
      cancelAnimationFrame(rafId)
      video.removeEventListener('play', onPlay)
      video.removeEventListener('pause', onPause)
      video.removeEventListener('timeupdate', onTimeUpdate)
      video.removeEventListener('loadedmetadata', onTimeUpdate)
    }
  }, [failed, slot])

  // Auto-play/pause when entering/leaving viewport (respects manual userPaused)
  useEffect(() => {
    const video = videoRef.current
    if (!video || failed) return

    if (!isActive || !autoPlay || userPaused) {
      video.pause()
      return
    }

    const observer = new IntersectionObserver(
      ([entry]) => {
        inViewRef.current = entry.isIntersecting
        if (entry.isIntersecting && isActive && autoPlay && !userPaused) {
          video.play().catch(() => {
            // Autoplay could be blocked by browser policy
          })
        } else {
          video.pause()
        }
      },
      { threshold }
    )

    observer.observe(video)
    return () => observer.disconnect()
  }, [failed, slot, isActive, autoPlay, userPaused, threshold])

  const togglePlayPause = useCallback(() => {
    const video = videoRef.current
    if (!video || failed) return
    if (video.paused) {
      setUserPaused(false)
      video.play().catch(() => {})
      onUserInteractRef.current?.({ type: 'play' })
    } else {
      setUserPaused(true)
      video.pause()
      onUserInteractRef.current?.({ type: 'pause' })
    }
  }, [failed])

  const seekToClientX = useCallback((clientX) => {
    const video = videoRef.current
    const track = scrubTrackRef.current
    if (!video || !track || !video.duration || !Number.isFinite(video.duration)) return
    const rect = track.getBoundingClientRect()
    if (rect.width <= 0) return
    const ratio = Math.min(1, Math.max(0, (clientX - rect.left) / rect.width))
    video.currentTime = ratio * video.duration
    setProgress(ratio)
  }, [])

  const handleScrubPointerDown = (e) => {
    e.stopPropagation()
    e.preventDefault()
    isScrubbingRef.current = true
    setIsScrubbing(true)
    e.currentTarget.setPointerCapture?.(e.pointerId)
    seekToClientX(e.clientX)
  }

  const handleScrubPointerMove = (e) => {
    if (!isScrubbingRef.current) return
    e.stopPropagation()
    seekToClientX(e.clientX)
  }

  const handleScrubPointerUp = (e) => {
    if (!isScrubbingRef.current) return
    e.stopPropagation()
    isScrubbingRef.current = false
    setIsScrubbing(false)
    e.currentTarget.releasePointerCapture?.(e.pointerId)
  }

  useEffect(() => {
    const handleFsChange = () => {
      setIsFullscreen(document.fullscreenElement === playerRef.current)
    }
    document.addEventListener('fullscreenchange', handleFsChange)
    return () => document.removeEventListener('fullscreenchange', handleFsChange)
  }, [])

  const toggleFullscreen = useCallback((e) => {
    e?.stopPropagation()
    const el = playerRef.current
    if (!el) return
    if (document.fullscreenElement === el) {
      document.exitFullscreen?.().catch(() => {})
    } else {
      el.requestFullscreen?.().catch(() => {})
    }
  }, [])

  const handleKeyDown = (e) => {
    const video = videoRef.current
    if (!video || failed) return
    if (e.key === ' ' || e.key === 'Enter') {
      e.preventDefault()
      togglePlayPause()
    } else if (e.key === 'f' || e.key === 'F') {
      e.preventDefault()
      toggleFullscreen()
    } else if (e.key === 'ArrowRight' && video.duration) {
      e.preventDefault()
      video.currentTime = Math.min(video.duration, video.currentTime + 2)
    } else if (e.key === 'ArrowLeft' && video.duration) {
      e.preventDefault()
      video.currentTime = Math.max(0, video.currentTime - 2)
    }
  }

  const computedStyle = {
    aspectRatio: meta?.aspect || '16/10',
    width: '100%',
    ...style,
  }

  if (!meta || failed) {
    const slotName = slot?.replace(/^media-/, '') || slot
    const labelText = placeholderText || `Video: ${slotName}`
    return (
      <div
        className={`media-placeholder ${className}`}
        style={{
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          border: '1px dashed var(--color-border)',
          borderRadius: 'var(--radius-sm)',
          backgroundColor: 'var(--color-surface)',
          color: 'var(--color-text-faint)',
          fontSize: '13px',
          fontFamily: 'var(--font-mono)',
          boxSizing: 'border-box',
          padding: '16px',
          ...computedStyle,
        }}
        role="region"
        aria-label={ariaLabel || title || labelText}
      >
        <span>{labelText}</span>
      </div>
    )
  }

  const showPauseBadge = userPaused || (isPaused && !autoPlay)

  return (
    <div
      ref={playerRef}
      className={`media-slot-player${showPauseBadge ? ' is-paused' : ''}${isScrubbing ? ' is-scrubbing' : ''}${isFullscreen ? ' is-fullscreen' : ''} ${className}`}
      style={{
        borderRadius: 'var(--radius-sm)',
        ...computedStyle,
      }}
      data-fx="off"
      role="region"
      tabIndex={controls ? 0 : -1}
      aria-label={`${ariaLabel || title || slot} (${isPaused ? 'Paused, click to play' : 'Playing, click to pause'})`}
      onClick={controls ? togglePlayPause : undefined}
      onKeyDown={controls ? handleKeyDown : undefined}
    >
      <video
        ref={videoRef}
        muted
        loop
        playsInline
        preload={preload || (isActive ? 'auto' : 'none')}
        poster={meta.poster}
        className="media-video"
        style={{
          width: '100%',
          height: '100%',
          objectFit,
          display: 'block',
        }}
        onError={() => setFailed(true)}
        title={title}
      >
        <source src={meta.src} type="video/mp4" />
      </video>

      {/* Centered pure-CSS pause emblem shown when paused */}
      {controls && (
        <div className="media-pause-badge" aria-hidden="true">
          <span className="media-pause-bar" />
          <span className="media-pause-bar" />
        </div>
      )}

      {/* Hover-only fullscreen toggle button (pure CSS corners, zero icon/emoji) */}
      {controls && (
        <button
          type="button"
          className="media-fs-btn"
          data-fx="off"
          aria-label={isFullscreen ? 'Exit full screen' : 'Enter full screen'}
          title={isFullscreen ? 'Exit full screen (F)' : 'Full screen (F)'}
          onClick={toggleFullscreen}
        >
          <span className="media-fs-icon" aria-hidden="true">
            <span className="media-fs-c media-fs-tl" />
            <span className="media-fs-c media-fs-tr" />
            <span className="media-fs-c media-fs-bl" />
            <span className="media-fs-c media-fs-br" />
          </span>
        </button>
      )}

      {/* Hover-only slim bottom progress scrub bar */}
      {controls && (
        <div
          ref={scrubTrackRef}
          className="media-scrub-hit"
          role="slider"
          aria-label="Video progress"
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={Math.round(progress * 100)}
          onClick={(e) => e.stopPropagation()}
          onPointerDown={handleScrubPointerDown}
          onPointerMove={handleScrubPointerMove}
          onPointerUp={handleScrubPointerUp}
          onPointerCancel={handleScrubPointerUp}
        >
          <div className="media-scrub-track">
            <div
              className="media-scrub-fill"
              style={{ transform: `scaleX(${progress.toFixed(4)})` }}
            />
          </div>
        </div>
      )}
    </div>
  )
}
