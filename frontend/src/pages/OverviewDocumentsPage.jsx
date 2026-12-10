import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import DocumentList from '../components/DocumentList.jsx'
import Loading from '../components/Loading.jsx'
import EmptyState from '../components/EmptyState.jsx'
import { legacyOverviewService as overviewService } from '../services/legacyOverviewService.js'
import { STRINGS } from '../constants/strings.js'

/**
 * OverviewDocumentsPage — FE-PL-09, FE-D-12
 * Global read-only documents list aggregated across all user classes with class filter dropdown.
 */
export default function OverviewDocumentsPage() {
  const [classes, setClasses] = useState([])
  const [selectedClassId, setSelectedClassId] = useState('')
  const [documents, setDocuments] = useState([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState(null)
  const [retryCounter, setRetryCounter] = useState(0)

  // Load user classes once
  useEffect(() => {
    let cancelled = false
    const loadClasses = async () => {
      try {
        const clsList = await overviewService.getUserClasses()
        if (!cancelled) {
          setClasses(clsList)
        }
      } catch (err) {
        // Handled silently or logged
      }
    }
    loadClasses()
    return () => {
      cancelled = true
    }
  }, [])

  // Load documents whenever selectedClassId or retryCounter changes
  useEffect(() => {
    let cancelled = false
    const loadDocs = async () => {
      try {
        setLoading(true)
        setLoadError(null)
        const docs = await overviewService.getAllDocuments({
          classId: selectedClassId || undefined,
        })
        if (!cancelled) {
          setDocuments(docs)
        }
      } catch (err) {
        if (!cancelled) {
          setLoadError(err.message || 'Failed to load documents.')
        }
      } finally {
        if (!cancelled) {
          setLoading(false)
        }
      }
    }
    loadDocs()
    return () => {
      cancelled = true
    }
  }, [selectedClassId, retryCounter])

  const classFilterSelect = (
    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
      <label htmlFor="overview-class-filter" className="visually-hidden">
        Filter by class
      </label>
      <select
        id="overview-class-filter"
        className="form-input"
        value={selectedClassId}
        onChange={(e) => setSelectedClassId(e.target.value)}
        style={{ minWidth: '180px', height: 'var(--control-height)' }}
      >
        <option value="">{STRINGS.overview?.documents?.allClasses || 'All classes'}</option>
        {classes.map((c) => (
          <option key={c.id} value={c.id}>
            {c.name}
          </option>
        ))}
      </select>
    </div>
  )

  return (
    <PagePanel>
      <PageHeader
        title={STRINGS.overview?.documents?.title || 'Documents'}
        subtitle="Shared documents across all your enrolled and teaching classes."
        actions={classFilterSelect}
      />

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common?.loading || 'Loading...'} />
        </div>
      ) : loadError ? (
        <div className="content-card" style={{ textAlign: 'center', padding: '40px var(--space-6)' }}>
          <p style={{ color: 'var(--color-danger)', marginBottom: 'var(--space-4)', fontSize: '14px', fontWeight: 600 }}>
            {loadError}
          </p>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => setRetryCounter((c) => c + 1)}
          >
            Retry
          </button>
        </div>
      ) : documents.length === 0 ? (
        <EmptyState
          variant="hero"
          message={STRINGS.overview?.documents?.noDocuments || 'No documents shared across your classes yet.'}
          slot="empty-documents"
          action={
            <Link to="/classes" className="btn btn-secondary">
              Go to Classes
            </Link>
          }
        />
      ) : (
        <DocumentList
          documents={documents}
          showClass={true}
          canManage={false}
        />
      )}
    </PagePanel>
  )
}
