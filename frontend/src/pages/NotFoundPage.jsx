import { Link } from 'react-router-dom'
import AssetImage from '../components/AssetImage.jsx'
import { STRINGS } from '../constants/strings.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * 404 Not Found page — ui-spec §5, §6.3, §6.4
 */
export default function NotFoundPage() {
  useDocumentTitle('404 Not Found')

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
        <AssetImage slot="system-404" alt="" width={240} height={180} />
      </div>
      <h1 style={{ fontSize: '24px', margin: '0 0 var(--space-2)' }}>
        {STRINGS.system.page404.title}
      </h1>
      <p style={{ color: 'var(--color-text-muted)', fontSize: '15px', margin: '0 0 var(--space-6)' }}>
        {STRINGS.system.page404.message}
      </p>
      <Link to="/classes" className="btn btn-primary">
        {STRINGS.system.page404.action}
      </Link>
    </div>
  )
}

