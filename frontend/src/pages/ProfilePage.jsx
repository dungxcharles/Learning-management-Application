import { useState, useEffect } from 'react'
import { authService } from '../services/authService.js'
import FieldError from '../components/FieldError.jsx'
import Loading from '../components/Loading.jsx'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

function mapProfileFieldError(fieldErrors) {
  if (fieldErrors?.displayName) return STRINGS.auth.errors.displayNameInvalid
  return STRINGS.auth.errors.profileUpdateFailed
}

function mapPasswordFieldErrors(err) {
  const fields = err?.fieldErrors || {}
  const mapped = {}
  if (fields.currentPassword) {
    mapped.current = STRINGS.auth.errors.wrongCurrentPassword
  }
  if (fields.newPassword) {
    const raw = String(fields.newPassword).toLowerCase()
    mapped.new = raw.includes('khác') || raw.includes('different') || raw.includes('same')
      ? STRINGS.auth.errors.newPasswordSameAsCurrent
      : STRINGS.auth.errors.passwordInvalid
  }
  if (fields.confirmPassword) {
    mapped.confirm = STRINGS.auth.errors.passwordMismatch
  }
  return mapped
}

/**
 * ProfilePage — ui-spec §5, §6.2, FE-AUTH-01, FE-VIS-01.06, PB-06.02 (G06)
 */
