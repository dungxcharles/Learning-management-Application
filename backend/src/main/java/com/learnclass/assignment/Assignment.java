package com.learnclass.assignment;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "assignment")
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 5000)
    private String instructions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AssignmentStatus status = AssignmentStatus.DRAFT;

    private Instant deadline;

    @Column(name = "attachment_original_name", length = 255)
    private String attachmentOriginalName;

    @Column(name = "attachment_stored_path", length = 255)
    private String attachmentStoredPath;

    @Column(name = "attachment_size")
    private Long attachmentSize;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    protected Assignment() {}

    public Assignment(Long classId, String title, String instructions, Instant deadline,
                      String attachmentOriginalName, String attachmentStoredPath, Long attachmentSize) {
        this.classId = classId;
        this.title = title;
        this.instructions = instructions;
        this.deadline = deadline;
        this.attachmentOriginalName = attachmentOriginalName;
        this.attachmentStoredPath = attachmentStoredPath;
        this.attachmentSize = attachmentSize;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getClassId() { return classId; }
    public String getTitle() { return title; }
    public String getInstructions() { return instructions; }
    public AssignmentStatus getStatus() { return status; }
    public Instant getDeadline() { return deadline; }
    public String getAttachmentOriginalName() { return attachmentOriginalName; }
    public String getAttachmentStoredPath() { return attachmentStoredPath; }
    public Long getAttachmentSize() { return attachmentSize; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPublishedAt() { return publishedAt; }

    // The transactional Publish service validates first and holds the row lock.
    void publish() {
        publish(Instant.now());
    }

    void publish(Instant serverNow) {
        this.status = AssignmentStatus.PUBLISHED;
        this.publishedAt = serverNow.truncatedTo(ChronoUnit.MICROS);
    }
    void updateDraft(String title, String instructions, Instant deadline) {
        this.title = title;
        this.instructions = instructions;
        this.deadline = deadline;
    }
    void replaceAttachment(String name, String path, long size) {
        this.attachmentOriginalName = name;
        this.attachmentStoredPath = path;
        this.attachmentSize = size;
    }
    void removeAttachment() {
        this.attachmentOriginalName = null;
        this.attachmentStoredPath = null;
        this.attachmentSize = null;
    }
}
