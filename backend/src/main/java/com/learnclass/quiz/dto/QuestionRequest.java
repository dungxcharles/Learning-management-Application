package com.learnclass.quiz.dto;

import java.util.List;

/**
 * QZ-02.02 — Một câu hỏi kèm 4 lựa chọn trong request soạn đề (Spec §5.1, QZ-02).
 */
public record QuestionRequest(
        String content,
        List<QuestionOptionRequest> options
) {}
