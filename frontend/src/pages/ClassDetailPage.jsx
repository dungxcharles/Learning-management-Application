import { useState, useEffect, useRef } from 'react'
import { useParams, useNavigate, useLocation, Routes, Route, Navigate } from 'react-router-dom'
import '../styles/classNames.css'
import { classService } from '../services/classService.js'
import { CLASS_ERROR_ACTIONS, mapClassActionError, validateClassName } from '../services/classVisibility.js'
import AssetImage from '../components/AssetImage.jsx'
import Loading from '../components/Loading.jsx'
import ConfirmModal from '../components/ConfirmModal.jsx'
import FieldError from '../components/FieldError.jsx'
import Modal from '../components/Modal.jsx'
import ErrorBoundary from '../components/ErrorBoundary.jsx'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import Breadcrumb from '../components/Breadcrumb.jsx'
import { buildClassBreadcrumbTrail } from '../components/breadcrumbTrail.js'
import TabStrip from '../components/TabStrip.jsx'
import StreamTab from '../components/class/StreamTab.jsx'
import DocumentsTab from '../components/class/DocumentsTab.jsx'
import QuizzesTab from '../components/class/QuizzesTab.jsx'
import AssignmentsTab from '../components/class/AssignmentsTab.jsx'
import MembersTab from '../components/class/MembersTab.jsx'
import ProgressTab from '../components/class/ProgressTab.jsx'
import { createRequestGuard } from '../components/class/quizResultAdapter.js'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import { useScreenGuard } from '../hooks/useScreenGuard.js'
import { copyText } from '../utils/clipboard.js'

/**
 * ClassDetailPage — ui-spec §6.7, FE-VIS-02.02 (mockup 01/02 shell)
 */
