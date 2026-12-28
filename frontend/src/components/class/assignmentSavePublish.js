import { formatDateTimeGmt7 } from '../../utils/dateTime.js'

export function gmt7DateTimeParts(iso) {
  const formatted = formatDateTimeGmt7(iso)
  if (formatted === '—') return { date: '', time: '' }
  const [dateStr, time] = formatted.split(' ')
  const [day, month, year] = dateStr.split('/')
  return { date: `${year}-${month}-${day}`, time }
}

// Preserves original UTC microsecond precision when the displayed GMT+7 minute is unchanged.
export function resolveAssignmentDeadline({
  deadlineDate = '',
  deadlineTime = '',
  originalDeadline = null,
  deadlineTouched = false,
} = {}) {
  const hasDate = Boolean(deadlineDate)
  const hasTime = Boolean(deadlineTime)
  if (hasDate !== hasTime) {
    return { error: 'deadlineIncomplete', deadline: null }
  }
  if (!hasDate) {
    return { error: null, deadline: null }
  }
  if (originalDeadline) {
    const originalParts = gmt7DateTimeParts(originalDeadline)
    const unchanged = !deadlineTouched || (deadlineDate === originalParts.date && deadlineTime === originalParts.time)
    if (unchanged) {
      return { error: null, deadline: originalDeadline }
    }
  }
  const parsed = new Date(`${deadlineDate}T${deadlineTime}:00+07:00`)
  if (Number.isNaN(parsed.getTime())) {
    return { error: 'deadlineInvalid', deadline: null }
  }
  return { error: null, deadline: parsed.toISOString() }
}

// PB-02.04 (G12-lite): Coordinates Save & Publish without creating duplicate drafts on Publish failure
// and prevents concurrent double-submissions while a request is in flight.
export function createSaveAndPublishCoordinator() {
  let inFlight = false
  let persistedDraft = null

  return {
    reset(draft = null) {
      persistedDraft = draft
      inFlight = false
    },
    isInFlight() {
      return inFlight
    },
    getDraft() {
      return persistedDraft
    },
    async run({
      currentDraft = null,
      classId,
      payload,
      file = null,
      removeAttachment = false,
      createDraft,
      saveDraft,
      publishDraft,
      onDraftPersisted,
    }) {
      if (inFlight) {
        return { status: 'ignored_in_flight', draft: persistedDraft }
      }
      inFlight = true
      const activeDraft = currentDraft?.id ? currentDraft : persistedDraft
      let saved = null
      try {
        saved = activeDraft?.id
          ? await saveDraft(activeDraft.id, payload, file, removeAttachment)
          : await createDraft(classId, payload, file)
        persistedDraft = saved
        if (onDraftPersisted) onDraftPersisted(saved)

        const published = await publishDraft(saved.id)
        persistedDraft = published
        return { status: 'published', draft: saved, published }
      } catch (error) {
        if (saved?.id) {
          return { status: 'publish_failed', draft: saved, error }
        }
        return { status: 'save_failed', draft: activeDraft ?? null, error }
      } finally {
        inFlight = false
      }
    },
  }
}
