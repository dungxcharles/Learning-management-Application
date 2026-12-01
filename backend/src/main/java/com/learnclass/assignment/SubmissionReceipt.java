package com.learnclass.assignment;

import com.learnclass.common.BusinessException;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Server timestamp captured after the multipart resolver has received the complete request. */
record SubmissionReceipt(Instant receivedAt) {
    SubmissionReceipt {
        Objects.requireNonNull(receivedAt);
    }

    static SubmissionReceipt capture(Clock serverClock) {
        Instant now = serverClock.instant();
        Instant micros = now.truncatedTo(ChronoUnit.MICROS);
        // PostgreSQL stores microseconds. Round up, preserving the <= deadline decision
        // even when receipt occurs a fraction of a microsecond after the deadline.
        return new SubmissionReceipt(now.equals(micros) ? now : micros.plus(1, ChronoUnit.MICROS));
    }

    void requireOnTime(Instant deadline) {
        if (deadline == null || receivedAt.isAfter(deadline)) {
            throw new BusinessException(400, "DEADLINE_EXCEEDED", "Hạn nộp bài đã qua");
        }
    }
}
