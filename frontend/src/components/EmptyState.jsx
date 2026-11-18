import AssetImage from './AssetImage.jsx'
import { STRINGS } from '../constants/strings.js'

/**
 * Empty state — Spec §9.2, ui-spec §4.3, §6.3, FE-PL-14, FE-D-20
 * Displays an asset image slot (no emoji/icons) and a friendly message.
 * Supports variant="default" (in-tab/compact) and variant="hero" (240x240 centered for no classes).
 */
export default function EmptyState({
  message = STRINGS.common.noData,
  slot = 'empty-classes',
  action = null,
  variant = 'default',
}) {
  const isHero = variant === 'hero'
  const imageSize = isHero ? 240 : 160

  return (
    <div className={`empty-state ${isHero ? 'empty-state--hero' : ''}`} role="status">
      <div className="empty-icon-wrap">
        <AssetImage slot={slot} alt="" width={imageSize} height={imageSize} />
      </div>
      <p className="empty-message">
        {message}
      </p>
      {action && <div className="empty-action">{action}</div>}
    </div>
  )
}
