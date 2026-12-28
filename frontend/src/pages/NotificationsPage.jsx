import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { authService } from '../services/authService.js'
import { notificationService } from '../services/notificationService.js'
import {
  applyMarkAllReadResult,
  applyMarkReadResult,
  buildNotificationAriaLabel,
  executeMarkAllReadFlow,
  executeNotificationOpenFlow,
  isAbortError,
  mapNotificationActionError,
  markNotificationUnavailable,
  mergeNotificationPages,
} from '../services/notificationData.js'
import { formatDateTimeGmt7 } from '../utils/dateTime.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import AssetImage from '../components/AssetImage.jsx'
import EmptyState from '../components/EmptyState.jsx'
import Loading from '../components/Loading.jsx'
import PageHeader from '../components/PageHeader.jsx'
import PagePanel from '../components/PagePanel.jsx'
import '../styles/notifications.css'

const PAGE_LIMIT = 20

function buildSessionScope(user) {
  return `${user?.id ?? ''}:${user?.role ?? ''}:${localStorage.getItem('jwt') || ''}`
}

function getCurrentScope() {
  return buildSessionScope(authService.getCurrentUser())
}

/**
 * NotificationsPage — STAB-11.01..11.02
 * Connects directly to real STAB-10 APIs with strict session isolation and
 * contract-compliant PATCH /read -> GET /target interaction.
 */
