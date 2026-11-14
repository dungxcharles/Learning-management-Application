import AssetImage from '../AssetImage.jsx'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * FloatingChip — ui-spec §4.5, §6.1 (FE-WEL-01)
 * Decorative chip that floats around the Hero section.
 * Has fixed tilt and gentle vertical motion (6-9s).
 * Hidden under 1024px.
 */
export default function FloatingChip({
  slot,
  label,
  rotate = 0,
  dim = false,
  duration = 7,
  delay = 0,
  style = {},
}) {
  const prefersReduced = usePrefersReducedMotion()

  return (
    <div
      className="hero-floating-chip"
      style={{
        position: 'absolute',
        display: 'inline-flex',
        alignItems: 'center',
        gap: '8px',
        padding: '8px 14px',
        backgroundColor: 'var(--color-bg)',
        border: '1px solid var(--color-border)',
        borderRadius: 'var(--radius-full)',
        boxShadow: 'var(--shadow-md)',
        fontSize: '13px',
        fontWeight: 500,
        color: dim ? 'var(--color-text-faint)' : 'var(--color-text)',
        opacity: dim ? 0.6 : 1,
        transform: `rotate(${rotate}deg)`,
        animation: prefersReduced
          ? 'none'
          : `floatSlow ${duration}s ease-in-out ${delay}s infinite alternate`,
        userSelect: 'none',
        pointerEvents: 'none',
        zIndex: 2,
        ...style,
      }}
    >
      <AssetImage slot={slot} alt="" width={20} height={20} />
      <span>{label}</span>
    </div>
  )
}

