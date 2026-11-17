import { useState, useEffect, useRef } from 'react'
import { quizService } from '../../services/quizService.js'
import AssetImage from '../AssetImage.jsx'
import Loading from '../Loading.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import PageHeader from '../PageHeader.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

/**
 * QuizTakeView — ui-spec §6.7, FE-VIS-04.02 (mockup 05-quiz-take-student.png)
 * One question per screen with Previous/Next controls, timer countdown, and autosave.
 */
export default function QuizTakeView({ quizId, onFinished, onCancel }) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(true)
  const [quiz, setQuiz] = useState(null)
  const [attempt, setAttempt] = useState(null)
  const [answers, setAnswers] = useState({})

  // Current question index (0 to N - 1)
  const [currentQIndex, setCurrentQIndex] = useState(0)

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

    try {
      await quizService.submitAttempt(quizId, answers)
      showToast({ type: 'info', message: STRINGS.quizzes.timesUpMessage })
      setTimeout(() => {
        onFinished?.(quizId)
      }, 1200)
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Auto-submit failed.' })
      onFinished?.(quizId)
    }
  }

  // Answer selection & autosave
  const handleSelectOption = async (questionId, optionIndex) => {
    if (isTimesUp || submitting) return

    const newAnswers = { ...answers, [questionId]: optionIndex }
    setAnswers(newAnswers)
    setSaveStatus('saving')

    try {
      await quizService.saveAnswer(quizId, questionId, optionIndex)
      setSaveStatus('saved')
      setTimeout(() => setSaveStatus('idle'), 2500)
    } catch {
      setSaveStatus('idle')
    }
  }

  const handleSubmitClick = () => {
    setShowSubmitModal(true)
  }

  const handleConfirmSubmit = async () => {
    if (isCollectedRef.current) return
    isCollectedRef.current = true
    setShowSubmitModal(false)
    setSubmitting(true)

    try {
      await quizService.submitAttempt(quizId, answers)
      showToast({ type: 'success', message: 'Quiz submitted successfully.' })
      onFinished?.(quizId)
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Submission failed.' })
      setSubmitting(false)
      isCollectedRef.current = false
    }
  }

  const formatTimer = (secs) => {
    if (secs === null) return '--:--'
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

  const questions = quiz.questions || []
  const totalQuestions = questions.length
  const currentQ = questions[currentQIndex] || questions[0]
  const unansweredCount = totalQuestions - Object.keys(answers).length
  const isLastQuestion = currentQIndex === totalQuestions - 1

  return (
    <div style={{ maxWidth: '800px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
      {/* Header with Clock Pill */}
      <PageHeader
        title={`Quiz: ${quiz.title}`}
        onBack={onCancel}
        subtitle={
          <span style={{ fontSize: '13px', color: 'var(--color-text-muted)' }}>
            {saveStatus === 'saving' && (
              <span style={{ color: 'var(--color-accent)', fontWeight: 600 }}>
                {STRINGS.quizzes.savingIndicator}
              </span>
            )}
            {saveStatus === 'saved' && (
              <span style={{ color: 'var(--color-success)', fontWeight: 600 }}>
                {STRINGS.quizzes.savedIndicator}
              </span>
            )}
            {saveStatus === 'idle' && <span>Autosave active</span>}
          </span>
        }
        actions={
          <div
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 'var(--space-2)',
              padding: '6px 14px',
              backgroundColor: 'var(--color-danger-bg)',
              border: '1px solid var(--color-danger-border)',
              borderRadius: 'var(--radius-full)',
              color: 'var(--color-danger)',
              fontWeight: 700,
              fontSize: '16px',
              fontFamily: 'var(--font-mono)',
            }}
          >
            <AssetImage slot="ui-clock" width={18} height={18} alt="" />
            <span>{formatTimer(secondsRemaining)}</span>
          </div>
        }
      />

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

      {/* Single Question Card (mockup 05) */}
      {currentQ && (
        <div className="content-card">
          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              marginBottom: 'var(--space-4)',
              paddingBottom: 'var(--space-3)',
              borderBottom: '1px solid var(--color-border)',
            }}
          >
            <span style={{ fontSize: '14px', fontWeight: 700, color: 'var(--color-text-muted)' }}>
              Question {currentQIndex + 1} / {totalQuestions}
            </span>
            <span style={{ fontSize: '12px', color: 'var(--color-text-faint)' }}>
              Single Choice
            </span>
          </div>

          <h2
            style={{
              fontSize: '18px',
              fontWeight: 600,
              color: 'var(--color-text)',
              marginBottom: 'var(--space-6)',
              lineHeight: 1.5,
            }}
          >
            {currentQ.text}
          </h2>

          {/* 4 Options as radio rows */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
            {currentQ.options.map((opt, oIdx) => {
              const isSelected = answers[currentQ.id] === oIdx
              return (
                <label
                  key={oIdx}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 'var(--space-3)',
                    padding: 'var(--space-4)',
                    borderRadius: 'var(--radius-md)',
                    border: '1px solid',
                    borderColor: isSelected ? 'var(--color-accent)' : 'var(--color-border)',
                    backgroundColor: isSelected ? 'var(--color-accent-tint)' : 'var(--color-bg)',
                    cursor: isTimesUp || submitting ? 'not-allowed' : 'pointer',
                    transition: 'all var(--dur-fast) var(--ease-out)',
                  }}
                >
                  <input
                    type="radio"
                    name={`q-${currentQ.id}`}
                    value={oIdx}
                    checked={isSelected}
                    disabled={isTimesUp || submitting}
                    onChange={() => handleSelectOption(currentQ.id, oIdx)}
                    style={{ accentColor: 'var(--color-accent)', width: '18px', height: '18px' }}
                  />
                  <span style={{ fontSize: '15px', color: 'var(--color-text)', fontWeight: isSelected ? 600 : 400 }}>
                    {opt}
                  </span>
                </label>
              )
            })}
          </div>

          {/* Card Footer: Previous & Next / Submit quiz */}
          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              marginTop: 'var(--space-8)',
              paddingTop: 'var(--space-4)',
              borderTop: '1px solid var(--color-border)',
            }}
          >
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setCurrentQIndex((prev) => Math.max(0, prev - 1))}
              disabled={currentQIndex === 0 || isTimesUp || submitting}
              style={{ opacity: currentQIndex === 0 ? 0.4 : 1 }}
            >
              Previous
            </button>

            {isLastQuestion ? (
              <button
                type="button"
                className="btn btn-primary"
                onClick={handleSubmitClick}
                disabled={isTimesUp || submitting}
              >
                {submitting ? <Loading size={16} label="Submitting..." /> : 'Submit quiz'}
              </button>
            ) : (
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => setCurrentQIndex((prev) => Math.min(totalQuestions - 1, prev + 1))}
                disabled={isTimesUp || submitting}
              >
                Next
              </button>
            )}
          </div>
        </div>
      )}

      {/* Confirmation Modal */}
      <ConfirmModal
        open={showSubmitModal}
        title={STRINGS.quizzes.submitModalTitle}
        message={
          unansweredCount > 0
            ? STRINGS.quizzes.unansweredWarning.replace('{count}', unansweredCount)
            : 'Are you sure you want to finish and submit your quiz now?'
        }
        confirmLabel="Submit quiz"
        cancelLabel={STRINGS.common.cancel}
        loading={submitting}
        danger={unansweredCount > 0}
        onConfirm={handleConfirmSubmit}
        onCancel={() => setShowSubmitModal(false)}
      />
    </div>
  )
}
