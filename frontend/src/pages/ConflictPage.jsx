import { Link } from 'react-router-dom'
import AssetImage from '../components/AssetImage.jsx'
import { STRINGS } from '../constants/strings.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * 409 Conflict page — ui-spec §5, §6.3, §6.4
 */
export default function ConflictPage() {
  useDocumentTitle('409 Conflict')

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
        <AssetImage slot="system-409" alt="409 Conflict" width={240} height={180} />
      </div>
      <h1 style={{ fontSize: '24px', margin: '0 0 var(--space-2)' }}>
        {STRINGS.system.page409.title}
      </h1>
      <p
        style={{
          color: 'var(--color-text-muted)',
          fontSize: '15px',
          maxWidth: '480px',
          lineHeight: 1.5,
          margin: '0 0 var(--space-6)',
        }}
      >
        {STRINGS.system.page409.message}
      </p>
      <div style={{ display: 'flex', gap: 'var(--space-3)' }}>
        <Link to="/classes" className="btn btn-primary">
          {STRINGS.system.page409.action}
        </Link>
        {import.meta.env.DEV && (
          <Link to="/demo-states" className="btn btn-secondary">
            Back to Demo States
          </Link>
        )}
      </div>
    </div>
  )
}
