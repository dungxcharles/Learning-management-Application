import { useState, useEffect } from 'react'
import { assignmentService } from '../../services/assignmentService.js'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

/**
 * AssignmentGradingView — ui-spec §6.2, FE-AS-02
 * Teacher view to inspect and grade student assignment submissions.
 * Locked before deadline (Spec AS-06).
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

      // Initialize form state
      const initial = {}
      subsData.forEach((s) => {
        initial[s.username] = {
          grade: s.grade !== null ? s.grade.toString() : '',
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
    if (!form || !form.grade.trim()) {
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

    // Check decimal places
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
        feedback: form.feedback,
      })
      showToast({ type: 'success', message: 'Grade saved successfully.' })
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
    <div style={{ maxWidth: '900px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
      <button
        type="button"
        className="btn btn-secondary"
        onClick={onBack}
        style={{ marginBottom: 'var(--space-4)', fontSize: '13px' }}
      >
        ← Back to Assignments
      </button>

      <div className="content-card" style={{ marginBottom: 'var(--space-6)' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, margin: '0 0 var(--space-2)', color: 'var(--color-text)' }}>
          {assignment.title}
        </h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-muted)', margin: '0 0 var(--space-3)', lineHeight: 1.5 }}>
          {assignment.instructions}
        </p>
        <div style={{ fontSize: '13px', color: 'var(--color-text-faint)' }}>
          Deadline: {new Date(assignment.deadline).toLocaleString('en-US')}
        </div>
      </div>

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

      <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }}>
        <h3 style={{ fontSize: '18px', fontWeight: 700, margin: '0 0 var(--space-2)', color: 'var(--color-text)' }}>
          Student Submissions ({submissions.length})
        </h3>

        {submissions.map((sub) => {
          const form = gradeForms[sub.username] || {}
          const statusLower = sub.status.toLowerCase().replace('_', '')
          const badgeClass = `badge-${statusLower}`

          return (
            <div key={sub.username} className="content-card" style={{ padding: 'var(--space-6)' }}>
              <div
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  marginBottom: 'var(--space-4)',
                }}
              >
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                    <span style={{ fontSize: '16px', fontWeight: 700, color: 'var(--color-text)' }}>
                      {sub.displayName}
                    </span>
                    <span style={{ fontSize: '13px', color: 'var(--color-text-faint)' }}>
                      ({sub.username})
                    </span>
                    <span className={`badge ${badgeClass}`}>{sub.status.replace('_', ' ')}</span>
                  </div>
                  {sub.submittedAt && (
                    <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginTop: '2px' }}>
                      Submitted: {new Date(sub.submittedAt).toLocaleString('en-US')}
                    </div>
                  )}
                </div>

                {sub.filename && sub.filename !== 'Missing' && (
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => assignmentService.downloadSubmission(sub)}
                    style={{ fontSize: '13px', padding: '6px 12px' }}
                  >
                    Download ({sub.filename})
                  </button>
                )}
              </div>

              {/* Grading Input Area */}
              <div
                style={{
                  paddingTop: 'var(--space-4)',
                  borderTop: '1px solid var(--color-border)',
                  display: 'grid',
                  gridTemplateColumns: '140px 1fr auto',
                  gap: 'var(--space-4)',
                  alignItems: 'flex-start',
                }}
              >
                <div>
                  <label className="form-label" style={{ fontSize: '12px' }}>
                    {STRINGS.assignments.gradeLabel}
                  </label>
                  <input
                    type="number"
                    step="0.01"
                    min="0"
                    max="10"
                    placeholder="0.00"
                    className="form-input"
                    value={form.grade ?? ''}
                    disabled={!isPastDeadline || form.loading}
                    onChange={(e) => handleInputChange(sub.username, 'grade', e.target.value)}
                  />
                </div>

                <div>
                  <label className="form-label" style={{ fontSize: '12px' }}>
                    {STRINGS.assignments.feedbackLabel}
                  </label>
                  <input
                    type="text"
                    placeholder="Feedback for student..."
                    className="form-input"
                    value={form.feedback ?? ''}
                    disabled={!isPastDeadline || form.loading}
                    onChange={(e) => handleInputChange(sub.username, 'feedback', e.target.value)}
                  />
                  <FieldError message={form.error} />
                </div>

                <div style={{ paddingTop: '22px' }}>
                  <button
                    type="button"
                    className="btn btn-primary"
                    disabled={!isPastDeadline || form.loading}
                    onClick={() => handleSaveGrade(sub.username)}
                    style={{ fontSize: '13px' }}
                  >
                    {form.loading ? <Loading label="" size={14} /> : STRINGS.assignments.saveGradeBtn}
                  </button>
                </div>
              </div>
            </div>
          )
        })}
      </div>
    </div>
  )
}
