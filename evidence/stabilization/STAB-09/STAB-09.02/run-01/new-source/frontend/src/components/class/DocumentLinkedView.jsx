import { useEffect, useState } from 'react'
import { documentService } from '../../services/documentService.js'
import { formatDateTimeGmt7 } from '../../utils/dateTime.js'
import PageHeader from '../PageHeader.jsx'
import '../../styles/classStream.css'

// The authorized class list is the existing Document metadata endpoint. Opening a target never downloads a file.
export default function DocumentLinkedView({ classId, documentId, onBack }) {
  const [state, setState] = useState(null)
  const [retry, setRetry] = useState(0)
  const [downloading, setDownloading] = useState(false)
  const scope = `${classId}:${documentId}`
  useEffect(() => {
    const controller = new AbortController()
    setState(null)
    if (!/^[1-9]\d*$/.test(documentId)) {
      setState({ scope, error: 'This document is not available.' })
      return () => controller.abort()
    }
    documentService.getDocuments(classId, { signal: controller.signal }).then((rows) => {
      if (controller.signal.aborted) return
      const doc = rows.find((item) => String(item.id) === documentId && String(item.classId) === String(classId))
      setState(doc ? { scope, doc } : { scope, error: 'This document is not available in this class.' })
    }).catch((error) => {
      if (!controller.signal.aborted) setState({ scope, error: 'Unable to load this document.', canRetry: ![401, 403, 404].includes(error.status) })
    })
    return () => controller.abort()
  }, [classId, documentId, scope, retry])
  if (!state || state.scope !== scope) return <p role="status">Loading document...</p>
  if (state.error) return <section><PageHeader title="Document unavailable" onBack={onBack} /><p role="alert">{state.error}</p>{state.canRetry && <button className="btn btn-secondary" onClick={() => setRetry((n) => n + 1)}>Retry</button>}</section>
  const { doc } = state
  const download = async () => {
    setDownloading(true)
    try { await documentService.downloadDocument(doc) }
    catch { setState({ scope, error: 'This document is no longer available. Reload to check your access.', canRetry: true }) }
    finally { setDownloading(false) }
  }
  return <section className="document-linked">
    <PageHeader title={doc.title} onBack={onBack} />
    <dl><dt>File</dt><dd>{doc.originalFilename}</dd><dt>Type</dt><dd>{doc.fileType}</dd><dt>Size</dt><dd>{doc.fileSizeBytes} bytes</dd><dt>Posted (GMT+7)</dt><dd>{formatDateTimeGmt7(doc.createdAt)}</dd><dt>Description</dt><dd>{doc.description || 'No description'}</dd></dl>
    <button className="btn btn-primary" type="button" disabled={downloading} onClick={download}>{downloading ? 'Downloading...' : 'Download'}</button>
  </section>
}
