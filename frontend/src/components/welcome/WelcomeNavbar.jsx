import { Link, useLocation } from 'react-router-dom'
import AssetImage from '../AssetImage.jsx'
import { STRINGS } from '../../constants/strings.js'
import { authService } from '../../services/authService.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * WelcomeNavbar — ui-spec §6.1 (FE-WEL-01, PB-02.01 G01/G03)
 * Sticky navbar for the landing page with brand scroll-to-top, anchor navigation, and auth state check.
 */
export default function WelcomeNavbar() {
  const currentUser = authService.getCurrentUser()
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
    <nav
      className="welcome-navbar"
      style={{
        position: 'sticky',
        top: 0,
        zIndex: 100,
        height: '68px',
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        backdropFilter: 'blur(8px)',
        borderBottom: '1px solid var(--color-border)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        padding: '0 var(--space-8)',
      }}
    >
      <Link
        to="/"
        className="welcome-brand"
        onClick={handleBrandClick}
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 'var(--space-2)',
          textDecoration: 'none',
        }}
      >
        <AssetImage slot="brand-logo" alt={STRINGS.brand.name} width={120} height={28} />
        <span
          style={{
            fontSize: '18px',
            fontWeight: 700,
            color: 'var(--color-text)',
            letterSpacing: '-0.02em',
          }}
        >
          {STRINGS.brand.name}
        </span>
      </Link>

      <div
        className="welcome-nav-links"
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 'var(--space-6)',
        }}
      >
        <a
          href="#features"
          onClick={(e) => scrollToSection(e, 'features')}
          style={{
            color: 'var(--color-text-muted)',
            fontSize: '14px',
            fontWeight: 500,
            textDecoration: 'none',
          }}
        >
          {STRINGS.welcome.nav.features}
        </a>
        <a
          href="#use-cases"
          onClick={(e) => scrollToSection(e, 'use-cases')}
          style={{
            color: 'var(--color-text-muted)',
            fontSize: '14px',
            fontWeight: 500,
            textDecoration: 'none',
          }}
        >
          {STRINGS.welcome.nav.useCases}
        </a>
        <a
          href="#faq"
          onClick={(e) => scrollToSection(e, 'faq')}
          style={{
            color: 'var(--color-text-muted)',
            fontSize: '14px',
            fontWeight: 500,
            textDecoration: 'none',
          }}
        >
          {STRINGS.welcome.nav.faq}
        </a>

        {currentUser ? (
          <Link to="/classes" className="btn btn-primary" style={{ padding: '8px 18px' }}>
            {STRINGS.welcome.nav.openApp}
          </Link>
        ) : (
          <Link to="/login" className="btn btn-primary" style={{ padding: '8px 18px' }}>
            {STRINGS.welcome.nav.signIn}
          </Link>
        )}
      </div>
    </nav>
  )
}

