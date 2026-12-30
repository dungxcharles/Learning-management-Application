import { useState, useEffect } from 'react'
import { useSearchParams } from 'react-router-dom'
import { progressService } from '../../services/progressService.js'
import {
  buildProgressSearchParams,
  resolveInitialProgressSelection,
} from '../../services/assignmentProgress.js'
import { resolveProgressFailure } from '../../services/progressPolling.js'
import AssetImage from '../AssetImage.jsx'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import PageHeader from '../PageHeader.jsx'
import TabStrip from '../TabStrip.jsx'
import StatusBadge from '../StatusBadge.jsx'
import { STRINGS } from '../../constants/strings.js'
import { formatDateTimeGmt7 } from '../../utils/dateTime.js'
import { formatScore } from '../../utils/formatScore.js'

function getStudentInitials(name) {
  if (!name) return 'ST'
  const parts = name.trim().split(/\s+/)
  if (parts.length >= 2) {
    return (parts[0][0] + parts[1][0]).toUpperCase()
  }
  return name.slice(0, 2).toUpperCase()
}

/**
 * ProgressTab — ui-spec §6.7, FE-VIS-04.04 (mockup 08-progress-teacher.png), FE-PL-02
 * Teacher learning progress overview with TabStrip, item selector, 6 statistic cards, and roster table.
 */
