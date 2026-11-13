/**
 * Loading spinner — Spec §9.2 Loading State.
 * Disables submit buttons and shows spinner while submitting/uploading.
 */
export default function Loading({ size = 20, label = 'Đang xử lý...' }) {
  return (
    <span className="loading" role="status" aria-live="polite">
      <svg
        className="spinner"
        width={size}
        height={size}
        viewBox="0 0 24 24"
        fill="none"
        aria-hidden="true"
      >
        <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" opacity="0.25" />
        <path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" strokeWidth="4" strokeLinecap="round" />
      </svg>
      {label && <span className="loading-label">{label}</span>}
    </span>
  )
}
