package com.learnclass.storage;

import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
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
 *  - Check BOTH extension and MIME type (stripping RFC-2045 parameters like "; charset=utf-8", QA-02).
 *  - Sanitize originalFilename to basename without path traversal or control chars (QA-09).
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

        String sanitized = sanitizeOriginalFilename(file.getOriginalFilename());
        String ext = extensionOf(sanitized);
        if (ext == null || !type.allows(ext)) {
            throw FileStorageException.badRequest(
                    "Định dạng ." + (ext == null ? "?" : ext) + " không được phép. Chỉ chấp nhận: "
                            + String.join(", ", type.extensions()));
        }

        String rawMime = file.getContentType();
        String normalizedMime = normalizeMime(rawMime);
        Set<String> acceptedMimes = MIME_BY_EXT.get(ext);
        if (normalizedMime == null || !acceptedMimes.contains(normalizedMime)) {
            throw FileStorageException.badRequest(
                    "Kiểu MIME '" + rawMime + "' không khớp với phần mở rộng ." + ext);
        }
    }

    /**
     * QA-02: Chuẩn hóa media type (bỏ tham số sau ';' như '; charset=utf-8') về dạng type/subtype chữ thường.
     * Trả về null nếu header MIME rỗng hoặc sai cú pháp RFC 2045.
     */
    public static String normalizeMime(String rawMime) {
        if (rawMime == null || rawMime.isBlank()) {
            return null;
        }
        try {
            MediaType parsed = MediaType.parseMediaType(rawMime);
            return (parsed.getType() + "/" + parsed.getSubtype()).toLowerCase(Locale.ROOT);
        } catch (InvalidMediaTypeException e) {
            return null;
        }
    }

    /**
     * QA-09: Làm sạch tên file gốc từ client: bỏ ký tự điều khiển (\r, \n, NUL, < 0x20, 0x7F),
     * chỉ giữ phần basename sau dấu '/' hoặc '\' cuối cùng và cắt khoảng trắng hai đầu.
     */
    public static String sanitizeOriginalFilename(String rawFilename) {
        if (rawFilename == null) {
            return null;
        }
        StringBuilder cleaned = new StringBuilder(rawFilename.length());
        for (int i = 0; i < rawFilename.length(); i++) {
            char ch = rawFilename.charAt(i);
            if (ch >= 0x20 && ch != 0x7F) {
                cleaned.append(ch);
            }
        }
        String withoutCtrl = cleaned.toString();
        int slash = Math.max(withoutCtrl.lastIndexOf('/'), withoutCtrl.lastIndexOf('\\'));
        String base = slash >= 0 ? withoutCtrl.substring(slash + 1) : withoutCtrl;
        return base.trim();
    }

    private static String extensionOf(String filename) {
        if (filename == null || filename.isEmpty()) return null;
        int dot = filename.lastIndexOf('.');
        if (dot <= 0 || dot == filename.length() - 1) return null;
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
