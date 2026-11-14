import { Link } from 'react-router-dom'
import AssetImage from '../components/AssetImage.jsx'
import { STRINGS } from '../constants/strings.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * 403 Forbidden page — ui-spec §5, §6.3, §6.4
 */
export default function ForbiddenPage() {
  useDocumentTitle('403 Forbidden')

  return (
    <div
      className="system-page"
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        minHeight: '70vh',
        textAlign: 'center',
        padding: 'var(--space-6)',
      }}
    >
      <div style={{ marginBottom: 'var(--space-6)' }}>
        <AssetImage slot="system-403" alt="" width={240} height={180} />
      </div>
      <h1 style={{ fontSize: '24px', margin: '0 0 var(--space-2)' }}>
        {STRINGS.system.page403.title}
      </h1>
      <p style={{ color: 'var(--color-text-muted)', fontSize: '15px', margin: '0 0 var(--space-6)' }}>
        {STRINGS.system.page403.message}
      </p>
      <Link to="/classes" className="btn btn-primary">
        {STRINGS.system.page403.action}
      </Link>
    </div>
  )
}

