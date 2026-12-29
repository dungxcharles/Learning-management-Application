import { useState, useEffect, useRef } from 'react'
import { authService } from '../../services/authService.js'
import { quizService } from '../../services/quizService.js'
import { createPerQuestionAutosaveQueue, deriveAutosaveStatus } from './quizAutosaveQueue.js'
import {
  clearAttemptDraft,
  clearPendingAnswer,
  readAttemptDraft,
  reconcileRecoveredAnswers,
  writePendingAnswer,
} from './quizDraftStorage.js'
import {
  buildQuestionNavItems,
  countUnansweredQuestions,
  describeLeftSubmit,
  executeManualSubmit,
  isLostResponseError,
  reconcileAttemptStatusAfterSubmit,
} from './quizSubmitSnapshot.js'
import { computeRemainingSeconds, createAutoSubmitPoller, formatCountdown } from './quizTimer.js'
import AssetImage from '../AssetImage.jsx'
import Loading from '../Loading.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import PageHeader from '../PageHeader.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

const OPTION_LABELS = ['A', 'B', 'C', 'D']

/**
 * QuizTakeView — ui-spec §6.7, FE-VIS-04.02, QZ-04.05, QZ-05.04 (mockup 05-quiz-take-student.png)
 * One question per screen with Previous/Next controls, server-synced countdown timer, and locked collecting state.
 */
