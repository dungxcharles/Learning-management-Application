import { useInView } from '../../hooks/useInView.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * DrawnBox — ui-spec §4.5, §6.1 (FE-WEL-03)
 * SVG path slightly imperfect rectangle that draws around words once when scrolled into view.
 * 800ms duration, 150ms delay.
 */
export default function DrawnBox({ children, className = '' }) {
  const [ref, inView] = useInView({ threshold: 0.4, once: true })
  const prefersReduced = usePrefersReducedMotion()

  const isDrawn = inView || prefersReduced

  return (
    <span
      ref={ref}
      className={`drawn-box-wrapper ${className}`}
      style={{
        position: 'relative',
        display: 'inline-block',
        padding: '0 6px',
        margin: '0 -4px',
        whiteSpace: 'nowrap',
      }}
    >
      <span style={{ position: 'relative', zIndex: 1 }}>{children}</span>
      <svg
        viewBox="0 0 200 60"
        preserveAspectRatio="none"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        aria-hidden="true"
        style={{
          position: 'absolute',
          inset: '-6px -8px',
          width: 'calc(100% + 16px)',
          height: 'calc(100% + 12px)',
          overflow: 'visible',
          pointerEvents: 'none',
          zIndex: 0,
          opacity: isDrawn ? 1 : 0,
          transition: prefersReduced ? 'none' : 'opacity 0.1s ease',
        }}
      >
        <path
          d="M 12 6 C 50 4, 150 4, 188 7 C 196 8, 198 16, 196 32 C 194 48, 190 54, 182 55 C 140 57, 50 56, 14 54 C 6 53, 4 44, 5 28 C 6 12, 8 7, 18 6"
          stroke="var(--color-accent)"
          strokeWidth="2.5"
          strokeLinecap="round"
          strokeLinejoin="round"
          style={{
            strokeDasharray: 520,
            strokeDashoffset: isDrawn ? 0 : 520,
            transition: prefersReduced
              ? 'none'
              : 'stroke-dashoffset 800ms cubic-bezier(0.16, 1, 0.3, 1) 150ms',
          }}
        />
      </svg>
    </span>
  )
}

