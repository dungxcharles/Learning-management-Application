/**
 * Score tone utility — FE-PL-07, FE-D-14, INDEX.md
 * Returns semantic color tone for numeric score based on threshold ratios:
 * - >= 8.0 / 10 (>= 0.8): success
 * - 5.0 - 7.99 / 10 (>= 0.5): warning
 * - < 5.0 / 10 (< 0.5): danger
 * - null/undefined/NaN: neutral
 */

export function getScoreTone(score, max = 10) {
  if (score === null || score === undefined || max <= 0) {
    return 'neutral'
  }
  const num = typeof score === 'number' ? score : parseFloat(score)
  if (isNaN(num)) {
    return 'neutral'
  }

  const ratio = num / max
  if (ratio >= 0.8) return 'success'
  if (ratio >= 0.5) return 'warning'
  return 'danger'
}

export function scoreToneVars(tone) {
  switch (tone) {
    case 'success':
      return { color: 'var(--color-success)' }
    case 'warning':
      return { color: 'var(--color-warning)' }
    case 'danger':
      return { color: 'var(--color-danger)' }
    case 'neutral':
    default:
      return { color: 'var(--color-text)' }
  }
}
