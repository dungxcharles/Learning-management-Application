import DrawnBox from './DrawnBox.jsx'
import AssetImage from '../AssetImage.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useInView } from '../../hooks/useInView.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * FeaturesPanel — ui-spec §6.1 (FE-WEL-03)
 * Staggered 3x2 grid of cards with DrawnBox around "LearnClass".
 */
export default function FeaturesPanel() {
  const { titlePrefix, titleAccent, description, cards } = STRINGS.welcome.featuresPanel
  const [gridRef, inView] = useInView({ threshold: 0.2, once: true })
  const prefersReduced = usePrefersReducedMotion()

  const isRevealed = inView || prefersReduced

  return (
    <div className="welcome-features-panel" style={{ padding: '40px 0 80px' }}>
      <div style={{ textAlign: 'center', maxWidth: '720px', margin: '0 auto 60px' }}>
        <h3
          style={{
            fontSize: '32px',
            fontWeight: 800,
            letterSpacing: '-0.02em',
            color: 'var(--color-text)',
            margin: '0 0 var(--space-3)',
          }}
        >
          {titlePrefix} <DrawnBox>{titleAccent}</DrawnBox>
        </h3>
        <p style={{ fontSize: '16px', color: 'var(--color-text-muted)', margin: 0 }}>
          {description}
        </p>
      </div>

      <div
        ref={gridRef}
        className="features-grid"
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))',
          gap: 'var(--space-6)',
        }}
      >
        {cards.map((card, idx) => (
          <div
            key={card.slot}
            className="feature-card"
            style={{
              backgroundColor: 'var(--color-bg)',
              border: '1px solid var(--color-border)',
              borderRadius: 'var(--radius-lg)',
              padding: 'var(--space-6)',
              boxShadow: 'var(--shadow-sm)',
              display: 'flex',
              flexDirection: 'column',
              gap: 'var(--space-3)',
              opacity: isRevealed ? 1 : 0,
              transform: isRevealed ? 'translateY(0)' : 'translateY(16px)',
              transition: prefersReduced
                ? 'none'
                : `opacity 500ms ease ${idx * 120}ms, transform 500ms cubic-bezier(0.16, 1, 0.3, 1) ${idx * 120}ms`,
            }}
          >
            <div
              style={{
                width: '40px',
                height: '40px',
                borderRadius: 'var(--radius-md)',
                backgroundColor: 'var(--color-accent-tint)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
            >
              <AssetImage slot={card.slot} alt="" width={24} height={24} />
            </div>

            <h4
              style={{
                fontSize: '18px',
                fontWeight: 700,
                color: 'var(--color-text)',
                margin: 0,
              }}
            >
              {card.title}
            </h4>

            <p
              style={{
                fontSize: '14px',
                color: 'var(--color-text-muted)',
                lineHeight: 1.6,
                margin: 0,
              }}
            >
              {card.desc}
            </p>
          </div>
        ))}
      </div>
    </div>
  )
}

