import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import AssetImage from '../components/AssetImage.jsx'
import { STRINGS } from '../constants/strings.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import { useToast } from '../context/ToastContext.jsx'

/**
 * Network Error page — ui-spec §5, §6.3, §6.4
 */
export default function NetworkErrorPage() {
  useDocumentTitle('Network Error')
  const navigate = useNavigate()
  const { showToast } = useToast()
  const [retrying, setRetrying] = useState(false)

  const handleRetry = () => {
    setRetrying(true)
    setTimeout(() => {
      setRetrying(false)
      showToast({ type: 'info', message: 'Reconnecting to LearnClass...' })
      if (window.history.length > 1) {
        navigate(-1)
      } else {
        navigate('/classes')
      }
    }, 400)
  }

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
        <AssetImage slot="system-network" alt="Network Error" width={240} height={180} />
      </div>
      <h1 style={{ fontSize: '24px', margin: '0 0 var(--space-2)' }}>
        {STRINGS.system.pageNetwork.title}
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
        {STRINGS.system.pageNetwork.message}
      </p>
      <div style={{ display: 'flex', gap: 'var(--space-3)' }}>
        <button
          type="button"
          className="btn btn-primary"
          onClick={handleRetry}
          disabled={retrying}
        >
          {retrying ? 'Connecting...' : STRINGS.system.pageNetwork.action}
        </button>
        {import.meta.env.DEV ? (
          <Link to="/demo-states" className="btn btn-secondary">
            Back to Demo States
          </Link>
        ) : (
          <Link to="/classes" className="btn btn-secondary">
            Go to Classes
          </Link>
        )}
      </div>
    </div>
  )
}
