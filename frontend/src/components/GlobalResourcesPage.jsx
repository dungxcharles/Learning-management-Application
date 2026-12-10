import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { authService } from '../services/authService.js'
import { overviewService } from '../services/overviewService.js'
import { compareResources, resourceTarget, statusLabel, resourceScore, mergeResourceBatches } from '../services/overviewData.js'
import { formatDateTimeGmt7 } from '../utils/dateTime.js'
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
  const key = `${scope}:${kind}:${selected}`
  useEffect(() => authService.subscribe(setUser), [])
  useEffect(() => {
    const controller = new AbortController()
    setClassesState(null)
    setResult(null)
    previous.current = null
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
      setResult({ key, error: 'This class is no longer available.', batches: [] })
      return () => controller.abort()
    }
    const old = previous.current?.key === key ? previous.current.batches : []
    const failedIds = old.filter((b) => b.error).map((b) => b.classId)
    const needed = failedIds.length ? classes.filter((c) => failedIds.includes(c.id)) : classes
    setResult(null)
    overviewService.getResources(kind, needed, controller.signal).then((batches) => {
      if (controller.signal.aborted || version !== generation.current || scopeNow() !== scope) return
      const forbidden = batches.filter((batch) => batch.error?.status === 403).map((batch) => batch.classId)
      if (forbidden.length) {
        deniedClasses.current = { scope, ids: forbidden }
        previous.current = null
        setResult(null)
        setClassesState(null)
        setAccessNotice({ scope, message: 'Your class access has changed.' })
        if (forbidden.some((id) => String(id) === selected)) setParams({}, { replace: true })
        setClassRetry((n) => n + 1)
        return
      }
      const merged = mergeResourceBatches(old, batches, needed)
      previous.current = { key, batches: merged }
      setResult({ key, batches: merged })
    }).catch(() => {
      if (!controller.signal.aborted && version === generation.current && scopeNow() === scope) setResult({ key, error: `Unable to load ${title.toLowerCase()}.`, batches: [] })
    })
    return () => controller.abort()
  }, [classesState, scope, kind, selected, retry])
  const current = result?.key === key ? result : null
  const classes = classesState?.scope === scope ? classesState.classes || [] : []
  const error = classesState?.scope === scope ? classesState.error : null
  const failures = current?.batches?.filter((b) => b.error) || []
  const items = (current?.batches || []).flatMap((b) => b.items || []).sort(compareResources)
  const loading = !error && !current
  return <PagePanel>
    <PageHeader title={title} subtitle={`${title} across your classes.`} />
    <div className="global-filter">
      <label htmlFor={`global-${kind}-class`}>Filter by class</label>
      <select id={`global-${kind}-class`} className="form-input" value={selected} disabled={!classesState?.classes}
        onChange={(event) => setParams(event.target.value ? { classId: event.target.value } : {})}>
        <option value="">All classes</option>
        {classes.map((cls) => <option key={cls.id} value={cls.id}>{cls.name}</option>)}
      </select>
    </div>
    {accessNotice?.scope === scope && <p role="status">{accessNotice.message}</p>}
    {loading && <p role="status">Loading {title.toLowerCase()}...</p>}
    {(error || current?.error || failures.length > 0) && <div role="alert" className="global-message">
      <p>{items.length ? 'Partial results. Some classes could not be loaded.' : current?.error || `Unable to load ${title.toLowerCase()}.`}</p>
      {failures.length > 0 && <ul aria-label="Classes that could not be loaded">{failures.map((batch) => <li key={batch.classId}>{batch.className}</li>)}</ul>}
      <button type="button" className="btn btn-secondary" onClick={() => error ? setClassRetry((n) => n + 1) : setRetry((n) => n + 1)}>Retry</button>
    </div>}
    {!loading && !error && !current?.error && failures.length === 0 && items.length === 0 &&
      <p role="status">{classes.length === 0 ? 'You have no classes yet.' : `No ${title.toLowerCase()} found for this selection.`} <Link to="/classes">Go to Classes</Link></p>}
    {items.length > 0 && <div className="global-table-scroll"><table className="data-table global-table">
      <thead><tr><th>Title</th><th>Class</th><th>Deadline (GMT+7)</th><th>Status</th>{user?.role === 'STUDENT' && <th>Score</th>}</tr></thead>
      <tbody>{items.map((item) => <tr key={`${item.classId}:${item.id}`}>
        <td><Link to={resourceTarget(kind, item)} aria-label={`Open ${item.title} in ${item.className}`}>{item.title}</Link></td>
        <td>{item.className}</td><td>{item.deadline ? formatDateTimeGmt7(item.deadline) : 'No deadline'}</td>
        <td><StatusBadge status={statusLabel(item, user?.role)} /></td>
        {user?.role === 'STUDENT' && <td>{resourceScore(kind, item) == null ? '—' : `${resourceScore(kind, item)}/10`}</td>}
      </tr>)}</tbody>
    </table></div>}
  </PagePanel>
}
