package com.learnclass.quiz.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** LP-01: current eligible roster; no question answers or user credentials. */
public record QuizProgressResponse(Item item, Instant serverTime, List<Student> students) {
    public record Item(Long id, Long classId, String title, String type, Instant deadline) {}
    public record Student(Long studentId, String username, String displayName, Instant joinedAt,
                          String status, Long attemptId, BigDecimal score,
                          Instant effectiveEndTime, Instant submittedAt) {}
}
