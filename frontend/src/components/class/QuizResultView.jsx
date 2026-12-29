import { useState, useEffect, useRef } from 'react'
import { quizService } from '../../services/quizService.js'
import {
  formatAttemptScoreCell,
  formatCompactScore,
  formatDateTimeGmt7,
  getOptionReviewNote,
} from './quizResultAdapter.js'
import Loading from '../Loading.jsx'
import PageHeader from '../PageHeader.jsx'
import AssetImage from '../AssetImage.jsx'
import StatusBadge from '../StatusBadge.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'
import { getScoreTone, scoreToneVars } from '../../utils/scoreTone.js'

const OPTION_LABELS = ['A', 'B', 'C', 'D']

function mapQuizResultError(err, fallback) {
  const status = err?.status ?? err?.response?.status ?? null
  const code = String(err?.code || err?.errorCode || '').toUpperCase()
  if (status === 403 || code === 'FORBIDDEN') {
    return 'You do not have permission to view these quiz results.'
  }
  if (status === 404 || code === 'NOT_FOUND') {
    return 'Quiz results were not found.'
  }
  if (code === 'ERR_NETWORK' || code === 'ECONNABORTED' || (!status && err?.request)) {
    return 'Unable to reach the server. Please check your connection and try again.'
  }
  return fallback
}

function formatTimeTaken(startedAt, submittedAt) {
  if (!startedAt || !submittedAt) return '—'
  const diffSecs = Math.max(0, Math.floor((new Date(submittedAt) - new Date(startedAt)) / 1000))
  const m = Math.floor(diffSecs / 60)
  const s = diffSecs % 60
  if (m === 0) return `${s}s`
  return `${m}m ${s}s`
}

