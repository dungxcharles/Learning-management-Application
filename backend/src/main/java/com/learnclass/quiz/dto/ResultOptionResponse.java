package com.learnclass.quiz.dto;

/**
 * QZ-10.03: Chi tiết một lựa chọn trong bảng rà soát kết quả Quiz (chỉ trả khi `detailsUnlocked = true`).
 */
public record ResultOptionResponse(
        Long id,
        String content,
        boolean isCorrect
) {}
