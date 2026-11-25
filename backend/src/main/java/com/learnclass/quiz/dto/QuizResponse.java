package com.learnclass.quiz.dto;

import com.learnclass.quiz.Quiz;
import com.learnclass.quiz.QuizStatus;

import java.time.Instant;

/**
 * QZ-01 — Response thông tin cơ bản của Quiz (Spec §8.1, §7.4).
 */
public record QuizResponse(
        Long id,
        Long classId,
        String title,
        String description,
        QuizStatus status,
        Instant deadline,
        Integer timeLimit,
        boolean shuffleQuestions,
        boolean shuffleOptions,
        long questionCount,
        Instant createdAt
) {
    public static QuizResponse from(Quiz q) {
        return from(q, 0L);
    }

    public static QuizResponse from(Quiz q, long questionCount) {
        return new QuizResponse(
                q.getId(),
                q.getClassId(),
                q.getTitle(),
                q.getDescription(),
                q.getStatus(),
                q.getDeadline(),
                q.getTimeLimit(),
                q.isShuffleQuestions(),
                q.isShuffleOptions(),
                questionCount,
                q.getCreatedAt()
        );
    }
}
