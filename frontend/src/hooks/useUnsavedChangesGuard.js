import { useContext, useEffect, useRef, useState } from 'react'
import { UNSAFE_NavigationContext as NavigationContext } from 'react-router-dom'
import { authService } from '../services/authService.js'

/**
 * Asks before unsaved input is lost (SUP-19).
 *
 * The app uses <BrowserRouter>, where React Router's own useBlocker is not available, so links and navigate() are
 * held at the shared navigator while `dirty` is true. Reload and tab close use the browser's own dialog. The
 * browser Back button cannot be held this way.
 */
export function useUnsavedChangesGuard(dirty) {
  const { navigator } = useContext(NavigationContext)
  const [pendingLeave, setPendingLeave] = useState(null)
  const confirmed = useRef(false)

  useEffect(() => {
    if (!dirty) return undefined
    // After logout or an expired session there is nothing left to save.
    const mustAsk = () => !confirmed.current && Boolean(authService.getCurrentUser())
    const originalPush = navigator.push
    const push = (...args) => originalPush.apply(navigator, args)
    navigator.push = (...args) => {
      if (mustAsk()) setPendingLeave(() => () => push(...args))
      else push(...args)
    }
    const onBeforeUnload = (event) => {
      if (!mustAsk()) return
      event.preventDefault()
      event.returnValue = ''
    }
    window.addEventListener('beforeunload', onBeforeUnload)
    return () => {
      navigator.push = originalPush
      window.removeEventListener('beforeunload', onBeforeUnload)
    }
  }, [dirty, navigator])

  return {
    asking: pendingLeave !== null,
    requestLeave: (leave) => {
      if (dirty) setPendingLeave(() => leave)
      else leave()
    },
    stay: () => setPendingLeave(null),
    discard: () => {
      setPendingLeave(null)
      confirmed.current = true
      try {
        pendingLeave?.()
      } finally {
        confirmed.current = false
      }
    },
  }
}
