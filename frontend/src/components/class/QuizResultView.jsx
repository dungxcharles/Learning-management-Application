import { useState, useEffect } from 'react'
import { quizService } from '../../services/quizService.js'
import Loading from '../Loading.jsx'
import PageHeader from '../PageHeader.jsx'
import AssetImage from '../AssetImage.jsx'
import StatusBadge from '../StatusBadge.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'
import { getScoreTone, scoreToneVars } from '../../utils/scoreTone.js'

function formatTimeTaken(startedAt, submittedAt) {
  if (!startedAt || !submittedAt) return '—'
  const diffSecs = Math.max(0, Math.floor((new Date(submittedAt) - new Date(startedAt)) / 1000))
  const m = Math.floor(diffSecs / 60)
  const s = diffSecs % 60
  if (m === 0) return `${s}s`
  return `${m}m ${s}s`
}

/**
 * QuizResultView — ui-spec §6.7, FE-VIS-04.03 (mockup 07-results-student.png)
 * Success banner with score, Time taken, and Review answers lock/unlock.
 */
export default function QuizResultView({ quizId, isTeacher, onBack }) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(true)
  const [resultData, setResultData] = useState(null)
  const [teacherAttempts, setTeacherAttempts] = useState([])
  const [showReview, setShowReview] = useState(false)

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true)
        if (isTeacher) {
          const [quiz, attempts] = await Promise.all([
            quizService.getQuizById(quizId),
            quizService.getTeacherAttempts(quizId),
          ])
          setResultData({ quiz })
          setTeacherAttempts(attempts)
        } else {
          const res = await quizService.getQuizResults(quizId)
          setResultData(res)
        }
      } catch (err) {
        showToast({ type: 'error', message: err.message || 'Failed to load results.' })
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [quizId, isTeacher])

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '80px 0' }}>
        <Loading label={STRINGS.common.loading} size={24} />
      </div>
    )
  }

  if (!resultData) return null

  const { quiz, attempt, score, correctCount, totalQuestions, isDetailedAnswersUnlocked } = resultData
  const scoreTone = getScoreTone(score, 10)
  const toneStyle = scoreToneVars(scoreTone)

  return (
    <div style={{ maxWidth: '800px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
      <PageHeader
        title={`Results: ${quiz.title}`}
        onBack={onBack}
      />

      {/* Student Result View (mockup 07) */}
      {!isTeacher && attempt && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-6)' }}>
          {/* Neutral Completed Banner */}
          <div
            style={{
              padding: 'var(--space-8)',
              backgroundColor: 'var(--color-surface-subtle)',
              border: '1px solid var(--color-border)',
              borderRadius: 'var(--radius-lg)',
              textAlign: 'center',
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              boxShadow: 'var(--shadow-sm)',
            }}
          >
            <div style={{ marginBottom: 'var(--space-3)' }}>
              <AssetImage slot="ui-check-circle" width={48} height={48} alt="" />
            </div>

            <h2 style={{ fontSize: '22px', fontWeight: 700, color: 'var(--color-text)', margin: '0 0 var(--space-4)' }}>
              You have completed the quiz!
            </h2>

            {/* Large Score with Color-Coded Tone */}
            <div
              style={{
                fontSize: '56px',
                fontWeight: 800,
                color: toneStyle.color,
                lineHeight: 1,
                letterSpacing: '-0.02em',
                marginBottom: 'var(--space-6)',
              }}
            >
              {typeof score === 'number' ? score.toFixed(2) : score}
              <span style={{ fontSize: '24px', fontWeight: 600, color: 'var(--color-text-muted)' }}>
                {' '}/ 10
              </span>
            </div>

            {/* Metrics Row */}
            <div
              style={{
                display: 'grid',
                gridTemplateColumns: 'repeat(3, 1fr)',
                gap: 'var(--space-4)',
                width: '100%',
                maxWidth: '540px',
                paddingTop: 'var(--space-4)',
                borderTop: '1px solid var(--color-border)',
                marginBottom: 'var(--space-6)',
              }}
            >
              <div>
                <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: '2px' }}>
                  Correct answers
                </div>
                <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--color-text)' }}>
                  {correctCount} / {totalQuestions}
                </div>
              </div>

              <div>
                <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: '2px' }}>
                  Time taken
                </div>
                <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--color-text)' }}>
                  {formatTimeTaken(attempt.startedAt, attempt.submittedAt)}
                </div>
              </div>

              <div>
                <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: '2px' }}>
                  Submitted at
                </div>
                <div style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text)' }}>
                  {attempt.submittedAt ? new Date(attempt.submittedAt).toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' }) : '—'}
                </div>
              </div>
            </div>

            {/* Review answers button */}
            <div>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShowReview(!showReview)}
                disabled={!isDetailedAnswersUnlocked}
                style={{
                  padding: '8px 24px',
                  fontWeight: 600,
                  opacity: isDetailedAnswersUnlocked ? 1 : 0.6,
                }}
              >
                {showReview ? 'Hide answers' : 'Review answers'}
              </button>
              {!isDetailedAnswersUnlocked && (
                <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginTop: '8px' }}>
                  {STRINGS.quizzes.reviewLockedNotice}
                </div>
              )}
            </div>
          </div>

          {/* Detailed Question Review List when unlocked and opened */}
          {isDetailedAnswersUnlocked && showReview && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }}>
              <h3 style={{ fontSize: '18px', fontWeight: 700, margin: 'var(--space-4) 0 0' }}>
                Question Breakdown
              </h3>
              {quiz.questions.map((q, qIndex) => {
                const userChoice = attempt.answers?.[q.id]
                const isCorrect = userChoice === q.correctIndex

                return (
                  <div
                    key={q.id}
                    className="content-card"
                    style={{
                      borderLeft: '4px solid',
                      borderLeftColor: isCorrect ? 'var(--color-success)' : 'var(--color-danger)',
                    }}
                  >
                    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 'var(--space-2)' }}>
                      <span style={{ fontSize: '13px', fontWeight: 700, color: 'var(--color-text-muted)' }}>
                        Question {qIndex + 1}
                      </span>
                      <StatusBadge status={isCorrect ? 'Completed' : 'Missing'} />
                    </div>

                    <h4 style={{ fontSize: '15px', fontWeight: 600, margin: '0 0 var(--space-3)' }}>
                      {q.text}
                    </h4>

                    <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
                      {q.options.map((opt, oIdx) => {
                        const isUserAnswer = userChoice === oIdx
                        const isCorrectAnswer = q.correctIndex === oIdx

                        let optBg = 'transparent'
                        let optBorder = 'var(--color-border)'
                        let labelNote = ''

                        if (isCorrectAnswer) {
                          optBg = 'var(--color-success-bg)'
                          optBorder = 'var(--color-success-border)'
                          labelNote = ' (Correct answer)'
                        } else if (isUserAnswer && !isCorrect) {
                          optBg = 'var(--color-danger-bg)'
                          optBorder = 'var(--color-danger-border)'
                          labelNote = ' (Your answer - Incorrect)'
                        }

                        return (
                          <div
                            key={oIdx}
                            style={{
                              padding: '8px 12px',
                              borderRadius: 'var(--radius-sm)',
                              border: `1px solid ${optBorder}`,
                              backgroundColor: optBg,
                              fontSize: '14px',
                            }}
                          >
                            <span>{opt}</span>
                            {labelNote && (
                              <strong style={{ fontSize: '12px', marginLeft: '6px' }}>{labelNote}</strong>
                            )}
                          </div>
                        )
                      })}
                    </div>
                  </div>
                )
              })}
            </div>
          )}
        </div>
      )}

      {/* Teacher View: All Student Attempts */}
      {isTeacher && (
        <div className="table-card">
          <table className="data-table">
            <thead>
              <tr>
                <th>Student</th>
                <th>Username</th>
                <th>Status</th>
                <th>Score</th>
                <th>Time taken</th>
                <th>Submitted at</th>
              </tr>
            </thead>
            <tbody>
              {teacherAttempts.length === 0 ? (
                <tr>
                  <td colSpan={6} style={{ textAlign: 'center', padding: '32px', color: 'var(--color-text-muted)' }}>
                    No attempts submitted yet.
                  </td>
                </tr>
              ) : (
                teacherAttempts.map((att) => (
                  <tr key={att.id}>
                    <td style={{ fontWeight: 600 }}>{att.displayName || att.username}</td>
                    <td style={{ color: 'var(--color-text-muted)', fontFamily: 'var(--font-mono)', fontSize: '13px' }}>
                      {att.username}
                    </td>
                    <td>
                      <StatusBadge status={att.status.replace('_', ' ')} />
                    </td>
                    <td style={{ fontWeight: 700, color: 'var(--color-accent)' }}>
                      {att.score !== null ? Number(att.score).toFixed(2) : '—'}
                    </td>
                    <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                      {formatTimeTaken(att.startedAt, att.submittedAt)}
                    </td>
                    <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                      {att.submittedAt ? new Date(att.submittedAt).toLocaleString('en-US') : '—'}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
