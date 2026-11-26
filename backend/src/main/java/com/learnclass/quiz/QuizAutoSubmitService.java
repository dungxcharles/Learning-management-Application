package com.learnclass.quiz;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * QZ-07.03: Logic kiểm điều kiện tự thu dùng chung cho cả `@Scheduled` job và các API đọc Attempt
 * (Spec §5.2, QZ-07, AC-QZ-07, §11.8, TC-QZ-07-02).
 *
 * Một Attempt chỉ đủ điều kiện tự thu khi thỏa ĐỒNG THỜI 3 điều kiện:
 *  1. Trạng thái hiện tại là `IN_PROGRESS` (chưa `SUBMITTED`).
 *  2. Đồng hồ server đã vượt hẳn cửa sổ ân hạn (`serverNow > effectiveEndTime + 5 giây`).
 *  3. Không còn bất kỳ request lưu/nộp đến đúng hạn (`receivedAt <= effectiveEndTime + 5 giây`)
 *     nào của Attempt đó đang xử lý trong `QuizAttemptInFlightTracker`.
 */
@Service
public class QuizAutoSubmitService {

    public enum EligibilityStatus {
        ELIGIBLE,
        ALREADY_SUBMITTED,
        STILL_WITHIN_GRACE_WINDOW,
        TIMELY_REQUEST_IN_FLIGHT
    }

    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAttemptInFlightTracker inFlightTracker;

    public QuizAutoSubmitService(QuizAttemptRepository quizAttemptRepository,
                                 QuizAttemptInFlightTracker inFlightTracker) {
        this.quizAttemptRepository = quizAttemptRepository;
        this.inFlightTracker = inFlightTracker;
    }

    /**
     * Điểm kiểm điều kiện tự thu duy nhất dùng chung giữa job định kỳ và đường đọc API.
     */
    public EligibilityStatus evaluateEligibility(QuizAttempt attempt, Instant serverNow) {
        if (attempt == null || attempt.getStatus() != QuizAttemptStatus.IN_PROGRESS) {
            return EligibilityStatus.ALREADY_SUBMITTED;
        }
        if (serverNow == null || QuizAttemptInFlightTracker.isWithinGraceWindow(serverNow, attempt.getEffectiveEndTime())) {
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
}