export default function ClassDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const location = useLocation()
  const { showToast } = useToast()

  const [cls, setCls] = useState(null)
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')

  // Edit class modal
  const [showEditModal, setShowEditModal] = useState(false)
  const [editName, setEditName] = useState('')
  const [editDesc, setEditDesc] = useState('')
  const [editLoading, setEditLoading] = useState(false)
  const [editError, setEditError] = useState('')

  // Delete modal (Teacher)
  const [showDeleteModal, setShowDeleteModal] = useState(false)
  const [deleteLoading, setDeleteLoading] = useState(false)

  // Leave modal (Student)
  const [showLeaveModal, setShowLeaveModal] = useState(false)
  const [leaveLoading, setLeaveLoading] = useState(false)

  useDocumentTitle(cls?.name || 'Class Details')

  const loadGuard = useRef(createRequestGuard())
  const watchScreen = useScreenGuard(id)

  const loadClass = async () => {
    const requestId = loadGuard.current.next()
    try {
      setLoading(true)
      setLoadError('')
      const data = await classService.getClassById(id)
      if (!loadGuard.current.isCurrent(requestId)) return
      setCls(data)
    } catch (err) {
      if (!loadGuard.current.isCurrent(requestId)) return
      if (err.status === 403) {
        navigate('/403', { replace: true })
      } else if (err.status === 404) {
        navigate('/404', { replace: true })
      } else {
        setCls(null)
        setLoadError(mapClassActionError(err, CLASS_ERROR_ACTIONS.LOAD_CLASS))
      }
    } finally {
      if (loadGuard.current.isCurrent(requestId)) setLoading(false)
    }
  }

  useEffect(() => {
    // React Router keeps this page mounted between classes: no dialog of the previous class may stay open.
    setShowEditModal(false)
    setEditLoading(false)
    setShowDeleteModal(false)
    setDeleteLoading(false)
    setShowLeaveModal(false)
    setLeaveLoading(false)
    loadClass()
    return () => loadGuard.current.invalidate()
  }, [id])

  const handleCopyCode = async () => {
    if (!cls?.code) return
    const copied = await copyText(cls.code)
    showToast(copied
      ? { type: 'success', message: STRINGS.classes.codeCopied }
      : { type: 'error', message: STRINGS.classes.codeCopyFailed })
  }

  const openEditModal = () => {
    setEditName(cls.name)
    setEditDesc(cls.description ?? '')
    setEditError('')
    setShowEditModal(true)
  }

  const handleEditSubmit = async (e) => {
    e.preventDefault()
    const nameError = validateClassName(editName)
    if (nameError) {
      setEditError(nameError)
      return
    }

    const isHere = watchScreen()
    setEditError('')
    setEditLoading(true)
    try {
      const updated = await classService.updateClass(id, {
        name: editName,
        description: editDesc,
      })
      setCls((current) => (current?.id === updated.id ? updated : current))
      if (isHere()) setShowEditModal(false)
      showToast({ type: 'success', message: 'Class updated successfully.' })
    } catch (err) {
      const message = mapClassActionError(err, CLASS_ERROR_ACTIONS.UPDATE_CLASS)
      if (isHere()) setEditError(message)
      else showToast({ type: 'error', message })
    } finally {
      if (isHere()) setEditLoading(false)
    }
  }

  const handleDeleteClass = async () => {
    const isHere = watchScreen()
    setDeleteLoading(true)
    try {
      await classService.deleteClass(id)
      showToast({ type: 'success', message: 'Class deleted successfully.' })
      if (!isHere()) return
      setShowDeleteModal(false)
      navigate('/classes')
    } catch (err) {
      showToast({
        type: 'error',
        message: mapClassActionError(err, CLASS_ERROR_ACTIONS.DELETE_CLASS),
      })
      if (isHere()) setShowDeleteModal(false)
    } finally {
      if (isHere()) setDeleteLoading(false)
    }
  }

  const handleLeaveClass = async () => {
    const isHere = watchScreen()
    setLeaveLoading(true)
    try {
      await classService.leaveClass(id)
      showToast({ type: 'success', message: STRINGS.classes.leaveSuccess })
      if (!isHere()) return
      setShowLeaveModal(false)
      navigate('/classes')
    } catch (err) {
      showToast({
        type: 'error',
        message: mapClassActionError(err, CLASS_ERROR_ACTIONS.LEAVE_CLASS),
      })
      if (isHere()) setShowLeaveModal(false)
    } finally {
      if (isHere()) setLeaveLoading(false)
    }
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '80px 0' }}>
        <Loading label={STRINGS.common.loading} size={24} />
      </div>
    )
  }

  if (loadError) {
    return (
      <PagePanel>
        <Breadcrumb items={buildClassBreadcrumbTrail({ classId: id })} />
        <PageHeader title={STRINGS.classes.loadErrorTitle} />
        <div className="class-error-banner" role="alert">
          <p className="class-error-banner-text class-error-banner-text--with-image">
            <AssetImage slot="ui-warning" alt="" width={16} height={16} />
            {loadError}
          </p>
          <button type="button" className="btn btn-secondary" onClick={loadClass}>
            {STRINGS.classes.retryBtn}
          </button>
        </div>
      </PagePanel>
    )
  }

  if (!cls) return null

  const isTeacher = cls.isTeacher
  // Derive active tab from URL path segment: /classes/:id/:tab
  const pathParts = location.pathname.split('/')
  const activeTab = pathParts[3] || 'stream'

  const tabs = [
    { id: 'stream', label: STRINGS.classes?.tabs?.stream || 'Stream', iconSlot: 'nav-stream' },
    { id: 'documents', label: 'Documents', iconSlot: 'nav-documents' },
    { id: 'quizzes', label: 'Quizzes', iconSlot: 'nav-quizzes' },
    { id: 'assignments', label: 'Assignments', iconSlot: 'nav-assignments' },
  ]

  if (isTeacher) {
    tabs.push({ id: 'members', label: 'Members', iconSlot: 'nav-members' })
    tabs.push({ id: 'progress', label: 'Progress', iconSlot: 'nav-progress' })
  }

  const handleTabChange = (tabId) => {
    if (tabId === activeTab) return
    navigate(`/classes/${id}/${tabId}`)
  }

  return (
    <PagePanel>
      <Breadcrumb
        items={buildClassBreadcrumbTrail({
          classId: id,
          className: cls.name,
          activeTab,
        })}
      />
      <PageHeader
        className="class-detail-header"
        title={cls.name}
        actions={
          isTeacher ? (
            <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)', flexWrap: 'wrap' }}>
              {cls.code && (
                <div
                  style={{
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: 'var(--space-2)',
                    backgroundColor: 'var(--color-surface-subtle)',
                    border: '1px solid var(--color-border)',
                    borderRadius: 'var(--radius-md)',
                    padding: '4px 10px',
                    fontSize: '13px',
                    marginRight: 'var(--space-1)',
                  }}
                >
                  <span style={{ color: 'var(--color-text-muted)' }}>Join Code:</span>
                  <strong style={{ fontFamily: 'var(--font-mono)', color: 'var(--color-text)' }}>{cls.code}</strong>
                  <button
                    type="button"
                    onClick={handleCopyCode}
                    title={STRINGS.classes.copyCode}
                    style={{
                      background: 'none',
                      border: 'none',
                      cursor: 'pointer',
                      padding: '2px',
                      display: 'inline-flex',
                      color: 'var(--color-accent)',
                    }}
                  >
                    <AssetImage slot="ui-copy" alt={STRINGS.classes.copyCode} width={14} height={14} />
                  </button>
                </div>
              )}
              <button
                type="button"
                className="btn btn-secondary"
                onClick={openEditModal}
                style={{ fontSize: '13px', padding: '6px 12px' }}
              >
                <AssetImage slot="ui-edit" alt="" width={14} height={14} />
                {STRINGS.classes.editClassBtn}
              </button>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShowDeleteModal(true)}
                style={{ fontSize: '13px', padding: '6px 12px', color: 'var(--color-danger)' }}
              >
                <AssetImage slot="ui-trash" alt="" width={14} height={14} />
                {STRINGS.classes.deleteClassBtn}
              </button>
            </div>
          ) : (
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setShowLeaveModal(true)}
              style={{ fontSize: '13px', padding: '6px 12px', color: 'var(--color-danger)' }}
            >
              {STRINGS.classes.leaveClassBtn}
            </button>
          )
        }
      />

      {/* Tab Navigation */}
      <TabStrip tabs={tabs} activeTab={activeTab} onChange={handleTabChange} />

      {/* Tab Content Routes */}
      <div>
        <ErrorBoundary key={activeTab}>
          <Routes>
            <Route path="" element={<Navigate to="stream" replace />} />
            <Route path="stream" element={<StreamTab classId={id} />} />
            <Route path="documents" element={<DocumentsTab classId={id} isTeacher={isTeacher} />} />
            <Route path="quizzes/*" element={<QuizzesTab classId={id} isTeacher={isTeacher} />} />
            <Route path="assignments/*" element={<AssignmentsTab classId={id} isTeacher={isTeacher} />} />
            {isTeacher && <Route path="members" element={<MembersTab classId={id} />} />}
            {isTeacher && <Route path="progress" element={<ProgressTab classId={id} />} />}
            <Route path="*" element={<Navigate to="stream" replace />} />
          </Routes>
        </ErrorBoundary>
      </div>

      {/* Edit Class Modal */}
      {showEditModal && (
        <Modal labelledBy="edit-class-title" busy={editLoading} onClose={() => setShowEditModal(false)}>
          <h3 id="edit-class-title" className="modal-title">
            {STRINGS.classes.editClassBtn}
          </h3>
          <form onSubmit={handleEditSubmit}>
            <div className="form-group">
              <label htmlFor="edit-name" className="form-label">
                {STRINGS.classes.classNameLabel} *
              </label>
              <input
                id="edit-name"
                type="text"
                className="form-input"
                value={editName}
                onChange={(e) => setEditName(e.target.value)}
                disabled={editLoading}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="edit-desc" className="form-label">
                {STRINGS.classes.descriptionLabel}
              </label>
              <textarea
                id="edit-desc"
                className="form-input"
                style={{ minHeight: '80px', resize: 'vertical' }}
                value={editDesc}
                onChange={(e) => setEditDesc(e.target.value)}
                disabled={editLoading}
              />
            </div>

            {editError && <FieldError message={editError} />}

            <div className="modal-actions">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShowEditModal(false)}
                disabled={editLoading}
              >
                {STRINGS.common.cancel}
              </button>
              <button
                type="submit"
                className="btn btn-primary"
                disabled={editLoading}
              >
                {editLoading ? <Loading size={16} label={STRINGS.common.saving} /> : STRINGS.common.save}
              </button>
            </div>
          </form>
        </Modal>
      )}

      {/* Delete Class Confirmation (Teacher) */}
      <ConfirmModal
        open={showDeleteModal}
        title={STRINGS.classes.deleteClassConfirmTitle}
        message={STRINGS.classes.deleteClassConfirmMsg}
        confirmLabel={STRINGS.common.delete}
        cancelLabel={STRINGS.common.cancel}
        danger
        loading={deleteLoading}
        onConfirm={handleDeleteClass}
        onCancel={() => setShowDeleteModal(false)}
      />

      {/* Leave Class Confirmation (Student) */}
      <ConfirmModal
        open={showLeaveModal}
        title={STRINGS.classes.leaveClassConfirmTitle}
        message={STRINGS.classes.leaveClassConfirmMsg}
        confirmLabel="Leave"
        cancelLabel={STRINGS.common.cancel}
        danger
        loading={leaveLoading}
        onConfirm={handleLeaveClass}
        onCancel={() => setShowLeaveModal(false)}
      />
    </PagePanel>
  )
}
