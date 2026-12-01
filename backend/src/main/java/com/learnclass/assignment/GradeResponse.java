package com.learnclass.assignment;

import java.math.BigDecimal;
import java.time.Instant;

public record GradeResponse(Long submissionId, BigDecimal score, String feedback, Instant gradedAt) {}
