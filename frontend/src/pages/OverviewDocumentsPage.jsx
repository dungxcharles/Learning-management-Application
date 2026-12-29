import { useState, useEffect, useRef } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import Loading from '../components/Loading.jsx'
import EmptyState from '../components/EmptyState.jsx'
import AssetImage from '../components/AssetImage.jsx'
import DocumentPreviewModal from '../components/DocumentPreviewModal.jsx'
import { getFileSlot } from '../components/FileChip.jsx'
import { authService } from '../services/authService.js'
import { overviewService } from '../services/overviewService.js'
import { documentService } from '../services/documentService.js'
import {
  mergeDocumentBatches,
  filterDocumentBatches,
  formatDocumentSize,
} from '../services/overviewDocumentsData.js'
import { formatDateTimeGmt7 } from '../utils/dateTime.js'
import { useToast } from '../context/ToastContext.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'
import { STRINGS } from '../constants/strings.js'
import '../styles/globalResources.css'

/**
 * OverviewDocumentsPage — PB-01.02 (B07)
 * Global documents list aggregated from authorized class APIs with class filter,
 * bounded concurrency fan-out (<= 4), JWT download, deep-link into class, and Retry.
 */
export default function OverviewDocumentsPage() {
  useDocumentTitle(STRINGS.overview?.documents?.title || 'Documents')
  const { showToast } = useToast()
  const [params, setParams] = useSearchParams()
  const selected = params.get('classId') || ''

  const [user, setUser] = useState(authService.getCurrentUser)
  const scope = `${user?.id}:${user?.role}:${localStorage.getItem('jwt') || ''}`
  const scopeNow = () => {
    const current = authService.getCurrentUser()
    return `${current?.id}:${current?.role}:${localStorage.getItem('jwt') || ''}`
  }

  const [classesState, setClassesState] = useState(null)
  const [result, setResult] = useState(null)
  const [retry, setRetry] = useState(0)
  const [classRetry, setClassRetry] = useState(0)
  const [accessNotice, setAccessNotice] = useState(null)
  const [downloadingId, setDownloadingId] = useState(null)
  const [previewDoc, setPreviewDoc] = useState(null)

  const deniedClasses = useRef(null)
  const generation = useRef(0)
  const previous = useRef(null)
  const key = `${scope}:documents:${selected}`

  useEffect(() => authService.subscribe(setUser), [])

  useEffect(() => {
    const controller = new AbortController()
    setClassesState(null)
    setResult(null)
    setPreviewDoc(null)
    previous.current = null
    const denied = deniedClasses.current?.scope === scope ? deniedClasses.current.ids : []
    setAccessNotice((notice) => (notice?.scope === scope ? notice : null))

    overviewService.getUserClasses({ signal: controller.signal }).then((classes) => {
      if (!controller.signal.aborted && scopeNow() === scope) {
        const list = Array.isArray(classes) ? classes.filter((cls) => !denied.includes(cls.id)) : []
        setClassesState({ scope, classes: list })
        deniedClasses.current = null
      }
    }).catch((error) => {
      if (!controller.signal.aborted && scopeNow() === scope) {
        setClassesState({ scope, error })
      }
    })

    return () => controller.abort()
  }, [scope, classRetry])

  useEffect(() => {
    if (classesState?.scope !== scope || !classesState.classes) return
    const controller = new AbortController()
    const version = ++generation.current
    const targetClasses = selected
      ? classesState.classes.filter((cls) => String(cls.id) === selected)
      : classesState.classes

    if (selected && targetClasses.length === 0) {
      setResult({ key, error: 'This class is no longer available.', batches: [] })
      return () => controller.abort()
    }

    const old = previous.current?.key === key ? previous.current.batches : []
    const failedIds = old.filter((batch) => batch.error).map((batch) => batch.classId)
    const needed = failedIds.length
      ? targetClasses.filter((cls) => failedIds.includes(cls.id))
      : targetClasses

    setResult(null)
    overviewService.getDocuments(needed, controller.signal).then((batches) => {
      if (controller.signal.aborted || version !== generation.current || scopeNow() !== scope) return
      const forbidden = batches.filter((batch) => batch.error?.status === 403).map((batch) => batch.classId)
      if (forbidden.length) {
        deniedClasses.current = { scope, ids: forbidden }
        previous.current = null
        setResult(null)
        setClassesState(null)
        setAccessNotice({ scope, message: 'Your class access has changed.' })
        if (forbidden.some((id) => String(id) === selected)) setParams({}, { replace: true })
        setClassRetry((n) => n + 1)
        return
      }
      const merged = mergeDocumentBatches(old, batches, needed)
      previous.current = { key, batches: merged }
      setResult({ key, batches: merged })
    }).catch(() => {
      if (!controller.signal.aborted && version === generation.current && scopeNow() === scope) {
        setResult({ key, error: 'Unable to load documents.', batches: [] })
      }
    })

    return () => controller.abort()
  }, [classesState, scope, selected, retry, key, setParams])

  const handleDownload = async (doc) => {
    if (downloadingId === doc.id) return
    setDownloadingId(doc.id)
    try {
      await documentService.downloadDocument(doc)
    } catch {
      showToast({ type: 'error', message: STRINGS.documents.errors.downloadFailed })
    } finally {
      setDownloadingId(null)
    }
  }

  const current = result?.key === key ? result : null
  const classes = classesState?.scope === scope ? classesState.classes || [] : []
  const classError = classesState?.scope === scope ? classesState.error : null
  const { items: documents, failures } = filterDocumentBatches(current?.batches || [], selected)
  const loading = !classError && !current
  const hasError = Boolean(classError || current?.error || failures.length > 0)

  const classFilterSelect = (
    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)' }}>
      <label htmlFor="overview-class-filter" className="visually-hidden">
        Filter by class
      </label>
      <select
        id="overview-class-filter"
        className="form-input"
        value={selected}
        disabled={!classesState?.classes}
        onChange={(event) => setParams(event.target.value ? { classId: event.target.value } : {})}
        style={{ minWidth: '180px', height: 'var(--control-height)' }}
      >
        <option value="">{STRINGS.overview?.documents?.allClasses || 'All classes'}</option>
        {classes.map((cls) => (
          <option key={cls.id} value={cls.id}>
            {cls.name}
          </option>
        ))}
      </select>
    </div>
  )

  return (
    <PagePanel>
      <PageHeader
        title={STRINGS.overview?.documents?.title || 'Documents'}
        subtitle="Shared documents across your classes."
        actions={classFilterSelect}
      />

      {accessNotice?.scope === scope && <p role="status">{accessNotice.message}</p>}

      {loading && (
        <div role="status" style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common?.loading || 'Loading...'} />
        </div>
      )}

      {hasError && (
        <div role="alert" className="global-message">
          <p>
            {documents.length > 0
              ? 'Partial results. Some classes could not be loaded.'
              : current?.error || 'Unable to load documents.'}
          </p>
          {failures.length > 0 && (
            <ul aria-label="Classes that could not be loaded">
              {failures.map((batch) => (
                <li key={batch.classId}>{batch.className}</li>
              ))}
            </ul>
          )}
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => (classError ? setClassRetry((n) => n + 1) : setRetry((n) => n + 1))}
          >
            Retry
          </button>
        </div>
      )}

      {!loading && !hasError && documents.length === 0 && (
        <EmptyState
          variant="hero"
          message={
            classes.length === 0
              ? 'You have no classes yet.'
              : selected
                ? 'No documents found for this class.'
                : STRINGS.overview?.documents?.noDocuments || 'No documents shared across your classes yet.'
          }
          slot="empty-documents"
          action={
            <Link to="/classes" className="btn btn-secondary">
              Go to Classes
            </Link>
          }
        />
      )}

      {documents.length > 0 && (
        <div className="table-card global-table-scroll">
          <table className="data-table global-table">
            <thead>
              <tr>
                <th>{STRINGS.documents?.columns?.name || 'Name'}</th>
                <th>Class</th>
                <th>Posted (GMT+7)</th>
                <th>{STRINGS.documents?.columns?.size || 'Size'}</th>
                <th className="global-align-right">{STRINGS.common?.actions || 'Actions'}</th>
              </tr>
            </thead>
            <tbody>
              {documents.map((doc) => {
                const filename = doc.originalFileName || doc.title
                const slot = getFileSlot(filename)
                const isDownloading = downloadingId === doc.id

                return (
                  <tr key={`${doc.classId}:${doc.id}`}>
                    <td>
                      <div className="global-doc-cell">
                        <span className="global-doc-icon">
                          <AssetImage slot={slot} width={20} height={20} alt="" />
                        </span>
                        <div className="global-doc-body">
                          <button
                            type="button"
                            className="global-doc-title-link global-doc-title-btn"
                            aria-label={`Preview ${doc.title}`}
                            onClick={() => setPreviewDoc(doc)}
                          >
                            {doc.title}
                          </button>
                          {doc.description && <span className="global-doc-meta">{doc.description}</span>}
                          <span className="global-doc-meta">
                            {filename}
                            {doc.fileType ? ` · ${doc.fileType}` : ''}
                          </span>
                        </div>
                      </div>
                    </td>
                    <td>
                      <Link
                        to={doc.targetPath}
                        className="global-doc-title-link"
                        aria-label={`Open ${doc.title} in ${doc.className}`}
                      >
                        {doc.className}
                      </Link>
                    </td>
                    <td className="global-nowrap">{formatDateTimeGmt7(doc.createdAt)}</td>
                    <td className="global-nowrap">{formatDocumentSize(doc.fileSize)}</td>
                    <td className="global-align-right global-nowrap">
                      <div className="global-doc-actions">
                        <button
                          type="button"
                          className="btn btn-secondary"
                          aria-label={`Preview ${doc.title}`}
                          onClick={() => setPreviewDoc(doc)}
                        >
                          {STRINGS.documents?.previewBtn || 'Preview'}
                        </button>
                        <button
                          type="button"
                          className="btn btn-secondary"
                          disabled={isDownloading}
                          aria-label={`Download ${doc.title}`}
                          onClick={() => handleDownload(doc)}
                        >
                          {isDownloading ? 'Downloading...' : STRINGS.documents?.downloadBtn || 'Download'}
                        </button>
                      </div>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}

      <DocumentPreviewModal
        open={Boolean(previewDoc)}
        doc={previewDoc}
        onClose={() => setPreviewDoc(null)}
        onOpen={handleDownload}
      />
    </PagePanel>
  )
}
