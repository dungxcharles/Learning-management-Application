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
 * QuizAttempt lifecycle service — Spec §7.4 (QZ-04..QZ-10), §5.2, §5.5 (CL-06), §11.3, §11.5.
 *
 * QZ-04.01 & QZ-04.02:
 *  - Trong một `@Transactional`, khóa đồng thời theo thứ tự nhất quán (không deadlock):
 *    (1) `quizRepository.lockById(quizId)` (`PESSIMISTIC_WRITE` — đồng bộ với `QuizService` §11 case 3)
 *    (2) `classMemberRepository.lockByClassIdAndStudentId(classId, studentId)` (`PESSIMISTIC_WRITE` — đồng bộ với `ClassService` CL-04.03 / §11 case 5)
 *  - Kiểm tra lại `PUBLISHED` và `joined_at <= deadline` sau khi đã giữ cả hai khóa để không tạo Attempt
 *    từ dữ liệu lớp hoặc đề đã mất hiệu lực.
 *  - Tạo Attempt với `Start Time`/`Effective End Time` sẽ chốt ở QZ-04.03–QZ-04.04.
 */
@Service
public class QuizAttemptService {

    record LockedStartContext(Quiz quiz, ClassMember member) {}

    private final QuizRepository quizRepository;
    private final ClassMemberRepository classMemberRepository;

    public QuizAttemptService(QuizRepository quizRepository,
                              ClassMemberRepository classMemberRepository) {
        this.quizRepository = quizRepository;
        this.classMemberRepository = classMemberRepository;
    }

    @Transactional
    public Map<String, Object> startOrResume(Long quizId) {
        User user = CurrentUser.get();
        LockedStartContext ctx = lockStartContext(quizId, user);
        return Map.of("quizId", ctx.quiz().getId(), "eligible", true);
    }

    /**
     * QZ-04.01 & QZ-04.02: Khóa `quiz` rồi khóa `class_member` (PESSIMISTIC_WRITE), sau đó kiểm tra lại
     * trạng thái mới nhất trong DB:
     *  1. Vai trò phải là STUDENT (403 — Spec §4.2).
     *  2. Lock `quiz` (404 nếu không tồn tại).
     *  3. Lock `class_member` (403 nếu không còn là thành viên lớp).
     *  4. Quiz phải ở trạng thái PUBLISHED (DRAFT → 404, đồng nhất QZ-01.03).
     *  5. CL-06 (§5.5): `joined_at <= deadline` (vào lớp sau hạn → 403 QUIZ_NOT_ELIGIBLE).
     */
    LockedStartContext lockStartContext(Long quizId, User user) {
        if (user.getRole() != Role.STUDENT) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Student mới được làm Quiz");
        }
        Quiz quiz = quizRepository.lockById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        ClassMember member = classMemberRepository.lockByClassIdAndStudentId(quiz.getClassId(), user.getId())
                .orElseThrow(() -> new BusinessException(403, "FORBIDDEN", "Bạn không phải thành viên của lớp này"));
        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz");
        }
        if (quiz.getDeadline() != null && member.getJoinedAt().isAfter(quiz.getDeadline())) {
            throw new BusinessException(403, "QUIZ_NOT_ELIGIBLE", "Bạn tham gia lớp sau hạn nộp của Quiz này");
        }
        return new LockedStartContext(quiz, member);
    }
}
