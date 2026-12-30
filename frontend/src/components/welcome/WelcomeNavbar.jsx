import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import AssetImage from '../AssetImage.jsx'
import { STRINGS } from '../../constants/strings.js'
import { authService } from '../../services/authService.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * WelcomeNavbar — ui-spec §6.1 (FE-WEL-01, FE-WEL-10 §1, FE-D-32, FE-D-34, G01/G03, AC-RMK-07, QA-05)
 * Fixed 3-zone navbar that reveals last after Hero intro (no layout shift).
 * Subscribes to authService so "Open app" switches to "Sign in" automatically when a session expires.
 * Brand click scrolls to top respecting prefers-reduced-motion; no duplicate text beside brand-logo SVG.
 */
export default function WelcomeNavbar() {
  const [currentUser, setCurrentUser] = useState(authService.getCurrentUser)
  const [introDone, setIntroDone] = useState(false)
  const location = useLocation()
  const prefersReducedMotion = usePrefersReducedMotion()

  useEffect(() => authService.subscribe(setCurrentUser), [])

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
      className={`welcome-navbar ${!introDone && !prefersReducedMotion ? 'welcome-navbar-intro' : ''}`}
      onAnimationEnd={() => setIntroDone(true)}
    >
      {/* Left zone: Brand (logo.svg already embeds "LearnClass" — no duplicate text per AC-RMK-07) */}
      <div className="welcome-nav-left">
        <Link
          to="/"
          className="welcome-brand"
          onClick={handleBrandClick}
          aria-label={STRINGS.brand.name}
        >
          <AssetImage slot="brand-logo" alt={STRINGS.brand.name} width={120} height={28} />
        </Link>
      </div>

      {/* Center zone: Section navigation */}
      <div className="welcome-nav-links">
        <a
          href="#features"
          className="welcome-nav-link"
          onClick={(e) => scrollToSection(e, 'features')}
        >
          {STRINGS.welcome.nav.features}
        </a>
        <a
          href="#tutorials"
          className="welcome-nav-link"
          onClick={(e) => scrollToSection(e, 'tutorials')}
        >
          {STRINGS.welcome.nav.tutorials}
        </a>
        <a
          href="#faq"
          className="welcome-nav-link"
          onClick={(e) => scrollToSection(e, 'faq')}
        >
          {STRINGS.welcome.nav.faq}
        </a>
      </div>

      {/* Right zone: Separated pill auth buttons without pointer attraction */}
      <div className="welcome-nav-actions">
        {currentUser ? (
          <Link
            to="/classes"
            className="btn btn-primary welcome-nav-pill"
            data-fx="off"
          >
            {STRINGS.welcome.nav.openApp}
          </Link>
        ) : (
          <>
            <Link
              to="/login"
              className="btn btn-ghost welcome-nav-pill welcome-nav-signin"
              data-fx="off"
            >
              {STRINGS.welcome.nav.signIn}
            </Link>
            <Link
              to="/register"
              className="btn btn-primary welcome-nav-pill welcome-nav-signup"
              data-fx="off"
            >
              {STRINGS.welcome.nav.signUp}
            </Link>
          </>
        )}
      </div>
    </nav>
  )
}