export default function QuizTakeView({ quizId, onFinished, onCancel }) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(true)
  const [attempt, setAttempt] = useState(null)
  const [answers, setAnswers] = useState({})

  // Current question index (0 to N - 1)
  const [currentQIndex, setCurrentQIndex] = useState(0)

  // Autosave status: 'idle' | 'saving' | 'saved' | 'offline' (QZ-06.04)
  const [saveStatus, setSaveStatus] = useState(() =>
    typeof navigator !== 'undefined' && navigator.onLine === false ? 'offline' : 'idle'
  )
  const [secondsRemaining, setSecondsRemaining] = useState(null)
  const [isTimesUp, setIsTimesUp] = useState(false)
  const [showSubmitModal, setShowSubmitModal] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  const effectiveEndMsRef = useRef(null)
  const serverOffsetMsRef = useRef(0)
  const autosaveQueueRef = useRef(null)
  const isOnlineRef = useRef(typeof navigator === 'undefined' ? true : navigator.onLine !== false)
  const pendingRecoverySyncRef = useRef([])
  const draftScopeRef = useRef(null)
  const submittingRef = useRef(false)
  const submittedRef = useRef(false)
  const mountedRef = useRef(true)
  const pendingSubmitReconcileRef = useRef(false)
  const reconcilingRef = useRef(false)

  useEffect(() => {
    mountedRef.current = true
    if (typeof document !== 'undefined') {
      document.body.dataset.quizTaking = 'true'
    }
    return () => {
      mountedRef.current = false
      if (typeof document !== 'undefined') {
        delete document.body.dataset.quizTaking
      }
    }
  }, [])

  const recomputeRemainingTime = () => {
    if (effectiveEndMsRef.current == null) return null
    const nowSynced = Date.now() + serverOffsetMsRef.current
    const next = computeRemainingSeconds(effectiveEndMsRef.current, nowSynced)
    if (next === null) return null
    setSecondsRemaining(next)
    if (next <= 0) {
      setIsTimesUp(true)
    }
    return next
  }

  const syncAutosaveStatusFromQueue = () => {
    if (!mountedRef.current) return
    if (autosaveQueueRef.current && !autosaveQueueRef.current.isCancelled()) {
      setSaveStatus(
        deriveAutosaveStatus({
          ...autosaveQueueRef.current.getSummary(),
          isOnline: isOnlineRef.current,
        })
      )
    }
  }

  const reconcileAfterLostSubmit = async () => {
    if (reconcilingRef.current || submittedRef.current || !mountedRef.current) return null
    reconcilingRef.current = true
    try {
      const outcome = await reconcileAttemptStatusAfterSubmit({
        quizId,
        fetchQuizStatusFn: (id) => quizService.getQuizById(id),
        autosaveQueue: autosaveQueueRef.current,
        draftScope: draftScopeRef.current,
      })
      if (!mountedRef.current) return null

      if (outcome.state === 'SUBMITTED') {
        pendingSubmitReconcileRef.current = false
        submittedRef.current = true
        showToast({ type: 'success', message: STRINGS.quizzes.submitSuccess })
        onFinished?.(quizId, outcome.statusData?.attemptId ?? attempt?.id ?? null)
        return outcome
      }

      if (outcome.effectiveEndMs != null) {
        effectiveEndMsRef.current = outcome.effectiveEndMs
      }
      if (outcome.serverNowMs != null) {
        serverOffsetMsRef.current = outcome.serverNowMs - Date.now()
      }

      if (outcome.state === 'EXPIRED') {
        pendingSubmitReconcileRef.current = false
        setSecondsRemaining(0)
        setIsTimesUp(true)
        setSaveStatus('idle')
        showToast({ type: 'error', message: STRINGS.quizzes.errors.timeExpired })
        return outcome
      }

      if (outcome.state === 'IN_PROGRESS') {
        pendingSubmitReconcileRef.current = false
        if (outcome.remainingSeconds != null) {
          setSecondsRemaining(outcome.remainingSeconds)
        } else {
          recomputeRemainingTime()
        }
        return outcome
      }

      if (outcome.state === 'ERROR') {
        pendingSubmitReconcileRef.current = false
        recomputeRemainingTime()
        showToast({
          type: 'error',
          message: outcome.status === 403 ? STRINGS.quizzes.errors.forbidden : STRINGS.quizzes.errors.submitFailed,
        })
        return outcome
      }

      // Still unreachable: keep flag set so reconnect automatically reconciles
      pendingSubmitReconcileRef.current = true
      recomputeRemainingTime()
      return outcome
    } finally {
      reconcilingRef.current = false
    }
  }

  const mapStartError = (err) => {
    if (err?.code === 'ATTEMPT_ALREADY_SUBMITTED') return STRINGS.quizzes.errors.alreadySubmitted
    if (err?.code === 'DEADLINE_EXCEEDED') return STRINGS.quizzes.errors.deadlineExceeded
    if (err?.code === 'QUIZ_NOT_ELIGIBLE') return STRINGS.quizzes.errors.notEligible
    if (err?.status === 403) return STRINGS.quizzes.errors.forbidden
    return STRINGS.quizzes.errors.startFailed
  }

  const mapSubmitError = (err) => {
    if (err?.code === 'ATTEMPT_TIME_EXPIRED') return STRINGS.quizzes.errors.timeExpired
    if (err?.status === 403) return STRINGS.quizzes.errors.forbidden
    return STRINGS.quizzes.errors.submitFailed
  }

  // Start or resume attempt via real POST /api/v1/quizzes/{quizId}/attempts (QZ-04)
  useEffect(() => {
    let mounted = true
    const init = async () => {
      try {
        setLoading(true)
        const data = await quizService.startAttempt(quizId)
        if (!mounted) return
        const scope = { studentId: data.studentId, quizId: data.quizId, attemptId: data.id }
        draftScopeRef.current = scope

        const pendingDraft = readAttemptDraft(scope)
        const { mergedAnswers, toSync } = reconcileRecoveredAnswers({
          serverAnswers: data.savedAnswers,
          pendingDraft,
          validQuestions: data.questions,
        })
        if (toSync.length === 0 && Object.keys(pendingDraft).length > 0) {
          clearAttemptDraft(scope)
        }
        pendingRecoverySyncRef.current = toSync

        setAttempt(data)
        setAnswers(mergedAnswers)

        const serverNowMs = data.serverTime ? new Date(data.serverTime).getTime() : Date.now()
        const effectiveEndMs = new Date(data.effectiveEndTime).getTime()
        serverOffsetMsRef.current = serverNowMs - Date.now()
        effectiveEndMsRef.current = effectiveEndMs

        const diffSecs = computeRemainingSeconds(effectiveEndMs, serverNowMs)
        setSecondsRemaining(diffSecs)
        if (diffSecs !== null && diffSecs <= 0) {
          setIsTimesUp(true)
        }
      } catch (err) {
        if (!mounted) return
        showToast({ type: 'error', message: mapStartError(err) })
        if (err?.code === 'ATTEMPT_ALREADY_SUBMITTED') {
          onFinished?.(quizId)
        } else {
          onCancel?.()
        }
      } finally {
        if (mounted) setLoading(false)
      }
    }
    init()
    return () => {
      mounted = false
    }
  }, [quizId])

  // QZ-07.01: Server-offset countdown to Effective End Time; locks UI at exact 00:00 without premature expiry
  const timerReady = secondsRemaining !== null
  useEffect(() => {
    if (!timerReady || isTimesUp || submitting) return undefined

    const tick = () => {
      if (effectiveEndMsRef.current == null) return
      const nowSynced = Date.now() + serverOffsetMsRef.current
      const next = computeRemainingSeconds(effectiveEndMsRef.current, nowSynced)
      if (next === null) return
      setSecondsRemaining(next)
      if (next <= 0) {
        setIsTimesUp(true)
      }
    }

    tick()
    if (effectiveEndMsRef.current == null) return undefined

    const nowSynced = Date.now() + serverOffsetMsRef.current
    const msUntilExpiry = effectiveEndMsRef.current - nowSynced
    if (msUntilExpiry <= 0) return undefined

    const intervalId = setInterval(tick, 500)
    const expiryTimeoutId = setTimeout(tick, msUntilExpiry)
    const handleVisibilityChange = () => {
      if (typeof document !== 'undefined' && document.visibilityState === 'visible') {
        tick()
      }
    }
    if (typeof document !== 'undefined') {
      document.addEventListener('visibilitychange', handleVisibilityChange)
    }

    return () => {
      clearInterval(intervalId)
      clearTimeout(expiryTimeoutId)
      if (typeof document !== 'undefined') {
        document.removeEventListener('visibilitychange', handleVisibilityChange)
      }
    }
  }, [timerReady, isTimesUp, submitting])

  // QZ-07.05: Poll server status while in waiting-for-collection state (isTimesUp) until server finalizes SUBMITTED
  useEffect(() => {
    if (!isTimesUp || !attempt?.id || submitting || submittedRef.current) return undefined

    const poller = createAutoSubmitPoller({
      intervalMs: 2000,
      pollFn: () =>
        reconcileAttemptStatusAfterSubmit({
          quizId,
          fetchQuizStatusFn: (id) => quizService.getQuizById(id),
          autosaveQueue: autosaveQueueRef.current,
          draftScope: draftScopeRef.current,
        }),
      onSubmitted: (outcome) => {
        if (!mountedRef.current || submittedRef.current) return
        submittedRef.current = true
        pendingSubmitReconcileRef.current = false
        showToast({ type: 'success', message: STRINGS.quizzes.submitSuccess })
        onFinished?.(quizId, outcome?.statusData?.attemptId ?? attempt?.id ?? null)
      },
      onResumed: (outcome) => {
        if (!mountedRef.current || submittedRef.current) return
        if (outcome.effectiveEndMs != null) {
          effectiveEndMsRef.current = outcome.effectiveEndMs
        }
        if (outcome.serverNowMs != null) {
          serverOffsetMsRef.current = outcome.serverNowMs - Date.now()
        }
        if (outcome.remainingSeconds != null) {
          setSecondsRemaining(outcome.remainingSeconds)
        }
        setIsTimesUp(false)
      },
      onDeterministicError: (outcome) => {
        if (!mountedRef.current || submittedRef.current) return
        showToast({
          type: 'error',
          message: outcome.status === 403 ? STRINGS.quizzes.errors.forbidden : STRINGS.quizzes.errors.submitFailed,
        })
      },
    })

    const handleOnlineDuringWait = () => {
      poller.triggerNow()
    }
    window.addEventListener('online', handleOnlineDuringWait)
    poller.start()

    return () => {
      window.removeEventListener('online', handleOnlineDuringWait)
      poller.stop()
    }
  }, [isTimesUp, attempt?.id, submitting, quizId])

  useEffect(() => {
    if (isTimesUp) {
      setShowSubmitModal(false)
    }
  }, [isTimesUp])

  // QZ-06.03..QZ-06.05: Per-question serialized autosave queue + server-confirmed status & scoped draft recovery
  useEffect(() => {
    if (!attempt?.id) return undefined
    const attemptId = attempt.id
    const scope = { studentId: attempt.studentId, quizId: attempt.quizId, attemptId: attempt.id }
    draftScopeRef.current = scope

    const syncStatus = (summary) => {
      if (queue.isCancelled()) return
      setSaveStatus(deriveAutosaveStatus({ ...summary, isOnline: isOnlineRef.current }))
    }
    const queue = createPerQuestionAutosaveQueue(
      (questionId, optionId) => quizService.saveAnswer(attemptId, questionId, optionId),
      {
        onStateChange: syncStatus,
        onSaved: (questionId, optionId) => {
          clearPendingAnswer(scope, questionId, optionId)
        },
        onError: (_questionId, _optionId, err) => {
          if (!mountedRef.current || submittedRef.current) return
          if (
            submittingRef.current &&
            (err?.code === 'ATTEMPT_ALREADY_SUBMITTED' || err?.code === 'ATTEMPT_TIME_EXPIRED')
          ) {
            return
          }
          if (err?.code === 'ATTEMPT_ALREADY_SUBMITTED') {
            clearAttemptDraft(scope)
            queue.cancel()
            showToast({ type: 'error', message: STRINGS.quizzes.errors.alreadySubmitted })
            onFinished?.(quizId, attemptId)
            return
          }
          if (err?.code === 'ATTEMPT_TIME_EXPIRED') {
            queue.cancel()
            setIsTimesUp(true)
            setSaveStatus('idle')
            return
          }
          syncStatus(queue.getSummary())
        },
      }
    )
    autosaveQueueRef.current = queue

    // Re-sync any unsaved local backup choices for this exact attempt (QZ-06.05)
    if (!isTimesUp && pendingRecoverySyncRef.current.length > 0) {
      const toSync = pendingRecoverySyncRef.current
      pendingRecoverySyncRef.current = []
      for (const item of toSync) {
        queue.enqueue(item.questionId, item.optionId)
      }
    }

    const handleOffline = () => {
      isOnlineRef.current = false
      if (!queue.isCancelled()) {
        syncStatus(queue.getSummary())
      }
    }
    const handleOnline = async () => {
      isOnlineRef.current = true
      if (!mountedRef.current || submittedRef.current) return
      if (pendingSubmitReconcileRef.current && !submittingRef.current) {
        const reconciled = await reconcileAfterLostSubmit()
        if (!mountedRef.current || !reconciled || reconciled.state !== 'IN_PROGRESS') {
          return
        }
      }
      if (!queue.isCancelled()) {
        queue.retryFailed()
        syncStatus(queue.getSummary())
      }
    }
    window.addEventListener('offline', handleOffline)
    window.addEventListener('online', handleOnline)

    return () => {
      window.removeEventListener('offline', handleOffline)
      window.removeEventListener('online', handleOnline)
      queue.cancel()
      if (autosaveQueueRef.current === queue) {
        autosaveQueueRef.current = null
      }
    }
  }, [attempt?.id, quizId])

  // Answer selection — stores attempt-scoped local backup & enqueues serialized per-question autosave (QZ-06.03, QZ-06.05)
  const handleSelectOption = (questionId, optionId) => {
    if (isTimesUp || submitting) return
    setAnswers((prev) => ({ ...prev, [questionId]: optionId }))
    writePendingAnswer(draftScopeRef.current, questionId, optionId)
    autosaveQueueRef.current?.enqueue(questionId, optionId)
  }

  const handleSubmitClick = () => {
    if (isTimesUp || submitting) return
    setShowSubmitModal(true)
  }

  const handleBack = () => {
    if (submitting || submittingRef.current) return
    onCancel?.()
  }

  /** PM-02: the student left before the submit finished. Only report the result; never submit again. */
  const reportLeftSubmit = async (outcome, sessionToken) => {
    const reconciled = isLostResponseError(outcome.error)
      ? await reconcileAttemptStatusAfterSubmit({
          quizId,
          fetchQuizStatusFn: (id) => quizService.getQuizById(id),
          autosaveQueue: autosaveQueueRef.current,
          draftScope: draftScopeRef.current,
        })
      : null
    const notice = describeLeftSubmit(outcome, reconciled)
    // Signed out or switched account meanwhile: this result belongs to the previous session.
    if (!notice || authService.getSessionToken() !== sessionToken) return
    showToast({ type: notice.type, message: STRINGS.quizzes[notice.message] })
  }

  const handleConfirmSubmit = async () => {
    if (isTimesUp || submitting || submittingRef.current || !attempt?.id) return
    setShowSubmitModal(false)
    submittingRef.current = true
    setSubmitting(true)
    const sessionToken = authService.getSessionToken()
    const outcome = await executeManualSubmit({
      attemptId: attempt.id,
      questions: attempt.questions || [],
      answers,
      submitFn: (id, snapshot) => quizService.submitAttempt(id, snapshot),
      autosaveQueue: autosaveQueueRef.current,
      draftScope: draftScopeRef.current,
    })
    if (!mountedRef.current) {
      await reportLeftSubmit(outcome, sessionToken)
      return
    }
    if (outcome.ok) {
      pendingSubmitReconcileRef.current = false
      submittedRef.current = true
      showToast({ type: 'success', message: STRINGS.quizzes.submitSuccess })
      onFinished?.(quizId, outcome.result?.attemptId ?? attempt.id)
      return
    }
    if (outcome.expired) {
      submittingRef.current = false
      setSubmitting(false)
      pendingSubmitReconcileRef.current = false
      setSecondsRemaining(0)
      setIsTimesUp(true)
      setSaveStatus('idle')
      showToast({ type: 'error', message: STRINGS.quizzes.errors.timeExpired })
      return
    }
    if (isLostResponseError(outcome.error)) {
      // Keep UI locked (submitting = true) until immediate server status reconciliation completes
      const reconciled = await reconcileAfterLostSubmit()
      if (!mountedRef.current) {
        await reportLeftSubmit(outcome, sessionToken)
        return
      }
      if (reconciled?.state === 'SUBMITTED') {
        return
      }
      submittingRef.current = false
      setSubmitting(false)
      if (reconciled && (reconciled.state === 'EXPIRED' || reconciled.state === 'ERROR')) {
        return
      }
      syncAutosaveStatusFromQueue()
      showToast({ type: 'error', message: mapSubmitError(outcome.error) })
      return
    }
    submittingRef.current = false
    setSubmitting(false)
    recomputeRemainingTime()
    syncAutosaveStatusFromQueue()
    showToast({ type: 'error', message: mapSubmitError(outcome.error) })
  }

  if (loading) {
    return (
      <div className="quiz-take-view" data-quiz-taking="true" style={{ textAlign: 'center', padding: '80px 0' }}>
        <Loading label="Preparing quiz..." size={24} />
      </div>
    )
  }

  if (!attempt) return null

  const questions = attempt.questions || []
  const totalQuestions = questions.length
  const currentQ = questions[currentQIndex] || questions[0]
  const unansweredCount = countUnansweredQuestions(questions, answers)
  const answeredCount = totalQuestions - unansweredCount
  const navItems = buildQuestionNavItems(questions, answers, currentQIndex)
  const isLastQuestion = currentQIndex === totalQuestions - 1

  return (
    <div className="quiz-take-view" data-quiz-taking="true" style={{ maxWidth: '800px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
      {/* Header with Clock Pill */}
      <PageHeader
        title={`Quiz: ${attempt.quizTitle}`}
        onBack={handleBack}
        subtitle={
          <span style={{ fontSize: '13px', color: 'var(--color-text-muted)', display: 'inline-block', minHeight: '18px' }}>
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
            {saveStatus === 'offline' && (
              <span style={{ color: 'var(--color-warning)', fontWeight: 600 }}>
                {STRINGS.quizzes.offlineIndicator}
              </span>
            )}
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
            <span>{formatCountdown(secondsRemaining)}</span>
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

          {/* 4 Options as radio rows — positional A/B/C/D label by display index, bound to real backend optionId (QZ-05.04) */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
            {currentQ.options.map((opt, optIdx) => {
              const isSelected = answers[currentQ.id] === opt.id
              const positionLabel = OPTION_LABELS[optIdx] || String.fromCharCode(65 + optIdx)
              return (
                <label
                  key={opt.id}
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
                    value={opt.id}
                    checked={isSelected}
                    disabled={isTimesUp || submitting}
                    onChange={() => handleSelectOption(currentQ.id, opt.id)}
                    style={{ accentColor: 'var(--color-accent)', width: '18px', height: '18px' }}
                  />
                  <span
                    style={{
                      fontSize: '14px',
                      fontWeight: 700,
                      color: isSelected ? 'var(--color-accent)' : 'var(--color-text-muted)',
                      minWidth: '20px',
                    }}
                  >
                    {positionLabel}.
                  </span>
                  <span style={{ fontSize: '15px', color: 'var(--color-text)', fontWeight: isSelected ? 600 : 400 }}>
                    {opt.text}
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

      {/* Numbered Question Navigation Grid */}
      {totalQuestions > 0 && (
        <nav
          className="content-card"
          aria-label="Question navigation"
          style={{ marginTop: 'var(--space-6)' }}
        >
          <div
            style={{
              display: 'flex',
              flexWrap: 'wrap',
              alignItems: 'center',
              justifyContent: 'space-between',
              gap: 'var(--space-3)',
              marginBottom: 'var(--space-4)',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'baseline', gap: 'var(--space-3)' }}>
              <span style={{ fontSize: '14px', fontWeight: 700, color: 'var(--color-text)' }}>
                Question Navigation
              </span>
              <span style={{ fontSize: '13px', color: 'var(--color-text-muted)' }}>
                {answeredCount} / {totalQuestions} answered
              </span>
            </div>

            <div
              style={{
                display: 'flex',
                flexWrap: 'wrap',
                alignItems: 'center',
                gap: 'var(--space-4)',
                fontSize: '12px',
                color: 'var(--color-text-muted)',
              }}
            >
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                <span
                  aria-hidden="true"
                  style={{
                    width: '12px',
                    height: '12px',
                    borderRadius: '4px',
                    backgroundColor: 'var(--color-accent)',
                    border: '1px solid var(--color-accent)',
                    display: 'inline-block',
                  }}
                />
                Current
              </span>
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                <span
                  aria-hidden="true"
                  style={{
                    width: '12px',
                    height: '12px',
                    borderRadius: '4px',
                    backgroundColor: 'var(--color-accent-tint)',
                    border: '1px solid var(--color-accent)',
                    display: 'inline-block',
                  }}
                />
                Answered
              </span>
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
                <span
                  aria-hidden="true"
                  style={{
                    width: '12px',
                    height: '12px',
                    borderRadius: '4px',
                    backgroundColor: 'var(--color-bg)',
                    border: '1px solid var(--color-border)',
                    display: 'inline-block',
                  }}
                />
                Unanswered
              </span>
            </div>
          </div>

          <div
            style={{
              display: 'grid',
              gridTemplateColumns: 'repeat(auto-fill, minmax(40px, 1fr))',
              gap: 'var(--space-2)',
            }}
          >
            {navItems.map((item) => {
              const isDisabled = isTimesUp || submitting
              let bg = 'var(--color-bg)'
              let borderColor = 'var(--color-border)'
              let textColor = 'var(--color-text-muted)'
              let weight = 600

              if (item.isCurrent) {
                bg = 'var(--color-accent)'
                borderColor = 'var(--color-accent)'
                textColor = 'var(--color-text-inverse)'
                weight = 700
              } else if (item.isAnswered) {
                bg = 'var(--color-accent-tint)'
                borderColor = 'var(--color-accent)'
                textColor = 'var(--color-accent-hover)'
                weight = 700
              }

              return (
                <button
                  key={item.questionId}
                  type="button"
                  onClick={() => setCurrentQIndex(item.index)}
                  disabled={isDisabled}
                  aria-current={item.isCurrent ? 'step' : undefined}
                  aria-label={`Question ${item.number}${item.isCurrent ? ', current' : ''}, ${item.isAnswered ? 'answered' : 'unanswered'}`}
                  style={{
                    height: '38px',
                    borderRadius: 'var(--radius-sm)',
                    border: `1px solid ${borderColor}`,
                    backgroundColor: bg,
                    color: textColor,
                    fontSize: '13px',
                    fontWeight: weight,
                    fontFamily: 'var(--font-sans)',
                    cursor: isDisabled ? 'not-allowed' : 'pointer',
                    opacity: isDisabled ? 0.6 : 1,
                    transition: 'all var(--dur-fast) var(--ease-out)',
                  }}
                >
                  {item.number}
                </button>
              )
            })}
          </div>
        </nav>
      )}

      {/* Confirmation Modal */}
      <ConfirmModal
        open={showSubmitModal}
        title={STRINGS.quizzes.submitModalTitle}
        message={
          unansweredCount > 0
            ? STRINGS.quizzes.unansweredWarning.replace('{count}', unansweredCount)
            : STRINGS.quizzes.submitConfirmMessage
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
