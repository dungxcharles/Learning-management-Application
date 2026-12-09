import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import '../styles/classNames.css'
import { classService } from '../services/classService.js'
import { authService } from '../services/authService.js'
import EmptyState from '../components/EmptyState.jsx'
import Loading from '../components/Loading.jsx'
import FieldError from '../components/FieldError.jsx'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

function getClassInitials(name) {
  if (!name) return 'CL'
  const parts = name.trim().split(/\s+/)
  if (parts.length >= 2) {
    return (parts[0][0] + parts[1][0]).toUpperCase()
  }
  return name.slice(0, 2).toUpperCase()
}

/**
 * ClassListPage — ui-spec §6.7, FE-VIS-02.01 (mockup 01-class-list.png)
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
  // CL-01.04: joinCode trả về sau khi tạo lớp thành công (201) — hiện ngay trong modal
  const [createdCode, setCreatedCode] = useState('')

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
      const created = await classService.createClass({ name: className, description: classDesc })
      setCreatedCode(created.code || '')
      loadClasses()
    } catch (err) {
      // 400 từ backend có fieldErrors.name
      setCreateError(err.fieldErrors?.name || err.message || 'Failed to create class.')
    } finally {
      setCreateLoading(false)
    }
  }

  const closeCreateModal = () => {
    setShowCreateModal(false)
    setCreatedCode('')
    setClassName('')
    setClassDesc('')
    setCreateError('')
  }

  const copyCreatedCode = () => {
    if (!createdCode) return
    navigator.clipboard.writeText(createdCode)
    showToast({ type: 'success', message: STRINGS.classes.codeCopied })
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
      // 400 fieldErrors.joinCode / 404 NOT_FOUND / 403 FORBIDDEN — hiện message từ backend
      setJoinError(err.fieldErrors?.joinCode || err.message || 'Failed to join class.')
    } finally {
      setJoinLoading(false)
    }
  }

  return (
    <PagePanel>
      <PageHeader
        title={STRINGS.classes.title}
        actions={
          isTeacher ? (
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
          )
        }
      />

      {loading ? (
        <div style={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} size={24} />
        </div>
      ) : classes.length === 0 ? (
        <EmptyState
          variant="hero"
          message={isTeacher ? STRINGS.classes.emptyTeacher : STRINGS.classes.emptyStudent}
          slot="empty-classes"
          action={
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => (isTeacher ? setShowCreateModal(true) : setShowJoinModal(true))}
            >
              {isTeacher ? STRINGS.classes.createClassBtn : STRINGS.classes.joinClassBtn}
            </button>
          }
        />
      ) : (
        <div className="list-rows-container">
          {classes.map((c) => {
            // API list không trả memberCount; teacher xem ngày tạo, student xem tên teacher
            const subText = isTeacher
              ? (c.createdAt ? `Created ${new Date(c.createdAt).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })}` : '')
              : (c.teacherName ? `Teacher: ${c.teacherName}` : '')

            return (
              <Link
                key={c.id}
                to={`/classes/${c.id}/stream`}
                className="list-row-card class-list-card"
              >
                <div className="list-row-left">
                  <div className="list-row-avatar">
                    {getClassInitials(c.name)}
                  </div>
                  <div className="list-row-info">
                    <div className="list-row-title">{c.name}</div>
                    {subText && (
                      <div className="list-row-subtitle">
                        {subText}
                      </div>
                    )}
                  </div>
                </div>

                <div className="list-row-right">
                  {isTeacher && c.code && (
                    <span
                      style={{
                        fontSize: '12px',
                        fontFamily: 'var(--font-mono)',
                        backgroundColor: 'var(--color-surface)',
                        border: '1px solid var(--color-border)',
                        padding: '4px 8px',
                        borderRadius: 'var(--radius-sm)',
                        color: 'var(--color-text-muted)',
                      }}
                    >
                      Code: {c.code}
                    </span>
                  )}
                  <span
                    style={{
                      fontSize: '13px',
                      fontWeight: 600,
                      color: 'var(--color-accent)',
                    }}
                  >
                    Enter
                  </span>
                </div>
              </Link>
            )
          })}
        </div>
      )}

      {/* Modal Create Class */}
      {showCreateModal && (
        <div className="modal-backdrop" onClick={closeCreateModal}>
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
            {createdCode ? (
              <div>
                <p style={{ fontSize: '14px', color: 'var(--color-text-muted)', margin: '0 0 var(--space-3)' }}>
                  {STRINGS.classes.createdWithCode}
                </p>
                <div
                  style={{
                    fontFamily: 'var(--font-mono)',
                    fontSize: '28px',
                    fontWeight: 700,
                    letterSpacing: '0.2em',
                    textAlign: 'center',
                    padding: 'var(--space-4)',
                    backgroundColor: 'var(--color-surface)',
                    border: '1px dashed var(--color-border)',
                    borderRadius: 'var(--radius-md)',
                    marginBottom: 'var(--space-4)',
                  }}
                >
                  {createdCode}
                </div>
                <div className="modal-actions">
                  <button type="button" className="btn btn-secondary" onClick={copyCreatedCode}>
                    {STRINGS.classes.copyCode}
                  </button>
                  <button type="button" className="btn btn-primary" onClick={closeCreateModal}>
                    {STRINGS.common.close}
                  </button>
                </div>
              </div>
            ) : (
            <form onSubmit={handleCreateSubmit}>
              <div className="form-group">
                <label htmlFor="create-className" className="form-label">
                  {STRINGS.classes.classNameLabel} *
                </label>
                <input
                  id="create-className"
                  type="text"
                  className={`form-input ${createError ? 'input-error' : ''}`}
                  value={className}
                  onChange={(e) => setClassName(e.target.value)}
                  placeholder="e.g. Advanced Web Development"
                  disabled={createLoading}
                  autoFocus
                />
                {createError && <FieldError message={createError} />}
              </div>

              <div className="form-group">
                <label htmlFor="create-classDesc" className="form-label">
                  {STRINGS.classes.descriptionLabel}
                </label>
                <textarea
                  id="create-classDesc"
                  className="form-input"
                  style={{ minHeight: '80px', resize: 'vertical' }}
                  value={classDesc}
                  onChange={(e) => setClassDesc(e.target.value)}
                  placeholder="Brief overview of course topics..."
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
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={createLoading}
                >
                  {createLoading ? (
                    <Loading size={16} label={STRINGS.common.saving} />
                  ) : (
                    STRINGS.classes.createClassBtn
                  )}
                </button>
              </div>
            </form>
            )}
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
              <div className="form-group">
                <label htmlFor="join-code" className="form-label">
                  {STRINGS.classes.joinCodeLabel} *
                </label>
                <input
                  id="join-code"
                  type="text"
                  maxLength={6}
                  className={`form-input ${joinError ? 'input-error' : ''}`}
                  style={{ textTransform: 'uppercase', letterSpacing: '0.15em', fontWeight: 700 }}
                  value={joinCode}
                  onChange={(e) => setJoinCode(e.target.value.toUpperCase())}
                  placeholder="6-character code (e.g. CS101A)"
                  disabled={joinLoading}
                  autoFocus
                />
                {joinError && <FieldError message={joinError} />}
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
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={joinLoading}
                >
                  {joinLoading ? (
                    <Loading size={16} label="Joining..." />
                  ) : (
                    STRINGS.classes.joinClassBtn
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </PagePanel>
  )
}
