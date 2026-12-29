package com.learnclass.common;

import java.time.Instant;

/** KT-008: hạn nộp chỉ nhận năm 1–9999 (UTC); ngoài khoảng này PostgreSQL hoặc giao diện không biểu diễn được. */
public final class DeadlineRange {

    public static final String MESSAGE = "Năm của hạn nộp phải từ 1 đến 9999";

    private static final Instant MIN = Instant.parse("0001-01-01T00:00:00Z");
    private static final Instant END = Instant.parse("+10000-01-01T00:00:00Z");

    private DeadlineRange() {}

    public static boolean isOutside(Instant deadline) {
        return deadline != null && (deadline.isBefore(MIN) || !deadline.isBefore(END));
    }
}
