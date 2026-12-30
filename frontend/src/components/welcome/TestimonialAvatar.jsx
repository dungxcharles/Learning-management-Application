import { getInitials } from '../../utils/initials.js'

/** Dark text on a light tint of the same hue, at least 4.5:1 (tokens.css). */
const TINT_PALETTE = [
  { bg: 'var(--color-accent-tint)', text: 'var(--color-chip-classes-text)' },
  { bg: 'var(--color-info-bg)', text: 'var(--color-chip-documents-text)' },
  { bg: 'var(--color-success-bg)', text: 'var(--color-chip-assignments-text)' },
  { bg: 'var(--color-warning-bg)', text: 'var(--color-chip-progress-text)' },
  { bg: 'var(--color-violet-bg)', text: 'var(--color-chip-quizzes-text)' },
  { bg: 'var(--color-pink-bg)', text: 'var(--color-chip-grading-text)' },
]

/**
 * TestimonialAvatar — FE-WEL-07, FE-D-08
 * Tinted circle with the initials of a fictional person. Never shows a portrait photo.
 */
export default function TestimonialAvatar({ item, index = 0, size = 44 }) {
  const tint = TINT_PALETTE[index % TINT_PALETTE.length]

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
      {getInitials(item.name)}
    </div>
  )
}
