import DrawnBox from './DrawnBox.jsx'
import { STRINGS } from '../../constants/strings.js'

/**
 * BenefitsPanel — ui-spec §6.1 (FE-WEL-03)
 * Three numbered benefits with DrawnBox around "Key benefits".
 */
export default function BenefitsPanel() {
  const { titleAccent, titleRest, items } = STRINGS.welcome.benefits

  return (
    <div
      className="welcome-benefits-panel"
      style={{
        backgroundColor: 'var(--color-surface)',
        borderRadius: 'var(--radius-xl)',
        padding: '60px var(--space-8)',
        marginBottom: '60px',
        border: '1px solid var(--color-border)',
      }}
    >
      <div style={{ textAlign: 'center', marginBottom: '48px' }}>
        <h3
          style={{
            fontSize: '32px',
            fontWeight: 800,
            letterSpacing: '-0.02em',
            color: 'var(--color-text)',
            margin: 0,
          }}
        >
          <DrawnBox>{titleAccent}</DrawnBox> {titleRest}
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
            style={{
              display: 'flex',
              flexDirection: 'column',
              gap: 'var(--space-3)',
            }}
          >
            <span
              style={{
                width: '36px',
                height: '36px',
                borderRadius: 'var(--radius-sm)',
                backgroundColor: 'var(--color-accent-tint)',
                color: 'var(--color-accent)',
                fontWeight: 700,
                fontSize: '16px',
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
                lineHeight: 1.6,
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

