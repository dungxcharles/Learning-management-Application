package com.learnclass.storage;

/**
 * Metadata of a stored file — Spec §5.3.
 * The physical file on disk is named by UUID; the original name is kept here
 * (and in DB columns original_file_name / stored_file_path).
 */
public record StoredFile(
        String storedPath,        // UUID filename on disk, relative to FILE_STORAGE_DIR
        String originalName,      // original filename from client
        long size,                // bytes
        String contentType        // MIME type
) {}
