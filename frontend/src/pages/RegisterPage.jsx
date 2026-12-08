import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { authService } from '../services/authService.js'
import AssetImage from '../components/AssetImage.jsx'
import FieldError from '../components/FieldError.jsx'
import Loading from '../components/Loading.jsx'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * RegisterPage — ui-spec §5, §6.2, FE-AUTH-01
 */
export default function RegisterPage() {
  useDocumentTitle('Register')
  const navigate = useNavigate()
  const { showToast } = useToast()

  const [username, setUsername] = useState('')
  const [displayName, setDisplayName] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [role, setRole] = useState('STUDENT')

  const [errors, setErrors] = useState({})
  const [loading, setLoading] = useState(false)
  const [generalError, setGeneralError] = useState('')

  // Validation khớp Spec §5.1 (backend cũng kiểm lại — phần này chỉ chặn sớm ở client)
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
      // AU-01.05 — POST /auth/register thật; 201 là thành công, lỗi 400 kèm fieldErrors từng trường (§10.2)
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
      // 400 VALIDATION_ERROR: hiện fieldErrors từng trường ngay dưới input
      if (err.status === 400 && err.fieldErrors) {
        setErrors({
          username: err.code === 'VALIDATION_ERROR'
            && err.fieldErrors.username === 'Tên đăng nhập đã tồn tại'
            ? STRINGS.auth.errors.usernameTaken
            : err.fieldErrors.username,
          displayName: err.fieldErrors.displayName,
          password: err.fieldErrors.password,
          confirmPassword: err.fieldErrors.confirmPassword,
        })
      } else {
        setGeneralError(err.message || 'Registration failed.')
      }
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
          maxWidth: '460px',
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
            {STRINGS.auth.registerTitle}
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
            <label htmlFor="reg-username" className="form-label">
              {STRINGS.auth.usernameLabel}
            </label>
            <input
              id="reg-username"
              type="text"
              className="form-input"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder={STRINGS.auth.usernamePlaceholder}
              disabled={loading}
              autoComplete="username"
            />
            <FieldError message={errors.username} />
          </div>

          <div className="form-group">
            <label htmlFor="reg-displayName" className="form-label">
              {STRINGS.auth.displayNameLabel}
            </label>
            <input
              id="reg-displayName"
              type="text"
              className="form-input"
              value={displayName}
              onChange={(e) => setDisplayName(e.target.value)}
              placeholder={STRINGS.auth.displayNamePlaceholder}
              disabled={loading}
            />
            <FieldError message={errors.displayName} />
          </div>

          <div className="form-group">
            <label htmlFor="reg-password" className="form-label">
              {STRINGS.auth.passwordLabel}
            </label>
            <input
              id="reg-password"
              type="password"
              className="form-input"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder={STRINGS.auth.passwordPlaceholder}
              disabled={loading}
              autoComplete="new-password"
            />
            <FieldError message={errors.password} />
          </div>

          <div className="form-group">
            <label htmlFor="reg-confirmPassword" className="form-label">
              {STRINGS.auth.confirmPasswordLabel}
            </label>
            <input
              id="reg-confirmPassword"
              type="password"
              className="form-input"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              placeholder={STRINGS.auth.confirmPasswordPlaceholder}
              disabled={loading}
              autoComplete="new-password"
            />
            <FieldError message={errors.confirmPassword} />
          </div>

          <div className="form-group" style={{ marginBottom: 'var(--space-6)' }}>
            <label className="form-label">{STRINGS.auth.roleLabel}</label>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 'var(--space-3)' }}>
              <button
                type="button"
                className="btn"
                onClick={() => setRole('STUDENT')}
                style={{
                  border: '1px solid',
                  borderColor: role === 'STUDENT' ? 'var(--color-accent)' : 'var(--color-border)',
                  backgroundColor: role === 'STUDENT' ? 'var(--color-accent-tint)' : 'var(--color-bg)',
                  color: role === 'STUDENT' ? 'var(--color-accent)' : 'var(--color-text)',
                  fontWeight: role === 'STUDENT' ? 600 : 400,
                  padding: '10px',
                }}
              >
                {STRINGS.auth.studentRole}
              </button>
              <button
                type="button"
                className="btn"
                onClick={() => setRole('TEACHER')}
                style={{
                  border: '1px solid',
                  borderColor: role === 'TEACHER' ? 'var(--color-accent)' : 'var(--color-border)',
                  backgroundColor: role === 'TEACHER' ? 'var(--color-accent-tint)' : 'var(--color-bg)',
                  color: role === 'TEACHER' ? 'var(--color-accent)' : 'var(--color-text)',
                  fontWeight: role === 'TEACHER' ? 600 : 400,
                  padding: '10px',
                }}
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

        <div style={{ marginTop: 'var(--space-6)', textAlign: 'center', fontSize: '14px' }}>
          <Link to="/login" style={{ color: 'var(--color-accent)' }}>
            {STRINGS.auth.switchToLogin}
          </Link>
        </div>
      </div>
    </div>
  )
}
