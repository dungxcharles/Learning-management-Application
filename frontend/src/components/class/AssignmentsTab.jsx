import { useState, useEffect } from 'react'
import { assignmentService } from '../../services/assignmentService.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import PageHeader from '../PageHeader.jsx'
import FileChip from '../FileChip.jsx'
import StatusBadge from '../StatusBadge.jsx'
import AssetImage from '../AssetImage.jsx'
import AssignmentGradingView from './AssignmentGradingView.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

/**
 * AssignmentsTab — ui-spec §6.7, FE-VIS-03 (mockup 03, 04, 06)
 */
export default function AssignmentsTab({ classId, isTeacher }) {
  const { showToast } = useToast()
  const [assignments, setAssignments] = useState([])
  const [loading, setLoading] = useState(true)

  // Sub-views: 'list' | 'editor' | 'student-detail' | 'grading'
  const [view, setView] = useState('list')
  const [selectedAsId, setSelectedAsId] = useState(null)
  const [selectedAs, setSelectedAs] = useState(null)

  // Teacher Create/Edit state (mockup 03)
  const [editingAs, setEditingAs] = useState(null)
  const [formTitle, setFormTitle] = useState('')
  const [formInstructions, setFormInstructions] = useState('')
  const [deadlineDate, setDeadlineDate] = useState('')
  const [deadlineTime, setDeadlineTime] = useState('')
  const [attachmentFile, setAttachmentFile] = useState(null)
  const [existingAttachment, setExistingAttachment] = useState('')
  const [formLoading, setFormLoading] = useState(false)
  const [formError, setFormError] = useState('')

  // Teacher Delete modal
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  // Student Submit state (mockup 04)
  const [submissionFile, setSubmissionFile] = useState(null)
  const [submitLoading, setSubmitLoading] = useState(false)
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

  // Open Teacher Editor (Mockup 03)
  const handleOpenCreate = () => {
    setEditingAs(null)
    setFormTitle('')
    setFormInstructions('')
    const d = new Date(Date.now() + 7 * 24 * 3600 * 1000)
    setDeadlineDate(d.toISOString().slice(0, 10))
    setDeadlineTime('23:59')
    setAttachmentFile(null)
    setExistingAttachment('')
    setFormError('')
    setView('editor')
  }

  const handleOpenEdit = (as) => {
    setEditingAs(as)
    setFormTitle(as.title)
    setFormInstructions(as.instructions || '')
    const d = new Date(as.deadline)
    setDeadlineDate(d.toISOString().slice(0, 10))
    setDeadlineTime(d.toTimeString().slice(0, 5))
    setAttachmentFile(null)
    setExistingAttachment(as.attachmentFilename || '')
    setFormError('')
    setView('editor')
  }

  const handleSaveAssignment = async (e) => {
    e.preventDefault()
    setFormError('')

    if (!formTitle.trim()) {
      setFormError(STRINGS.assignments.errors.titleRequired)
      return
    }

    if (!deadlineDate || !deadlineTime) {
      setFormError('Deadline date and time are required.')
      return
    }

    const isoDeadline = new Date(`${deadlineDate}T${deadlineTime}:00`).toISOString()

    setFormLoading(true)
    try {
      const payload = {
        title: formTitle.trim(),
        instructions: formInstructions.trim(),
        deadline: isoDeadline,
      }

      if (editingAs) {
        await assignmentService.updateAssignment(editingAs.id, payload, attachmentFile)
        showToast({ type: 'success', message: 'Assignment updated successfully.' })
      } else {
        await assignmentService.createAssignment(classId, payload, attachmentFile)
        showToast({ type: 'success', message: 'Assignment created successfully.' })
      }
      setView('list')
      loadAssignments()
    } catch (err) {
      setFormError(err.message || 'Failed to save assignment.')
    } finally {
      setFormLoading(false)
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

  // Student submit flow
  const handleStudentFileSelect = (e) => {
    const file = e.target.files[0]
    if (!file) return

    // 10 MB limit (Spec §5.3, FE-D-09)
    if (file.size > 10 * 1024 * 1024) {
      setSubmitError('File exceeds 10 MB limit.')
      return
    }

    const name = file.name.toLowerCase()
    if (!name.endsWith('.pdf') && !name.endsWith('.docx')) {
      setSubmitError(STRINGS.assignments.errors.fileTypeInvalid)
      return
    }

    setSubmissionFile(file)
    setSubmitError('')
  }

  const handleStudentSubmit = async () => {
    if (!submissionFile) {
      setSubmitError(STRINGS.assignments.errors.fileRequired)
      return
    }

    // Check if replacing existing submission
    if (selectedAs?.studentSubmission && !showReplaceConfirm) {
      setShowReplaceConfirm(true)
      return
    }

    setSubmitLoading(true)
    try {
      await assignmentService.submitAssignment(selectedAs.id, submissionFile)
      showToast({ type: 'success', message: STRINGS.assignments.submitSuccess })
      setShowReplaceConfirm(false)
      setSubmissionFile(null)
      // Reload assignment detail
      const refreshed = await assignmentService.getAssignmentById(selectedAs.id)
      setSelectedAs(refreshed)
      loadAssignments()
    } catch (err) {
      setSubmitError(err.message || 'Failed to submit work.')
    } finally {
      setSubmitLoading(false)
    }
  }

  // 1. TEACHER GRADING VIEW (mockup 06)
  if (view === 'grading' && selectedAsId) {
    return (
      <AssignmentGradingView
        assignmentId={selectedAsId}
        onBack={() => {
          setView('list')
          setSelectedAsId(null)
          loadAssignments()
        }}
      />
    )
  }

  // 2. TEACHER CREATE / EDIT FORM (mockup 03)
  if (view === 'editor') {
    return (
      <div>
        <PageHeader
          title={editingAs ? 'Edit assignment' : 'New assignment'}
          onBack={() => setView('list')}
        />

        <div className="content-card">
          <form className="form-horizontal" onSubmit={handleSaveAssignment}>
            <div className="form-horizontal-row">
              <label htmlFor="as-title" className="form-horizontal-label">
                Title *
              </label>
              <div className="form-horizontal-control">
                <input
                  id="as-title"
                  type="text"
                  className="form-input"
                  value={formTitle}
                  onChange={(e) => setFormTitle(e.target.value)}
                  placeholder="e.g. Essay on Systems Architecture"
                  required
                />
              </div>
            </div>

            <div className="form-horizontal-row">
              <label htmlFor="as-instructions" className="form-horizontal-label">
                Instructions
              </label>
              <div className="form-horizontal-control">
                <textarea
                  id="as-instructions"
                  className="form-input"
                  style={{ minHeight: '100px', resize: 'vertical' }}
                  value={formInstructions}
                  onChange={(e) => setFormInstructions(e.target.value)}
                  placeholder="Explain requirements, guidelines, deliverables..."
                />
              </div>
            </div>

            <div className="form-horizontal-row">
              <label className="form-horizontal-label">Deadline *</label>
              <div className="form-horizontal-control">
                <div style={{ display: 'flex', gap: 'var(--space-3)', flexWrap: 'wrap' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                    <AssetImage slot="ui-calendar" width={18} height={18} alt="" />
                    <input
                      type="date"
                      className="form-input"
                      value={deadlineDate}
                      onChange={(e) => setDeadlineDate(e.target.value)}
                      required
                    />
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                    <AssetImage slot="ui-clock" width={18} height={18} alt="" />
                    <input
                      type="time"
                      className="form-input"
                      value={deadlineTime}
                      onChange={(e) => setDeadlineTime(e.target.value)}
                      required
                    />
                  </div>
                </div>
              </div>
            </div>

            <div className="form-horizontal-row">
              <label htmlFor="as-attachment" className="form-horizontal-label">
                Attachment
              </label>
              <div className="form-horizontal-control">
                {attachmentFile ? (
                  <FileChip
                    filename={attachmentFile.name}
                    onRemove={() => setAttachmentFile(null)}
                  />
                ) : existingAttachment ? (
                  <FileChip
                    filename={existingAttachment}
                    onRemove={() => setExistingAttachment('')}
                  />
                ) : (
                  <div>
                    <input
                      id="as-attachment"
                      type="file"
                      accept=".pdf,.docx,.txt"
                      className="form-input"
                      onChange={(e) => {
                        if (e.target.files[0]) setAttachmentFile(e.target.files[0])
                      }}
                    />
                    <span style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginTop: '4px', display: 'block' }}>
                      Attach reference instructions or rubric (PDF, DOCX up to 10 MB).
                    </span>
                  </div>
                )}
              </div>
            </div>

            {formError && <FieldError message={formError} />}

            <div className="form-horizontal-actions">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setView('list')}
                disabled={formLoading}
              >
                Cancel
              </button>
              <button
                type="submit"
                className="btn btn-primary"
                disabled={formLoading}
              >
                {formLoading ? (
                  <Loading size={16} label="Saving..." />
                ) : editingAs ? (
                  'Save changes'
                ) : (
                  'Create assignment'
                )}
              </button>
            </div>
          </form>
        </div>
      </div>
    )
  }

  // 3. STUDENT DETAIL & SUBMIT SCREEN (mockup 04)
  if (view === 'student-detail' && selectedAs) {
    const isPastDeadline = new Date(selectedAs.deadline) < new Date()
    const studentStatus = selectedAs.studentStatus || 'NOT_SUBMITTED'
    const statusLabel = studentStatus.replace('_', ' ')
    const sub = selectedAs.studentSubmission

    return (
      <div>
        <PageHeader
          title={selectedAs.title}
          onBack={() => {
            setView('list')
            setSelectedAs(null)
          }}
          actions={<StatusBadge status={statusLabel} />}
        />

        <div className="content-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)', color: 'var(--color-text-muted)', fontSize: '14px', marginBottom: 'var(--space-4)' }}>
            <AssetImage slot="ui-calendar" width={18} height={18} alt="" />
            <span>Deadline: {new Date(selectedAs.deadline).toLocaleString('en-US')}</span>
          </div>

          {selectedAs.instructions && (
            <div style={{ marginBottom: 'var(--space-6)' }}>
              <h3 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text)', marginBottom: 'var(--space-2)' }}>
                Instructions
              </h3>
              <p style={{ fontSize: '14px', color: 'var(--color-text-muted)', lineHeight: 1.6, margin: 0 }}>
                {selectedAs.instructions}
              </p>
            </div>
          )}

          {selectedAs.attachmentFilename && (
            <div style={{ marginBottom: 'var(--space-6)' }}>
              <h3 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text)', marginBottom: 'var(--space-2)' }}>
                Attachment
              </h3>
              <FileChip
                filename={selectedAs.attachmentFilename}
                onDownload={() => assignmentService.downloadAttachment(selectedAs.id)}
              />
            </div>
          )}

          {/* Graded Feedback box */}
          {studentStatus === 'GRADED' && sub && (
            <div
              style={{
                padding: 'var(--space-4)',
                backgroundColor: 'var(--color-success-bg)',
                border: '1px solid var(--color-success-border)',
                borderRadius: 'var(--radius-md)',
                marginBottom: 'var(--space-6)',
              }}
            >
              <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--color-success)', marginBottom: '4px' }}>
                Score: {Number(sub.grade).toFixed(2)} / 10
              </div>
              {sub.feedback && (
                <div style={{ fontSize: '14px', color: 'var(--color-text)' }}>
                  Feedback: {sub.feedback}
                </div>
              )}
            </div>
          )}

          {/* Submit Your Work Box */}
          <div
            style={{
              padding: 'var(--space-5)',
              border: '1px solid var(--color-border)',
              borderRadius: 'var(--radius-md)',
              backgroundColor: 'var(--color-surface-subtle)',
            }}
          >
            <h3 style={{ fontSize: '16px', fontWeight: 700, margin: '0 0 var(--space-3)' }}>
              Submit your work
            </h3>

            {sub && (
              <div style={{ marginBottom: 'var(--space-4)', fontSize: '13px' }}>
                <span style={{ color: 'var(--color-text-muted)' }}>Current submission: </span>
                <FileChip filename={sub.filename} />
                <span style={{ color: 'var(--color-text-faint)', marginLeft: '8px' }}>
                  Submitted on {new Date(sub.submittedAt).toLocaleString('en-US')}
                </span>
              </div>
            )}

            {!isPastDeadline ? (
              <div>
                <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)', marginBottom: 'var(--space-2)' }}>
                  <AssetImage slot="ui-attach" width={20} height={20} alt="" />
                  <input
                    type="file"
                    accept=".pdf,.docx"
                    className="form-input"
                    onChange={handleStudentFileSelect}
                    disabled={submitLoading}
                  />
                </div>

                <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: 'var(--space-4)' }}>
                  Supported formats: PDF, DOCX. Maximum size 10 MB.
                </div>

                {submissionFile && (
                  <div style={{ marginBottom: 'var(--space-4)' }}>
                    <FileChip
                      filename={submissionFile.name}
                      onRemove={() => setSubmissionFile(null)}
                    />
                  </div>
                )}

                {submitError && <FieldError message={submitError} />}

                {showReplaceConfirm && (
                  <div
                    style={{
                      padding: 'var(--space-3)',
                      backgroundColor: 'var(--color-warning-bg)',
                      border: '1px solid var(--color-warning-border)',
                      borderRadius: 'var(--radius-sm)',
                      color: 'var(--color-warning)',
                      fontSize: '13px',
                      marginBottom: 'var(--space-3)',
                    }}
                  >
                    {STRINGS.assignments.replaceWarning}
                  </div>
                )}

                <button
                  type="button"
                  className="btn btn-primary"
                  onClick={handleStudentSubmit}
                  disabled={submitLoading || !submissionFile}
                >
                  {submitLoading ? (
                    <Loading size={16} label="Submitting..." />
                  ) : showReplaceConfirm ? (
                    'Confirm replacement'
                  ) : (
                    'Submit'
                  )}
                </button>
              </div>
            ) : (
              <div style={{ fontSize: '14px', color: 'var(--color-danger)' }}>
                The deadline for this assignment has passed. Submissions are closed.
              </div>
            )}
          </div>
        </div>
      </div>
    )
  }

  // 4. MAIN ASSIGNMENTS LIST (mockup 01-style list rows)
  return (
    <div>
      <PageHeader
        title={STRINGS.assignments.title}
        actions={
          isTeacher && (
            <button type="button" className="btn btn-primary" onClick={handleOpenCreate}>
              Create assignment
            </button>
          )
        }
      />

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
        <div className="list-rows-container">
          {assignments.map((as) => {
            const isPublished = as.status === 'PUBLISHED'
            const statusLabel = isTeacher
              ? (isPublished ? 'Published' : 'Draft')
              : (as.studentStatus ? as.studentStatus.replace('_', ' ') : 'Not Submitted')

            return (
              <div key={as.id} className="list-row-card">
                <div className="list-row-left">
                  <div className="list-row-info">
                    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
                      <span className="list-row-title">{as.title}</span>
                      <StatusBadge status={statusLabel} />
                    </div>
                    <div className="list-row-subtitle" style={{ display: 'flex', gap: 'var(--space-3)', alignItems: 'center', marginTop: '2px' }}>
                      <span>Deadline: {new Date(as.deadline).toLocaleString('en-US', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })}</span>
                      {as.attachmentFilename && (
                        <>
                          <span>•</span>
                          <span>Attachment: {as.attachmentFilename}</span>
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
                </div>

                <div className="list-row-right">
                  {isTeacher ? (
                    <div style={{ display: 'flex', gap: 'var(--space-2)' }}>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => {
                          setSelectedAsId(as.id)
                          setView('grading')
                        }}
                        style={{ fontSize: '13px', padding: '6px 12px' }}
                      >
                        Submissions
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => handleOpenEdit(as)}
                        style={{ fontSize: '13px', padding: '6px 10px' }}
                      >
                        <AssetImage slot="ui-edit" alt="" width={14} height={14} />
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => setDeleteTarget(as)}
                        style={{ fontSize: '13px', padding: '6px 10px', color: 'var(--color-danger)' }}
                      >
                        <AssetImage slot="ui-trash" alt="" width={14} height={14} />
                      </button>
                    </div>
                  ) : (
                    <button
                      type="button"
                      className="btn btn-primary"
                      onClick={() => {
                        setSelectedAs(as)
                        setView('student-detail')
                      }}
                      style={{ fontSize: '13px', padding: '6px 14px' }}
                    >
                      View Details
                    </button>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      )}

      {/* Delete Confirmation */}
      <ConfirmModal
        open={Boolean(deleteTarget)}
        title={STRINGS.assignments.deleteModalTitle}
        message={STRINGS.assignments.deleteModalMsg}
        confirmLabel={STRINGS.common.delete}
        cancelLabel={STRINGS.common.cancel}
        danger
        loading={deleteLoading}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  )
}