export default function ProgressTab({ classId }) {
  const [searchParams, setSearchParams] = useSearchParams()
  const queryType = searchParams.get('type')
  const queryId = searchParams.get('id')

  const [loadingItems, setLoadingItems] = useState(true)
  const [items, setItems] = useState({ quizzes: [], assignments: [], all: [] })

  // Active item type: 'quizzes' | 'assignments' (mockup 08)
  const [activeType, setActiveType] = useState('quizzes')
  const [selectedId, setSelectedId] = useState('')

  const [progressData, setProgressData] = useState(null)
  const [loadingData, setLoadingData] = useState(false)
  const [loadError, setLoadError] = useState(null)
  const [isStale, setIsStale] = useState(false)
  const [retryCounter, setRetryCounter] = useState(0)
  const [itemsError, setItemsError] = useState('')
  const [itemsRetry, setItemsRetry] = useState(0)

  const errorMessage = (err) => err.status === 403 ? STRINGS.progress.forbidden
    : err.status === 404 ? STRINGS.progress.notFound : STRINGS.progress.loadFailed

  const resetProgress = () => {
    setProgressData(null)
    setLoadError(null)
    setIsStale(false)
  }

  // Load available quizzes and assignments
  useEffect(() => {
    let cancelled = false

    const loadItems = async () => {
      try {
        setLoadingItems(true)
        setItemsError('')
        setSelectedId('')
        resetProgress()
        setItems({ quizzes: [], assignments: [], all: [] })
        const res = await progressService.getProgressItems(classId)
        if (cancelled) return
        setItems(res)
      } catch (err) {
        if (!cancelled) {
          setItemsError(errorMessage(err))
        }
      } finally {
        if (!cancelled) {
          setLoadingItems(false)
        }
      }
    }
    loadItems()

    return () => {
      cancelled = true
    }
  }, [classId, itemsRetry])

  // Sync activeType & selectedId from URL query params (?type=&id=) once items are loaded
  useEffect(() => {
    if (loadingItems || items.all.length === 0) return
    const next = resolveInitialProgressSelection(items, queryType, queryId)
    if (next.activeType !== activeType || String(next.selectedId) !== String(selectedId)) {
      resetProgress()
      setActiveType(next.activeType)
      setSelectedId(next.selectedId)
    }
  }, [items, loadingItems, queryType, queryId])

  // When switching type (Quizzes / Assignments), select first item of that type and sync URL
  const handleTypeChange = (newType) => {
    const list = newType === 'quizzes' ? items.quizzes : items.assignments
    const nextId = list.length > 0 ? String(list[0].id) : ''
    resetProgress()
    setActiveType(newType)
    setSelectedId(nextId)
    setSearchParams(buildProgressSearchParams(newType, nextId), { replace: true })
  }

  const handleSelectItemChange = (nextId) => {
    const cleanId = String(nextId)
    resetProgress()
    setSelectedId(cleanId)
    setSearchParams(buildProgressSearchParams(activeType, cleanId), { replace: true })
  }

  // Load progress details when selectedId changes or retry triggered
  useEffect(() => {
    if (!selectedId) return
    let cancelled = false
    const singularType = activeType === 'quizzes' ? 'quiz' : 'assignment'

    let inFlight = false
    let hasData = false // of this item only: a new selection starts a new effect
    const loadProgress = async (initial = false) => {
      if (inFlight) return
      inFlight = true
      try {
        if (initial) { setLoadingData(true); setLoadError(null) }
        const data = await progressService.getItemProgress(classId, selectedId, singularType)
        if (!cancelled) {
          hasData = true
          setProgressData(data)
          setLoadError(null)
          setIsStale(false)
        }
      } catch (err) {
        if (cancelled) return
        const action = resolveProgressFailure({ status: err.status, hasData })
        if (action === 'keep') {
          setIsStale(true)
        } else if (action === 'clear') {
          hasData = false
          setIsStale(false)
          setProgressData(null)
          setLoadError(errorMessage(err))
        }
      } finally {
        inFlight = false
        if (!cancelled) {
          setLoadingData(false)
        }
      }
    }
    loadProgress(true)
    const timer = setInterval(() => loadProgress(), 5000)

    return () => {
      cancelled = true
      clearInterval(timer)
    }
  }, [selectedId, activeType, classId, retryCounter])

  if (loadingItems) {
    return (
      <div style={{ textAlign: 'center', padding: '60px 0' }}>
        <Loading label={STRINGS.common.loading} />
      </div>
    )
  }

  if (itemsError) {
    return <div className="content-card" role="alert"><p>{itemsError}</p>
      <button className="btn btn-secondary" onClick={() => setItemsRetry((n) => n + 1)}>Retry</button></div>
  }

  if (items.all.length === 0) {
    return <EmptyState message={STRINGS.progress.empty} slot="empty-progress" />
  }

  const activeList = activeType === 'quizzes' ? items.quizzes : items.assignments
  const isAssignment = activeType === 'assignments'

  const typeTabs = [
    { id: 'quizzes', label: `Quizzes (${items.quizzes.length})`, iconSlot: 'nav-quizzes' },
    { id: 'assignments', label: `Assignments (${items.assignments.length})`, iconSlot: 'nav-assignments' },
  ]

  const studentList = progressData ? (progressData.students || progressData.roster || []) : []

  return (
    <div>
      <PageHeader
        title={STRINGS.progress.title}
        subtitle="Track class performance, submission completion, and student scores."
      />

      {/* TabStrip to switch between Quizzes and Assignments (mockup 08) */}
      <TabStrip
        tabs={typeTabs}
        activeTab={activeType}
        onChange={handleTypeChange}
      />

      {/* Item Selector Dropdown */}
      {activeList.length > 0 ? (
        <div
          className="content-card"
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            flexWrap: 'wrap',
            gap: 'var(--space-3)',
            marginBottom: 'var(--space-6)',
            padding: 'var(--space-4) var(--space-6)',
          }}
        >
          <label
            htmlFor="progress-item-select"
            style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text)' }}
          >
            Select {isAssignment ? 'Assignment' : 'Quiz'}:
          </label>
          <select
            id="progress-item-select"
            className="form-select"
            style={{ maxWidth: '400px' }}
            value={selectedId}
            onChange={(e) => handleSelectItemChange(e.target.value)}
          >
            {activeList.map((item) => (
              <option key={item.id} value={String(item.id)}>
                {item.title}
              </option>
            ))}
          </select>
        </div>
      ) : (
        <EmptyState message={`No ${activeType} available in this class.`} slot="empty-progress" />
      )}

      {!selectedId ? null : loadError ? (
        <div className="content-card" style={{ textAlign: 'center', padding: '40px var(--space-6)' }}>
          <p style={{ color: 'var(--color-danger)', marginBottom: 'var(--space-4)', fontSize: '14px', fontWeight: 600 }}>
            {loadError}
          </p>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => setRetryCounter((c) => c + 1)}
          >
            Retry
          </button>
        </div>
      ) : loadingData || !progressData ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} />
        </div>
      ) : (
        <>
          {/* KT-011: always mounted and unchanged between polls, so screen readers announce it once. */}
          <div role="status">
            {isStale && (
              <div className="class-error-banner">
                <p className="class-error-banner-text class-error-banner-text--with-image">
                  <AssetImage slot="ui-warning" alt="" width={16} height={16} />
                  {STRINGS.progress.stale}
                </p>
              </div>
            )}
          </div>
          <div className="progress-content" style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-6)' }}>
            {/* 6 Statistic Cards Grid — RMK-03.03 (UI-12) */}
            <div className="progress-kpi-grid">
              <div className="content-card" style={{ padding: 'var(--space-4)', textAlign: 'center' }}>
                <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-text-muted)', textTransform: 'uppercase' }}>
                  {STRINGS.progress.cards.toComplete}
                </div>
                <div style={{ fontSize: '32px', fontWeight: 800, color: 'var(--color-text)', marginTop: '4px' }}>
                  {progressData.toComplete}
                </div>
              </div>

              <div className="content-card" style={{ padding: 'var(--space-4)', textAlign: 'center' }}>
                <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-text-muted)', textTransform: 'uppercase' }}>
                  {STRINGS.progress.cards.completed}
                </div>
                <div style={{ fontSize: '32px', fontWeight: 800, color: 'var(--color-success)', marginTop: '4px' }}>
                  {progressData.completed}
                </div>
                {isAssignment && (
                  <div style={{ fontSize: '11px', color: 'var(--color-text-faint)', marginTop: '2px' }}>
                    {STRINGS.progress.cards.gradedSubmitted
                      .replace('{graded}', progressData.gradedCount)
                      .replace('{submitted}', progressData.submittedCount)}
                  </div>
                )}
              </div>

              <div className="content-card" style={{ padding: 'var(--space-4)', textAlign: 'center' }}>
                <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-text-muted)', textTransform: 'uppercase' }}>
                  {STRINGS.progress.cards.notCompleted}
                </div>
                <div style={{ fontSize: '32px', fontWeight: 800, color: 'var(--color-warning)', marginTop: '4px' }}>
                  {progressData.notCompleted}
                </div>
              </div>

              <div className="content-card" style={{ padding: 'var(--space-4)', textAlign: 'center' }}>
                <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-text-muted)', textTransform: 'uppercase' }}>
                  {STRINGS.progress.cards.average}
                </div>
                <div style={{ fontSize: '32px', fontWeight: 800, color: 'var(--color-accent-hover)', marginTop: '4px' }}>
                  {progressData.average}
                </div>
              </div>

              <div className="content-card" style={{ padding: 'var(--space-4)', textAlign: 'center' }}>
                <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-text-muted)', textTransform: 'uppercase' }}>
                  {STRINGS.progress.cards.highest}
                </div>
                <div style={{ fontSize: '32px', fontWeight: 800, color: 'var(--color-accent-hover)', marginTop: '4px' }}>
                  {progressData.highest}
                </div>
              </div>

              <div className="content-card" style={{ padding: 'var(--space-4)', textAlign: 'center' }}>
                <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-text-muted)', textTransform: 'uppercase' }}>
                  {STRINGS.progress.cards.lowest}
                </div>
                <div style={{ fontSize: '32px', fontWeight: 800, color: 'var(--color-accent-hover)', marginTop: '4px' }}>
                  {progressData.lowest}
                </div>
              </div>
            </div>

            {/* Detailed Student Table */}
            {studentList.length === 0 && <EmptyState message={STRINGS.progress.noEligibleStudents} slot="empty-progress" />}
            {studentList.length > 0 && <div className="table-card" style={{ overflowX: 'auto' }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>{STRINGS.progress.table.student}</th>
                    <th>{STRINGS.progress.table.username}</th>
                    <th>{STRINGS.progress.table.status}</th>
                    <th>{STRINGS.progress.table.score}</th>
                    {isAssignment && <th>{STRINGS.progress.table.feedback}</th>}
                    <th>{STRINGS.progress.table.submittedAt}</th>
                  </tr>
                </thead>
                <tbody>
                  {studentList.map((row) => (
                    <tr key={row.studentId ?? row.username}>
                      <td>
                        <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
                          <div
                            style={{
                              width: '32px',
                              height: '32px',
                              borderRadius: 'var(--radius-full)',
                              backgroundColor: 'var(--color-accent-tint)',
                              color: 'var(--color-accent)',
                              display: 'flex',
                              alignItems: 'center',
                              justifyContent: 'center',
                              fontSize: '12px',
                              fontWeight: 700,
                              flexShrink: 0,
                            }}
                          >
                            {getStudentInitials(row.displayName)}
                          </div>
                          <span style={{ fontWeight: 600 }}>{row.displayName}</span>
                        </div>
                      </td>
                      <td style={{ color: 'var(--color-text-muted)', fontFamily: 'var(--font-mono)', fontSize: '13px' }}>
                        {row.username}
                      </td>
                      <td>
                        <StatusBadge status={row.status.replace('_', ' ')} />
                        {isAssignment && (row.onTimeProcessing || row.rawStatus === 'PROCESSING') && (
                          <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginTop: '4px' }}>
                            {STRINGS.assignments.gradingProcessing}
                          </div>
                        )}
                      </td>
                      <td style={{ fontWeight: 700, color: row.numericScore !== null && row.numericScore !== undefined ? 'var(--color-accent)' : 'var(--color-text-faint)' }}>
                        {formatScore(row.numericScore)}
                      </td>
                      {isAssignment && (
                        <td style={{ maxWidth: '280px', whiteSpace: 'pre-wrap', overflowWrap: 'anywhere' }}>
                          {row.feedback || '—'}
                        </td>
                      )}
                      <td style={{ color: 'var(--color-text-muted)', fontSize: '13px', whiteSpace: 'nowrap' }}>
                        {formatDateTimeGmt7(row.submittedAt)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>}
          </div>
        </>
      )}
    </div>
  )
}
