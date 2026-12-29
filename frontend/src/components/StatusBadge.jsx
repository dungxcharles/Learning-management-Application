/**
 * StatusBadge — ui-spec §6.4, §6.7, FE-VIS-01.04
 * Accessible status pill rendered with both text and semantic token color.
 */
export default function StatusBadge({ status, className = '' }) {
  if (!status) return null

  const s = String(status).trim()
  let variant = 'neutral'

  const lower = s.toLowerCase()
  if (['published', 'graded', 'completed', 'correct'].includes(lower)) {
    variant = 'success'
  } else if (['not started', 'not submitted', 'to complete', 'waiting for submission'].includes(lower)) {
    variant = 'warning'
  } else if (['expired', 'missing', 'not completed', 'incorrect'].includes(lower)) {
    variant = 'danger'
  } else if (['submitted', 'in progress'].includes(lower)) {
    variant = 'info'
  } else if (['draft'].includes(lower)) {
    variant = 'neutral'
  }

  return (
    <span className={`status-badge status-badge-${variant} ${className}`}>
      {s}
    </span>
  )
}

