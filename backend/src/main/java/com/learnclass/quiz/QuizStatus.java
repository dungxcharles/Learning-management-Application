package com.learnclass.quiz;

/**
 * Trạng thái phát hành của Quiz — Spec §7.4 (QZ-01), §8.2.
 * DRAFT -> PUBLISHED (một chiều, không quay lại DRAFT).
 */
public enum QuizStatus {
    DRAFT,
    PUBLISHED
}
