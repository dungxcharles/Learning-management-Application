package com.learnclass.quiz;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * QZ-07.02: Ghi nhận thời điểm nhận (receipt timestamp) và theo dõi các yêu cầu lưu/nộp
 * (`PUT /attempts/{id}/answers/{qId}`, `POST /attempts/{id}/submit`) đang xử lý ở backend
 * (Spec §5.2, QZ-07, QZ-10, TC-QZ-07-02).
 *
 * Bảo đảm:
 *  - Handle được mở TRƯỚC khi vào `@Transactional` và đóng trong `finally` SAU khi giao dịch commit/rollback.
 *  - Chỉ các request có `receivedAt <= effectiveEndTime + 5s` (timely) mới chặn tự thu (QZ-07) hoặc mở chi tiết (QZ-10);
 *    request đến trễ sau ân hạn không thể làm đói/chặn luồng tự thu.
 *  - Mỗi request có danh tính riêng (không dùng value equality), an toàn đa luồng với ConcurrentHashMap.compute.
 */
@Component
public class QuizAttemptInFlightTracker {

    public static final Duration GRACE_WINDOW = Duration.ofSeconds(5);

    private final ConcurrentHashMap<Long, Set<TrackedRequest>> byAttempt = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Set<TrackedRequest>> byQuiz = new ConcurrentHashMap<>();

    public static boolean isWithinGraceWindow(Instant receivedAt, Instant effectiveEndTime) {
        if (receivedAt == null || effectiveEndTime == null) {
            return false;
        }
        return !receivedAt.isAfter(effectiveEndTime.plus(GRACE_WINDOW));
    }

    public Handle track(Long attemptId, Instant receivedAt) {
        if (attemptId == null || receivedAt == null) {
            return Handle.NOOP;
        }
        TrackedRequest req = new TrackedRequest(attemptId, receivedAt);
        byAttempt.compute(attemptId, (k, set) -> {
            Set<TrackedRequest> target = (set != null) ? set : ConcurrentHashMap.newKeySet();
            target.add(req);
            return target;
        });
        return new ActiveHandle(req);
    }

    public boolean hasInFlightTimelyRequestForAttempt(Long attemptId, Instant effectiveEndTime) {
        if (attemptId == null || effectiveEndTime == null) {
            return false;
        }
        Set<TrackedRequest> set = byAttempt.get(attemptId);
        if (set == null || set.isEmpty()) {
            return false;
        }
        for (TrackedRequest req : set) {
            if (isWithinGraceWindow(req.receivedAt, effectiveEndTime)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasInFlightTimelyRequestForQuiz(Long quizId, Instant quizDeadline) {
        if (quizId == null || quizDeadline == null) {
            return false;
        }
        Set<TrackedRequest> set = byQuiz.get(quizId);
        if (set == null || set.isEmpty()) {
            return false;
        }
        for (TrackedRequest req : set) {
            if (isWithinGraceWindow(req.receivedAt, quizDeadline)) {
                return true;
            }
        }
        return false;
    }

    public int getInFlightCountForAttempt(Long attemptId) {
        if (attemptId == null) {
            return 0;
        }
        Set<TrackedRequest> set = byAttempt.get(attemptId);
        return set == null ? 0 : set.size();
    }

    public interface Handle extends AutoCloseable {
        Handle NOOP = new Handle() {
            @Override
            public void bindQuizId(Long quizId) {}

            @Override
            public void close() {}
        };

        void bindQuizId(Long quizId);

        @Override
        void close();
    }

    private static final class TrackedRequest {
        final Long attemptId;
        final Instant receivedAt;
        final AtomicReference<Long> quizId = new AtomicReference<>();

        TrackedRequest(Long attemptId, Instant receivedAt) {
            this.attemptId = attemptId;
            this.receivedAt = receivedAt;
        }
    }

    private final class ActiveHandle implements Handle {
        private final TrackedRequest req;
        private final AtomicBoolean closed = new AtomicBoolean(false);

        ActiveHandle(TrackedRequest req) {
            this.req = req;
        }

        @Override
        public void bindQuizId(Long quizId) {
            if (quizId == null || closed.get()) {
                return;
            }
            if (req.quizId.compareAndSet(null, quizId)) {
                if (closed.get()) {
                    return;
                }
                byQuiz.compute(quizId, (k, set) -> {
                    Set<TrackedRequest> target = (set != null) ? set : ConcurrentHashMap.newKeySet();
                    target.add(req);
                    return target;
                });
                if (closed.get()) {
                    removeFromQuiz(quizId);
                }
            }
        }

        @Override
        public void close() {
            if (!closed.compareAndSet(false, true)) {
                return;
            }
            byAttempt.computeIfPresent(req.attemptId, (k, set) -> {
                set.remove(req);
                return set.isEmpty() ? null : set;
            });
            Long boundQuizId = req.quizId.get();
            if (boundQuizId != null) {
                removeFromQuiz(boundQuizId);
            }
        }

        private void removeFromQuiz(Long quizId) {
            byQuiz.computeIfPresent(quizId, (k, set) -> {
                set.remove(req);
                return set.isEmpty() ? null : set;
            });
        }
    }
}
