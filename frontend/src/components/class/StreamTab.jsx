import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { streamService } from '../../services/streamService.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

function getDateGroupLabel(dateStr) {
  const d = new Date(dateStr)
  const now = new Date()

  const isToday =
    d.getDate() === now.getDate() &&
    d.getMonth() === now.getMonth() &&
    d.getFullYear() === now.getFullYear()

  if (isToday) return STRINGS.stream.today || 'Today'

  const yesterday = new Date(now)
  yesterday.setDate(now.getDate() - 1)
  const isYesterday =
    d.getDate() === yesterday.getDate() &&
    d.getMonth() === yesterday.getMonth() &&
    d.getFullYear() === yesterday.getFullYear()

  if (isYesterday) return STRINGS.stream.yesterday || 'Yesterday'

  return d.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: d.getFullYear() !== now.getFullYear() ? 'numeric' : undefined,
  })
}

function formatTime(dateStr) {
  return new Date(dateStr).toLocaleTimeString('en-US', {
    hour: '2-digit',
    minute: '2-digit',
  })
}

function formatDue(dateStr) {
  return new Date(dateStr).toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

/**
 * StreamTab — FE-D-11, FE-PL-04
 * Chronological, read-only activity stream of published course documents, quizzes, and assignments.
 */
export default function StreamTab({ classId }) {
  const navigate = useNavigate()
  const { showToast } = useToast()
  const [events, setEvents] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let cancelled = false
    const loadStream = async () => {
      try {
        setLoading(true)
        const data = await streamService.getClassStream(classId)
        if (!cancelled) {
          setEvents(data)
        }
      } catch (err) {
        if (!cancelled) {
          showToast({ type: 'error', message: err.message || 'Failed to load stream.' })
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }
    loadStream()
    return () => {
      cancelled = true
    }
  }, [classId])

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '60px 0' }}>
        <Loading label={STRINGS.common.loading} />
      </div>
    )
  }

  if (events.length === 0) {
    return <EmptyState message={STRINGS.stream.empty} slot="empty-stream" />
  }

  // Group events by date label
  const groups = []
  let currentGroup = null

  events.forEach((ev) => {
    const label = getDateGroupLabel(ev.postedAt)
    if (!currentGroup || currentGroup.label !== label) {
      currentGroup = { label, items: [ev] }
      groups.push(currentGroup)
    } else {
      currentGroup.items.push(ev)
    }
  })

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-6)' }}>
      {groups.map((group) => (
        <section key={group.label} aria-label={group.label}>
          {/* Date Header */}
          <div
            style={{
              fontSize: '13px',
              fontWeight: 700,
              color: 'var(--color-text-muted)',
              textTransform: 'uppercase',
              letterSpacing: '0.04em',
              marginBottom: 'var(--space-3)',
              paddingBottom: 'var(--space-1)',
              borderBottom: '1px solid var(--color-border)',
            }}
          >
            {group.label}
          </div>

          {/* Event Items */}
          <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
            {group.items.map((ev) => {
              const typeLabel =
                ev.type === 'document'
                  ? STRINGS.stream.types.document
                  : ev.type === 'quiz'
                  ? STRINGS.stream.types.quiz
                  : STRINGS.stream.types.assignment

              const badgeClass =
                ev.type === 'document'
                  ? 'badge-published'
                  : ev.type === 'quiz'
                  ? 'badge-inprogress'
                  : 'badge-graded'

              return (
                <div
                  key={ev.id}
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
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    padding: 'var(--space-4) var(--space-5)',
                    backgroundColor: 'var(--color-bg)',
                    border: '1px solid var(--color-border)',
                    borderRadius: 'var(--radius-md)',
                    cursor: 'pointer',
                    transition: 'border-color var(--dur-fast), background-color var(--dur-fast)',
                    gap: 'var(--space-4)',
                  }}
                  onMouseEnter={(e) => {
                    e.currentTarget.style.backgroundColor = 'var(--color-surface-subtle)'
                    e.currentTarget.style.borderColor = 'var(--color-border-hover)'
                  }}
                  onMouseLeave={(e) => {
                    e.currentTarget.style.backgroundColor = 'var(--color-bg)'
                    e.currentTarget.style.borderColor = 'var(--color-border)'
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-4)', minWidth: 0 }}>
                    <span className={`badge ${badgeClass}`} style={{ flexShrink: 0, textTransform: 'uppercase', fontSize: '11px' }}>
                      {typeLabel}
                    </span>

                    <div style={{ minWidth: 0 }}>
                      <div
                        style={{
                          fontWeight: 600,
                          fontSize: '15px',
                          color: 'var(--color-text)',
                          overflow: 'hidden',
                          textOverflow: 'ellipsis',
                          whiteSpace: 'nowrap',
                        }}
                      >
                        {ev.title}
                      </div>

                      <div
                        style={{
                          fontSize: '12px',
                          color: 'var(--color-text-muted)',
                          marginTop: '2px',
                          display: 'flex',
                          flexWrap: 'wrap',
                          gap: 'var(--space-2)',
                        }}
                      >
                        <span>
                          {STRINGS.stream.postedBy} {ev.authorName} • {formatTime(ev.postedAt)}
                        </span>
                        {ev.dueAt && (
                          <span style={{ color: 'var(--color-accent)' }}>
                            • {STRINGS.stream.due} {formatDue(ev.dueAt)}
                          </span>
                        )}
                        {ev.fileName && (
                          <span>
                            • File: {ev.fileName}
                          </span>
                        )}
                      </div>
                    </div>
                  </div>

                  <span
                    style={{
                      fontSize: '13px',
                      color: 'var(--color-accent)',
                      fontWeight: 600,
                      flexShrink: 0,
                    }}
                  >
                    View
                  </span>
                </div>
              )
            })}
          </div>
        </section>
      ))}
    </div>
  )
}
