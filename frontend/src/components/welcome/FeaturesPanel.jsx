import AssetImage from '../AssetImage.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useInView } from '../../hooks/useInView.js'

/**
 * 6-color icon box themes aligned with FloatingChip hues (FE-D-35, 100% CSS tokens)
 */
const CARD_ICON_THEMES = {
  'card-create-join': {
    bg: 'var(--color-accent-tint)',
    border: 'color-mix(in srgb, var(--color-accent) 28%, transparent)',
  },
  'card-documents': {
    bg: 'var(--color-info-bg)',
    border: 'var(--color-info-border)',
  },
  'card-quiz-build': {
    bg: 'var(--color-violet-bg)',
    border: 'var(--color-violet-border)',
  },
  'card-quiz-take': {
    bg: 'var(--color-success-bg)',
    border: 'var(--color-success-border)',
  },
  'card-assignments': {
    bg: 'var(--color-pink-bg)',
    border: 'var(--color-pink-border)',
  },
  'card-progress': {
    bg: 'var(--color-warning-bg)',
    border: 'var(--color-warning-border)',
  },
}

/**
 * FeaturesPanel — ui-spec §6.1 (FE-WEL-03, FE-WEL-08 §6, FE-WEL-16, FE-D-35)
 * Staggered 3x2 grid of feature cards with 6 multi-color icon boxes matching FloatingChip.
 */
export default function FeaturesPanel({ hideHeader = false, highlightedSlot = null }) {
  const { titlePrefix, titleAccent, description, cards } = STRINGS.welcome.featuresPanel
  const [gridRef, inView] = useInView({ threshold: 0.2, once: true })

  return (
    <div className="welcome-features-panel" style={{ padding: hideHeader ? '24px 0 80px' : '40px 0 80px' }}>
      {!hideHeader && (
        <div style={{ textAlign: 'center', maxWidth: '720px', margin: '0 auto 56px' }}>
          <h3
            style={{
              fontSize: 'clamp(30px, 3.6vw, 38px)',
              fontWeight: 800,
              letterSpacing: '-0.025em',
              color: 'var(--color-text)',
              margin: '0 0 var(--space-3)',
            }}
          >
            {titlePrefix}{' '}
            <span className="welcome-heading-accent">{titleAccent}</span>
          </h3>
          <p style={{ fontSize: '16px', color: 'var(--color-text-muted)', margin: 0, lineHeight: 1.6 }}>
            {description}
          </p>
        </div>
      )}

      <div
        ref={gridRef}
        className="features-grid"
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))',
          gap: 'var(--space-6)',
        }}
      >
        {cards.map((card, idx) => {
          const isHighlighted = highlightedSlot === card.slot
          const theme = CARD_ICON_THEMES[card.slot] || CARD_ICON_THEMES['card-create-join']
          return (
            <div
              key={card.slot}
              id={`feature-card-${card.slot}`}
              data-fx="card"
              className={`feature-card mo-reveal mo-reveal-soft${inView ? ' is-in' : ''}${
                isHighlighted ? ' feature-card--highlighted' : ''
              }`}
              style={{
                backgroundColor: 'var(--color-bg)',
                border: isHighlighted ? '1.5px solid var(--color-accent)' : '1px solid var(--color-border)',
                borderRadius: 'var(--radius-lg)',
                padding: 'var(--space-6)',
                boxShadow: isHighlighted ? 'var(--shadow-md)' : 'var(--shadow-sm)',
                display: 'flex',
                flexDirection: 'column',
                gap: 'var(--space-3)',
                transition: 'border-color var(--dur-fast), box-shadow var(--dur-fast)',
                '--i': idx,
              }}
            >
              <div
                style={{
                  width: '44px',
                  height: '44px',
                  borderRadius: 'var(--radius-md)',
                  backgroundColor: theme.bg,
                  border: `1px solid ${theme.border}`,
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
          )
        })}
      </div>
    </div>
  )
}
