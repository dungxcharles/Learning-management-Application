import { isResponseLost } from '../utils/networkError.js'
import { resolveFileSelection, stripFileExtension } from './documentFileSelection.js'

export const DOCUMENT_PREVIEW_KINDS = Object.freeze({
  TXT: 'TXT',
  PDF: 'PDF',
  DOCX: 'DOCX',
  OTHER: 'OTHER',
})

const DEFAULT_ERROR_MESSAGES = Object.freeze({
  titleRequired: 'Title is required.',
  titleInvalid: 'Title must be between 3 and 200 characters.',
  descriptionTooLong: 'Description must not exceed 5,000 characters.',
  fileRequired: 'Please select a file to upload.',
  fileTypeInvalid: 'Only PDF, DOCX, and TXT files are supported.',
  fileEmpty: 'File is empty. Please select a file with content.',
  fileSizeExceeded: 'File size must not exceed 10 MB.',
  uploadFailed: 'The document could not be uploaded. Please try again.',
  uploadUnconfirmed: 'The connection was lost, so this document may already have been saved. Check the document list before trying again.',
})

function extractExtension(doc) {
  if (doc?.fileType && typeof doc.fileType === 'string') {
    const cleanType = doc.fileType.trim().toLowerCase().replace(/^\./, '')
    if (cleanType) return cleanType
  }
  const name = doc?.originalFilename || doc?.originalFileName || doc?.title || ''
  if (typeof name !== 'string') return ''
  const dot = name.lastIndexOf('.')
  if (dot < 0) return ''
  return name.slice(dot + 1).trim().toLowerCase()
}

export function getDocumentPreviewKind(doc) {
  const ext = extractExtension(doc)
  if (ext === 'txt') return DOCUMENT_PREVIEW_KINDS.TXT
  if (ext === 'pdf') return DOCUMENT_PREVIEW_KINDS.PDF
  if (ext === 'docx') return DOCUMENT_PREVIEW_KINDS.DOCX
  return DOCUMENT_PREVIEW_KINDS.OTHER
}

/**
 * Maps blob preview fetch errors strictly to standardized English messages.
 * Never logs out on 403 and never leaks raw Vietnamese backend strings.
 */
export function mapDocumentPreviewError(error) {
  const status = error?.status ?? error?.response?.status ?? null
  if (status === 403) {
    return {
      code: 'PREVIEW_FORBIDDEN',
      message: 'You do not have permission to preview this document.',
      retryable: false,
    }
  }
  if (status === 404) {
    return {
      code: 'PREVIEW_NOT_FOUND',
      message: 'This document is no longer available.',
      retryable: false,
    }
  }
  return {
    code: 'PREVIEW_LOAD_FAILED',
    message: 'Unable to load document preview. Please try again.',
    retryable: true,
  }
}

/**
 * Tracks a single active Blob ObjectURL and guarantees URL.revokeObjectURL
 * on replacement, modal close, or unmount (zero ObjectURL leaks).
 */
export function createBlobUrlManager(urlApi = URL) {
  let activeUrl = null
  return {
    current() {
      return activeUrl
    },
    replace(blob) {
      if (activeUrl) {
        urlApi.revokeObjectURL(activeUrl)
        activeUrl = null
      }
      if (!blob) return null
      activeUrl = urlApi.createObjectURL(blob)
      return activeUrl
    },
    revoke() {
      if (activeUrl) {
        urlApi.revokeObjectURL(activeUrl)
        activeUrl = null
      }
    },
  }
}

export function deriveBatchDocumentTitle(fileName) {
  const base = stripFileExtension(fileName)
  if (base.length >= 3) {
    return base.slice(0, 200)
  }
  const trimmedName = typeof fileName === 'string' ? fileName.trim() : ''
  if (trimmedName.length >= 3) {
    return trimmedName.slice(0, 200)
  }
  return base || trimmedName
}

function fileIdentityKey(file) {
  const name = typeof file?.name === 'string' ? file.name : ''
  const size = Number(file?.size ?? 0)
  const lastModified = file?.lastModified ?? null
  return `${name}\0${size}\0${lastModified === null ? 'none' : lastModified}`
}

/**
 * CR-DOC-ATTACH: Appends newly picked valid files onto the current Upload Document selection.
 * Invalid files are rejected without modifying existing files; exact duplicates (name + size + lastModified) are skipped.
 */
export function mergeDocumentUploadSelection(
  existingFiles,
  pickedFiles,
  { accept = '.pdf,.docx,.txt', maxSizeMB = 10, errorMessages = DEFAULT_ERROR_MESSAGES } = {},
) {
  const messages = { ...DEFAULT_ERROR_MESSAGES, ...errorMessages }
  const existing = Array.isArray(existingFiles) ? existingFiles.filter(Boolean) : []
  const picked = Array.isArray(pickedFiles)
    ? pickedFiles.filter(Boolean)
    : Array.from(pickedFiles || []).filter(Boolean)

  if (picked.length === 0) {
    return {
      files: [...existing],
      added: [],
      rejected: [],
      skippedDuplicates: [],
      errorMessage: '',
      duplicateNotice: '',
    }
  }

  const files = [...existing]
  const seenKeys = new Set(existing.map(fileIdentityKey))
  const added = []
  const rejected = []
  const skippedDuplicates = []

  for (let i = 0; i < picked.length; i += 1) {
    const candidate = picked[i]
    const fileName = candidate?.name || `File ${i + 1}`
    const selection = resolveFileSelection(null, candidate, { accept, maxSizeMB })
    if (selection.error) {
      rejected.push({
        file: candidate,
        fileName,
        errorCode: selection.error,
        errorMessage: messages[selection.error] || messages.uploadFailed,
      })
      continue
    }

    const key = fileIdentityKey(candidate)
    if (seenKeys.has(key)) {
      skippedDuplicates.push(candidate)
      continue
    }

    seenKeys.add(key)
    files.push(candidate)
    added.push(candidate)
  }

  let errorMessage = ''
  if (rejected.length === 1 && existing.length === 0 && picked.length === 1) {
    errorMessage = rejected[0].errorMessage
  } else if (rejected.length > 0) {
    errorMessage = rejected.map((item) => `${item.fileName}: ${item.errorMessage}`).join(' ')
  }

  const duplicateNames = skippedDuplicates.map((item) => item?.name).filter(Boolean)
  const duplicateNotice = duplicateNames.length === 1
    ? `Skipped duplicate file already attached: ${duplicateNames[0]}.`
    : duplicateNames.length > 1
      ? `Skipped duplicate files already attached: ${duplicateNames.join(', ')}.`
      : ''

  return {
    files,
    added,
    rejected,
    skippedDuplicates,
    errorMessage,
    duplicateNotice,
  }
}

