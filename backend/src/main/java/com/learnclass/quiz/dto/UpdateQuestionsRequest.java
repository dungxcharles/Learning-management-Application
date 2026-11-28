package com.learnclass.quiz.dto;

import java.util.List;

/**
 * QZ-02.02 — Request cập nhật toàn bộ danh sách câu hỏi của Quiz (PUT /api/v1/quizzes/{id}/questions).
 */
public record UpdateQuestionsRequest(
        List<QuestionRequest> questions
) {}
