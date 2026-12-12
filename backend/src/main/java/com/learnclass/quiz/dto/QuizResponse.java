package com.learnclass.quiz.dto;

import com.learnclass.quiz.Quiz;
import com.learnclass.quiz.QuizAttempt;
import com.learnclass.quiz.QuizAttemptStatus;
import com.learnclass.quiz.QuizStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * QZ-01 / QZ-03 / QZ-04.05 — Response thông tin Quiz kèm tổng hợp trạng thái theo vai trò (Spec §8.1, §8.2, §7.4).
 *  - Teacher: `attemptCount`, `isLocked` (`attemptCount > 0`), `serverTime`.
 *  - Student: `studentStatus` (`NOT_STARTED` | `IN_PROGRESS` | `SUBMITTED` | `EXPIRED`),
 *    `attemptId`, `score`, `effectiveEndTime`, `serverTime`.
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
        long attemptCount,
        boolean isLocked,
        String studentStatus,
        Long attemptId,
        BigDecimal score,
        Instant effectiveEndTime,
        Instant serverTime,
        Instant createdAt,
        Instant publishedAt
) {
    public static QuizResponse from(Quiz q) {
        return from(q, 0L);
    }

    public static QuizResponse from(Quiz q, long questionCount) {
        return forTeacher(q, questionCount, 0L, Instant.now());
    }

    public static QuizResponse forTeacher(Quiz q, long questionCount, long attemptCount, Instant serverTime) {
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
                attemptCount,
                attemptCount > 0,
                null,
                null,
                null,
                null,
                serverTime,
                q.getCreatedAt(),
                q.getPublishedAt()
        );
    }

    public static QuizResponse forStudent(Quiz q, long questionCount, QuizAttempt attempt, Instant serverTime) {
        String studentStatus;
        Long attemptId = null;
        BigDecimal score = null;
        Instant effectiveEndTime = null;

        if (attempt != null) {
            attemptId = attempt.getId();
            effectiveEndTime = attempt.getEffectiveEndTime();
            if (attempt.getStatus() == QuizAttemptStatus.SUBMITTED) {
                studentStatus = "SUBMITTED";
                score = attempt.getScore();
            } else {
                studentStatus = "IN_PROGRESS";
            }
        } else if (q.getDeadline() != null && serverTime.isAfter(q.getDeadline())) {
            studentStatus = "EXPIRED";
        } else {
            studentStatus = "NOT_STARTED";
        }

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
                0L,
                false,
                studentStatus,
                attemptId,
                score,
                effectiveEndTime,
                serverTime,
                q.getCreatedAt(),
                q.getPublishedAt()
        );
    }
}
