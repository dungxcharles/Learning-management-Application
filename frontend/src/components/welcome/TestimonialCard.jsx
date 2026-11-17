/**
 * TestimonialCard — ui-spec §6.1 (FE-WEL-07)
 * Displays a single testimonial card with CSS avatar initials circle.
 * No icons or images. Equal height, fixed width 320px, quote max 4 lines.
 */

function getInitials(name) {
  if (!name) return ''
  const words = name.trim().split(/\s+/)
  if (words.length === 1) return words[0].slice(0, 2).toUpperCase()
  const first = words[0][0]
  const last = words[words.length - 1][0]
  return (first + last).toUpperCase()
}

const TINT_PALETTE = [
  { bg: 'var(--color-accent-tint)', text: 'var(--color-accent)' },
  { bg: 'var(--color-info-bg)', text: 'var(--color-info)' },
  { bg: 'var(--color-success-bg)', text: 'var(--color-success)' },
  { bg: 'var(--color-warning-bg)', text: 'var(--color-warning)' },
]

export default function TestimonialCard({ item, index = 0 }) {
  const initials = getInitials(item.name)
  const tint = TINT_PALETTE[index % TINT_PALETTE.length]

  return (
    <div
      className="testimonial-card"
      style={{
        width: '320px',
        minWidth: '320px',
        maxWidth: '320px',
        height: '190px',
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        backgroundColor: 'var(--color-bg)',
        border: '1px solid var(--color-border)',
        borderRadius: 'var(--radius-lg)',
        padding: 'var(--space-5)',
        boxShadow: 'var(--shadow-sm)',
        boxSizing: 'border-box',
        userSelect: 'none',
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
        <div
          style={{
            width: '40px',
            height: '40px',
            borderRadius: '50%',
            backgroundColor: tint.bg,
            color: tint.text,
            fontWeight: 700,
            fontSize: '14px',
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

        <div style={{ overflow: 'hidden' }}>
          <div
            style={{
              fontSize: '15px',
              fontWeight: 700,
              color: 'var(--color-text)',
              whiteSpace: 'nowrap',
              overflow: 'hidden',
              textOverflow: 'ellipsis',
            }}
          >
            {item.name}
          </div>
          <div
            style={{
              fontSize: '12px',
              color: 'var(--color-text-muted)',
              whiteSpace: 'nowrap',
              overflow: 'hidden',
              textOverflow: 'ellipsis',
            }}
          >
            {item.role}, {item.place}
          </div>
        </div>
      </div>

      <p
        style={{
          fontSize: '13px',
          color: 'var(--color-text-muted)',
          lineHeight: 1.5,
          margin: 0,
          display: '-webkit-box',
          WebkitLineClamp: 4,
          WebkitBoxOrient: 'vertical',
          overflow: 'hidden',
          textOverflow: 'ellipsis',
        }}
      >
        "{item.quote}"
      </p>
    </div>
  )
}

