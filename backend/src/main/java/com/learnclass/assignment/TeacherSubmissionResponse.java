package com.learnclass.assignment;

import java.time.Instant;
import java.math.BigDecimal;

/** Public teacher-facing metadata; physical storage paths stay on the server. */
public record TeacherSubmissionResponse(Long id, String username, String displayName, Instant joinedAt,
                                        String status, Long submissionId, String filename, Instant submittedAt,
                                        boolean onTimeProcessing, BigDecimal score, String feedback, Instant gradedAt,
                                        String fileVersion) {}
