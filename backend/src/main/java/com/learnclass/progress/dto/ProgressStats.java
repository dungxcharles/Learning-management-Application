package com.learnclass.progress.dto;

import java.math.BigDecimal;

/**
 * LP-03 & LP-04: server-computed completion counts and BigDecimal HALF_UP score statistics.
 * For quizzes, {@code submitted} and {@code graded} are {@code null}.
 * When no student has a finalized score, {@code average}, {@code max}, and {@code min} are {@code null}.
 */
public record ProgressStats(
        int eligible,
        int completed,
        int incomplete,
        Integer submitted,
        Integer graded,
        BigDecimal average,
        BigDecimal max,
        BigDecimal min
) {}
