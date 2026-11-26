package com.learnclass.quiz.dto;

import java.time.Instant;

/**
 * QZ-06.01: Phản hồi xác nhận lưu đáp án theo câu hỏi — kèm thời điểm server UTC (`savedAt`).
 */
public record SaveAnswerResponse(
        Long attemptId,
        Long questionId,
        Long optionId,
        Instant savedAt
) {}
