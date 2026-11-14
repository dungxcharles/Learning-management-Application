import { useState, useEffect } from 'react'
import { assignmentService } from '../../services/assignmentService.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import AssignmentGradingView from './AssignmentGradingView.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

/**
 * AssignmentsTab — ui-spec §6.2, FE-AS-01, FE-AS-02, FE-AS-03
 */
export default function AssignmentsTab({ classId, isTeacher }) {
  const { showToast } = useToast()
  const [assignments, setAssignments] = useState([])
  const [loading, setLoading] = useState(true)

  // Sub-views: 'list' | 'grading'
  const [activeView, setActiveView] = useState('list')
  const [selectedAsId, setSelectedAsId] = useState(null)

  // Teacher Create/Edit modal
  const [showEditorModal, setShowEditorModal] = useState(false)
  const [editingAs, setEditingAs] = useState(null)
  const [title, setTitle] = useState('')
  const [instructions, setInstructions] = useState('')
  const [deadline, setDeadline] = useState('')
  const [attachmentFile, setAttachmentFile] = useState(null)
  const [editorSubmitting, setEditorSubmitting] = useState(false)
  const [editorError, setEditorError] = useState('')

  // Teacher Delete modal
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  // Student Submit / Replace modal
  const [activeStudentAs, setActiveStudentAs] = useState(null)
  const [submissionFile, setSubmissionFile] = useState(null)
  const [submitSubmitting, setSubmitSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState('')
  const [showReplaceConfirm, setShowReplaceConfirm] = useState(false)

  const loadAssignments = async () => {
    try {
      setLoading(true)
      const data = await assignmentService.getAssignments(classId)
      setAssignments(data)
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Failed to load assignments.' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadAssignments()
  }, [classId])

  const openCreateModal = () => {
    setEditingAs(null)
    setTitle('')
    setInstructions('')
    const d = new Date(Date.now() + 7 * 24 * 3600 * 1000)
    setDeadline(d.toISOString().slice(0, 16))
    setAttachmentFile(null)
    setEditorError('')
    setShowEditorModal(true)
  }

  const openEditModal = (as) => {
    setEditingAs(as)
    setTitle(as.title)
    setInstructions(as.instructions || '')
    setDeadline(new Date(as.deadline).toISOString().slice(0, 16))
    setAttachmentFile(null)
    setEditorError('')
    setShowEditorModal(true)
  }

  const handleSaveDraft = async () => {
    setEditorError('')
    if (!title.trim()) {
      setEditorError(STRINGS.assignments.errors.titleRequired)
      return
    }

    setEditorSubmitting(true)
    try {
      const payload = {
        title,
        instructions,
        deadline: new Date(deadline).toISOString(),
      }

      if (editingAs) {
        await assignmentService.updateAssignment(editingAs.id, payload, attachmentFile)
        showToast({ type: 'success', message: 'Assignment draft updated.' })
      } else {
        await assignmentService.createAssignment(classId, payload, attachmentFile)
        showToast({ type: 'success', message: 'Assignment draft saved.' })
      }
      setShowEditorModal(false)
      loadAssignments()
    } catch (err) {
      setEditorError(err.message || 'Failed to save assignment.')
    } finally {
      setEditorSubmitting(false)
    }
  }

  const handlePublish = async () => {
    setEditorError('')
    setEditorSubmitting(true)
    try {
      const payload = {
        title,
        instructions,
        deadline: new Date(deadline).toISOString(),
      }

      let asId = editingAs?.id
      if (editingAs) {
        await assignmentService.updateAssignment(editingAs.id, payload, attachmentFile)
      } else {
        const created = await assignmentService.createAssignment(classId, payload, attachmentFile)
        asId = created.id
      }

      await assignmentService.publishAssignment(asId)
      showToast({ type: 'success', message: 'Assignment published successfully!' })
      setShowEditorModal(false)
      loadAssignments()
    } catch (err) {
      setEditorError(err.message || 'Failed to publish assignment.')
    } finally {
      setEditorSubmitting(false)
    }
  }

  const handleDeleteConfirm = async () => {
    if (!deleteTarget) return
    setDeleteLoading(true)
    try {
      await assignmentService.deleteAssignment(deleteTarget.id)
      showToast({ type: 'success', message: 'Assignment deleted successfully.' })
      setDeleteTarget(null)
      loadAssignments()
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Cannot delete assignment.' })
    } finally {
      setDeleteLoading(false)
    }
  }

  // Student submission handler
  const handleStudentSubmit = async () => {
    setSubmitError('')
    if (!submissionFile) {
      setSubmitError('Please select a file to submit.')
      return
    }

    // If student already has a submission, require confirmation
    if (activeStudentAs?.submission && !showReplaceConfirm) {
      setShowReplaceConfirm(true)
      return
    }

    setSubmitSubmitting(true)
    try {
      await assignmentService.submitAssignment(activeStudentAs.id, submissionFile)
      showToast({ type: 'success', message: 'Assignment submitted successfully!' })
      setActiveStudentAs(null)
      setShowReplaceConfirm(false)
      setSubmissionFile(null)
      loadAssignments()
    } catch (err) {
      setSubmitError(err.message || 'Failed to submit assignment.')
    } finally {
      setSubmitSubmitting(false)
    }
  }

  if (activeView === 'grading' && selectedAsId) {
    return (
      <AssignmentGradingView
        assignmentId={selectedAsId}
        onBack={() => {
          setActiveView('list')
          loadAssignments()
        }}
      />
    )
  }

  return (
    <div>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 'var(--space-6)' }}>
        <h2 style={{ fontSize: '20px', fontWeight: 700, margin: 0, color: 'var(--color-text)' }}>
          {STRINGS.assignments.title}
        </h2>
        {isTeacher && (
          <button type="button" className="btn btn-primary" onClick={openCreateModal}>
            + {STRINGS.assignments.createBtn}
          </button>
        )}
      </div>

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} />
        </div>
      ) : assignments.length === 0 ? (
        <EmptyState
          message={isTeacher ? STRINGS.assignments.emptyTeacher : STRINGS.assignments.emptyStudent}
          slot="empty-assignments"
        />
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }}>
          {assignments.map((as) => {
            const isPublished = as.status === 'PUBLISHED'
            const badgeClass = isTeacher
              ? isPublished ? 'badge-published' : 'badge-draft'
              : `badge-${(as.studentStatus || 'notsubmitted').toLowerCase().replace('_', '')}`

            const badgeLabel = isTeacher
              ? STRINGS.assignments.badges[as.status.toLowerCase()] || as.status
              : as.studentStatus?.replace('_', ' ') || 'Not Submitted'

            return (
              <div
                key={as.id}
                className="content-card"
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  padding: 'var(--space-5) var(--space-6)',
                }}
              >
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)', marginBottom: '4px' }}>
                    <span className={`badge ${badgeClass}`}>{badgeLabel}</span>
                    <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text)', margin: 0 }}>
                      {as.title}
                    </h3>
                  </div>

                  {as.instructions && (
                    <p style={{ fontSize: '13px', color: 'var(--color-text-muted)', margin: '0 0 6px', maxWidth: '600px' }}>
                      {as.instructions}
                    </p>
                  )}

                  <div style={{ display: 'flex', gap: 'var(--space-4)', fontSize: '12px', color: 'var(--color-text-faint)' }}>
                    <span>Deadline: {new Date(as.deadline).toLocaleDateString('en-US', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })}</span>
                    {as.attachmentFilename && (
                      <>
                        <span>•</span>
                        <span>File: {as.attachmentFilename}</span>
                      </>
                    )}
                    {isTeacher && (
                      <>
                        <span>•</span>
                        <span>{as.submissionCount || 0} submitted</span>
                        <span>•</span>
                        <span>{as.gradedCount || 0} graded</span>
                      </>
                    )}
                  </div>
                </div>

                <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                  {isTeacher ? (
                    <>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => {
                          setSelectedAsId(as.id)
                          setActiveView('grading')
                        }}
                        style={{ fontSize: '13px', padding: '6px 12px' }}
                      >
                        {STRINGS.assignments.viewSubmissionsBtn}
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => openEditModal(as)}
                        style={{ fontSize: '13px', padding: '6px 12px' }}
                      >
                        {STRINGS.common.edit}
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => setDeleteTarget(as)}
                        style={{ fontSize: '13px', padding: '6px 10px', color: 'var(--color-danger)' }}
                      >
                        {STRINGS.common.delete}
                      </button>
                    </>
                  ) : (
                    <button
                      type="button"
                      className="btn btn-primary"
                      onClick={() => {
                        setActiveStudentAs(as)
                        setSubmissionFile(null)
                        setSubmitError('')
                        setShowReplaceConfirm(false)
                      }}
                      style={{ fontSize: '13px', padding: '6px 16px' }}
                    >
                      {as.studentStatus === 'GRADED'
                        ? 'View Grade'
                        : as.studentStatus === 'SUBMITTED'
                        ? 'View / Replace'
                        : as.studentStatus === 'MISSING'
                        ? 'View Details'
                        : 'Submit Work'}
                    </button>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      )}

      {/* Teacher Create/Edit Modal */}
      {showEditorModal && (
        <div className="modal-backdrop" onClick={() => setShowEditorModal(false)}>
          <div
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="as-modal-title"
            style={{ maxWidth: '600px' }}
            onClick={(e) => e.stopPropagation()}
          >
            <h3 id="as-modal-title" className="modal-title">
              {editingAs ? 'Edit Assignment' : STRINGS.assignments.createBtn}
            </h3>

            {editingAs?.isLocked && (
              <div
                style={{
                  padding: 'var(--space-2) var(--space-3)',
                  backgroundColor: 'var(--color-warning-bg)',
                  border: '1px solid var(--color-warning-border)',
                  borderRadius: 'var(--radius-sm)',
                  color: 'var(--color-warning)',
                  fontSize: '12px',
                  marginBottom: 'var(--space-4)',
                }}
              >
                Submissions exist: instructions and attachment file are locked.
              </div>
            )}

            <div className="form-group">
              <label htmlFor="as-title" className="form-label">{STRINGS.assignments.assignmentTitleLabel} *</label>
              <input
                id="as-title"
                type="text"
                className="form-input"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                disabled={editorSubmitting}
                autoFocus
              />
            </div>

            <div className="form-group">
              <label htmlFor="as-inst" className="form-label">{STRINGS.assignments.instructionsLabel} *</label>
              <textarea
                id="as-inst"
                rows={3}
                className="form-textarea"
                value={instructions}
                onChange={(e) => setInstructions(e.target.value)}
                disabled={editingAs?.isLocked || editorSubmitting}
              />
            </div>

            <div className="form-group">
              <label htmlFor="as-deadline" className="form-label">{STRINGS.assignments.deadlineLabel} *</label>
              <input
                id="as-deadline"
                type="datetime-local"
                className="form-input"
                value={deadline}
                onChange={(e) => setDeadline(e.target.value)}
                disabled={editorSubmitting}
              />
            </div>

            <div className="form-group" style={{ marginBottom: 'var(--space-6)' }}>
              <label htmlFor="as-att" className="form-label">{STRINGS.assignments.attachFileLabel}</label>
              <input
                id="as-att"
                type="file"
                accept=".pdf,.docx"
                className="form-input"
                disabled={editingAs?.isLocked || editorSubmitting}
                onChange={(e) => setAttachmentFile(e.target.files?.[0] || null)}
              />
              <span className="form-hint">{STRINGS.assignments.fileHint}</span>
              <FieldError message={editorError} />
            </div>

            <div className="modal-actions">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShowEditorModal(false)}
                disabled={editorSubmitting}
              >
                {STRINGS.common.cancel}
              </button>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={handleSaveDraft}
                disabled={editorSubmitting}
              >
                {STRINGS.assignments.saveDraftBtn}
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={handlePublish}
                disabled={editorSubmitting}
              >
                {editorSubmitting ? <Loading label={STRINGS.common.processing} /> : STRINGS.assignments.publishBtn}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Student View / Submit Modal */}
      {activeStudentAs && (
        <div className="modal-backdrop" onClick={() => setActiveStudentAs(null)}>
          <div
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="student-as-title"
            style={{ maxWidth: '600px' }}
            onClick={(e) => e.stopPropagation()}
          >
            <h3 id="student-as-title" className="modal-title">
              {activeStudentAs.title}
            </h3>

            <p style={{ fontSize: '14px', color: 'var(--color-text-muted)', lineHeight: 1.5, margin: '0 0 var(--space-4)' }}>
              {activeStudentAs.instructions}
            </p>

            <div style={{ fontSize: '13px', color: 'var(--color-text-faint)', marginBottom: 'var(--space-4)' }}>
              Deadline: {new Date(activeStudentAs.deadline).toLocaleString('en-US')}
            </div>

            {/* If Graded */}
            {activeStudentAs.submission?.grade !== null && activeStudentAs.submission?.grade !== undefined && (
              <div
                style={{
                  padding: 'var(--space-4)',
                  backgroundColor: 'var(--color-success-bg)',
                  border: '1px solid var(--color-success-border)',
                  borderRadius: 'var(--radius-md)',
                  marginBottom: 'var(--space-4)',
                }}
              >
                <div style={{ fontSize: '13px', color: 'var(--color-success)', fontWeight: 600 }}>
                  Grade Received: {Number(activeStudentAs.submission.grade).toFixed(2)} / 10.00
                </div>
                {activeStudentAs.submission.feedback && (
                  <div style={{ fontSize: '14px', color: 'var(--color-text)', marginTop: '4px' }}>
                    Feedback: {activeStudentAs.submission.feedback}
                  </div>
                )}
              </div>
            )}

            {/* If Missing */}
            {activeStudentAs.studentStatus === 'MISSING' && (
              <div
                style={{
                  padding: 'var(--space-4)',
                  backgroundColor: 'var(--color-danger-bg)',
                  border: '1px solid var(--color-danger-border)',
                  borderRadius: 'var(--radius-md)',
                  color: 'var(--color-danger)',
                  fontSize: '14px',
                  marginBottom: 'var(--space-4)',
                }}
              >
                The deadline for this assignment has passed. Submission is closed.
              </div>
            )}

            {/* Active Submission Area */}
            {activeStudentAs.studentStatus !== 'MISSING' && (
              <div>
                {activeStudentAs.submission && (
                  <div style={{ fontSize: '13px', color: 'var(--color-text-muted)', marginBottom: 'var(--space-3)' }}>
                    Current file: <strong>{activeStudentAs.submission.filename}</strong> (Submitted: {new Date(activeStudentAs.submission.submittedAt).toLocaleDateString('en-US')})
                  </div>
                )}

                <div className="form-group" style={{ marginBottom: 'var(--space-4)' }}>
                  <label htmlFor="sub-file" className="form-label">
                    {activeStudentAs.submission ? 'Choose replacement file' : 'Select submission file'}
                  </label>
                  <input
                    id="sub-file"
                    type="file"
                    accept=".pdf,.docx"
                    className="form-input"
                    disabled={submitSubmitting}
                    onChange={(e) => setSubmissionFile(e.target.files?.[0] || null)}
                  />
                  <span className="form-hint">{STRINGS.assignments.fileHint}</span>
                  <FieldError message={submitError} />
                </div>
              </div>
            )}

            <div className="modal-actions">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setActiveStudentAs(null)}
                disabled={submitSubmitting}
              >
                {STRINGS.common.close}
              </button>
              {activeStudentAs.studentStatus !== 'MISSING' && (
                <button
                  type="button"
                  className="btn btn-primary"
                  onClick={handleStudentSubmit}
                  disabled={submitSubmitting || !submissionFile}
                >
                  {submitSubmitting ? (
                    <Loading label={STRINGS.common.processing} />
                  ) : activeStudentAs.submission ? (
                    STRINGS.assignments.replaceFileBtn
                  ) : (
                    STRINGS.assignments.submitBtn
                  )}
                </button>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Replace File Warning Modal */}
      <ConfirmModal
        open={showReplaceConfirm}
        title={STRINGS.assignments.replaceConfirmTitle}
        message={STRINGS.assignments.replaceWarning}
        confirmLabel="Replace File"
        danger
        loading={submitSubmitting}
        onConfirm={handleStudentSubmit}
        onCancel={() => setShowReplaceConfirm(false)}
      />

      {/* Delete Assignment Modal */}
      <ConfirmModal
        open={Boolean(deleteTarget)}
        title={STRINGS.assignments.deleteConfirmTitle}
        message={STRINGS.assignments.deleteConfirmMsg}
        confirmLabel={STRINGS.common.delete}
        danger
        loading={deleteLoading}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  )
}
