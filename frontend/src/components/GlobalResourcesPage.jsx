import { useEffect, useMemo, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { authService } from '../services/authService.js'
import { overviewService } from '../services/overviewService.js'
import { compareResources, resourceTarget, statusLabel, resourceScore, mergeResourceBatches } from '../services/overviewData.js'
import {
  buildGlobalFilterParams,
  countResourcesByStatus,
  filterResourcesByStatus,
  getStatusFilterOptions,
  normalizeStatusFilter,
  resourceProgressKey,
} from '../services/globalStatusFilter.js'
import { formatDateTimeGmt7 } from '../utils/dateTime.js'
import { formatScore } from '../utils/formatScore.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import PagePanel from './PagePanel.jsx'
import PageHeader from './PageHeader.jsx'
import StatusBadge from './StatusBadge.jsx'
import '../styles/globalResources.css'

export default function GlobalResourcesPage({ kind, title }) {
  useDocumentTitle(title)
  const [params, setParams] = useSearchParams()
  const selected = params.get('classId') || ''
  const [user, setUser] = useState(authService.getCurrentUser)
  const statusFilter = normalizeStatusFilter(params.get('status'), kind, user?.role)
  const statusOptions = useMemo(() => getStatusFilterOptions(kind, user?.role), [kind, user?.role])
  const scope = `${user?.id}:${user?.role}:${localStorage.getItem('jwt') || ''}`
  const scopeNow = () => {
    const current = authService.getCurrentUser()
    return `${current?.id}:${current?.role}:${localStorage.getItem('jwt') || ''}`
  }
  const [classesState, setClassesState] = useState(null)
  const [result, setResult] = useState(null)
  const [progressState, setProgressState] = useState(null)
  const [retry, setRetry] = useState(0)
  const [progressRetry, setProgressRetry] = useState(0)
  const [classRetry, setClassRetry] = useState(0)
  const [accessNotice, setAccessNotice] = useState(null)
  const deniedClasses = useRef(null)
  const generation = useRef(0)
  const progressGeneration = useRef(0)
  const previous = useRef(null)
  const previousProgress = useRef(null)
  const key = `${scope}:${kind}:${selected}`
  useEffect(() => authService.subscribe(setUser), [])
  useEffect(() => {
    const controller = new AbortController()
    setClassesState(null)
    setResult(null)
    setProgressState(null)
    previous.current = null
    previousProgress.current = null
    const denied = deniedClasses.current?.scope === scope ? deniedClasses.current.ids : []
    setAccessNotice((notice) => notice?.scope === scope ? notice : null)
    overviewService.getUserClasses({ signal: controller.signal }).then((classes) => {
      if (!controller.signal.aborted && scopeNow() === scope) {
        setClassesState({ scope, classes: classes.filter((cls) => !denied.includes(cls.id)) })
        deniedClasses.current = null
      }
    }).catch((error) => {
      if (!controller.signal.aborted && scopeNow() === scope) setClassesState({ scope, error })
    })
    return () => controller.abort()
  }, [scope, classRetry])
  useEffect(() => {
    if (classesState?.scope !== scope || !classesState.classes) return
    const controller = new AbortController()
    const version = ++generation.current
    const classes = selected ? classesState.classes.filter((c) => String(c.id) === selected) : classesState.classes
    if (selected && classes.length === 0) {
      setResult({ key, error: 'This class is no longer available.', batches: [], serverTime: null })
      return () => controller.abort()
    }
    const old = previous.current?.key === key ? previous.current.batches : []
    const failedIds = old.filter((b) => b.error).map((b) => b.classId)
    const needed = failedIds.length ? classes.filter((c) => failedIds.includes(c.id)) : classes
    setResult(null)
    setProgressState(null)
    if (previousProgress.current?.key !== key) previousProgress.current = null
    overviewService.getResources(kind, needed, controller.signal).then(async (batches) => {
      if (controller.signal.aborted || version !== generation.current || scopeNow() !== scope) return
      const forbidden = batches.filter((batch) => batch.error?.status === 403).map((batch) => batch.classId)
      if (forbidden.length) {
        deniedClasses.current = { scope, ids: forbidden }
        previous.current = null
        previousProgress.current = null
        setResult(null)
        setProgressState(null)
        setClassesState(null)
        setAccessNotice({ scope, message: 'Your class access has changed.' })
        if (forbidden.some((id) => String(id) === selected)) {
          setParams(buildGlobalFilterParams({ classId: '', status: statusFilter }), { replace: true })
        }
        setClassRetry((n) => n + 1)
        return
      }
      const merged = mergeResourceBatches(old, batches, needed)
      const allItems = merged.flatMap((b) => b.items || [])
      let fallbackServerTime = allItems.find((item) => item.serverTime)?.serverTime || null
      if (!fallbackServerTime && allItems.length > 0) {
        try {
          fallbackServerTime = await overviewService.getServerTime(controller.signal)
        } catch {
          fallbackServerTime = null
        }
      }
      if (controller.signal.aborted || version !== generation.current || scopeNow() !== scope) return
      previous.current = { key, batches: merged, serverTime: fallbackServerTime }
      setResult({ key, batches: merged, serverTime: fallbackServerTime })
    }).catch(() => {
      if (!controller.signal.aborted && version === generation.current && scopeNow() === scope) {
        setResult({ key, error: `Unable to load ${title.toLowerCase()}.`, batches: [], serverTime: null })
      }
    })
    return () => controller.abort()
  }, [classesState, scope, kind, selected, retry])

  const current = result?.key === key ? result : null
  const classes = classesState?.scope === scope ? classesState.classes || [] : []
  const error = classesState?.scope === scope ? classesState.error : null
  const failures = current?.batches?.filter((b) => b.error) || []
  const items = useMemo(
    () => (current?.batches || []).flatMap((b) => b.items || []).sort(compareResources),
    [current],
  )

  useEffect(() => {
    if (kind !== 'assignments' || user?.role !== 'TEACHER' || !current || current.error) {
      setProgressState(null)
      return undefined
    }
    const controller = new AbortController()
    const version = ++progressGeneration.current
    const prevMap = previousProgress.current?.key === key ? previousProgress.current.map : null
    setProgressState({ key, loading: true, map: prevMap || new Map(), failures: [] })
    overviewService.getReadyToGradeProgress(items, {
      signal: controller.signal,
      previousMap: prevMap,
      serverTime: current.serverTime,
    }).then(({ map, failures: progressFailures }) => {
      if (controller.signal.aborted || version !== progressGeneration.current || scopeNow() !== scope) return
      previousProgress.current = { key, map }
      setProgressState({ key, loading: false, map, failures: progressFailures })
    }).catch(() => {
      if (controller.signal.aborted || version !== progressGeneration.current || scopeNow() !== scope) return
      setProgressState({
        key,
        loading: false,
        map: prevMap || new Map(),
        failures: [{ key: 'progress', className: 'Grading status could not be checked.' }],
      })
    })
    return () => controller.abort()
  }, [kind, user?.role, current, items, key, scope, progressRetry])

  const activeProgress = progressState?.key === key ? progressState : null
  const progressByKey = activeProgress?.map || null
  const progressFailures = activeProgress?.failures || []
  const progressLoading = kind === 'assignments' && user?.role === 'TEACHER' && Boolean(activeProgress?.loading)

  const filterOptions = useMemo(() => ({
    kind,
    role: user?.role,
    serverTime: current?.serverTime || null,
    progressByKey,
  }), [kind, user?.role, current?.serverTime, progressByKey])

  const statusCounts = useMemo(
    () => countResourcesByStatus(items, filterOptions),
    [items, filterOptions],
  )
  const filteredItems = useMemo(
    () => filterResourcesByStatus(items, statusFilter, filterOptions),
    [items, statusFilter, filterOptions],
  )

  const loading = !error && !current
  const readyFilterLoading = statusFilter === 'ready_to_grade' && progressLoading

  const updateFilters = (nextClassId, nextStatus) => {
    setParams(buildGlobalFilterParams({ classId: nextClassId, status: nextStatus }))
  }

  return <PagePanel>
    <PageHeader title={title} subtitle={`${title} across your classes.`} />
    <div className="global-controls-bar">
      <div className="global-filter">
        <label htmlFor={`global-${kind}-class`}>Filter by class</label>
        <select id={`global-${kind}-class`} className="form-input" value={selected} disabled={!classesState?.classes}
          onChange={(event) => updateFilters(event.target.value, statusFilter)}>
          <option value="">All classes</option>
          {classes.map((cls) => <option key={cls.id} value={cls.id}>{cls.name}</option>)}
        </select>
      </div>

      <div className="global-status-tabs" role="group" aria-label={`Filter ${title.toLowerCase()} by status`}>
        {statusOptions.map((opt) => {
          const active = statusFilter === opt.id
          return (
            <button
              key={opt.id}
              type="button"
              className={`global-status-tab ${active ? 'is-active' : ''}`}
              aria-pressed={active}
              data-status-filter={opt.id}
              onClick={() => updateFilters(selected, opt.id)}
            >
              <span>{opt.label}</span>
              {current && !current.error && (
                <span className="global-status-count">
                  {opt.id === 'ready_to_grade' && progressLoading ? '…' : statusCounts[opt.id] ?? 0}
                </span>
              )}
            </button>
          )
        })}
      </div>
    </div>

    {accessNotice?.scope === scope && <p role="status">{accessNotice.message}</p>}
    {(loading || readyFilterLoading) && <p role="status">Loading {title.toLowerCase()}...</p>}

    {(error || current?.error || failures.length > 0) && <div role="alert" className="global-message">
      <p>{items.length ? 'Partial results. Some classes could not be loaded.' : current?.error || `Unable to load ${title.toLowerCase()}.`}</p>
      {failures.length > 0 && <ul aria-label="Classes that could not be loaded">{failures.map((batch) => <li key={batch.classId}>{batch.className}</li>)}</ul>}
      <button type="button" className="btn btn-secondary" onClick={() => error ? setClassRetry((n) => n + 1) : setRetry((n) => n + 1)}>Retry</button>
    </div>}

    {!loading && !error && !current?.error && progressFailures.length > 0 && statusFilter === 'ready_to_grade' && (
      <div role="alert" className="global-message">
        <p>Some assignment grading counts could not be loaded.</p>
        <ul aria-label="Assignments that could not be checked">
          {progressFailures.map((fail) => (
            <li key={fail.key}>{fail.title ? `${fail.title} (${fail.className})` : fail.className}</li>
          ))}
        </ul>
        <button type="button" className="btn btn-secondary" onClick={() => setProgressRetry((n) => n + 1)}>Retry</button>
      </div>
    )}

    {!loading && !readyFilterLoading && !error && !current?.error && failures.length === 0 && filteredItems.length === 0 && (
      <p role="status">
        {classes.length === 0
          ? 'You have no classes yet.'
          : items.length > 0 && statusFilter !== 'all'
            ? `No ${title.toLowerCase()} match this status filter.`
            : `No ${title.toLowerCase()} found for this selection.`}{' '}
        <Link to="/classes">Go to Classes</Link>
      </p>
    )}

    {!readyFilterLoading && filteredItems.length > 0 && <div className="global-table-scroll"><table className="data-table global-table">
      <thead><tr><th>Title</th><th>Class</th><th>Deadline (GMT+7)</th><th>Status</th>{user?.role === 'STUDENT' && <th>Score</th>}{kind === 'assignments' && user?.role === 'TEACHER' && <th>Grading</th>}</tr></thead>
      <tbody>{filteredItems.map((item) => {
        const statsEntry = progressByKey?.get(resourceProgressKey(item))
        const stats = statsEntry?.stats
        const ungradedCount = stats && Number.isFinite(Number(stats.submitted)) && Number.isFinite(Number(stats.graded))
          ? Math.max(0, Number(stats.submitted) - Number(stats.graded))
          : null
        return (
          <tr key={`${item.classId}:${item.id}`}>
            <td><Link to={resourceTarget(kind, item)} aria-label={`Open ${item.title} in ${item.className}`}>{item.title}</Link></td>
            <td>{item.className}</td><td>{item.deadline ? formatDateTimeGmt7(item.deadline) : 'No deadline'}</td>
            <td><StatusBadge status={statusLabel(item, user?.role)} /></td>
            {user?.role === 'STUDENT' && <td>{resourceScore(kind, item) == null ? '—' : `${formatScore(resourceScore(kind, item))}/10`}</td>}
            {kind === 'assignments' && user?.role === 'TEACHER' && (
              <td>
                {ungradedCount != null && ungradedCount > 0
                  ? `${ungradedCount} to grade`
                  : stats ? `Graded ${stats.graded}/${stats.submitted}` : '—'}
              </td>
            )}
          </tr>
        )
      })}</tbody>
    </table></div>}
  </PagePanel>
}
