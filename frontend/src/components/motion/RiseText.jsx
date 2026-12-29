/**
 * RiseText Component — ui-spec §4.5, FE-MO-01, FE-MO-02 §3
 * Splits text string into words, wrapping each in .mo-word with .mo-word-inner
 * for a staggered mask-rise animation.
 *
 * Props:
 *   text: string — text to split and animate
 *   start: number — starting stagger index (--i), default 0
 *   accent: boolean — whether to style words with var(--color-accent), default false
 */
export default function RiseText({ text = '', start = 0, accent = false }) {
  if (!text) return null
  const words = text.trim().split(/\s+/)

  return (
    <>
      {words.map((word, idx) => (
        <span key={idx} className="mo-word" aria-hidden="true">
          <span
            className="mo-word-inner"
            style={{
              '--i': start + idx,
              ...(accent ? { color: 'var(--color-accent)' } : {}),
            }}
          >
            {word}
          </span>
          {'\u00A0'}
        </span>
      ))}
    </>
  )
}
