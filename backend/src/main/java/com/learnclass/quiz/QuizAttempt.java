package com.learnclass.quiz;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * QuizAttempt entity — bảng `quiz_attempt` (schema.sql, Spec §8.1, QZ-04, QZ-05).
 * Ràng buộc duy nhất UNIQUE(quiz_id, student_id): tối đa 1 lượt làm cho mỗi cặp Student–Quiz.
 */
@Entity
@Table(
        name = "quiz_attempt",
        uniqueConstraints = @UniqueConstraint(name = "uq_quiz_attempt", columnNames = {"quiz_id", "student_id"})
)
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quiz_id", nullable = false)
    private Long quizId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "effective_end_time", nullable = false)
    private Instant effectiveEndTime;

    @Column(name = "submit_time")
    private Instant submitTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private QuizAttemptStatus status = QuizAttemptStatus.IN_PROGRESS;

    @Column(precision = 4, scale = 2)
    private BigDecimal score;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "presentation_order", nullable = false, updatable = false, columnDefinition = "jsonb")
    private String presentationOrder;

    protected QuizAttempt() {}

    public QuizAttempt(Long quizId, Long studentId, Instant startTime, Instant effectiveEndTime, String presentationOrder) {
        this.quizId = quizId;
        this.studentId = studentId;
        this.startTime = startTime;
        this.effectiveEndTime = effectiveEndTime;
        this.status = QuizAttemptStatus.IN_PROGRESS;
        this.presentationOrder = presentationOrder;
    }

    public Long getId() { return id; }
    public Long getQuizId() { return quizId; }
    public Long getStudentId() { return studentId; }
    public Instant getStartTime() { return startTime; }
    public Instant getEffectiveEndTime() { return effectiveEndTime; }
    public Instant getSubmitTime() { return submitTime; }
    public QuizAttemptStatus getStatus() { return status; }
    public BigDecimal getScore() { return score; }
    public String getPresentationOrder() { return presentationOrder; }

    public void setEffectiveEndTime(Instant effectiveEndTime) { this.effectiveEndTime = effectiveEndTime; }
    public void setSubmitTime(Instant submitTime) { this.submitTime = submitTime; }
    public void setStatus(QuizAttemptStatus status) { this.status = status; }
    public void setScore(BigDecimal score) { this.score = score; }
}