export function validateBatchDocumentFiles(
  files,
  { accept = '.pdf,.docx,.txt', maxSizeMB = 10, errorMessages = DEFAULT_ERROR_MESSAGES } = {},
) {
  const messages = { ...DEFAULT_ERROR_MESSAGES, ...errorMessages }
  const list = Array.isArray(files) ? files : Array.from(files || [])
  return list.map((file, index) => {
    const fileName = file?.name || `File ${index + 1}`
    const fileSize = Number(file?.size ?? 0)
    const selection = resolveFileSelection(null, file, { accept, maxSizeMB })
    if (selection.error) {
      return {
        index,
        file,
        fileName,
        fileSize,
        derivedTitle: deriveBatchDocumentTitle(fileName),
        valid: false,
        errorCode: selection.error,
        errorMessage: messages[selection.error] || messages.uploadFailed,
      }
    }
    const derivedTitle = deriveBatchDocumentTitle(fileName)
    if (!derivedTitle || derivedTitle.length < 3 || derivedTitle.length > 200) {
      return {
        index,
        file,
        fileName,
        fileSize,
        derivedTitle,
        valid: false,
        errorCode: 'titleInvalid',
        errorMessage: messages.titleInvalid,
      }
    }
    return {
      index,
      file,
      fileName,
      fileSize,
      derivedTitle,
      valid: true,
      errorCode: null,
      errorMessage: null,
    }
  })
}

/**
 * KT-003: maps a failed save to a key of `STRINGS.documents.errors`, or 'forbidden' / 'notFound'.
 * 'uploadUnconfirmed': the request left but no HTTP response came back, so the server may have saved the file.
 */
export function classifyDocumentSaveError(err) {
  if (isResponseLost(err)) return 'uploadUnconfirmed'
  const status = err?.status ?? err?.response?.status ?? null
  if (status === 413) return 'fileSizeExceeded'
  if (status === 403) return 'forbidden'
  if (status === 404) return 'notFound'
  const field = Object.keys(err?.fieldErrors || {})[0]
  if (field === 'title') return 'titleInvalid'
  if (field === 'description') return 'descriptionTooLong'
  if (field === 'file') return 'fileTypeInvalid'
  return 'uploadFailed'
}

function mapUploadItemError(reason, messages) {
  if (reason === 'forbidden') return 'You do not have permission to upload documents to this class.'
  if (reason === 'notFound') return 'This class is no longer available.'
  return messages[reason]
}

/**
 * Uploads multiple documents sequentially (1 request at a time).
 * Invalid or failing files report independent per-file errors without aborting valid files.
 */
export async function runSequentialDocumentBatchUpload({
  files,
  uploadOne,
  description = '',
  accept = '.pdf,.docx,.txt',
  maxSizeMB = 10,
  errorMessages = DEFAULT_ERROR_MESSAGES,
  onItemComplete,
}) {
  const messages = { ...DEFAULT_ERROR_MESSAGES, ...errorMessages }
  const validated = validateBatchDocumentFiles(files, { accept, maxSizeMB, errorMessages: messages })
  const results = []
  const succeeded = []
  const failed = []

  for (const entry of validated) {
    if (!entry.valid) {
      const outcome = {
        index: entry.index,
        fileName: entry.fileName,
        title: entry.derivedTitle,
        status: 'failed',
        errorCode: entry.errorCode,
        errorMessage: entry.errorMessage,
        document: null,
      }
      results.push(outcome)
      failed.push(outcome)
      onItemComplete?.(outcome)
      continue
    }

    try {
      const created = await uploadOne({
        title: entry.derivedTitle,
        description: description?.trim() || '',
        file: entry.file,
      })
      const outcome = {
        index: entry.index,
        fileName: entry.fileName,
        title: created?.title || entry.derivedTitle,
        status: 'succeeded',
        errorCode: null,
        errorMessage: null,
        document: created,
      }
      results.push(outcome)
      succeeded.push(outcome)
      onItemComplete?.(outcome)
    } catch (err) {
      const reason = classifyDocumentSaveError(err)
      const outcome = {
        index: entry.index,
        fileName: entry.fileName,
        title: entry.derivedTitle,
        status: 'failed',
        errorCode: reason === 'uploadUnconfirmed' ? reason : 'uploadFailed',
        errorMessage: mapUploadItemError(reason, messages),
        document: null,
      }
      results.push(outcome)
      failed.push(outcome)
      onItemComplete?.(outcome)
    }
  }

  return {
    total: validated.length,
    results,
    succeeded,
    failed,
  }
}
