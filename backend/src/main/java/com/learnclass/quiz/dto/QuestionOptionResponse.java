package com.learnclass.quiz.dto;

import com.learnclass.quiz.QuestionOption;

/**
 * QZ-02 — Response lựa chọn câu hỏi dành cho Teacher soạn đề (có isCorrect).
 */
public record QuestionOptionResponse(
        Long id,
        String content,
        boolean isCorrect
) {
    public static QuestionOptionResponse from(QuestionOption o) {
        return new QuestionOptionResponse(o.getId(), o.getContent(), o.isCorrect());
    }
}
