import { Link } from 'react-router-dom'
import FloatingChip from './FloatingChip.jsx'
import { STRINGS } from '../../constants/strings.js'

/**
 * WelcomeHero — ui-spec §6.1 (FE-WEL-01)
 * Hero section with headline, description, call to action, and 6 floating chips.
 */
export default function WelcomeHero() {
  const { titlePrefix, titleAccent, description, cta, chips } = STRINGS.welcome.hero

  // Pre-calculated layout positions for the 6 chips around the hero
  const chipPositions = [
    { top: '12%', left: '4%', duration: 7, delay: 0 },
    { bottom: '18%', left: '6%', duration: 8, delay: 1.2 },
    { top: '8%', left: '68%', duration: 6.5, delay: 0.5 },
    { top: '48%', right: '3%', duration: 7.5, delay: 1.8 },
    { bottom: '15%', right: '7%', duration: 8.5, delay: 0.8 },
    { top: '18%', right: '18%', duration: 7.2, delay: 2.1 },
  ]

  return (
    <header
      className="welcome-hero"
      style={{
        position: 'relative',
        padding: '100px var(--space-6) 120px',
        textAlign: 'center',
        maxWidth: '1100px',
        margin: '0 auto',
        overflow: 'visible',
      }}
    >
      {/* Floating decorative chips around hero (hidden < 1024px in CSS) */}
      <div className="hero-chips-container" aria-hidden="true">
        {chips.map((chip, idx) => {
          const pos = chipPositions[idx] || {}
          return (
            <FloatingChip
              key={chip.id}
              slot={chip.slot}
              label={chip.label}
              rotate={chip.rotate}
              dim={chip.dim}
              duration={pos.duration}
              delay={pos.delay}
              style={{
                top: pos.top,
                bottom: pos.bottom,
                left: pos.left,
                right: pos.right,
              }}
            />
          )
        })}
      </div>

      <div style={{ position: 'relative', zIndex: 1, maxWidth: '780px', margin: '0 auto' }}>
        <h1
          style={{
            fontSize: '52px',
            lineHeight: 1.15,
            fontWeight: 800,
            letterSpacing: '-0.03em',
            color: 'var(--color-text)',
            margin: '0 0 var(--space-6)',
          }}
        >
          {titlePrefix}{' '}
          <span style={{ color: 'var(--color-accent)' }}>{titleAccent}</span>
        </h1>

        <p
          style={{
            fontSize: '18px',
            lineHeight: 1.6,
            color: 'var(--color-text-muted)',
            margin: '0 auto var(--space-8)',
            maxWidth: '640px',
          }}
        >
          {description}
        </p>

        <Link
          to="/register"
          className="btn btn-primary"
          style={{
            fontSize: '16px',
            padding: '14px 32px',
            borderRadius: 'var(--radius-full)',
            boxShadow: 'var(--shadow-md)',
          }}
        >
          {cta}
        </Link>
      </div>
    </header>
  )
}

