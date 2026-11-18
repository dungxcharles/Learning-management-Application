import { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { authService } from '../services/authService.js'
import AssetImage from '../components/AssetImage.jsx'
import AuthSplitLayout from '../components/AuthSplitLayout.jsx'
import Loading from '../components/Loading.jsx'
import { STRINGS } from '../constants/strings.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * LoginPage — ui-spec §5, §6.2, FE-PL-03 (mockup 00-demo.png)
 * Supports standard /login and /login/demo via showDemo prop.
 */
export default function LoginPage({ showDemo = false }) {
  useDocumentTitle(STRINGS.auth.signInTitle || 'Sign in')
  const navigate = useNavigate()
  const location = useLocation()
  const from = location.state?.from?.pathname || '/classes'

  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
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
    <AuthSplitLayout>
      <h2 className="auth-form-title">
        {STRINGS.auth.signInTitle}
      </h2>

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
          role="alert"
        >
          {generalError}
        </div>
      )}

      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label htmlFor="login-username" className="form-label">
            {STRINGS.auth.usernameLabel}
          </label>
          <div className="auth-input-group">
            <span className="auth-input-icon">
              <AssetImage slot="auth-field-user" alt="" width={18} height={18} />
            </span>
            <input
              id="login-username"
              type="text"
              className="form-input auth-input-field"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Username"
              disabled={loading}
              autoComplete="username"
              required
            />
          </div>
        </div>

        <div className="form-group" style={{ marginBottom: 'var(--space-6)' }}>
          <label htmlFor="login-password" className="form-label">
            {STRINGS.auth.passwordLabel}
          </label>
          <div className="auth-input-group">
            <span className="auth-input-icon">
              <AssetImage slot="auth-field-lock" alt="" width={18} height={18} />
            </span>
            <input
              id="login-password"
              type={showPassword ? 'text' : 'password'}
              className="form-input auth-input-field"
              style={{ paddingRight: '56px' }}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
              disabled={loading}
              autoComplete="current-password"
              required
            />
            <button
              type="button"
              className="auth-password-toggle"
              onClick={() => setShowPassword((prev) => !prev)}
              aria-pressed={showPassword}
              aria-label={showPassword ? 'Hide password' : 'Show password'}
            >
              {showPassword ? STRINGS.auth.hidePassword : STRINGS.auth.showPassword}
            </button>
          </div>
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

      {showDemo && (
        <>
          <div className="auth-divider">
            <hr />
            <span className="auth-divider-text">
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
        </>
      )}

      <div style={{ marginTop: 'var(--space-6)', textAlign: 'center', fontSize: '14px' }}>
        <span style={{ color: 'var(--color-text-muted)' }}>
          {STRINGS.auth.noAccount}{' '}
        </span>
        <Link to="/register" style={{ color: 'var(--color-accent)', fontWeight: 600 }}>
          {STRINGS.auth.signUpLink}
        </Link>
      </div>
    </AuthSplitLayout>
  )
}
