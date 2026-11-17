import { useNavigate } from 'react-router-dom'
import AssetImage from './AssetImage.jsx'

/**
 * PageHeader — ui-spec §6.7, FE-VIS-01.04
 * Standard header for app pages with optional back button, title, subtitle, and right-hand action controls.
 */
export default function PageHeader({
  title,
  subtitle,
  onBack,
  backTo,
  actions,
  className = '',
}) {
  const navigate = useNavigate()

  const handleBack = () => {
    if (onBack) {
      onBack()
    } else if (backTo) {
      navigate(backTo)
    } else {
      navigate(-1)
    }
  }

  const showBack = Boolean(onBack || backTo)

  return (
    <div className={`page-header-container ${className}`}>
      <div className="page-header-left">
        {showBack && (
          <button
            type="button"
            className="page-header-back-btn"
            onClick={handleBack}
            aria-label="Go back"
            title="Go back"
          >
            <AssetImage slot="ui-back" width={18} height={18} alt="" />
          </button>
        )}
        <div>
          <h1 className="page-header-title">{title}</h1>
          {subtitle && <div className="page-header-subtitle">{subtitle}</div>}
        </div>
      </div>

      {actions && <div className="page-header-actions">{actions}</div>}
    </div>
  )
}

