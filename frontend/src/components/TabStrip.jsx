import AssetImage from './AssetImage.jsx'

/**
 * TabStrip — ui-spec §6.7, FE-VIS-01.04
 * Accessible horizontal tab navigation with accent underline indicator.
 */
export default function TabStrip({
  tabs = [],
  activeTab,
  onChange,
  className = '',
}) {
  return (
    <nav className={`tab-strip-container ${className}`} role="tablist">
      {tabs.map((tab) => {
        const isActive = tab.id === activeTab
        return (
          <button
            key={tab.id}
            type="button"
            role="tab"
            aria-selected={isActive}
            className={`tab-strip-item ${isActive ? 'active' : ''}`}
            onClick={() => onChange?.(tab.id)}
          >
            {tab.iconSlot && (
              <AssetImage slot={tab.iconSlot} width={16} height={16} alt="" />
            )}
            <span>{tab.label}</span>
            {tab.count !== undefined && (
              <span className="tab-strip-count">({tab.count})</span>
            )}
          </button>
        )
      })}
    </nav>
  )
}

