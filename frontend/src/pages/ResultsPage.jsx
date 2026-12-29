import { useState, useEffect, useRef } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import Loading from '../components/Loading.jsx'
import EmptyState from '../components/EmptyState.jsx'
import { authService } from '../services/authService.js'
import { overviewService } from '../services/overviewService.js'
import { formatDateTimeGmt7 } from '../utils/dateTime.js'
import { getScoreTone, scoreToneVars } from '../utils/scoreTone.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import { STRINGS } from '../constants/strings.js'
import '../styles/globalResources.css'

/**
 * ResultsPage — PB-01.04 (B10)
 * Global results overview across authorized user classes with class filter:
 * - Student: submitted quizzes + submitted/graded assignments (GMT+7, 0.00 distinct from Awaiting grade).
 * - Teacher: published quizzes & assignments reading completed/eligible/average directly from LP-01..04 server stats.
 */
export default function ResultsPage() {
  useDocumentTitle(STRINGS.overview?.results?.title || 'Results')
  const [params, setParams] = useSearchParams()
  const selected = params.get('classId') || ''

  const [user, setUser] = useState(authService.getCurrentUser)
  const isTeacher = user?.role === 'TEACHER'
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
  const key = `${scope}:results:${selected}`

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
    const targetClasses = selected
      ? classesState.classes.filter((cls) => String(cls.id) === selected)
      : classesState.classes

    if (selected && targetClasses.length === 0) {
      setResult({ key, error: 'This class is no longer available.', items: [], failures: [] })
      return () => controller.abort()
    }

    const oldState = previous.current?.key === key ? previous.current.data : null
    setResult(null)

    const loader = isTeacher
      ? overviewService.getTeacherResults(targetClasses, { signal: controller.signal, previous: oldState })
      : overviewService.getStudentResults(targetClasses, { signal: controller.signal, previous: oldState })

    loader.then((data) => {
      if (controller.signal.aborted || version !== generation.current || scopeNow() !== scope) return
      if (data.forbiddenClassIds?.length) {
        deniedClasses.current = { scope, ids: data.forbiddenClassIds }
        previous.current = null
        setResult(null)
        setClassesState(null)
        setAccessNotice({ scope, message: 'Your class access has changed.' })
        if (data.forbiddenClassIds.some((id) => String(id) === selected)) setParams({}, { replace: true })
        setClassRetry((n) => n + 1)
        return
      }
      previous.current = { key, data }
      setResult({ key, items: data.items, failures: data.failures })
    }).catch(() => {
      if (!controller.signal.aborted && version === generation.current && scopeNow() === scope) {
        setResult({ key, error: 'Unable to load results.', items: [], failures: [] })
      }
    })

    return () => controller.abort()
  }, [classesState, scope, isTeacher, selected, retry, key, setParams])

  const current = result?.key === key ? result : null
  const classes = classesState?.scope === scope ? classesState.classes || [] : []
  const classError = classesState?.scope === scope ? classesState.error : null
  const items = current?.items || []
  const failures = current?.failures || []
  const loading = !classError && !current
  const hasError = Boolean(classError || current?.error || failures.length > 0)

  const classFilterSelect = (
    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
      <label htmlFor="overview-results-class-filter" className="visually-hidden">
        Filter by class
      </label>
      <select
        id="overview-results-class-filter"
        className="form-input"
        value={selected}
        disabled={!classesState?.classes}
        onChange={(event) => setParams(event.target.value ? { classId: event.target.value } : {})}
        style={{ minWidth: '180px', height: 'var(--control-height)' }}
      >
        <option value="">{STRINGS.overview?.results?.allClasses || 'All classes'}</option>
        {classes.map((cls) => (
          <option key={cls.id} value={cls.id}>
            {cls.name}
          </option>
        ))}
      </select>
    </div>
  )

  return (
    <PagePanel>
      <PageHeader
        title={STRINGS.overview?.results?.title || 'Results'}
        subtitle={
          isTeacher
            ? 'Completion status and average scores across all published tasks.'
            : 'Your submission history and received grades across all classes.'
        }
        actions={classFilterSelect}
      />

      {accessNotice?.scope === scope && <p role="status">{accessNotice.message}</p>}

      {loading && (
        <div role="status" style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common?.loading || 'Loading...'} />
        </div>
      )}

      {hasError && (
        <div role="alert" className="global-message">
          <p>
            {items.length > 0
              ? 'Partial results. Some items could not be loaded.'
              : current?.error || 'Unable to load results.'}
          </p>
          {failures.length > 0 && (
            <ul aria-label="Items that could not be loaded">
              {failures.map((failure) => (
                <li key={failure.key}>{failure.label}</li>
              ))}
            </ul>
          )}
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => (classError ? setClassRetry((n) => n + 1) : setRetry((n) => n + 1))}
          >
            Retry
          </button>
        </div>
      )}

      {!loading && !hasError && items.length === 0 && (
        <EmptyState
          variant="hero"
          message={
            classes.length === 0
              ? 'You have no classes yet.'
              : selected
                ? 'No results recorded for this class yet.'
                : STRINGS.overview?.results?.noResults || 'No results recorded yet.'
          }
          slot="empty-progress"
          action={
            <Link to="/classes" className="btn btn-secondary">
              Go to Classes
            </Link>
          }
        />
      )}

      {items.length > 0 && isTeacher && (
        <div className="table-card global-table-scroll">
          <table className="data-table global-table">
            <thead>
              <tr>
                <th>{STRINGS.overview?.results?.teacherColumns?.title || 'Title'}</th>
                <th>{STRINGS.overview?.results?.teacherColumns?.type || 'Type'}</th>
                <th>{STRINGS.overview?.results?.teacherColumns?.class || 'Class'}</th>
                <th>{STRINGS.overview?.results?.teacherColumns?.completed || 'Completed'}</th>
                <th className="global-align-right">
                  {STRINGS.overview?.results?.teacherColumns?.average || 'Average'}
                </th>
              </tr>
            </thead>
            <tbody>
              {items.map((item) => {
                const toneStyle = item.numericAverage !== null
                  ? scoreToneVars(getScoreTone(item.numericAverage))
                  : { color: 'var(--color-text-muted)' }
                return (
                  <tr key={item.key}>
                    <td>
                      <Link
                        to={item.targetPath}
                        className="global-results-title-link"
                        aria-label={`Open progress for ${item.title} in ${item.className}`}
                      >
                        {item.title}
                      </Link>
                    </td>
                    <td className="global-nowrap">{item.type}</td>
                    <td>{item.className}</td>
                    <td className="global-nowrap">
                      {item.completed} / {item.eligible}
                    </td>
                    <td className="global-align-right global-nowrap">
                      <span className="global-results-score" style={toneStyle}>
                        {item.average}
                      </span>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}

      {items.length > 0 && !isTeacher && (
        <div className="table-card global-table-scroll">
          <table className="data-table global-table">
            <thead>
              <tr>
                <th>{STRINGS.overview?.results?.studentColumns?.title || 'Title'}</th>
                <th>{STRINGS.overview?.results?.studentColumns?.type || 'Type'}</th>
                <th>{STRINGS.overview?.results?.studentColumns?.class || 'Class'}</th>
                <th>Submitted at (GMT+7)</th>
                <th className="global-align-right">
                  {STRINGS.overview?.results?.studentColumns?.score || 'Score'}
                </th>
              </tr>
            </thead>
            <tbody>
              {items.map((item) => {
                const tone = item.isAwaitingGrade ? 'neutral' : getScoreTone(item.numericScore)
                const toneStyle = scoreToneVars(tone)
                return (
                  <tr key={item.key}>
                    <td>
                      <Link
                        to={item.targetPath}
                        className="global-results-title-link"
                        aria-label={`Open ${item.title} in ${item.className}`}
                      >
                        {item.title}
                      </Link>
                    </td>
                    <td className="global-nowrap">{item.type}</td>
                    <td>{item.className}</td>
                    <td className="global-nowrap">{formatDateTimeGmt7(item.submittedAt)}</td>
                    <td className="global-align-right global-nowrap">
                      {item.isAwaitingGrade ? (
                        <span className="global-results-awaiting">
                          {STRINGS.overview?.results?.awaitingGrade || 'Awaiting grade'}
                        </span>
                      ) : (
                        <span className="global-results-score" style={toneStyle}>
                          {item.score}
                        </span>
                      )}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}
    </PagePanel>
  )
}
