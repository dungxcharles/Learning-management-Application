import { useCallback, useEffect, useRef, useState } from 'react'
import { Outlet, Link, useLocation } from 'react-router-dom'
import AssetImage from './AssetImage.jsx'
import AccountMenu from './AccountMenu.jsx'
import { STRINGS } from '../constants/strings.js'
import { usePrefersReducedMotion } from '../hooks/usePrefersReducedMotion.js'

/**
 * App Shell Layout — ui-spec §4.4, §6.7, FE-D-09, PB-01.01, PB-02.01 (G01), PB-06.04 (G02)
 * - Desktop (>= 1024px): fixed 240px sidebar
 * - Tablet (768px..1023px): horizontal sticky top nav bar (preserved from STAB-12)
 * - Mobile (<= 767px): accessible off-canvas sidebar drawer (mouse, keyboard, Escape, auto-close on navigation)
 */
export default function Layout() {
  const location = useLocation()
  const prefersReducedMotion = usePrefersReducedMotion()
  const [mobileNavOpen, setMobileNavOpen] = useState(false)
  const menuTriggerRef = useRef(null)
  const drawerCloseRef = useRef(null)

  const closeMobileNav = useCallback(({ restoreFocus = false } = {}) => {
    setMobileNavOpen(false)
    if (restoreFocus) {
      requestAnimationFrame(() => {
        menuTriggerRef.current?.focus()
      })
    }
  }, [])

  useEffect(() => {
    setMobileNavOpen(false)
  }, [location.pathname, location.search])

  useEffect(() => {
    if (!mobileNavOpen) return undefined
    requestAnimationFrame(() => {
      drawerCloseRef.current?.focus()
    })
    const handleKeyDown = (event) => {
      if (event.key === 'Escape') {
        event.preventDefault()
        closeMobileNav({ restoreFocus: true })
      }
    }
    const media = typeof window !== 'undefined' && window.matchMedia
      ? window.matchMedia('(min-width: 768px)')
      : null
    const handleMediaChange = (e) => {
      if (e.matches) setMobileNavOpen(false)
    }
    window.addEventListener('keydown', handleKeyDown)
    media?.addEventListener?.('change', handleMediaChange)
    return () => {
      window.removeEventListener('keydown', handleKeyDown)
      media?.removeEventListener?.('change', handleMediaChange)
    }
  }, [mobileNavOpen, closeMobileNav])

  const handleBrandClick = (e) => {
    setMobileNavOpen(false)
    if (location.pathname === '/classes') {
      e.preventDefault()
      const reduced = prefersReducedMotion
        || (typeof window !== 'undefined' && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches)
      window.scrollTo({ top: 0, behavior: reduced ? 'auto' : 'smooth' })
    }
  }

  const navigation = [
    { path: '/home', label: 'Home', asset: 'nav-home' },
    { path: '/notifications', label: 'Notifications', asset: 'ui-bell' },
    { path: '/classes', label: 'Classes', asset: 'nav-classes' },
    { path: '/documents', label: 'Documents', asset: 'nav-documents' },
    { path: '/quizzes', label: 'Quizzes', asset: 'nav-quizzes' },
    { path: '/assignments', label: 'Assignments', asset: 'nav-assignments' },
    { path: '/results', label: 'Results', asset: 'nav-results' },
  ]

  return (
    <div className="app-container">
      {mobileNavOpen && (
        <div
          className="mobile-drawer-backdrop"
          aria-hidden="true"
          onClick={() => closeMobileNav({ restoreFocus: true })}
        />
      )}

      {/* 240px Sidebar on Desktop / Sticky bar on 768..1023px / Drawer on <= 767px */}
      <aside
        id="app-sidebar-nav"
        className={`app-sidebar ${mobileNavOpen ? 'app-sidebar--open' : ''}`}
        aria-label="Sidebar navigation"
      >
        <div className="sidebar-brand">
          <Link to="/classes" className="sidebar-brand-link" onClick={handleBrandClick}>
            <AssetImage slot="brand-logo" alt={STRINGS.brand.name} width={160} height={28} />
          </Link>
          <button
            type="button"
            ref={drawerCloseRef}
            className="mobile-drawer-close"
            aria-label="Close navigation menu"
            onClick={() => closeMobileNav({ restoreFocus: true })}
          >
            <AssetImage slot="ui-close" width={16} height={16} alt="" />
          </button>
        </div>

        <nav className="sidebar-nav-container" aria-label="Main navigation">
          <div className="sidebar-nav-section">
            {navigation.map(({ path, label, asset }) => {
              const active = location.pathname === path ||
                (path === '/classes' && location.pathname.startsWith('/classes/'))
              return (
                <Link key={path} to={path}
                  className={`sidebar-link ${active ? 'active' : ''}`}
                  aria-current={active ? 'page' : undefined}
                  onClick={() => setMobileNavOpen(false)}>
                  <AssetImage slot={asset} width={20} height={20} alt="" />
                  <span>{label}</span>
                </Link>
              )
            })}
          </div>
        </nav>
      </aside>

      {/* Main Content Area */}
      <div className="app-content-wrapper">
        <header className="app-topbar">
          <button
            type="button"
            ref={menuTriggerRef}
            className="mobile-menu-toggle"
            aria-label="Open navigation menu"
            aria-expanded={mobileNavOpen}
            aria-controls="app-sidebar-nav"
            onClick={() => setMobileNavOpen((prev) => !prev)}
          >
            <span className="mobile-menu-bars" aria-hidden="true">
              <span />
              <span />
              <span />
            </span>
            <span>Menu</span>
          </button>
          <AccountMenu />
        </header>

        <main className="app-main-content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
