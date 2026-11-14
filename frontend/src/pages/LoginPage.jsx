import { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { authService } from '../services/authService.js'
import AssetImage from '../components/AssetImage.jsx'
import FieldError from '../components/FieldError.jsx'
import Loading from '../components/Loading.jsx'
import { STRINGS } from '../constants/strings.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * LoginPage — ui-spec §5, §6.2, FE-AUTH-01
 */
export default function LoginPage() {
  useDocumentTitle('Sign In')
  const navigate = useNavigate()
  const location = useLocation()
  const from = location.state?.from?.pathname || '/classes'

  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [generalError, setGeneralError] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    setGeneralError('')

    if (!username.trim() || !password) {
      setGeneralError(STRINGS.auth.errors.invalidCredentials)
      return
    }

    setLoading(true)
    try {
      await authService.login(username.trim(), password)
      navigate(from, { replace: true })
    } catch (err) {
      setGeneralError(err.message || STRINGS.auth.errors.invalidCredentials)
    } finally {
      setLoading(false)
    }
  }

  const handleDemoLogin = async (role) => {
    setLoading(true)
    setGeneralError('')
    try {
      await authService.demoLogin(role)
      navigate(from, { replace: true })
    } catch (err) {
      setGeneralError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div
      style={{
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        backgroundColor: 'var(--color-surface)',
        padding: 'var(--space-4)',
      }}
    >
      <div
        className="content-card"
        style={{
          width: '100%',
          maxWidth: '420px',
          padding: 'var(--space-8)',
          boxShadow: 'var(--shadow-lg)',
          borderRadius: 'var(--radius-lg)',
        }}
      >
        <div style={{ textAlign: 'center', marginBottom: 'var(--space-6)' }}>
          <div style={{ display: 'inline-flex', marginBottom: 'var(--space-2)' }}>
            <AssetImage slot="brand-mark" alt={STRINGS.brand.name} width={36} height={36} />
          </div>
          <h1
            style={{
              fontSize: '24px',
              fontWeight: 700,
              color: 'var(--color-text)',
              margin: '0 0 var(--space-1)',
            }}
          >
            {STRINGS.auth.loginTitle}
          </h1>
          <p style={{ color: 'var(--color-text-muted)', fontSize: '14px', margin: 0 }}>
            {STRINGS.brand.tagline}
          </p>
        </div>

        {generalError && (
          <div
            style={{
              padding: 'var(--space-3) var(--space-4)',
              backgroundColor: 'var(--color-danger-bg)',
              border: '1px solid var(--color-danger-border)',
              borderRadius: 'var(--radius-sm)',
              color: 'var(--color-danger)',
              fontSize: '13px',
              marginBottom: 'var(--space-4)',
              textAlign: 'center',
            }}
          >
            {generalError}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="login-username" className="form-label">
              {STRINGS.auth.usernameLabel}
            </label>
            <input
              id="login-username"
              type="text"
              className="form-input"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="e.g. teacher_demo"
              disabled={loading}
              autoComplete="username"
            />
          </div>

          <div className="form-group" style={{ marginBottom: 'var(--space-6)' }}>
            <label htmlFor="login-password" className="form-label">
              {STRINGS.auth.passwordLabel}
            </label>
            <input
              id="login-password"
              type="password"
              className="form-input"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
              disabled={loading}
              autoComplete="current-password"
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', padding: '12px', fontSize: '15px' }}
            disabled={loading}
          >
            {loading ? <Loading label={STRINGS.common.processing} /> : STRINGS.auth.signInBtn}
          </button>
        </form>

        <div style={{ margin: 'var(--space-6) 0', position: 'relative', textAlign: 'center' }}>
          <hr style={{ border: 'none', borderTop: '1px solid var(--color-border)', margin: 0 }} />
          <span
            style={{
              position: 'relative',
              top: '-10px',
              backgroundColor: 'var(--color-bg)',
              padding: '0 var(--space-3)',
              color: 'var(--color-text-faint)',
              fontSize: '12px',
              fontWeight: 500,
            }}
          >
            OR DEMO ACCOUNTS
          </span>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 'var(--space-3)' }}>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => handleDemoLogin('TEACHER')}
            disabled={loading}
            style={{ fontSize: '13px' }}
          >
            {STRINGS.auth.demoTeacherBtn}
          </button>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => handleDemoLogin('STUDENT')}
            disabled={loading}
            style={{ fontSize: '13px' }}
          >
            {STRINGS.auth.demoStudentBtn}
          </button>
        </div>

        <div style={{ marginTop: 'var(--space-6)', textAlign: 'center', fontSize: '14px' }}>
          <Link to="/register" style={{ color: 'var(--color-accent)' }}>
            {STRINGS.auth.switchToRegister}
          </Link>
        </div>
      </div>
    </div>
  )
}
