import { useContext, useEffect, useRef, useState } from 'react'
import { UNSAFE_NavigationContext as NavigationContext } from 'react-router-dom'
import { authService } from '../services/authService.js'
import { registerUnsavedLeaveGuard } from './unsavedChangesRegistry.js'

/**
 * Asks before unsaved input is lost (SUP-19 / QA-11).
 *
 * The app uses <BrowserRouter>, where React Router's own useBlocker is not available, so links,
 * navigate() (push and replace), and Sign out / Switch account actions are held while `dirty` is true.
 * Reload and tab close use the browser's own dialog. The browser Back button cannot be held this way.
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
    const originalReplace = navigator.replace
    const push = (...args) => originalPush.apply(navigator, args)
    const replace = (...args) => originalReplace.apply(navigator, args)
    navigator.push = (...args) => {
      if (mustAsk()) setPendingLeave(() => () => push(...args))
      else push(...args)
    }
    navigator.replace = (...args) => {
      if (mustAsk()) setPendingLeave(() => () => replace(...args))
      else replace(...args)
    }
    const unregister = registerUnsavedLeaveGuard((leave) => {
      if (mustAsk()) setPendingLeave(() => leave)
      else leave()
    })
    const onBeforeUnload = (event) => {
      if (!mustAsk()) return
      event.preventDefault()
      event.returnValue = ''
    }
    window.addEventListener('beforeunload', onBeforeUnload)
    return () => {
      navigator.push = originalPush
      navigator.replace = originalReplace
      unregister()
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
      const next = pendingLeave
      setPendingLeave(null)
      confirmed.current = true
      try {
        next?.()
      } finally {
        confirmed.current = false
      }
    },
  }
}
