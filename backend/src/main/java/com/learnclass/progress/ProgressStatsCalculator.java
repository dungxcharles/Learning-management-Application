package com.learnclass.progress;

import com.learnclass.progress.dto.AssignmentProgressResponse;
import com.learnclass.progress.dto.ProgressStats;
import com.learnclass.quiz.dto.QuizProgressResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Single server-side source of truth for LP-03 completion counts and LP-04 score statistics.
 *
 * <ul>
 *   <li>Quiz completion counts only {@code SUBMITTED} attempts (excludes {@code IN_PROGRESS} / pending auto-submit).</li>
 *   <li>Assignment completion counts persisted submissions ({@code SUBMITTED} + {@code GRADED});
 *       in-flight first uploads ({@code PROCESSING}) are excluded until persisted.</li>
 *   <li>Score statistics ({@code average}, {@code max}, {@code min}) include only finalized scores
 *       (including {@code 0.00}), use {@link BigDecimal} with {@link RoundingMode#HALF_UP} to 2 decimals,
 *       and return {@code null} when the scored set is empty.</li>
 * </ul>
 */
public final class ProgressStatsCalculator {

    private ProgressStatsCalculator() {}

    public static ProgressStats forQuiz(List<QuizProgressResponse.Student> students) {
        List<QuizProgressResponse.Student> rows = students == null ? List.of() : students;
        int eligible = rows.size();
        int completed = 0;
        List<BigDecimal> scores = new ArrayList<>();
        for (QuizProgressResponse.Student row : rows) {
            if ("SUBMITTED".equals(row.status())) {
                completed++;
                if (row.score() != null) {
                    scores.add(row.score());
                }
            }
        }
        ScoreSummary summary = summarizeScores(scores);
        return new ProgressStats(
                eligible,
                completed,
                eligible - completed,
                null,
                null,
                summary.average(),
                summary.max(),
                summary.min()
        );
    }

    public static ProgressStats forAssignment(List<AssignmentProgressResponse.Student> students) {
        List<AssignmentProgressResponse.Student> rows = students == null ? List.of() : students;
        int eligible = rows.size();
        int submitted = 0;
        int graded = 0;
        List<BigDecimal> scores = new ArrayList<>();
        for (AssignmentProgressResponse.Student row : rows) {
            if ("SUBMITTED".equals(row.status())) {
                submitted++;
            } else if ("GRADED".equals(row.status())) {
                submitted++;
                graded++;
                if (row.score() != null) {
                    scores.add(row.score());
                }
            }
        }
        ScoreSummary summary = summarizeScores(scores);
        return new ProgressStats(
                eligible,
                submitted,
                eligible - submitted,
                submitted,
                graded,
                summary.average(),
                summary.max(),
                summary.min()
        );
    }

    public record ScoreSummary(BigDecimal average, BigDecimal max, BigDecimal min) {}

    public static ScoreSummary summarizeScores(List<BigDecimal> scores) {
        if (scores == null || scores.isEmpty()) {
            return new ScoreSummary(null, null, null);
        }
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal min = null;
        BigDecimal max = null;
        int count = 0;
        for (BigDecimal score : scores) {
            if (score == null) {
                continue;
            }
            sum = sum.add(score);
            if (min == null || score.compareTo(min) < 0) {
                min = score;
            }
            if (max == null || score.compareTo(max) > 0) {
                max = score;
            }
            count++;
        }
        if (count == 0) {
            return new ScoreSummary(null, null, null);
        }
        BigDecimal average = sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        return new ScoreSummary(
                average,
                max.setScale(2, RoundingMode.HALF_UP),
                min.setScale(2, RoundingMode.HALF_UP)
        );
    }
}
