package com.learnclass.quiz;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * QZ-07.03 & QZ-07.04: Logic kiểm điều kiện và chốt tự thu dùng chung cho cả `@Scheduled` job
 * và các API đọc Attempt (Spec §5.2, QZ-07, AC-QZ-07, §11.8, TC-QZ-07-02, TC-QZ-08-02, TC-QZ-09-01).
 *
 * Một Attempt chỉ đủ điều kiện tự thu khi thỏa ĐỒNG THỜI 3 điều kiện:
 *  1. Trạng thái hiện tại là `IN_PROGRESS` (chưa `SUBMITTED`).
 *  2. Đồng hồ server đã vượt hẳn cửa sổ ân hạn (`serverNow > effectiveEndTime + 5 giây`).
 *  3. Không còn bất kỳ request lưu/nộp đến đúng hạn (`receivedAt <= effectiveEndTime + 5 giây`)
 *     nào của Attempt đó đang xử lý trong `QuizAttemptInFlightTracker`.
 *
 * Khi chốt tự thu (`tryAutoSubmitAttempt`):
 *  - Chạy trong giao dịch `REQUIRES_NEW` độc lập (an toàn khi gọi từ read-only API hoặc rollback outer tx).
 *  - Khóa dòng `quiz_attempt` bằng `PESSIMISTIC_WRITE` rồi KIỂM LẠI `evaluateEligibility` dưới khóa
 *    để bảo đảm mỗi Attempt chỉ chốt tối đa một lần, không ghi đè nộp thủ công đồng thời.
 *  - Chấm điểm từ bộ `quiz_answer` đã autosave trên Server qua `QuizScoringService.scorePersistedAttempt`.
 *  - Chuyển `SUBMITTED`, ghi `submitTime = effectiveEndTime` và `score`.
 */
@Service
public class QuizAutoSubmitService {

    private static final Logger log = LoggerFactory.getLogger(QuizAutoSubmitService.class);

    public enum EligibilityStatus {
        ELIGIBLE,
        ALREADY_SUBMITTED,
        STILL_WITHIN_GRACE_WINDOW,
        TIMELY_REQUEST_IN_FLIGHT
    }

    public record AutoSubmitOutcome(QuizAttempt attempt, boolean newlyAutoSubmitted) {}

    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAttemptInFlightTracker inFlightTracker;
    private final QuizScoringService quizScoringService;
    private final TransactionTemplate requiresNewTx;

    public QuizAutoSubmitService(QuizAttemptRepository quizAttemptRepository,
                                 QuizAttemptInFlightTracker inFlightTracker,
                                 QuizScoringService quizScoringService,
                                 PlatformTransactionManager transactionManager) {
        this.quizAttemptRepository = quizAttemptRepository;
        this.inFlightTracker = inFlightTracker;
        this.quizScoringService = quizScoringService;
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.requiresNewTx = tx;
    }

    /**
     * Điểm kiểm điều kiện tự thu duy nhất dùng chung giữa job định kỳ và đường đọc API.
     */
    public EligibilityStatus evaluateEligibility(QuizAttempt attempt, Instant serverNow) {
        if (attempt == null || attempt.getStatus() != QuizAttemptStatus.IN_PROGRESS) {
            return EligibilityStatus.ALREADY_SUBMITTED;
        }
        if (serverNow == null
                || attempt.getEffectiveEndTime() == null
                || QuizAttemptInFlightTracker.isWithinGraceWindow(serverNow, attempt.getEffectiveEndTime())) {
            return EligibilityStatus.STILL_WITHIN_GRACE_WINDOW;
        }
        if (inFlightTracker.hasInFlightTimelyRequestForAttempt(attempt.getId(), attempt.getEffectiveEndTime())) {
            return EligibilityStatus.TIMELY_REQUEST_IN_FLIGHT;
        }
        return EligibilityStatus.ELIGIBLE;
    }

    public boolean isEligibleForAutoSubmit(QuizAttempt attempt, Instant serverNow) {
        return evaluateEligibility(attempt, serverNow) == EligibilityStatus.ELIGIBLE;
    }

