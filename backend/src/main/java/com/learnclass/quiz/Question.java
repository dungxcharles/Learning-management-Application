package com.learnclass.quiz;

import jakarta.persistence.*;

/**
 * Question entity — bảng `question` (schema.sql, Spec §8.1, QZ-02).
 * Thuộc một Quiz (`quiz_id`), sắp xếp theo `order_index`.
 */
@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quiz_id", nullable = false)
    private Long quizId;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    protected Question() {}

    public Question(Long quizId, String content, Integer orderIndex) {
        this.quizId = quizId;
        this.content = content;
        this.orderIndex = orderIndex;
    }

    public Long getId() { return id; }
    public Long getQuizId() { return quizId; }
    public String getContent() { return content; }
    public Integer getOrderIndex() { return orderIndex; }

    public void setContent(String content) { this.content = content; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
}
