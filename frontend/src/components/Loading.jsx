import { STRINGS } from '../constants/strings.js'

/**
 * Loading spinner — Spec §9.2, ui-spec §4.3
 * Pure CSS spinner with English label.
 */
export default function Loading({ size = 18, label = STRINGS.common.processing }) {
  return (
    <span className="loading" role="status" aria-live="polite">
      <span
        className="pure-spinner"
        style={{
          width: `${size}px`,
          height: `${size}px`,
          borderRadius: '50%',
          border: '2px solid currentColor',
          borderRightColor: 'transparent',
          display: 'inline-block',
          animation: 'spin 0.75s linear infinite',
          boxSizing: 'border-box',
        }}
        aria-hidden="true"
      />
      {label && <span className="loading-label">{label}</span>}
    </span>
  )
}
