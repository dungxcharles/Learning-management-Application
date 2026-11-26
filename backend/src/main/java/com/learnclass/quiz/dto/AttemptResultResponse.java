package com.learnclass.quiz.dto;

import com.learnclass.quiz.QuizAttemptStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * QZ-10.02: Payload tổng quan kết quả lượt làm Quiz (`GET /api/v1/attempts/{attemptId}`, Spec QZ-10, §9.3).
 * Chứa điểm số, số câu đúng/tổng số câu, mốc thời gian theo đồng hồ server UTC và cờ `detailsUnlocked`.
 * (Chi tiết câu hỏi/đáp án chỉ được bổ sung có điều kiện ở QZ-10.03 & QZ-10.04.)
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
        boolean detailsUnlocked
) {}
