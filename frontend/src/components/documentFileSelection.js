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
