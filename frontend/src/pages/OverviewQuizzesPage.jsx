import { useState, useEffect } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import StatusBadge from '../components/StatusBadge.jsx'
import Loading from '../components/Loading.jsx'
import EmptyState from '../components/EmptyState.jsx'
import { overviewService } from '../services/overviewService.js'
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
 * OverviewQuizzesPage — FE-PL-09, FE-D-12
 * Global aggregate table of quizzes across user classes with class filter dropdown.
 */
export default function OverviewQuizzesPage() {
  const navigate = useNavigate()
  const currentUser = authService.getCurrentUser()
  const isStudent = currentUser?.role === 'STUDENT'

  const [classes, setClasses] = useState([])
  const [selectedClassId, setSelectedClassId] = useState('')
  const [quizzes, setQuizzes] = useState([])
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

  // Load quizzes
  useEffect(() => {
    let cancelled = false
    const loadData = async () => {
      try {
        setLoading(true)
        setLoadError(null)
        const data = await overviewService.getAllQuizzes({
          classId: selectedClassId || undefined,
        })
        if (!cancelled) {
          setQuizzes(data)
        }
      } catch (err) {
        if (!cancelled) {
          setLoadError(err.message || 'Failed to load quizzes.')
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
      <label htmlFor="overview-quiz-class-filter" className="visually-hidden">
        Filter by class
      </label>
      <select
        id="overview-quiz-class-filter"
        className="form-input"
        value={selectedClassId}
        onChange={(e) => setSelectedClassId(e.target.value)}
        style={{ minWidth: '180px', height: 'var(--control-height)' }}
      >
        <option value="">{STRINGS.overview?.quizzes?.allClasses || 'All classes'}</option>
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
        title={STRINGS.overview?.quizzes?.title || 'Quizzes'}
        subtitle="Quizzes across all your classes."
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
      ) : quizzes.length === 0 ? (
        <EmptyState
          variant="hero"
          message={STRINGS.overview?.quizzes?.noQuizzes || 'No quizzes found across your classes.'}
          slot="empty-quizzes"
          action={
            <Link to="/classes" className="btn btn-secondary">
              Go to Classes
            </Link>
          }
        />
      ) : (
        <div className="table-card">
          <table className="data-table" style={{ width: '100%', tableLayout: 'fixed' }}>
            <thead>
              <tr>
                <th style={{ textAlign: 'left' }}>
                  {STRINGS.overview?.quizzes?.columns?.title || 'Title'}
                </th>
                <th style={{ width: '160px', textAlign: 'left' }}>
                  {STRINGS.overview?.quizzes?.columns?.class || 'Class'}
                </th>
                <th style={{ width: '180px', textAlign: 'left' }}>
                  {STRINGS.overview?.quizzes?.columns?.deadline || 'Deadline'}
                </th>
                <th style={{ width: '130px', textAlign: 'left' }}>
                  {STRINGS.overview?.quizzes?.columns?.status || 'Status'}
                </th>
                {isStudent && (
                  <th style={{ width: '100px', textAlign: 'right' }}>
                    {STRINGS.overview?.quizzes?.columns?.score || 'Score'}
                  </th>
                )}
              </tr>
            </thead>
            <tbody>
              {quizzes.map((quiz) => {
                const tone = isStudent ? getScoreTone(quiz.numericScore) : 'neutral'
                const toneStyle = isStudent ? scoreToneVars(tone) : {}

                return (
                  <tr
                    key={quiz.id}
                    onClick={() => navigate(quiz.targetPath)}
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
                        {quiz.title}
                      </div>
                    </td>
                    <td style={{ color: 'var(--color-text-muted)', fontSize: '13px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                      {quiz.className}
                    </td>
                    <td style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                      {formatDate(quiz.deadline)}
                    </td>
                    <td>
                      <StatusBadge status={quiz.status} />
                    </td>
                    {isStudent && (
                      <td style={{ textAlign: 'right', fontWeight: 600, fontSize: '14px', ...toneStyle }}>
                        {quiz.score !== null ? quiz.score : '—'}
                      </td>
                    )}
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
