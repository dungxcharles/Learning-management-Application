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

export function resolveSubmissionFileVersion(form, downloadedVersion, row) {
  return form?.fileVersion ?? downloadedVersion ?? row?.fileVersion ?? null
}

export function updateGradingFormField(previousForms, downloadedVersions, row, field, value) {
  const existing = previousForms[row.id]
  const pinnedVersion =
    existing?.fileVersion ?? downloadedVersions[row.id] ?? row.fileVersion ?? null
  const currentScore =
    existing?.score ?? (row.score == null ? '' : Number(row.score).toFixed(2))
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
