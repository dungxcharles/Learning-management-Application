import { useState, useEffect } from 'react'
import { useInView } from '../../hooks/useInView.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * StagedReveal — FE-WEL-09 §2, FE-D-26
 * Container that adds `.is-in` once triggered (on mount or when scrolled into view),
 * activating child `.mo-intro` / `.mo-intro-cta` elements in staggered Raycast-style sequence.
 */
export default function StagedReveal({
  as: Tag = 'div',
  trigger = 'inview',
  threshold = 0.3,
  className = '',
  style,
  children,
  ...rest
}) {
  const prefersReduced = usePrefersReducedMotion()
  const [inViewRef, inView] = useInView({ threshold, once: true })
  const [mounted, setMounted] = useState(trigger === 'mount' && prefersReduced)

  useEffect(() => {
    if (trigger !== 'mount') return
    if (prefersReduced) {
      setMounted(true)
      return
    }
    const raf = window.requestAnimationFrame(() => setMounted(true))
    return () => window.cancelAnimationFrame(raf)
  }, [trigger, prefersReduced])

  const isIn = prefersReduced || (trigger === 'mount' ? mounted : inView)

  return (
    <Tag
      ref={trigger === 'inview' ? inViewRef : undefined}
      className={`mo-staged${isIn ? ' is-in' : ''}${className ? ` ${className}` : ''}`}
      style={style}
      {...rest}
    >
      {children}
    </Tag>
  )
}
