import { formatScore } from '../utils/formatScore.js'

/**
 * Pure grading lock and fileVersion pinning helpers for AssignmentSubmissionsView.
 * Pins fileVersion when the teacher starts editing or explicitly downloads a file so
 * background 5-second polling cannot silently overwrite an older version before PUT /grade.
 */

export function getGradingLockReason(row, assignment, strings) {
  if (row?.onTimeProcessing) return strings.gradingProcessing
  if (!row?.submissionId || !row?.fileVersion) return strings.gradingNoSubmission
  if (
    !assignment?.serverTime ||
    !assignment?.deadline ||
    Date.parse(assignment.serverTime) <= Date.parse(assignment.deadline)
  ) {
    return strings.gradingLockedBeforeDeadline
  }
  return ''
}

/** Text shown in the score box for a saved score; the box is empty when there is no score. */
export function scoreInputValue(score) {
  return score == null ? '' : formatScore(score)
}

export function resolveSubmissionFileVersion(form, downloadedVersion, row) {
  return form?.fileVersion ?? downloadedVersion ?? row?.fileVersion ?? null
}

export function updateGradingFormField(previousForms, downloadedVersions, row, field, value) {
  const existing = previousForms[row.id]
  const pinnedVersion =
    existing?.fileVersion ?? downloadedVersions[row.id] ?? row.fileVersion ?? null
  const currentScore =
    existing?.score ?? scoreInputValue(row.score)
  const currentFeedback = existing?.feedback ?? row.feedback ?? ''

  return {
    ...previousForms,
    [row.id]: {
      score: field === 'score' ? value : currentScore,
      feedback: field === 'feedback' ? value : currentFeedback,
      fileVersion: pinnedVersion,
    },
  }
}

export function clearRowState(map, rowId) {
  if (!(rowId in map)) return map
  const next = { ...map }
  delete next[rowId]
  return next
}

/** True when a score or feedback box differs from what is saved for that row (SUP-19). */
export function hasUnsavedGrading(forms, rows) {
  return rows.some((row) => {
    const form = forms[row.id]
    if (!form) return false
    const score = form.score.trim()
    const scoreChanged = row.score == null || score === '' ? score !== '' || row.score != null : Number(score) !== Number(row.score)
    return scoreChanged || form.feedback !== (row.feedback ?? '')
  })
}
