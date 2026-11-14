import { useState, useEffect } from 'react'
import { quizService } from '../../services/quizService.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import QuizTakeView from './QuizTakeView.jsx'
import QuizResultView from './QuizResultView.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

/**
 * QuizzesTab — ui-spec §6.2, FE-QZ-01, FE-QZ-02
 */
export default function QuizzesTab({ classId, isTeacher }) {
  const { showToast } = useToast()
  const [quizzes, setQuizzes] = useState([])
  const [loading, setLoading] = useState(true)

  // Sub-views: 'list' | 'take' | 'result' | 'editor'
  const [activeView, setActiveView] = useState('list')
  const [selectedQuizId, setSelectedQuizId] = useState(null)

  // Quiz Editor state
  const [editingQuiz, setEditingQuiz] = useState(null)
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [deadline, setDeadline] = useState('')
  const [timeLimit, setTimeLimit] = useState(30)
  const [shuffleQuestions, setShuffleQuestions] = useState(false)
  const [shuffleOptions, setShuffleOptions] = useState(false)
  const [questions, setQuestions] = useState([])
  const [editorSubmitting, setEditorSubmitting] = useState(false)
  const [editorError, setEditorError] = useState('')

  // Delete modal
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  const loadQuizzes = async () => {
    try {
      setLoading(true)
      const data = await quizService.getQuizzes(classId)
      setQuizzes(data)
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Failed to load quizzes.' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadQuizzes()
  }, [classId])

  const openCreateEditor = () => {
    setEditingQuiz(null)
    setTitle('')
    setDescription('')
    // default deadline: 7 days from now
    const d = new Date(Date.now() + 7 * 24 * 3600 * 1000)
    setDeadline(d.toISOString().slice(0, 16))
    setTimeLimit(30)
    setShuffleQuestions(false)
    setShuffleOptions(false)
    setQuestions([
      {
        id: `q-${Date.now()}-1`,
        text: '',
        options: ['', '', '', ''],
        correctIndex: 0,
      },
    ])
    setEditorError('')
    setActiveView('editor')
  }

  const openEditEditor = (quiz) => {
    setEditingQuiz(quiz)
    setTitle(quiz.title)
    setDescription(quiz.description || '')
    setDeadline(new Date(quiz.deadline).toISOString().slice(0, 16))
    setTimeLimit(quiz.timeLimit || 30)
    setShuffleQuestions(Boolean(quiz.shuffleQuestions))
    setShuffleOptions(Boolean(quiz.shuffleOptions))
    setQuestions(quiz.questions || [])
    setEditorError('')
    setActiveView('editor')
  }

  const addQuestion = () => {
    setQuestions([
      ...questions,
      {
        id: `q-${Date.now()}-${questions.length + 1}`,
        text: '',
        options: ['', '', '', ''],
        correctIndex: 0,
      },
    ])
  }

  const removeQuestion = (index) => {
    if (questions.length <= 1) return
    setQuestions(questions.filter((_, i) => i !== index))
  }

  const updateQuestionText = (index, val) => {
    const updated = [...questions]
    updated[index].text = val
    setQuestions(updated)
  }

  const updateOptionText = (qIndex, optIndex, val) => {
    const updated = [...questions]
    updated[qIndex].options[optIndex] = val
    setQuestions(updated)
  }

  const updateCorrectIndex = (qIndex, optIndex) => {
    const updated = [...questions]
    updated[qIndex].correctIndex = optIndex
    setQuestions(updated)
  }

  const handleSaveDraft = async () => {
    setEditorError('')
    if (!title.trim()) {
      setEditorError(STRINGS.quizzes.errors.titleRequired)
      return
    }

    setEditorSubmitting(true)
    try {
      const payload = {
        title,
        description,
        deadline: new Date(deadline).toISOString(),
        timeLimit: Number(timeLimit),
        shuffleQuestions,
        shuffleOptions,
        questions,
      }

      if (editingQuiz) {
        await quizService.updateQuiz(editingQuiz.id, payload)
        showToast({ type: 'success', message: 'Quiz draft saved.' })
      } else {
        await quizService.createQuiz(classId, payload)
        showToast({ type: 'success', message: 'Quiz draft created.' })
      }
      setActiveView('list')
      loadQuizzes()
    } catch (err) {
      setEditorError(err.message || 'Failed to save quiz.')
    } finally {
      setEditorSubmitting(false)
    }
  }

  const handlePublish = async () => {
    setEditorError('')
    setEditorSubmitting(true)
    try {
      const payload = {
        title,
        description,
        deadline: new Date(deadline).toISOString(),
        timeLimit: Number(timeLimit),
        shuffleQuestions,
        shuffleOptions,
        questions,
      }

      let qId = editingQuiz?.id
      if (editingQuiz) {
        await quizService.updateQuiz(editingQuiz.id, payload)
      } else {
        const created = await quizService.createQuiz(classId, payload)
        qId = created.id
      }

      await quizService.publishQuiz(qId)
      showToast({ type: 'success', message: 'Quiz published successfully!' })
      setActiveView('list')
      loadQuizzes()
    } catch (err) {
      setEditorError(err.message || 'Failed to publish quiz.')
    } finally {
      setEditorSubmitting(false)
    }
  }

  const handleDeleteConfirm = async () => {
    if (!deleteTarget) return
    setDeleteLoading(true)
    try {
      await quizService.deleteQuiz(deleteTarget.id)
      showToast({ type: 'success', message: 'Quiz deleted successfully.' })
      setDeleteTarget(null)
      loadQuizzes()
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Cannot delete quiz.' })
    } finally {
      setDeleteLoading(false)
    }
  }

  // Switch to sub-views
  if (activeView === 'take' && selectedQuizId) {
    return (
      <QuizTakeView
        quizId={selectedQuizId}
        onFinished={(id) => {
          setSelectedQuizId(id)
          setActiveView('result')
          loadQuizzes()
        }}
        onCancel={() => {
          setActiveView('list')
          loadQuizzes()
        }}
      />
    )
  }

  if (activeView === 'result' && selectedQuizId) {
    return (
      <QuizResultView
        quizId={selectedQuizId}
        isTeacher={isTeacher}
        onBack={() => {
          setActiveView('list')
          loadQuizzes()
        }}
      />
    )
  }

  // Quiz Editor View (Teacher)
  if (activeView === 'editor') {
    const isLocked = Boolean(editingQuiz?.isLocked)

    return (
      <div style={{ maxWidth: '800px', margin: '0 auto', paddingBottom: 'var(--space-12)' }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 'var(--space-6)' }}>
          <h2 style={{ fontSize: '22px', fontWeight: 700, margin: 0, color: 'var(--color-text)' }}>
            {editingQuiz ? 'Edit Quiz' : STRINGS.quizzes.createBtn}
          </h2>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => setActiveView('list')}
            disabled={editorSubmitting}
          >
            {STRINGS.common.cancel}
          </button>
        </div>

        {isLocked && (
          <div
            style={{
              padding: 'var(--space-3) var(--space-4)',
              backgroundColor: 'var(--color-warning-bg)',
              border: '1px solid var(--color-warning-border)',
              borderRadius: 'var(--radius-sm)',
              color: 'var(--color-warning)',
              fontSize: '13px',
              fontWeight: 500,
              marginBottom: 'var(--space-6)',
            }}
          >
            {STRINGS.quizzes.errors.lockedEditing} Only title, description, and extending deadline can be modified.
          </div>
        )}

        <div className="content-card" style={{ marginBottom: 'var(--space-6)' }}>
          <div className="form-group">
            <label htmlFor="qz-title" className="form-label">{STRINGS.quizzes.quizTitleLabel} *</label>
            <input
              id="qz-title"
              type="text"
              className="form-input"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder={STRINGS.quizzes.quizTitlePlaceholder}
              disabled={editorSubmitting}
            />
          </div>

          <div className="form-group">
            <label htmlFor="qz-desc" className="form-label">{STRINGS.quizzes.descriptionLabel}</label>
            <textarea
              id="qz-desc"
              rows={2}
              className="form-textarea"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder={STRINGS.quizzes.descriptionPlaceholder}
              disabled={editorSubmitting}
            />
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 'var(--space-4)' }}>
            <div className="form-group">
              <label htmlFor="qz-deadline" className="form-label">{STRINGS.quizzes.deadlineLabel} *</label>
              <input
                id="qz-deadline"
                type="datetime-local"
                className="form-input"
                value={deadline}
                onChange={(e) => setDeadline(e.target.value)}
                disabled={editorSubmitting}
              />
            </div>

            <div className="form-group">
              <label htmlFor="qz-timelimit" className="form-label">{STRINGS.quizzes.timeLimitLabel} *</label>
              <input
                id="qz-timelimit"
                type="number"
                min={1}
                max={180}
                className="form-input"
                value={timeLimit}
                onChange={(e) => setTimeLimit(e.target.value)}
                disabled={isLocked || editorSubmitting}
              />
            </div>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)', marginTop: 'var(--space-2)' }}>
            <label style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '14px', cursor: isLocked ? 'not-allowed' : 'pointer' }}>
              <input
                type="checkbox"
                checked={shuffleQuestions}
                disabled={isLocked || editorSubmitting}
                onChange={(e) => setShuffleQuestions(e.target.checked)}
                style={{ accentColor: 'var(--color-accent)' }}
              />
              {STRINGS.quizzes.shuffleQuestionsLabel}
            </label>

            <label style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '14px', cursor: isLocked ? 'not-allowed' : 'pointer' }}>
              <input
                type="checkbox"
                checked={shuffleOptions}
                disabled={isLocked || editorSubmitting}
                onChange={(e) => setShuffleOptions(e.target.checked)}
                style={{ accentColor: 'var(--color-accent)' }}
              />
              {STRINGS.quizzes.shuffleOptionsLabel}
            </label>
          </div>
        </div>

        {/* Questions list */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-6)', marginBottom: 'var(--space-6)' }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
            <h3 style={{ fontSize: '18px', fontWeight: 700, margin: 0, color: 'var(--color-text)' }}>
              Questions ({questions.length})
            </h3>
            {!isLocked && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={addQuestion}
                disabled={editorSubmitting}
                style={{ fontSize: '13px' }}
              >
                + {STRINGS.quizzes.addQuestionBtn}
              </button>
            )}
          </div>

          {questions.map((q, qIndex) => (
            <div key={q.id} className="content-card">
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 'var(--space-3)' }}>
                <span style={{ fontWeight: 600, fontSize: '15px' }}>
                  {STRINGS.quizzes.questionNum} {qIndex + 1}
                </span>
                {!isLocked && questions.length > 1 && (
                  <button
                    type="button"
                    onClick={() => removeQuestion(qIndex)}
                    disabled={editorSubmitting}
                    style={{ background: 'none', border: 'none', color: 'var(--color-danger)', cursor: 'pointer', fontSize: '13px' }}
                  >
                    Remove
                  </button>
                )}
              </div>

              <div className="form-group">
                <input
                  type="text"
                  className="form-input"
                  value={q.text}
                  onChange={(e) => updateQuestionText(qIndex, e.target.value)}
                  placeholder={STRINGS.quizzes.questionTextPlaceholder}
                  disabled={isLocked || editorSubmitting}
                />
              </div>

              <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
                <span style={{ fontSize: '13px', fontWeight: 500, color: 'var(--color-text-muted)' }}>
                  Options & Correct Answer:
                </span>
                {q.options.map((opt, optIndex) => (
                  <div key={optIndex} style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
                    <input
                      type="radio"
                      name={`correct-${q.id}`}
                      checked={q.correctIndex === optIndex}
                      disabled={isLocked || editorSubmitting}
                      onChange={() => updateCorrectIndex(qIndex, optIndex)}
                      style={{ accentColor: 'var(--color-accent)', width: '16px', height: '16px' }}
                      title={STRINGS.quizzes.correctAnswerLabel}
                    />
                    <input
                      type="text"
                      className="form-input"
                      value={opt}
                      onChange={(e) => updateOptionText(qIndex, optIndex, e.target.value)}
                      placeholder={`${STRINGS.quizzes.optionPlaceholder} ${optIndex + 1}`}
                      disabled={isLocked || editorSubmitting}
                      style={{ flex: 1 }}
                    />
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>

        <FieldError message={editorError} />

        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 'var(--space-3)', marginTop: 'var(--space-6)' }}>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={handleSaveDraft}
            disabled={editorSubmitting}
          >
            {STRINGS.quizzes.saveDraftBtn}
          </button>
          <button
            type="button"
            className="btn btn-primary"
            onClick={handlePublish}
            disabled={editorSubmitting}
          >
            {editorSubmitting ? <Loading label={STRINGS.common.processing} /> : STRINGS.quizzes.publishBtn}
          </button>
        </div>
      </div>
    )
  }

  // Quizzes List View
  return (
    <div>
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 'var(--space-6)' }}>
        <h2 style={{ fontSize: '20px', fontWeight: 700, margin: 0, color: 'var(--color-text)' }}>
          {STRINGS.quizzes.title}
        </h2>
        {isTeacher && (
          <button type="button" className="btn btn-primary" onClick={openCreateEditor}>
            + {STRINGS.quizzes.createBtn}
          </button>
        )}
      </div>

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} />
        </div>
      ) : quizzes.length === 0 ? (
        <EmptyState
          message={isTeacher ? STRINGS.quizzes.emptyTeacher : STRINGS.quizzes.emptyStudent}
          slot="empty-quizzes"
        />
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
          {quizzes.map((quiz) => {
            const isPublished = quiz.status === 'PUBLISHED'
            const badgeClass = isTeacher
              ? isPublished ? 'badge-published' : 'badge-draft'
              : `badge-${(quiz.studentStatus || 'notstarted').toLowerCase().replace('_', '')}`

            const badgeLabel = isTeacher
              ? STRINGS.quizzes.badges[quiz.status.toLowerCase()] || quiz.status
              : quiz.studentStatus?.replace('_', ' ') || 'Not Started'

            return (
              <div
                key={quiz.id}
                className="content-card"
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  padding: 'var(--space-4) var(--space-6)',
                }}
              >
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)', marginBottom: '4px' }}>
                    <span className={`badge ${badgeClass}`}>{badgeLabel}</span>
                    <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text)', margin: 0 }}>
                      {quiz.title}
                    </h3>
                  </div>

                  {quiz.description && (
                    <p style={{ fontSize: '13px', color: 'var(--color-text-muted)', margin: '0 0 6px' }}>
                      {quiz.description}
                    </p>
                  )}

                  <div style={{ display: 'flex', gap: 'var(--space-4)', fontSize: '12px', color: 'var(--color-text-faint)' }}>
                    <span>Deadline: {new Date(quiz.deadline).toLocaleDateString('en-US', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })}</span>
                    <span>•</span>
                    <span>{quiz.timeLimit} mins</span>
                    <span>•</span>
                    <span>{quiz.questions?.length || 0} questions</span>
                    {isTeacher && (
                      <>
                        <span>•</span>
                        <span>{quiz.attemptCount || 0} attempts</span>
                      </>
                    )}
                  </div>
                </div>

                <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                  {isTeacher ? (
                    <>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => {
                          setSelectedQuizId(quiz.id)
                          setActiveView('result')
                        }}
                        style={{ fontSize: '13px', padding: '6px 12px' }}
                      >
                        Submissions ({quiz.attemptCount || 0})
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => openEditEditor(quiz)}
                        style={{ fontSize: '13px', padding: '6px 12px' }}
                      >
                        {STRINGS.common.edit}
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => setDeleteTarget(quiz)}
                        style={{ fontSize: '13px', padding: '6px 10px', color: 'var(--color-danger)' }}
                      >
                        {STRINGS.common.delete}
                      </button>
                    </>
                  ) : (
                    <>
                      {quiz.studentStatus === 'SUBMITTED' ? (
                        <button
                          type="button"
                          className="btn btn-secondary"
                          onClick={() => {
                            setSelectedQuizId(quiz.id)
                            setActiveView('result')
                          }}
                          style={{ fontSize: '13px', padding: '6px 14px' }}
                        >
                          {STRINGS.quizzes.viewResultsBtn} ({quiz.score !== null ? Number(quiz.score).toFixed(2) : '—'})
                        </button>
                      ) : quiz.studentStatus === 'EXPIRED' ? (
                        <button type="button" className="btn btn-secondary" disabled style={{ fontSize: '13px' }}>
                          Expired
                        </button>
                      ) : (
                        <button
                          type="button"
                          className="btn btn-primary"
                          onClick={() => {
                            setSelectedQuizId(quiz.id)
                            setActiveView('take')
                          }}
                          style={{ fontSize: '13px', padding: '6px 16px' }}
                        >
                          {quiz.studentStatus === 'IN_PROGRESS'
                            ? STRINGS.quizzes.continueBtn
                            : STRINGS.quizzes.startBtn}
                        </button>
                      )}
                    </>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      )}

      {/* Delete Quiz Modal */}
      <ConfirmModal
        open={Boolean(deleteTarget)}
        title={STRINGS.quizzes.deleteConfirmTitle}
        message={STRINGS.quizzes.deleteConfirmMsg}
        confirmLabel={STRINGS.common.delete}
        danger
        loading={deleteLoading}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  )
}
