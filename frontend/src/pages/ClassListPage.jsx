import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { classService } from '../services/classService.js'
import { authService } from '../services/authService.js'
import EmptyState from '../components/EmptyState.jsx'
import Loading from '../components/Loading.jsx'
import FieldError from '../components/FieldError.jsx'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * ClassListPage — ui-spec §5, §6.2, FE-CLS-01
 */
export default function ClassListPage() {
  useDocumentTitle('Classes')
  const { showToast } = useToast()
  const currentUser = authService.getCurrentUser()
  const isTeacher = currentUser?.role === 'TEACHER'

  const [classes, setClasses] = useState([])
  const [loading, setLoading] = useState(true)

  // Modals
  const [showCreateModal, setShowCreateModal] = useState(false)
  const [showJoinModal, setShowJoinModal] = useState(false)

  // Create form
  const [className, setClassName] = useState('')
  const [classDesc, setClassDesc] = useState('')
  const [createLoading, setCreateLoading] = useState(false)
  const [createError, setCreateError] = useState('')

  // Join form
  const [joinCode, setJoinCode] = useState('')
  const [joinLoading, setJoinLoading] = useState(false)
  const [joinError, setJoinError] = useState('')

  const loadClasses = async () => {
    try {
      setLoading(true)
      const data = await classService.getClasses()
      setClasses(data)
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Failed to load classes.' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadClasses()
  }, [])

  const handleCreateSubmit = async (e) => {
    e.preventDefault()
    setCreateError('')

    if (!className.trim()) {
      setCreateError('Class name is required.')
      return
    }

    setCreateLoading(true)
    try {
      await classService.createClass({ name: className, description: classDesc })
      showToast({ type: 'success', message: STRINGS.classes.createSuccess })
      setShowCreateModal(false)
      setClassName('')
      setClassDesc('')
      loadClasses()
    } catch (err) {
      setCreateError(err.message || 'Failed to create class.')
    } finally {
      setCreateLoading(false)
    }
  }

  const handleJoinSubmit = async (e) => {
    e.preventDefault()
    setJoinError('')

    if (!joinCode.trim()) {
      setJoinError('Please enter a join code.')
      return
    }

    setJoinLoading(true)
    try {
      await classService.joinClass(joinCode.trim().toUpperCase())
      showToast({ type: 'success', message: STRINGS.classes.joinSuccess })
      setShowJoinModal(false)
      setJoinCode('')
      loadClasses()
    } catch (err) {
      setJoinError(err.message || 'Failed to join class.')
    } finally {
      setJoinLoading(false)
    }
  }

  return (
    <div>
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          marginBottom: 'var(--space-6)',
        }}
      >
        <h1 style={{ fontSize: '26px', fontWeight: 700, margin: 0, color: 'var(--color-text)' }}>
          {STRINGS.classes.title}
        </h1>

        <div>
          {isTeacher ? (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setShowCreateModal(true)}
            >
              {STRINGS.classes.createClassBtn}
            </button>
          ) : (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setShowJoinModal(true)}
            >
              {STRINGS.classes.joinClassBtn}
            </button>
          )}
        </div>
      </div>

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} size={24} />
        </div>
      ) : classes.length === 0 ? (
        <EmptyState
          message={isTeacher ? STRINGS.classes.emptyTeacher : STRINGS.classes.emptyStudent}
          slot="empty-classes"
        />
      ) : (
        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))',
            gap: 'var(--space-6)',
          }}
        >
          {classes.map((c) => (
            <Link
              key={c.id}
              to={`/classes/${c.id}/documents`}
              style={{ textDecoration: 'none', color: 'inherit' }}
            >
              <div
                className="content-card"
                style={{
                  height: '100%',
                  display: 'flex',
                  flexDirection: 'column',
                  justifyContent: 'space-between',
                  transition: 'transform var(--dur-fast), box-shadow var(--dur-fast)',
                  cursor: 'pointer',
                }}
              >
                <div>
                  <div
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'space-between',
                      marginBottom: 'var(--space-2)',
                    }}
                  >
                    <span
                      style={{
                        fontSize: '11px',
                        fontFamily: 'var(--font-mono)',
                        backgroundColor: 'var(--color-surface)',
                        padding: '2px 6px',
                        borderRadius: 'var(--radius-sm)',
                        color: 'var(--color-text-muted)',
                      }}
                    >
                      {c.code}
                    </span>
                    <span style={{ fontSize: '13px', color: 'var(--color-text-faint)' }}>
                      {c.memberCount} {c.memberCount === 1 ? 'member' : 'members'}
                    </span>
                  </div>

                  <h2
                    style={{
                      fontSize: '18px',
                      fontWeight: 700,
                      color: 'var(--color-text)',
                      margin: '0 0 var(--space-2)',
                    }}
                  >
                    {c.name}
                  </h2>

                  <p
                    style={{
                      fontSize: '14px',
                      color: 'var(--color-text-muted)',
                      lineHeight: 1.5,
                      margin: 0,
                    }}
                  >
                    {c.description || 'No description provided.'}
                  </p>
                </div>

                <div
                  style={{
                    marginTop: 'var(--space-6)',
                    paddingTop: 'var(--space-4)',
                    borderTop: '1px solid var(--color-border)',
                    fontSize: '13px',
                    fontWeight: 500,
                    color: 'var(--color-accent)',
                  }}
                >
                  Enter Class →
                </div>
              </div>
            </Link>
          ))}
        </div>
      )}

      {/* Modal Create Class */}
      {showCreateModal && (
        <div className="modal-backdrop" onClick={() => setShowCreateModal(false)}>
          <div
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="create-class-title"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 id="create-class-title" className="modal-title">
              {STRINGS.classes.createClassBtn}
            </h3>

            <form onSubmit={handleCreateSubmit}>
              <div className="form-group">
                <label htmlFor="cls-name" className="form-label">
                  {STRINGS.classes.classNameLabel} *
                </label>
                <input
                  id="cls-name"
                  type="text"
                  className="form-input"
                  value={className}
                  onChange={(e) => setClassName(e.target.value)}
                  placeholder={STRINGS.classes.classNamePlaceholder}
                  disabled={createLoading}
                  autoFocus
                />
                <FieldError message={createError} />
              </div>

              <div className="form-group" style={{ marginBottom: 'var(--space-6)' }}>
                <label htmlFor="cls-desc" className="form-label">
                  {STRINGS.classes.descriptionLabel}
                </label>
                <textarea
                  id="cls-desc"
                  rows={3}
                  className="form-textarea"
                  value={classDesc}
                  onChange={(e) => setClassDesc(e.target.value)}
                  placeholder={STRINGS.classes.descriptionPlaceholder}
                  disabled={createLoading}
                />
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowCreateModal(false)}
                  disabled={createLoading}
                >
                  {STRINGS.common.cancel}
                </button>
                <button type="submit" className="btn btn-primary" disabled={createLoading}>
                  {createLoading ? <Loading label={STRINGS.common.processing} /> : STRINGS.common.save}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal Join Class */}
      {showJoinModal && (
        <div className="modal-backdrop" onClick={() => setShowJoinModal(false)}>
          <div
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="join-class-title"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 id="join-class-title" className="modal-title">
              {STRINGS.classes.joinClassBtn}
            </h3>

            <form onSubmit={handleJoinSubmit}>
              <div className="form-group" style={{ marginBottom: 'var(--space-6)' }}>
                <label htmlFor="join-code" className="form-label">
                  {STRINGS.classes.joinCodeLabel} (6 characters)
                </label>
                <input
                  id="join-code"
                  type="text"
                  className="form-input"
                  maxLength={6}
                  style={{ textTransform: 'uppercase', letterSpacing: '0.15em', fontSize: '18px', textAlign: 'center' }}
                  value={joinCode}
                  onChange={(e) => setJoinCode(e.target.value)}
                  placeholder="e.g. CS101A"
                  disabled={joinLoading}
                  autoFocus
                />
                <FieldError message={joinError} />
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowJoinModal(false)}
                  disabled={joinLoading}
                >
                  {STRINGS.common.cancel}
                </button>
                <button type="submit" className="btn btn-primary" disabled={joinLoading}>
                  {joinLoading ? <Loading label={STRINGS.common.processing} /> : STRINGS.classes.joinClassBtn}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
}
