package com.learnclass.assignment;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks requests until their database transaction completes, including concurrent attempts. */
@Component
public class SubmissionProcessingRegistry {
    private record Key(long assignmentId, long studentId) {}
    private static final class Gate { int users; }
    private final Map<Key, Map<Object, Instant>> pending = new HashMap<>();
    private final ConcurrentHashMap<Key, Gate> gates = new ConcurrentHashMap<>();

    public interface Registration extends AutoCloseable { @Override void close(); }
    record Received(SubmissionReceipt receipt, Registration registration) implements AutoCloseable {
        @Override public void close() { registration.close(); }
    }

    Received captureAndRegister(long assignmentId, long studentId, SubmissionClock clock) {
        Key key = new Key(assignmentId, studentId);
        Object token = new Object();
        // Publish an arrival marker first; grading treats an as-yet-uncaptured arrival
        // as potentially on time. Neither timestamp capture nor registration waits for
        // the grading gate, which may be held across a database transaction.
        synchronized (this) {
            pending.computeIfAbsent(key, ignored -> new HashMap<>()).put(token, null);
        }
        try {
            SubmissionReceipt receipt = clock.capture();
            synchronized (this) { pending.get(key).put(token, receipt.receivedAt()); }
            return new Received(receipt, () -> finish(key, token));
        } catch (RuntimeException | Error ex) {
            finish(key, token);
            throw ex;
        }
    }

    <T> T withGradingGate(long assignmentId, long studentId, Supplier<T> action) {
        return withGate(new Key(assignmentId, studentId), action);
    }

    private <T> T withGate(Key key, Supplier<T> action) {
        Gate gate = gates.compute(key, (ignored, existing) -> {
            Gate selected = existing == null ? new Gate() : existing;
            selected.users++;
            return selected;
        });
        try {
            synchronized (gate) { return action.get(); }
        } finally {
            gates.compute(key, (ignored, existing) -> --existing.users == 0 ? null : existing);
        }
    }

    synchronized Registration register(long assignmentId, long studentId, SubmissionReceipt receipt) {
        Key key = new Key(assignmentId, studentId);
        Object token = new Object();
        pending.computeIfAbsent(key, ignored -> new HashMap<>()).put(token, receipt.receivedAt());
        return () -> finish(key, token);
    }

    public synchronized Registration registerAt(long assignmentId, long studentId, Instant receivedAt) {
        return register(assignmentId, studentId, new SubmissionReceipt(receivedAt));
    }

    public synchronized boolean hasOnTime(long assignmentId, long studentId, Instant deadline) {
        if (deadline == null) return false;
        Map<Object, Instant> attempts = pending.get(new Key(assignmentId, studentId));
        return attempts != null && attempts.values().stream().anyMatch(time -> time == null || !time.isAfter(deadline));
    }

    private synchronized void finish(Key key, Object token) {
        Map<Object, Instant> attempts = pending.get(key);
        if (attempts == null) return;
        attempts.remove(token);
        if (attempts.isEmpty()) pending.remove(key);
    }
}
