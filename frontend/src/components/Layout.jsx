import { Outlet, Link, useNavigate } from 'react-router-dom'
import AssetImage from './AssetImage.jsx'
import { STRINGS } from '../constants/strings.js'
import { authService } from '../services/authService.js'

/**
 * Main application layout — ui-spec §5, §6.1
 * Header contains brand logo, profile link, and sign-out button.
 */
export default function Layout() {
  const navigate = useNavigate()
  const currentUser = authService.getCurrentUser()

  const handleLogout = () => {
    authService.logout()
    navigate('/login')
  }

  return (
    <div className="app-layout">
      <header className="app-header">
        <Link to="/classes" className="app-logo-link">
          <AssetImage slot="brand-logo" alt={STRINGS.brand.name} width={120} height={28} />
          <span className="app-brand-name">{STRINGS.brand.name}</span>
        </Link>
        <div className="app-header-right">
          {currentUser && (
            <span className="app-user-role-badge">
              {currentUser.role === 'TEACHER' ? STRINGS.auth.teacherRole : STRINGS.auth.studentRole}
            </span>
          )}
          <Link to="/profile" className="app-user">
            {currentUser?.displayName || STRINGS.auth.profileTitle}
          </Link>
          <button type="button" onClick={handleLogout} className="btn-logout">
            {STRINGS.auth.signOutBtn}
          </button>
        </div>
      </header>
      <main className="app-main">
        <Outlet />
      </main>
    </div>
  )
}
