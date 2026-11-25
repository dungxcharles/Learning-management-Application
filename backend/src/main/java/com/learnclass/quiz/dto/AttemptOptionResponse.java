package com.learnclass.quiz.dto;

import com.learnclass.quiz.QuestionOption;

/**
 * QZ-04 — Lựa chọn trả về trong lúc làm Quiz (tuyệt đối KHÔNG chứa isCorrect).
 */
public record AttemptOptionResponse(
        Long id,
        String content
) {
    public static AttemptOptionResponse from(QuestionOption o) {
        return new AttemptOptionResponse(o.getId(), o.getContent());
    }
}
