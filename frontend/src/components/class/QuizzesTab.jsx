import { useState, useEffect, useRef, useCallback } from 'react'
import { useSearchParams } from 'react-router-dom'
import { quizService } from '../../services/quizService.js'
import { useItemSpotlight } from '../../hooks/useItemSpotlight.js'
import '../../styles/classStream.css'
import { createRequestGuard, formatDateTimeGmt7 } from './quizResultAdapter.js'
import { createBlankQuestion, saveQuizWithQuestions } from './quizSave.js'
import { toQuizDeadlineInput, readQuizDeadline, isQuizDeadlineLocked } from './quizEditPolicy.js'
import {
  QUIZ_TIME_LIMIT_PRESETS,
  applyQuizTimeLimitPreset,
  formatQuizDeadlineLabel,
} from './quizPresets.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import PageHeader from '../PageHeader.jsx'
import StatusBadge from '../StatusBadge.jsx'
import AssetImage from '../AssetImage.jsx'
import QuizTakeView from './QuizTakeView.jsx'
import QuizResultView from './QuizResultView.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'
import { formatCount } from '../../utils/formatCount.js'

function questionLabel(key, questionIndex, optionIndex = 0) {
  return STRINGS.quizzes.editor[key]
    .replace('{question}', questionIndex + 1)
    .replace('{option}', optionIndex + 1)
}

function isOptionValid(option) {
  const text = (option || '').trim()
  return text.length > 0 && text.length <= 500
}

/**
 * QuizzesTab — ui-spec §6.7, FE-VIS-04.01, QZ-01.04, QZ-02.04
 */
