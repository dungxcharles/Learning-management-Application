export function resolveFileSelection(currentFile, candidate, { accept, maxSizeMB }) {
  if (!candidate) return { file: currentFile, error: null }

  const allowedExtensions = accept
    .split(',')
    .map((extension) => extension.trim().toLowerCase().replace('.', ''))
  const extension = candidate.name
    .slice(((candidate.name.lastIndexOf('.') - 1) >>> 0) + 2)
    .toLowerCase()

  if (!allowedExtensions.includes(extension)) {
    return { file: null, error: 'fileTypeInvalid' }
  }
  if (candidate.size === 0) {
    return { file: null, error: 'fileEmpty' }
  }
  if (candidate.size > maxSizeMB * 1024 * 1024) {
    return { file: null, error: 'fileSizeExceeded' }
  }
  return { file: candidate, error: null }
}

export function stripFileExtension(filename) {
  if (typeof filename !== 'string') return ''
  const trimmed = filename.trim()
  if (!trimmed) return ''
  const lastDot = trimmed.lastIndexOf('.')
  if (lastDot <= 0) return trimmed
  return trimmed.slice(0, lastDot).trim()
}

// PB-02.03 (G11-lite): Autofill document Title from filename (without final extension)
// only when Title is empty or has not been manually edited by the user.
export function resolveDocumentTitleOnFileSelect({
  currentTitle = '',
  titleManuallyEdited = false,
  fileName = '',
} = {}) {
  const current = typeof currentTitle === 'string' ? currentTitle : ''
  if (!fileName) return current
  if (titleManuallyEdited && current.trim().length > 0) {
    return current
  }
  const derived = stripFileExtension(fileName)
  return derived || current
}
