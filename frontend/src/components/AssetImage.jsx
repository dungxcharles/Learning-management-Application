import { useState, useEffect } from 'react'
import { ASSET_MANIFEST } from '../assets/manifest.js'

/**
 * AssetImage — ui-spec §4.3
 * Renders an image slot from the asset manifest.
 * If the file is missing or fails to load, renders a dashed box of the exact dimensions
 * so the layout never breaks. In DEV mode, the slot id is displayed inside.
 */
export default function AssetImage({
  slot,
  alt = '',
  width,
  height,
  className = '',
  style = {},
}) {
  const [failed, setFailed] = useState(false)
  const meta = ASSET_MANIFEST[slot]

  useEffect(() => {
    setFailed(false)
  }, [slot])

  const finalWidth = width ?? meta?.width
  const finalHeight = height ?? meta?.height
  const isDev = Boolean(import.meta.env?.DEV)

  const computedStyle = {
    ...style,
    ...(finalWidth ? { width: typeof finalWidth === 'number' ? `${finalWidth}px` : finalWidth } : {}),
    ...(finalHeight ? { height: typeof finalHeight === 'number' ? `${finalHeight}px` : finalHeight } : {}),
    ...(meta?.aspect ? { aspectRatio: meta.aspect } : {}),
  }

  if (!meta || !meta.src || failed) {
    return (
      <div
        className={`asset-placeholder ${className}`}
        style={{
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
          border: '1px dashed var(--color-border)',
          borderRadius: 'var(--radius-sm)',
          backgroundColor: 'var(--color-surface)',
          color: 'var(--color-text-faint)',
          fontSize: '11px',
          fontFamily: 'var(--font-mono)',
          padding: '4px',
          boxSizing: 'border-box',
          overflow: 'hidden',
          textOverflow: 'ellipsis',
          whiteSpace: 'nowrap',
          userSelect: 'none',
          ...computedStyle,
        }}
        role={alt ? 'img' : 'presentation'}
        aria-label={alt || (isDev ? `Asset: ${slot}` : undefined)}
        title={isDev ? `slot: ${slot}` : undefined}
      >
        {isDev ? slot : ''}
      </div>
    )
  }

  return (
    <img
      src={meta.src}
      alt={alt}
      className={className}
      style={{
        display: 'inline-block',
        verticalAlign: 'middle',
        objectFit: 'contain',
        ...computedStyle,
      }}
      onError={() => setFailed(true)}
    />
  )
}

