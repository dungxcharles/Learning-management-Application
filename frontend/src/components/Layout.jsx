import { Outlet, Link, useNavigate } from 'react-router-dom'

/**
 * Main layout — Spec §9.1, mockup 01-class-list.png / 02-documents.png.
 *
 * Header: "LearnClass" (fixed product name, Spec §1.4 / U-18), user info, Đăng xuất.
 * Main content area: renders the active route via <Outlet/>.
 *
 * No hard-coded names/scores from mockup images.
 */
export default function Layout() {
  const navigate = useNavigate()

  const handleLogout = () => {
    localStorage.removeItem('jwt')
    navigate('/login')
  }

  return (
    <div className="app-layout">
      <header className="app-header">
        <Link to="/classes" className="app-logo">LearnClass</Link>
        <div className="app-header-right">
          <Link to="/profile" className="app-user">Hồ sơ</Link>
          <button onClick={handleLogout} className="btn-logout">Đăng xuất</button>
        </div>
      </header>
      <main className="app-main">
        <Outlet />
      </main>
    </div>
  )
}
