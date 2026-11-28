package com.learnclass.quiz.dto;

import java.util.List;

/**
 * QZ-08.01: Ảnh chụp toàn bộ bộ đáp án đang hiện trên màn hình tại lúc Student xác nhận nộp bài
 * (`POST /api/v1/attempts/{attemptId}/submit`, Spec QZ-08).
 *
 * Quy ước biểu diễn câu bỏ trống:
 *  - `answers` bắt buộc khác null (gửi mảng rỗng `[]` nếu bỏ trống toàn bộ đề).
 *  - Câu bỏ trống có thể không xuất hiện trong `answers` HOẶC có `optionId = null`.
 *  - Mọi câu hỏi của đề không có `optionId` khác null trong snapshot này đều được tính là bỏ trống (0 điểm).
 */
public record SubmitAttemptRequest(List<AnswerItem> answers) {

    public record AnswerItem(Long questionId, Long optionId) {}
}
