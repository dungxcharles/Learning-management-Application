import { Routes, Route, Navigate } from 'react-router-dom'
import Layout from './components/Layout.jsx'

// Public pages (Spec §9.1 group 1)
import LoginPage from './pages/LoginPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'

// Auth-required pages (Spec §9.1 groups 2-4)
import ProfilePage from './pages/ProfilePage.jsx'
import ClassListPage from './pages/ClassListPage.jsx'
import ClassDetailPage from './pages/ClassDetailPage.jsx'

/**
 * Route map per Spec §9.1 / U-18.
 *
 * Public:
 *   /login, /register (switch between each other)
 *
 * Auth required (wrapped in <Layout/>):
 *   /profile          — group 2: profile
 *   /classes          — group 3/4: home = class list
 *   /classes/:id/*    — class-scoped, 4 horizontal tabs:
 *                       Documents | Quiz | Assignment | Members/Progress
 *
 * Catch-all * → redirect to /classes
 */
export default function AppRoutes() {
  return (
    <Routes>
      {/* Public */}
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      {/* Auth required */}
      <Route element={<Layout />}>
        <Route path="/profile" element={<ProfilePage />} />
        <Route path="/classes" element={<ClassListPage />} />
        <Route path="/classes/:id/*" element={<ClassDetailPage />} />
      </Route>

      {/* Catch-all */}
      <Route path="*" element={<Navigate to="/classes" replace />} />
    </Routes>
  )
}
