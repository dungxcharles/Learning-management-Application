package com.learnclass.quiz;

import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.quiz.dto.AttemptResultResponse;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * QZ-10: Service công bố điểm và chi tiết kết quả Quiz (Spec §7.4 QZ-10, AC-QZ-10, §9.3, TC-QZ-10-01).
 *
 * QZ-10.01:
 *  - Xác định nghiêm ngặt phạm vi chủ lượt (Student chỉ xem Attempt của chính mình trong lớp mình thuộc)
 *    và chủ lớp (Teacher chỉ xem Attempt/danh sách Attempt của lớp mình sở hữu) TRƯỚC khi truy vấn chi tiết.
 *  - Không trả dữ liệu của học sinh hoặc lớp khác (`403 FORBIDDEN` / `404 NOT_FOUND`).
 *
 * QZ-10.02:
 *  - Trả payload tổng quan cho Attempt đã `SUBMITTED` (điểm, số câu đúng/tổng số câu, thời gian, `unlockTime`, `serverTime`),
 *    đồng thời kích hoạt lazy-read auto-submit cho cả Student lẫn Teacher nếu Attempt quá hạn + qua ân hạn.
 */
@Service
public class QuizResultService {

    public record AttemptResultAccess(QuizAttempt attempt, Quiz quiz, Clazz clazz, boolean teacherOwner) {}

    public record QuizAttemptsAccess(Quiz quiz, Clazz clazz) {}

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAutoSubmitService quizAutoSubmitService;
    private final QuizScoringService quizScoringService;
    private final ClassRepository classRepository;
    private final ClassMemberRepository classMemberRepository;

    public QuizResultService(QuizRepository quizRepository,
                             QuizAttemptRepository quizAttemptRepository,
                             QuizAutoSubmitService quizAutoSubmitService,
                             QuizScoringService quizScoringService,
                             ClassRepository classRepository,
                             ClassMemberRepository classMemberRepository) {
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.quizAutoSubmitService = quizAutoSubmitService;
        this.quizScoringService = quizScoringService;
        this.classRepository = classRepository;
        this.classMemberRepository = classMemberRepository;
    }

    /**
     * QZ-10.02: Đọc kết quả tổng quan của một Attempt (`GET /api/v1/attempts/{attemptId}`).
     */
    public AttemptResultResponse getAttemptResult(Long attemptId) {
        return getAttemptResultAt(attemptId, CurrentUser.get(), Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    AttemptResultResponse getAttemptResultAt(Long attemptId, User user, Instant serverNow) {
        AttemptResultAccess access = resolveAttemptResultAccess(attemptId, user);
        QuizAttempt attempt = resolveLatestAttemptState(access.attempt(), serverNow);

        if (attempt.getStatus() != QuizAttemptStatus.SUBMITTED) {
            throw new BusinessException(409, "ATTEMPT_NOT_SUBMITTED",
                    "Lượt làm bài chưa được nộp, chưa có kết quả");
        }

        QuizScoringService.ScoreResult scoreResult =
                quizScoringService.scorePersistedAttempt(attempt.getQuizId(), attempt.getId());
        BigDecimal finalScore = attempt.getScore() != null ? attempt.getScore() : scoreResult.score();
        Instant deadline = access.quiz().getDeadline();
        Instant unlockTime = deadline != null ? deadline.plus(QuizAttemptInFlightTracker.GRACE_WINDOW) : null;

        return new AttemptResultResponse(
                attempt.getId(),
                attempt.getQuizId(),
                access.quiz().getTitle(),
                attempt.getStudentId(),
                attempt.getStatus(),
                attempt.getStartTime(),
                attempt.getSubmitTime(),
                deadline,
                unlockTime,
                serverNow,
                finalScore,
                scoreResult.correctCount(),
                scoreResult.totalQuestions(),
                false
        );
    }

    /**
     * QZ-10.01: Kiểm tra quyền truy cập kết quả của một Attempt (`GET /api/v1/attempts/{attemptId}`):
     *  - Teacher: chỉ được xem nếu là chủ sở hữu lớp chứa Quiz đó (`403` nếu là Teacher lớp khác).
     *  - Student: chỉ được xem nếu là chủ Attempt (`attempt.studentId == user.id`) và là thành viên lớp
     *    (`403` nếu là Attempt của học sinh khác hoặc không thuộc lớp).
     *  - Attempt/Quiz/Class không tồn tại → `404 NOT_FOUND`.
     */
    public AttemptResultAccess resolveAttemptResultAccess(Long attemptId, User user) {
        if (user == null) {
            throw new BusinessException(401, "UNAUTHORIZED", "Vui lòng đăng nhập");
        }
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lượt làm bài"));
        Quiz quiz = quizRepository.findById(attempt.getQuizId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        Clazz clazz = classRepository.findById(quiz.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));

        if (user.getRole() == Role.TEACHER) {
            if (!clazz.getTeacherId().equals(user.getId())) {
                throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền xem kết quả của lớp khác");
            }
            return new AttemptResultAccess(attempt, quiz, clazz, true);
        }

        if (user.getRole() == Role.STUDENT) {
            if (!attempt.getStudentId().equals(user.getId())) {
                throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền xem kết quả của học sinh khác");
            }
            if (!classMemberRepository.existsByClassIdAndStudentId(clazz.getId(), user.getId())) {
                throw new BusinessException(403, "FORBIDDEN", "Bạn không phải thành viên của lớp này");
            }
            return new AttemptResultAccess(attempt, quiz, clazz, false);
        }

        throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền xem kết quả này");
    }

    /**
     * QZ-10.01: Kiểm tra quyền Teacher chủ lớp trước khi truy vấn danh sách toàn bộ Attempt của Quiz
     * (`GET /api/v1/quizzes/{quizId}/attempts`). Student hoặc Teacher lớp khác bị từ chối `403 FORBIDDEN`.
     */
    public QuizAttemptsAccess resolveTeacherQuizAccess(Long quizId, User user) {
        if (user == null) {
            throw new BusinessException(401, "UNAUTHORIZED", "Vui lòng đăng nhập");
        }
        if (user.getRole() != Role.TEACHER) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới được xem danh sách lượt làm bài");
        }
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        Clazz clazz = classRepository.findById(quiz.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        if (!clazz.getTeacherId().equals(user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền xem kết quả Quiz của lớp khác");
        }
        return new QuizAttemptsAccess(quiz, clazz);
    }

    /**
     * Hỗ trợ lazy-read auto-submit cho cả đường đọc Student và Teacher (theo ghi nhận QZ-07.04).
     */
    QuizAttempt resolveLatestAttemptState(QuizAttempt attempt, Instant serverNow) {
        if (attempt != null && quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(attempt, serverNow)) {
            QuizAutoSubmitService.AutoSubmitOutcome outcome =
                    quizAutoSubmitService.tryAutoSubmitAttempt(attempt.getId(), serverNow);
            if (outcome != null && outcome.attempt() != null) {
                return outcome.attempt();
            }
        }
        return attempt;
    }
}
