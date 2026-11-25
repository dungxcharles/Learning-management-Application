package com.learnclass.quiz;

import jakarta.persistence.*;

/**
 * QuestionOption entity — bảng `question_option` (schema.sql, Spec §8.1, QZ-02).
 * Mỗi Question có đúng 4 lựa chọn và đúng 1 lựa chọn `is_correct = true` (QZ-02/QZ-03).
 */
@Entity
@Table(name = "question_option")
public class QuestionOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(name = "is_correct", nullable = false)
    private boolean correct;

    protected QuestionOption() {}

    public QuestionOption(Long questionId, String content, boolean correct) {
        this.questionId = questionId;
        this.content = content;
        this.correct = correct;
    }

    public Long getId() { return id; }
    public Long getQuestionId() { return questionId; }
    public String getContent() { return content; }
    public boolean isCorrect() { return correct; }

    public void setContent(String content) { this.content = content; }
    public void setCorrect(boolean correct) { this.correct = correct; }
}
