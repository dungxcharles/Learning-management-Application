/**
 * Formats an integer count with accurate English singular/plural noun form.
 * Example: formatCount(0, 'question') -> '0 questions', formatCount(1, 'question') -> '1 question'.
 */
export function formatCount(value, singular, plural = `${singular}s`) {
  const num = Number(value)
  const safe = Number.isFinite(num) && num >= 0 ? Math.trunc(num) : 0
  return `${safe} ${safe === 1 ? singular : plural}`
}
