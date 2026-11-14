import { useState, useEffect, useRef } from 'react'
import { quizService } from '../../services/quizService.js'
import AssetImage from '../AssetImage.jsx'
import Loading from '../Loading.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

/**
 * QuizTakeView — ui-spec §6.2, §6.4, FE-QZ-02
 * Student quiz attempt interface with countdown timer, autosave, and auto-collection.
 */
export default function QuizTakeView({ quizId, onFinished, onCancel }) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(true)
  const [quiz, setQuiz] = useState(null)
  const [attempt, setAttempt] = useState(null)
  const [answers, setAnswers] = useState({})

  // Autosave status: 'idle' | 'saving' | 'saved'
  const [saveStatus, setSaveStatus] = useState('idle')
  const [secondsRemaining, setSecondsRemaining] = useState(null)
  const [isTimesUp, setIsTimesUp] = useState(false)
  const [showSubmitModal, setShowSubmitModal] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  const isCollectedRef = useRef(false)

  // Load quiz and attempt
  useEffect(() => {
    let mounted = true
    const init = async () => {
      try {
        setLoading(true)
        const res = await quizService.startAttempt(quizId)
        if (!mounted) return
        setQuiz(res.quiz)
        setAttempt(res.attempt)
        setAnswers(res.attempt.answers || {})

        // Calculate timer
        const started = new Date(res.attempt.startedAt).getTime()
        const limitMs = res.quiz.timeLimit * 60 * 1000
        const deadline = new Date(res.quiz.deadline).getTime()
        const effectiveEnd = Math.min(started + limitMs, deadline)
        const diffSecs = Math.max(0, Math.floor((effectiveEnd - Date.now()) / 1000))

        setSecondsRemaining(diffSecs)
        if (diffSecs <= 0) {
          setIsTimesUp(true)
        }
      } catch (err) {
        showToast({ type: 'error', message: err.message || 'Cannot start quiz.' })
        onCancel?.()
      } finally {
        if (mounted) setLoading(false)
      }
    }
    init()
    return () => {
      mounted = false
    }
  }, [quizId])

  // Countdown timer
  useEffect(() => {
    if (secondsRemaining === null || isTimesUp || submitting) return

    if (secondsRemaining <= 0) {
      handleTimeOut()
      return
    }

    const timer = setInterval(() => {
      setSecondsRemaining((prev) => {
        if (prev <= 1) {
          clearInterval(timer)
          handleTimeOut()
          return 0
        }
        return prev - 1
      })
    }, 1000)

    return () => clearInterval(timer)
  }, [secondsRemaining, isTimesUp, submitting])

  const handleTimeOut = async () => {
    if (isCollectedRef.current) return
    isCollectedRef.current = true
    setIsTimesUp(true)
    setSubmitting(true)

    // Collect quiz automatically
    try {
      await quizService.submitAttempt(quizId, answers)
      showToast({ type: 'info', message: STRINGS.quizzes.timesUpMessage })
      setTimeout(() => {
        onFinished?.(quizId)
      }, 1200)
    } catch {
      onFinished?.(quizId)
    }
  }

  const handleOptionSelect = async (questionId, optionIndex) => {
    if (isTimesUp || submitting) return

    const newAnswers = { ...answers, [questionId]: optionIndex }
    setAnswers(newAnswers)
    setSaveStatus('saving')

    try {
      await quizService.saveAnswer(quizId, questionId, optionIndex)
      setSaveStatus('saved')
    } catch {
      setSaveStatus('idle')
    }
  }

  const handleSubmitClick = () => {
    if (!quiz) return
    const total = quiz.questions.length
    const answeredCount = Object.keys(answers).length
    const unanswered = total - answeredCount

    if (unanswered > 0) {
      setShowSubmitModal(true)
    } else {
      doSubmit()
    }
  }

  const doSubmit = async () => {
    setSubmitting(true)
    try {
      await quizService.submitAttempt(quizId, answers)
      showToast({ type: 'success', message: 'Quiz submitted successfully!' })
      setShowSubmitModal(false)
      onFinished?.(quizId)
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Failed to submit quiz.' })
    } finally {
      setSubmitting(false)
    }
  }

  const formatTimer = (secs) => {
    if (secs === null || secs < 0) return '00:00'
    const m = Math.floor(secs / 60)
    const s = secs % 60
    return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '80px 0' }}>
        <Loading label="Preparing quiz..." size={24} />
      </div>
    )
  }

  if (!quiz) return null

  const unansweredCount = quiz.questions.length - Object.keys(answers).length

  return (
    <div style={{ maxWidth: '800px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
      {/* Sticky Quiz Header with Countdown & Autosave Indicator */}
      <div
        style={{
          position: 'sticky',
          top: '60px',
          zIndex: 50,
          backgroundColor: 'var(--color-bg)',
          borderRadius: 'var(--radius-lg)',
          border: '1px solid var(--color-border)',
          padding: 'var(--space-4) var(--space-6)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          marginBottom: 'var(--space-6)',
          boxShadow: 'var(--shadow-md)',
        }}
      >
        <div>
          <h2 style={{ fontSize: '18px', fontWeight: 700, margin: '0 0 2px', color: 'var(--color-text)' }}>
            {quiz.title}
          </h2>
          <div style={{ fontSize: '13px', color: 'var(--color-text-muted)' }}>
            {saveStatus === 'saving' && (
              <span style={{ color: 'var(--color-accent)' }}>
                {STRINGS.quizzes.savingIndicator}
              </span>
            )}
            {saveStatus === 'saved' && (
              <span style={{ color: 'var(--color-success)' }}>
                {STRINGS.quizzes.savedIndicator}
              </span>
            )}
            {saveStatus === 'idle' && <span>Autosave active</span>}
          </div>
        </div>

        {/* Timer display */}
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: 'var(--space-2)',
            padding: '8px 16px',
            backgroundColor: (secondsRemaining !== null && secondsRemaining < 60) ? 'var(--color-danger-bg)' : 'var(--color-surface)',
            border: '1px solid',
            borderColor: (secondsRemaining !== null && secondsRemaining < 60) ? 'var(--color-danger-border)' : 'var(--color-border)',
            borderRadius: 'var(--radius-md)',
            color: (secondsRemaining !== null && secondsRemaining < 60) ? 'var(--color-danger)' : 'var(--color-text)',
            fontWeight: 700,
            fontSize: '18px',
            fontFamily: 'var(--font-mono)',
          }}
        >
          <AssetImage slot="ui-clock" alt="" width={18} height={18} />
          <span>{formatTimer(secondsRemaining)}</span>
        </div>
      </div>

      {isTimesUp && (
        <div
          style={{
            padding: 'var(--space-4)',
            backgroundColor: 'var(--color-warning-bg)',
            border: '1px solid var(--color-warning-border)',
            borderRadius: 'var(--radius-md)',
            color: 'var(--color-warning)',
            fontWeight: 600,
            textAlign: 'center',
            marginBottom: 'var(--space-6)',
          }}
        >
          {STRINGS.quizzes.timesUpMessage}
        </div>
      )}

      {/* Questions list */}
      <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-6)' }}>
        {quiz.questions.map((q, qIndex) => (
          <div key={q.id} className="content-card" style={{ padding: 'var(--space-6)' }}>
            <h3
              style={{
                fontSize: '16px',
                fontWeight: 600,
                color: 'var(--color-text)',
                margin: '0 0 var(--space-4)',
                lineHeight: 1.5,
              }}
            >
              <span style={{ color: 'var(--color-accent)', marginRight: '6px' }}>
                {STRINGS.quizzes.questionNum} {qIndex + 1}:
              </span>
              {q.text}
            </h3>

            <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
              {q.options.map((opt, optIndex) => {
                const isChecked = answers[q.id] === optIndex
                return (
                  <label
                    key={optIndex}
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      gap: 'var(--space-3)',
                      padding: '12px 16px',
                      borderRadius: 'var(--radius-md)',
                      border: '1px solid',
                      borderColor: isChecked ? 'var(--color-accent)' : 'var(--color-border)',
                      backgroundColor: isChecked ? 'var(--color-accent-tint)' : 'var(--color-surface)',
                      cursor: (isTimesUp || submitting) ? 'not-allowed' : 'pointer',
                      fontSize: '14px',
                      color: 'var(--color-text)',
                      transition: 'all var(--dur-fast)',
                    }}
                  >
                    <input
                      type="radio"
                      name={`question-${q.id}`}
                      checked={isChecked}
                      disabled={isTimesUp || submitting}
                      onChange={() => handleOptionSelect(q.id, optIndex)}
                      style={{ accentColor: 'var(--color-accent)', width: '16px', height: '16px' }}
                    />
                    <span>{opt}</span>
                  </label>
                )
              })}
            </div>
          </div>
        ))}
      </div>

      {/* Bottom Submit Bar */}
      <div
        style={{
          marginTop: 'var(--space-8)',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
        }}
      >
        <button
          type="button"
          className="btn btn-secondary"
          onClick={onCancel}
          disabled={submitting}
        >
          {STRINGS.common.back}
        </button>

        <button
          type="button"
          className="btn btn-primary"
          onClick={handleSubmitClick}
          disabled={isTimesUp || submitting}
          style={{ padding: '12px 28px', fontSize: '15px' }}
        >
          {submitting ? <Loading label={STRINGS.common.processing} /> : STRINGS.quizzes.submitQuizBtn}
        </button>
      </div>

      {/* Unanswered questions confirmation modal */}
      <ConfirmModal
        open={showSubmitModal}
        title={STRINGS.quizzes.submitQuizBtn}
        message={STRINGS.quizzes.unansweredWarning.replace('{count}', unansweredCount)}
        confirmLabel={STRINGS.quizzes.submitQuizBtn}
        loading={submitting}
        onConfirm={doSubmit}
        onCancel={() => setShowSubmitModal(false)}
      />
    </div>
  )
}

