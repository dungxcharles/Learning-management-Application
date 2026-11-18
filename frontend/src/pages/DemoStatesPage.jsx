import { useState, useEffect } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { mockDb } from '../mock/db.js'
import { authService } from '../services/authService.js'
import { classService } from '../services/classService.js'
import { useToast } from '../context/ToastContext.jsx'
import { STRINGS } from '../constants/strings.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * Demo States page — ui-spec §5, §6.3, FE-SYS-01
 * Simulates errors, tests conflict states, and manages demo test accounts.
 */
export default function DemoStatesPage() {
  useDocumentTitle('Demo States & Simulations')
  const navigate = useNavigate()
  const { showToast } = useToast()
  const [currentUser, setCurrentUser] = useState(authService.getCurrentUser())
  const [showInlineNetworkBanner, setShowInlineNetworkBanner] = useState(false)
  const [show409Modal, setShow409Modal] = useState(false)
  const [conflictDetail, setConflictDetail] = useState(null)

  useEffect(() => {
    setCurrentUser(authService.getCurrentUser())
  }, [])

  const handleSimulate401 = () => {
    authService.logout()
    setCurrentUser(null)
    showToast({ type: 'error', message: '401 Unauthorized: Session expired.' })
    navigate('/401')
  }

  const handleSimulate403 = () => {
    navigate('/403')
  }

  const handleSimulate404 = () => {
    navigate('/404')
  }

  const handleSimulate409Page = () => {
    navigate('/409')
  }

  const handleSimulateNetworkPage = () => {
    showToast({ type: 'error', message: 'Network connection lost.' })
    navigate('/network-error')
  }

  const handleSimulate409Modal = () => {
    setConflictDetail({
      title: '409 Conflict State',
      rule: 'State Lock / Concurrent Modification Violation',
      message:
        'The requested operation was rejected because the resource was modified by another user or locks are active. In LearnClass, 409 Conflict occurs when attempting to delete a class with active members, editing locked quiz questions, or deleting assignments with existing student submissions.',
    })
    setShow409Modal(true)
    showToast({
      type: 'error',
      message: '409 Conflict: The resource was modified by another user. Reloading data...',
    })
  }

  const handleTestReal409 = async () => {
    try {
      // Attempt to delete cls-a which has enrolled members and materials
      await classService.deleteClass('cls-a')
    } catch (err) {
      setConflictDetail({
        title: '409 Conflict (Real Service Response)',
        rule: `Error Status: ${err.status || 409}`,
        message: err.message || 'Cannot delete class with existing members, documents, quizzes, or assignments.',
      })
      setShow409Modal(true)
      showToast({
        type: 'error',
        message: `409 Conflict: ${err.message}`,
      })
    }
  }

  const handleToggleInlineNetwork = () => {
    setShowInlineNetworkBanner((prev) => !prev)
    if (!showInlineNetworkBanner) {
      showToast({ type: 'error', message: 'Simulated inline network error enabled.' })
    }
  }

  const handleResetData = () => {
    mockDb.reset()
    showToast({ type: 'success', message: STRINGS.system.demoStates.resetSuccess })
  }

  const handleLogout = () => {
    authService.logout()
    setCurrentUser(null)
    showToast({ type: 'success', message: 'Logged out successfully.' })
  }

  const errorScreens = [
    {
      code: '401',
      title: 'Unauthorized',
      desc: 'Session expired or unauthenticated access.',
      path: '/401',
      action: handleSimulate401,
      btnLabel: 'Open 401 Screen',
    },
    {
      code: '403',
      title: 'Forbidden',
      desc: 'Access denied due to insufficient permissions or role.',
      path: '/403',
      action: handleSimulate403,
      btnLabel: 'Open 403 Screen',
    },
    {
      code: '404',
      title: 'Not Found',
      desc: 'Resource or URL does not exist on the platform.',
      path: '/404',
      action: handleSimulate404,
      btnLabel: 'Open 404 Screen',
    },
    {
      code: '409',
      title: 'Conflict',
      desc: 'Resource lock or concurrent modification violation.',
      path: '/409',
      action: handleSimulate409Page,
      btnLabel: 'Open 409 Screen',
    },
    {
      code: 'NET',
      title: 'Network Error',
      desc: 'Connection lost or server is unreachable.',
      path: '/network-error',
      action: handleSimulateNetworkPage,
      btnLabel: 'Open Network Screen',
    },
  ]

  const testAccounts = [
    {
      username: 'teacher_demo',
      role: 'Teacher',
      name: 'Dr. Alexander Smith',
      summary: 'Primary teacher with active classes, documents, quizzes & assignments.',
    },
    {
      username: 'student1_demo',
      role: 'Student',
      name: 'Emma Watson',
      summary: 'Enrolled student with submitted assignments and completed quizzes.',
    },
    {
      username: 'student2_demo',
      role: 'Student',
      name: 'Liam Johnson',
      summary: 'Enrolled student actively taking ongoing assessments.',
    },
    {
      username: 'student3_demo',
      role: 'Student',
      name: 'Sophia Davis',
      summary: 'Enrolled student participating in class discussions and streams.',
    },
    {
      username: 'teacher_empty',
      role: 'Teacher',
      name: 'Professor Blank',
      summary: 'Clean teacher account with 0 classes to test empty dashboard state.',
    },
    {
      username: 'student_empty',
      role: 'Student',
      name: 'Oliver Empty',
      summary: 'Clean student account with 0 enrolled classes to test empty state.',
    },
  ]

  return (
    <div style={{ maxWidth: '880px', margin: '32px auto', padding: '0 var(--space-4)' }}>
      {/* Page Header Card */}
      <div className="content-card" style={{ marginBottom: 'var(--space-5)', padding: 'var(--space-6)' }}>
        <h1 style={{ fontSize: '22px', fontWeight: 700, margin: '0 0 var(--space-2)' }}>
          {STRINGS.system.demoStates.title}
        </h1>
        <p style={{ color: 'var(--color-text-muted)', fontSize: '14px', lineHeight: 1.5, margin: 0 }}>
          {STRINGS.system.demoStates.description}
        </p>

        {/* Current Session Banner */}
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            flexWrap: 'wrap',
            gap: 'var(--space-3)',
            marginTop: 'var(--space-5)',
            padding: 'var(--space-4)',
            backgroundColor: currentUser ? 'var(--color-accent-tint)' : 'var(--color-surface-subtle)',
            borderRadius: 'var(--radius-md)',
            border: '1px solid var(--color-border)',
          }}
        >
          <div style={{ minWidth: '220px' }}>
            <div style={{ fontSize: '11px', fontWeight: 600, color: 'var(--color-text-muted)', textTransform: 'uppercase', letterSpacing: '0.04em' }}>
              Current User Session
            </div>
            <div style={{ fontSize: '15px', color: 'var(--color-text)', marginTop: '3px' }}>
              {currentUser ? (
                <>
                  <strong style={{ color: 'var(--color-accent)' }}>{currentUser.displayName}</strong>{' '}
                  <span style={{ color: 'var(--color-text-muted)', fontSize: '13px' }}>
                    (@{currentUser.username} • {currentUser.role})
                  </span>
                </>
              ) : (
                <span style={{ color: 'var(--color-text-muted)', fontStyle: 'italic' }}>
                  No active session (Chưa đăng nhập / Khách)
                </span>
              )}
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
            {currentUser ? (
              <>
                <button
                  type="button"
                  className="btn btn-secondary"
                  style={{ padding: '6px 14px', fontSize: '13px', whiteSpace: 'normal' }}
                  onClick={handleLogout}
                >
                  Sign out (Đăng xuất)
                </button>
                <button
                  type="button"
                  className="btn btn-primary"
                  style={{ padding: '6px 14px', fontSize: '13px', whiteSpace: 'normal' }}
                  onClick={() => navigate('/classes')}
                >
                  Go to Classes
                </button>
              </>
            ) : (
              <Link to="/login" className="btn btn-primary" style={{ padding: '6px 14px', fontSize: '13px' }}>
                Sign In (/login)
              </Link>
            )}
          </div>
        </div>

        {showInlineNetworkBanner && (
          <div
            style={{
              marginTop: 'var(--space-4)',
              padding: 'var(--space-3) var(--space-4)',
              backgroundColor: 'var(--color-danger-bg)',
              border: '1px solid var(--color-danger-border)',
              borderRadius: 'var(--radius-md)',
              color: 'var(--color-danger)',
              fontSize: '13px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
            }}
          >
            <span>⚠️ Simulated offline mode is active. Server queries will fail.</span>
            <button
              type="button"
              className="btn btn-secondary"
              style={{ padding: '2px 8px', fontSize: '12px' }}
              onClick={handleToggleInlineNetwork}
            >
              Dismiss
            </button>
          </div>
        )}
      </div>

      {/* Section 1: Error Pages */}
      <div className="content-card" style={{ marginBottom: 'var(--space-5)', padding: 'var(--space-6)' }}>
        <div style={{ marginBottom: 'var(--space-4)' }}>
          <h2 style={{ fontSize: '17px', fontWeight: 700, margin: '0 0 var(--space-1)' }}>
            System Error Pages (Màn hình lỗi trực quan)
          </h2>
          <p style={{ color: 'var(--color-text-muted)', fontSize: '13px', margin: 0 }}>
            Click to navigate directly to the full-screen error view with custom SVG artwork:
          </p>
        </div>

        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))',
            gap: 'var(--space-3)',
          }}
        >
          {errorScreens.map((item) => (
            <div
              key={item.code}
              style={{
                border: '1px solid var(--color-border)',
                borderRadius: 'var(--radius-md)',
                padding: 'var(--space-4)',
                backgroundColor: 'var(--color-bg)',
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'space-between',
              }}
            >
              <div>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 'var(--space-2)' }}>
                  <span
                    style={{
                      display: 'inline-block',
                      padding: '2px 8px',
                      fontSize: '11px',
                      fontWeight: 700,
                      borderRadius: 'var(--radius-sm)',
                      backgroundColor: 'var(--color-surface-subtle)',
                      color: 'var(--color-text)',
                      border: '1px solid var(--color-border)',
                    }}
                  >
                    {item.code}
                  </span>
                  <span style={{ fontSize: '11px', color: 'var(--color-text-muted)', fontFamily: 'monospace' }}>
                    {item.path}
                  </span>
                </div>
                <div style={{ fontSize: '15px', fontWeight: 600, color: 'var(--color-text)', marginBottom: 'var(--space-1)' }}>
                  {item.title}
                </div>
                <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', lineHeight: 1.4 }}>
                  {item.desc}
                </div>
              </div>

              <button
                type="button"
                className="btn btn-secondary"
                style={{ marginTop: 'var(--space-4)', width: '100%', padding: '6px 12px', fontSize: '13px', whiteSpace: 'normal' }}
                onClick={item.action}
              >
                {item.btnLabel}
              </button>
            </div>
          ))}
        </div>
      </div>

      {/* Section 2: Interactive Business & State Simulations */}
      <div className="content-card" style={{ marginBottom: 'var(--space-5)', padding: 'var(--space-6)' }}>
        <div style={{ marginBottom: 'var(--space-4)' }}>
          <h2 style={{ fontSize: '17px', fontWeight: 700, margin: '0 0 var(--space-1)' }}>
            Interactive & Business Rule Simulations
          </h2>
          <p style={{ color: 'var(--color-text-muted)', fontSize: '13px', margin: 0 }}>
            Test state locks, in-page conflict dialogs, and real service rejections:
          </p>
        </div>

        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))',
            gap: 'var(--space-3)',
          }}
        >
          <div
            style={{
              border: '1px solid var(--color-border)',
              borderRadius: 'var(--radius-md)',
              padding: 'var(--space-4)',
              backgroundColor: 'var(--color-bg)',
            }}
          >
            <div style={{ fontSize: '14px', fontWeight: 600, marginBottom: 'var(--space-1)' }}>
              409 Conflict Dialog
            </div>
            <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', lineHeight: 1.4, marginBottom: 'var(--space-3)' }}>
              Open in-page modal dialog detailing 409 business rules and data reload flow.
            </div>
            <button
              type="button"
              className="btn btn-secondary"
              style={{ width: '100%', padding: '6px 12px', fontSize: '13px', whiteSpace: 'normal' }}
              onClick={handleSimulate409Modal}
            >
              Open 409 Conflict Modal
            </button>
          </div>

          <div
            style={{
              border: '1px solid var(--color-border)',
              borderRadius: 'var(--radius-md)',
              padding: 'var(--space-4)',
              backgroundColor: 'var(--color-bg)',
            }}
          >
            <div style={{ fontSize: '14px', fontWeight: 600, marginBottom: 'var(--space-1)' }}>
              Real 409 Backend Rejection
            </div>
            <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', lineHeight: 1.4, marginBottom: 'var(--space-3)' }}>
              Attempt to delete class <code>cls-a</code> which has active students and documents.
            </div>
            <button
              type="button"
              className="btn btn-secondary"
              style={{ width: '100%', padding: '6px 12px', fontSize: '13px', whiteSpace: 'normal' }}
              onClick={handleTestReal409}
            >
              Test Real 409 (Delete cls-a)
            </button>
          </div>

          <div
            style={{
              border: '1px solid var(--color-border)',
              borderRadius: 'var(--radius-md)',
              padding: 'var(--space-4)',
              backgroundColor: 'var(--color-bg)',
            }}
          >
            <div style={{ fontSize: '14px', fontWeight: 600, marginBottom: 'var(--space-1)' }}>
              Inline Network Warning
            </div>
            <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', lineHeight: 1.4, marginBottom: 'var(--space-3)' }}>
              Toggle an inline warning banner simulating temporary lost connectivity.
            </div>
            <button
              type="button"
              className="btn btn-secondary"
              style={{ width: '100%', padding: '6px 12px', fontSize: '13px', whiteSpace: 'normal' }}
              onClick={handleToggleInlineNetwork}
            >
              {showInlineNetworkBanner ? 'Hide Network Banner' : 'Show Network Banner'}
            </button>
          </div>
        </div>
      </div>

      {/* Section 3: Test Accounts */}
      <div className="content-card" style={{ marginBottom: 'var(--space-5)', padding: 'var(--space-6)' }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: 'var(--space-2)', marginBottom: 'var(--space-4)' }}>
          <div>
            <h2 style={{ fontSize: '17px', fontWeight: 700, margin: '0 0 var(--space-1)' }}>
              Test Accounts (Chuyển đổi tài khoản)
            </h2>
            <p style={{ color: 'var(--color-text-muted)', fontSize: '13px', margin: 0 }}>
              One-click instant login. Click any card to switch session right here:
            </p>
          </div>
          {currentUser && (
            <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
              <span style={{ fontSize: '12px', color: 'var(--color-success)', fontWeight: 600 }}>
                ● Logged in as @{currentUser.username}
              </span>
              <button
                type="button"
                className="btn btn-secondary"
                style={{ padding: '3px 10px', fontSize: '12px', whiteSpace: 'normal' }}
                onClick={handleLogout}
              >
                Sign out
              </button>
            </div>
          )}
        </div>

        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(360px, 1fr))',
            gap: 'var(--space-3)',
          }}
        >
          {testAccounts.map((acc) => {
            const isActive = currentUser?.username === acc.username

            return (
              <div
                key={acc.username}
                style={{
                  border: isActive ? '1.5px solid var(--color-accent)' : '1px solid var(--color-border)',
                  backgroundColor: isActive ? 'var(--color-accent-tint)' : 'var(--color-bg)',
                  borderRadius: 'var(--radius-md)',
                  padding: 'var(--space-4)',
                  display: 'flex',
                  flexDirection: 'column',
                  justifyContent: 'space-between',
                  boxShadow: isActive ? 'var(--shadow-sm)' : 'none',
                }}
              >
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 'var(--space-2)', marginBottom: 'var(--space-2)' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                      <span
                        style={{
                          display: 'inline-block',
                          padding: '1px 6px',
                          fontSize: '11px',
                          fontWeight: 700,
                          borderRadius: 'var(--radius-sm)',
                          backgroundColor: acc.role === 'Teacher' ? 'var(--color-surface-subtle)' : 'var(--color-border)',
                          color: 'var(--color-text)',
                        }}
                      >
                        {acc.role}
                      </span>
                      <strong style={{ fontSize: '14px', color: 'var(--color-text)' }}>{acc.name}</strong>
                    </div>

                    {isActive && (
                      <span style={{ fontSize: '11px', color: 'var(--color-accent)', fontWeight: 700 }}>
                        ● Active
                      </span>
                    )}
                  </div>

                  <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', marginBottom: 'var(--space-2)' }}>
                    Username: <code style={{ color: 'var(--color-accent)', fontWeight: 600 }}>@{acc.username}</code>
                  </div>

                  <div style={{ fontSize: '12px', color: 'var(--color-text-muted)', lineHeight: 1.4 }}>
                    {acc.summary}
                  </div>
                </div>

                <div style={{ marginTop: 'var(--space-4)', display: 'flex', gap: 'var(--space-2)' }}>
                  {isActive ? (
                    <>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        style={{ flex: 1, padding: '6px 12px', fontSize: '12px', whiteSpace: 'normal' }}
                        onClick={handleLogout}
                      >
                        Sign out (Đăng xuất)
                      </button>
                      <button
                        type="button"
                        className="btn btn-primary"
                        style={{ padding: '6px 14px', fontSize: '12px', whiteSpace: 'normal' }}
                        onClick={() => navigate('/classes')}
                      >
                        Open Classes
                      </button>
                    </>
                  ) : (
                    <button
                      type="button"
                      className="btn btn-secondary"
                      style={{ width: '100%', padding: '6px 12px', fontSize: '12px', whiteSpace: 'normal' }}
                      onClick={async () => {
                        const session = await authService.loginAs(acc.username)
                        setCurrentUser(session)
                        showToast({ type: 'success', message: `Signed in as ${acc.name} (@${acc.username})` })
                      }}
                    >
                      Switch to @{acc.username}
                    </button>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      </div>

      {/* Section 4: Data Reset & System Links */}
      <div className="content-card" style={{ padding: 'var(--space-6)' }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: 'var(--space-4)' }}>
          <div>
            <div style={{ fontSize: '15px', fontWeight: 600, color: 'var(--color-text)', marginBottom: 'var(--space-1)' }}>
              Reset Mock Storage
            </div>
            <div style={{ fontSize: '13px', color: 'var(--color-text-muted)' }}>
              Restore all mock data (classes, assignments, quizzes, users) to clean seed state.
            </div>
          </div>
          <button
            type="button"
            className="btn btn-danger"
            style={{ padding: '8px 18px', fontSize: '13px', whiteSpace: 'normal' }}
            onClick={handleResetData}
          >
            {STRINGS.system.demoStates.resetData}
          </button>
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 'var(--space-4)', marginTop: 'var(--space-5)', paddingTop: 'var(--space-4)', borderTop: '1px solid var(--color-border)', fontSize: '13px' }}>
          <span style={{ color: 'var(--color-text-muted)', fontWeight: 600 }}>Quick Navigation:</span>
          <Link to="/" style={{ color: 'var(--color-accent)' }}>
            Welcome Page (/)
          </Link>
          <Link to="/login" style={{ color: 'var(--color-accent)' }}>
            Sign In (/login)
          </Link>
          <Link to="/login/demo" style={{ color: 'var(--color-accent)' }}>
            Demo Login Picker (/login/demo)
          </Link>
          <Link to="/classes" style={{ color: 'var(--color-accent)' }}>
            Class Dashboard (/classes)
          </Link>
        </div>
      </div>

      {/* 409 Conflict Dialog Modal */}
      {show409Modal && conflictDetail && (
        <div
          className="modal-backdrop"
          onClick={() => setShow409Modal(false)}
          style={{
            position: 'fixed',
            inset: 0,
            backgroundColor: 'rgba(0, 0, 0, 0.45)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            zIndex: 1000,
            padding: 'var(--space-4)',
          }}
        >
          <div
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="modal-409-title"
            onClick={(e) => e.stopPropagation()}
            style={{
              backgroundColor: 'var(--color-bg)',
              borderRadius: 'var(--radius-lg)',
              maxWidth: '520px',
              width: '100%',
              padding: 'var(--space-6)',
              boxShadow: 'var(--shadow-lg)',
              border: '1px solid var(--color-border)',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)', marginBottom: 'var(--space-2)' }}>
              <span
                style={{
                  display: 'inline-block',
                  padding: '2px 8px',
                  borderRadius: 'var(--radius-sm)',
                  backgroundColor: 'var(--color-danger-bg)',
                  color: 'var(--color-danger)',
                  fontSize: '12px',
                  fontWeight: 700,
                }}
              >
                HTTP 409
              </span>
              <h3 id="modal-409-title" style={{ fontSize: '18px', fontWeight: 700, margin: 0, color: 'var(--color-text)' }}>
                {conflictDetail.title}
              </h3>
            </div>

            <p style={{ fontSize: '13px', fontWeight: 600, color: 'var(--color-danger)', margin: 'var(--space-2) 0' }}>
              {conflictDetail.rule}
            </p>

            <p style={{ fontSize: '14px', lineHeight: 1.5, color: 'var(--color-text-muted)', margin: 'var(--space-3) 0 var(--space-5)' }}>
              {conflictDetail.message}
            </p>

            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 'var(--space-3)' }}>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setShow409Modal(false)}
              >
                Close (Đóng)
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => {
                  setShow409Modal(false)
                  showToast({ type: 'success', message: 'Data refreshed to latest server state.' })
                }}
              >
                Refresh Data (Làm mới)
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
