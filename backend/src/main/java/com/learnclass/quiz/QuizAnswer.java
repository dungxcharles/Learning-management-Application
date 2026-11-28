package com.learnclass.quiz;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * QuizAnswer entity — bảng `quiz_answer` (schema.sql, Spec §8.1, QZ-06, QZ-08).
 * Ràng buộc duy nhất UNIQUE(attempt_id, question_id): mỗi câu trong một Attempt chỉ có tối đa 1 đáp án hiện hành.
 */
@Entity
@Table(
        name = "quiz_answer",
        uniqueConstraints = @UniqueConstraint(name = "uq_quiz_answer", columnNames = {"attempt_id", "question_id"})
)
public class QuizAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attempt_id", nullable = false, updatable = false)
    private Long attemptId;

    @Column(name = "question_id", nullable = false, updatable = false)
    private Long questionId;

    @Column(name = "selected_option_id")
    private Long selectedOptionId;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected QuizAnswer() {}

    public QuizAnswer(Long attemptId, Long questionId, Long selectedOptionId, Instant updatedAt) {
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.selectedOptionId = selectedOptionId;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public Long getAttemptId() { return attemptId; }
    public Long getQuestionId() { return questionId; }
    public Long getSelectedOptionId() { return selectedOptionId; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setSelectedOptionId(Long selectedOptionId) { this.selectedOptionId = selectedOptionId; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
