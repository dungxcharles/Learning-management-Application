import { useState, useEffect, useRef } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import '../styles/classNames.css'
import { classService } from '../services/classService.js'
import { authService } from '../services/authService.js'
import {
  CLASS_ERROR_ACTIONS,
  CLASS_VIEWS,
  applyClassVisibilityChange,
  createInitialVisibilityState,
  formatDescriptionPreview,
  getSessionScopeKey,
  getVisibleClasses,
  mapClassActionError,
  partitionClasses,
  resolveJoinClassOutcome,
  shouldAcceptVisibilityResponse,
  validateClassName,
} from '../services/classVisibility.js'
import EmptyState from '../components/EmptyState.jsx'
import Loading from '../components/Loading.jsx'
import FieldError from '../components/FieldError.jsx'
import Modal from '../components/Modal.jsx'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import { useScreenGuard } from '../hooks/useScreenGuard.js'
import { copyText } from '../utils/clipboard.js'
import { formatDateTimeGmt7Label } from '../utils/dateTime.js'
import { isResponseLost } from '../utils/networkError.js'

function getClassInitials(name) {
  if (!name) return 'CL'
  const parts = name.trim().split(/\s+/)
  if (parts.length >= 2) {
    return (parts[0][0] + parts[1][0]).toUpperCase()
  }
  return name.slice(0, 2).toUpperCase()
}

/**
 * ClassListPage — ui-spec §6.7, FE-VIS-02.01, PB-04 (G08 per-user hidden classes & description layout)
 */
