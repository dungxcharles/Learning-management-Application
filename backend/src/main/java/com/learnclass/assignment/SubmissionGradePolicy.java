package com.learnclass.assignment;

import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.user.User;
import java.time.Instant;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Rules for grading and updating a grade, independent of the browser clock. */
final class SubmissionGradePolicy {
    private SubmissionGradePolicy() {}

    static void requireEligible(Submission submission, Assignment assignment, Clazz clazz, User user, Instant now) {
        if (submission == null) throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài nộp");
        AssignmentService.requireOwner(clazz, user);
        if (assignment.getDeadline() == null || !now.isAfter(assignment.getDeadline())) {
            throw new BusinessException(400, "GRADING_NOT_OPEN", "Chỉ được chấm sau hạn nộp");
        }
    }

    static void validateRequest(GradeRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (request == null || request.fileVersion() == null || !request.fileVersion().matches("[0-9a-f]{64}")) {
            errors.put("fileVersion", "Cần phiên bản file đã tải");
        }
        BigDecimal score = request == null ? null : request.score();
        if (score == null || score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.TEN) > 0 || score.scale() > 2) {
            errors.put("score", "Điểm phải từ 0 đến 10 và có tối đa hai chữ số thập phân");
        }
        if (request != null && request.feedback() != null && request.feedback().trim().length() > 5000) {
            errors.put("feedback", "Nhận xét tối đa 5000 ký tự");
        }
        if (!errors.isEmpty()) throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
    }

    /** KT-008 (Spec §5.1): trim; nhận xét chỉ có khoảng trắng là không có nhận xét. */
    static String normalizeFeedback(String raw) {
        if (raw == null) return null;
        String feedback = raw.trim();
        return feedback.isEmpty() ? null : feedback;
    }
}
