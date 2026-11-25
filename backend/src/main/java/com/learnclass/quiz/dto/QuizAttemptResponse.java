package com.learnclass.quiz.dto;

import com.learnclass.quiz.QuizAttemptStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * QZ-04 — Response cho lượt làm Quiz (start/resume), gồm serverTime (UTC) và effectiveEndTime
 * để frontend đếm ngược theo đồng hồ server (Spec §5.2, §9.3, NFR-07).
 */
public record QuizAttemptResponse(
        Long id,
        Long quizId,
        Long studentId,
        String quizTitle,
        QuizAttemptStatus status,
        Instant startTime,
        Instant effectiveEndTime,
        Instant submitTime,
        Instant serverTime,
        BigDecimal score,
        List<AttemptQuestionResponse> questions
) {}
