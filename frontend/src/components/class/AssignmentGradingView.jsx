import { useState, useEffect } from 'react'
import { assignmentService } from '../../services/assignmentService.js'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import PageHeader from '../PageHeader.jsx'
import FileChip from '../FileChip.jsx'
import StatusBadge from '../StatusBadge.jsx'
import AssetImage from '../AssetImage.jsx'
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
 * AssignmentGradingView — ui-spec §6.7, FE-VIS-03.04 (mockup 06-grading-teacher.png)
 * Teacher view to grade submissions in a clean data table layout.
 */
export default function AssignmentGradingView({ assignmentId, onBack }) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(true)
  const [assignment, setAssignment] = useState(null)
  const [submissions, setSubmissions] = useState([])

  // Local editing grades: { [username]: { grade: string, feedback: string, loading: boolean, error: string } }
  const [gradeForms, setGradeForms] = useState({})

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
          loading: false,
          error: '',
        }
      })
      setGradeForms(initial)
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Failed to load submissions.' })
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
  }

  const handleSaveGrade = async (username) => {
    const form = gradeForms[username]
    if (!form || form.grade === '') {
      setGradeForms((prev) => ({
        ...prev,
        [username]: { ...prev[username], error: 'Please enter a grade.' },
      }))
      return
    }

    const num = Number(form.grade)
    if (isNaN(num) || num < 0 || num > 10) {
      setGradeForms((prev) => ({
        ...prev,
        [username]: { ...prev[username], error: STRINGS.assignments.errors.gradeRangeInvalid },
      }))
      return
    }

    const dec = (form.grade.split('.')[1] || '').length
    if (dec > 2) {
      setGradeForms((prev) => ({
        ...prev,
        [username]: { ...prev[username], error: 'At most 2 decimal places allowed.' },
      }))
      return
    }

    setGradeForms((prev) => ({
      ...prev,
      [username]: { ...prev[username], loading: true, error: '' },
    }))

    try {
      await assignmentService.gradeSubmission(assignmentId, username, {
        grade: num,
        feedback: form.feedback || '',
      })
      showToast({ type: 'success', message: STRINGS.assignments.gradingSuccess })
      loadData()
    } catch (err) {
      setGradeForms((prev) => ({
        ...prev,
        [username]: { ...prev[username], error: err.message || 'Failed to save grade.' },
      }))
    } finally {
      setGradeForms((prev) => ({
        ...prev,
        [username]: { ...prev[username], loading: false },
      }))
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
        onBack={onBack}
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
        <table className="data-table">
          <thead>
            <tr>
              <th>Student</th>
              <th>Status</th>
              <th>File</th>
              <th>Submitted at</th>
              <th style={{ width: '120px' }}>Score (0-10)</th>
              <th>Feedback</th>
              <th style={{ textAlign: 'right' }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {submissions.map((sub) => {
              const form = gradeForms[sub.username] || {}
              const isMissing = sub.status === 'MISSING'

              return (
                <tr key={sub.username}>
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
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
                        }}
                      >
                        {getStudentInitials(sub.displayName)}
                      </div>
                      <div>
                        <div style={{ fontWeight: 600 }}>{sub.displayName}</div>
                        <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', fontFamily: 'var(--font-mono)' }}>
                          {sub.username}
                        </div>
                      </div>
                    </div>
                  </td>

                  <td>
                    <StatusBadge status={sub.status.replace('_', ' ')} />
                  </td>

                  <td>
                    {sub.filename && sub.filename !== 'Missing' ? (
                      <FileChip
                        filename={sub.filename}
                        onDownload={() => assignmentService.downloadSubmission(sub)}
                      />
                    ) : (
                      <span style={{ color: 'var(--color-text-faint)', fontSize: '13px' }}>—</span>
                    )}
                  </td>

                  <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                    {sub.submittedAt ? new Date(sub.submittedAt).toLocaleString('en-US') : '—'}
                  </td>

                  <td>
                    <input
                      type="number"
                      step="0.01"
                      min="0"
                      max="10"
                      className="form-input"
                      style={{ width: '90px', padding: '6px 8px', fontSize: '13px' }}
                      value={form.grade ?? ''}
                      onChange={(e) => handleInputChange(sub.username, 'grade', e.target.value)}
                      disabled={!isPastDeadline || form.loading}
                      placeholder="0 - 10"
                    />
                    {form.error && <FieldError message={form.error} />}
                  </td>

                  <td>
                    <input
                      type="text"
                      className="form-input"
                      style={{ padding: '6px 8px', fontSize: '13px' }}
                      value={form.feedback ?? ''}
                      onChange={(e) => handleInputChange(sub.username, 'feedback', e.target.value)}
                      disabled={!isPastDeadline || form.loading}
                      placeholder="Optional feedback..."
                    />
                  </td>

                  <td style={{ textAlign: 'right' }}>
                    <button
                      type="button"
                      className="btn btn-primary"
                      style={{ padding: '6px 12px', fontSize: '13px' }}
                      onClick={() => handleSaveGrade(sub.username)}
                      disabled={!isPastDeadline || form.loading}
                    >
                      {form.loading ? <Loading size={14} label="" /> : 'Save'}
                    </button>
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>
    </div>
  )
}