export default function QuizzesTab({ classId, isTeacher }) {
  const [searchParams, setSearchParams] = useSearchParams()
  const linkedQuizId = searchParams.get('quizId')
  const { showToast } = useToast()
  const [quizzes, setQuizzes] = useState([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')

  // Sub-views: 'list' | 'take' | 'result' | 'editor'
  const [activeView, setActiveView] = useState('list')
  const [selectedQuizId, setSelectedQuizId] = useState(null)
  const [selectedAttemptId, setSelectedAttemptId] = useState(null)

  // Quiz Editor state
  const [editingQuiz, setEditingQuiz] = useState(null)
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [deadline, setDeadline] = useState('')
  const [timeLimit, setTimeLimit] = useState('')
  const [shuffleQuestions, setShuffleQuestions] = useState(false)
  const [shuffleOptions, setShuffleOptions] = useState(false)
  const [questions, setQuestions] = useState([])
  const [questionsLoading, setQuestionsLoading] = useState(false)
  const [editorLoadFailed, setEditorLoadFailed] = useState(false)
  const [questionErrors, setQuestionErrors] = useState({})
  const [editorSubmitting, setEditorSubmitting] = useState(false)
  const [editorError, setEditorError] = useState('')

  // Delete modal
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)
  const mountedRef = useRef(true)
  const deadlineInputRef = useRef(null)
  const initialQuestionsRef = useRef([])
  const editLoadGuardRef = useRef(null)
  if (!editLoadGuardRef.current) {
    editLoadGuardRef.current = createRequestGuard()
  }
  const listGuardRef = useRef(null)
  if (!listGuardRef.current) {
    listGuardRef.current = createRequestGuard()
  }

  useEffect(() => {
    mountedRef.current = true
    return () => {
      mountedRef.current = false
      editLoadGuardRef.current.invalidate()
      listGuardRef.current.invalidate()
    }
  }, [])

  const closeEditor = () => {
    editLoadGuardRef.current.invalidate()
    setQuestionsLoading(false)
    setActiveView('list')
  }

  const loadQuizzes = async () => {
    const requestId = listGuardRef.current.next()
    try {
      setLoading(true)
      setLoadError('')
      const data = await quizService.getQuizzes(classId)
      if (!listGuardRef.current.isCurrent(requestId)) return
      setQuizzes(data || [])
    } catch (err) {
      if (!listGuardRef.current.isCurrent(requestId)) return
      const message = err.status === 403 ? STRINGS.quizzes.errors.forbidden : STRINGS.quizzes.errors.loadFailed
      setQuizzes([])
      setLoadError(message)
      showToast({ type: 'error', message })
    } finally {
      if (listGuardRef.current.isCurrent(requestId)) setLoading(false)
    }
  }

  useEffect(() => {
    editLoadGuardRef.current.invalidate()
    loadQuizzes()
  }, [classId])

  const openCreateEditor = () => {
    setEditorLoadFailed(false)
    editLoadGuardRef.current.invalidate()
    setEditingQuiz(null)
    setTitle('')
    setDescription('')
    setDeadline('')
    setTimeLimit('')
    setShuffleQuestions(false)
    setShuffleOptions(false)
    setQuestions([])
    initialQuestionsRef.current = []
    setQuestionErrors({})
    setQuestionsLoading(false)
    setEditorError('')
    setActiveView('editor')
  }

  const applyEditorData = (quiz, loadedQuestions) => {
    setEditingQuiz(quiz)
    setTitle(quiz.title)
    setDescription(quiz.description || '')
    setDeadline(toQuizDeadlineInput(quiz.deadline))
    setTimeLimit(quiz.timeLimit ?? '')
    setShuffleQuestions(Boolean(quiz.shuffleQuestions))
    setShuffleOptions(Boolean(quiz.shuffleOptions))
    setQuestions(loadedQuestions)
    initialQuestionsRef.current = (loadedQuestions || []).map((q) => ({
      ...q,
      options: Array.isArray(q.options) ? [...q.options] : ['', '', '', ''],
    }))
  }

  const openEditEditor = async (quiz, conflictMessage = '') => {
    setEditorLoadFailed(false)
    const reqId = editLoadGuardRef.current.next()
    applyEditorData(quiz, [])
    setQuestionErrors({})
    setEditorError(conflictMessage)
    setActiveView('editor')
    setQuestionsLoading(true)
    try {
      const [current, loaded] = await Promise.all([
        quizService.getQuizById(quiz.id), quizService.getQuestions(quiz.id),
      ])
      if (!mountedRef.current || !editLoadGuardRef.current.isCurrent(reqId)) return
      applyEditorData(current, loaded)
    } catch (err) {
      if (!mountedRef.current || !editLoadGuardRef.current.isCurrent(reqId)) return
      setEditorError(STRINGS.quizzes.errors.editReloadFailed)
      setEditorLoadFailed(true)
      showToast({
        type: 'error',
        message: err.status === 403 ? STRINGS.quizzes.errors.forbidden : STRINGS.quizzes.errors.questionsLoadFailed,
      })
    } finally {
      if (mountedRef.current && editLoadGuardRef.current.isCurrent(reqId)) {
        setQuestionsLoading(false)
      }
    }
  }

  const addQuestion = () => {
    setQuestions([
      ...questions,
      createBlankQuestion(`q-${Date.now()}-${questions.length + 1}`),
    ])
  }

  const removeQuestion = (idx) => {
    if (editingQuiz?.status === 'PUBLISHED' && questions.length <= 1) {
      setEditorError(STRINGS.quizzes.errors.needQuestionsPublished)
      return
    }
    setQuestions(questions.filter((_, i) => i !== idx))
    setQuestionErrors({})
  }

  const updateQuestionText = (idx, text) => {
    const next = [...questions]
    next[idx] = { ...next[idx], text }
    setQuestions(next)
    if (questionErrors[idx]) {
      const nextErr = { ...questionErrors }
      delete nextErr[idx]
      setQuestionErrors(nextErr)
    }
  }

  const updateOptionText = (qIdx, optIdx, text) => {
    const next = [...questions]
    const nextOpts = [...next[qIdx].options]
    nextOpts[optIdx] = text
    next[qIdx] = { ...next[qIdx], options: nextOpts }
    setQuestions(next)
    if (questionErrors[qIdx]) {
      const nextErr = { ...questionErrors }
      delete nextErr[qIdx]
      setQuestionErrors(nextErr)
    }
  }

  const updateCorrectIndex = (qIdx, optIdx) => {
    const next = [...questions]
    next[qIdx] = { ...next[qIdx], correctIndex: optIdx }
    setQuestions(next)
    if (questionErrors[qIdx]) {
      const nextErr = { ...questionErrors }
      delete nextErr[qIdx]
      setQuestionErrors(nextErr)
    }
  }

  const validateQuestionsClient = () => {
    const perQuestion = {}
    questions.forEach((q, i) => {
      const text = (q.text || '').trim()
      if (!text || text.length > 2000) {
        perQuestion[i] = STRINGS.quizzes.errors.questionContentInvalid
        return
      }
      if (!Array.isArray(q.options) || q.options.length !== 4) {
        perQuestion[i] = STRINGS.quizzes.errors.fourOptionsRequired
        return
      }
      for (let j = 0; j < 4; j++) {
        if (!isOptionValid(q.options[j])) {
          perQuestion[i] = STRINGS.quizzes.errors.optionContentInvalid
          return
        }
      }
      if (!Number.isInteger(q.correctIndex) || q.correctIndex < 0 || q.correctIndex > 3) {
        perQuestion[i] = STRINGS.quizzes.errors.correctAnswerRequired
      }
    })
    return perQuestion
  }

  const mapSaveError = (err) => {
    if (err?.code === 'QUIZ_ALREADY_PUBLISHED') return STRINGS.quizzes.errors.alreadyPublished
    if (err?.status === 409) return STRINGS.quizzes.errors.lockedEditing
    if (err?.status === 403) return STRINGS.quizzes.errors.forbidden
    const fe = err?.fieldErrors
    if (fe) {
      const perQuestion = {}
      Object.keys(fe).forEach((key) => {
        const match = key.match(/^questions\[(\d+)\]\.(.+)$/)
        if (!match) return
        const idx = Number(match[1])
        const sub = match[2]
        if (perQuestion[idx]) return
        if (sub === 'content') perQuestion[idx] = STRINGS.quizzes.errors.questionContentInvalid
        else if (sub === 'correctOption') perQuestion[idx] = STRINGS.quizzes.errors.correctAnswerRequired
        else if (sub === 'options') perQuestion[idx] = STRINGS.quizzes.errors.fourOptionsRequired
        else perQuestion[idx] = STRINGS.quizzes.errors.optionContentInvalid
      })
      if (Object.keys(perQuestion).length > 0) {
        setQuestionErrors(perQuestion)
      }
      if (fe.title) return title.trim() ? STRINGS.quizzes.errors.titleInvalid : STRINGS.quizzes.errors.titleRequired
      if (fe.description) return STRINGS.quizzes.errors.descriptionTooLong
      if (fe.deadline) return STRINGS.quizzes.errors.deadlineFuture
      if (fe.timeLimit) return STRINGS.quizzes.errors.timeLimitRange
      if (fe.questions) {
        return editingQuiz?.status === 'PUBLISHED'
          ? STRINGS.quizzes.errors.needQuestionsPublished
          : STRINGS.quizzes.errors.needQuestions
      }
      if (Object.keys(perQuestion).length > 0) return STRINGS.quizzes.errors.saveFailed
    }
    return STRINGS.quizzes.errors.saveFailed
  }

  const handleSaveEditor = async (publishImmediate = false) => {
    if (editorSubmitting || questionsLoading || editorLoadFailed) return
    setEditorError('')
    setQuestionErrors({})

    const trimmedTitle = title.trim()
    if (!trimmedTitle) {
      setEditorError(STRINGS.quizzes.errors.titleRequired)
      return
    }
    if (trimmedTitle.length < 3 || trimmedTitle.length > 200) {
      setEditorError(STRINGS.quizzes.errors.titleInvalid)
      return
    }
    if (description.trim().length > 5000) {
      setEditorError(STRINGS.quizzes.errors.descriptionTooLong)
      return
    }

    const hasTimeLimit = timeLimit !== '' && timeLimit != null
    const parsedTimeLimit = hasTimeLimit ? Number(timeLimit) : null
    if (hasTimeLimit && (!Number.isInteger(parsedTimeLimit) || parsedTimeLimit < 1 || parsedTimeLimit > 180)) {
      setEditorError(STRINGS.quizzes.errors.timeLimitRange)
      return
    }

    if (editingQuiz?.status === 'PUBLISHED' && questions.length === 0) {
      setEditorError(STRINGS.quizzes.errors.needQuestionsPublished)
      return
    }

    const resolvedDeadline = readQuizDeadline({
      value: deadline,
      badInput: Boolean(deadlineInputRef.current?.validity?.badInput),
      originalDeadline: editingQuiz?.deadline,
    })
    if (resolvedDeadline.invalid) {
      setEditorError(STRINGS.quizzes.errors.deadlineInvalid)
      return
    }

    if (publishImmediate) {
      const referenceNow = editingQuiz?.serverTime ? Date.parse(editingQuiz.serverTime) : Date.now()
      if (!resolvedDeadline.deadline || Date.parse(resolvedDeadline.deadline) <= referenceNow) {
        setEditorError(STRINGS.quizzes.errors.deadlineFuture)
        return
      }
      if (!hasTimeLimit) {
        setEditorError(STRINGS.quizzes.errors.timeLimitRange)
        return
      }
      if (questions.length === 0) {
        setEditorError(STRINGS.quizzes.errors.needQuestions)
        return
      }
    }

    if (questions.length > 0) {
      const perQuestion = validateQuestionsClient()
      if (Object.keys(perQuestion).length > 0) {
        setQuestionErrors(perQuestion)
        setEditorError(STRINGS.quizzes.errors.saveFailed)
        return
      }
    }

    setEditorSubmitting(true)
    const requestId = editLoadGuardRef.current.next()
    const editorStillOpen = () => mountedRef.current && editLoadGuardRef.current.isCurrent(requestId)
    try {
      const payload = {
        title: trimmedTitle,
        description: description.trim(),
        deadline: resolvedDeadline.deadline,
        timeLimit: parsedTimeLimit,
        shuffleQuestions,
        shuffleOptions,
        questions,
      }

      const { quiz, questionsError, lockedDuringSave } = await saveQuizWithQuestions({
        editingQuiz,
        classId,
        payload,
        questions,
        initialQuestions: initialQuestionsRef.current,
        service: quizService,
      })
      if (editorStillOpen()) setEditingQuiz(quiz)
      if (questionsError) {
        const message = lockedDuringSave
          ? STRINGS.quizzes.errors.questionsLockedDuringSave
          : (() => {
              const reason = mapSaveError(questionsError)
              return reason === STRINGS.quizzes.errors.saveFailed
                ? STRINGS.quizzes.errors.questionsNotSaved
                : `${STRINGS.quizzes.errors.questionsNotSaved} ${reason}`
            })()
        if (editorStillOpen()) setEditorError(message)
        else showToast({ type: 'error', message })
        loadQuizzes()
        return
      }

      if (publishImmediate) {
        await quizService.publishQuiz(quiz.id)
        showToast({ type: 'success', message: STRINGS.quizzes.publishSuccess })
      } else {
        showToast({
          type: 'success',
          message: editingQuiz ? STRINGS.quizzes.updateSuccess : STRINGS.quizzes.createSuccess,
        })
      }

      if (editorStillOpen()) closeEditor()
      loadQuizzes()
    } catch (err) {
      if (!editorStillOpen()) {
        showToast({ type: 'error', message: mapSaveError(err) })
        loadQuizzes()
        return
      }
      if (err?.code === 'QUIZ_ALREADY_PUBLISHED') {
        showToast({ type: 'info', message: STRINGS.quizzes.errors.alreadyPublished })
        closeEditor()
        loadQuizzes()
      } else if (err?.status === 409 && editingQuiz) {
        const reason = err.code === 'QUIZ_DEADLINE_CLOSED' ? STRINGS.quizzes.errors.deadlineClosed
          : err.code === 'QUIZ_DEADLINE_NOT_EXTENDED' ? STRINGS.quizzes.errors.deadlineExtendOnly
            : err.code === 'QUIZ_LOCKED' ? STRINGS.quizzes.errors.lockedEditing : STRINGS.quizzes.errors.editConflict
        await loadQuizzes()
        await openEditEditor(editingQuiz, `${reason} ${STRINGS.quizzes.errors.editReloaded}`)
      } else {
        setEditorError(mapSaveError(err))
      }
    } finally {
      setEditorSubmitting(false)
    }
  }

  const handleDeleteConfirm = async () => {
    if (!deleteTarget || deleteLoading) return
    setDeleteLoading(true)
    try {
      await quizService.deleteQuiz(deleteTarget.id)
      showToast({ type: 'success', message: STRINGS.quizzes.deleteSuccess })
      setDeleteTarget(null)
      await loadQuizzes()
    } catch (err) {
      showToast({ type: 'error', message: err.code === 'QUIZ_HAS_ATTEMPTS' ? STRINGS.quizzes.errors.deleteLocked
        : err.status === 404 ? STRINGS.quizzes.deleteNotFound
          : err.status === 403 ? STRINGS.quizzes.errors.forbidden : STRINGS.quizzes.deleteFailed })
      if (err.status === 409 || err.status === 404) {
        setDeleteTarget(null)
        await loadQuizzes()
      }
    } finally {
      setDeleteLoading(false)
    }
  }

  const clearQuizParam = useCallback(() => {
    setSearchParams((prev) => {
      if (!prev.has('quizId')) return prev
      const next = new URLSearchParams(prev)
      next.delete('quizId')
      return next
    }, { replace: true })
  }, [setSearchParams])

  const {
    spotlightId,
    phase: spotlightPhase,
    missingNotice,
    dismissMissing,
    dismissSpotlight,
  } = useItemSpotlight({
    targetId: activeView === 'list' ? linkedQuizId : null,
    items: quizzes,
    loading,
    loadError,
    scopeKey: String(classId),
    onRefetch: () => loadQuizzes(),
    onClearParam: clearQuizParam,
  })

  // 1. QUIZ TAKE VIEW
  if (activeView === 'take' && selectedQuizId) {
    return (
      <QuizTakeView
        quizId={selectedQuizId}
        onFinished={(id, attemptId) => {
          setSelectedQuizId(id)
          setSelectedAttemptId(attemptId ?? null)
          setActiveView('result')
        }}
        onCancel={() => {
          setActiveView('list')
          loadQuizzes()
        }}
      />
    )
  }

  // 2. QUIZ RESULT VIEW
  if (activeView === 'result' && selectedQuizId) {
    return (
      <QuizResultView
        quizId={selectedQuizId}
        attemptId={selectedAttemptId}
        isTeacher={isTeacher}
        onBack={() => {
          setSelectedAttemptId(null)
          setActiveView('list')
          loadQuizzes()
        }}
      />
    )
  }

  // 3. QUIZ EDITOR VIEW (Teacher)
  if (activeView === 'editor') {
    const isLocked = Boolean(editingQuiz?.isLocked)
    const deadlineLocked = isQuizDeadlineLocked(editingQuiz)
    const editorBusy = editorSubmitting || questionsLoading

    return (
      <div>
        <PageHeader
          title={editingQuiz ? 'Edit Quiz' : 'New Quiz'}
          onBack={closeEditor}
        />

        {isLocked && (
          <div
            style={{
              padding: 'var(--space-3) var(--space-4)',
              backgroundColor: 'var(--color-warning-bg)',
              border: '1px solid var(--color-warning-border)',
              borderRadius: 'var(--radius-md)',
              color: 'var(--color-warning)',
              fontSize: '13px',
              fontWeight: 500,
              marginBottom: 'var(--space-6)',
            }}
          >
            {STRINGS.quizzes.errors.lockedEditing} {STRINGS.quizzes.errors.deadlineExtendOnly}
          </div>
        )}

        <div className="content-card" style={{ marginBottom: 'var(--space-6)' }}>
          <form className="form-horizontal" onSubmit={(e) => { e.preventDefault(); handleSaveEditor(false); }}>
            <div className="form-horizontal-row">
              <label htmlFor="qz-title" className="form-horizontal-label">
                Quiz Title *
              </label>
              <div className="form-horizontal-control">
                <input
                  id="qz-title"
                  type="text"
                  className="form-input"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="e.g. Midterm Assessment: Chapter 1-4"
                  disabled={editorBusy}
                  required
                />
              </div>
            </div>

            <div className="form-horizontal-row">
              <label htmlFor="qz-desc" className="form-horizontal-label">
                Description
              </label>
              <div className="form-horizontal-control">
                <textarea
                  id="qz-desc"
                  className="form-input"
                  style={{ minHeight: '80px', resize: 'vertical' }}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Brief instructions or topics covered..."
                  disabled={editorBusy}
                />
              </div>
            </div>

            <div className="form-horizontal-row">
              <label className="form-horizontal-label">Settings</label>
              <div className="form-horizontal-control">
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: 'var(--space-4)' }}>
                  <div>
                    <label htmlFor="qz-deadline" style={{ fontSize: '13px', color: 'var(--color-text-muted)', display: 'block', marginBottom: '4px' }}>
                      Deadline (GMT+7; optional for draft)
                    </label>
                    <input
                      ref={deadlineInputRef}
                      id="qz-deadline"
                      type="datetime-local"
                      className="form-input"
                      value={deadline}
                      onChange={(e) => setDeadline(e.target.value)}
                      disabled={deadlineLocked || editorBusy}
                    />
                    {deadlineLocked && <p className="form-helper-text">{STRINGS.quizzes.errors.deadlineClosed}</p>}
                    {isLocked && !deadlineLocked && <p className="form-helper-text">{STRINGS.quizzes.errors.deadlineExtendOnly}</p>}
                  </div>

                  <div>
                    <label htmlFor="qz-time-limit" style={{ fontSize: '13px', color: 'var(--color-text-muted)', display: 'block', marginBottom: '4px' }}>
                      Time limit in minutes (optional for draft)
                    </label>
                    <input
                      id="qz-time-limit"
                      type="number"
                      min={1}
                      max={180}
                      className="form-input"
                      value={timeLimit}
                      onChange={(e) => setTimeLimit(e.target.value)}
                      disabled={isLocked || editorBusy}
                    />
                    <div
                      role="group"
                      aria-label="Time limit presets"
                      style={{ display: 'flex', flexWrap: 'wrap', gap: 'var(--space-2)', marginTop: 'var(--space-2)' }}
                    >
                      {QUIZ_TIME_LIMIT_PRESETS.map((preset) => {
                        const isActive = String(timeLimit).trim() === String(preset)
                        return (
                          <button
                            key={preset}
                            type="button"
                            className="btn btn-secondary"
                            aria-label={`Set time limit to ${preset} minutes`}
                            aria-pressed={isActive}
                            disabled={isLocked || editorBusy}
                            onClick={() => setTimeLimit((current) => applyQuizTimeLimitPreset(current, preset, { isLocked }))}
                            style={{
                              fontSize: '12px',
                              padding: '4px 10px',
                              borderColor: isActive ? 'var(--color-accent)' : 'var(--color-border)',
                              backgroundColor: isActive ? 'var(--color-accent-tint)' : 'var(--color-bg)',
                              color: isActive ? 'var(--color-accent)' : 'var(--color-text)',
                            }}
                          >
                            {preset} min
                          </button>
                        )
                      })}
                    </div>
                  </div>
                </div>

                <div style={{ display: 'flex', gap: 'var(--space-4)', marginTop: 'var(--space-3)' }}>
                  <label style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '13px', cursor: isLocked ? 'not-allowed' : 'pointer' }}>
                    <input
                      type="checkbox"
                      checked={shuffleQuestions}
                      disabled={isLocked || editorBusy}
                      onChange={(e) => setShuffleQuestions(e.target.checked)}
                      style={{ accentColor: 'var(--color-accent)' }}
                    />
                    Shuffle questions
                  </label>
                  <label style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '13px', cursor: isLocked ? 'not-allowed' : 'pointer' }}>
                    <input
                      type="checkbox"
                      checked={shuffleOptions}
                      disabled={isLocked || editorBusy}
                      onChange={(e) => setShuffleOptions(e.target.checked)}
                      style={{ accentColor: 'var(--color-accent)' }}
                    />
                    Shuffle options
                  </label>
                </div>
              </div>
            </div>
          </form>
        </div>

        {/* Questions Cards */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)', marginBottom: 'var(--space-6)' }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
            <h3 style={{ fontSize: '18px', fontWeight: 700, margin: 0 }}>
              Questions ({questions.length})
            </h3>
          </div>

          {questionsLoading ? (
            <div style={{ textAlign: 'center', padding: '24px 0' }}>
              <Loading label={STRINGS.common.loading} />
            </div>
          ) : (
            <>
              {questions.map((q, qIdx) => (
                <div key={q.id} className="content-card">
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 'var(--space-3)' }}>
                    <span style={{ fontWeight: 700, fontSize: '14px', color: 'var(--color-text-muted)' }}>
                      Question {qIdx + 1}
                    </span>
                    {!isLocked && (editingQuiz?.status !== 'PUBLISHED' || questions.length > 1) && (
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => removeQuestion(qIdx)}
                        disabled={editorSubmitting}
                        style={{ fontSize: '12px', padding: '4px 8px', color: 'var(--color-danger)' }}
                      >
                        Remove
                      </button>
                    )}
                  </div>

                  <div className="form-group" style={{ marginBottom: 'var(--space-4)' }}>
                    <input
                      type="text"
                      className="form-input"
                      placeholder="Enter question text..."
                      aria-label={questionLabel('questionLabel', qIdx)}
                      aria-invalid={questionErrors[qIdx] === STRINGS.quizzes.errors.questionContentInvalid || undefined}
                      aria-describedby={questionErrors[qIdx] ? `qz-question-error-${qIdx}` : undefined}
                      value={q.text}
                      onChange={(e) => updateQuestionText(qIdx, e.target.value)}
                      disabled={isLocked || editorSubmitting}
                    />
                  </div>

                  <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
                    {q.options.map((opt, optIdx) => (
                      <div key={optIdx} style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
                        <input
                          type="radio"
                          name={`correct-${q.id}`}
                          checked={q.correctIndex === optIdx}
                          disabled={isLocked || editorSubmitting}
                          onChange={() => updateCorrectIndex(qIdx, optIdx)}
                          style={{ accentColor: 'var(--color-accent)' }}
                          title="Mark as correct answer"
                          aria-label={questionLabel('correctLabel', qIdx, optIdx)}
                        />
                        <input
                          type="text"
                          className="form-input"
                          placeholder={`Option ${optIdx + 1}`}
                          aria-label={questionLabel('optionLabel', qIdx, optIdx)}
                          aria-invalid={(questionErrors[qIdx] === STRINGS.quizzes.errors.optionContentInvalid && !isOptionValid(opt)) || undefined}
                          aria-describedby={questionErrors[qIdx] ? `qz-question-error-${qIdx}` : undefined}
                          value={opt}
                          onChange={(e) => updateOptionText(qIdx, optIdx, e.target.value)}
                          disabled={isLocked || editorSubmitting}
                        />
                      </div>
                    ))}
                  </div>

                  {questionErrors[qIdx] && <FieldError id={`qz-question-error-${qIdx}`} message={questionErrors[qIdx]} />}
                </div>
              ))}

              {!isLocked && (
                <div style={{ display: 'flex', justifyContent: 'flex-start' }}>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={addQuestion}
                    disabled={editorSubmitting}
                    style={{ fontSize: '13px', padding: '6px 14px' }}
                  >
                    + Add Question
                  </button>
                </div>
              )}
            </>
          )}
        </div>

        {editorError && <FieldError message={editorError} />}

        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 'var(--space-3)', marginTop: 'var(--space-6)' }}>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={closeEditor}
            disabled={editorSubmitting}
          >
            Cancel
          </button>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => handleSaveEditor(false)}
            disabled={editorBusy || editorLoadFailed}
          >
            {editorSubmitting ? <Loading size={14} label="" /> : (editingQuiz?.status === 'PUBLISHED' ? STRINGS.quizzes.saveChangesBtn : 'Save as Draft')}
          </button>
          {editingQuiz?.status !== 'PUBLISHED' && (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => handleSaveEditor(true)}
              disabled={editorBusy || editorLoadFailed}
            >
              {editorSubmitting ? <Loading size={14} label="" /> : 'Save & Publish'}
            </button>
          )}
        </div>
      </div>
    )
  }

  // 4. MAIN QUIZZES LIST
  return (
    <div>
      <PageHeader
        title={STRINGS.quizzes.title}
        actions={
          isTeacher && (
            <button type="button" className="btn btn-primary" onClick={openCreateEditor}>
              {STRINGS.quizzes.createBtn}
            </button>
          )
        }
      />

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} />
        </div>
      ) : loadError ? (
        <div className="class-error-banner" role="alert">
          <p className="class-error-banner-text class-error-banner-text--with-image">
            <AssetImage slot="ui-warning" alt="" width={16} height={16} />
            {loadError}
          </p>
          <button type="button" className="btn btn-secondary" onClick={loadQuizzes}>
            {STRINGS.classes.retryBtn}
          </button>
        </div>
      ) : quizzes.length === 0 ? (
        <>
          {missingNotice && (
            <div className="spotlight-missing-banner" role="alert">
              <p className="spotlight-missing-text">
                <AssetImage slot="ui-warning" alt="" width={16} height={16} />
                {STRINGS.stream.spotlight.quizUnavailable}
              </p>
              <button
                type="button"
                className="spotlight-missing-close"
                onClick={dismissMissing}
                aria-label={STRINGS.stream.spotlight.dismiss}
              >
                <AssetImage slot="ui-close" alt="" width={14} height={14} />
              </button>
            </div>
          )}
          <EmptyState
            message={isTeacher ? STRINGS.quizzes.emptyTeacher : STRINGS.quizzes.emptyStudent}
            slot="empty-quizzes"
          />
        </>
      ) : (
        <>
          {missingNotice && (
            <div className="spotlight-missing-banner" role="alert">
              <p className="spotlight-missing-text">
                <AssetImage slot="ui-warning" alt="" width={16} height={16} />
                {STRINGS.stream.spotlight.quizUnavailable}
              </p>
              <button
                type="button"
                className="spotlight-missing-close"
                onClick={dismissMissing}
                aria-label={STRINGS.stream.spotlight.dismiss}
              >
                <AssetImage slot="ui-close" alt="" width={14} height={14} />
              </button>
            </div>
          )}
          <div
            className={`list-rows-container ${spotlightId ? 'list-rows-container--spotlight-scope is-spotlighting' : ''}`}
            data-spotlight-phase={spotlightPhase || undefined}
          >
            {quizzes.map((quiz) => {
              const isSpotlightTarget = spotlightId !== null && String(quiz.id) === String(spotlightId)
            const isPublished = quiz.status === 'PUBLISHED'
            const isWaitingCollection =
              !isTeacher &&
              quiz.studentStatus === 'IN_PROGRESS' &&
              Boolean(quiz.effectiveEndTime && quiz.serverTime && new Date(quiz.serverTime) >= new Date(quiz.effectiveEndTime))

            let statusLabel
            if (isTeacher) {
              statusLabel = isPublished ? STRINGS.quizzes.badges.published : STRINGS.quizzes.badges.draft
            } else if (quiz.studentStatus === 'SUBMITTED') {
              statusLabel = STRINGS.quizzes.badges.submitted
            } else if (isWaitingCollection) {
              statusLabel = STRINGS.quizzes.badges.waitingSubmission
            } else if (quiz.studentStatus === 'IN_PROGRESS') {
              statusLabel = STRINGS.quizzes.badges.inProgress
            } else if (quiz.studentStatus === 'EXPIRED') {
              statusLabel = STRINGS.quizzes.badges.expired
            } else {
              statusLabel = STRINGS.quizzes.badges.notStarted
            }

            return (
              <div
                key={quiz.id}
                data-spotlight-id={String(quiz.id)}
                className={`list-row-card ${isSpotlightTarget ? 'is-spotlight-target' : ''}`}
                data-spotlight-phase={isSpotlightTarget ? spotlightPhase || undefined : undefined}
                onPointerDown={spotlightId && !isSpotlightTarget ? dismissSpotlight : undefined}
              >
                <div className="list-row-left">
                  <div className="list-row-info">
                    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
                      <span className="list-row-title">{quiz.title}</span>
                      <StatusBadge status={statusLabel} />
                    </div>
                    <div className="list-row-subtitle" style={{ display: 'flex', gap: 'var(--space-3)', alignItems: 'center', marginTop: '2px' }}>
                      <span>{formatCount(quiz.questionCount ?? quiz.questions?.length ?? 0, 'question')}</span>
                      <span>•</span>
                      <span>{quiz.timeLimit != null ? `${quiz.timeLimit} mins` : STRINGS.quizzes.noTimeLimit}</span>
                      <span>•</span>
                      <span>
                        {formatQuizDeadlineLabel(quiz.deadline, STRINGS.quizzes.noDeadline)}
                      </span>
                      {isTeacher && (
                        <>
                          <span>•</span>
                          <span>{formatCount(quiz.attemptCount || 0, 'attempt')}</span>
                        </>
                      )}
                    </div>
                  </div>
                </div>

                <div className="list-row-right">
                  {isTeacher ? (
                    <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'flex-end', gap: 'var(--space-2)' }}>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => {
                          setSelectedQuizId(quiz.id)
                          setSelectedAttemptId(null)
                          setActiveView('result')
                        }}
                        style={{ fontSize: '13px', padding: '6px 12px' }}
                      >
                        Results
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => openEditEditor(quiz)}
                        aria-label={`${STRINGS.quizzes.editBtn}: ${quiz.title}`}
                        style={{ fontSize: '13px', padding: '6px 10px' }}
                      >
                        <AssetImage slot="ui-edit" alt="" width={14} height={14} />
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => setDeleteTarget(quiz)}
                        aria-label={`${STRINGS.quizzes.deleteBtn}: ${quiz.title}`}
                        disabled={quiz.isLocked || deleteLoading}
                        style={{ fontSize: '13px', padding: '6px 10px', color: 'var(--color-danger)' }}
                      >
                        <AssetImage slot="ui-trash" alt="" width={14} height={14} />
                      </button>
                      {quiz.isLocked && <small style={{ flexBasis: '100%', textAlign: 'right', color: 'var(--color-text-muted)' }}>
                        {STRINGS.quizzes.errors.deleteLocked}
                      </small>}
                    </div>
                  ) : (
                    <div>
                      {quiz.studentStatus === 'SUBMITTED' ? (
                        <button
                          type="button"
                          className="btn btn-secondary"
                          onClick={() => {
                            setSelectedQuizId(quiz.id)
                            setSelectedAttemptId(quiz.attemptId ?? null)
                            setActiveView('result')
                          }}
                          style={{ fontSize: '13px', padding: '6px 14px' }}
                        >
                          {STRINGS.quizzes.viewResultsBtn}
                        </button>
                      ) : isWaitingCollection ? (
                        <button
                          type="button"
                          className="btn btn-secondary"
                          onClick={() => {
                            setSelectedQuizId(quiz.id)
                            setActiveView('take')
                          }}
                          style={{ fontSize: '13px', padding: '6px 14px' }}
                        >
                          {STRINGS.quizzes.waitingSubmissionBtn}
                        </button>
                      ) : quiz.studentStatus === 'EXPIRED' ? (
                        <button
                          type="button"
                          className="btn btn-secondary"
                          disabled
                          style={{ fontSize: '13px', padding: '6px 14px', opacity: 0.6 }}
                        >
                          {STRINGS.quizzes.badges.expired}
                        </button>
                      ) : (
                        <button
                          type="button"
                          className="btn btn-primary"
                          onClick={() => {
                            setSelectedQuizId(quiz.id)
                            setActiveView('take')
                          }}
                          style={{ fontSize: '13px', padding: '6px 14px' }}
                        >
                          {quiz.studentStatus === 'IN_PROGRESS' ? STRINGS.quizzes.continueBtn : STRINGS.quizzes.startBtn}
                        </button>
                      )}
                    </div>
                  )}
                </div>
              </div>
            )
          })}
          </div>
        </>
      )}

      {/* Delete Confirmation */}
      <ConfirmModal
        open={Boolean(deleteTarget)}
        title={STRINGS.quizzes.deleteConfirmTitle}
        message={STRINGS.quizzes.deleteConfirmMsg.replace('{title}', deleteTarget?.title || '')}
        confirmLabel={STRINGS.common.delete}
        cancelLabel={STRINGS.common.cancel}
        danger
        loading={deleteLoading}
        onConfirm={handleDeleteConfirm}
        onCancel={() => { if (!deleteLoading) setDeleteTarget(null) }}
      />
    </div>
  )
}
