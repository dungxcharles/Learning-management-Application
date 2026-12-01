package com.learnclass.assignment;

import java.time.Instant;

/** Status is based on server time and class membership, not the browser clock. */
final class AssignmentStudentStatus {
    private AssignmentStudentStatus() {}

    static String resolve(Instant joinedAt, Instant deadline, Instant now, Submission submission, boolean onTimeProcessing) {
        if (submission != null) return submission.getScore() == null ? "SUBMITTED" : "GRADED";
        if (deadline == null || joinedAt == null || joinedAt.isAfter(deadline)) return null;
        if (onTimeProcessing) return "PROCESSING";
        return now.isAfter(deadline) ? "MISSING" : "NOT_SUBMITTED";
    }
}
