package com.learnclass.assignment;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import com.learnclass.storage.StoredFile;

@Entity
@Table(name = "submission")
public class Submission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "assignment_id", nullable = false) private Long assignmentId;
    @Column(name = "student_id", nullable = false) private Long studentId;
    @Column(name = "original_file_name", nullable = false, length = 255) private String originalFileName;
    @Column(name = "stored_file_path", nullable = false, length = 255) private String storedFilePath;
    @Column(name = "content_type", length = 100) private String contentType;
    @Column(name = "file_size", nullable = false) private Long fileSize;
    @Column(name = "submitted_at", nullable = false) private Instant submittedAt;
    @Column(precision = 4, scale = 2) private BigDecimal score;
    @Column(length = 5000) private String feedback;
    @Column(name = "graded_at") private Instant gradedAt;
    @Column(name = "grade_revision", nullable = false) private long gradeRevision = 0L;

    protected Submission() {}
    Submission(Long assignmentId, Long studentId, StoredFile file, Instant receivedAt) {
        this.assignmentId = assignmentId;
        this.studentId = studentId;
        this.originalFileName = file.originalName();
        this.storedFilePath = file.storedPath();
        this.contentType = file.contentType();
        this.fileSize = file.size();
        this.submittedAt = receivedAt;
    }
    public Long getId() { return id; }
    public Long getAssignmentId() { return assignmentId; }
    public Long getStudentId() { return studentId; }
    public String getOriginalFileName() { return originalFileName; }
    public String getStoredFilePath() { return storedFilePath; }
    public Long getFileSize() { return fileSize; }
    public Instant getSubmittedAt() { return submittedAt; }
    public BigDecimal getScore() { return score; }
    public String getFeedback() { return feedback; }
    public Instant getGradedAt() { return gradedAt; }
    public long getGradeRevision() { return gradeRevision; }
    void grade(BigDecimal score, String feedback, Instant gradedAt) {
        this.score = score;
        this.feedback = feedback;
        this.gradedAt = gradedAt;
    }
    void incrementGradeRevision() {
        this.gradeRevision += 1L;
    }
    void replaceFile(StoredFile file, Instant receivedAt) {
        originalFileName = file.originalName();
        storedFilePath = file.storedPath();
        contentType = file.contentType();
        fileSize = file.size();
        submittedAt = receivedAt;
    }
}
