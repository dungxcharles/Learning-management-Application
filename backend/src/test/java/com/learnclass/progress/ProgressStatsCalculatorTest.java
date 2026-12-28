package com.learnclass.progress;

import com.learnclass.progress.dto.AssignmentProgressResponse;
import com.learnclass.progress.dto.ProgressStats;
import com.learnclass.quiz.dto.QuizProgressResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProgressStatsCalculatorTest {

    private static final Instant T = Instant.parse("2026-12-27T10:00:00Z");

    private static QuizProgressResponse.Student quizStudent(long id, String status, BigDecimal score) {
        return new QuizProgressResponse.Student(
                id, "q" + id, "Quiz Student " + id, T, status,
                "SUBMITTED".equals(status) || "IN_PROGRESS".equals(status) ? id * 10 : null,
                score, T, "SUBMITTED".equals(status) ? T : null);
    }

    private static AssignmentProgressResponse.Student assignmentStudent(long id, String status, boolean processing, BigDecimal score) {
        boolean hasSub = "SUBMITTED".equals(status) || "GRADED".equals(status);
        return new AssignmentProgressResponse.Student(
                id, "a" + id, "Assignment Student " + id, T, status,
                hasSub ? id * 10 : null, hasSub ? T : null, processing,
                score, null, "GRADED".equals(status) ? T : null);
    }

    @Test
    void summarizeScoresUsesBigDecimalHalfUpAndPreservesZeroAndEmptyNull() {
        var quizPair = ProgressStatsCalculator.summarizeScores(List.of(BigDecimal.ZERO, new BigDecimal("6.67")));
        assertEquals(new BigDecimal("3.34"), quizPair.average());
        assertEquals(new BigDecimal("6.67"), quizPair.max());
        assertEquals(new BigDecimal("0.00"), quizPair.min());

        var asgPair = ProgressStatsCalculator.summarizeScores(List.of(BigDecimal.ZERO, new BigDecimal("8")));
        assertEquals(new BigDecimal("4.00"), asgPair.average());
        assertEquals(new BigDecimal("8.00"), asgPair.max());
        assertEquals(new BigDecimal("0.00"), asgPair.min());

        // Exact .005 boundary: (3.33 + 3.34) / 2 = 3.335 -> HALF_UP = 3.34
        var exactHalf = ProgressStatsCalculator.summarizeScores(List.of(new BigDecimal("3.33"), new BigDecimal("3.34")));
        assertEquals(new BigDecimal("3.34"), exactHalf.average());
        assertEquals(new BigDecimal("3.34"), exactHalf.max());
        assertEquals(new BigDecimal("3.33"), exactHalf.min());

        // Repeating decimal: (1.00 + 1.01 + 1.01) / 3 = 1.00666... -> 1.01
        var repeating = ProgressStatsCalculator.summarizeScores(List.of(
                new BigDecimal("1.00"), new BigDecimal("1.01"), new BigDecimal("1.01")));
        assertEquals(new BigDecimal("1.01"), repeating.average());
        assertEquals(new BigDecimal("1.01"), repeating.max());
        assertEquals(new BigDecimal("1.00"), repeating.min());

        // Single zero score must remain 0.00, never null
        var singleZero = ProgressStatsCalculator.summarizeScores(List.of(BigDecimal.ZERO));
        assertEquals(new BigDecimal("0.00"), singleZero.average());
        assertEquals(new BigDecimal("0.00"), singleZero.max());
        assertEquals(new BigDecimal("0.00"), singleZero.min());

        // Empty scored set returns null for all three metrics
        var empty = ProgressStatsCalculator.summarizeScores(List.of());
        assertNull(empty.average());
        assertNull(empty.max());
        assertNull(empty.min());
    }

    @Test
    void forQuizCountsOnlySubmittedAndExcludesNonSubmittedFromScoreStats() {
        ProgressStats stats = ProgressStatsCalculator.forQuiz(List.of(
                quizStudent(1, "SUBMITTED", new BigDecimal("0.00")),
                quizStudent(2, "SUBMITTED", new BigDecimal("6.67")),
                quizStudent(3, "IN_PROGRESS", null),
                quizStudent(4, "NOT_STARTED", null),
                quizStudent(5, "EXPIRED", null)
        ));
        assertEquals(5, stats.eligible());
        assertEquals(2, stats.completed());
        assertEquals(3, stats.incomplete());
        assertNull(stats.submitted());
        assertNull(stats.graded());
        assertEquals(new BigDecimal("3.34"), stats.average());
        assertEquals(new BigDecimal("6.67"), stats.max());
        assertEquals(new BigDecimal("0.00"), stats.min());

        ProgressStats unscored = ProgressStatsCalculator.forQuiz(List.of(
                quizStudent(1, "IN_PROGRESS", null),
                quizStudent(2, "NOT_STARTED", null)
        ));
        assertEquals(2, unscored.eligible());
        assertEquals(0, unscored.completed());
        assertEquals(2, unscored.incomplete());
        assertNull(unscored.submitted());
        assertNull(unscored.graded());
        assertNull(unscored.average());
        assertNull(unscored.max());
        assertNull(unscored.min());

        ProgressStats emptyRoster = ProgressStatsCalculator.forQuiz(List.of());
        assertEquals(0, emptyRoster.eligible());
        assertEquals(0, emptyRoster.completed());
        assertEquals(0, emptyRoster.incomplete());
        assertNull(emptyRoster.average());
    }

    @Test
    void forAssignmentExcludesProcessingFromCompletionAndExcludesUngradedFromScores() {
        ProgressStats stats = ProgressStatsCalculator.forAssignment(List.of(
                assignmentStudent(1, "GRADED", false, new BigDecimal("0.00")),
                assignmentStudent(2, "GRADED", false, new BigDecimal("8.00")),
                assignmentStudent(3, "SUBMITTED", false, null),
                assignmentStudent(4, "PROCESSING", true, null),
                assignmentStudent(5, "NOT_SUBMITTED", false, null),
                assignmentStudent(6, "MISSING", false, null)
        ));
        assertEquals(6, stats.eligible());
        assertEquals(3, stats.completed());
        assertEquals(3, stats.incomplete());
        assertEquals(3, stats.submitted());
        assertEquals(2, stats.graded());
        assertEquals(new BigDecimal("4.00"), stats.average());
        assertEquals(new BigDecimal("8.00"), stats.max());
        assertEquals(new BigDecimal("0.00"), stats.min());

        ProgressStats ungradedOnly = ProgressStatsCalculator.forAssignment(List.of(
                assignmentStudent(1, "SUBMITTED", false, null),
                assignmentStudent(2, "PROCESSING", true, null),
                assignmentStudent(3, "MISSING", false, null)
        ));
        assertEquals(3, ungradedOnly.eligible());
        assertEquals(1, ungradedOnly.completed());
        assertEquals(2, ungradedOnly.incomplete());
        assertEquals(1, ungradedOnly.submitted());
        assertEquals(0, ungradedOnly.graded());
        assertNull(ungradedOnly.average());
        assertNull(ungradedOnly.max());
        assertNull(ungradedOnly.min());

        ProgressStats emptyRoster = ProgressStatsCalculator.forAssignment(List.of());
        assertEquals(0, emptyRoster.eligible());
        assertEquals(0, emptyRoster.completed());
        assertEquals(0, emptyRoster.incomplete());
        assertEquals(0, emptyRoster.submitted());
        assertEquals(0, emptyRoster.graded());
        assertNull(emptyRoster.average());
    }
}
