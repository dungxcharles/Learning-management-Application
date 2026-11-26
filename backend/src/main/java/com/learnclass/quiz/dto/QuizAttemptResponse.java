package com.learnclass.quiz.dto;

import com.learnclass.quiz.QuizAttemptStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * QZ-04 & QZ-06.05 — Response cho lượt làm Quiz (start/resume), gồm serverTime (UTC), effectiveEndTime
 * để frontend đếm ngược theo đồng hồ server (Spec §5.2, §9.3, NFR-07) và savedAnswers (questionId -> optionId)
 * để khôi phục đáp án đã lưu trên server khi quay lại lượt làm bài.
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
        List<AttemptQuestionResponse> questions,
        Map<Long, Long> savedAnswers
) {}
