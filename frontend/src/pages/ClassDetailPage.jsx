import { useState, useEffect } from 'react'
import { useParams, useNavigate, useLocation, Link, Routes, Route, Navigate } from 'react-router-dom'
import { classService } from '../services/classService.js'
import { authService } from '../services/authService.js'
import AssetImage from '../components/AssetImage.jsx'
import Loading from '../components/Loading.jsx'
import ConfirmModal from '../components/ConfirmModal.jsx'
import DocumentsTab from '../components/class/DocumentsTab.jsx'
import QuizzesTab from '../components/class/QuizzesTab.jsx'
import AssignmentsTab from '../components/class/AssignmentsTab.jsx'
import MembersTab from '../components/class/MembersTab.jsx'
import ProgressTab from '../components/class/ProgressTab.jsx'
import { STRINGS } from '../constants/strings.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * ClassDetailPage — ui-spec §5, §6.2, FE-CLS-01
 */
export default function ClassDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const location = useLocation()
  const { showToast } = useToast()
  const currentUser = authService.getCurrentUser()

  const [cls, setCls] = useState(null)
  const [loading, setLoading] = useState(true)

  // Edit class modal
  const [showEditModal, setShowEditModal] = useState(false)
  const [editName, setEditName] = useState('')
  const [editDesc, setEditDesc] = useState('')
  const [editLoading, setEditLoading] = useState(false)

  // Delete modal (Teacher)
  const [showDeleteModal, setShowDeleteModal] = useState(false)
  const [deleteLoading, setDeleteLoading] = useState(false)

  // Leave modal (Student)
  const [showLeaveModal, setShowLeaveModal] = useState(false)
  const [leaveLoading, setLeaveLoading] = useState(false)

  useDocumentTitle(cls?.name || 'Class Details')

  const loadClass = async () => {
    try {
      setLoading(true)
      const data = await classService.getClassById(id)
      setCls(data)
      setEditName(data.name)
      setEditDesc(data.description || '')
    } catch (err) {
      if (err.status === 403) {
        navigate('/403', { replace: true })
      } else if (err.status === 404) {
        navigate('/404', { replace: true })
      } else {
        showToast({ type: 'error', message: err.message || 'Failed to load class.' })
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadClass()
  }, [id])

  const handleCopyCode = () => {
    if (!cls?.code) return
    navigator.clipboard.writeText(cls.code)
    showToast({ type: 'success', message: STRINGS.classes.codeCopied })
  }

  const handleEditSubmit = async (e) => {
    e.preventDefault()
    if (!editName.trim()) return

    setEditLoading(true)
    try {
      const updated = await classService.updateClass(id, {
        name: editName,
        description: editDesc,
      })
      setCls(updated)
      setShowEditModal(false)
      showToast({ type: 'success', message: 'Class updated successfully.' })
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Failed to update class.' })
    } finally {
      setEditLoading(false)
    }
  }

  const handleDeleteClass = async () => {
    setDeleteLoading(true)
    try {
      await classService.deleteClass(id)
      showToast({ type: 'success', message: 'Class deleted successfully.' })
      navigate('/classes', { replace: true })
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Cannot delete class.' })
      setShowDeleteModal(false)
      loadClass()
    } finally {
      setDeleteLoading(false)
    }
  }

  const handleLeaveClass = async () => {
    setLeaveLoading(true)
    try {
      await classService.leaveClass(id)
      showToast({ type: 'success', message: 'You have left the class.' })
      navigate('/classes', { replace: true })
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Cannot leave class.' })
      setShowLeaveModal(false)
      loadClass()
    } finally {
      setLeaveLoading(false)
    }
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '80px 0' }}>
        <Loading label={STRINGS.common.loading} size={24} />
      </div>
    )
  }

  if (!cls) return null

  const isTeacher = cls.isTeacher
  const activeTab = location.pathname.split('/').pop() || 'documents'

  return (
    <div>
      {/* Class Banner / Header */}
      <div
        className="content-card"
        style={{
          marginBottom: 'var(--space-6)',
          display: 'flex',
          alignItems: 'flex-start',
          justifyContent: 'space-between',
        }}
      >
        <div style={{ maxWidth: '700px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)', marginBottom: 'var(--space-2)' }}>
            <h1 style={{ fontSize: '24px', fontWeight: 800, margin: 0, color: 'var(--color-text)' }}>
              {cls.name}
            </h1>
            {isTeacher && (
              <span
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: '6px',
                  backgroundColor: 'var(--color-surface)',
                  padding: '4px 10px',
                  borderRadius: 'var(--radius-sm)',
                  fontSize: '13px',
                  fontFamily: 'var(--font-mono)',
                  border: '1px solid var(--color-border)',
                }}
              >
                <span>Code: <strong>{cls.code}</strong></span>
                <button
                  type="button"
                  onClick={handleCopyCode}
                  title={STRINGS.classes.copyCode}
                  style={{
                    background: 'none',
                    border: 'none',
                    cursor: 'pointer',
                    padding: 0,
                    display: 'inline-flex',
                  }}
                >
                  <AssetImage slot="ui-copy" alt={STRINGS.classes.copyCode} width={14} height={14} />
                </button>
              </span>
            )}
          </div>

          <p style={{ fontSize: '14px', color: 'var(--color-text-muted)', margin: 0, lineHeight: 1.5 }}>
            {cls.description || 'No description provided.'}
          </p>
        </div>

        {/* Action Buttons */}
        <div style={{ display: 'flex', gap: 'var(--space-2)' }}>
          {isTeacher ? (
            <>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShowEditModal(true)}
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
            </>
          ) : (
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setShowLeaveModal(true)}
              style={{ fontSize: '13px', padding: '6px 12px', color: 'var(--color-danger)' }}
            >
              {STRINGS.classes.leaveClassBtn}
            </button>
          )}
        </div>
      </div>

      {/* Class Horizontal Navigation Tabs */}
      <nav className="class-tabs" aria-label="Class sections">
        <Link
          to={`/classes/${id}/documents`}
          className={activeTab === 'documents' ? 'active' : ''}
        >
          {STRINGS.classes.tabs.documents}
        </Link>
        <Link
          to={`/classes/${id}/quizzes`}
          className={activeTab === 'quizzes' ? 'active' : ''}
        >
          {STRINGS.classes.tabs.quizzes}
        </Link>
        <Link
          to={`/classes/${id}/assignments`}
          className={activeTab === 'assignments' ? 'active' : ''}
        >
          {STRINGS.classes.tabs.assignments}
        </Link>

        {/* Teacher Only Tabs (CL-02: students cannot see member list) */}
        {isTeacher && (
          <>
            <Link
              to={`/classes/${id}/members`}
              className={activeTab === 'members' ? 'active' : ''}
            >
              {STRINGS.classes.tabs.members}
            </Link>
            <Link
              to={`/classes/${id}/progress`}
              className={activeTab === 'progress' ? 'active' : ''}
            >
              {STRINGS.classes.tabs.progress}
            </Link>
          </>
        )}
      </nav>

      {/* Active Tab Content Router */}
      <div style={{ marginTop: 'var(--space-6)' }}>
        <Routes>
          <Route path="documents" element={<DocumentsTab classId={id} isTeacher={isTeacher} />} />
          <Route path="quizzes/*" element={<QuizzesTab classId={id} isTeacher={isTeacher} />} />
          <Route path="assignments/*" element={<AssignmentsTab classId={id} isTeacher={isTeacher} />} />
          {isTeacher && (
            <>
              <Route path="members" element={<MembersTab classId={id} />} />
              <Route path="progress" element={<ProgressTab classId={id} />} />
            </>
          )}
          <Route path="*" element={<Navigate to="documents" replace />} />
        </Routes>
      </div>

      {/* Edit Class Modal */}
      {showEditModal && (
        <div className="modal-backdrop" onClick={() => setShowEditModal(false)}>
          <div
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="edit-class-title"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 id="edit-class-title" className="modal-title">
              {STRINGS.classes.editClassBtn}
            </h3>

            <form onSubmit={handleEditSubmit}>
              <div className="form-group">
                <label htmlFor="edit-name" className="form-label">{STRINGS.classes.classNameLabel} *</label>
                <input
                  id="edit-name"
                  type="text"
                  className="form-input"
                  value={editName}
                  onChange={(e) => setEditName(e.target.value)}
                  disabled={editLoading}
                  autoFocus
                />
              </div>

              <div className="form-group" style={{ marginBottom: 'var(--space-6)' }}>
                <label htmlFor="edit-desc" className="form-label">{STRINGS.classes.descriptionLabel}</label>
                <textarea
                  id="edit-desc"
                  rows={3}
                  className="form-textarea"
                  value={editDesc}
                  onChange={(e) => setEditDesc(e.target.value)}
                  disabled={editLoading}
                />
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => setShowEditModal(false)}
                  disabled={editLoading}
                >
                  {STRINGS.common.cancel}
                </button>
                <button type="submit" className="btn btn-primary" disabled={editLoading}>
                  {editLoading ? <Loading label={STRINGS.common.processing} /> : STRINGS.common.save}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Class Confirmation Modal */}
      <ConfirmModal
        open={showDeleteModal}
        title={STRINGS.classes.deleteClassConfirmTitle}
        message={STRINGS.classes.deleteClassConfirmMsg}
        confirmLabel={STRINGS.common.delete}
        danger
        loading={deleteLoading}
        onConfirm={handleDeleteClass}
        onCancel={() => setShowDeleteModal(false)}
      />

      {/* Leave Class Confirmation Modal */}
      <ConfirmModal
        open={showLeaveModal}
        title={STRINGS.classes.leaveClassConfirmTitle}
        message={STRINGS.classes.leaveClassConfirmMsg}
        confirmLabel="Leave Class"
        danger
        loading={leaveLoading}
        onConfirm={handleLeaveClass}
        onCancel={() => setShowLeaveModal(false)}
      />
    </div>
  )
}
