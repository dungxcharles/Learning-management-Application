import { lazy, Suspense } from 'react'
import { Routes, Route, Navigate, useLocation } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import { authService } from './services/authService.js'

// Pages
import WelcomePage from './pages/WelcomePage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import ProfilePage from './pages/ProfilePage.jsx'
import ClassListPage from './pages/ClassListPage.jsx'
import ClassDetailPage from './pages/ClassDetailPage.jsx'
import HomePage from './pages/HomePage.jsx'
import NotificationsPage from './pages/NotificationsPage.jsx'
import OverviewDocumentsPage from './pages/OverviewDocumentsPage.jsx'
import OverviewQuizzesPage from './pages/OverviewQuizzesPage.jsx'
import OverviewAssignmentsPage from './pages/OverviewAssignmentsPage.jsx'
import ResultsPage from './pages/ResultsPage.jsx'
import UnauthorizedPage from './pages/UnauthorizedPage.jsx'
import ForbiddenPage from './pages/ForbiddenPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'
import ConflictPage from './pages/ConflictPage.jsx'
import NetworkErrorPage from './pages/NetworkErrorPage.jsx'

const DemoStatesPage = import.meta.env.DEV
  ? lazy(() => import('./pages/DemoStatesPage.jsx'))
  : null

/**
 * Route guards — ui-spec §5
 */
export function RequireAuth({ children }) {
  const user = authService.getCurrentUser()
  const location = useLocation()

  if (!user) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  return children
}

export function RequireRole({ role, children }) {
  const user = authService.getCurrentUser()
  if (!user) {
    return <Navigate to="/login" replace />
  }
  if (user.role !== role) {
    return <Navigate to="/403" replace />
  }
  return children
}

/**
 * Application Routes
 */
export default function AppRoutes() {
  return (
    <Routes>
      {/* Public Pages */}
      <Route path="/" element={<WelcomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/401" element={<UnauthorizedPage />} />
      <Route path="/403" element={<ForbiddenPage />} />
      <Route path="/404" element={<NotFoundPage />} />
      <Route path="/409" element={<ConflictPage />} />
      <Route path="/network-error" element={<NetworkErrorPage />} />
      {import.meta.env.DEV && DemoStatesPage && (
        <Route
          path="/demo-states"
          element={(
            <Suspense fallback={null}>
              <DemoStatesPage />
            </Suspense>
          )}
        />
      )}

      {/* Authenticated Pages wrapped in Layout */}
      <Route
        element={
          <RequireAuth>
            <Layout />
          </RequireAuth>
        }
      >
        <Route path="/home" element={<HomePage />} />
        <Route path="/classes" element={<ClassListPage />} />
        <Route path="/classes/:id/*" element={<ClassDetailPage />} />
        <Route path="/documents" element={<OverviewDocumentsPage />} />
        <Route path="/notifications" element={<NotificationsPage />} />
        <Route path="/quizzes" element={<OverviewQuizzesPage />} />
        <Route path="/assignments" element={<OverviewAssignmentsPage />} />
        <Route path="/results" element={<ResultsPage />} />
        <Route path="/profile" element={<ProfilePage />} />
      </Route>

      {/* Catch-all */}
      <Route path="*" element={<Navigate to="/404" replace />} />
    </Routes>
  )
}
