import { useCallback, useEffect, useRef, useState } from 'react'
import { assignmentService } from '../../services/assignmentService.js'
import { STRINGS } from '../../constants/strings.js'
import ConfirmModal from '../ConfirmModal.jsx'
import Loading from '../Loading.jsx'
import PageHeader from '../PageHeader.jsx'
import StatusBadge from '../StatusBadge.jsx'
import AssetImage from '../AssetImage.jsx'
import FieldError from '../FieldError.jsx'
import { getFileSlot } from '../FileChip.jsx'
import { useToast } from '../../context/ToastContext.jsx'
import { useUnsavedChangesGuard } from '../../hooks/useUnsavedChangesGuard.js'
import {
  clearRowState,
  getGradingLockReason,
  hasUnsavedGrading,
  resolveSubmissionFileVersion,
  updateGradingFormField,
} from '../../services/assignmentGrading.js'

function gmt7(value) {
  if (!value) return '—'
  return `${new Intl.DateTimeFormat('en-GB', {
    timeZone: 'Asia/Ho_Chi_Minh', year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', hourCycle: 'h23',
  }).format(new Date(value))} GMT+7`
}

function statusLabel(status) {
  const badges = STRINGS.assignments.badges
  return ({ NOT_SUBMITTED: badges.notSubmitted, PROCESSING: badges.processing,
    MISSING: badges.missing, SUBMITTED: badges.submitted, GRADED: badges.graded })[status]
}

