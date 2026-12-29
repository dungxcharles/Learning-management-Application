import { STRINGS } from '../../constants/strings.js'

/**
 * BenefitsPanel — ui-spec §6.1 (FE-WEL-03, FE-WEL-16, FE-D-34, FE-D-35)
 * Three numbered benefits with orange "Key benefits" heading on a soft borderless frosted surface.
 */
export default function BenefitsPanel() {
  const { titleAccent, titleRest, items } = STRINGS.welcome.benefits

  return (
    <div className="welcome-benefits-panel">
      <div style={{ textAlign: 'center', marginBottom: '48px' }}>
        <h3
          style={{
            fontSize: 'clamp(28px, 3.4vw, 34px)',
            fontWeight: 800,
            letterSpacing: '-0.025em',
            color: 'var(--color-text)',
            margin: 0,
          }}
        >
          <span className="welcome-heading-accent">{titleAccent}</span> {titleRest}
        </h3>
      </div>

      <div
        className="benefits-grid"
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))',
          gap: 'var(--space-8)',
        }}
      >
        {items.map((item) => (
          <div
            key={item.num}
            data-fx="card"
            className="welcome-benefit-item"
            style={{
              display: 'flex',
              flexDirection: 'column',
              gap: 'var(--space-3)',
              padding: 'var(--space-5)',
              borderRadius: 'var(--radius-lg)',
            }}
          >
            <span
              style={{
                width: '38px',
                height: '38px',
                borderRadius: 'var(--radius-sm)',
                backgroundColor: 'var(--color-accent-tint)',
                border: '1px solid color-mix(in srgb, var(--color-accent) 26%, transparent)',
                color: 'var(--color-accent-hover)',
                fontWeight: 700,
                fontSize: '16px',
                fontFamily: 'var(--font-mono)',
                display: 'inline-flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
            >
              {item.num}
            </span>
            <h4
              style={{
                fontSize: '18px',
                fontWeight: 700,
                color: 'var(--color-text)',
                margin: 0,
              }}
            >
              {item.title}
            </h4>
            <p
              style={{
                fontSize: '14px',
                color: 'var(--color-text-muted)',
                lineHeight: 1.65,
                margin: 0,
              }}
            >
              {item.desc}
            </p>
          </div>
        ))}
      </div>
    </div>
  )
}
