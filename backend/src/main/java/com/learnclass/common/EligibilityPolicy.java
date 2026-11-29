package com.learnclass.common;

import java.time.Instant;

/**
 * CL-06.01 — tiêu chí dùng chung cho "Student thuộc diện phải làm" (Spec §5.5, U-08):
 * {@code joined_at <= current deadline} (deadline null → không giới hạn thời gian).
 *
 * <p>Một chỗ duy nhất cho cả ba nơi dùng:
 * <ul>
 *   <li>Danh sách Quiz của Student (CL-06.02 — Quiz đóng trước lúc vào lớp bị ẩn);</li>
 *   <li>Truy cập chi tiết và bắt đầu Quiz (CL-06.03 / QZ-04 — 403 QUIZ_NOT_ELIGIBLE);</li>
 *   <li>Thống kê tiến độ LP-01..LP-03 (Sprint 3) — phải gọi lại đúng method này với
 *       deadline HIỆN HÀNH để tự tính lại khi Teacher đổi hạn hợp lệ (QZ-11/AS-09).</li>
 * </ul>
 */
public final class EligibilityPolicy {

    private EligibilityPolicy() {
    }

    /**
     * @param joinedAt thời điểm Student tham gia lớp (`class_member.joined_at`, giờ server)
     * @param deadline hạn chót hiện hành của bài (Quiz/Assignment); null = không giới hạn
     * @return true nếu Student thuộc diện phải làm bài này
     */
    public static boolean isEligible(Instant joinedAt, Instant deadline) {
        return deadline == null || !joinedAt.isAfter(deadline);
    }
}