export default function ClassListPage() {
  useDocumentTitle('Classes')
  const navigate = useNavigate()
  const { showToast } = useToast()
  const currentUser = authService.getCurrentUser()
  const isTeacher = currentUser?.role === 'TEACHER'
  const scopeKey = getSessionScopeKey(currentUser)

  const [classes, setClasses] = useState([])
  const [view, setView] = useState(CLASS_VIEWS.ACTIVE)
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')
  const [pendingIds, setPendingIds] = useState({})

  const scopeKeyRef = useRef(scopeKey)
  const requestSeqRef = useRef(0)
  const abortRef = useRef(null)
  const watchScreen = useScreenGuard(scopeKey)

  // Modals
  const [showCreateModal, setShowCreateModal] = useState(false)
  const [showJoinModal, setShowJoinModal] = useState(false)

  // Create form
  const [className, setClassName] = useState('')
  const [classDesc, setClassDesc] = useState('')
  const [createLoading, setCreateLoading] = useState(false)
  const [createError, setCreateError] = useState('')
  // CL-01.04: joinCode returned after creating a class (201) — displayed inside modal
  const [createdCode, setCreatedCode] = useState('')

  // Join form
  const [joinCode, setJoinCode] = useState('')
  const [joinLoading, setJoinLoading] = useState(false)
  const [joinError, setJoinError] = useState('')

  const loadClasses = async (expectedScope = scopeKeyRef.current, { silent = false } = {}) => {
    if (!expectedScope) {
      setClasses([])
      setLoading(false)
      return
    }
    abortRef.current?.abort()
    const controller = new AbortController()
    abortRef.current = controller
    const seq = ++requestSeqRef.current

    try {
      setLoading(true)
      setLoadError('')
      const data = await classService.getClasses({
        includeHidden: true,
        signal: controller.signal,
      })
      if (!shouldAcceptVisibilityResponse(scopeKeyRef.current, expectedScope, seq, requestSeqRef.current)) {
        return
      }
      setClasses(data)
    } catch (err) {
      if (controller.signal.aborted || err?.code === 'ERR_CANCELED' || err?.name === 'CanceledError' || err?.name === 'AbortError') {
        return
      }
      if (!shouldAcceptVisibilityResponse(scopeKeyRef.current, expectedScope, seq, requestSeqRef.current)) {
        return
      }
      const message = mapClassActionError(err, CLASS_ERROR_ACTIONS.LOAD_CLASSES)
      setLoadError(message)
      if (!silent) showToast({ type: 'error', message })
    } finally {
      if (shouldAcceptVisibilityResponse(scopeKeyRef.current, expectedScope, seq, requestSeqRef.current)) {
        setLoading(false)
      }
    }
  }

  // Reset all visibility state on mount and whenever the signed-in account changes (no cross-account leak).
  useEffect(() => {
    scopeKeyRef.current = scopeKey
    const clean = createInitialVisibilityState(currentUser)
    setClasses(clean.classes)
    setView(clean.view)
    setPendingIds({})
    setLoadError('')
    loadClasses(scopeKey)

    return () => {
      abortRef.current?.abort()
    }
  }, [scopeKey])

  const handleToggleVisibility = async (cls) => {
    const idKey = String(cls.id)
    if (pendingIds[idKey]) return

    const reqScope = scopeKeyRef.current
    const targetHidden = !cls.hidden
    setPendingIds((prev) => ({ ...prev, [idKey]: true }))

    try {
      if (targetHidden) {
        await classService.hideClass(cls.id)
      } else {
        await classService.unhideClass(cls.id)
      }
      if (scopeKeyRef.current !== reqScope) return
      setClasses((prev) => applyClassVisibilityChange(prev, cls.id, targetHidden))
      showToast({
        type: 'success',
        message: targetHidden ? STRINGS.classes.hideSuccess : STRINGS.classes.unhideSuccess,
      })
    } catch (err) {
      if (scopeKeyRef.current !== reqScope) return
      showToast({
        type: 'error',
        message: mapClassActionError(
          err,
          targetHidden ? CLASS_ERROR_ACTIONS.HIDE_CLASS : CLASS_ERROR_ACTIONS.UNHIDE_CLASS,
        ),
      })
    } finally {
      if (scopeKeyRef.current === reqScope) {
        setPendingIds((prev) => {
          const next = { ...prev }
          delete next[idKey]
          return next
        })
      }
    }
  }

  const handleCreateSubmit = async (e) => {
    e.preventDefault()
    const nameError = validateClassName(className)
    setCreateError(nameError)
    if (nameError) return

    const isHere = watchScreen()
    setCreateLoading(true)
    try {
      const created = await classService.createClass({ name: className, description: classDesc })
      if (!isHere()) {
        showToast({ type: 'success', message: STRINGS.classes.createSuccess })
        return
      }
      setCreatedCode(created.code || '')
      setView(CLASS_VIEWS.ACTIVE)
      loadClasses(scopeKeyRef.current)
    } catch (err) {
      const unconfirmed = isResponseLost(err)
      const message = unconfirmed
        ? STRINGS.classes.createUnconfirmed
        : mapClassActionError(err, CLASS_ERROR_ACTIONS.CREATE_CLASS)
      if (!isHere()) {
        showToast({ type: 'error', message })
        return
      }
      setCreateError(message)
      if (unconfirmed) {
        // PM-04: the class may exist, so show the current list behind the form. Never send the form again here.
        setView(CLASS_VIEWS.ACTIVE)
        loadClasses(scopeKeyRef.current, { silent: true })
      }
    } finally {
      if (isHere()) setCreateLoading(false)
    }
  }

  const closeCreateModal = () => {
    setShowCreateModal(false)
    setCreatedCode('')
    setClassName('')
    setClassDesc('')
    setCreateError('')
  }

  const copyCreatedCode = async () => {
    if (!createdCode) return
    const copied = await copyText(createdCode)
    showToast(copied
      ? { type: 'success', message: STRINGS.classes.codeCopied }
      : { type: 'error', message: STRINGS.classes.codeCopyFailed })
  }

  const handleJoinSubmit = async (e) => {
    e.preventDefault()
    setJoinError('')

    if (!joinCode.trim()) {
      setJoinError('Please enter a join code.')
      return
    }

    const isHere = watchScreen()
    setJoinLoading(true)
    try {
      const joined = await classService.joinClass(joinCode.trim().toUpperCase())
      const outcome = resolveJoinClassOutcome(classes, joined)
      if (isHere()) {
        setShowJoinModal(false)
        setJoinCode('')
      }
      if (outcome.alreadyJoined && outcome.navigateTo) {
        showToast({
          type: 'info',
          message: outcome.wasHidden
            ? STRINGS.classes.alreadyJoinedHidden
            : STRINGS.classes.alreadyJoined,
        })
        if (isHere()) navigate(outcome.navigateTo)
        return
      }
      showToast({ type: 'success', message: STRINGS.classes.joinSuccess })
      if (!isHere()) return
      setView(CLASS_VIEWS.ACTIVE)
      loadClasses(scopeKeyRef.current)
    } catch (err) {
      const message = mapClassActionError(err, CLASS_ERROR_ACTIONS.JOIN_CLASS)
      if (isHere()) setJoinError(message)
      else showToast({ type: 'error', message })
    } finally {
      if (isHere()) setJoinLoading(false)
    }
  }

  const { activeCount, hiddenCount, totalCount } = partitionClasses(classes)
  const visibleClasses = getVisibleClasses(classes, view)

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

      <div className="class-visibility-bar">
        <div className="class-visibility-tabs" role="group" aria-label="Class visibility filter">
          <button
            type="button"
            className={`class-visibility-tab ${view === CLASS_VIEWS.ACTIVE ? 'is-active' : ''}`}
            aria-pressed={view === CLASS_VIEWS.ACTIVE}
            onClick={() => setView(CLASS_VIEWS.ACTIVE)}
          >
            <span>{STRINGS.classes.activeClassesTab}</span>
            <span className="class-visibility-count">{activeCount}</span>
          </button>
          <button
            type="button"
            className={`class-visibility-tab ${view === CLASS_VIEWS.HIDDEN ? 'is-active' : ''}`}
            aria-pressed={view === CLASS_VIEWS.HIDDEN}
            onClick={() => setView(CLASS_VIEWS.HIDDEN)}
          >
            <span>{STRINGS.classes.hiddenClassesTab}</span>
            <span className="class-visibility-count">{hiddenCount}</span>
          </button>
        </div>
      </div>

      {loadError && !loading && (
        <div className="class-error-banner" role="alert">
          <p className="class-error-banner-text">{loadError}</p>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => loadClasses(scopeKeyRef.current)}
          >
            {STRINGS.classes.retryBtn}
          </button>
        </div>
      )}

      {loading ? (
        <div style={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} size={24} />
        </div>
      ) : loadError && totalCount === 0 ? null : visibleClasses.length === 0 ? (
        view === CLASS_VIEWS.HIDDEN ? (
          <EmptyState
            variant="hero"
            message={STRINGS.classes.emptyHidden}
            slot="empty-classes"
            action={
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setView(CLASS_VIEWS.ACTIVE)}
              >
                {STRINGS.classes.backToActiveBtn}
              </button>
            }
          />
        ) : hiddenCount > 0 ? (
          <EmptyState
            variant="hero"
            message={STRINGS.classes.emptyActiveAllHidden}
            slot="empty-classes"
            action={
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setView(CLASS_VIEWS.HIDDEN)}
              >
                {STRINGS.classes.viewHiddenClassesBtn}
              </button>
            }
          />
        ) : (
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
        )
      ) : (
        <div className="list-rows-container">
          {visibleClasses.map((c) => {
            const subText = isTeacher
              ? (c.createdAt ? `Created ${formatDateTimeGmt7Label(c.createdAt)}` : '')
              : (c.joinedAt ? `Joined ${formatDateTimeGmt7Label(c.joinedAt)}` : (c.teacherName ? `Teacher: ${c.teacherName}` : ''))
            const descriptionPreview = formatDescriptionPreview(c.description)
            const isPending = Boolean(pendingIds[String(c.id)])
            const toggleLabel = c.hidden
              ? (isPending ? STRINGS.classes.unhidingClass : STRINGS.classes.unhideClassBtn)
              : (isPending ? STRINGS.classes.hidingClass : STRINGS.classes.hideClassBtn)

            return (
              <div
                key={c.id}
                className={`list-row-card class-list-card ${c.hidden ? 'is-hidden-card' : ''}`}
                data-class-id={c.id}
                data-hidden={c.hidden ? 'true' : 'false'}
              >
                <Link
                  to={`/classes/${c.id}/stream`}
                  className="class-card-main-link"
                >
                  <div className="list-row-avatar">
                    {getClassInitials(c.name)}
                  </div>
                  <div className="list-row-info">
                    <div className="class-card-title-row">
                      <div className="list-row-title">{c.name}</div>
                      {c.hidden && (
                        <span className="class-hidden-pill">{STRINGS.classes.hiddenBadge}</span>
                      )}
                    </div>
                    {descriptionPreview && (
                      <p className="class-card-description" title={descriptionPreview}>
                        {descriptionPreview}
                      </p>
                    )}
                    {subText && (
                      <div className="list-row-subtitle">
                        {subText}
                      </div>
                    )}
                  </div>
                </Link>

                <div className="list-row-right class-card-actions">
                  {isTeacher && c.code && (
                    <span className="class-code-badge">
                      Code: {c.code}
                    </span>
                  )}
                  <button
                    type="button"
                    className="btn btn-secondary class-visibility-btn"
                    disabled={isPending}
                    aria-label={`${c.hidden ? STRINGS.classes.unhideClassBtn : STRINGS.classes.hideClassBtn} class ${c.name}`}
                    onClick={() => handleToggleVisibility(c)}
                  >
                    {toggleLabel}
                  </button>
                  <Link
                    to={`/classes/${c.id}/stream`}
                    className="class-enter-link"
                  >
                    Enter
                  </Link>
                </div>
              </div>
            )
          })}
        </div>
      )}

      {/* Modal Create Class */}
      {showCreateModal && (
        <Modal labelledBy="create-class-title" busy={createLoading} onClose={closeCreateModal}>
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
                onClick={closeCreateModal}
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
        </Modal>
      )}

      {/* Modal Join Class */}
      {showJoinModal && (
        <Modal labelledBy="join-class-title" busy={joinLoading} onClose={() => setShowJoinModal(false)}>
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
        </Modal>
      )}
    </PagePanel>
  )
}