export default function NotificationsPage() {
  useDocumentTitle('Notifications')
  const navigate = useNavigate()

  const [user, setUser] = useState(() => authService.getCurrentUser())
  const scope = buildSessionScope(user)

  const [state, setState] = useState(null)
  const [retryTick, setRetryTick] = useState(0)
  const [loadingMore, setLoadingMore] = useState(false)
  const [loadMoreError, setLoadMoreError] = useState(null)
  const [openingId, setOpeningId] = useState(null)
  const [markingAll, setMarkingAll] = useState(false)
  const [actionFeedback, setActionFeedback] = useState(null)

  const generationRef = useRef(0)
  const loadMoreControllerRef = useRef(null)
  const actionControllerRef = useRef(null)
  const markAllControllerRef = useRef(null)

  useEffect(() => authService.subscribe(setUser), [])

  useEffect(() => {
    const controller = new AbortController()
    const version = ++generationRef.current

    if (loadMoreControllerRef.current) {
      loadMoreControllerRef.current.abort()
      loadMoreControllerRef.current = null
    }
    if (actionControllerRef.current) {
      actionControllerRef.current.abort()
      actionControllerRef.current = null
    }
    if (markAllControllerRef.current) {
      markAllControllerRef.current.abort()
      markAllControllerRef.current = null
    }

    setLoadingMore(false)
    setLoadMoreError(null)
    setOpeningId(null)
    setMarkingAll(false)
    setActionFeedback(null)
    setState({ scope, loading: true, error: null, data: null })

    notificationService
      .listNotifications({ limit: PAGE_LIMIT, signal: controller.signal })
      .then((data) => {
        if (controller.signal.aborted || version !== generationRef.current || getCurrentScope() !== scope) {
          return
        }
        setState({ scope, loading: false, error: null, data })
      })
      .catch((error) => {
        if (
          controller.signal.aborted ||
          isAbortError(error) ||
          version !== generationRef.current ||
          getCurrentScope() !== scope
        ) {
          return
        }
        const mapped = mapNotificationActionError(error, 'list')
        setState({
          scope,
          loading: false,
          error: mapped.message,
          data: null,
        })
      })

    return () => {
      controller.abort()
      if (loadMoreControllerRef.current) {
        loadMoreControllerRef.current.abort()
        loadMoreControllerRef.current = null
      }
      if (actionControllerRef.current) {
        actionControllerRef.current.abort()
        actionControllerRef.current = null
      }
      if (markAllControllerRef.current) {
        markAllControllerRef.current.abort()
        markAllControllerRef.current = null
      }
    }
  }, [scope, retryTick])

  const current = state?.scope === scope ? state : null
  const isLoading = !current || current.loading
  const data = current?.data || null
  const items = data?.items || []
  const unreadCount = data?.unreadCount ?? 0
  const nextCursor = data?.nextCursor || null
  const visibleFeedback = actionFeedback?.scope === scope ? actionFeedback : null

  const handleOpenNotification = async (item) => {
    if (openingId !== null || markingAll) return

    if (actionControllerRef.current) {
      actionControllerRef.current.abort()
    }
    const controller = new AbortController()
    actionControllerRef.current = controller
    const version = generationRef.current
    const isStale = () =>
      controller.signal.aborted ||
      version !== generationRef.current ||
      getCurrentScope() !== scope

    setOpeningId(item.id)
    setActionFeedback(null)

    try {
      const outcome = await executeNotificationOpenFlow({
        item,
        markAsRead: (id) => notificationService.markAsRead(id, { signal: controller.signal }),
        resolveTarget: (id) => notificationService.resolveTarget(id, { signal: controller.signal }),
        onReadSaved: (readResult) => {
          setState((prev) => {
            if (!prev || prev.scope !== scope || !prev.data) return prev
            return {
              ...prev,
              data: applyMarkReadResult(prev.data, readResult),
            }
          })
        },
        isStale,
      })

      if (isStale() || outcome.status === 'STALE') {
        return
      }

      if (outcome.status === 'NAVIGATE') {
        navigate(outcome.targetPath)
        return
      }

      if (outcome.status === 'READ_ERROR') {
        setActionFeedback({
          scope,
          tone: 'error',
          message: outcome.error.message,
          retryItem: outcome.error.retryable ? item : null,
        })
        if (outcome.error.markUnavailable) {
          setState((prev) => {
            if (!prev || prev.scope !== scope || !prev.data) return prev
            return {
              ...prev,
              data: markNotificationUnavailable(prev.data, item.id),
            }
          })
        }
        return
      }

      if (outcome.status === 'TARGET_ERROR') {
        if (outcome.error.markUnavailable) {
          setState((prev) => {
            if (!prev || prev.scope !== scope || !prev.data) return prev
            return {
              ...prev,
              data: markNotificationUnavailable(prev.data, item.id),
            }
          })
        }
        setActionFeedback({
          scope,
          tone: outcome.error.markUnavailable ? 'warning' : 'error',
          message: outcome.error.message,
          retryItem: outcome.error.retryable ? { ...item, read: true } : null,
        })
      }
    } finally {
      if (actionControllerRef.current === controller) {
        actionControllerRef.current = null
      }
      if (!isStale()) {
        setOpeningId(null)
      }
    }
  }

  const handleMarkAllRead = async () => {
    if (markingAll || openingId !== null || unreadCount <= 0) return

    if (markAllControllerRef.current) {
      markAllControllerRef.current.abort()
    }
    const controller = new AbortController()
    markAllControllerRef.current = controller
    const version = generationRef.current
    const isStale = () =>
      controller.signal.aborted ||
      version !== generationRef.current ||
      getCurrentScope() !== scope

    setMarkingAll(true)
    setActionFeedback(null)

    try {
      const outcome = await executeMarkAllReadFlow({
        unreadCount,
        markAllAsRead: () => notificationService.markAllAsRead({ signal: controller.signal }),
        isStale,
      })

      if (isStale() || outcome.status === 'STALE' || outcome.status === 'NOOP') {
        return
      }

      if (outcome.status === 'SUCCESS') {
        setState((prev) => {
          if (!prev || prev.scope !== scope || !prev.data) return prev
          return {
            ...prev,
            data: applyMarkAllReadResult(prev.data, outcome.result),
          }
        })
        return
      }

      if (outcome.status === 'ERROR') {
        setActionFeedback({
          scope,
          tone: 'error',
          message: outcome.error.message,
          retryItem: null,
          retryMarkAll: outcome.error.retryable,
        })
      }
    } finally {
      if (markAllControllerRef.current === controller) {
        markAllControllerRef.current = null
      }
      if (!isStale()) {
        setMarkingAll(false)
      }
    }
  }

  const handleLoadMore = async () => {
    if (!nextCursor || loadingMore) return
    const controller = new AbortController()
    loadMoreControllerRef.current = controller
    const version = generationRef.current

    setLoadingMore(true)
    setLoadMoreError(null)

    try {
      const nextPage = await notificationService.listNotifications({
        limit: PAGE_LIMIT,
        cursor: nextCursor,
        signal: controller.signal,
      })
      if (controller.signal.aborted || version !== generationRef.current || getCurrentScope() !== scope) {
        return
      }
      setState((prev) => {
        if (!prev || prev.scope !== scope || !prev.data) return prev
        return {
          ...prev,
          data: {
            items: mergeNotificationPages(prev.data.items, nextPage.items),
            unreadCount: nextPage.unreadCount,
            nextCursor: nextPage.nextCursor,
            serverTime: nextPage.serverTime,
          },
        }
      })
    } catch (error) {
      if (
        controller.signal.aborted ||
        isAbortError(error) ||
        version !== generationRef.current ||
        getCurrentScope() !== scope
      ) {
        return
      }
      setLoadMoreError('Unable to load more notifications. Please try again.')
    } finally {
      if (loadMoreControllerRef.current === controller) {
        loadMoreControllerRef.current = null
      }
      if (!controller.signal.aborted && version === generationRef.current && getCurrentScope() === scope) {
        setLoadingMore(false)
      }
    }
  }

  const headerActions =
    !isLoading && !current?.error && data ? (
      <div className="notifications-header-actions">
        <span
          className={`notifications-unread-pill ${unreadCount > 0 ? 'notifications-unread-pill--active' : ''}`}
          aria-live="polite"
        >
          {unreadCount > 0 ? `${unreadCount} unread` : 'All caught up'}
        </span>
        <button
          type="button"
          className="btn btn-secondary notifications-mark-all-btn"
          disabled={markingAll || openingId !== null || unreadCount === 0}
          aria-busy={markingAll || undefined}
          onClick={handleMarkAllRead}
        >
          {markingAll ? 'Marking all...' : 'Mark all as read'}
        </button>
      </div>
    ) : null

  return (
    <PagePanel>
      <PageHeader
        title="Notifications"
        subtitle={
          user?.role === 'TEACHER'
            ? 'New class members and first assignment submissions across your classes.'
            : 'Updates from your enrolled classes and graded assignments.'
        }
        actions={headerActions}
      />

      {visibleFeedback && (
        <div
          className={`notifications-feedback notifications-feedback--${visibleFeedback.tone}`}
          role="alert"
        >
          <p>{visibleFeedback.message}</p>
          <div className="notifications-feedback-actions">
            {visibleFeedback.retryItem && (
              <button
                type="button"
                className="btn btn-secondary"
                disabled={openingId !== null || markingAll}
                onClick={() => handleOpenNotification(visibleFeedback.retryItem)}
              >
                Retry
              </button>
            )}
            {visibleFeedback.retryMarkAll && (
              <button
                type="button"
                className="btn btn-secondary"
                disabled={markingAll || openingId !== null || unreadCount === 0}
                onClick={handleMarkAllRead}
              >
                Retry
              </button>
            )}
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setActionFeedback(null)}
            >
              Dismiss
            </button>
          </div>
        </div>
      )}

      {isLoading && (
        <div role="status">
          <Loading label="Loading notifications..." />
        </div>
      )}

      {!isLoading && current?.error && (
        <div className="notifications-error" role="alert">
          <p>{current.error}</p>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => setRetryTick((tick) => tick + 1)}
          >
            Retry
          </button>
        </div>
      )}

      {!isLoading && !current?.error && data && items.length === 0 && (
        <EmptyState
          slot="empty-stream"
          message="No notifications yet."
        />
      )}

      {!isLoading && !current?.error && data && items.length > 0 && (
        <>
          <ul className="notifications-list" aria-label="Notifications list">
            {items.map((item) => {
              const isOpening = openingId === item.id
              return (
                <li
                  key={item.id}
                  className="notification-list-item"
                  data-notification-id={item.id}
                  data-notification-type={item.type}
                  data-read-state={item.read ? 'read' : 'unread'}
                  data-target-state={item.targetState}
                >
                  <button
                    type="button"
                    className={`notification-card notification-card-button ${item.read ? '' : 'notification-card--unread'} ${item.unavailable ? 'notification-card--unavailable' : ''}`}
                    aria-label={buildNotificationAriaLabel(item)}
                    aria-busy={isOpening || undefined}
                    disabled={openingId !== null || markingAll}
                    onClick={() => handleOpenNotification(item)}
                  >
                    <span className="notification-leading">
                      <span
                        className={`notification-dot ${item.read ? '' : 'notification-dot--unread'}`}
                        aria-hidden="true"
                      />
                      <span className="notification-icon-wrap" aria-hidden="true">
                        <AssetImage slot={item.asset} width={20} height={20} alt="" />
                      </span>
                    </span>

                    <span className="notification-body">
                      <span className="notification-top-row">
                        <span className="notification-badges">
                          <span className={`notification-type-badge notification-type-badge--${item.variant}`}>
                            {item.badge}
                          </span>
                          <span
                            className={`notification-read-state ${item.read ? '' : 'notification-read-state--unread'}`}
                          >
                            {item.read ? 'Read' : 'Unread'}
                          </span>
                        </span>
                        <time className="notification-time" dateTime={item.occurredAt}>
                          {formatDateTimeGmt7(item.occurredAt)} GMT+7
                        </time>
                      </span>

                      <span className={`notification-title ${item.unavailable ? 'notification-title--unavailable' : ''}`}>
                        {item.title}
                      </span>

                      <span className="notification-meta-row">
                        <span className="notification-summary">{item.summary}</span>
                        {item.className && (
                          <span className="notification-class-name">Class: {item.className}</span>
                        )}
                        {item.scoreText && (
                          <span className="notification-score-chip">{item.scoreText}</span>
                        )}
                        <span className="notification-action-cue" aria-hidden="true">
                          {isOpening ? 'Opening...' : item.unavailable ? 'Unavailable' : 'Open'}
                        </span>
                      </span>
                    </span>
                  </button>
                </li>
              )
            })}
          </ul>

          {(nextCursor || loadMoreError) && (
            <div className="notifications-footer">
              {loadMoreError && (
                <div className="notifications-error" role="alert">
                  <p>{loadMoreError}</p>
                  {nextCursor && (
                    <button
                      type="button"
                      className="btn btn-secondary"
                      disabled={loadingMore}
                      onClick={handleLoadMore}
                    >
                      {loadingMore ? 'Loading more...' : 'Retry'}
                    </button>
                  )}
                </div>
              )}
              {nextCursor && !loadMoreError && (
                <button
                  type="button"
                  className="btn btn-secondary"
                  disabled={loadingMore}
                  onClick={handleLoadMore}
                >
                  {loadingMore ? 'Loading more...' : 'Load more'}
                </button>
              )}
            </div>
          )}
        </>
      )}
    </PagePanel>
  )
}
