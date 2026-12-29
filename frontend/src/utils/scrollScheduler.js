/**
 * Shared scroll & resize rAF scheduler — FE-WEL-09 §3, FE-D-26
 * Maintains at most ONE passive scroll listener and ONE passive resize listener on window
 * across the entire page, batching all active subscribers into a single requestAnimationFrame.
 */

const subscribers = new Set()
let listening = false
let rafId = null

function flush() {
  rafId = null
  for (const fn of subscribers) {
    try {
      fn()
    } catch {
      // Isolate subscriber errors so others keep running
    }
  }
}

function scheduleFlush() {
  if (rafId !== null || subscribers.size === 0) return
  rafId = window.requestAnimationFrame(flush)
}

function attach() {
  if (listening || typeof window === 'undefined') return
  window.addEventListener('scroll', scheduleFlush, { passive: true })
  window.addEventListener('resize', scheduleFlush, { passive: true })
  listening = true
}

function detach() {
  if (!listening || typeof window === 'undefined') return
  window.removeEventListener('scroll', scheduleFlush)
  window.removeEventListener('resize', scheduleFlush)
  listening = false
  if (rafId !== null) {
    window.cancelAnimationFrame(rafId)
    rafId = null
  }
}

/**
 * Subscribe a callback to run on the next animation frame whenever the window scrolls or resizes.
 * @param {() => void} callback
 * @returns {() => void} unsubscribe
 */
export function subscribeScroll(callback) {
  subscribers.add(callback)
  if (subscribers.size === 1) {
    attach()
  }
  return () => {
    subscribers.delete(callback)
    if (subscribers.size === 0) {
      detach()
    }
  }
}
