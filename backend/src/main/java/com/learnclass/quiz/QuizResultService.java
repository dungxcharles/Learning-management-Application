package com.learnclass.quiz;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.quiz.dto.AttemptResultResponse;
import com.learnclass.quiz.dto.ResultOptionResponse;
import com.learnclass.quiz.dto.ResultQuestionResponse;
import com.learnclass.quiz.dto.TeacherQuizAttemptResponse;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * QZ-10: Service công bố điểm và chi tiết kết quả Quiz (Spec §7.4 QZ-10, AC-QZ-10, §9.3, TC-QZ-10-01).
 *
 * QZ-10.01:
 *  - Xác định nghiêm ngặt phạm vi chủ lượt (Student) và chủ lớp (Teacher) TRƯỚC khi truy vấn dữ liệu.
 *
 * QZ-10.02:
 *  - Trả payload tổng quan cho Attempt đã `SUBMITTED`, kèm lazy-read auto-submit cho cả Student và Teacher.
 *
 * QZ-10.03:
 *  - Dùng đồng hồ server (`serverNow > deadline + 5s`) VÀ kiểm không còn request lưu/nộp đúng hạn nào
 *    của Quiz đang xử lý (kiểm cả `byQuiz` lẫn `byAttempt` trên các Attempt mở để đóng khoảng trống trước `lockById`)
 *    mới mở `detailsUnlocked = true` và đính kèm `questions` cho Student.
 */
@Service
public class QuizResultService {

    public record AttemptResultAccess(QuizAttempt attempt, Quiz quiz, Clazz clazz, boolean teacherOwner) {}

    public record QuizAttemptsAccess(Quiz quiz, Clazz clazz) {}

    private record StoredPresentationEntry(Long questionId, List<Long> optionIds) {}

    private static final TypeReference<List<StoredPresentationEntry>> PRESENTATION_LIST_TYPE = new TypeReference<>() {};

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final QuizAutoSubmitService quizAutoSubmitService;
    private final QuizScoringService quizScoringService;
    private final QuizAttemptInFlightTracker inFlightTracker;
    private final ClassRepository classRepository;
    private final ClassMemberRepository classMemberRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public QuizResultService(QuizRepository quizRepository,
                             QuestionRepository questionRepository,
                             QuestionOptionRepository questionOptionRepository,
                             QuizAttemptRepository quizAttemptRepository,
                             QuizAnswerRepository quizAnswerRepository,
                             QuizAutoSubmitService quizAutoSubmitService,
                             QuizScoringService quizScoringService,
                             QuizAttemptInFlightTracker inFlightTracker,
                             ClassRepository classRepository,
                             ClassMemberRepository classMemberRepository,
                             UserRepository userRepository,
                             ObjectMapper objectMapper) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.quizAnswerRepository = quizAnswerRepository;
        this.quizAutoSubmitService = quizAutoSubmitService;
        this.quizScoringService = quizScoringService;
        this.inFlightTracker = inFlightTracker;
        this.classRepository = classRepository;
        this.classMemberRepository = classMemberRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * QZ-10.02 & QZ-10.03: Đọc kết quả của một Attempt (`GET /api/v1/attempts/{attemptId}`).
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

