import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { authService } from '../services/authService.js'
import AssetImage from '../components/AssetImage.jsx'
import AuthSplitLayout from '../components/AuthSplitLayout.jsx'
import FieldError from '../components/FieldError.jsx'
import Loading from '../components/Loading.jsx'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

function mapRegisterFieldError(field, rawMessage) {
  if (!rawMessage) return undefined
  if (field === 'username') {
    const normalized = String(rawMessage).toLowerCase()
    if (rawMessage === 'Tên đăng nhập đã tồn tại' || normalized.includes('tồn tại') || normalized.includes('taken')) {
      return STRINGS.auth.errors.usernameTaken
    }
    return STRINGS.auth.errors.usernameInvalid
  }
  if (field === 'displayName') return STRINGS.auth.errors.displayNameInvalid
  if (field === 'password') return STRINGS.auth.errors.passwordInvalid
  if (field === 'confirmPassword') return STRINGS.auth.errors.passwordMismatch
  return undefined
}

/**
 * RegisterPage — ui-spec §5, §6.2, FE-AUTH-01, PB-02.02 (G04, G05)
 * Synchronized with LoginPage via AuthSplitLayout, 100% English UI/errors,
 * and independent accessible Show/Hide toggles for Password and Confirm password.
 */
export default function RegisterPage() {
  useDocumentTitle(STRINGS.auth.registerBtn || 'Register')
  const navigate = useNavigate()
  const { showToast } = useToast()

  const [username, setUsername] = useState('')
  const [displayName, setDisplayName] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)
  const [role, setRole] = useState('STUDENT')

  const [errors, setErrors] = useState({})
  const [loading, setLoading] = useState(false)
  const [generalError, setGeneralError] = useState('')

  // Client pre-validation matching Spec §5.1 (server validates authoritatively as well).
  const validate = () => {
    const errs = {}
    if (!/^[A-Za-z0-9_]{4,30}$/.test(username.trim())) {
      errs.username = STRINGS.auth.errors.usernameInvalid
    }
    if (!displayName.trim() || displayName.trim().length < 2 || displayName.trim().length > 100) {
      errs.displayName = STRINGS.auth.errors.displayNameInvalid
    }
    if (!password || password.length < 6 || password.length > 72 || password !== password.trim()) {
      errs.password = STRINGS.auth.errors.passwordInvalid
    }
    if (password !== confirmPassword) {
      errs.confirmPassword = STRINGS.auth.errors.passwordMismatch
    }
    setErrors(errs)
    return Object.keys(errs).length === 0
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setGeneralError('')

    if (!validate()) return

    setLoading(true)
    try {
      await authService.register({
        username: username.trim(),
        displayName: displayName.trim(),
        password,
        confirmPassword,
        role,
      })
      showToast({ type: 'success', message: 'Account registered successfully! Please sign in.' })
      navigate('/login')
    } catch (err) {
      if (err.status === 400 && err.fieldErrors) {
        setErrors({
          username: mapRegisterFieldError('username', err.fieldErrors.username),
          displayName: mapRegisterFieldError('displayName', err.fieldErrors.displayName),
          password: mapRegisterFieldError('password', err.fieldErrors.password),
          confirmPassword: mapRegisterFieldError('confirmPassword', err.fieldErrors.confirmPassword),
        })
      } else {
        setGeneralError(STRINGS.auth.errors.registerFailed)
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <AuthSplitLayout>
      <h2 className="auth-form-title">
        {STRINGS.auth.registerTitle}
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
          <label htmlFor="reg-username" className="form-label">
            {STRINGS.auth.usernameLabel}
          </label>
          <div className="auth-input-group">
            <span className="auth-input-icon">
              <AssetImage slot="auth-field-user" alt="" width={18} height={18} />
            </span>
            <input
              id="reg-username"
              type="text"
              className="form-input auth-input-field"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder={STRINGS.auth.usernamePlaceholder}
              disabled={loading}
              autoComplete="username"
            />
          </div>
          <FieldError message={errors.username} />
        </div>

        <div className="form-group">
          <label htmlFor="reg-displayName" className="form-label">
            {STRINGS.auth.displayNameLabel}
          </label>
          <div className="auth-input-group">
            <span className="auth-input-icon">
              <AssetImage slot="auth-field-user" alt="" width={18} height={18} />
            </span>
            <input
              id="reg-displayName"
              type="text"
              className="form-input auth-input-field"
              value={displayName}
              onChange={(e) => setDisplayName(e.target.value)}
              placeholder={STRINGS.auth.displayNamePlaceholder}
              disabled={loading}
            />
          </div>
          <FieldError message={errors.displayName} />
        </div>

        <div className="form-group">
          <label htmlFor="reg-password" className="form-label">
            {STRINGS.auth.passwordLabel}
          </label>
          <div className="auth-input-group">
            <span className="auth-input-icon">
              <AssetImage slot="auth-field-lock" alt="" width={18} height={18} />
            </span>
            <input
              id="reg-password"
              type={showPassword ? 'text' : 'password'}
              className="form-input auth-input-field auth-input-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder={STRINGS.auth.passwordPlaceholder}
              disabled={loading}
              autoComplete="new-password"
            />
            <button
              type="button"
              className="auth-password-toggle"
              onClick={() => setShowPassword((prev) => !prev)}
              aria-pressed={showPassword}
              aria-label={showPassword ? 'Hide password' : 'Show password'}
              disabled={loading}
            >
              {showPassword ? STRINGS.auth.hidePassword : STRINGS.auth.showPassword}
            </button>
          </div>
          <FieldError message={errors.password} />
        </div>

        <div className="form-group">
          <label htmlFor="reg-confirmPassword" className="form-label">
            {STRINGS.auth.confirmPasswordLabel}
          </label>
          <div className="auth-input-group">
            <span className="auth-input-icon">
              <AssetImage slot="auth-field-lock" alt="" width={18} height={18} />
            </span>
            <input
              id="reg-confirmPassword"
              type={showConfirmPassword ? 'text' : 'password'}
              className="form-input auth-input-field auth-input-password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              placeholder={STRINGS.auth.confirmPasswordPlaceholder}
              disabled={loading}
              autoComplete="new-password"
            />
            <button
              type="button"
              className="auth-password-toggle"
              onClick={() => setShowConfirmPassword((prev) => !prev)}
              aria-pressed={showConfirmPassword}
              aria-label={showConfirmPassword ? 'Hide confirm password' : 'Show confirm password'}
              disabled={loading}
            >
              {showConfirmPassword ? STRINGS.auth.hidePassword : STRINGS.auth.showPassword}
            </button>
          </div>
          <FieldError message={errors.confirmPassword} />
        </div>

        <div className="form-group" style={{ marginBottom: 'var(--space-5)' }}>
          <label className="form-label">{STRINGS.auth.roleLabel}</label>
          <div className="auth-role-grid" role="group" aria-label={STRINGS.auth.roleLabel}>
            <button
              type="button"
              className={`btn auth-role-btn ${role === 'STUDENT' ? 'active' : ''}`}
              aria-pressed={role === 'STUDENT'}
              onClick={() => setRole('STUDENT')}
              disabled={loading}
            >
              {STRINGS.auth.studentRole}
            </button>
            <button
              type="button"
              className={`btn auth-role-btn ${role === 'TEACHER' ? 'active' : ''}`}
              aria-pressed={role === 'TEACHER'}
              onClick={() => setRole('TEACHER')}
              disabled={loading}
            >
              {STRINGS.auth.teacherRole}
            </button>
          </div>
        </div>

        <button
          type="submit"
          className="btn btn-primary"
          style={{ width: '100%', padding: '12px', fontSize: '15px' }}
          disabled={loading}
        >
          {loading ? <Loading label={STRINGS.common.processing} /> : STRINGS.auth.registerBtn}
        </button>
      </form>

      <div style={{ marginTop: 'var(--space-4)', textAlign: 'center', fontSize: '14px' }}>
        <span style={{ color: 'var(--color-text-muted)' }}>
          Already have an account?{' '}
        </span>
        <Link to="/login" style={{ color: 'var(--color-accent)', fontWeight: 600 }}>
          Sign In
        </Link>
      </div>
    </AuthSplitLayout>
  )
}