export default function AssignmentSubmissionsView({ assignmentId, onBack }) {
  const [assignment, setAssignment] = useState(null)
  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [forms, setForms] = useState({})
  const [downloadedVersions, setDownloadedVersions] = useState({})
  const [messages, setMessages] = useState({})
  const [savingId, setSavingId] = useState(null)
  const requestSequence = useRef(0)
  const inFlightRequests = useRef(0)
  const { showToast } = useToast()
  const leaveGuard = useUnsavedChangesGuard(hasUnsavedGrading(forms, rows))

  const load = useCallback(async (force = false) => {
    // A slow poll must finish before another poll can supersede its response.
    // Explicit reloads after grading still fetch fresh data immediately.
    if (!force && inFlightRequests.current > 0) return
    const sequence = ++requestSequence.current
    inFlightRequests.current++
    try {
      const [item, submissions] = await Promise.all([
        assignmentService.readAssignment(assignmentId),
        assignmentService.listTeacherSubmissions(assignmentId),
      ])
      if (sequence === requestSequence.current) { setAssignment(item); setRows(submissions); setError('') }
    } catch {
      if (sequence === requestSequence.current) setError(STRINGS.assignments.submissionsLoadFailed)
    } finally {
      inFlightRequests.current--
      if (sequence === requestSequence.current) setLoading(false)
    }
  }, [assignmentId])

  useEffect(() => {
    load(true)
    const timer = setInterval(load, 5000)
    return () => { requestSequence.current++; clearInterval(timer) }
  }, [load])

  async function download(row) {
    try {
      const version = await assignmentService.downloadTeacherSubmission(row)
      setDownloadedVersions((previous) => ({ ...previous, [row.id]: version }))
      setForms((previous) => (
        previous[row.id] ? { ...previous, [row.id]: { ...previous[row.id], fileVersion: version } } : previous
      ))
      setMessages((previous) => ({ ...previous, [row.id]: '' }))
    }
    catch { showToast({ type: 'error', message: STRINGS.assignments.downloadSubmissionFailed }) }
  }

  function lockReason(row) {
    return getGradingLockReason(row, assignment, STRINGS.assignments)
  }

  async function saveGrade(row) {
    if (savingId !== null || lockReason(row)) return
    const form = forms[row.id] || { score: row.score == null ? '' : String(row.score), feedback: row.feedback || '' }
    const score = form.score.trim()
    let message = ''
    if (!/^\d+(?:\.\d{1,2})?$/.test(score) || Number(score) > 10) message = STRINGS.assignments.gradingInvalid
    else if (form.feedback.length > 5000) message = STRINGS.assignments.gradingFeedbackTooLong
    if (message) { setMessages((previous) => ({ ...previous, [row.id]: message })); return }
    const fileVersion = resolveSubmissionFileVersion(forms[row.id], downloadedVersions[row.id], row)
    setSavingId(row.id)
    try {
      await assignmentService.gradeCurrentSubmission(row.submissionId, fileVersion, Number(score), form.feedback || null)
      setMessages((previous) => ({ ...previous, [row.id]: '' }))
      showToast({ type: 'success', message: STRINGS.assignments.gradingSuccess })
      setForms((previous) => clearRowState(previous, row.id))
      await load(true)
    } catch (err) {
      if (err.status === 409) {
        const conflict = err.code === 'SUBMISSION_PROCESSING' ? STRINGS.assignments.gradingConflictProcessing
          : STRINGS.assignments.gradingConflictChanged
        setDownloadedVersions((previous) => clearRowState(previous, row.id))
        setForms((previous) => clearRowState(previous, row.id))
        setMessages((previous) => ({ ...previous, [row.id]: conflict }))
        await load(true)
      } else {
        setMessages((previous) => ({ ...previous, [row.id]: STRINGS.assignments.gradingFailed }))
      }
    } finally { setSavingId(null) }
  }

  if (loading) return <Loading label={STRINGS.common.loading} />
  return <div>
    <PageHeader title={assignment ? `${STRINGS.assignments.submissionsTitle}: ${assignment.title}` : STRINGS.assignments.submissionsTitle}
      onBack={() => leaveGuard.requestLeave(onBack)} subtitle={assignment && `${STRINGS.assignments.deadlineDisplay}: ${gmt7(assignment.deadline)}`} />
    {error && <p role="alert">{error}</p>}
    {!error && rows.length === 0 && <p>{STRINGS.assignments.submissionsEmpty}</p>}
    {rows.length > 0 && <div className="table-card" style={{ overflowX: 'auto' }}>
      <table className="data-table grading-table">
        <thead><tr>
          <th style={{ width: '18%' }}>{STRINGS.assignments.submissionsStudent}</th>
          <th style={{ width: '11%' }}>{STRINGS.assignments.submissionsStatus}</th>
          <th style={{ width: '24%' }}>{STRINGS.assignments.submissionsFile}</th>
          <th style={{ width: '11%' }}>{STRINGS.assignments.gradingScore}</th>
          <th style={{ width: '22%' }}>{STRINGS.assignments.gradingFeedback}</th>
          <th style={{ width: '14%' }} aria-label={STRINGS.common.actions}>
            <span className="visually-hidden">{STRINGS.common.actions}</span>
          </th>
        </tr></thead>
        <tbody>{rows.map((row) => <tr key={row.id}>
          <td><div style={{ overflowWrap: 'anywhere' }}>{row.displayName}</div><small>{row.username}</small></td>
          <td><StatusBadge status={statusLabel(row.status)} /></td>
          <td>{row.submissionId && row.filename ? <>
            <button type="button" className="btn btn-secondary grading-file-btn"
              title={row.filename}
              onClick={() => download(row)} aria-label={`${STRINGS.assignments.submissionsDownload} ${row.filename}`}>
              <AssetImage slot={getFileSlot(row.filename)} width={16} height={16} alt="" style={{ flexShrink: 0 }} />
              <span className="grading-file-name">{row.filename}</span>
              <AssetImage slot="ui-download" width={14} height={14} alt="" style={{ flexShrink: 0 }} />
            </button>
            {row.submittedAt && <div className="grading-submitted-meta">{gmt7(row.submittedAt)}</div>}
          </> : STRINGS.assignments.submissionsNoFile}</td>
          <td><input type="text" inputMode="decimal"
            className="form-input" style={{ width: '100%', maxWidth: '84px', boxSizing: 'border-box' }} aria-label={`${STRINGS.assignments.gradingScore} ${row.displayName}`}
            disabled={Boolean(lockReason(row)) || savingId !== null} value={forms[row.id]?.score ?? (row.score == null ? '' : Number(row.score).toFixed(2))}
            onChange={(event) => setForms((previous) => updateGradingFormField(previous, downloadedVersions, row, 'score', event.target.value))} /></td>
          <td><textarea className="form-input" style={{ width: '100%', minHeight: '64px', boxSizing: 'border-box', resize: 'vertical' }}
            aria-label={`${STRINGS.assignments.gradingFeedback} ${row.displayName}`} maxLength={5000}
            disabled={Boolean(lockReason(row)) || savingId !== null} value={forms[row.id]?.feedback ?? row.feedback ?? ''}
            onChange={(event) => setForms((previous) => updateGradingFormField(previous, downloadedVersions, row, 'feedback', event.target.value))} /></td>
          <td><button type="button" className="btn btn-primary grading-save-btn"
            disabled={Boolean(lockReason(row)) || savingId !== null} onClick={() => saveGrade(row)}>
            {STRINGS.assignments.saveGradeBtn}</button>
            {lockReason(row) && <p style={{ fontSize: '12px', marginTop: 'var(--space-1)' }}>{lockReason(row)}</p>}
            {messages[row.id] && <FieldError message={messages[row.id]} />}</td>
        </tr>)}</tbody>
      </table>
    </div>}
    <ConfirmModal
      open={leaveGuard.asking}
      title={STRINGS.assignments.gradingDiscardTitle}
      message={STRINGS.assignments.gradingDiscardMsg}
      confirmLabel={STRINGS.assignments.gradingDiscardConfirm}
      cancelLabel={STRINGS.assignments.gradingDiscardCancel}
      danger
      onConfirm={() => { setForms({}); leaveGuard.discard() }}
      onCancel={leaveGuard.stay}
    />
  </div>
}
