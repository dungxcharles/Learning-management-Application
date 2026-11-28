package com.learnclass.quiz.dto;

import java.util.List;

/**
 * QZ-04 — Câu hỏi trả về cho Student trong lượt làm Quiz (theo thứ tự presentation_order, không lộ đáp án đúng).
 */
public record AttemptQuestionResponse(
        Long id,
        String content,
        List<AttemptOptionResponse> options
) {}
