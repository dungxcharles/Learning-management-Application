package com.learnclass.quiz.dto;

import com.learnclass.quiz.QuizAttemptStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * QZ-08: Phản hồi ngay sau khi chốt nộp bài Quiz (điểm số thang 10 làm tròn HALF_UP 2 chữ số,
 * số câu đúng / tổng số câu, và thời điểm nộp theo đồng hồ server UTC).
 */
public record SubmitAttemptResponse(
        Long attemptId,
        Long quizId,
        QuizAttemptStatus status,
        Instant submitTime,
        int correctCount,
        int totalQuestions,
        BigDecimal score
) {}
