package com.learnclass.document;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Document entity — bảng `document` (schema.sql, Spec §8.1).
 * Mỗi bản ghi gắn với đúng 1 file hiện hành trên đĩa (stored_file_path = UUID, §5.3).
 */
@Entity
@Table(name = "document")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 5000)
    private String description;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "stored_file_path", nullable = false, length = 255)
    private String storedFilePath;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Document() {}

    public Document(Long classId, String title, String description,
                    String originalFileName, String storedFilePath, String contentType, long fileSize) {
        this.classId = classId;
        this.title = title;
        this.description = description;
        this.originalFileName = originalFileName;
        this.storedFilePath = storedFilePath;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public Long getId() { return id; }
    public Long getClassId() { return classId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getOriginalFileName() { return originalFileName; }
    public String getStoredFilePath() { return storedFilePath; }
    public String getContentType() { return contentType; }
    public Long getFileSize() { return fileSize; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void touch() { this.updatedAt = Instant.now(); }

    /** DOC-04: trỏ bản ghi sang file mới (chỉ gọi sau khi file mới đã ghi xong trên đĩa). */
    public void replaceFile(String originalFileName, String storedFilePath, String contentType, long fileSize) {
        this.originalFileName = originalFileName;
        this.storedFilePath = storedFilePath;
        this.contentType = contentType;
        this.fileSize = fileSize;
    }
}
