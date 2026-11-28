package com.learnclass.quiz.dto;

import com.learnclass.quiz.QuizAttemptStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * QZ-10.04: Một dòng lượt làm bài trong danh sách kết quả Quiz dành cho Teacher chủ lớp
 * (`GET /api/v1/quizzes/{quizId}/attempts`, Spec QZ-10).
 */
public record TeacherQuizAttemptResponse(
        Long id,
        Long quizId,
        Long studentId,
        String username,
        String displayName,
        QuizAttemptStatus status,
        Instant startTime,
        Instant effectiveEndTime,
        Instant submitTime,
        BigDecimal score
) {}
