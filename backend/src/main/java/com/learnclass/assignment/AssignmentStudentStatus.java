package com.learnclass.assignment;

import com.learnclass.common.EligibilityPolicy;

import java.time.Instant;

/** Status is based on server time and class membership, not the browser clock. */
public final class AssignmentStudentStatus {
    private AssignmentStudentStatus() {}

    public static String resolve(Instant joinedAt, Instant deadline, Instant now, Submission submission, boolean onTimeProcessing) {
        if (submission != null) return submission.getScore() == null ? "SUBMITTED" : "GRADED";
        // CL-06.04: dùng chung tiêu chí §5.5 (EligibilityPolicy) — vào lớp sau hạn không bị tính thiếu.
        if (deadline == null || joinedAt == null || !EligibilityPolicy.isEligible(joinedAt, deadline)) return null;
        if (onTimeProcessing) return "PROCESSING";
        return now.isAfter(deadline) ? "MISSING" : "NOT_SUBMITTED";
    }
}
