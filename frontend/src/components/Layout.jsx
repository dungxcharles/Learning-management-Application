import { Outlet, Link, useLocation, useNavigate } from 'react-router-dom'
import AssetImage from './AssetImage.jsx'
import NotificationBell from './NotificationBell.jsx'
import { STRINGS } from '../constants/strings.js'
import { authService } from '../services/authService.js'

function getInitials(name) {
  if (!name) return 'U'
  const parts = name.trim().split(/\s+/)
  if (parts.length >= 2) {
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
  }
  return name.slice(0, 2).toUpperCase()
}

/**
 * App Shell Layout — ui-spec §4.4, §6.7, FE-D-09
 * Fixed 240px sidebar (collapses to horizontal scroll on mobile/tablet) + topbar with CSS initial avatar.
 */
export default function Layout() {
  const navigate = useNavigate()
  const location = useLocation()
  const currentUser = authService.getCurrentUser()

  // AU-03.04 — gọi POST /auth/logout (có JWT) trước, rồi mới xóa token ở trình duyệt
  const handleLogout = async () => {
    try {
      await authService.logout()
    } finally {
      navigate('/login')
    }
  }

  const isHomeActive = location.pathname === '/home'
  const isClassesActive = location.pathname === '/classes' || location.pathname.startsWith('/classes/')
  const isDocsActive = location.pathname === '/documents'
  const isQuizzesActive = location.pathname === '/quizzes'
  const isResultsActive = location.pathname === '/results'
  const isProfileActive = location.pathname === '/profile'

  return (
    <div className="app-container">
      {/* 240px Sidebar — FE-D-12, FE-PL-09 */}
      <aside className="app-sidebar" aria-label="Sidebar navigation">
        <div className="sidebar-brand">
          <Link to="/home" className="sidebar-brand-link">
            <AssetImage slot="brand-logo" alt={STRINGS.brand.name} width={208} height={28} />
          </Link>
        </div>

        <nav className="sidebar-nav-container">
          <div className="sidebar-nav-section">
            <Link
              to="/home"
              className={`sidebar-link ${isHomeActive ? 'active' : ''}`}
            >
              <AssetImage slot="nav-home" width={20} height={20} alt="" />
              <span>Home</span>
            </Link>

            <Link
              to="/classes"
              className={`sidebar-link ${isClassesActive ? 'active' : ''}`}
            >
              <AssetImage slot="nav-classes" width={20} height={20} alt="" />
              <span>Classes</span>
            </Link>

            <Link
              to="/documents"
              className={`sidebar-link ${isDocsActive ? 'active' : ''}`}
            >
              <AssetImage slot="nav-documents" width={20} height={20} alt="" />
              <span>Documents</span>
            </Link>

            <Link
              to="/quizzes"
              className={`sidebar-link ${isQuizzesActive ? 'active' : ''}`}
            >
              <AssetImage slot="nav-quizzes" width={20} height={20} alt="" />
              <span>Quizzes</span>
            </Link>

            <Link
              to="/results"
              className={`sidebar-link ${isResultsActive ? 'active' : ''}`}
            >
              <AssetImage slot="nav-results" width={20} height={20} alt="" />
              <span>Results</span>
            </Link>
          </div>
        </nav>

        {/* Bottom Pinned Nav (Profile & Logout) — FE-PL-13 */}
        <div className="sidebar-footer">
          <div className="sidebar-nav-divider" />
          <Link
            to="/profile"
            className={`sidebar-link ${isProfileActive ? 'active' : ''}`}
          >
            <AssetImage slot="nav-profile" width={20} height={20} alt="" />
            <span>Profile</span>
          </Link>
          <button
            type="button"
            onClick={handleLogout}
            className="sidebar-link sidebar-link-btn"
          >
            <AssetImage slot="nav-logout" width={20} height={20} alt="" />
            <span>{STRINGS.auth.signOutBtn}</span>
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="app-content-wrapper">
        <header className="app-topbar">
          <NotificationBell />
          <Link to="/profile" className="topbar-user-profile" aria-label="View profile">
            <div className="topbar-avatar" aria-hidden="true">
              {getInitials(currentUser?.displayName)}
            </div>
            <div className="topbar-user-info">
              <span className="topbar-user-name">{currentUser?.displayName || 'User'}</span>
              <span className="topbar-user-role">
                {currentUser?.role === 'TEACHER' ? STRINGS.auth.teacherRole : STRINGS.auth.studentRole}
              </span>
            </div>
          </Link>
        </header>

        <main className="app-main-content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
