import { useState, useEffect, useRef } from 'react'
import { useInView } from '../../hooks/useInView.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * Typewriter — FE-WEL-09 §5.2, FE-D-26
 * Cycles through `words`: types character by character (each flying in), holds, deletes, repeats.
 * Runs only while in viewport and tab is visible. Uses CSS caret (no pipe glyph, FE-D-05).
 */
export default function Typewriter({
  words = [],
  typeMs = 70,
  deleteMs = 35,
  holdMs = 1800,
  className = '',
  style,
}) {
  const prefersReduced = usePrefersReducedMotion()
  const [inViewRef, isInView] = useInView({ threshold: 0.1, once: false })
  const [wordIndex, setWordIndex] = useState(0)
  const [charCount, setCharCount] = useState(prefersReduced ? (words[0]?.length || 0) : 0)
  const [phase, setPhase] = useState('typing') // 'typing' | 'holding' | 'deleting'
  const [tabVisible, setTabVisible] = useState(() =>
    typeof document !== 'undefined' ? !document.hidden : true
  )

  const wordsKey = words.join('\u0000')
  const wordsRef = useRef(words)
  wordsRef.current = words

  useEffect(() => {
    const onVis = () => setTabVisible(!document.hidden)
    document.addEventListener('visibilitychange', onVis)
    return () => document.removeEventListener('visibilitychange', onVis)
  }, [])

  useEffect(() => {
    if (prefersReduced) {
      setWordIndex(0)
      setCharCount(wordsRef.current[0]?.length || 0)
      return
    }
    if (!isInView || !tabVisible || wordsRef.current.length === 0) return

    const currentWord = wordsRef.current[wordIndex % wordsRef.current.length] || ''
    let timerId = null

    if (phase === 'typing') {
      if (charCount < currentWord.length) {
        timerId = window.setTimeout(() => setCharCount((c) => c + 1), typeMs)
      } else {
        setPhase('holding')
      }
    } else if (phase === 'holding') {
      timerId = window.setTimeout(() => setPhase('deleting'), holdMs)
    } else if (phase === 'deleting') {
      if (charCount > 0) {
        timerId = window.setTimeout(() => setCharCount((c) => c - 1), deleteMs)
      } else {
        setWordIndex((w) => (w + 1) % wordsRef.current.length)
        setPhase('typing')
      }
    }

    return () => {
      if (timerId !== null) window.clearTimeout(timerId)
    }
  }, [prefersReduced, isInView, tabVisible, wordIndex, charCount, phase, typeMs, deleteMs, holdMs, wordsKey])

  if (!words.length) return null

  const activeWord = prefersReduced ? words[0] : (words[wordIndex % words.length] || '')
  const visibleChars = prefersReduced ? Array.from(activeWord) : Array.from(activeWord).slice(0, charCount)

  return (
    <span
      ref={inViewRef}
      className={`mo-typewriter${className ? ` ${className}` : ''}`}
      style={style}
    >
      <span className="sr-only">{words.join(', ')}</span>
      <span aria-hidden="true">
        {visibleChars.map((ch, idx) => (
          <span key={`${wordIndex}-${idx}`} className="mo-type-letter">
            {ch === ' ' ? '\u00A0' : ch}
          </span>
        ))}
        {!prefersReduced && <span className="mo-caret" />}
      </span>
    </span>
  )
}
