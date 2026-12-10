import { useState, useEffect } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import Loading from '../components/Loading.jsx'
import EmptyState from '../components/EmptyState.jsx'
import AssetImage from '../components/AssetImage.jsx'
import { legacyOverviewService as overviewService } from '../services/legacyOverviewService.js'
import { authService } from '../services/authService.js'
import { STRINGS } from '../constants/strings.js'

function formatDateTime(isoStr) {
  if (!isoStr) return '—'
  const d = new Date(isoStr)
  return d.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatDateGroup(isoStr) {
  if (!isoStr) return 'Earlier'
  const d = new Date(isoStr)
  const now = new Date()

  const isToday =
    d.getDate() === now.getDate() &&
    d.getMonth() === now.getMonth() &&
    d.getFullYear() === now.getFullYear()

  if (isToday) return STRINGS.stream?.today || 'Today'

  const yesterday = new Date(now)
  yesterday.setDate(now.getDate() - 1)
  const isYesterday =
    d.getDate() === yesterday.getDate() &&
    d.getMonth() === yesterday.getMonth() &&
    d.getFullYear() === yesterday.getFullYear()

  if (isYesterday) return STRINGS.stream?.yesterday || 'Yesterday'

  return d.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: d.getFullYear() !== now.getFullYear() ? 'numeric' : undefined,
  })
}

/**
 * HomePage — FE-PL-09, FE-D-12
 * Global home page showing Recent Activity (top 15) and Upcoming Deadlines (top 6) across user classes.
 * No charts, no statistics.
 */
