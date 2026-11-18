import { useState, useEffect, useRef } from 'react'
import { useNavigate, useLocation } from 'react-router-dom'
import AssetImage from './AssetImage.jsx'
import { notificationService } from '../services/notificationService.js'
import { STRINGS } from '../constants/strings.js'

function formatRelativeTime(isoStr) {
  if (!isoStr) return '—'
  const d = new Date(isoStr)
  const now = new Date()
  const diffSec = Math.floor((now - d) / 1000)

  if (diffSec < 60) return 'Just now'
  const diffMin = Math.floor(diffSec / 60)
  if (diffMin < 60) return `${diffMin}m ago`
  const diffHour = Math.floor(diffMin / 60)
  if (diffHour < 24) return `${diffHour}h ago`
  const diffDay = Math.floor(diffHour / 24)
  if (diffDay === 1) return 'Yesterday'
  if (diffDay < 7) return `${diffDay}d ago`
  return d.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: d.getFullYear() !== now.getFullYear() ? 'numeric' : undefined,
  })
}

function formatFullTime(isoStr) {
  if (!isoStr) return ''
  return new Date(isoStr).toLocaleString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

/**
 * NotificationBell — FE-PL-10, FE-D-10
 * Topbar notification bell button with unread badge and dropdown panel.
 */
export default function NotificationBell() {
  const navigate = useNavigate()
  const location = useLocation()
  const [isOpen, setIsOpen] = useState(false)
  const [notifications, setNotifications] = useState([])
  const [unreadCount, setUnreadCount] = useState(0)

  const containerRef = useRef(null)
  const buttonRef = useRef(null)

  // Fetch notifications and unread count
  const refreshNotifications = async () => {
    try {
      const list = await notificationService.getNotifications()
      setNotifications(list)
      const count = list.filter((n) => !n.isRead).length
      setUnreadCount(count)
    } catch (err) {
      // Handled silently
    }
  }

  // Reload count on mount and route change; close panel on route change
  useEffect(() => {
    setIsOpen(false)
    refreshNotifications()
  }, [location.pathname])

  // Handle click outside and Escape key
  useEffect(() => {
    if (!isOpen) return

    const handleClickOutside = (e) => {
      if (containerRef.current && !containerRef.current.contains(e.target)) {
        setIsOpen(false)
        buttonRef.current?.focus()
      }
    }

    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        setIsOpen(false)
        buttonRef.current?.focus()
      }
    }

    document.addEventListener('mousedown', handleClickOutside)
    document.addEventListener('keydown', handleKeyDown)
    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
      document.removeEventListener('keydown', handleKeyDown)
    }
  }, [isOpen])

  const handleToggle = () => {
    if (!isOpen) {
      refreshNotifications()
      setIsOpen(true)
    } else {
      setIsOpen(false)
    }
  }

  const handleMarkAllRead = async () => {
    await notificationService.markAllAsRead()
    setNotifications((prev) => prev.map((n) => ({ ...n, isRead: true })))
    setUnreadCount(0)
  }

  const handleItemClick = async (notif) => {
    await notificationService.markAsRead(notif.id)
    setNotifications((prev) =>
      prev.map((n) => (n.id === notif.id ? { ...n, isRead: true } : n))
    )
    setUnreadCount((prev) => Math.max(0, prev - 1))
    setIsOpen(false)
    if (notif.targetPath) {
      navigate(notif.targetPath)
    }
  }

  const badgeText = unreadCount > 9 ? '9+' : unreadCount > 0 ? String(unreadCount) : null
  const bellAriaLabel =
    unreadCount > 0
      ? (STRINGS.notifications?.unreadBadge || 'Notifications, {count} unread').replace(
          '{count}',
          unreadCount
        )
      : STRINGS.notifications?.openLabel || 'Notifications'

  return (
    <div
      ref={containerRef}
      style={{ position: 'relative', display: 'inline-flex', alignItems: 'center' }}
    >
      <button
        ref={buttonRef}
        type="button"
        onClick={handleToggle}
        aria-label={bellAriaLabel}
        aria-haspopup="dialog"
        aria-expanded={isOpen}
        style={{
          width: '40px',
          height: '40px',
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
          background: isOpen ? 'var(--color-surface-subtle)' : 'transparent',
          border: 'none',
          borderRadius: 'var(--radius-md)',
          cursor: 'pointer',
          position: 'relative',
          color: 'var(--color-text)',
          transition: 'background-color var(--dur-fast)',
        }}
        onMouseEnter={(e) => {
          e.currentTarget.style.backgroundColor = 'var(--color-surface-subtle)'
        }}
        onMouseLeave={(e) => {
          if (!isOpen) {
            e.currentTarget.style.backgroundColor = 'transparent'
          }
        }}
      >
        <AssetImage slot="ui-bell" width={20} height={20} alt="" />

        {/* Badge: max 9+, accent bg, text-inverse */}
        {badgeText && (
          <span
            aria-hidden="true"
            style={{
              position: 'absolute',
              top: '4px',
              right: '4px',
              minWidth: '18px',
              height: '18px',
              padding: '0 4px',
              borderRadius: '9px',
              backgroundColor: 'var(--color-accent)',
              color: 'var(--color-text-inverse)',
              fontSize: '11px',
              fontWeight: 700,
              lineHeight: '18px',
              textAlign: 'center',
              boxSizing: 'border-box',
              pointerEvents: 'none',
            }}
          >
            {badgeText}
          </span>
        )}
      </button>

      {/* Notifications Panel */}
      {isOpen && (
        <div
          role="dialog"
          aria-label={STRINGS.notifications?.title || 'Notifications'}
          style={{
            position: 'absolute',
            top: '48px',
            right: 0,
            width: '360px',
            maxHeight: '420px',
            backgroundColor: 'var(--color-bg)',
            border: '1px solid var(--color-border)',
            borderRadius: 'var(--radius-lg)',
            boxShadow: 'var(--shadow-lg, 0 10px 15px -3px rgba(0,0,0,0.1), 0 4px 6px -4px rgba(0,0,0,0.1))',
            zIndex: 100,
            display: 'flex',
            flexDirection: 'column',
            overflow: 'hidden',
          }}
        >
          {/* Header */}
          <div
            style={{
              padding: 'var(--space-3) var(--space-4)',
              borderBottom: '1px solid var(--color-border)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              backgroundColor: 'var(--color-surface-subtle)',
            }}
          >
            <span style={{ fontSize: '14px', fontWeight: 700, color: 'var(--color-text)' }}>
              {STRINGS.notifications?.title || 'Notifications'}
            </span>
            {notifications.length > 0 && unreadCount > 0 && (
              <button
                type="button"
                onClick={handleMarkAllRead}
                style={{
                  background: 'none',
                  border: 'none',
                  padding: 0,
                  fontSize: '12px',
                  fontWeight: 600,
                  color: 'var(--color-accent)',
                  cursor: 'pointer',
                  fontFamily: 'inherit',
                  textDecoration: 'none',
                }}
                onMouseEnter={(e) => {
                  e.currentTarget.style.textDecoration = 'underline'
                }}
                onMouseLeave={(e) => {
                  e.currentTarget.style.textDecoration = 'none'
                }}
              >
                {STRINGS.notifications?.markAllRead || 'Mark all as read'}
              </button>
            )}
          </div>

          {/* Body */}
          <div
            style={{
              overflowY: 'auto',
              maxHeight: '360px',
              display: 'flex',
              flexDirection: 'column',
            }}
          >
            {notifications.length === 0 ? (
              <div
                style={{
                  padding: 'var(--space-8) var(--space-4)',
                  textAlign: 'center',
                  color: 'var(--color-text-muted)',
                  fontSize: '14px',
                }}
              >
                {STRINGS.notifications?.empty || "You're all caught up."}
              </div>
            ) : (
              notifications.map((notif) => (
                <div
                  key={notif.id}
                  onClick={() => handleItemClick(notif)}
                  role="button"
                  tabIndex={0}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' || e.key === ' ') {
                      e.preventDefault()
                      handleItemClick(notif)
                    }
                  }}
                  title={formatFullTime(notif.timestamp)}
                  style={{
                    padding: 'var(--space-3) var(--space-4)',
                    borderBottom: '1px solid var(--color-border)',
                    cursor: 'pointer',
                    display: 'flex',
                    alignItems: 'flex-start',
                    gap: 'var(--space-3)',
                    backgroundColor: notif.isRead ? 'var(--color-bg)' : 'var(--color-surface-subtle)',
                    transition: 'background-color var(--dur-fast)',
                  }}
                  onMouseEnter={(e) => {
                    e.currentTarget.style.backgroundColor = 'var(--color-surface-subtle)'
                  }}
                  onMouseLeave={(e) => {
                    e.currentTarget.style.backgroundColor = notif.isRead
                      ? 'var(--color-bg)'
                      : 'var(--color-surface-subtle)'
                  }}
                >
                  {/* CSS round dot for unread */}
                  <span
                    aria-hidden="true"
                    style={{
                      width: '8px',
                      height: '8px',
                      borderRadius: '50%',
                      backgroundColor: notif.isRead ? 'transparent' : 'var(--color-accent)',
                      flexShrink: 0,
                      marginTop: '5px',
                    }}
                  />

                  {/* Text block */}
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div
                      style={{
                        fontSize: '13px',
                        lineHeight: 1.4,
                        color: 'var(--color-text)',
                        fontWeight: notif.isRead ? 400 : 600,
                        wordBreak: 'break-word',
                      }}
                    >
                      {notif.message}
                    </div>
                    <div
                      style={{
                        fontSize: '11px',
                        color: 'var(--color-text-muted)',
                        marginTop: 'var(--space-1)',
                      }}
                    >
                      {formatRelativeTime(notif.timestamp)}
                    </div>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  )
}
