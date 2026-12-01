package com.learnclass.assignment;

import java.math.BigDecimal;

public record GradeRequest(String fileVersion, BigDecimal score, String feedback) {}
