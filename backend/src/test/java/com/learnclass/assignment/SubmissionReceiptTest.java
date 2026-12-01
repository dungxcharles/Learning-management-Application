package com.learnclass.assignment;

import com.learnclass.common.BusinessException;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.*;

class SubmissionReceiptTest {
    private final Instant deadline = Instant.parse("2026-12-30T14:30:00Z");

    @Test
    void serverClockCapturesCompleteFileTime() {
        Clock clock = Clock.fixed(deadline, ZoneOffset.UTC);
        SubmissionReceipt receipt = SubmissionReceipt.capture(clock);
        assertEquals(deadline, receipt.receivedAt());
        assertDoesNotThrow(() -> receipt.requireOnTime(deadline));
    }

    @Test
    void receiptAfterDeadlineIsRejectedEvenAtFractionalSecond() {
        SubmissionReceipt late = new SubmissionReceipt(deadline.plusNanos(1));
        BusinessException error = assertThrows(BusinessException.class, () -> late.requireOnTime(deadline));
        assertEquals(400, error.status());
        assertEquals("DEADLINE_EXCEEDED", error.errorCode());
        assertDoesNotThrow(() -> new SubmissionReceipt(deadline.minusNanos(1)).requireOnTime(deadline));
    }

    @Test
    void databasePrecisionRoundingPreservesStrictDeadlineBoundary() {
        assertEquals(deadline, SubmissionReceipt.capture(Clock.fixed(deadline.minusNanos(1), ZoneOffset.UTC)).receivedAt());
        assertThrows(BusinessException.class, () -> SubmissionReceipt.capture(Clock.fixed(deadline.plusNanos(1), ZoneOffset.UTC)).requireOnTime(deadline));
    }
}
