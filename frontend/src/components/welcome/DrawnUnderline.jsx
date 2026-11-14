import { useInView } from '../../hooks/useInView.js'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * DrawnUnderline — ui-spec §4.5, §6.1 (FE-WEL-02)
 * SVG path that animates drawing an underline once when scrolled into view (>= 40%).
 * Completely hidden before triggering.
 * If prefers-reduced-motion is enabled, renders immediately without transition.
 */
export default function DrawnUnderline({ children, className = '' }) {
  const [ref, inView] = useInView({ threshold: 0.4, once: true })
  const prefersReduced = usePrefersReducedMotion()

  const isDrawn = inView || prefersReduced

  return (
    <span
      ref={ref}
      className={`drawn-underline-wrapper ${className}`}
      style={{
        position: 'relative',
        display: 'inline-block',
        whiteSpace: 'nowrap',
      }}
    >
      <span style={{ position: 'relative', zIndex: 1 }}>{children}</span>
      <svg
        viewBox="0 0 240 18"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        aria-hidden="true"
        style={{
          position: 'absolute',
          left: 0,
          bottom: '-6px',
          width: '100%',
          height: '14px',
          overflow: 'visible',
          pointerEvents: 'none',
          zIndex: 0,
          opacity: isDrawn ? 1 : 0,
          transition: prefersReduced ? 'none' : 'opacity 0.1s ease',
        }}
      >
        <path
          d="M 2 12 Q 60 4 120 10 Q 180 16 238 8"
          stroke="var(--color-accent)"
          strokeWidth="3.5"
          strokeLinecap="round"
          style={{
            strokeDasharray: 260,
            strokeDashoffset: isDrawn ? 0 : 260,
            transition: prefersReduced
              ? 'none'
              : 'stroke-dashoffset 700ms cubic-bezier(0.16, 1, 0.3, 1)',
          }}
        />
      </svg>
    </span>
  )
}

