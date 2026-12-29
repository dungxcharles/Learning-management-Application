/**
 * Spec §5.1: the one score format of the whole app. 8.00 → "8", 7.50 → "7.5", 6.67 → "6.67", 0 → "0", no score → "—".
 * Display only: never send the result to the API.
 */
export function formatScore(value) {
  if (value === null || value === undefined || value === '') return '—'
  const numeric = Number(value)
  if (!Number.isFinite(numeric)) return '—'
  const rounded = Number(numeric.toFixed(2))
  return Object.is(rounded, -0) ? '0' : String(rounded)
}
