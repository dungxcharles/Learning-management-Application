package com.learnclass.quiz.dto;

import java.time.Instant;

/**
 * QZ-01.02 — Request tạo Quiz nháp (POST /api/v1/classes/{id}/quizzes).
 * Khi lưu DRAFT chỉ bắt buộc title (3–200 ký tự sau trim); các trường còn lại tùy chọn.
 */
public record CreateQuizRequest(
        String title,
        String description,
        Instant deadline,
        Integer timeLimit,
        Boolean shuffleQuestions,
        Boolean shuffleOptions
) {}
