import AssetImage from './AssetImage.jsx'
import { STRINGS } from '../constants/strings.js'

/**
 * Empty state — Spec §9.2, ui-spec §4.3, §6.3
 * Displays an asset image slot (no emoji/icons) and a friendly message.
 */
export default function EmptyState({
  message = STRINGS.common.noData,
  slot = 'empty-classes',
  action = null,
}) {
  return (
    <div className="empty-state" role="status">
      <div className="empty-icon-wrap" style={{ marginBottom: 'var(--space-4)' }}>
        <AssetImage slot={slot} alt="" width={160} height={160} />
      </div>
      <p className="empty-message" style={{ color: 'var(--color-text-muted)', fontSize: '15px', margin: '0 0 var(--space-4)' }}>
        {message}
      </p>
      {action && <div className="empty-action">{action}</div>}
    </div>
  )
}