export default function HomePage() {
  const navigate = useNavigate()
  const [data, setData] = useState({ activity: [], deadlines: [] })
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState(null)
  const [retryCounter, setRetryCounter] = useState(0)

  useEffect(() => {
    let cancelled = false
    const loadData = async () => {
      try {
        setLoading(true)
        setLoadError(null)
        const res = await overviewService.getHome()
        if (!cancelled) {
          setData(res)
        }
      } catch (err) {
        if (!cancelled) {
          setLoadError(err.message || 'Failed to load home overview.')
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
  }, [retryCounter])

  return (
    <PagePanel>
      <PageHeader
        title={STRINGS.overview?.home?.title || 'Home'}
        subtitle="Overview of recent activity and upcoming deadlines across your classes."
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
      ) : (
        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))',
            gap: 'var(--space-6)',
            alignItems: 'start',
          }}
        >
          {/* Section 1: Recent Activity */}
          <div className="content-card" style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border)', paddingBottom: 'var(--space-3)' }}>
              <h2 style={{ fontSize: '16px', fontWeight: 700, margin: 0 }}>
                {STRINGS.overview?.home?.recentActivity || 'Recent activity'}
              </h2>
              <span style={{ fontSize: '13px', color: 'var(--color-text-muted)' }}>
                {data.activity.length} recent
              </span>
            </div>

            {data.activity.length === 0 ? (
              <EmptyState
                message={
                  authService.getCurrentUser()?.role === 'TEACHER'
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
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
                {data.activity.map((ev) => {
                  const typeLabel =
                    ev.type === 'document'
                      ? 'Document'
                      : ev.type === 'quiz'
                      ? 'Quiz'
                      : 'Assignment'

                  return (
                    <div
                      key={`${ev.type}-${ev.id}`}
                      onClick={() => navigate(ev.targetPath)}
                      role="button"
                      tabIndex={0}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter' || e.key === ' ') {
                          e.preventDefault()
                          navigate(ev.targetPath)
                        }
                      }}
                      style={{
                        padding: 'var(--space-3) var(--space-4)',
                        borderRadius: 'var(--radius-md)',
                        border: '1px solid var(--color-border)',
                        backgroundColor: 'var(--color-bg)',
                        cursor: 'pointer',
                        display: 'flex',
                        flexDirection: 'column',
                        gap: 'var(--space-1)',
                        transition: 'border-color var(--dur-fast), background-color var(--dur-fast)',
                      }}
                      onMouseEnter={(e) => {
                        e.currentTarget.style.backgroundColor = 'var(--color-surface-subtle)'
                      }}
                      onMouseLeave={(e) => {
                        e.currentTarget.style.backgroundColor = 'var(--color-bg)'
                      }}
                    >
                      <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)', minWidth: 0 }}>
                        <span
                          style={{
                            fontSize: '11px',
                            fontWeight: 700,
                            padding: '2px 8px',
                            borderRadius: 'var(--radius-sm)',
                            backgroundColor: 'var(--color-surface-subtle)',
                            color: 'var(--color-text-muted)',
                            whiteSpace: 'nowrap',
                          }}
                        >
                          {ev.className}
                        </span>
                        <span
                          style={{
                            fontSize: '11px',
                            fontWeight: 600,
                            color: 'var(--color-text-muted)',
                            textTransform: 'uppercase',
                            letterSpacing: '0.04em',
                          }}
                        >
                          {typeLabel}
                        </span>
                        <span
                          style={{
                            fontSize: '12px',
                            color: 'var(--color-text-muted)',
                            marginLeft: 'auto',
                            whiteSpace: 'nowrap',
                          }}
                        >
                          {formatDateGroup(ev.postedAt)}
                        </span>
                      </div>

                      <div
                        style={{
                          fontSize: '14px',
                          fontWeight: 600,
                          color: 'var(--color-text)',
                          overflow: 'hidden',
                          textOverflow: 'ellipsis',
                          whiteSpace: 'nowrap',
                        }}
                      >
                        {ev.title}
                      </div>

                      <div style={{ fontSize: '12px', color: 'var(--color-text-muted)' }}>
                        Posted by {ev.authorName}
                      </div>
                    </div>
                  )
                })}
              </div>
            )}
          </div>

          {/* Section 2: Upcoming Deadlines */}
          <div className="content-card" style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', borderBottom: '1px solid var(--color-border)', paddingBottom: 'var(--space-3)' }}>
              <h2 style={{ fontSize: '16px', fontWeight: 700, margin: 0 }}>
                {STRINGS.overview?.home?.upcomingDeadlines || 'Upcoming deadlines'}
              </h2>
              <span style={{ fontSize: '13px', color: 'var(--color-text-muted)' }}>
                {data.deadlines.length} due
              </span>
            </div>

            {data.deadlines.length === 0 ? (
              <div
                style={{
                  textAlign: 'center',
                  padding: 'var(--space-8) var(--space-4)',
                  color: 'var(--color-text-muted)',
                  fontSize: '14px',
                }}
              >
                {STRINGS.overview?.home?.noDeadlines || 'No upcoming deadlines.'}
              </div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
                {data.deadlines.map((item) => (
                  <div
                    key={`${item.type}-${item.id}`}
                    onClick={() => navigate(item.targetPath)}
                    role="button"
                    tabIndex={0}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter' || e.key === ' ') {
                        e.preventDefault()
                        navigate(item.targetPath)
                      }
                    }}
                    style={{
                      padding: 'var(--space-3) var(--space-4)',
                      borderRadius: 'var(--radius-md)',
                      border: '1px solid var(--color-border)',
                      backgroundColor: 'var(--color-bg)',
                      cursor: 'pointer',
                      display: 'flex',
                      flexDirection: 'column',
                      gap: 'var(--space-1)',
                      transition: 'border-color var(--dur-fast), background-color var(--dur-fast)',
                    }}
                    onMouseEnter={(e) => {
                      e.currentTarget.style.backgroundColor = 'var(--color-surface-subtle)'
                    }}
                    onMouseLeave={(e) => {
                      e.currentTarget.style.backgroundColor = 'var(--color-bg)'
                    }}
                  >
                    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                      <span
                        style={{
                          fontSize: '11px',
                          fontWeight: 700,
                          padding: '2px 8px',
                          borderRadius: 'var(--radius-sm)',
                          backgroundColor: 'var(--color-surface-subtle)',
                          color: 'var(--color-text-muted)',
                        }}
                      >
                        {item.className}
                      </span>
                      <span
                        style={{
                          fontSize: '11px',
                          fontWeight: 600,
                          color: 'var(--color-text-muted)',
                          textTransform: 'uppercase',
                        }}
                      >
                        {item.type}
                      </span>
                    </div>

                    <div
                      style={{
                        fontSize: '14px',
                        fontWeight: 600,
                        color: 'var(--color-text)',
                        overflow: 'hidden',
                        textOverflow: 'ellipsis',
                        whiteSpace: 'nowrap',
                      }}
                    >
                      {item.title}
                    </div>

                    <div style={{ fontSize: '12px', color: 'var(--color-text-muted)' }}>
                      Due: {formatDateTime(item.deadline)}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}
    </PagePanel>
  )
}
