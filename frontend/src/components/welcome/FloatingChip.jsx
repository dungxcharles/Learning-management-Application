import AssetImage from '../AssetImage.jsx'
import { usePrefersReducedMotion } from '../../hooks/usePrefersReducedMotion.js'

/**
 * Chip color themes (FE-WEL-08 §8)
 * Classes: orange, Documents: blue, Quizzes: violet,
 * Assignments: green, Grading: pink, Progress: yellow/amber.
 * Dark label hues guarantee contrast >= 4.5:1 on white chip surface.
 */
const CHIP_THEMES = {
  classes: {
    iconBg: 'var(--color-accent-tint)',
    labelColor: 'var(--color-chip-classes-text)',
  },
  documents: {
    iconBg: 'var(--color-info-bg)',
    labelColor: 'var(--color-chip-documents-text)',
  },
  quizzes: {
    iconBg: 'var(--color-violet-bg)',
    labelColor: 'var(--color-chip-quizzes-text)',
  },
  assignments: {
    iconBg: 'var(--color-success-bg)',
    labelColor: 'var(--color-chip-assignments-text)',
  },
  grading: {
    iconBg: 'var(--color-pink-bg)',
    labelColor: 'var(--color-chip-grading-text)',
  },
  progress: {
    iconBg: 'var(--color-warning-bg)',
    labelColor: 'var(--color-chip-progress-text)',
  },
}

/**
 * FloatingChip — ui-spec §4.5, §6.1 (FE-WEL-01, FE-WEL-08 §3, §8)
 * Decorative chip that floats around the Hero section with tilt and soft blur.
 * Features tinted icon box and hue-specific label.
 */
export default function FloatingChip({
  id,
  slot,
  label,
  rotate = 0,
  duration = 7,
  delay = 0,
  introDelayMs = 600,
  style = {},
}) {
  const prefersReduced = usePrefersReducedMotion()
  const key = id || slot?.replace(/^hero-chip-/, '') || 'classes'
  const theme = CHIP_THEMES[key] || CHIP_THEMES.classes

  return (
    <div
      className="hero-floating-chip"
      style={{
        '--chip-rot': `${rotate}deg`,
        position: 'absolute',
        display: 'inline-flex',
        alignItems: 'center',
        gap: '10px',
        padding: '6px 14px 6px 8px',
        backgroundColor: 'var(--color-bg)',
        border: '1px solid var(--color-border)',
        borderRadius: 'var(--radius-full)',
        boxShadow: 'var(--shadow-md)',
        fontSize: '13px',
        opacity: 'var(--chip-opacity, 0.75)',
        filter: 'blur(var(--chip-blur, 1px))',
        transform: 'rotate(var(--chip-rot))',
        animation: prefersReduced
          ? 'none'
          : `chipIntro 620ms var(--ease-spring) ${introDelayMs}ms both, floatSlow ${duration}s ease-in-out ${introDelayMs / 1000 + 0.62 + delay}s infinite alternate`,
        userSelect: 'none',
        pointerEvents: 'none',
        zIndex: 2,
        ...style,
      }}
    >
      <span
        style={{
          width: '28px',
          height: '28px',
          borderRadius: 'var(--radius-sm)',
          backgroundColor: theme.iconBg,
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
          flexShrink: 0,
        }}
      >
        <AssetImage slot={slot} alt="" width={18} height={18} />
      </span>
      <span style={{ color: theme.labelColor, fontWeight: 600 }}>{label}</span>
    </div>
  )
}

