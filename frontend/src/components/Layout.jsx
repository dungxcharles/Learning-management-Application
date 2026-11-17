import { Outlet, Link, useLocation, useNavigate } from 'react-router-dom'
import AssetImage from './AssetImage.jsx'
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

  const handleLogout = () => {
    authService.logout()
    navigate('/login')
  }

  // Detect if user is inside a specific class: /classes/:id/*
  const classMatch = location.pathname.match(/^\/classes\/([^/]+)/)
  const currentClassId = classMatch ? classMatch[1] : null
  const isInsideClass = Boolean(currentClassId && currentClassId !== 'new')
  const isTeacher = currentUser?.role === 'TEACHER'

  const isClassesActive = location.pathname === '/classes'
  const isDocsActive = isInsideClass && location.pathname.includes('/documents')
  const isQuizzesActive = isInsideClass && location.pathname.includes('/quizzes')
  const isAssignmentsActive = isInsideClass && location.pathname.includes('/assignments')
  const isMembersActive = isInsideClass && location.pathname.includes('/members')
  const isProgressActive = isInsideClass && location.pathname.includes('/progress')
  const isProfileActive = location.pathname === '/profile'

  return (
    <div className="app-container">
      {/* 240px Sidebar */}
      <aside className="app-sidebar" aria-label="Sidebar navigation">
        <div className="sidebar-brand">
          <Link to="/classes" className="sidebar-brand-link">
            <AssetImage slot="brand-logo" alt={STRINGS.brand.name} width={120} height={28} />
            <span>{STRINGS.brand.name}</span>
          </Link>
        </div>

        <nav className="sidebar-nav-container">
          <div className="sidebar-nav-section">
            <Link
              to="/classes"
              className={`sidebar-link ${isClassesActive ? 'active' : ''}`}
            >
              <AssetImage slot="nav-classes" width={20} height={20} alt="" />
              <span>Classes</span>
            </Link>

            {/* Contextual navigation when inside a class */}
            {isInsideClass && (
              <>
                <div className="sidebar-nav-divider" />
                <div className="sidebar-section-title">Current Class</div>
                <Link
                  to={`/classes/${currentClassId}/documents`}
                  className={`sidebar-link ${isDocsActive ? 'active' : ''}`}
                >
                  <AssetImage slot="nav-documents" width={20} height={20} alt="" />
                  <span>Documents</span>
                </Link>
                <Link
                  to={`/classes/${currentClassId}/quizzes`}
                  className={`sidebar-link ${isQuizzesActive ? 'active' : ''}`}
                >
                  <AssetImage slot="nav-quizzes" width={20} height={20} alt="" />
                  <span>Quizzes</span>
                </Link>
                <Link
                  to={`/classes/${currentClassId}/assignments`}
                  className={`sidebar-link ${isAssignmentsActive ? 'active' : ''}`}
                >
                  <AssetImage slot="nav-assignments" width={20} height={20} alt="" />
                  <span>Assignments</span>
                </Link>
                {isTeacher && (
                  <>
                    <Link
                      to={`/classes/${currentClassId}/members`}
                      className={`sidebar-link ${isMembersActive ? 'active' : ''}`}
                    >
                      <AssetImage slot="nav-members" width={20} height={20} alt="" />
                      <span>Members</span>
                    </Link>
                    <Link
                      to={`/classes/${currentClassId}/progress`}
                      className={`sidebar-link ${isProgressActive ? 'active' : ''}`}
                    >
                      <AssetImage slot="nav-progress" width={20} height={20} alt="" />
                      <span>Progress</span>
                    </Link>
                  </>
                )}
              </>
            )}
          </div>

          <div className="sidebar-nav-section">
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
        </nav>
      </aside>

      {/* Main Content Area */}
      <div className="app-content-wrapper">
        <header className="app-topbar">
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
