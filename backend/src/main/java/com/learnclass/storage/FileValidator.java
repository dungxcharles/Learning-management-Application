package com.learnclass.storage;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * File validation — Spec §5.3 (U-05), NFR-03.
 *
 * Rules:
 *  - Max size: 10,485,760 bytes (10 MB). 0-byte file → reject.
 *  - Check BOTH extension and MIME type.
 *  - DOC allows .pdf/.docx/.txt; AS allows .pdf/.docx only.
 */
@Component
public class FileValidator {

    public static final long MAX_SIZE_BYTES = 10L * 1024 * 1024; // 10,485,760

    /** Extension → accepted MIME types (checked together, Spec §5.3). */
    private static final Map<String, Set<String>> MIME_BY_EXT = Map.of(
            "pdf", Set.of("application/pdf"),
            "docx", Set.of(
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            "txt", Set.of("text/plain")
    );

    /**
     * Validate a file for the given module type.
     *
     * @throws FileStorageException with status 400 (bad format/empty) or 413 (too large)
     */
    public void validate(MultipartFile file, AllowedType type) {
        if (file == null || file.isEmpty()) {
            throw FileStorageException.badRequest("File rỗng không được phép tải lên");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw FileStorageException.tooLarge(
                    "File vượt quá dung lượng tối đa 10 MB (10,485,760 bytes)");
        }

        String original = file.getOriginalFilename();
        String ext = extensionOf(original);
        if (ext == null || !type.allows(ext)) {
            throw FileStorageException.badRequest(
                    "Định dạng ." + (ext == null ? "?" : ext) + " không được phép. Chỉ chấp nhận: "
                            + String.join(", ", type.extensions()));
        }

        String mime = file.getContentType();
        Set<String> acceptedMimes = MIME_BY_EXT.get(ext);
        if (mime == null || !acceptedMimes.contains(mime.toLowerCase(Locale.ROOT))) {
            throw FileStorageException.badRequest(
                    "Kiểu MIME '" + mime + "' không khớp với phần mở rộng ." + ext);
        }
    }

    private static String extensionOf(String filename) {
        if (filename == null) return null;
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) return null;
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
