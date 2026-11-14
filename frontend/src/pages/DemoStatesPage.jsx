import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { mockDb } from '../mock/db.js'
import { authService } from '../services/authService.js'
import { useToast } from '../context/ToastContext.jsx'
import { STRINGS } from '../constants/strings.js'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/**
 * Demo States page — ui-spec §5, §6.3, FE-SYS-01
 * Simulates errors and resets demo data.
 */
export default function DemoStatesPage() {
  useDocumentTitle('Demo States')
  const navigate = useNavigate()
  const { showToast } = useToast()
  const [networkError, setNetworkError] = useState(false)

  const handleSimulate401 = () => {
    authService.logout()
    showToast({ type: 'error', message: '401 Unauthorized: Session expired.' })
    navigate('/login')
  }

  const handleSimulate403 = () => {
    navigate('/403')
  }

  const handleSimulate409 = () => {
    showToast({
      type: 'error',
      message: '409 Conflict: The resource was modified by another user. Reloading data...',
    })
  }

  const handleSimulateNetwork = () => {
    setNetworkError(true)
    showToast({ type: 'error', message: 'Network Error: Failed to reach server.' })
  }

  const handleResetData = () => {
    mockDb.reset()
    showToast({ type: 'success', message: STRINGS.system.demoStates.resetSuccess })
  }

  return (
    <div className="content-card" style={{ maxWidth: '640px', margin: '40px auto' }}>
      <h2 style={{ fontSize: '20px', margin: '0 0 var(--space-2)' }}>
        {STRINGS.system.demoStates.title}
      </h2>
      <p style={{ color: 'var(--color-text-muted)', fontSize: '14px', margin: '0 0 var(--space-6)' }}>
        {STRINGS.system.demoStates.description}
      </p>

      {networkError && (
        <div
          style={{
            padding: 'var(--space-3) var(--space-4)',
            backgroundColor: 'var(--color-danger-bg)',
            border: '1px solid var(--color-danger-border)',
            borderRadius: 'var(--radius-sm)',
            color: 'var(--color-danger)',
            fontSize: '13px',
            marginBottom: 'var(--space-4)',
          }}
        >
          Simulated network failure is active.
        </div>
      )}

      <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
        <button type="button" className="btn btn-secondary" onClick={handleSimulate401}>
          {STRINGS.system.demoStates.sim401}
        </button>

        <button type="button" className="btn btn-secondary" onClick={handleSimulate403}>
          {STRINGS.system.demoStates.sim403}
        </button>

        <button type="button" className="btn btn-secondary" onClick={handleSimulate409}>
          {STRINGS.system.demoStates.sim409}
        </button>

        <button type="button" className="btn btn-secondary" onClick={handleSimulateNetwork}>
          {STRINGS.system.demoStates.simNetwork}
        </button>

        <hr style={{ border: 'none', borderTop: '1px solid var(--color-border)', margin: 'var(--space-4) 0' }} />

        <button type="button" className="btn btn-primary" onClick={handleResetData}>
          {STRINGS.system.demoStates.resetData}
        </button>
      </div>
    </div>
  )
}

