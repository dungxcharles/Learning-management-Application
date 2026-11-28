package com.learnclass.quiz;

/**
 * Trạng thái của một lượt làm Quiz — Spec §8.1, §8.2.
 * IN_PROGRESS -> SUBMITTED (một chiều, không mở lại).
 */
public enum QuizAttemptStatus {
    IN_PROGRESS,
    SUBMITTED
}
