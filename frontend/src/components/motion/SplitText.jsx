import { useState, useEffect } from 'react'
import { useInView } from '../../hooks/useInView.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * SplitText — FE-WEL-09 §5.1, FE-D-26
 * Splits text by word (nowrap) then by character (`.mo-letter`) so each character
 * flies in sequentially with 3D perspective, while keeping full sentence accessible to screen readers.
 */
export default function SplitText({
  text = '',
  as: Tag = 'span',
  trigger = 'inview',
  active = false,
  delay = 0,
  threshold = 0.3,
  className = '',
  style,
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

  let isIn = false
  if (prefersReduced) {
    isIn = true
  } else if (trigger === 'manual') {
    isIn = Boolean(active)
  } else if (trigger === 'mount') {
    isIn = mounted
  } else {
    isIn = inView
  }

  const words = String(text).split(' ')
  let charIndex = 0

  return (
    <Tag
      ref={trigger === 'inview' ? inViewRef : undefined}
      className={`mo-split-text${isIn ? ' is-in' : ''}${className ? ` ${className}` : ''}`}
      style={{ '--split-delay': `${delay}ms`, ...style }}
      {...rest}
    >
      <span className="sr-only">{text}</span>
      <span aria-hidden="true">
        {words.map((word, wIdx) => {
          const letters = Array.from(word)
          const wordNode = (
            <span key={`w-${wIdx}`} className="mo-split-word">
              {letters.map((ch, cIdx) => {
                const li = charIndex++
                return (
                  <span key={`c-${wIdx}-${cIdx}`} className="mo-letter" style={{ '--li': li }}>
                    {ch}
                  </span>
                )
              })}
            </span>
          )
          if (wIdx < words.length - 1) {
            charIndex++
            return [wordNode, ' ']
          }
          return wordNode
        })}
      </span>
    </Tag>
  )
}
