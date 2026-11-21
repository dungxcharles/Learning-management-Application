package com.learnclass.document;

import java.time.Instant;
import java.util.Locale;

/**
 * DOC-01.01 / DOC-02.02 — metadata trả cho UI. KHÔNG lộ stored_file_path (§5.3).
 * fileType: PDF / DOCX / TXT (suy từ phần mở rộng tên gốc, đã được FileValidator kiểm).
 */
public record DocumentResponse(
        Long id,
        Long classId,
        String title,
        String description,
        String originalFileName,
        String fileType,
        String contentType,
        long fileSize,
        Instant createdAt,
        Instant updatedAt
) {
    public static DocumentResponse from(Document d) {
        return new DocumentResponse(d.getId(), d.getClassId(), d.getTitle(), d.getDescription(),
                d.getOriginalFileName(), fileTypeOf(d.getOriginalFileName()), d.getContentType(),
                d.getFileSize(), d.getCreatedAt(), d.getUpdatedAt());
    }

    static String fileTypeOf(String name) {
        if (name == null) return null;
        int dot = name.lastIndexOf('.');
        return dot < 0 ? null : name.substring(dot + 1).toUpperCase(Locale.ROOT);
    }
}
