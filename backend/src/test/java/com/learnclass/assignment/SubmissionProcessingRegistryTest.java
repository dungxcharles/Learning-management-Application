package com.learnclass.assignment;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubmissionProcessingRegistryTest {
    @Test
    void tracksEachAttemptUntilFinishedAndOnlyCountsOnTimeRequests() throws Exception {
        SubmissionProcessingRegistry registry = new SubmissionProcessingRegistry();
        Instant deadline = Instant.parse("2026-12-30T14:30:00Z");
        AutoCloseable late = registry.register(1, 2, new SubmissionReceipt(deadline.plusNanos(1)));
        assertFalse(registry.hasOnTime(1, 2, deadline));
        AutoCloseable first = registry.register(1, 2, new SubmissionReceipt(deadline));
        AutoCloseable second = registry.register(1, 2, new SubmissionReceipt(deadline.minusSeconds(1)));
        assertTrue(registry.hasOnTime(1, 2, deadline));
        assertFalse(registry.hasOnTime(1, 3, deadline));
        first.close();
        assertTrue(registry.hasOnTime(1, 2, deadline));
        second.close();
        assertFalse(registry.hasOnTime(1, 2, deadline));
        late.close();
        assertFalse(registry.hasOnTime(1, 2, deadline));
    }

    @Test void arrivalIsCapturedWithoutWaitingForTheSameGradingGate() throws Exception {
        SubmissionProcessingRegistry registry = new SubmissionProcessingRegistry();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch gradingEntered = new CountDownLatch(1), release = new CountDownLatch(1);
        Instant deadline = Instant.parse("2026-12-30T14:30:00Z");
        SubmissionClock clock = mock(SubmissionClock.class);
        when(clock.capture()).thenReturn(new SubmissionReceipt(deadline));
        try {
            Future<?> grading = pool.submit(() -> registry.withGradingGate(1, 2, () -> {
                gradingEntered.countDown();
                try { assertTrue(release.await(10, TimeUnit.SECONDS)); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new AssertionError(ex); }
                return registry.hasOnTime(1, 2, deadline);
            }));
            assertTrue(gradingEntered.await(5, TimeUnit.SECONDS));
            Future<SubmissionProcessingRegistry.Received> same = pool.submit(() -> registry.captureAndRegister(1, 2, clock));
            try (var received = same.get(3, TimeUnit.SECONDS)) {
                assertEquals(deadline, received.receipt().receivedAt());
                assertTrue(registry.hasOnTime(1, 2, deadline));
                release.countDown();
                assertEquals(Boolean.TRUE, grading.get(5, TimeUnit.SECONDS));
            }
        } finally { release.countDown(); pool.shutdownNow(); }
    }

    @Test void gradingTreatsArrivalWhoseTimestampIsBeingCapturedAsPending() throws Exception {
        SubmissionProcessingRegistry registry = new SubmissionProcessingRegistry();
        SubmissionClock clock = mock(SubmissionClock.class);
        Instant deadline = Instant.parse("2026-12-30T14:30:00Z");
        CountDownLatch started = new CountDownLatch(1), release = new CountDownLatch(1);
        when(clock.capture()).thenAnswer(invocation -> {
            started.countDown(); assertTrue(release.await(5, TimeUnit.SECONDS));
            return new SubmissionReceipt(deadline);
        });
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<SubmissionProcessingRegistry.Received> arriving = pool.submit(() -> registry.captureAndRegister(1, 2, clock));
            assertTrue(started.await(5, TimeUnit.SECONDS));
            assertTrue(registry.hasOnTime(1, 2, deadline));
            release.countDown();
            try (var received = arriving.get(5, TimeUnit.SECONDS)) { assertEquals(deadline, received.receipt().receivedAt()); }
            assertFalse(registry.hasOnTime(1, 2, deadline));
        } finally { release.countDown(); pool.shutdownNow(); }
    }
}