function QuestionBreakdownList({ questions, isTeacher = false }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }}>
      <h3 style={{ fontSize: '18px', fontWeight: 700, margin: 'var(--space-4) 0 0' }}>
        Question Breakdown
      </h3>
      {(questions || []).map((q, qIndex) => {
        const isCorrect = Boolean(q.correct)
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
              <StatusBadge status={isCorrect ? 'Correct' : 'Incorrect'} />
            </div>

            <h4 style={{ fontSize: '15px', fontWeight: 600, margin: '0 0 var(--space-3)' }}>
              {q.text}
            </h4>

            <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
              {(q.options || []).map((opt, oIdx) => {
                const isUserAnswer = q.selectedOptionId != null && opt.id === q.selectedOptionId
                const isCorrectAnswer = Boolean(opt.isCorrect)
                const positionLabel = OPTION_LABELS[oIdx] || String.fromCharCode(65 + oIdx)

                let optBg = 'transparent'
                let optBorder = 'var(--color-border)'
                const labelNote = getOptionReviewNote({
                  isUserAnswer,
                  isCorrectAnswer,
                  isCorrect,
                  isTeacher,
                })

                if (isCorrectAnswer) {
                  optBg = 'var(--color-success-bg)'
                  optBorder = 'var(--color-success-border)'
                } else if (isUserAnswer && !isCorrect) {
                  optBg = 'var(--color-danger-bg)'
                  optBorder = 'var(--color-danger-border)'
                }

                return (
                  <div
                    key={opt.id}
                    style={{
                      padding: '8px 12px',
                      borderRadius: 'var(--radius-sm)',
                      border: `1px solid ${optBorder}`,
                      backgroundColor: optBg,
                      fontSize: '14px',
                    }}
                  >
                    <span style={{ fontWeight: 600, marginRight: '6px' }}>{positionLabel}.</span>
                    <span>{opt.text}</span>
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
  )
}

/**
 * QuizResultView — ui-spec §6.7, FE-VIS-04.03, QZ-10.05 (mockup 07-results-student.png)
 * Wired strictly to GET /api/v1/attempts/{id} and GET /api/v1/quizzes/{id}/attempts.
 * Never infers review unlock from client clock; relies strictly on server `detailsUnlocked`.
 */
export default function QuizResultView({ quizId, attemptId = null, isTeacher, onBack }) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')
  const [retryCount, setRetryCount] = useState(0)
  const [quizTitle, setQuizTitle] = useState('')
  const [studentResult, setStudentResult] = useState(null)
  const [teacherAttempts, setTeacherAttempts] = useState([])
  const [selectedTeacherAttempt, setSelectedTeacherAttempt] = useState(null)
  const [selectedTeacherDetail, setSelectedTeacherDetail] = useState(null)
  const [detailLoading, setDetailLoading] = useState(false)
  const [showReview, setShowReview] = useState(false)
  const mountedRef = useRef(true)
  const detailRequestIdRef = useRef(0)
  const viewButtonsRef = useRef(new Map())
  const lastViewedIdRef = useRef(null)

  useEffect(() => {
    mountedRef.current = true
    return () => {
      mountedRef.current = false
    }
  }, [])

  useEffect(() => {
    let mounted = true
    detailRequestIdRef.current += 1
    const load = async () => {
      try {
        setLoading(true)
        setLoadError('')
        setSelectedTeacherAttempt(null)
        setSelectedTeacherDetail(null)
        setDetailLoading(false)
        setShowReview(false)
        if (isTeacher) {
          const [quiz, attempts] = await Promise.all([
            quizService.getQuizById(quizId),
            quizService.getTeacherAttempts(quizId),
          ])
          if (!mounted) return
          setQuizTitle(quiz.title || '')
          setTeacherAttempts(attempts || [])
        } else {
          const res = await quizService.getQuizResults(quizId, attemptId)
          if (!mounted) return
          setQuizTitle(res.quizTitle || '')
          setStudentResult(res)
        }
      } catch (err) {
        if (!mounted) return
        const message = mapQuizResultError(err, 'Failed to load quiz results.')
        setLoadError(message)
        if (isTeacher) setTeacherAttempts([])
        else setStudentResult(null)
        showToast({ type: 'error', message })
      } finally {
        if (mounted) setLoading(false)
      }
    }
    load()
    return () => {
      mounted = false
    }
  }, [quizId, attemptId, isTeacher, retryCount])

  // KT-004: back in the list, focus returns to the View button of the attempt that was open.
  useEffect(() => {
    if (selectedTeacherAttempt || lastViewedIdRef.current === null) return
    viewButtonsRef.current.get(lastViewedIdRef.current)?.focus()
    lastViewedIdRef.current = null
  }, [selectedTeacherAttempt])

  const handleInspectTeacherAttempt = async (att) => {
    if (!att || att.status !== 'SUBMITTED') return
    lastViewedIdRef.current = att.id
    const reqId = ++detailRequestIdRef.current
    try {
      setSelectedTeacherAttempt(att)
      setSelectedTeacherDetail(null)
      setDetailLoading(true)
      const detail = await quizService.getAttemptResult(att.id)
      if (!mountedRef.current || detailRequestIdRef.current !== reqId) return
      setSelectedTeacherDetail(detail)
    } catch (err) {
      if (!mountedRef.current || detailRequestIdRef.current !== reqId) return
      showToast({ type: 'error', message: mapQuizResultError(err, 'Failed to load attempt details.') })
      setSelectedTeacherAttempt(null)
    } finally {
      if (mountedRef.current && detailRequestIdRef.current === reqId) {
        setDetailLoading(false)
      }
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
      <div style={{ maxWidth: '800px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
        <PageHeader title={quizTitle ? `Results: ${quizTitle}` : STRINGS.quizzes.resultsTitle} onBack={onBack} />
        <div className="class-error-banner" role="alert">
          <p className="class-error-banner-text class-error-banner-text--with-image">
            <AssetImage slot="ui-warning" alt="" width={16} height={16} />
            {loadError}
          </p>
          <button type="button" className="btn btn-secondary" onClick={() => setRetryCount((n) => n + 1)}>
            {STRINGS.classes.retryBtn}
          </button>
        </div>
      </div>
    )
  }

  if (!isTeacher && !studentResult) {
    return (
      <div style={{ maxWidth: '800px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
        <PageHeader title={quizTitle ? `Results: ${quizTitle}` : STRINGS.quizzes.resultsTitle} onBack={onBack} />
        <div className="class-error-banner" role="alert">
          <p className="class-error-banner-text class-error-banner-text--with-image">
            <AssetImage slot="ui-warning" alt="" width={16} height={16} />
            Results could not be loaded.
          </p>
          <button type="button" className="btn btn-secondary" onClick={() => setRetryCount((n) => n + 1)}>
            {STRINGS.classes.retryBtn}
          </button>
        </div>
      </div>
    )
  }

  const activeResult = isTeacher ? selectedTeacherDetail : studentResult
  const score = activeResult?.score ?? null
  const scoreTone = getScoreTone(score, 10)
  const toneStyle = scoreToneVars(scoreTone)

  return (
    <div style={{ maxWidth: '800px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
      <PageHeader
        title={
          isTeacher && selectedTeacherAttempt
            ? `Results: ${selectedTeacherAttempt.displayName || selectedTeacherAttempt.username}`
            : `Results: ${quizTitle}`
        }
        onBack={
          isTeacher && selectedTeacherAttempt
            ? () => {
                detailRequestIdRef.current += 1
                setDetailLoading(false)
                setSelectedTeacherAttempt(null)
                setSelectedTeacherDetail(null)
              }
            : onBack
        }
      />

      {/* Student Result View (mockup 07) */}
      {!isTeacher && studentResult && (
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
              {formatCompactScore(score)}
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
                  {studentResult.correctCount} / {studentResult.totalQuestions}
                </div>
              </div>

              <div>
                <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: '2px' }}>
                  Time taken
                </div>
                <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--color-text)' }}>
                  {formatTimeTaken(studentResult.startedAt, studentResult.submittedAt)}
                </div>
              </div>

              <div>
                <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: '2px' }}>
                  Submitted at (GMT+7)
                </div>
                <div style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text)' }}>
                  {formatDateTimeGmt7(studentResult.submittedAt)}
                </div>
              </div>
            </div>

            {/* Review answers button — strictly governed by server detailsUnlocked */}
            <div>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShowReview(!showReview)}
                disabled={!studentResult.isDetailedAnswersUnlocked}
                style={{
                  padding: '8px 24px',
                  fontWeight: 600,
                  opacity: studentResult.isDetailedAnswersUnlocked ? 1 : 0.6,
                }}
              >
                {showReview ? 'Hide answers' : 'Review answers'}
              </button>
              {!studentResult.isDetailedAnswersUnlocked && (
                <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginTop: '8px' }}>
                  {STRINGS.quizzes.reviewLockedNotice}
                </div>
              )}
            </div>
          </div>

          {/* Detailed Question Review List when unlocked by server and opened */}
          {studentResult.isDetailedAnswersUnlocked && showReview && (
            <QuestionBreakdownList questions={studentResult.questions} isTeacher={false} />
          )}
        </div>
      )}

      {/* Teacher View: Individual Submitted Attempt Breakdown */}
      {isTeacher && selectedTeacherAttempt && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-6)' }}>
          {detailLoading ? (
            <div style={{ textAlign: 'center', padding: '60px 0' }}>
              <Loading label={STRINGS.common.loading} size={24} />
            </div>
          ) : (
            selectedTeacherDetail && (
              <>
                <div
                  style={{
                    padding: 'var(--space-6)',
                    backgroundColor: 'var(--color-surface-subtle)',
                    border: '1px solid var(--color-border)',
                    borderRadius: 'var(--radius-lg)',
                    display: 'grid',
                    gridTemplateColumns: 'repeat(4, 1fr)',
                    gap: 'var(--space-4)',
                    textAlign: 'center',
                  }}
                >
                  <div>
                    <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: '2px' }}>
                      Score
                    </div>
                    <div style={{ fontSize: '20px', fontWeight: 800, color: toneStyle.color }}>
                      {formatCompactScore(selectedTeacherDetail.score)} / 10
                    </div>
                  </div>
                  <div>
                    <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: '2px' }}>
                      Correct answers
                    </div>
                    <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--color-text)' }}>
                      {selectedTeacherDetail.correctCount} / {selectedTeacherDetail.totalQuestions}
                    </div>
                  </div>
                  <div>
                    <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: '2px' }}>
                      Time taken
                    </div>
                    <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--color-text)' }}>
                      {formatTimeTaken(selectedTeacherDetail.startedAt, selectedTeacherDetail.submittedAt)}
                    </div>
                  </div>
                  <div>
                    <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: '2px' }}>
                      Submitted at (GMT+7)
                    </div>
                    <div style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text)' }}>
                      {formatDateTimeGmt7(selectedTeacherDetail.submittedAt)}
                    </div>
                  </div>
                </div>

                {selectedTeacherDetail.isDetailedAnswersUnlocked && (
                  <QuestionBreakdownList questions={selectedTeacherDetail.questions} isTeacher />
                )}
              </>
            )
          )}
        </div>
      )}

      {/* Teacher View: All Student Attempts */}
      {isTeacher && !selectedTeacherAttempt && (
        <div className="table-card">
          <table className="data-table">
            <thead>
              <tr>
                <th>Student</th>
                <th>Username</th>
                <th>Status</th>
                <th>Score</th>
                <th>Time taken</th>
                <th style={{ whiteSpace: 'normal' }}>Submitted at (GMT+7)</th>
                <th>
                  <span className="visually-hidden">{STRINGS.common.actions}</span>
                </th>
              </tr>
            </thead>
            <tbody>
              {teacherAttempts.length === 0 ? (
                <tr>
                  <td colSpan={7} style={{ textAlign: 'center', padding: '32px', color: 'var(--color-text-muted)' }}>
                    No attempts submitted yet.
                  </td>
                </tr>
              ) : (
                teacherAttempts.map((att) => {
                  const isSubmitted = att.status === 'SUBMITTED'
                  return (
                    <tr
                      key={att.id}
                      onClick={() => isSubmitted && handleInspectTeacherAttempt(att)}
                      style={{ cursor: isSubmitted ? 'pointer' : 'default' }}
                      title={isSubmitted ? 'Click to inspect answers' : undefined}
                    >
                      <td style={{ fontWeight: 600, minWidth: '120px', overflowWrap: 'anywhere' }}>{att.displayName || att.username}</td>
                      <td style={{ minWidth: '130px', overflowWrap: 'anywhere', color: 'var(--color-text-muted)', fontFamily: 'var(--font-mono)', fontSize: '13px' }}>
                        {att.username}
                      </td>
                      <td>
                        <StatusBadge status={att.status.replace('_', ' ')} />
                      </td>
                      <td style={{ fontWeight: 700, color: 'var(--color-accent)' }}>
                        {formatAttemptScoreCell(att)}
                      </td>
                      <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                        {formatTimeTaken(att.startedAt, att.submittedAt)}
                      </td>
                      <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                        {formatDateTimeGmt7(att.submittedAt)}
                      </td>
                      <td>
                        {isSubmitted && (
                          <button
                            ref={(el) => {
                              if (el) viewButtonsRef.current.set(att.id, el)
                              else viewButtonsRef.current.delete(att.id)
                            }}
                            type="button"
                            className="btn btn-secondary"
                            aria-label={STRINGS.quizzes.viewAttemptLabel.replace('{name}', () => att.displayName || att.username)}
                            onClick={(event) => {
                              event.stopPropagation()
                              handleInspectTeacherAttempt(att)
                            }}
                            style={{ fontSize: '13px', padding: '4px 10px' }}
                          >
                            {STRINGS.quizzes.viewAttemptBtn}
                          </button>
                        )}
                      </td>
                    </tr>
                  )
                })
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
