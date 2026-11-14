import { useState, useEffect, useRef } from 'react'

/**
 * useInView — ui-spec §4.5
 * Triggers when element enters viewport.
 * Options:
 *   threshold: number (default 0.2)
 *   once: boolean (default true)
 *   rootMargin: string
 */
export function useInView({ threshold = 0.2, once = true, rootMargin = '0px' } = {}) {
  const [isInView, setIsInView] = useState(false)
  const ref = useRef(null)

  useEffect(() => {
    if (typeof window === 'undefined' || !('IntersectionObserver' in window)) {
      setIsInView(true)
      return
    }

    const node = ref.current
    if (!node) return

    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          setIsInView(true)
          if (once) {
            observer.disconnect()
          }
        } else if (!once) {
          setIsInView(false)
        }
      },
      { threshold, rootMargin }
    )

    observer.observe(node)
    return () => observer.disconnect()
  }, [threshold, once, rootMargin])

  return [ref, isInView]
}