    /**
     * Truy vấn danh sách Attempt quá hạn + qua ân hạn cho `@Scheduled` job, lọc qua đúng `evaluateEligibility`.
     */
    public List<QuizAttempt> findEligibleAttemptsForJob(Instant serverNow) {
        if (serverNow == null) {
            return List.of();
        }
        Instant graceCutoff = serverNow.minus(QuizAttemptInFlightTracker.GRACE_WINDOW);
        return quizAttemptRepository.findExpiredOpenAttempts(QuizAttemptStatus.IN_PROGRESS, graceCutoff)
                .stream()
                .filter(attempt -> isEligibleForAutoSubmit(attempt, serverNow))
                .toList();
    }

    /**
     * Kiểm điều kiện tự thu cho đường đọc API (lazy-read) dùng đúng cùng logic `evaluateEligibility`.
     */
    public boolean isEligibleForReadTriggeredAutoSubmit(QuizAttempt attempt, Instant serverNow) {
        return isEligibleForAutoSubmit(attempt, serverNow);
    }

    /**
     * QZ-07.04: Khóa Attempt bằng `PESSIMISTIC_WRITE`, kiểm lại điều kiện dưới khóa, chấm bộ đáp án
     * đã autosave qua `QuizScoringService.scorePersistedAttempt`, chuyển `SUBMITTED` với
     * `submitTime = effectiveEndTime` trong giao dịch `REQUIRES_NEW`.
     */
    public AutoSubmitOutcome tryAutoSubmitAttempt(Long attemptId, Instant serverNow) {
        if (attemptId == null || serverNow == null) {
            return new AutoSubmitOutcome(null, false);
        }
        return requiresNewTx.execute(status -> {
            QuizAttempt locked = quizAttemptRepository.lockById(attemptId).orElse(null);
            if (locked == null) {
                return new AutoSubmitOutcome(null, false);
            }
            if (evaluateEligibility(locked, serverNow) != EligibilityStatus.ELIGIBLE) {
                return new AutoSubmitOutcome(locked, false);
            }
            QuizScoringService.ScoreResult scoreResult =
                    quizScoringService.scorePersistedAttempt(locked.getQuizId(), locked.getId());
            locked.setStatus(QuizAttemptStatus.SUBMITTED);
            locked.setSubmitTime(locked.getEffectiveEndTime());
            locked.setScore(scoreResult.score());
            QuizAttempt saved = quizAttemptRepository.saveAndFlush(locked);
            return new AutoSubmitOutcome(saved, true);
        });
    }

    /**
     * Quét và tự thu toàn bộ Attempt đủ điều kiện tại mốc `serverNow`; mỗi Attempt chạy giao dịch riêng
     * và được cô lập ngoại lệ để lỗi ở 1 Attempt không làm ngắt phần còn lại của chu kỳ quét.
     */
    public int autoSubmitAllEligible(Instant serverNow) {
        List<QuizAttempt> candidates = findEligibleAttemptsForJob(serverNow);
        int submittedCount = 0;
        for (QuizAttempt candidate : candidates) {
            try {
                AutoSubmitOutcome outcome = tryAutoSubmitAttempt(candidate.getId(), serverNow);
                if (outcome != null && outcome.newlyAutoSubmitted()) {
                    submittedCount++;
                }
            } catch (RuntimeException ex) {
                log.error("Không thể tự thu quiz_attempt id={} (quizId={}): {}",
                        candidate.getId(), candidate.getQuizId(), ex.getMessage(), ex);
            }
        }
        return submittedCount;
    }

    /**
     * Spec §11.8: Job định kỳ mỗi phút tự thu các Attempt quá `Effective End Time + 5 giây`
     * và đã xử lý xong mọi request đến đúng hạn (áp dụng cả khi Student đóng trình duyệt / mất mạng).
     */
    @Scheduled(fixedDelayString = "${learnclass.quiz.auto-submit-interval-ms:60000}")
    public void runScheduledAutoSubmit() {
        autoSubmitAllEligible(Instant.now().truncatedTo(ChronoUnit.MICROS));
    }
}
