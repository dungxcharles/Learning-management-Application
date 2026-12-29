import { useState } from 'react'
import { ASSET_MANIFEST } from '../../assets/manifest.js'

const AVATAR_EXTENSIONS = ['.jpg', '.png', '.webp']

function getInitials(name) {
  if (!name) return ''
  const words = name.trim().split(/\s+/)
  if (words.length === 1) return words[0].slice(0, 2).toUpperCase()
  const first = words[0][0]
  const last = words[words.length - 1][0]
  return (first + last).toUpperCase()
}

function buildAvatarCandidates(src) {
  if (!src) return []
  const dotIdx = src.lastIndexOf('.')
  if (dotIdx === -1) return [src]
  const base = src.slice(0, dotIdx)
  const ext = src.slice(dotIdx).toLowerCase()
  const ordered = [ext, ...AVATAR_EXTENSIONS.filter((e) => e !== ext)]
  return ordered.map((e) => `${base}${e}`)
}

/**
 * 6-color palette matching brand tokens (FE-WEL-08 §4.2, §8)
 */
const TINT_PALETTE = [
  { bg: 'var(--color-accent-tint)', text: 'var(--color-accent)' },
  { bg: 'var(--color-info-bg)', text: 'var(--color-info)' },
  { bg: 'var(--color-success-bg)', text: 'var(--color-success)' },
  { bg: 'var(--color-warning-bg)', text: 'var(--color-warning)' },
  { bg: 'var(--color-violet-bg)', text: 'var(--color-violet)' },
  { bg: 'var(--color-pink-bg)', text: 'var(--color-pink)' },
]

/**
 * TestimonialAvatar — FE-WEL-08 §4.2, FE-WEL-16, FE-D-35
 * Displays uploaded avatar photo (.jpg / .png / .webp) in a crisp circular frame,
 * or falls back to a colored circle with initials. Never displays a dashed placeholder.
 */
export default function TestimonialAvatar({ item, index = 0, size = 44 }) {
  const [candidateIdx, setCandidateIdx] = useState(0)
  const slotKey = `avatar-testimonial-${String(item.id).padStart(2, '0')}`
  const asset = ASSET_MANIFEST[slotKey]
  const candidates = buildAvatarCandidates(asset?.src)
  const activeSrc = candidates[candidateIdx]
  const tint = TINT_PALETTE[index % TINT_PALETTE.length]
  const initials = getInitials(item.name)

  if (activeSrc) {
    return (
      <img
        src={activeSrc}
        alt=""
        width={size}
        height={size}
        onError={() => setCandidateIdx((prev) => prev + 1)}
        style={{
          width: `${size}px`,
          height: `${size}px`,
          borderRadius: '50%',
          objectFit: 'cover',
          objectPosition: 'center top',
          border: '1px solid var(--color-border)',
          flexShrink: 0,
          display: 'block',
        }}
      />
    )
  }

  return (
    <div
      style={{
        width: `${size}px`,
        height: `${size}px`,
        borderRadius: '50%',
        backgroundColor: tint.bg,
        color: tint.text,
        fontWeight: 700,
        fontSize: size >= 40 ? '15px' : '13px',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        flexShrink: 0,
        fontFamily: 'var(--font-mono)',
      }}
      aria-hidden="true"
    >
      {initials}
    </div>
  )
}
