import { Link, useLocation } from 'react-router-dom'
import AssetImage from '../AssetImage.jsx'
import { STRINGS } from '../../constants/strings.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * WelcomeFooter — ui-spec §6.1 (FE-WEL-06, PB-02.01 G01)
 * Footer with brand scroll-to-top link, product navigation links, and account shortcuts.
 */
export default function WelcomeFooter() {
  const { productTitle, accountTitle, links } = STRINGS.welcome.footer
  const location = useLocation()
  const prefersReducedMotion = usePrefersReducedMotion()

  const getScrollBehavior = () => {
    const reduced = prefersReducedMotion
      || (typeof window !== 'undefined' && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches)
    return reduced ? 'auto' : 'smooth'
  }

  const handleBrandClick = (e) => {
    if (location.pathname === '/') {
      e.preventDefault()
      window.scrollTo({ top: 0, behavior: getScrollBehavior() })
    }
  }

  const scrollToSection = (e, id) => {
    e.preventDefault()
    const element = document.getElementById(id)
    if (element) {
      element.scrollIntoView({ behavior: getScrollBehavior() })
    }
  }

  return (
    <footer
      style={{
        backgroundColor: 'var(--color-surface)',
        borderTop: '1px solid var(--color-border)',
        padding: '60px var(--space-8) 40px',
        marginTop: '60px',
      }}
    >
      <div
        style={{
          maxWidth: '1200px',
          margin: '0 auto',
          display: 'grid',
          gridTemplateColumns: '2fr 1fr 1fr',
          gap: 'var(--space-10)',
          marginBottom: '60px',
        }}
        className="footer-grid"
      >
        {/* Brand Info */}
        <div style={{ maxWidth: '360px' }}>
          <Link
            to="/"
            className="welcome-footer-brand"
            onClick={handleBrandClick}
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 'var(--space-2)',
              marginBottom: 'var(--space-3)',
              textDecoration: 'none',
            }}
          >
            <AssetImage slot="brand-logo" alt={STRINGS.brand.name} width={120} height={28} />
            <span style={{ fontSize: '18px', fontWeight: 700, color: 'var(--color-text)' }}>
              {STRINGS.brand.name}
            </span>
          </Link>
          <p style={{ fontSize: '14px', color: 'var(--color-text-muted)', lineHeight: 1.6, margin: 0 }}>
            {STRINGS.brand.tagline}
          </p>
        </div>

        {/* Product Column */}
        <div>
          <h4
            style={{
              fontSize: '13px',
              fontWeight: 700,
              textTransform: 'uppercase',
              color: 'var(--color-text)',
              letterSpacing: '0.05em',
              margin: '0 0 var(--space-4)',
            }}
          >
            {productTitle}
          </h4>
          <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
            <li>
              <a
                href="#features"
                onClick={(e) => scrollToSection(e, 'features')}
                style={{ fontSize: '14px', color: 'var(--color-text-muted)', textDecoration: 'none' }}
              >
                {links.features}
              </a>
            </li>
            <li>
              <a
                href="#use-cases"
                onClick={(e) => scrollToSection(e, 'use-cases')}
                style={{ fontSize: '14px', color: 'var(--color-text-muted)', textDecoration: 'none' }}
              >
                {links.useCases}
              </a>
            </li>
            <li>
              <a
                href="#faq"
                onClick={(e) => scrollToSection(e, 'faq')}
                style={{ fontSize: '14px', color: 'var(--color-text-muted)', textDecoration: 'none' }}
              >
                {links.faq}
              </a>
            </li>
          </ul>
        </div>

        {/* Account Column */}
        <div>
          <h4
            style={{
              fontSize: '13px',
              fontWeight: 700,
              textTransform: 'uppercase',
              color: 'var(--color-text)',
              letterSpacing: '0.05em',
              margin: '0 0 var(--space-4)',
            }}
          >
            {accountTitle}
          </h4>
          <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
            <li>
              <Link
                to="/login"
                style={{ fontSize: '14px', color: 'var(--color-text-muted)', textDecoration: 'none' }}
              >
                {links.signIn}
              </Link>
            </li>
            <li>
              <Link
                to="/register"
                style={{ fontSize: '14px', color: 'var(--color-text-muted)', textDecoration: 'none' }}
              >
                {links.register}
              </Link>
            </li>
          </ul>
        </div>
      </div>

      <div
        style={{
          maxWidth: '1200px',
          margin: '0 auto',
          paddingTop: 'var(--space-6)',
          borderTop: '1px solid var(--color-border)',
          textAlign: 'center',
          fontSize: '13px',
          color: 'var(--color-text-faint)',
        }}
      >
        {STRINGS.brand.copyright}
      </div>
    </footer>
  )
}

