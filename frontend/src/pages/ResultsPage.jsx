import { useState, useEffect } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import Loading from '../components/Loading.jsx'
import EmptyState from '../components/EmptyState.jsx'
import { legacyOverviewService as overviewService } from '../services/legacyOverviewService.js'
import { authService } from '../services/authService.js'
import { getScoreTone, scoreToneVars } from '../utils/scoreTone.js'
import { STRINGS } from '../constants/strings.js'

function formatDate(isoStr) {
  if (!isoStr) return '—'
  return new Date(isoStr).toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

/**
 * ResultsPage — FE-PL-09, FE-D-12
 * Global results overview across user classes with class filter dropdown:
 * Student: all submitted quizzes + submitted/graded assignments with score tones.
 * Teacher: published quizzes + assignments with completed ratio and class average.
 */
export default function ResultsPage() {
  const navigate = useNavigate()
  const currentUser = authService.getCurrentUser()
  const isTeacher = currentUser?.role === 'TEACHER'

  const [classes, setClasses] = useState([])
  const [selectedClassId, setSelectedClassId] = useState('')
  const [results, setResults] = useState([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState(null)
  const [retryCounter, setRetryCounter] = useState(0)

  // Load user classes once
  useEffect(() => {
    let cancelled = false
    const loadClasses = async () => {
      try {
        const clsList = await overviewService.getUserClasses()
        if (!cancelled) {
          setClasses(clsList)
        }
      } catch (err) {
        // Handled silently
      }
    }
    loadClasses()
    return () => {
      cancelled = true
    }
  }, [])

  // Load results
  useEffect(() => {
    let cancelled = false
    const loadData = async () => {
      try {
        setLoading(true)
        setLoadError(null)
        const data = await overviewService.getResults({
          classId: selectedClassId || undefined,
        })
        if (!cancelled) {
          setResults(data)
        }
      } catch (err) {
        if (!cancelled) {
          setLoadError(err.message || 'Failed to load results.')
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }
    loadData()
    return () => {
      cancelled = true
    }
  }, [selectedClassId, retryCounter])

  const classFilterSelect = (
    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
      <label htmlFor="overview-results-class-filter" className="visually-hidden">
        Filter by class
      </label>
      <select
        id="overview-results-class-filter"
        className="form-input"
        value={selectedClassId}
        onChange={(e) => setSelectedClassId(e.target.value)}
        style={{ minWidth: '180px', height: 'var(--control-height)' }}
      >
        <option value="">{STRINGS.overview?.results?.allClasses || 'All classes'}</option>
        {classes.map((c) => (
          <option key={c.id} value={c.id}>
            {c.name}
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

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common?.loading || 'Loading...'} />
        </div>
      ) : loadError ? (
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
      ) : results.length === 0 ? (
        <EmptyState
          variant="hero"
          message={STRINGS.overview?.results?.noResults || 'No results recorded yet.'}
          slot="empty-progress"
          action={
            <Link to="/classes" className="btn btn-secondary">
              Go to Classes
            </Link>
          }
        />
      ) : isTeacher ? (
        /* Teacher Results View */
        <div className="table-card">
          <table className="data-table" style={{ width: '100%', tableLayout: 'fixed' }}>
            <thead>
              <tr>
                <th style={{ textAlign: 'left' }}>
                  {STRINGS.overview?.results?.teacherColumns?.title || 'Title'}
                </th>
                <th style={{ width: '120px', textAlign: 'left' }}>
                  {STRINGS.overview?.results?.teacherColumns?.type || 'Type'}
                </th>
                <th style={{ width: '160px', textAlign: 'left' }}>
                  {STRINGS.overview?.results?.teacherColumns?.class || 'Class'}
                </th>
                <th style={{ width: '140px', textAlign: 'left' }}>
                  {STRINGS.overview?.results?.teacherColumns?.completed || 'Completed'}
                </th>
                <th style={{ width: '120px', textAlign: 'right' }}>
                  {STRINGS.overview?.results?.teacherColumns?.average || 'Average'}
                </th>
              </tr>
            </thead>
            <tbody>
              {results.map((item) => (
                <tr
                  key={`${item.type}-${item.id}`}
                  onClick={() => navigate(item.targetPath)}
                  style={{ cursor: 'pointer', transition: 'background-color var(--dur-fast)' }}
                >
                  <td>
                    <div
                      style={{
                        fontWeight: 600,
                        fontSize: '14px',
                        color: 'var(--color-text)',
                        overflow: 'hidden',
                        textOverflow: 'ellipsis',
                        whiteSpace: 'nowrap',
                      }}
                    >
                      {item.title}
                    </div>
                  </td>
                  <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                    {item.type}
                  </td>
                  <td style={{ color: 'var(--color-text-muted)', fontSize: '13px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                    {item.className}
                  </td>
                  <td style={{ color: 'var(--color-text)', fontSize: '13px', fontWeight: 500 }}>
                    {item.completed} / {item.toComplete}
                  </td>
                  <td style={{ textAlign: 'right', fontWeight: 600, fontSize: '14px', color: 'var(--color-text)' }}>
                    {item.average}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        /* Student Results View */
        <div className="table-card">
          <table className="data-table" style={{ width: '100%', tableLayout: 'fixed' }}>
            <thead>
              <tr>
                <th style={{ textAlign: 'left' }}>
                  {STRINGS.overview?.results?.studentColumns?.title || 'Title'}
                </th>
                <th style={{ width: '120px', textAlign: 'left' }}>
                  {STRINGS.overview?.results?.studentColumns?.type || 'Type'}
                </th>
                <th style={{ width: '160px', textAlign: 'left' }}>
                  {STRINGS.overview?.results?.studentColumns?.class || 'Class'}
                </th>
                <th style={{ width: '180px', textAlign: 'left' }}>
                  {STRINGS.overview?.results?.studentColumns?.submittedAt || 'Submitted at'}
                </th>
                <th style={{ width: '140px', textAlign: 'right' }}>
                  {STRINGS.overview?.results?.studentColumns?.score || 'Score'}
                </th>
              </tr>
            </thead>
            <tbody>
              {results.map((item) => {
                const tone = item.isAwaitingGrade ? 'neutral' : getScoreTone(item.numericScore)
                const toneStyle = scoreToneVars(tone)

                return (
                  <tr
                    key={item.id}
                    onClick={() => navigate(item.targetPath)}
                    style={{ cursor: 'pointer', transition: 'background-color var(--dur-fast)' }}
                  >
                    <td>
                      <div
                        style={{
                          fontWeight: 600,
                          fontSize: '14px',
                          color: 'var(--color-text)',
                          overflow: 'hidden',
                          textOverflow: 'ellipsis',
                          whiteSpace: 'nowrap',
                        }}
                      >
                        {item.title}
                      </div>
                    </td>
                    <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                      {item.type}
                    </td>
                    <td style={{ color: 'var(--color-text-muted)', fontSize: '13px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                      {item.className}
                    </td>
                    <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                      {formatDate(item.submittedAt)}
                    </td>
                    <td style={{ textAlign: 'right', fontWeight: 600, fontSize: '14px' }}>
                      {item.isAwaitingGrade ? (
                        <span style={{ color: 'var(--color-text-muted)', fontWeight: 500, fontStyle: 'italic', fontSize: '13px' }}>
                          {STRINGS.overview?.results?.awaitingGrade || 'Awaiting grade'}
                        </span>
                      ) : (
                        <span style={toneStyle}>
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
