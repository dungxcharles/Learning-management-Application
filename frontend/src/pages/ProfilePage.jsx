import { useState, useEffect } from 'react'
import { authService } from '../services/authService.js'
import FieldError from '../components/FieldError.jsx'
import Loading from '../components/Loading.jsx'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * ProfilePage — ui-spec §5, §6.2, FE-AUTH-01, FE-VIS-01.06
 */
export default function ProfilePage() {
  useDocumentTitle('Profile')
  const { showToast } = useToast()
  const currentUser = authService.getCurrentUser()

  const [displayName, setDisplayName] = useState(currentUser?.displayName || '')
  const [nameLoading, setNameLoading] = useState(false)
  const [nameError, setNameError] = useState('')

  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmNewPassword, setConfirmNewPassword] = useState('')
  const [passLoading, setPassLoading] = useState(false)
  const [passErrors, setPassErrors] = useState({})

  useEffect(() => {
    if (currentUser?.displayName) {
      setDisplayName(currentUser.displayName)
    }
  }, [currentUser?.id, currentUser?.displayName])

  const handleUpdateProfile = async (e) => {
    e.preventDefault()
    setNameError('')

    if (!displayName.trim() || displayName.trim().length < 2 || displayName.trim().length > 100) {
      setNameError(STRINGS.auth.errors.displayNameInvalid)
      return
    }

    setNameLoading(true)
    try {
      await authService.updateProfile({ displayName: displayName.trim() })
      showToast({ type: 'success', message: 'Profile updated successfully.' })
    } catch (err) {
      // 400 từ backend có fieldErrors.displayName
      setNameError(err.fieldErrors?.displayName || err.message || 'Failed to update profile.')
    } finally {
      setNameLoading(false)
    }
  }

  const handleChangePassword = async (e) => {
    e.preventDefault()
    const errs = {}

    if (!currentPassword) {
      errs.current = 'Current password is required.'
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
      // chỉ khi nhận 200 thì service mới thay token trong localStorage
      await authService.changePassword({ currentPassword, newPassword, confirmPassword: confirmNewPassword })
      showToast({ type: 'success', message: 'Password changed successfully.' })
      setCurrentPassword('')
      setNewPassword('')
      setConfirmNewPassword('')
    } catch (err) {
      // 400 từ backend kèm fieldErrors: currentPassword / newPassword / confirmPassword
      if (err.status === 400 && err.fieldErrors) {
        setPassErrors({
          current: err.fieldErrors.currentPassword,
          new: err.fieldErrors.newPassword,
          confirm: err.fieldErrors.confirmPassword,
        })
      } else {
        showToast({ type: 'error', message: err.message || 'Failed to change password.' })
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

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 'var(--space-4)', marginBottom: 'var(--space-6)' }}>
          <div>
            <span style={{ fontSize: '13px', color: 'var(--color-text-muted)', display: 'block', marginBottom: '2px' }}>
              {STRINGS.auth.usernameLabel}
            </span>
            <span style={{ fontSize: '15px', fontWeight: 600, color: 'var(--color-text)' }}>
              {currentUser?.username || '—'}
            </span>
          </div>

          <div>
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

          <button type="submit" className="btn btn-primary" disabled={passLoading}>
            {passLoading ? <Loading label={STRINGS.common.processing} /> : STRINGS.auth.changePasswordBtn}
          </button>
        </form>
      </div>
    </div>
    </PagePanel>
  )
}
