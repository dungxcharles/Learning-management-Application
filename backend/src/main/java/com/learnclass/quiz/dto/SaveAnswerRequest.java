package com.learnclass.quiz.dto;

/**
 * QZ-06.01: Payload lưu đáp án cho một câu hỏi trong lượt làm bài — PUT /api/v1/attempts/{attemptId}/answers/{questionId}.
 */
public record SaveAnswerRequest(Long optionId) {}
