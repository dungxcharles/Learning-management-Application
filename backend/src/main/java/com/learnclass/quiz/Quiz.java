package com.learnclass.quiz;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Quiz entity — bảng `quiz` (schema.sql, Spec §8.1, QZ-01).
 * Thuộc duy nhất một lớp (`class_id`), mặc định trạng thái ban đầu là `DRAFT`.
 */
@Entity
@Table(name = "quiz")
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_id", nullable = false)
    private Long classId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 5000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private QuizStatus status = QuizStatus.DRAFT;

    @Column(name = "deadline")
    private Instant deadline;

    @Column(name = "time_limit")
    private Integer timeLimit;

    @Column(name = "shuffle_questions", nullable = false)
    private boolean shuffleQuestions = false;

    @Column(name = "shuffle_options", nullable = false)
    private boolean shuffleOptions = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    protected Quiz() {}

    public Quiz(Long classId, String title, String description,
                Instant deadline, Integer timeLimit,
                boolean shuffleQuestions, boolean shuffleOptions) {
        this.classId = classId;
        this.title = title;
        this.description = description;
        this.status = QuizStatus.DRAFT;
        this.deadline = deadline;
        this.timeLimit = timeLimit;
        this.shuffleQuestions = shuffleQuestions;
        this.shuffleOptions = shuffleOptions;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getClassId() { return classId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public QuizStatus getStatus() { return status; }
    public Instant getDeadline() { return deadline; }
    public Integer getTimeLimit() { return timeLimit; }
    public boolean isShuffleQuestions() { return shuffleQuestions; }
    public boolean isShuffleOptions() { return shuffleOptions; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPublishedAt() { return publishedAt; }

    // Called only after Publish validation while the service holds the row lock.
    void publish() {
        publish(Instant.now());
    }

    void publish(Instant serverNow) {
        this.status = QuizStatus.PUBLISHED;
        this.publishedAt = serverNow.truncatedTo(ChronoUnit.MICROS);
    }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setStatus(QuizStatus status) { this.status = status; }
    public void setDeadline(Instant deadline) { this.deadline = deadline; }
    public void setTimeLimit(Integer timeLimit) { this.timeLimit = timeLimit; }
    public void setShuffleQuestions(boolean shuffleQuestions) { this.shuffleQuestions = shuffleQuestions; }
    public void setShuffleOptions(boolean shuffleOptions) { this.shuffleOptions = shuffleOptions; }
}
