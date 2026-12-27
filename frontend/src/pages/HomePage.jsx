import { useState, useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import Loading from '../components/Loading.jsx'
import EmptyState from '../components/EmptyState.jsx'
import { authService } from '../services/authService.js'
import { overviewService } from '../services/overviewService.js'
import { buildHomeOverview } from '../services/overviewHomeData.js'
import { formatDateTimeGmt7 } from '../utils/dateTime.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import { STRINGS } from '../constants/strings.js'
import '../styles/globalResources.css'

const KIND_LABEL = { DOCUMENT: 'Document', QUIZ: 'Quiz', ASSIGNMENT: 'Assignment' }
const SOURCE_LABEL = { documents: 'Documents', quizzes: 'Quizzes', assignments: 'Assignments' }

/**
 * HomePage — PB-01.03 (B09)
 * Global home page showing Recent Activity (top 15, STAB-09 ordering) and
 * Upcoming Deadlines (top 6, serverTime-based) from authorized class APIs.
 */
export default function HomePage() {
  useDocumentTitle(STRINGS.overview?.home?.title || 'Home')
  const [user, setUser] = useState(authService.getCurrentUser)
  const scope = `${user?.id}:${user?.role}:${localStorage.getItem('jwt') || ''}`
  const scopeNow = () => {
    const current = authService.getCurrentUser()
    return `${current?.id}:${current?.role}:${localStorage.getItem('jwt') || ''}`
  }

  const [classesState, setClassesState] = useState(null)
  const [result, setResult] = useState(null)
  const [retry, setRetry] = useState(0)
  const [classRetry, setClassRetry] = useState(0)
  const [accessNotice, setAccessNotice] = useState(null)

  const deniedClasses = useRef(null)
  const generation = useRef(0)
  const previous = useRef(null)

  useEffect(() => authService.subscribe(setUser), [])

  useEffect(() => {
    const controller = new AbortController()
    setClassesState(null)
    setResult(null)
    previous.current = null
    const denied = deniedClasses.current?.scope === scope ? deniedClasses.current.ids : []
    setAccessNotice((notice) => (notice?.scope === scope ? notice : null))

    overviewService.getUserClasses({ signal: controller.signal }).then((classes) => {
      if (!controller.signal.aborted && scopeNow() === scope) {
        const list = Array.isArray(classes) ? classes.filter((cls) => !denied.includes(cls.id)) : []
        setClassesState({ scope, classes: list })
        deniedClasses.current = null
      }
    }).catch((error) => {
      if (!controller.signal.aborted && scopeNow() === scope) {
        setClassesState({ scope, error })
      }
    })

    return () => controller.abort()
  }, [scope, classRetry])

  useEffect(() => {
    if (classesState?.scope !== scope || !classesState.classes) return
    const controller = new AbortController()
    const version = ++generation.current
    const oldBatches = previous.current?.scope === scope ? previous.current.batches : []

    setResult(null)
    overviewService.getHomeSources(classesState.classes, {
      signal: controller.signal,
      previousBatches: oldBatches,
    }).then((batches) => {
      if (controller.signal.aborted || version !== generation.current || scopeNow() !== scope) return
      const forbidden = [...new Set(
        batches.filter((batch) => batch.error?.status === 403).map((batch) => batch.classId),
      )]
      if (forbidden.length) {
        deniedClasses.current = { scope, ids: forbidden }
        previous.current = null
        setResult(null)
        setClassesState(null)
        setAccessNotice({ scope, message: 'Your class access has changed.' })
        setClassRetry((n) => n + 1)
        return
      }
      previous.current = { scope, batches }
      setResult({ scope, batches })
    }).catch(() => {
      if (!controller.signal.aborted && version === generation.current && scopeNow() === scope) {
        setResult({ scope, error: 'Unable to load home overview.', batches: [] })
      }
    })

    return () => controller.abort()
  }, [classesState, scope, retry])

  const current = result?.scope === scope ? result : null
  const classError = classesState?.scope === scope ? classesState.error : null
  const overview = buildHomeOverview(current?.batches || [], user?.role)
  const loading = !classError && !current
  const hasFullError = Boolean(classError || current?.error)
  const hasPartialError = overview.failures.length > 0

  return (
    <PagePanel>
      <PageHeader
        title={STRINGS.overview?.home?.title || 'Home'}
        subtitle="Overview of recent activity and upcoming deadlines across your classes."
      />

      {accessNotice?.scope === scope && <p role="status">{accessNotice.message}</p>}

      {loading ? (
        <div role="status" style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common?.loading || 'Loading...'} />
        </div>
      ) : hasFullError ? (
        <div role="alert" className="global-message">
          <p>{current?.error || 'Unable to load home overview.'}</p>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => (classError ? setClassRetry((n) => n + 1) : setRetry((n) => n + 1))}
          >
            Retry
          </button>
        </div>
      ) : (
        <>
          {hasPartialError && (
            <div role="alert" className="global-message">
              <p>
                {overview.activity.length > 0 || overview.deadlines.length > 0
                  ? 'Partial results. Some class sections could not be loaded.'
                  : 'Unable to load home overview.'}
              </p>
              <ul aria-label="Class sections that could not be loaded">
                {overview.failures.map((batch) => (
                  <li key={batch.key}>
                    {batch.className} — {SOURCE_LABEL[batch.source] || batch.source}
                  </li>
                ))}
              </ul>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setRetry((n) => n + 1)}
              >
                Retry
              </button>
            </div>
          )}

          <div className="home-grid">
            {/* Section 1: Recent Activity */}
            <section className="content-card home-section" aria-labelledby="home-recent-heading">
              <div className="home-section-header">
                <h2 id="home-recent-heading">
                  {STRINGS.overview?.home?.recentActivity || 'Recent activity'}
                </h2>
                <span className="home-section-count">{overview.activity.length} recent</span>
              </div>

              {overview.activity.length === 0 ? (
                overview.hasActivityFailure ? (
                  <p className="home-empty-inline" role="status">
                    Recent activity could not be loaded. Use Retry above to try again.
                  </p>
                ) : (
                  <EmptyState
                    message={
                      user?.role === 'TEACHER'
                        ? 'No recent activity yet. Create a class to get started.'
                        : 'No recent activity yet. Join a class with a code to get started.'
                    }
                    slot="empty-stream"
                    action={
                      <Link to="/classes" className="btn btn-secondary">
                        Go to Classes
                      </Link>
                    }
                  />
                )
              ) : (
                <ul className="home-list" aria-label="Recent activity">
                  {overview.activity.map((ev) => {
                    const typeLabel = KIND_LABEL[ev.kind] || ev.kind
                    return (
                      <li key={ev.key}>
                        <Link
                          to={ev.targetPath}
                          className="home-item-link"
                          aria-label={`Open ${typeLabel} ${ev.title} in ${ev.className}`}
                        >
                          <div className="home-item-meta">
                            <span className="home-class-pill">{ev.className}</span>
                            <span className="home-kind-label">{typeLabel}</span>
                          </div>
                          <div className="home-item-title">{ev.title}</div>
                          <div className="home-item-sub">
                            {ev.timeLabel}: <time dateTime={ev.occurredAt}>{formatDateTimeGmt7(ev.occurredAt)} GMT+7</time>
                          </div>
                        </Link>
                      </li>
                    )
                  })}
                </ul>
              )}
            </section>

            {/* Section 2: Upcoming Deadlines */}
            <section className="content-card home-section" aria-labelledby="home-deadlines-heading">
              <div className="home-section-header">
                <h2 id="home-deadlines-heading">
                  {STRINGS.overview?.home?.upcomingDeadlines || 'Upcoming deadlines'}
                </h2>
                <span className="home-section-count">{overview.deadlines.length} due</span>
              </div>

              {overview.deadlines.length === 0 ? (
                overview.hasDeadlineFailure ? (
                  <p className="home-empty-inline" role="status">
                    Upcoming deadlines could not be loaded. Use Retry above to try again.
                  </p>
                ) : (
                  <p className="home-empty-inline">
                    {STRINGS.overview?.home?.noDeadlines || 'No upcoming deadlines.'}
                  </p>
                )
              ) : (
                <ul className="home-list" aria-label="Upcoming deadlines">
                  {overview.deadlines.map((item) => (
                    <li key={item.key}>
                      <Link
                        to={item.targetPath}
                        className="home-item-link"
                        aria-label={`Open ${item.typeLabel} ${item.title} in ${item.className}`}
                      >
                        <div className="home-item-meta">
                          <span className="home-class-pill">{item.className}</span>
                          <span className="home-kind-label">{item.typeLabel}</span>
                        </div>
                        <div className="home-item-title">{item.title}</div>
                        <div className="home-item-sub">
                          Due: <time dateTime={item.deadline}>{formatDateTimeGmt7(item.deadline)} GMT+7</time>
                        </div>
                      </Link>
                    </li>
                  ))}
                </ul>
              )}
            </section>
          </div>
        </>
      )}
    </PagePanel>
  )
}
