package com.learnclass.quiz.dto;

import java.util.List;

/**
 * QZ-10.03: Chi tiết từng câu hỏi, lựa chọn của Student và đáp án đúng trong bảng rà soát kết quả Quiz.
 */
public record ResultQuestionResponse(
        Long id,
        String content,
        Long selectedOptionId,
        Long correctOptionId,
        boolean correct,
        List<ResultOptionResponse> options
) {}
