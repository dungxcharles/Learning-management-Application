package com.learnclass.progress.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * LP-02/LP-03/LP-04: current eligible Assignment roster + server stats; shares submission & grading source with AS-06/07/08.
 * Never exposes physical storage paths or user credentials.
 */
public record AssignmentProgressResponse(Item item, Instant serverTime, ProgressStats stats, List<Student> students) {
    public record Item(Long id, Long classId, String title, String type, Instant deadline) {}

    public record Student(
            Long studentId,
            String username,
            String displayName,
            Instant joinedAt,
            String status,
            Long submissionId,
            Instant submittedAt,
            boolean onTimeProcessing,
            BigDecimal score,
            String feedback,
            Instant gradedAt
    ) {}
}
