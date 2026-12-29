import { useEffect, useState } from 'react'
import { quizService } from '../../services/quizService.js'
import { statusLabel } from '../../services/overviewData.js'
import { formatDateTimeGmt7 } from '../../utils/dateTime.js'
import { formatScore } from '../../utils/formatScore.js'
import PageHeader from '../PageHeader.jsx'
import StatusBadge from '../StatusBadge.jsx'

// Opening a global item only reads metadata. Attempt creation needs an explicit action.
export default function QuizLinkedView({ quizId, classId, isTeacher, onBack, onEdit, onTake, onResult }) {
  const [state, setState] = useState(null)
  const [retry, setRetry] = useState(0)
  useEffect(() => {
    let current = true
    setState(null)
    if (!/^[1-9]\d*$/.test(quizId)) {
      setState({ error: 'This quiz is not available.' })
      return
    }
    quizService.getQuizById(quizId).then((quiz) => {
      if (current) setState(String(quiz.classId) === String(classId) ? { quiz } : { error: 'This quiz is not available in this class.' })
    }).catch((error) => {
      if (current) setState({ error: [403, 404].includes(error.status) ? 'This quiz is not available.' : 'Unable to load this quiz.', canRetry: ![403, 404].includes(error.status) })
    })
    return () => { current = false }
  }, [quizId, classId, retry])
  if (!state) return <p role="status">Loading quiz...</p>
  if (state.error) return <div><PageHeader title="Quiz unavailable" onBack={onBack} /><p role="alert">{state.error}</p>{state.canRetry && <button className="btn btn-secondary" onClick={() => setRetry((n) => n + 1)}>Retry</button>}</div>
  const { quiz } = state
  return <section>
    <PageHeader title={quiz.title} onBack={onBack} />
    <p className="multiline-text">{quiz.description}</p>
    <p><StatusBadge status={statusLabel(quiz, isTeacher ? 'TEACHER' : 'STUDENT')} /></p>
    <p>Deadline (GMT+7): {quiz.deadline ? formatDateTimeGmt7(quiz.deadline) : 'No deadline'}</p>
    <p>{quiz.questionCount} questions</p>
    {!isTeacher && quiz.score != null && <p>Score: {formatScore(quiz.score)}/10</p>}
    <div className="global-quiz-actions">
      {isTeacher ? <>
        <button type="button" className="btn btn-secondary" onClick={() => onEdit(quiz)}>Edit Quiz</button>
        {quiz.status === 'PUBLISHED' && <button type="button" className="btn btn-secondary" onClick={() => onResult(quiz)}>Results</button>}
      </> : <>
        {['NOT_STARTED', 'IN_PROGRESS'].includes(quiz.studentStatus) && <button type="button" className="btn btn-primary" onClick={() => onTake(quiz)}>{quiz.studentStatus === 'IN_PROGRESS' ? 'Continue Quiz' : 'Start Quiz'}</button>}
        {quiz.studentStatus === 'SUBMITTED' && <button type="button" className="btn btn-secondary" onClick={() => onResult(quiz)}>View Results</button>}
      </>}
    </div>
  </section>
}
