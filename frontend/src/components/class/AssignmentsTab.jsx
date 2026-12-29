import { useState, useEffect, useRef } from 'react'
import { useSearchParams } from 'react-router-dom'
import { assignmentService } from '../../services/assignmentService.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import FieldError from '../FieldError.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import PageHeader from '../PageHeader.jsx'
import FileChip from '../FileChip.jsx'
import AttachButton from '../AttachButton.jsx'
import StatusBadge from '../StatusBadge.jsx'
import AssetImage from '../AssetImage.jsx'
import AssignmentSubmissionsView from './AssignmentSubmissionsView.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useMascot } from '../../context/MascotContext.jsx'
import { useToast } from '../../context/ToastContext.jsx'
import { useScreenGuard } from '../../hooks/useScreenGuard.js'
import { formatDateTimeGmt7Label } from '../../utils/dateTime.js'
import { formatScore } from '../../utils/formatScore.js'
import { getScoreTone, scoreToneVars } from '../../utils/scoreTone.js'
import { createRequestGuard } from './quizResultAdapter.js'
import {
  createSaveAndPublishCoordinator,
  gmt7DateTimeParts,
  resolveAssignmentDeadline,
} from './assignmentSavePublish.js'

function displayGmt7(iso) {
  return iso ? formatDateTimeGmt7Label(iso) : STRINGS.assignments.noDeadline
}

function studentStatusLabel(status) {
  const badges = STRINGS.assignments.badges
  return ({ NOT_SUBMITTED: badges.notSubmitted, PROCESSING: badges.processing,
    MISSING: badges.missing, SUBMITTED: badges.submitted, GRADED: badges.graded })[status] || null
}

/**
 * AssignmentsTab — ui-spec §6.7, FE-VIS-03 (mockup 03, 04, 06)
 */
