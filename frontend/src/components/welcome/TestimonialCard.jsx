import TestimonialAvatar from './TestimonialAvatar.jsx'

/**
 * TestimonialCard — ui-spec §6.1 (FE-WEL-07, FE-WEL-08 §4)
 * Displays a single testimonial card (272px x 216px, squarer ratio ~1.26).
 * Quote sits directly below header, left-aligned, up to 5 lines.
 */
export default function TestimonialCard({ item, index = 0 }) {
  return (
    <div
      className="testimonial-card"
      style={{
        width: '272px',
        minWidth: '272px',
        maxWidth: '272px',
        height: '216px',
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'flex-start',
        gap: '14px',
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
        <TestimonialAvatar item={item} index={index} size={44} />

        <div style={{ overflow: 'hidden' }}>
          <div
            style={{
              fontSize: '16px',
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
              fontSize: '13px',
              fontWeight: 500,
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
          fontSize: '15px',
          color: 'var(--color-text-muted)',
          lineHeight: 1.55,
          margin: 0,
          textAlign: 'left',
          display: '-webkit-box',
          WebkitLineClamp: 5,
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

