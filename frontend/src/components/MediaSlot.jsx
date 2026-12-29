import { useState, useRef, useEffect } from 'react'
import { ASSET_MANIFEST } from '../assets/manifest.js'

/**
 * MediaSlot — ui-spec §4.3, §6.1 (FE-WEL-02)
 * Renders video asset slot (16:10 aspect ratio), muted, looping, playsInline.
 * Autoplays when in view and pauses when scrolled out.
 * Falls back to 16:10 dashed placeholder with "Video: <name>".
 */
export default function MediaSlot({
  slot,
  className = '',
  style = {},
  title = '',
  ariaLabel = '',
  isActive = true,
  controls = false,
  autoPlay = true,
  preload,
  objectFit = 'cover',
  placeholderText = '',
  onUserInteract,
  threshold = 0.3,
}) {
  const [failed, setFailed] = useState(false)
  const videoRef = useRef(null)
  const meta = ASSET_MANIFEST[slot]
  const programmaticRef = useRef(false)
  const onUserInteractRef = useRef(onUserInteract)
  onUserInteractRef.current = onUserInteract

  useEffect(() => {
    setFailed(false)
  }, [slot])

  useEffect(() => {
    const video = videoRef.current
    if (!video || failed || meta?.type !== 'video') return

    if (!isActive || !autoPlay) {
      programmaticRef.current = true
      video.pause()
      return
    }

    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting && isActive && autoPlay) {
          programmaticRef.current = true
          video.play().catch(() => {
            // Autoplay could be blocked by browser policy
          })
        } else {
          programmaticRef.current = true
          video.pause()
        }
      },
      { threshold }
    )

    observer.observe(video)
    return () => observer.disconnect()
  }, [failed, slot, meta?.type, isActive, autoPlay, threshold])

  const handlePause = () => {
    if (programmaticRef.current) {
      programmaticRef.current = false
      return
    }
    onUserInteractRef.current?.({ type: 'pause' })
  }

  const handlePlay = () => {
    if (programmaticRef.current) {
      programmaticRef.current = false
      return
    }
    onUserInteractRef.current?.({ type: 'play' })
  }

  const handleVolumeChange = (e) => {
    const v = e.currentTarget
    onUserInteractRef.current?.({ type: 'volume', muted: v.muted, volume: v.volume })
  }

  const computedStyle = {
    aspectRatio: meta?.aspect || '16/10',
    width: '100%',
    ...style,
  }

  if (!meta || !meta.src || failed) {
    const slotName = slot?.replace(/^media-/, '') || slot
    const labelText = placeholderText || `Preview: ${slotName}`
    return (
      <div
        className={`media-placeholder ${className}`}
        style={{
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          border: '1px dashed var(--color-border)',
          borderRadius: 'var(--radius-md)',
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

  if (meta.type === 'image') {
    return (
      <img
        src={meta.src}
        alt={ariaLabel || title || slot}
        className={`media-image ${className}`}
        style={{
          borderRadius: 'var(--radius-md)',
          objectFit,
          display: 'block',
          ...computedStyle,
        }}
        onError={() => setFailed(true)}
      />
    )
  }

  return (
    <video
      ref={videoRef}
      muted
      loop
      playsInline
      controls={controls}
      preload={preload || (isActive ? 'auto' : 'none')}
      poster={meta.poster}
      className={`media-video ${className}`}
      style={{
        borderRadius: 'var(--radius-md)',
        objectFit,
        display: 'block',
        ...computedStyle,
      }}
      onError={() => setFailed(true)}
      onPause={handlePause}
      onPlay={handlePlay}
      onVolumeChange={handleVolumeChange}
      title={title}
      aria-label={ariaLabel || title || undefined}
    >
      <source src={meta.src} type="video/mp4" onError={() => setFailed(true)} />
    </video>
  )
}

