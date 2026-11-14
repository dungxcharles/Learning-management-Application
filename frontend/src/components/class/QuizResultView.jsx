import { useState, useEffect } from 'react'
import { quizService } from '../../services/quizService.js'
import Loading from '../Loading.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

/**
 * QuizResultView — ui-spec §6.2, FE-QZ-03
 * Shows score summary and (if deadline + 5s has passed) question review.
 */
export default function QuizResultView({ quizId, isTeacher, onBack }) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(true)
  const [resultData, setResultData] = useState(null)
  const [teacherAttempts, setTeacherAttempts] = useState([])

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

  return (
    <div style={{ maxWidth: '800px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          marginBottom: 'var(--space-6)',
        }}
      >
        <div>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={onBack}
            style={{ marginBottom: 'var(--space-3)', fontSize: '13px' }}
          >
            ← Back to Quizzes
          </button>
          <h2 style={{ fontSize: '24px', fontWeight: 700, margin: 0, color: 'var(--color-text)' }}>
            {STRINGS.quizzes.resultsTitle}: {quiz.title}
          </h2>
        </div>
      </div>

      {/* Student Result View */}
      {!isTeacher && attempt && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-6)' }}>
          {/* Summary Score Card */}
          <div
            className="content-card"
            style={{
              textAlign: 'center',
              padding: 'var(--space-8)',
              backgroundColor: 'var(--color-accent-tint)',
              border: '1px solid var(--color-accent)',
            }}
          >
            <div style={{ fontSize: '14px', color: 'var(--color-text-muted)', marginBottom: 'var(--space-2)' }}>
              Your Final Score
            </div>
            <div
              style={{
                fontSize: '48px',
                fontWeight: 800,
                color: 'var(--color-accent-hover)',
                letterSpacing: '-0.02em',
                lineHeight: 1,
                marginBottom: 'var(--space-2)',
              }}
            >
              {score !== null ? Number(score).toFixed(2) : '—'}
              <span style={{ fontSize: '20px', color: 'var(--color-text-muted)', fontWeight: 500 }}>
                {' '}/ 10.00
              </span>
            </div>
            <div style={{ fontSize: '15px', color: 'var(--color-text)', fontWeight: 500 }}>
              {correctCount} of {totalQuestions} questions correct
            </div>
          </div>

          {/* Question Breakdown or Locked Notice */}
          {isDetailedAnswersUnlocked ? (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }}>
              <h3 style={{ fontSize: '18px', fontWeight: 700, margin: 'var(--space-2) 0', color: 'var(--color-text)' }}>
                Detailed Question Review
              </h3>

              {quiz.questions.map((q, qIndex) => {
                const studentAns = attempt.answers?.[q.id]
                const isCorrect = studentAns === q.correctIndex

                return (
                  <div
                    key={q.id}
                    className="content-card"
                    style={{
                      borderLeft: '4px solid',
                      borderLeftColor: isCorrect ? 'var(--color-success)' : 'var(--color-danger)',
                    }}
                  >
                    <div
                      style={{
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'space-between',
                        marginBottom: 'var(--space-3)',
                      }}
                    >
                      <span style={{ fontWeight: 600, fontSize: '15px' }}>
                        Question {qIndex + 1}
                      </span>
                      <span
                        className={`badge ${isCorrect ? 'badge-graded' : 'badge-missing'}`}
                      >
                        {isCorrect ? 'Correct' : 'Incorrect'}
                      </span>
                    </div>

                    <p style={{ fontSize: '15px', color: 'var(--color-text)', margin: '0 0 var(--space-4)' }}>
                      {q.text}
                    </p>

                    <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
                      {q.options.map((opt, optIndex) => {
                        const isStudentChoice = studentAns === optIndex
                        const isCorrectOption = q.correctIndex === optIndex

                        let bg = 'var(--color-surface)'
                        let border = 'var(--color-border)'
                        let color = 'var(--color-text)'

                        if (isCorrectOption) {
                          bg = 'var(--color-success-bg)'
                          border = 'var(--color-success-border)'
                          color = 'var(--color-success)'
                        } else if (isStudentChoice && !isCorrect) {
                          bg = 'var(--color-danger-bg)'
                          border = 'var(--color-danger-border)'
                          color = 'var(--color-danger)'
                        }

                        return (
                          <div
                            key={optIndex}
                            style={{
                              padding: '10px 14px',
                              borderRadius: 'var(--radius-sm)',
                              border: `1px solid ${border}`,
                              backgroundColor: bg,
                              color,
                              fontSize: '14px',
                              fontWeight: (isStudentChoice || isCorrectOption) ? 600 : 400,
                              display: 'flex',
                              justifyContent: 'space-between',
                            }}
                          >
                            <span>{opt}</span>
                            <span>
                              {isStudentChoice && isCorrectOption && ' (Your answer - Correct)'}
                              {isStudentChoice && !isCorrectOption && ' (Your answer - Incorrect)'}
                              {!isStudentChoice && isCorrectOption && ' (Correct answer)'}
                            </span>
                          </div>
                        )
                      })}
                    </div>
                  </div>
                )
              })}
            </div>
          ) : (
            <div
              className="content-card"
              style={{
                textAlign: 'center',
                padding: 'var(--space-8)',
                color: 'var(--color-text-muted)',
              }}
            >
              <p style={{ margin: 0, fontSize: '15px' }}>
                {STRINGS.quizzes.reviewLockedNotice}
              </p>
            </div>
          )}
        </div>
      )}

      {/* Teacher View: List of Attempts */}
      {isTeacher && (
        <div className="content-card">
          <h3 style={{ fontSize: '18px', fontWeight: 700, margin: '0 0 var(--space-4)', color: 'var(--color-text)' }}>
            Student Submissions ({teacherAttempts.length})
          </h3>

          {teacherAttempts.length === 0 ? (
            <p style={{ color: 'var(--color-text-muted)', margin: 0 }}>No students have submitted this quiz yet.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
              {teacherAttempts.map((att) => (
                <div
                  key={att.id}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    padding: 'var(--space-3) var(--space-4)',
                    backgroundColor: 'var(--color-surface)',
                    borderRadius: 'var(--radius-sm)',
                  }}
                >
                  <div>
                    <div style={{ fontWeight: 600, fontSize: '15px', color: 'var(--color-text)' }}>
                      {att.displayName}
                    </div>
                    <div style={{ fontSize: '12px', color: 'var(--color-text-muted)' }}>
                      {att.username} • Submitted: {new Date(att.submittedAt).toLocaleString('en-US')}
                    </div>
                  </div>

                  <div style={{ textAlign: 'right' }}>
                    <span
                      style={{
                        fontSize: '18px',
                        fontWeight: 700,
                        color: 'var(--color-accent-hover)',
                      }}
                    >
                      {att.score !== null ? Number(att.score).toFixed(2) : '—'}
                    </span>
                    <span style={{ fontSize: '13px', color: 'var(--color-text-muted)' }}> / 10.00</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  )
}
