import { useState, useEffect, useRef } from 'react'
import { assignmentService } from '../../services/assignmentService.js'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import PageHeader from '../PageHeader.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import StatusBadge from '../StatusBadge.jsx'
import AssetImage from '../AssetImage.jsx'
import { getFileSlot } from '../FileChip.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

function getStudentInitials(name) {
  if (!name) return 'ST'
  const parts = name.trim().split(/\s+/)
  if (parts.length >= 2) {
    return (parts[0][0] + parts[1][0]).toUpperCase()
  }
  return name.slice(0, 2).toUpperCase()
}

/**
 * AssignmentGradingView — ui-spec §6.7, FE-VIS-03.04, FE-PL-08 (mockup 06-grading-teacher.png)
 * Teacher view to grade submissions: equal height file chips, single Save All action,
 * atomic validation across rows, unsaved changes tracking and discard confirmation.
 */
export default function AssignmentGradingView({ assignmentId, onBack }) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(true)
  const [assignment, setAssignment] = useState(null)
  const [submissions, setSubmissions] = useState([])

  // State: savedForms holds clean snapshot; gradeForms holds active editing
  const [savedForms, setSavedForms] = useState({})
  const [gradeForms, setGradeForms] = useState({})
  const [isSaving, setIsSaving] = useState(false)
  const [summaryError, setSummaryError] = useState('')
  const [showDiscardModal, setShowDiscardModal] = useState(false)

  // Map of input refs for focus on error: { [username]: inputEl }
  const inputRefs = useRef({})

  const loadData = async () => {
    try {
      setLoading(true)
      const [asData, subsData] = await Promise.all([
        assignmentService.getAssignmentById(assignmentId),
        assignmentService.getSubmissions(assignmentId),
      ])
      setAssignment(asData)
      setSubmissions(subsData)

      const initial = {}
      subsData.forEach((s) => {
        initial[s.username] = {
          grade: s.grade !== null && s.grade !== undefined ? s.grade.toString() : '',
          feedback: s.feedback || '',
          error: '',
        }
      })
      setSavedForms(JSON.parse(JSON.stringify(initial)))
      setGradeForms(initial)
    } catch (err) {
      const message = err?.status === 403
        ? 'You do not have permission to view submissions for this assignment.'
        : err?.status === 404
          ? 'Assignment not found.'
          : 'Failed to load submissions. Please try again.'
      showToast({ type: 'error', message })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadData()
  }, [assignmentId])

  const handleInputChange = (username, field, val) => {
    setGradeForms((prev) => ({
      ...prev,
      [username]: {
        ...prev[username],
        [field]: val,
        error: '',
      },
    }))
    setSummaryError('')
  }

  // Calculate changed rows
  const changedUsernames = submissions
    .filter((s) => s.status !== 'MISSING')
    .map((s) => s.username)
    .filter((u) => {
      const current = gradeForms[u]
      const saved = savedForms[u]
      if (!current || !saved) return false
      return current.grade !== saved.grade || current.feedback !== saved.feedback
    })

  const hasUnsavedChanges = changedUsernames.length > 0

  const handleBackClick = () => {
    if (hasUnsavedChanges) {
      setShowDiscardModal(true)
    } else {
      onBack()
    }
  }

  const handleSaveAll = async () => {
    if (isSaving || !hasUnsavedChanges) return

    // 1. Validate all changed rows
    let hasValidationError = false
    let firstErrorUsername = null
    const updatedForms = { ...gradeForms }
    let errorCount = 0

    for (const u of changedUsernames) {
      const form = updatedForms[u]
      const gradeStr = form.grade.trim()

      if (gradeStr === '') {
        // If feedback is provided or user touched it, require grade
        updatedForms[u] = { ...form, error: 'Please enter a grade.' }
        hasValidationError = true
        errorCount++
        if (!firstErrorUsername) firstErrorUsername = u
        continue
      }

      const num = Number(gradeStr)
      if (isNaN(num) || num < 0 || num > 10) {
        updatedForms[u] = {
          ...form,
          error: STRINGS.assignments?.errors?.gradeRangeInvalid || 'Grade must be between 0.00 and 10.00.',
        }
        hasValidationError = true
        errorCount++
        if (!firstErrorUsername) firstErrorUsername = u
        continue
      }

      const dec = (gradeStr.split('.')[1] || '').length
      if (dec > 2) {
        updatedForms[u] = { ...form, error: 'At most 2 decimal places allowed.' }
        hasValidationError = true
        errorCount++
        if (!firstErrorUsername) firstErrorUsername = u
        continue
      }
    }

    if (hasValidationError) {
      setGradeForms(updatedForms)
      setSummaryError(`Fix ${errorCount} ${errorCount === 1 ? 'row' : 'rows'} before saving.`)
      if (firstErrorUsername && inputRefs.current[firstErrorUsername]) {
        inputRefs.current[firstErrorUsername].scrollIntoView({ behavior: 'smooth', block: 'center' })
        inputRefs.current[firstErrorUsername].focus()
      }
      return
    }

    // 2. Prepare payload and submit atomically
    setIsSaving(true)
    setSummaryError('')

    const entries = changedUsernames.map((u) => ({
      username: u,
      grade: Number(updatedForms[u].grade),
      feedback: updatedForms[u].feedback || '',
    }))

    try {
      await assignmentService.gradeSubmissions(assignmentId, entries)
      showToast({
        type: 'success',
        message: `Saved grades for ${entries.length} ${entries.length === 1 ? 'submission' : 'submissions'}.`,
      })

      // Update savedForms snapshot to match current gradeForms without resetting user typing
      const newSaved = JSON.parse(JSON.stringify(updatedForms))
      setSavedForms(newSaved)

      // Also update local submission objects status
      setSubmissions((prev) =>
        prev.map((sub) => {
          if (changedUsernames.includes(sub.username)) {
            return {
              ...sub,
              status: 'GRADED',
              grade: Number(updatedForms[sub.username].grade),
              feedback: updatedForms[sub.username].feedback,
            }
          }
          return sub
        })
      )
    } catch (err) {
      const message = err?.status === 403
        ? 'You do not have permission to grade submissions for this assignment.'
        : err?.status === 404
          ? 'Assignment or submission not found.'
          : 'Failed to save grades. Please try again.'
      setSummaryError(message)
      showToast({ type: 'error', message })
    } finally {
      setIsSaving(false)
    }
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '80px 0' }}>
        <Loading label={STRINGS.common.loading} size={24} />
      </div>
    )
  }

  if (!assignment) return null

  const isPastDeadline = new Date(assignment.deadline) < new Date()

  return (
    <div>
      <PageHeader
        title={`Submissions: ${assignment.title}`}
        onBack={handleBackClick}
        subtitle={
          <div style={{ display: 'flex', gap: 'var(--space-3)', alignItems: 'center', marginTop: '4px' }}>
            <span>Deadline: {new Date(assignment.deadline).toLocaleString('en-US')}</span>
            <span>•</span>
            <span>{submissions.length} enrolled students</span>
          </div>
        }
      />

      {!isPastDeadline && (
        <div
          style={{
            padding: 'var(--space-4)',
            backgroundColor: 'var(--color-warning-bg)',
            border: '1px solid var(--color-warning-border)',
            borderRadius: 'var(--radius-md)',
            color: 'var(--color-warning)',
            fontWeight: 500,
            fontSize: '14px',
            marginBottom: 'var(--space-6)',
          }}
        >
          {STRINGS.assignments.gradingLockedBeforeDeadline}
        </div>
      )}

      <div className="table-card">
        <table className="data-table" style={{ width: '100%', tableLayout: 'fixed' }}>
          <thead>
            <tr>
              <th style={{ width: '220px', textAlign: 'left' }}>Student</th>
              <th style={{ width: '120px', textAlign: 'left' }}>Status</th>
              <th style={{ width: '220px', textAlign: 'left' }}>File</th>
              <th style={{ width: '160px', textAlign: 'left' }}>Submitted at</th>
              <th style={{ width: '110px', textAlign: 'left' }}>Score (0-10)</th>
              <th style={{ textAlign: 'left' }}>Feedback</th>
            </tr>
          </thead>
          <tbody>
            {submissions.map((sub) => {
              const form = gradeForms[sub.username] || {}
              const isMissing = sub.status === 'MISSING'
              const hasFile = Boolean(sub.filename && sub.filename !== 'Missing')
              const fileSlot = hasFile ? getFileSlot(sub.filename) : null

              return (
                <tr key={sub.username}>
                  {/* Student */}
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)', minWidth: 0 }}>
                      <div
                        style={{
                          width: '32px',
                          height: '32px',
                          borderRadius: 'var(--radius-full)',
                          backgroundColor: 'var(--color-accent-tint)',
                          color: 'var(--color-accent)',
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center',
                          fontSize: '12px',
                          fontWeight: 700,
                          flexShrink: 0,
                        }}
                      >
                        {getStudentInitials(sub.displayName)}
                      </div>
                      <div style={{ minWidth: 0 }}>
                        <div style={{ fontWeight: 600, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                          {sub.displayName}
                        </div>
                        <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', fontFamily: 'var(--font-mono)' }}>
                          {sub.username}
                        </div>
                      </div>
                    </div>
                  </td>

                  {/* Status */}
                  <td>
                    <StatusBadge status={sub.status.replace('_', ' ')} />
                  </td>

                  {/* File: Equal size box across rows (~220px) */}
                  <td>
                    {hasFile ? (
                      <div
                        style={{
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'space-between',
                          gap: 'var(--space-2)',
                          height: 'var(--control-height, 40px)',
                          padding: '0 var(--space-3)',
                          backgroundColor: 'var(--color-surface-subtle)',
                          border: '1px solid var(--color-border)',
                          borderRadius: 'var(--radius-md)',
                          boxSizing: 'border-box',
                          width: '100%',
                        }}
                      >
                        <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)', minWidth: 0 }}>
                          <AssetImage slot={fileSlot} width={16} height={16} alt="" />
                          <span
                            title={sub.filename}
                            style={{
                              fontSize: '13px',
                              color: 'var(--color-text)',
                              overflow: 'hidden',
                              textOverflow: 'ellipsis',
                              whiteSpace: 'nowrap',
                            }}
                          >
                            {sub.filename}
                          </span>
                        </div>
                        <button
                          type="button"
                          onClick={() => assignmentService.downloadSubmission(sub)}
                          aria-label={`Download ${sub.filename}`}
                          title="Download"
                          style={{
                            background: 'none',
                            border: 'none',
                            padding: '4px',
                            cursor: 'pointer',
                            color: 'var(--color-text-muted)',
                            display: 'inline-flex',
                            alignItems: 'center',
                            flexShrink: 0,
                          }}
                        >
                          <AssetImage slot="ui-download" width={14} height={14} alt="Download" />
                        </button>
                      </div>
                    ) : (
                      <div
                        style={{
                          display: 'flex',
                          alignItems: 'center',
                          height: 'var(--control-height, 40px)',
                          padding: '0 var(--space-3)',
                          backgroundColor: 'var(--color-surface-subtle)',
                          border: '1px solid var(--color-border)',
                          borderRadius: 'var(--radius-md)',
                          boxSizing: 'border-box',
                          width: '100%',
                          color: 'var(--color-text-faint)',
                          fontSize: '13px',
                        }}
                      >
                        No file
                      </div>
                    )}
                  </td>

                  {/* Submitted at */}
                  <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                    {sub.submittedAt ? new Date(sub.submittedAt).toLocaleDateString('en-US', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }) : '—'}
                  </td>

                  {/* Score */}
                  <td>
                    <input
                      ref={(el) => (inputRefs.current[sub.username] = el)}
                      type="number"
                      step="0.01"
                      min="0"
                      max="10"
                      className="form-input"
                      style={{
                        width: '100%',
                        height: 'var(--control-height, 40px)',
                        boxSizing: 'border-box',
                        fontSize: '14px',
                        fontWeight: 600,
                      }}
                      value={form.grade ?? ''}
                      onChange={(e) => handleInputChange(sub.username, 'grade', e.target.value)}
                      disabled={!isPastDeadline || isMissing || isSaving}
                      placeholder="0.00"
                    />
                    {form.error && <FieldError message={form.error} />}
                  </td>

                  {/* Feedback */}
                  <td>
                    <input
                      type="text"
                      className="form-input"
                      style={{
                        width: '100%',
                        height: 'var(--control-height, 40px)',
                        boxSizing: 'border-box',
                        fontSize: '13px',
                      }}
                      value={form.feedback ?? ''}
                      onChange={(e) => handleInputChange(sub.username, 'feedback', e.target.value)}
                      disabled={!isPastDeadline || isMissing || isSaving}
                      placeholder="Optional feedback..."
                    />
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>

      {/* Sticky Bottom Bar with Save all & Unsaved count (FE-D-15, FE-PL-08) */}
      <div
        style={{
          position: 'sticky',
          bottom: 0,
          backgroundColor: 'var(--color-bg)',
          borderTop: '1px solid var(--color-border)',
          padding: 'var(--space-4) var(--space-6)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          zIndex: 20,
          marginTop: 'var(--space-6)',
          boxShadow: 'var(--shadow-md)',
          borderRadius: '0 0 var(--radius-lg) var(--radius-lg)',
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
          {hasUnsavedChanges ? (
            <span style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-accent)' }}>
              {changedUsernames.length} unsaved {changedUsernames.length === 1 ? 'change' : 'changes'}
            </span>
          ) : (
            <span style={{ fontSize: '13px', color: 'var(--color-text-muted)' }}>
              All changes saved
            </span>
          )}

          {summaryError && (
            <span
              style={{
                fontSize: '13px',
                fontWeight: 600,
                color: 'var(--color-danger)',
                marginLeft: 'var(--space-2)',
              }}
              role="alert"
            >
              • {summaryError}
            </span>
          )}
        </div>

        <button
          type="button"
          className="btn btn-primary"
          onClick={handleSaveAll}
          disabled={!isPastDeadline || !hasUnsavedChanges || isSaving}
          style={{ minWidth: '120px', height: 'var(--control-height, 40px)' }}
        >
          {isSaving ? <Loading size={16} label="Saving..." /> : 'Save all'}
        </button>
      </div>

      {/* Discard confirmation modal */}
      <ConfirmModal
        open={showDiscardModal}
        title="Discard unsaved grades?"
        message="You have unsaved grading changes. Are you sure you want to discard them and go back?"
        confirmLabel="Discard"
        cancelLabel="Cancel"
        danger
        onConfirm={() => {
          setShowDiscardModal(false)
          onBack()
        }}
        onCancel={() => setShowDiscardModal(false)}
      />
    </div>
  )
}
