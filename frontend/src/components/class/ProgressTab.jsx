import { useState, useEffect } from 'react'
import { progressService } from '../../services/progressService.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

/**
 * ProgressTab — ui-spec §6.2, FE-PRG-01
 * Teacher view of learning progress for any quiz or assignment.
 */
export default function ProgressTab({ classId }) {
  const { showToast } = useToast()
  const [loadingItems, setLoadingItems] = useState(true)
  const [items, setItems] = useState({ quizzes: [], assignments: [], all: [] })
  const [selectedKey, setSelectedKey] = useState('') // format: `${type}:${id}`
  const [progressData, setProgressData] = useState(null)
  const [loadingData, setLoadingData] = useState(false)

  useEffect(() => {
    const loadItems = async () => {
      try {
        setLoadingItems(true)
        const res = await progressService.getProgressItems(classId)
        setItems(res)
        if (res.all.length > 0) {
          const first = res.all[0]
          setSelectedKey(`${first.type}:${first.id}`)
        }
      } catch (err) {
        showToast({ type: 'error', message: err.message || 'Failed to load progress items.' })
      } finally {
        setLoadingItems(false)
      }
    }
    loadItems()
  }, [classId])

  useEffect(() => {
    if (!selectedKey) return
    const [type, id] = selectedKey.split(':')

    const loadProgress = async () => {
      try {
        setLoadingData(true)
        const data = await progressService.getItemProgress(classId, id, type)
        setProgressData(data)
      } catch (err) {
        showToast({ type: 'error', message: err.message || 'Failed to load item progress.' })
      } finally {
        setLoadingData(false)
      }
    }
    loadProgress()
  }, [selectedKey, classId])

  if (loadingItems) {
    return (
      <div style={{ textAlign: 'center', padding: '60px 0' }}>
        <Loading label={STRINGS.common.loading} />
      </div>
    )
  }

  if (items.all.length === 0) {
    return <EmptyState message={STRINGS.progress.empty} slot="empty-progress" />
  }

  const isAssignment = selectedKey.startsWith('assignment:')

  return (
    <div>
      {/* Selector Header */}
      <div
        className="content-card"
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          marginBottom: 'var(--space-6)',
          padding: 'var(--space-4) var(--space-6)',
        }}
      >
        <label htmlFor="progress-item-select" style={{ fontSize: '15px', fontWeight: 600, color: 'var(--color-text)' }}>
          {STRINGS.progress.selectItemLabel}
        </label>
        <select
          id="progress-item-select"
          className="form-select"
          style={{ maxWidth: '360px' }}
          value={selectedKey}
          onChange={(e) => setSelectedKey(e.target.value)}
        >
          {items.quizzes.length > 0 && (
            <optgroup label={STRINGS.progress.quizGroup}>
              {items.quizzes.map((q) => (
                <option key={`quiz:${q.id}`} value={`quiz:${q.id}`}>
                  Quiz: {q.title}
                </option>
              ))}
            </optgroup>
          )}
          {items.assignments.length > 0 && (
            <optgroup label={STRINGS.progress.assignmentGroup}>
              {items.assignments.map((a) => (
                <option key={`assignment:${a.id}`} value={`assignment:${a.id}`}>
                  Assignment: {a.title}
                </option>
              ))}
            </optgroup>
          )}
        </select>
      </div>

      {loadingData || !progressData ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} />
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-6)' }}>
          {/* 6 Statistic Cards Grid */}
          <div
            style={{
              display: 'grid',
              gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))',
              gap: 'var(--space-4)',
            }}
          >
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

          {/* Detailed Student Roster Table */}
          <div className="content-card" style={{ padding: 0, overflow: 'hidden' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '14px' }}>
              <thead>
                <tr style={{ backgroundColor: 'var(--color-surface)', borderBottom: '1px solid var(--color-border)' }}>
                  <th style={{ padding: '12px 20px', fontWeight: 600 }}>{STRINGS.progress.table.student}</th>
                  <th style={{ padding: '12px 20px', fontWeight: 600 }}>{STRINGS.progress.table.username}</th>
                  <th style={{ padding: '12px 20px', fontWeight: 600 }}>{STRINGS.progress.table.status}</th>
                  <th style={{ padding: '12px 20px', fontWeight: 600 }}>{STRINGS.progress.table.score}</th>
                  <th style={{ padding: '12px 20px', fontWeight: 600 }}>{STRINGS.progress.table.submittedAt}</th>
                </tr>
              </thead>
              <tbody>
                {progressData.students.map((student) => {
                  const statusKey = student.status.toLowerCase().replace(/\s+/g, '')
                  const badgeClass = `badge-${statusKey}`

                  return (
                    <tr key={student.username} style={{ borderBottom: '1px solid var(--color-border)' }}>
                      <td style={{ padding: '14px 20px', fontWeight: 600, color: 'var(--color-text)' }}>
                        {student.displayName}
                      </td>
                      <td style={{ padding: '14px 20px', color: 'var(--color-text-muted)', fontFamily: 'var(--font-mono)', fontSize: '13px' }}>
                        {student.username}
                      </td>
                      <td style={{ padding: '14px 20px' }}>
                        <span className={`badge ${badgeClass}`}>{student.status}</span>
                      </td>
                      <td style={{ padding: '14px 20px', fontWeight: 700, color: student.score !== '—' ? 'var(--color-accent-hover)' : 'var(--color-text-muted)' }}>
                        {student.score}
                      </td>
                      <td style={{ padding: '14px 20px', color: 'var(--color-text-muted)', fontSize: '13px' }}>
                        {student.submittedAt ? new Date(student.submittedAt).toLocaleString('en-US') : '—'}
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}

