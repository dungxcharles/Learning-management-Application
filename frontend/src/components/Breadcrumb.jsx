import { Link } from 'react-router-dom'

/**
 * Breadcrumb — RMK-03.01 (UI-09 / AC-RMK-05)
 * Semantic breadcrumb navigation (<nav aria-label="Breadcrumb"> / <ol> / <li>)
 * using CSS tokens only (no external icon library).
 */
export default function Breadcrumb({ items = [], className = '' }) {
  if (!Array.isArray(items) || items.length === 0) return null

  return (
    <nav aria-label="Breadcrumb" className={`breadcrumb-nav ${className}`.trim()}>
      <ol className="breadcrumb-list">
        {items.map((item, idx) => {
          const isCurrent = idx === items.length - 1 || !item.to
          const tooltip = item.title || item.label
          return (
            <li key={`${idx}-${item.label}`} className="breadcrumb-item">
              {idx > 0 && (
                <span className="breadcrumb-sep" aria-hidden="true">
                  /
                </span>
              )}
              {isCurrent ? (
                <span className="breadcrumb-current" aria-current="page" title={tooltip}>
                  {item.label}
                </span>
              ) : (
                <Link to={item.to} className="breadcrumb-link" title={tooltip}>
                  {item.label}
                </Link>
              )}
            </li>
          )
        })}
      </ol>
    </nav>
  )
}
