package com.learnclass.assignment;

import java.time.Instant;
import java.math.BigDecimal;

public record AssignmentResponse(Long id, Long classId, String title, String instructions,
                                 AssignmentStatus status, Instant deadline, String attachmentOriginalName,
                                 Long attachmentSize, Instant createdAt, String studentStatus,
                                 OwnSubmission ownSubmission, Instant serverTime, Instant publishedAt) {
    public record OwnSubmission(Long id, String originalFileName, Instant submittedAt, BigDecimal score, String feedback, Instant gradedAt) {}

    static AssignmentResponse from(Assignment assignment) {
        return from(assignment, null, null);
    }

    static AssignmentResponse from(Assignment assignment, String studentStatus, Submission submission) {
        return from(assignment, studentStatus, submission, Instant.now());
    }

    static AssignmentResponse from(Assignment assignment, String studentStatus, Submission submission, Instant serverTime) {
        OwnSubmission own = submission == null ? null : new OwnSubmission(submission.getId(),
                submission.getOriginalFileName(), submission.getSubmittedAt(), submission.getScore(), submission.getFeedback(), submission.getGradedAt());
        return new AssignmentResponse(assignment.getId(), assignment.getClassId(), assignment.getTitle(),
                assignment.getInstructions(), assignment.getStatus(), assignment.getDeadline(),
                assignment.getAttachmentOriginalName(), assignment.getAttachmentSize(), assignment.getCreatedAt(),
                studentStatus, own, serverTime, assignment.getPublishedAt());
    }
}