export default function ProfilePage() {
  useDocumentTitle('Profile')
  const { showToast } = useToast()
  const [currentUser, setCurrentUser] = useState(authService.getCurrentUser)

  const [displayName, setDisplayName] = useState(currentUser?.displayName || '')
  const [nameLoading, setNameLoading] = useState(false)
  const [nameError, setNameError] = useState('')
  const [nameSuccess, setNameSuccess] = useState('')

  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmNewPassword, setConfirmNewPassword] = useState('')
  const [passLoading, setPassLoading] = useState(false)
  const [passErrors, setPassErrors] = useState({})
  const [passSuccess, setPassSuccess] = useState('')

  useEffect(() => authService.subscribe(setCurrentUser), [])

  useEffect(() => {
    setDisplayName(currentUser?.displayName || '')
    setNameError('')
    setNameSuccess('')
    setPassErrors({})
    setPassSuccess('')
  }, [currentUser?.id, currentUser?.displayName])

  const handleUpdateProfile = async (e) => {
    e.preventDefault()
    setNameError('')
    setNameSuccess('')

    if (!displayName.trim() || displayName.trim().length < 2 || displayName.trim().length > 100) {
      setNameError(STRINGS.auth.errors.displayNameInvalid)
      return
    }

    setNameLoading(true)
    try {
      await authService.updateProfile({ displayName: displayName.trim() })
      setNameSuccess(STRINGS.auth.profileUpdateSuccess)
      showToast({ type: 'success', message: STRINGS.auth.profileUpdateSuccess })
    } catch (err) {
      setNameError(mapProfileFieldError(err.fieldErrors))
    } finally {
      setNameLoading(false)
    }
  }

  const handleChangePassword = async (e) => {
    e.preventDefault()
    setPassSuccess('')
    const errs = {}

    if (!currentPassword) {
      errs.current = STRINGS.auth.errors.currentPasswordRequired
    }
    if (!newPassword || newPassword.length < 6 || newPassword.length > 72 || newPassword !== newPassword.trim()) {
      errs.new = STRINGS.auth.errors.passwordInvalid
    }
    if (newPassword !== confirmNewPassword) {
      errs.confirm = STRINGS.auth.errors.passwordMismatch
    }

    setPassErrors(errs)
    if (Object.keys(errs).length > 0) return

    setPassLoading(true)
    try {
      // AU-06.04 — PUT /users/me/password {currentPassword, newPassword, confirmPassword};
      // only replaces localStorage jwt on 200 OK.
      await authService.changePassword({ currentPassword, newPassword, confirmPassword: confirmNewPassword })
      setPassSuccess(STRINGS.auth.passwordChangeSuccess)
      showToast({ type: 'success', message: STRINGS.auth.passwordChangeSuccess })
      setCurrentPassword('')
      setNewPassword('')
      setConfirmNewPassword('')
      setPassErrors({})
    } catch (err) {
      if (err.status === 400 && err.fieldErrors) {
        const mapped = mapPasswordFieldErrors(err)
        if (Object.keys(mapped).length > 0) {
          setPassErrors(mapped)
        } else {
          setPassErrors({ general: STRINGS.auth.errors.passwordChangeFailed })
        }
      } else {
        setPassErrors({ general: STRINGS.auth.errors.passwordChangeFailed })
        showToast({ type: 'error', message: STRINGS.auth.errors.passwordChangeFailed })
      }
    } finally {
      setPassLoading(false)
    }
  }

  return (
    <PagePanel style={{ maxWidth: '680px', margin: '0 auto' }}>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-6)' }}>
        <PageHeader title={STRINGS.auth.profileTitle} backTo="/classes" />

      {/* Account Info Card */}
      <div className="content-card">
        <h2 style={{ fontSize: '18px', fontWeight: 600, margin: '0 0 var(--space-4)', color: 'var(--color-text)' }}>
          Account Details
        </h2>

        <div className="profile-info-grid">
          <div style={{ minWidth: 0 }}>
            <span style={{ fontSize: '13px', color: 'var(--color-text-muted)', display: 'block', marginBottom: '2px' }}>
              {STRINGS.auth.usernameLabel}
            </span>
            <span style={{ fontSize: '15px', fontWeight: 600, color: 'var(--color-text)', overflowWrap: 'anywhere' }}>
              {currentUser?.username || '—'}
            </span>
          </div>

          <div style={{ minWidth: 0 }}>
            <span style={{ fontSize: '13px', color: 'var(--color-text-muted)', display: 'block', marginBottom: '2px' }}>
              {STRINGS.auth.roleLabel}
            </span>
            <span
              style={{
                display: 'inline-block',
                fontSize: '12px',
                fontWeight: 600,
                backgroundColor: 'var(--color-accent-tint)',
                color: 'var(--color-accent)',
                padding: '2px 8px',
                borderRadius: 'var(--radius-full)',
              }}
            >
              {currentUser?.role === 'TEACHER' ? STRINGS.auth.teacherRole : STRINGS.auth.studentRole}
            </span>
          </div>
        </div>

        <form onSubmit={handleUpdateProfile}>
          <div className="form-group">
            <label htmlFor="prof-displayName" className="form-label">
              {STRINGS.auth.displayNameLabel}
            </label>
            <input
              id="prof-displayName"
              type="text"
              className="form-input"
              value={displayName}
              onChange={(e) => setDisplayName(e.target.value)}
              disabled={nameLoading}
            />
            <FieldError message={nameError} />
            {nameSuccess && (
              <p role="status" style={{ margin: 'var(--space-2) 0 0', fontSize: '13px', color: 'var(--color-success)', fontWeight: 500 }}>
                {nameSuccess}
              </p>
            )}
          </div>

          <button type="submit" className="btn btn-primary" disabled={nameLoading}>
            {nameLoading ? <Loading label={STRINGS.common.processing} /> : STRINGS.auth.saveProfileBtn}
          </button>
        </form>
      </div>

      {/* Change Password Card */}
      <div className="content-card">
        <h2 style={{ fontSize: '20px', fontWeight: 700, margin: '0 0 var(--space-4)', color: 'var(--color-text)' }}>
          {STRINGS.auth.changePasswordTitle}
        </h2>

        <form onSubmit={handleChangePassword}>
          <div className="form-group">
            <label htmlFor="prof-currPass" className="form-label">
              {STRINGS.auth.currentPasswordLabel}
            </label>
            <input
              id="prof-currPass"
              type="password"
              className="form-input"
              value={currentPassword}
              onChange={(e) => setCurrentPassword(e.target.value)}
              disabled={passLoading}
              autoComplete="current-password"
            />
            <FieldError message={passErrors.current} />
          </div>

          <div className="form-group">
            <label htmlFor="prof-newPass" className="form-label">
              {STRINGS.auth.newPasswordLabel}
            </label>
            <input
              id="prof-newPass"
              type="password"
              className="form-input"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              placeholder={STRINGS.auth.passwordPlaceholder}
              disabled={passLoading}
              autoComplete="new-password"
            />
            <FieldError message={passErrors.new} />
          </div>

          <div className="form-group">
            <label htmlFor="prof-confPass" className="form-label">
              {STRINGS.auth.confirmPasswordLabel}
            </label>
            <input
              id="prof-confPass"
              type="password"
              className="form-input"
              value={confirmNewPassword}
              onChange={(e) => setConfirmNewPassword(e.target.value)}
              disabled={passLoading}
              autoComplete="new-password"
            />
            <FieldError message={passErrors.confirm} />
          </div>

          {passErrors.general && <FieldError message={passErrors.general} />}
          {passSuccess && (
            <p role="status" style={{ margin: '0 0 var(--space-3)', fontSize: '13px', color: 'var(--color-success)', fontWeight: 500 }}>
              {passSuccess}
            </p>
          )}

          <button type="submit" className="btn btn-primary" disabled={passLoading}>
            {passLoading ? <Loading label={STRINGS.common.processing} /> : STRINGS.auth.changePasswordBtn}
          </button>
        </form>
      </div>
    </div>
    </PagePanel>
  )
}
