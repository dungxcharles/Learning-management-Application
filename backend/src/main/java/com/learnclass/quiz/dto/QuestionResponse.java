package com.learnclass.quiz.dto;

import com.learnclass.quiz.Question;
import com.learnclass.quiz.QuestionOption;

import java.util.List;

/**
 * QZ-02 — Response câu hỏi kèm danh sách lựa chọn dành cho Teacher soạn đề.
 */
public record QuestionResponse(
        Long id,
        String content,
        int orderIndex,
        List<QuestionOptionResponse> options
) {
    public static QuestionResponse from(Question q, List<QuestionOption> opts) {
        return new QuestionResponse(
                q.getId(),
                q.getContent(),
                q.getOrderIndex(),
                opts.stream().map(QuestionOptionResponse::from).toList()
        );
    }
}
