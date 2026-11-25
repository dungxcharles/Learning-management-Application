package com.learnclass.quiz.dto;

/**
 * QZ-02.02 — Một lựa chọn trả lời trong request soạn câu hỏi (Spec §5.1, QZ-02).
 */
public record QuestionOptionRequest(
        String content,
        Boolean isCorrect
) {}
