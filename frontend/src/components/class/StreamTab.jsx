import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { streamService } from '../../services/streamService.js'
import { authService } from '../../services/authService.js'
import { formatDateTimeGmt7 } from '../../utils/dateTime.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import '../../styles/classStream.css'

const TYPE_LABEL = { DOCUMENT: 'Document', QUIZ: 'Quiz', ASSIGNMENT: 'Assignment' }
const TYPE_BADGE_CLASS = {
  DOCUMENT: 'stream-badge stream-badge--document',
  QUIZ: 'stream-badge stream-badge--quiz',
  ASSIGNMENT: 'stream-badge stream-badge--assignment',
}
const SOURCE_LABEL = { documents: 'Documents', quizzes: 'Quizzes', assignments: 'Assignments' }

export default function StreamTab({ classId }) {
  const [user, setUser] = useState(() => authService.getCurrentUser())
  const [retry, setRetry] = useState(0)
  const [state, setState] = useState(null)
  const previous = useRef(null)
  const scope = `${user?.id}:${user?.role}:${classId}`
  useEffect(() => authService.subscribe(setUser), [])
  useEffect(() => {
    const controller = new AbortController()
    setState({ scope, loading: true })
    const retained = previous.current?.scope === scope ? previous.current.data : undefined
    streamService.getClassStream(classId, { signal: controller.signal, previous: retained }).then((data) => {
      if (controller.signal.aborted) return
      previous.current = { scope, data }
      setState({ scope, data })
    }).catch((error) => {
      if (controller.signal.aborted) return
      previous.current = null
      setState({ scope, error, unavailable: [401, 403, 404].includes(error.status ?? error.response?.status) })
    })
    return () => controller.abort()
  }, [classId, scope, retry])
  if (state?.scope !== scope || state.loading) return <div role="status"><Loading label="Loading stream..." /></div>
  if (state.error) return <section>
    <p role="alert">{state.unavailable ? 'Stream is not available for this class.' : 'Unable to load stream content.'}</p>
    {state.unavailable ? <Link to="/classes">Back to Classes</Link> : <button className="btn btn-secondary" onClick={() => setRetry((n) => n + 1)}>Retry</button>}
  </section>
  const { events, failures } = state.data
  return <section aria-label="Class stream">
    {failures.length > 0 && <div className="stream-error" role="alert">
      <p>{events.length ? 'Partial results. Some content could not be loaded:' : 'Unable to load stream content:'} {failures.map((name) => SOURCE_LABEL[name]).join(', ')}.</p>
      <button className="btn btn-secondary" onClick={() => setRetry((n) => n + 1)}>Retry</button>
    </div>}
    {!events.length && !failures.length && <EmptyState message="No posts yet." slot="empty-stream" />}
    {events.length > 0 && <ul className="stream-events" aria-label="Stream content">
      {events.map((event) => <li key={event.key}>
        <Link className="stream-event" to={event.targetPath} aria-label={`Open ${TYPE_LABEL[event.kind]}: ${event.title}`}>
          <span className={TYPE_BADGE_CLASS[event.kind] || 'badge badge-published'}>{TYPE_LABEL[event.kind]}</span>
          <div className="stream-event-body">
            <h3>{event.title}</h3>
            <p>{event.timeLabel}: <time dateTime={event.occurredAt}>{formatDateTimeGmt7(event.occurredAt)} GMT+7</time></p>
            {event.deadline && <p>Deadline: {formatDateTimeGmt7(event.deadline)} GMT+7</p>}
            {event.fileName && <p>File: {event.fileName}</p>}
          </div>
          <span className="stream-event-action" aria-hidden="true">View</span>
        </Link>
      </li>)}
    </ul>}
  </section>
}
