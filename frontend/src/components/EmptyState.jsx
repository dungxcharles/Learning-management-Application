/**
 * Empty state — Spec §9.2 Empty State.
 * Friendly message when there is no data yet.
 */
export default function EmptyState({ message = 'Chưa có dữ liệu', icon = '📭' }) {
  return (
    <div className="empty-state" role="status">
      <span className="empty-icon" aria-hidden="true">{icon}</span>
      <p className="empty-message">{message}</p>
    </div>
  )
}
