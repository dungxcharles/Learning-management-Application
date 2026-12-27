import { Outlet, Link, useLocation } from 'react-router-dom'
import AssetImage from './AssetImage.jsx'
import AccountMenu from './AccountMenu.jsx'
import { STRINGS } from '../constants/strings.js'
import { usePrefersReducedMotion } from '../hooks/usePrefersReducedMotion.js'

/**
 * App Shell Layout — ui-spec §4.4, §6.7, FE-D-09, PB-01.01, PB-02.01 (G01)
 * Fixed 240px sidebar (collapses to horizontal scroll on mobile/tablet) + topbar with CSS initial avatar.
 */
export default function Layout() {
  const location = useLocation()
  const prefersReducedMotion = usePrefersReducedMotion()

  const handleBrandClick = (e) => {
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
      {/* 240px Sidebar — FE-D-12, FE-PL-09 */}
      <aside className="app-sidebar" aria-label="Sidebar navigation">
        <div className="sidebar-brand">
          <Link to="/classes" className="sidebar-brand-link" onClick={handleBrandClick}>
            <AssetImage slot="brand-logo" alt={STRINGS.brand.name} width={208} height={28} />
          </Link>
        </div>

        <nav className="sidebar-nav-container" aria-label="Main navigation">
          <div className="sidebar-nav-section">
            {navigation.map(({ path, label, asset }) => {
              const active = location.pathname === path ||
                (path === '/classes' && location.pathname.startsWith('/classes/'))
              return (
                <Link key={path} to={path}
                  className={`sidebar-link ${active ? 'active' : ''}`}
                  aria-current={active ? 'page' : undefined}>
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
          <AccountMenu />
        </header>

        <main className="app-main-content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
