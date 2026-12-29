import { Link } from 'react-router-dom'
import AssetImage from '../AssetImage.jsx'
import FooterWordmark from './FooterWordmark.jsx'
import { STRINGS } from '../../constants/strings.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * WelcomeFooter — ui-spec §6.1 (FE-WEL-06, FE-WEL-14 §2–§3, AC-RMK-07)
 * Footer with brand, updated Product/Account links, animated FooterWordmark, and copyright.
 */
export default function WelcomeFooter() {
  const { productTitle, accountTitle, links } = STRINGS.welcome.footer
  const prefersReducedMotion = usePrefersReducedMotion()

  const scrollToSection = (e, id) => {
    e.preventDefault()
    const element = document.getElementById(id)
    if (element) {
      const reduced = prefersReducedMotion
        || (typeof window !== 'undefined' && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches)
      element.scrollIntoView({ behavior: reduced ? 'auto' : 'smooth' })
    }
  }

  return (
    <footer className="welcome-footer">
      <div
        style={{
          maxWidth: '1200px',
          margin: '0 auto',
          display: 'grid',
          gridTemplateColumns: '2fr 1fr 1fr',
          gap: 'var(--space-10)',
          marginBottom: '48px',
        }}
        className="footer-grid"
      >
        {/* Brand Info (logo.svg already embeds "LearnClass" — no duplicate text) */}
        <div style={{ maxWidth: '360px' }}>
          <div style={{ display: 'flex', alignItems: 'center', marginBottom: 'var(--space-3)' }}>
            <AssetImage slot="brand-logo" alt={STRINGS.brand.name} width={120} height={28} />
          </div>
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
                href="#tutorials"
                onClick={(e) => scrollToSection(e, 'tutorials')}
                style={{ fontSize: '14px', color: 'var(--color-text-muted)', textDecoration: 'none' }}
              >
                {links.tutorials}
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
                {links.signUp}
              </Link>
            </li>
          </ul>
        </div>
      </div>

      {/* Oversized LearnClass wordmark with flying "Lea" (FE-WEL-14 §2) */}
      <FooterWordmark />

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
