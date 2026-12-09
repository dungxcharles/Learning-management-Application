import { useEffect, useRef, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import AssetImage from './AssetImage.jsx'
import { authService } from '../services/authService.js'
import { STRINGS } from '../constants/strings.js'

function initials(name) {
  const parts = (name || 'User').trim().split(/\s+/)
  return (parts.length > 1 ? parts[0][0] + parts[parts.length - 1][0] : parts[0].slice(0, 2)).toUpperCase()
}

/** Header account actions; retains the existing Profile and logout services. */
export default function AccountMenu() {
  const [user, setUser] = useState(authService.getCurrentUser)
  const [open, setOpen] = useState(false)
  const [signingOut, setSigningOut] = useState(false)
  const rootRef = useRef(null)
  const triggerRef = useRef(null)
  const itemsRef = useRef([])
  const openingIndex = useRef(0)
  const location = useLocation()
  const navigate = useNavigate()

  useEffect(() => authService.subscribe(setUser), [])
  useEffect(() => { setOpen(false) }, [location.pathname])
  useEffect(() => {
    if (!open) return
    itemsRef.current[openingIndex.current]?.focus()
    const outside = (event) => {
      if (!rootRef.current?.contains(event.target)) setOpen(false)
    }
    document.addEventListener('pointerdown', outside)
    return () => document.removeEventListener('pointerdown', outside)
  }, [open])

  const close = () => {
    setOpen(false)
    triggerRef.current?.focus()
  }
  const menuKeyDown = (event) => {
    if (event.key === 'Escape') {
      event.preventDefault()
      close()
    } else if (event.key === 'Tab') {
      setOpen(false)
    } else if (['ArrowDown', 'ArrowUp', 'Home', 'End'].includes(event.key)) {
      event.preventDefault()
      const index = itemsRef.current.indexOf(document.activeElement)
      const next = event.key === 'Home' ? 0 : event.key === 'End' ? 1 :
        (index + (event.key === 'ArrowDown' ? 1 : -1) + 2) % 2
      itemsRef.current[next]?.focus()
    }
  }
  const signOut = async () => {
    if (signingOut) return
    setSigningOut(true)
    try {
      await authService.logout()
    } finally {
      navigate('/login', { replace: true })
    }
  }

  return (
    <div className="account-menu" ref={rootRef}>
      <button type="button" className="topbar-user-profile account-menu-trigger"
        ref={triggerRef} aria-label="Account menu" aria-haspopup="menu"
        aria-expanded={open} aria-controls={open ? 'account-actions' : undefined}
        onClick={() => { openingIndex.current = 0; setOpen(!open) }}
        onKeyDown={(event) => {
          if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
            event.preventDefault()
            openingIndex.current = event.key === 'ArrowDown' ? 0 : 1
            if (open) itemsRef.current[openingIndex.current]?.focus()
            else setOpen(true)
          } else if (event.key === 'Escape') close()
        }}>
        <span className="topbar-avatar" aria-hidden="true">{initials(user?.displayName)}</span>
        <span className="topbar-user-info">
          <span className="topbar-user-name" title={user?.displayName}>{user?.displayName || 'User'}</span>
          <span className="topbar-user-role">{user?.role === 'TEACHER' ? STRINGS.auth.teacherRole : STRINGS.auth.studentRole}</span>
        </span>
      </button>
      {open && (
        <div className="account-menu-popup" role="menu" aria-label="Account actions"
          id="account-actions" onKeyDown={menuKeyDown}>
          <button type="button" className="account-menu-item" role="menuitem" tabIndex={-1}
            ref={(element) => { itemsRef.current[0] = element }} disabled={signingOut}
            onClick={() => { setOpen(false); navigate('/profile') }}>
            <AssetImage slot="nav-profile" width={18} height={18} alt="" />
            View profile
          </button>
          <button type="button" className="account-menu-item" role="menuitem" tabIndex={-1}
            ref={(element) => { itemsRef.current[1] = element }} disabled={signingOut} onClick={signOut}>
            <AssetImage slot="nav-logout" width={18} height={18} alt="" />
            {signingOut ? 'Signing out…' : STRINGS.auth.signOutBtn}
          </button>
        </div>
      )}
    </div>
  )
}
