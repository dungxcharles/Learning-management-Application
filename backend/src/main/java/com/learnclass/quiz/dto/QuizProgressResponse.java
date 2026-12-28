package com.learnclass.quiz.dto;

import com.learnclass.progress.dto.ProgressStats;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** LP-01/LP-03/LP-04: current eligible roster + server stats; no question answers or user credentials. */
public record QuizProgressResponse(Item item, Instant serverTime, ProgressStats stats, List<Student> students) {
    public record Item(Long id, Long classId, String title, String type, Instant deadline) {}
    public record Student(Long studentId, String username, String displayName, Instant joinedAt,
                          String status, Long attemptId, BigDecimal score,
                          Instant effectiveEndTime, Instant submittedAt) {}
}
