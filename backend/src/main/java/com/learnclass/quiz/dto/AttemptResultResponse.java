package com.learnclass.quiz.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.learnclass.quiz.QuizAttemptStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * QZ-10.02 & QZ-10.03: Payload kết quả lượt làm Quiz (`GET /api/v1/attempts/{attemptId}`, Spec QZ-10, §9.3).
 * Khi `detailsUnlocked == false`, `questions` là `null` và bị loại hoàn toàn khỏi JSON nhờ `@JsonInclude(NON_NULL)`.
 */
public record AttemptResultResponse(
        Long attemptId,
        Long quizId,
        String quizTitle,
        Long studentId,
        QuizAttemptStatus status,
        Instant startTime,
        Instant submitTime,
        Instant deadline,
        Instant unlockTime,
        Instant serverTime,
        BigDecimal score,
        int correctCount,
        int totalQuestions,
        boolean detailsUnlocked,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        List<ResultQuestionResponse> questions
) {}
