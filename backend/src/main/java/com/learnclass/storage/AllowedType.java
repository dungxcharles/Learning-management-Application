package com.learnclass.storage;

import java.util.Locale;
import java.util.Set;

/**
 * Allowed file types per module — Spec §5.3 (U-05).
 *
 * DOC (tài liệu lớp): .pdf, .docx, .txt
 * AS  (file đề assignment & bài nộp): .pdf, .docx  (KHÔNG .txt)
 */
public enum AllowedType {
    DOC(Set.of("pdf", "docx", "txt")),
    AS(Set.of("pdf", "docx"));

    private final Set<String> extensions;

    AllowedType(Set<String> extensions) {
        this.extensions = extensions;
    }

    public Set<String> extensions() {
        return extensions;
    }

    public boolean allows(String extension) {
        return extension != null && extensions.contains(extension.toLowerCase(Locale.ROOT));
    }
}
