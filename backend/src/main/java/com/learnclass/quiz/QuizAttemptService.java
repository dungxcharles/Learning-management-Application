package com.learnclass.quiz;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * QuizAttempt lifecycle service — Spec §7.4 (QZ-04..QZ-10), §5.2, §5.5 (CL-06).
 *
 * QZ-04.01: Cổng kiểm tư cách Student, thành viên lớp, trạng thái PUBLISHED và điều kiện
 * `joined_at <= deadline` (CL-06) trước khi tạo Attempt.
 * Giao dịch khóa chung (quiz + class_member) sẽ chốt ở QZ-04.02 và tạo Attempt ở QZ-04.03–04.04.
 */
@Service
public class QuizAttemptService {

    private final QuizRepository quizRepository;
    private final ClassMemberRepository classMemberRepository;

    public QuizAttemptService(QuizRepository quizRepository,
                              ClassMemberRepository classMemberRepository) {
        this.quizRepository = quizRepository;
        this.classMemberRepository = classMemberRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> startOrResume(Long quizId) {
        User user = CurrentUser.get();
        Quiz quiz = validateStartEligibility(quizId, user);
        return Map.of("quizId", quiz.getId(), "eligible", true);
    }

    /**
     * QZ-04.01: Kiểm tra đầy đủ điều kiện đầu vào trước khi tạo/tiếp tục lượt làm bài:
     *  1. Vai trò phải là STUDENT (403 — Spec §4.2).
     *  2. Quiz tồn tại (404).
     *  3. Student đang là thành viên lớp của Quiz (403).
     *  4. Quiz ở trạng thái PUBLISHED (DRAFT → 404, đồng nhất QZ-01.03).
     *  5. CL-06 (§5.5): `joined_at <= deadline` (vào lớp sau hạn → 403 QUIZ_NOT_ELIGIBLE).
     */
    Quiz validateStartEligibility(Long quizId, User user) {
        if (user.getRole() != Role.STUDENT) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Student mới được làm Quiz");
        }
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        ClassMember member = classMemberRepository.findByClassIdAndStudentId(quiz.getClassId(), user.getId())
                .orElseThrow(() -> new BusinessException(403, "FORBIDDEN", "Bạn không phải thành viên của lớp này"));
        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz");
        }
        if (quiz.getDeadline() != null && member.getJoinedAt().isAfter(quiz.getDeadline())) {
            throw new BusinessException(403, "QUIZ_NOT_ELIGIBLE", "Bạn tham gia lớp sau hạn nộp của Quiz này");
        }
        return quiz;
    }
}