        boolean detailsUnlocked = access.teacherOwner() || canStudentViewDetails(access.quiz(), serverNow);
        List<ResultQuestionResponse> questions = detailsUnlocked ? buildQuestionBreakdown(attempt) : null;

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
                detailsUnlocked,
                questions
        );
    }

    /**
     * QZ-10.04: Teacher chủ lớp xem danh sách toàn bộ Attempt của Quiz (`GET /api/v1/quizzes/{quizId}/attempts`).
     * Kích hoạt lazy-read auto-submit cho các Attempt quá hạn + qua ân hạn để Teacher thấy ngay trạng thái mới nhất.
     */
    public List<TeacherQuizAttemptResponse> getQuizAttemptsForTeacher(Long quizId) {
        return getQuizAttemptsForTeacherAt(quizId, CurrentUser.get(), Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    List<TeacherQuizAttemptResponse> getQuizAttemptsForTeacherAt(Long quizId, User user, Instant serverNow) {
        QuizAttemptsAccess access = resolveTeacherQuizAccess(quizId, user);
        List<QuizAttempt> rawAttempts =
                quizAttemptRepository.findByQuizIdOrderByStartTimeDescIdDesc(access.quiz().getId());
        if (rawAttempts.isEmpty()) {
            return List.of();
        }

        List<QuizAttempt> resolved = new ArrayList<>(rawAttempts.size());
        Set<Long> studentIds = new LinkedHashSet<>(rawAttempts.size());
        for (QuizAttempt attempt : rawAttempts) {
            QuizAttempt latest = resolveLatestAttemptState(attempt, serverNow);
            resolved.add(latest);
            studentIds.add(latest.getStudentId());
        }

        Map<Long, User> usersById = new LinkedHashMap<>();
        for (User u : userRepository.findAllById(studentIds)) {
            usersById.put(u.getId(), u);
        }

        List<TeacherQuizAttemptResponse> rows = new ArrayList<>(resolved.size());
        for (QuizAttempt a : resolved) {
            User student = usersById.get(a.getStudentId());
            rows.add(new TeacherQuizAttemptResponse(
                    a.getId(),
                    a.getQuizId(),
                    a.getStudentId(),
                    student != null ? student.getUsername() : "",
                    student != null ? student.getDisplayName() : "",
                    a.getStatus(),
                    a.getStartTime(),
                    a.getEffectiveEndTime(),
                    a.getSubmitTime(),
                    a.getScore()
            ));
        }
        return rows;
    }

    /**
     * QZ-10.03: Student chỉ mở chi tiết câu hỏi/đáp án khi:
     *  1. Đồng hồ server đã vượt hẳn `Deadline + 5 giây` (`serverNow > deadline + 5s`).
     *  2. Không còn bất kỳ request lưu/nộp đến đúng hạn nào của Quiz đang xử lý (kiểm cả `byQuiz`
     *     và `byAttempt` trên các Attempt mở của Quiz để đóng khoảng trống trước `lockById`).
     */
    boolean canStudentViewDetails(Quiz quiz, Instant serverNow) {
        if (quiz == null || quiz.getDeadline() == null || serverNow == null) {
            return false;
        }
        Instant unlockTime = quiz.getDeadline().plus(QuizAttemptInFlightTracker.GRACE_WINDOW);
        if (!serverNow.isAfter(unlockTime)) {
            return false;
        }
        return !hasAnyInFlightTimelyRequestForQuiz(quiz);
    }

    boolean hasAnyInFlightTimelyRequestForQuiz(Quiz quiz) {
        Instant deadline = quiz.getDeadline();
        if (deadline == null) {
            return false;
        }
        if (inFlightTracker.hasInFlightTimelyRequestForQuiz(quiz.getId(), deadline)) {
            return true;
        }
        List<QuizAttempt> openAttempts =
                quizAttemptRepository.findByQuizIdAndStatus(quiz.getId(), QuizAttemptStatus.IN_PROGRESS);
        for (QuizAttempt openAttempt : openAttempts) {
            if (inFlightTracker.hasInFlightTimelyRequestForAttempt(
                    openAttempt.getId(), openAttempt.getEffectiveEndTime())) {
                return true;
            }
        }
        return false;
    }

    List<ResultQuestionResponse> buildQuestionBreakdown(QuizAttempt attempt) {
        List<Question> orderedQuestions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(attempt.getQuizId());
        if (orderedQuestions.isEmpty()) {
            return List.of();
        }
        List<Long> qIds = orderedQuestions.stream().map(Question::getId).toList();
        Map<Long, Question> questionById = new LinkedHashMap<>(orderedQuestions.size());
        for (Question q : orderedQuestions) {
            questionById.put(q.getId(), q);
        }

        Map<Long, List<QuestionOption>> optionsByQuestion = questionOptionRepository
                .findByQuestionIdInOrderByIdAsc(qIds)
                .stream()
                .collect(Collectors.groupingBy(QuestionOption::getQuestionId));

        Map<Long, Long> selectedByQuestion = new LinkedHashMap<>();
        for (QuizAnswer ans : quizAnswerRepository.findByAttemptId(attempt.getId())) {
            selectedByQuestion.put(ans.getQuestionId(), ans.getSelectedOptionId());
        }

        List<StoredPresentationEntry> presentation = parsePresentationOrder(attempt.getPresentationOrder());
        List<ResultQuestionResponse> result = new ArrayList<>(orderedQuestions.size());

        if (!presentation.isEmpty()) {
            for (StoredPresentationEntry entry : presentation) {
                Question q = questionById.get(entry.questionId());
                if (q == null) {
                    continue;
                }
                List<QuestionOption> qOptions = optionsByQuestion.getOrDefault(q.getId(), List.of());
                Map<Long, QuestionOption> optionById = new LinkedHashMap<>(qOptions.size());
                for (QuestionOption opt : qOptions) {
                    optionById.put(opt.getId(), opt);
                }
                List<QuestionOption> orderedOpts = new ArrayList<>(qOptions.size());
                if (entry.optionIds() != null) {
                    for (Long optId : entry.optionIds()) {
                        QuestionOption opt = optionById.get(optId);
                        if (opt != null) {
                            orderedOpts.add(opt);
                        }
                    }
                }
                if (orderedOpts.isEmpty()) {
                    orderedOpts = qOptions;
                }
                result.add(toResultQuestion(q, orderedOpts, selectedByQuestion.get(q.getId())));
            }
        }

        if (result.isEmpty()) {
            for (Question q : orderedQuestions) {
                List<QuestionOption> qOptions = optionsByQuestion.getOrDefault(q.getId(), List.of());
                result.add(toResultQuestion(q, qOptions, selectedByQuestion.get(q.getId())));
            }
        }

        return result;
    }

    private ResultQuestionResponse toResultQuestion(Question q, List<QuestionOption> orderedOpts, Long selectedOptionId) {
        Long correctOptionId = null;
        List<ResultOptionResponse> optionResponses = new ArrayList<>(orderedOpts.size());
        for (QuestionOption opt : orderedOpts) {
            if (opt.isCorrect()) {
                correctOptionId = opt.getId();
            }
            optionResponses.add(new ResultOptionResponse(opt.getId(), opt.getContent(), opt.isCorrect()));
        }
        boolean isCorrect = selectedOptionId != null && selectedOptionId.equals(correctOptionId);
        return new ResultQuestionResponse(
                q.getId(),
                q.getContent(),
                selectedOptionId,
                correctOptionId,
                isCorrect,
                optionResponses
        );
    }

    private List<StoredPresentationEntry> parsePresentationOrder(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            List<StoredPresentationEntry> parsed = objectMapper.readValue(json, PRESENTATION_LIST_TYPE);
            return parsed != null ? parsed : List.of();
        } catch (Exception ignored) {
            return List.of();
        }
    }

    /**
     * QZ-10.01: Kiểm tra quyền truy cập kết quả của một Attempt (`GET /api/v1/attempts/{attemptId}`).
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
     * (`GET /api/v1/quizzes/{quizId}/attempts`).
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