export default function AssignmentsTab({ classId, isTeacher }) {
  const [searchParams, setSearchParams] = useSearchParams()
  const linkedAssignmentId = searchParams.get('assignmentId')
  const linkedKey = `${classId}:${linkedAssignmentId}`
  const [linkedState, setLinkedState] = useState(null)
  const [linkedRetry, setLinkedRetry] = useState(0)
  const { showToast } = useToast()
  const mascot = useMascot()
  const [assignments, setAssignments] = useState([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')
  const editorRequests = useRef(createRequestGuard())
  const listRequests = useRef(createRequestGuard())
  const savePublishCoordinator = useRef(createSaveAndPublishCoordinator())

  // Sub-views: 'list' | 'editor' | 'student-detail' | 'grading'
  const [view, setView] = useState('list')
  const [selectedAsId, setSelectedAsId] = useState(null)
  const [selectedAs, setSelectedAs] = useState(null)

  // Teacher Create/Edit state (mockup 03)
  const [editingAs, setEditingAs] = useState(null)
  const [formTitle, setFormTitle] = useState('')
  const [formInstructions, setFormInstructions] = useState('')
  const [deadlineDate, setDeadlineDate] = useState('')
  const [deadlineTime, setDeadlineTime] = useState('')
  const [attachmentFile, setAttachmentFile] = useState(null)
  const [existingAttachment, setExistingAttachment] = useState('')
  const [formLoading, setFormLoading] = useState(false)
  const [formError, setFormError] = useState('')
  const [attachmentError, setAttachmentError] = useState('')
  const [removeAttachment, setRemoveAttachment] = useState(false)
  const [deadlineTouched, setDeadlineTouched] = useState(false)
  const [editHasSubmission, setEditHasSubmission] = useState(false)
  const [editHasGraded, setEditHasGraded] = useState(false)

  // Teacher Delete modal
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)

  // Student Submit state (mockup 04)
  const [submissionFile, setSubmissionFile] = useState(null)
  const [submitLoading, setSubmitLoading] = useState(false)
  const [submitError, setSubmitError] = useState('')
  const [showReplaceConfirm, setShowReplaceConfirm] = useState(false)
  const watchScreen = useScreenGuard(`${classId}:${view}:${selectedAs?.id}`)

  const backToList = () => {
    editorRequests.current.invalidate()
    const next = new URLSearchParams(searchParams)
    next.delete('assignmentId')
    setSearchParams(next)
    setView('list')
  }

  useEffect(() => {
    if (!linkedAssignmentId) { setLinkedState(null); setView('list'); return }
    let current = true
    setLinkedState({ key: linkedKey, loading: true })
    setView('list')
    if (!/^[1-9]\d*$/.test(linkedAssignmentId)) {
      setLinkedState({ key: linkedKey, error: 'This assignment is not available.' })
      return
    }
    const requestId = editorRequests.current.next()
    assignmentService.readAssignment(linkedAssignmentId).then(async (assignment) => {
      if (!current) return
      if (String(assignment.classId) !== String(classId)) {
        setLinkedState({ key: linkedKey, error: 'This assignment is not available in this class.' })
        return
      }
      if (isTeacher && assignment.status === 'DRAFT') {
        if (!await loadEditor(assignment.id, requestId) || !current) return
        setFormError('')
        setView('editor')
      } else if (isTeacher) {
        setSelectedAsId(assignment.id)
        setView('grading')
      } else {
        setSelectedAs(assignment)
        setSubmissionFile(null)
        setSubmitError('')
        setShowReplaceConfirm(false)
        setView('student-detail')
      }
      setLinkedState({ key: linkedKey })
    }).catch((error) => {
      if (current) setLinkedState({ key: linkedKey, error: [403, 404].includes(error.status) ? 'This assignment is not available.' : 'Unable to load this assignment.', retry: ![403, 404].includes(error.status) })
    })
    return () => { current = false; editorRequests.current.invalidate() }
  }, [classId, linkedAssignmentId, isTeacher, linkedRetry])

  const loadAssignments = async () => {
    const requestId = listRequests.current.next()
    try {
      setLoading(true)
      setLoadError('')
      const data = await assignmentService.listAssignments(classId)
      if (!listRequests.current.isCurrent(requestId)) return
      setAssignments(data || [])
    } catch (err) {
      if (!listRequests.current.isCurrent(requestId)) return
      const message = STRINGS.assignments.loadFailed
      setAssignments([])
      setLoadError(message)
      showToast({ type: 'error', message })
    } finally {
      if (listRequests.current.isCurrent(requestId)) setLoading(false)
    }
  }

  useEffect(() => {
    loadAssignments()
    return () => {
      editorRequests.current.invalidate()
      listRequests.current.invalidate()
    }
  }, [classId])

  // Refresh from server time rather than relying on the device clock, including
  // while another request is completing an on-time submission.
  useEffect(() => {
    if (view !== 'student-detail' || !selectedAs?.id || submitLoading) return undefined
    const id = selectedAs.id
    let active = true
    const timer = window.setInterval(async () => {
      try {
        const updated = await assignmentService.readAssignment(id)
        if (active) setSelectedAs((current) => current?.id === id ? updated : current)
      } catch { /* Keep the last known state; normal actions report errors. */ }
    }, 3000)
    return () => { active = false; window.clearInterval(timer) }
  }, [view, selectedAs?.id, submitLoading])

  // Open Teacher Editor (Mockup 03)
  const handleOpenCreate = () => {
    editorRequests.current.invalidate()
    savePublishCoordinator.current.reset(null)
    setFormLoading(false)
    setEditingAs(null)
    setFormTitle('')
    setFormInstructions('')
    setDeadlineDate('')
    setDeadlineTime('')
    setAttachmentFile(null)
    setExistingAttachment('')
    setFormError('')
    setAttachmentError('')
    setRemoveAttachment(false)
    setDeadlineTouched(false)
    setEditHasSubmission(false)
    setEditHasGraded(false)
    setView('editor')
  }

  const closeEditor = () => {
    editorRequests.current.invalidate()
    savePublishCoordinator.current.reset(null)
    backToList()
  }

  const loadEditor = async (id, requestId) => {
    const assignment = await assignmentService.readAssignment(id)
    const rows = assignment.status === 'PUBLISHED' ? await assignmentService.listTeacherSubmissions(id) : []
    if (!editorRequests.current.isCurrent(requestId)) return false
    savePublishCoordinator.current.reset(assignment)
    setEditingAs(assignment)
    setFormLoading(false)
    setFormTitle(assignment.title)
    setFormInstructions(assignment.instructions || '')
    const local = gmt7DateTimeParts(assignment.deadline)
    setDeadlineDate(local.date)
    setDeadlineTime(local.time)
    setDeadlineTouched(false)
    setAttachmentFile(null)
    setExistingAttachment(assignment.attachmentFilename || '')
    setRemoveAttachment(false)
    setEditHasSubmission(rows.some((row) => row.submissionId != null))
    setEditHasGraded(rows.some((row) => row.score != null))
    setAttachmentError('')
    return true
  }

  const handleOpenEdit = async (as) => {
    const requestId = editorRequests.current.next()
    try {
      if (!await loadEditor(as.id, requestId)) return
      setFormError('')
      setView('editor')
    } catch {
      if (editorRequests.current.isCurrent(requestId)) {
        showToast({ type: 'error', message: STRINGS.assignments.openFailed })
      }
    }
  }

  const handleSaveAssignment = async (e) => {
    e.preventDefault()
    setFormError('')

    if (!formTitle.trim()) {
      setFormError(STRINGS.assignments.errors.titleRequired)
      return
    }

    if (attachmentError) {
      setFormError(attachmentError)
      return
    }

    const resolvedDeadline = resolveAssignmentDeadline({
      deadlineDate,
      deadlineTime,
      originalDeadline: editingAs?.deadline ?? null,
      deadlineTouched,
    })
    if (resolvedDeadline.error === 'deadlineIncomplete') {
      setFormError(STRINGS.assignments.deadlineIncomplete)
      return
    }
    if (resolvedDeadline.error === 'deadlineInvalid') {
      setFormError(STRINGS.assignments.errors.deadlineFuture)
      return
    }
    if (editingAs?.status === 'PUBLISHED' && !resolvedDeadline.deadline) {
      setFormError(STRINGS.assignments.errors.deadlineFuture)
      return
    }

    const isoDeadline = resolvedDeadline.deadline
    if (editingAs?.status === 'PUBLISHED' && editHasSubmission && deadlineTouched &&
      Date.parse(isoDeadline) < Date.parse(editingAs.deadline)) {
      setFormError(STRINGS.assignments.deadlineExtendOnly)
      return
    }

    setFormLoading(true)
    const requestId = editorRequests.current.next()
    try {
      const payload = {
        title: formTitle.trim(),
        instructions: formInstructions.trim(),
        deadline: isoDeadline,
      }

      if (editingAs) await assignmentService.saveDraft(editingAs.id, payload, attachmentFile, removeAttachment)
      else await assignmentService.createDraft(classId, payload, attachmentFile)
      if (!editorRequests.current.isCurrent(requestId)) return
      showToast({ type: 'success', message: editingAs?.status === 'PUBLISHED'
        ? STRINGS.assignments.saveChangesSuccess : STRINGS.assignments.saveDraftSuccess })
      if (!editingAs) mascot.play('assign')
      setView('list')
      loadAssignments()
    } catch (err) {
      if (!editorRequests.current.isCurrent(requestId)) return
      if (err.status === 409 && editingAs) {
        const reason = ({
          ASSIGNMENT_INSTRUCTIONS_LOCKED: STRINGS.assignments.instructionsLocked,
          ASSIGNMENT_ATTACHMENT_LOCKED: STRINGS.assignments.attachmentLocked,
          ASSIGNMENT_DEADLINE_SHORTENED: STRINGS.assignments.deadlineExtendOnly,
          ASSIGNMENT_DEADLINE_LOCKED: STRINGS.assignments.deadlineGradedLocked,
        })[err.code] || STRINGS.assignments.editConflict
        try {
          if (await loadEditor(editingAs.id, requestId)) {
            setFormError(`${reason} ${STRINGS.assignments.editReloaded}`)
          }
        } catch {
          if (editorRequests.current.isCurrent(requestId)) setFormError(STRINGS.assignments.editReloadFailed)
        }
        return
      }
      const field = Object.keys(err.fieldErrors || {})[0]
      setFormError(field === 'title' ? STRINGS.assignments.errors.titleInvalid
        : field === 'instructions' ? (formInstructions.trim() ? STRINGS.assignments.errors.instructionsTooLong : STRINGS.assignments.errors.instructionsRequired)
          : field === 'deadline' ? STRINGS.assignments.errors.deadlineFuture
          : field === 'file' ? (err.status === 413 ? STRINGS.assignments.errors.fileSizeExceeded : STRINGS.assignments.errors.fileTypeInvalid)
            : STRINGS.assignments.saveFailed)
    } finally {
      if (editorRequests.current.isCurrent(requestId)) setFormLoading(false)
    }
  }

  const handleSaveAndPublish = async () => {
    if (formLoading || savePublishCoordinator.current.isInFlight()) return
    setFormError('')
    if (!formTitle.trim()) { setFormError(STRINGS.assignments.errors.titleRequired); return }
    if (attachmentError) { setFormError(attachmentError); return }
    const resolvedDeadline = resolveAssignmentDeadline({
      deadlineDate,
      deadlineTime,
      originalDeadline: editingAs?.deadline ?? null,
      deadlineTouched,
    })
    if (resolvedDeadline.error === 'deadlineIncomplete') {
      setFormError(STRINGS.assignments.deadlineIncomplete)
      return
    }
    if (resolvedDeadline.error === 'deadlineInvalid') {
      setFormError(STRINGS.assignments.errors.deadlineFuture)
      return
    }

    setFormLoading(true)
    const requestId = editorRequests.current.next()
    try {
      const payload = {
        title: formTitle.trim(),
        instructions: formInstructions.trim(),
        deadline: resolvedDeadline.deadline,
      }
      const outcome = await savePublishCoordinator.current.run({
        currentDraft: editingAs,
        classId,
        payload,
        file: attachmentFile,
        removeAttachment,
        createDraft: assignmentService.createDraft,
        saveDraft: assignmentService.saveDraft,
        publishDraft: assignmentService.publishDraft,
        onDraftPersisted: (saved) => {
          if (!editorRequests.current.isCurrent(requestId)) return
          const normalized = {
            ...saved,
            attachmentFilename: saved.attachmentOriginalName ?? saved.attachmentFilename ?? '',
          }
          setEditingAs(normalized)
          setExistingAttachment(normalized.attachmentFilename)
          setAttachmentFile(null)
          setRemoveAttachment(false)
          const local = gmt7DateTimeParts(normalized.deadline)
          setDeadlineDate(local.date)
          setDeadlineTime(local.time)
          setDeadlineTouched(false)
        },
      })
      if (!editorRequests.current.isCurrent(requestId)) return
      if (outcome.status === 'ignored_in_flight') return
      if (outcome.status === 'published') {
        showToast({ type: 'success', message: STRINGS.assignments.publishSuccess })
        mascot.play('assign')
        setView('list')
        loadAssignments()
        return
      }
      const err = outcome.error
      const field = Object.keys(err?.fieldErrors || {})[0]
      setFormError(field === 'instructions'
        ? (formInstructions.trim() ? STRINGS.assignments.errors.instructionsTooLong : STRINGS.assignments.errors.instructionsRequired)
        : field === 'deadline' ? STRINGS.assignments.errors.deadlineFuture
          : field === 'title' ? STRINGS.assignments.errors.titleInvalid
            : field === 'file' ? (err.status === 413 ? STRINGS.assignments.errors.fileSizeExceeded : STRINGS.assignments.errors.fileTypeInvalid)
              : outcome.status === 'publish_failed' ? STRINGS.assignments.publishFailed : STRINGS.assignments.saveFailed)
      if (outcome.status === 'publish_failed') {
        loadAssignments()
      }
    } finally {
      if (editorRequests.current.isCurrent(requestId)) setFormLoading(false)
    }
  }

  const handleOpenStudent = async (as) => {
    const requestId = editorRequests.current.next()
    try {
      const assignment = await assignmentService.readAssignment(as.id)
      if (!editorRequests.current.isCurrent(requestId)) return
      setSelectedAs(assignment)
      setSubmissionFile(null)
      setSubmitError('')
      setShowReplaceConfirm(false)
      setView('student-detail')
    } catch {
      if (editorRequests.current.isCurrent(requestId)) {
        showToast({ type: 'error', message: STRINGS.assignments.openFailed })
      }
    }
  }

  const handleDownloadAttachment = async (as) => {
    try { await assignmentService.downloadAssignmentAttachment(as) }
    catch { showToast({ type: 'error', message: STRINGS.assignments.downloadFailed }) }
  }

  const handleDeleteConfirm = async () => {
    if (!deleteTarget || deleteLoading) return
    setDeleteLoading(true)
    try {
      await assignmentService.deleteAssignment(deleteTarget.id)
      showToast({ type: 'success', message: STRINGS.assignments.deleteSuccess })
      setDeleteTarget(null)
      await loadAssignments()
    } catch (err) {
      const conflict = err.status === 409
      const missing = err.status === 404
      showToast({ type: 'error', message: conflict && err.code === 'ASSIGNMENT_HAS_SUBMISSIONS'
        ? STRINGS.assignments.deleteHasSubmissions
        : missing ? STRINGS.assignments.deleteNotFound
          : err.status === 403 ? STRINGS.assignments.deleteForbidden : STRINGS.assignments.deleteFailed })
      if (conflict || missing) {
        setDeleteTarget(null)
        await loadAssignments()
      }
    } finally {
      setDeleteLoading(false)
    }
  }

  // Student submit flow
  const handleStudentSubmit = async () => {
    if (submitError || !submissionFile) {
      if (submitError) return
      setSubmitError(STRINGS.assignments.errors.fileRequired)
      return
    }
    const replacing = Boolean(selectedAs.studentSubmission)
    if (replacing && !showReplaceConfirm) {
      setShowReplaceConfirm(true)
      return
    }
    const isHere = watchScreen()
    setSubmitLoading(true)
    const assignmentId = selectedAs.id
    try {
      const submitted = await assignmentService.submitAssignmentFile(assignmentId, submissionFile)
      setSelectedAs((current) => (current?.id !== assignmentId ? current : { ...current, studentStatus: 'SUBMITTED', studentSubmission: {
        id: submitted.id, filename: submitted.originalFileName, submittedAt: submitted.submittedAt,
        grade: submitted.score, feedback: submitted.feedback,
      } }))
      showToast({ type: 'success', message: replacing ? STRINGS.assignments.replaceSuccess : STRINGS.assignments.submitSuccess })
      mascot.play('submit')
      if (isHere()) {
        setShowReplaceConfirm(false)
        setSubmissionFile(null)
      }
      loadAssignments()
    } catch (err) {
      const message = err.code === 'DEADLINE_EXCEEDED' ? STRINGS.assignments.errors.deadlinePassed
        : err.status === 413 ? STRINGS.assignments.errors.fileSizeExceeded
          : err.fieldErrors?.file ? STRINGS.assignments.errors.fileTypeInvalid
            : replacing ? STRINGS.assignments.replaceFailed : STRINGS.assignments.submitFailed
      if (isHere()) {
        setSubmitError(message)
        setShowReplaceConfirm(false)
      } else {
        showToast({ type: 'error', message })
      }
    } finally {
      setSubmitLoading(false)
    }
  }

  // 1. TEACHER GRADING VIEW (mockup 06)
  if (linkedAssignmentId && (linkedState?.key !== linkedKey || linkedState.loading)) return <p role="status">Loading assignment...</p>
  if (linkedAssignmentId && linkedState?.error) return <div><PageHeader title="Assignment unavailable" onBack={backToList} /><p role="alert">{linkedState.error}</p>{linkedState.retry && <button className="btn btn-secondary" onClick={() => setLinkedRetry((n) => n + 1)}>Retry</button>}</div>

  if (view === 'grading' && selectedAsId) {
    return (
      <AssignmentSubmissionsView
        assignmentId={selectedAsId}
        onBack={() => {
          backToList()
          setSelectedAsId(null)
          loadAssignments()
        }}
      />
    )
  }

  // 2. TEACHER CREATE / EDIT FORM (mockup 03)
  if (view === 'editor') {
    const published = editingAs?.status === 'PUBLISHED'
    const instructionsLocked = published && editHasSubmission
    const deadlineLocked = published && editHasGraded
    const attachmentLocked = published && editHasSubmission
    return (
      <div>
        <PageHeader
          title={editingAs ? STRINGS.assignments.editBtn : STRINGS.assignments.newDraftTitle}
          onBack={closeEditor}
        />

        <div className="content-card">
          <form className="form-horizontal" onSubmit={handleSaveAssignment}>
            <div className="form-horizontal-row">
              <label htmlFor="as-title" className="form-horizontal-label">
                {STRINGS.assignments.assignmentTitleLabel} *
              </label>
              <div className="form-horizontal-control">
                <input
                  id="as-title"
                  type="text"
                  className="form-input"
                  value={formTitle}
                  onChange={(e) => setFormTitle(e.target.value)}
                  placeholder={STRINGS.assignments.titlePlaceholder}
                  disabled={formLoading}
                  required
                />
              </div>
            </div>

            <div className="form-horizontal-row">
              <label htmlFor="as-instructions" className="form-horizontal-label">
                {STRINGS.assignments.instructionsLabel}
              </label>
              <div className="form-horizontal-control">
                <textarea
                  id="as-instructions"
                  className="form-input"
                  style={{ minHeight: '100px', resize: 'vertical' }}
                  value={formInstructions}
                  onChange={(e) => setFormInstructions(e.target.value)}
                  placeholder={STRINGS.assignments.instructionsPlaceholder}
                  disabled={instructionsLocked || formLoading}
                />
                {instructionsLocked && <p className="form-helper-text">{STRINGS.assignments.instructionsLocked}</p>}
              </div>
            </div>

            <div className="form-horizontal-row">
              <div id="as-deadline-label" className="form-horizontal-label">{published ? STRINGS.assignments.deadlineRequired : STRINGS.assignments.deadlineOptional}</div>
              <div className="form-horizontal-control" role="group" aria-labelledby="as-deadline-label" aria-describedby="as-deadline-zone">
                <div style={{ display: 'flex', gap: 'var(--space-4)', flexWrap: 'wrap', alignItems: 'center' }}>
                  <div style={{ display: 'inline-flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
                    <label htmlFor="as-deadline-date" className="form-label">{STRINGS.assignments.deadlineDateLabel}</label>
                    <div style={{ display: 'inline-flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                    <AssetImage slot="ui-calendar" width={18} height={18} alt="" />
                    <input
                      id="as-deadline-date"
                      type="date"
                      aria-describedby="as-deadline-zone"
                      className="form-input"
                      style={{ height: 'var(--control-height, 40px)' }}
                      value={deadlineDate}
                      onChange={(e) => { setDeadlineDate(e.target.value); setDeadlineTouched(true) }}
                      disabled={deadlineLocked || formLoading}
                    />
                    </div>
                  </div>
                  <div style={{ display: 'inline-flex', flexDirection: 'column', gap: 'var(--space-2)' }}>
                    <label htmlFor="as-deadline-time" className="form-label">{STRINGS.assignments.deadlineTimeLabel}</label>
                    <div style={{ display: 'inline-flex', alignItems: 'center', gap: 'var(--space-2)' }}>
                    <AssetImage slot="ui-clock" width={18} height={18} alt="" />
                    <input
                      id="as-deadline-time"
                      type="time"
                      aria-describedby="as-deadline-zone"
                      className="form-input"
                      style={{ height: 'var(--control-height, 40px)' }}
                      value={deadlineTime}
                      onChange={(e) => { setDeadlineTime(e.target.value); setDeadlineTouched(true) }}
                      disabled={deadlineLocked || formLoading}
                    />
                    </div>
                  </div>
                </div>
                <p id="as-deadline-zone" className="form-helper-text">{STRINGS.assignments.deadlineTimezoneHint}</p>
                {deadlineLocked && <p className="form-helper-text">{STRINGS.assignments.deadlineGradedLocked}</p>}
                {published && editHasSubmission && !deadlineLocked &&
                  <p className="form-helper-text">{STRINGS.assignments.deadlineExtendOnly}</p>}
              </div>
            </div>

            <div className="form-horizontal-row">
              <label htmlFor="as-attachment" className="form-horizontal-label">
                {STRINGS.assignments.attachmentLabel}
              </label>
              <div className="form-horizontal-control" style={{ flex: 1, width: '100%' }}>
                <AttachButton
                  id="as-attachment"
                  file={attachmentFile}
                  existingFileName={existingAttachment}
                  onSelect={(file) => {
                    setAttachmentFile(file)
                    if (file) setRemoveAttachment(false)
                  }}
                  onValidationChange={(message) => {
                    const key = Object.keys(STRINGS.documents.errors).find((k) => STRINGS.documents.errors[k] === message)
                    const translated = message ? (STRINGS.assignments.errors[key] || STRINGS.assignments.errors.fileTypeInvalid) : ''
                    setAttachmentError(translated)
                    setFormError(translated)
                  }}
                  onRemove={attachmentFile || existingAttachment ? () => {
                    if (attachmentFile) {
                      setAttachmentFile(null)
                      setRemoveAttachment(Boolean(editingAs?.attachmentFilename && !existingAttachment))
                    } else {
                      setExistingAttachment('')
                      setRemoveAttachment(true)
                    }
                    setAttachmentError('')
                    setFormError('')
                  } : undefined}
                  accept=".pdf,.docx"
                  maxSizeMB={10}
                  helper={STRINGS.assignments.fileHint}
                  disabled={attachmentLocked || formLoading}
                />
                {attachmentLocked && <p className="form-helper-text">{STRINGS.assignments.attachmentLocked}</p>}
              </div>
            </div>

            {formError && <FieldError message={formError} />}

            <div className="form-horizontal-actions">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={closeEditor}
                disabled={formLoading}
              >
                {STRINGS.common.cancel}
              </button>
              <button
                type="submit"
                className={`btn ${published ? 'btn-primary' : 'btn-secondary'}`}
                disabled={formLoading}
              >
                {formLoading ? (
                  <Loading size={16} label={STRINGS.common.saving} />
                ) : (
                  editingAs ? (published ? STRINGS.assignments.saveChanges : STRINGS.assignments.saveDraftBtn) : STRINGS.assignments.saveDraftBtn
                )}
              </button>
              {!published && (
                <button
                  type="button"
                  className="btn btn-primary"
                  disabled={formLoading}
                  onClick={handleSaveAndPublish}
                >
                  {formLoading ? <Loading size={16} label={STRINGS.common.saving} /> : STRINGS.assignments.saveAndPublishBtn}
                </button>
              )}
            </div>
          </form>
        </div>
      </div>
    )
  }

  // 3. STUDENT DETAIL & SUBMIT SCREEN (mockup 04)
  if (view === 'student-detail' && selectedAs) {
    const sub = selectedAs.studentSubmission
    const studentStatus = submitLoading && !sub ? 'PROCESSING' : selectedAs.studentStatus
    const statusLabel = studentStatusLabel(studentStatus)
    const serverPastDeadline = selectedAs.serverTime && selectedAs.deadline &&
      Date.parse(selectedAs.serverTime) > Date.parse(selectedAs.deadline)
    const canSubmit = Boolean(studentStatus) && studentStatus !== 'PROCESSING' && !serverPastDeadline

    return (
      <div>
        <PageHeader
          title={selectedAs.title}
          onBack={() => {
            backToList()
            setSelectedAs(null)
          }}
          actions={<StatusBadge status={statusLabel} />}
        />

        <div className="content-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)', color: 'var(--color-text-muted)', fontSize: '14px', marginBottom: 'var(--space-4)' }}>
            <AssetImage slot="ui-calendar" width={18} height={18} alt="" />
            <span>{STRINGS.assignments.deadlineDisplay}: {displayGmt7(selectedAs.deadline)}</span>
          </div>

          {selectedAs.instructions && (
            <div style={{ marginBottom: 'var(--space-6)' }}>
              <h3 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text)', marginBottom: 'var(--space-2)' }}>
                {STRINGS.assignments.instructionsLabel}
              </h3>
              <p className="multiline-text" style={{ fontSize: '14px', color: 'var(--color-text-muted)', lineHeight: 1.6, margin: 0 }}>
                {selectedAs.instructions}
              </p>
            </div>
          )}

          {selectedAs.attachmentFilename && (
            <div style={{ marginBottom: 'var(--space-6)' }}>
              <h3 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text)', marginBottom: 'var(--space-2)' }}>
                {STRINGS.assignments.attachmentLabel}
              </h3>
              <FileChip
                filename={selectedAs.attachmentFilename}
                onDownload={() => handleDownloadAttachment(selectedAs)}
              />
            </div>
          )}

          {/* Graded Feedback box */}
          {studentStatus === 'GRADED' && sub && (
            <div
              style={{
                padding: 'var(--space-4)',
                backgroundColor: 'var(--color-surface-subtle)',
                border: '1px solid var(--color-border)',
                borderRadius: 'var(--radius-md)',
                marginBottom: 'var(--space-6)',
              }}
            >
              <div
                style={{
                  fontSize: '16px',
                  fontWeight: 700,
                  color: scoreToneVars(getScoreTone(sub.grade, 10)).color,
                  marginBottom: '4px',
                }}
              >
                {STRINGS.assignments.gradingScore}: {formatScore(sub.grade)} / 10
              </div>
              {sub.feedback && (
                <div className="multiline-text" style={{ fontSize: '14px', color: 'var(--color-text)' }}>
                  {STRINGS.assignments.gradingFeedback}: {sub.feedback}
                </div>
              )}
            </div>
          )}

          <div className="content-card">
            <h3>{STRINGS.assignments.mySubmission}</h3>
            {sub ? <>
              <FileChip filename={sub.filename} onDownload={async () => {
                try { await assignmentService.downloadOwnSubmission(sub) }
                catch { showToast({ type: 'error', message: STRINGS.assignments.downloadSubmissionFailed }) }
              }} />
              <span>{STRINGS.assignments.submittedAt}: {displayGmt7(sub.submittedAt)}</span>
            </> : studentStatus === 'PROCESSING' ? <span role="status">{STRINGS.assignments.submissionProcessing}</span>
              : studentStatus === 'MISSING' ? <span>{STRINGS.assignments.badges.missing}</span>
                : studentStatus === 'NOT_SUBMITTED' ? <span>{STRINGS.assignments.badges.notSubmitted}</span> : null}
            <div>{STRINGS.assignments.gradeReceived}: {formatScore(sub?.grade)}</div>
            {canSubmit && <><AttachButton
              id="as-student-file"
              file={submissionFile}
              onSelect={setSubmissionFile}
              onRemove={() => { setSubmissionFile(null); setSubmitError('') }}
              onValidationChange={(message) => {
                const key = Object.keys(STRINGS.documents.errors).find((k) => STRINGS.documents.errors[k] === message)
                setSubmitError(message ? (STRINGS.assignments.errors[key] || STRINGS.assignments.errors.fileTypeInvalid) : '')
              }}
              accept=".pdf,.docx"
              maxSizeMB={10}
              helper={STRINGS.assignments.fileHint}
              disabled={submitLoading}
            />
            {submitError && <FieldError message={submitError} />}
            <button type="button" className="btn btn-primary" onClick={handleStudentSubmit}
              disabled={submitLoading || Boolean(submitError)}>{sub ? STRINGS.assignments.replaceFileBtn : STRINGS.assignments.submitBtn}</button></>}
          </div>
        </div>
        <ConfirmModal open={showReplaceConfirm} title={STRINGS.assignments.replaceConfirmTitle}
          message={STRINGS.assignments.replaceWarning} confirmLabel={STRINGS.assignments.replaceFileBtn}
          cancelLabel={STRINGS.common.cancel} loading={submitLoading}
          onConfirm={handleStudentSubmit} onCancel={() => setShowReplaceConfirm(false)} />
      </div>
    )
  }

  // 4. MAIN ASSIGNMENTS LIST (mockup 01-style list rows)
  return (
    <div>
      <PageHeader
        title={STRINGS.assignments.title}
        actions={
          isTeacher && (
            <button type="button" className="btn btn-primary" onClick={handleOpenCreate}>
              {STRINGS.assignments.createBtn}
            </button>
          )
        }
      />

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px 0' }}>
          <Loading label={STRINGS.common.loading} />
        </div>
      ) : loadError ? (
        <div className="class-error-banner" role="alert">
          <p className="class-error-banner-text class-error-banner-text--with-image">
            <AssetImage slot="ui-warning" alt="" width={16} height={16} />
            {loadError}
          </p>
          <button type="button" className="btn btn-secondary" onClick={loadAssignments}>
            {STRINGS.classes.retryBtn}
          </button>
        </div>
      ) : assignments.length === 0 ? (
        <EmptyState
          message={isTeacher ? STRINGS.assignments.emptyTeacher : STRINGS.assignments.emptyStudent}
          slot="empty-assignments"
        />
      ) : (
        <div className="list-rows-container">
          {assignments.map((as) => {
            const isPublished = as.status === 'PUBLISHED'
            const statusLabel = isTeacher
              ? (isPublished ? 'Published' : 'Draft')
              : studentStatusLabel(as.studentStatus)

            return (
              <div key={as.id} className="list-row-card">
                <div className="list-row-left">
                  <div className="list-row-info">
                    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
                      <span className="list-row-title">{as.title}</span>
                      <StatusBadge status={statusLabel} />
                    </div>
                    <div className="list-row-subtitle" style={{ display: 'flex', gap: 'var(--space-3)', alignItems: 'center', marginTop: '2px' }}>
                      <span>{STRINGS.assignments.deadlineLabel}: {displayGmt7(as.deadline)}</span>
                      {as.attachmentFilename && (
                        <>
                          <span>•</span>
                          <span>{STRINGS.assignments.attachmentLabel}: {as.attachmentFilename}</span>
                        </>
                      )}
                    </div>
                  </div>
                </div>

                <div className="list-row-right">
                  {isTeacher ? (
                    <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'flex-end', gap: 'var(--space-2)' }}>
                      {isPublished && <button type="button" className="btn btn-primary"
                        onClick={() => { setSelectedAsId(as.id); setView('grading') }}
                        style={{ fontSize: '13px', padding: '6px 10px' }}>
                        {STRINGS.assignments.viewSubmissionList}
                      </button>}
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => handleOpenEdit(as)}
                        style={{ fontSize: '13px', padding: '6px 10px' }}
                      >
                        {isPublished ? STRINGS.assignments.editBtn : STRINGS.assignments.openDraft}
                      </button>
                      <button type="button" className="btn btn-danger"
                        onClick={() => setDeleteTarget(as)} disabled={deleteLoading}
                        aria-label={`${STRINGS.assignments.deleteBtn}: ${as.title}`}
                        style={{ fontSize: '13px', padding: '6px 10px' }}>
                        {STRINGS.common.delete}
                      </button>
                    </div>
                  ) : (
                    <button
                      type="button"
                      className="btn btn-primary"
                      onClick={() => handleOpenStudent(as)}
                      style={{ fontSize: '13px', padding: '6px 14px' }}
                    >
                      {STRINGS.assignments.viewDetails}
                    </button>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      )}

      {/* Delete Confirmation */}
      <ConfirmModal
        open={Boolean(deleteTarget)}
        title={STRINGS.assignments.deleteConfirmTitle}
        message={STRINGS.assignments.deleteConfirmMsg.replace('{title}', deleteTarget?.title || '')}
        confirmLabel={STRINGS.common.delete}
        cancelLabel={STRINGS.common.cancel}
        danger
        loading={deleteLoading}
        onConfirm={handleDeleteConfirm}
        onCancel={() => { if (!deleteLoading) setDeleteTarget(null) }}
      />
    </div>
  )
}
