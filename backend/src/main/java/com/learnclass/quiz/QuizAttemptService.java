package com.learnclass.quiz;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.common.EligibilityPolicy;
import com.learnclass.quiz.dto.AttemptOptionResponse;
import com.learnclass.quiz.dto.AttemptQuestionResponse;
import com.learnclass.quiz.dto.QuizAttemptResponse;
import com.learnclass.quiz.dto.SaveAnswerRequest;
import com.learnclass.quiz.dto.SaveAnswerResponse;
import com.learnclass.quiz.dto.SubmitAttemptRequest;
import com.learnclass.quiz.dto.SubmitAttemptResponse;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * QuizAttempt lifecycle service — Spec §7.4 (QZ-04..QZ-10), §5.2, §5.5 (CL-06), §11.2–11.3, §11.5.
 *
 * QZ-04.01..QZ-04.04:
 *  - Khóa đồng thời theo thứ tự cố định (không deadlock): `quiz` → `class_member`.
 *  - Kiểm tra `STUDENT`, thành viên lớp, `PUBLISHED` và `joined_at <= deadline` (CL-06).
 *  - Tạo Attempt với `startTime = Instant.now()` (giờ server UTC, NFR-07), biên `startTime <= deadline`
 *    (vượt hạn → `400 DEADLINE_EXCEEDED`), và `effectiveEndTime = min(deadline, startTime + timeLimit)`.
 *  - Ràng buộc `UNIQUE(quiz_id, student_id)` + khóa hàng đảm bảo idempotent khi bắt đầu lặp/2 tab (trả cùng Attempt `IN_PROGRESS`),
 *    và chặn làm lại lượt `SUBMITTED` (`409 ATTEMPT_ALREADY_SUBMITTED`).
 *  - Không bao giờ lộ `isCorrect` trong response làm bài.
 */
@Service
public class QuizAttemptService {

    record LockedStartContext(Quiz quiz, ClassMember member) {}

    record PresentationEntry(Long questionId, List<Long> optionIds) {}

    record SubmitSnapshot(Set<Long> seenQuestionIds, Map<Long, Long> selectedByQuestion) {}

    private static final TypeReference<List<PresentationEntry>> PRESENTATION_LIST_TYPE = new TypeReference<>() {};

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final QuizScoringService quizScoringService;
    private final QuizAutoSubmitService quizAutoSubmitService;
    private final ClassMemberRepository classMemberRepository;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate txTemplate;

    public QuizAttemptService(QuizRepository quizRepository,
                              QuestionRepository questionRepository,
                              QuestionOptionRepository questionOptionRepository,
                              QuizAttemptRepository quizAttemptRepository,
                              QuizAnswerRepository quizAnswerRepository,
                              QuizScoringService quizScoringService,
                              QuizAutoSubmitService quizAutoSubmitService,
                              ClassMemberRepository classMemberRepository,
                              ObjectMapper objectMapper,
                              PlatformTransactionManager transactionManager) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.quizAnswerRepository = quizAnswerRepository;
        this.quizScoringService = quizScoringService;
        this.quizAutoSubmitService = quizAutoSubmitService;
        this.classMemberRepository = classMemberRepository;
        this.objectMapper = objectMapper;
        this.txTemplate = new TransactionTemplate(transactionManager);
    }

    public QuizAttemptResponse startOrResume(Long quizId) {
        return startOrResumeAt(quizId, CurrentUser.get(), Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    /**
     * QZ-06.01 & QZ-06.02: Autosave đáp án theo câu (`PUT /api/v1/attempts/{attemptId}/answers/{questionId}`):
     *  - Khóa `quiz_attempt` bằng `PESSIMISTIC_WRITE` (tuần tự hóa giữa nhiều tab, nộp thủ công QZ-08 và tự thu QZ-07).
     *  - Kiểm quyền chủ Attempt (`STUDENT`, `403`/`404`).
     *  - Chặn ghi đè khi Attempt đã `SUBMITTED` (`409 ATTEMPT_ALREADY_SUBMITTED`).
     *  - Áp dụng cửa sổ ân hạn `Effective End Time + 5 giây` (`Spec.md` §5.2, §11 case 6):
     *    cho phép `serverNow <= effectiveEndTime + 5s`, từ chối sau mốc này (`409 ATTEMPT_TIME_EXPIRED`).
     *  - Kiểm `questionId` thuộc đề của Attempt và `optionId` thuộc đúng `questionId` (`400 VALIDATION_ERROR` / `INVALID_ANSWER`).
     *  - Upsert bản ghi `quiz_answer` theo `UNIQUE(attempt_id, question_id)`.
     */
    @Transactional
    public SaveAnswerResponse saveAnswer(Long attemptId, Long questionId, SaveAnswerRequest body) {
        return saveAnswerAt(attemptId, questionId, body, CurrentUser.get(),
                Instant.now().truncatedTo(ChronoUnit.MICROS), QuizAttemptInFlightTracker.Handle.NOOP);
    }

    @Transactional
    public SaveAnswerResponse saveAnswer(Long attemptId,
                                         Long questionId,
                                         SaveAnswerRequest body,
                                         Instant receivedAt,
                                         QuizAttemptInFlightTracker.Handle inFlightHandle) {
        return saveAnswerAt(attemptId, questionId, body, CurrentUser.get(), receivedAt, inFlightHandle);
    }

    @Transactional
    SaveAnswerResponse saveAnswerAt(Long attemptId, Long questionId, SaveAnswerRequest body, User user, Instant serverNow) {
        return saveAnswerAt(attemptId, questionId, body, user, serverNow, QuizAttemptInFlightTracker.Handle.NOOP);
    }

    @Transactional
    SaveAnswerResponse saveAnswerAt(Long attemptId,
                                    Long questionId,
                                    SaveAnswerRequest body,
                                    User user,
                                    Instant serverNow,
                                    QuizAttemptInFlightTracker.Handle inFlightHandle) {
        if (user.getRole() != Role.STUDENT) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Student mới được lưu đáp án Quiz");
        }
        QuizAttempt attempt = quizAttemptRepository.lockById(attemptId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lượt làm bài"));
        if (inFlightHandle != null) {
            inFlightHandle.bindQuizId(attempt.getQuizId());
        }
        if (!attempt.getStudentId().equals(user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền thao tác lượt làm bài này");
        }
        if (attempt.getStatus() == QuizAttemptStatus.SUBMITTED) {
            throw new BusinessException(409, "ATTEMPT_ALREADY_SUBMITTED",
                    "Lượt làm bài đã được nộp, không thể thay đổi đáp án");
        }
        if (!QuizAttemptInFlightTracker.isWithinGraceWindow(serverNow, attempt.getEffectiveEndTime())) {
            throw new BusinessException(409, "ATTEMPT_TIME_EXPIRED",
                    "Đã hết thời gian lưu đáp án cho lượt làm bài này");
        }
        if (body == null || body.optionId() == null) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Vui lòng chọn đáp án hợp lệ",
                    Map.of("optionId", "optionId không được để trống"));
        }

        validateAnswerBelongsToAttempt(attempt.getQuizId(), questionId, body.optionId());

        QuizAnswer answer = quizAnswerRepository.findByAttemptIdAndQuestionId(attempt.getId(), questionId)
                .orElseGet(() -> new QuizAnswer(attempt.getId(), questionId, body.optionId(), serverNow));
        answer.setSelectedOptionId(body.optionId());
        answer.setUpdatedAt(serverNow);
        quizAnswerRepository.saveAndFlush(answer);

        return new SaveAnswerResponse(attempt.getId(), questionId, body.optionId(), serverNow);
    }

    /**
     * QZ-08.01 & QZ-08.02: Chuẩn hóa payload ảnh chụp toàn lượt nộp thủ công (`SubmitAttemptRequest`).
     *  - `body` và `body.answers()` bắt buộc khác null (gửi `[]` nếu bỏ trống toàn bộ).
     *  - Không cho phép phần tử null, `questionId` null hoặc trùng `questionId`.
     *  - Giữ cả `seenQuestionIds` (gồm cả câu có `optionId == null`) để QZ-08.02 kiểm mọi `questionId`
     *    đều thuộc đề của Attempt; câu có `optionId == null` hoặc bỏ qua đều không nằm trong `selectedByQuestion`.
     */
    static SubmitSnapshot normalizeSubmitSnapshot(SubmitAttemptRequest body) {
        if (body == null || body.answers() == null) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Thiếu danh sách đáp án nộp bài",
                    Map.of("answers", "answers không được để trống (gửi mảng rỗng [] nếu bỏ trống toàn bộ)"));
        }
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        Set<Long> seenQuestionIds = new LinkedHashSet<>();
        Map<Long, Long> selectedByQuestion = new LinkedHashMap<>();

        List<SubmitAttemptRequest.AnswerItem> items = body.answers();
        for (int i = 0; i < items.size(); i++) {
            SubmitAttemptRequest.AnswerItem item = items.get(i);
            if (item == null || item.questionId() == null) {
                fieldErrors.put("answers[" + i + "].questionId", "questionId không được để trống");
                continue;
            }
            if (!seenQuestionIds.add(item.questionId())) {
                fieldErrors.put("answers[" + i + "].questionId", "Trùng questionId trong payload nộp bài");
                continue;
            }
            if (item.optionId() != null) {
                selectedByQuestion.put(item.questionId(), item.optionId());
            }
        }

        if (!fieldErrors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Payload nộp bài không hợp lệ", fieldErrors);
        }
        return new SubmitSnapshot(
                Collections.unmodifiableSet(seenQuestionIds),
                Collections.unmodifiableMap(selectedByQuestion));
    }

    /**
     * QZ-08.02..QZ-08.04: Nộp bài thủ công (`POST /api/v1/attempts/{attemptId}/submit`):
     *  - Khóa dòng `quiz_attempt` bằng `PESSIMISTIC_WRITE`.
     *  - Kiểm vai trò `STUDENT` & chủ sở hữu Attempt (`403`/`404`).
     *  - Nếu Attempt đã `SUBMITTED` (kiểm TRƯỚC cửa sổ ân hạn để nộp lặp sau ân hạn vẫn idempotent):
     *    trả nguyên kết quả đã chốt mà không thay đổi đáp án, điểm hay `submitTime` (`Spec.md` QZ-08, AC-QZ-08).
     *  - Kiểm cửa sổ nhận yêu cầu `serverNow <= effectiveEndTime + 5s` (`409 ATTEMPT_TIME_EXPIRED`).
     *  - Chuẩn hóa payload (`400 VALIDATION_ERROR`) và kiểm mọi `questionId` (kể cả khi `optionId == null`)
     *    thuộc đề của Attempt, mọi `optionId` thuộc đúng `questionId` đó (`400 INVALID_ANSWER`).
     *  - Trong cùng giao dịch: thay thế bộ `quiz_answer` bằng snapshot trên màn hình, chấm điểm qua
     *    `QuizScoringService.scoreAnswers(...)`, chuyển `status = SUBMITTED`, ghi `submitTime = serverNow` và `score`.
     */
    @Transactional
    public SubmitAttemptResponse submitAttempt(Long attemptId, SubmitAttemptRequest body) {
        return submitAttemptAt(attemptId, body, CurrentUser.get(),
                Instant.now().truncatedTo(ChronoUnit.MICROS), QuizAttemptInFlightTracker.Handle.NOOP);
    }

    @Transactional
    public SubmitAttemptResponse submitAttempt(Long attemptId,
                                               SubmitAttemptRequest body,
                                               Instant receivedAt,
                                               QuizAttemptInFlightTracker.Handle inFlightHandle) {
        return submitAttemptAt(attemptId, body, CurrentUser.get(), receivedAt, inFlightHandle);
    }

    @Transactional
    SubmitAttemptResponse submitAttemptAt(Long attemptId, SubmitAttemptRequest body, User user, Instant serverNow) {
        return submitAttemptAt(attemptId, body, user, serverNow, QuizAttemptInFlightTracker.Handle.NOOP);
    }

    @Transactional
    SubmitAttemptResponse submitAttemptAt(Long attemptId,
                                          SubmitAttemptRequest body,
                                          User user,
                                          Instant serverNow,
                                          QuizAttemptInFlightTracker.Handle inFlightHandle) {
        if (user.getRole() != Role.STUDENT) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Student mới được nộp bài Quiz");
        }
        QuizAttempt attempt = quizAttemptRepository.lockById(attemptId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lượt làm bài"));
        if (inFlightHandle != null) {
            inFlightHandle.bindQuizId(attempt.getQuizId());
        }
        if (!attempt.getStudentId().equals(user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền nộp lượt làm bài này");
        }
        if (attempt.getStatus() == QuizAttemptStatus.SUBMITTED) {
            QuizScoringService.ScoreResult persistedResult =
                    quizScoringService.scorePersistedAttempt(attempt.getQuizId(), attempt.getId());
            return new SubmitAttemptResponse(
                    attempt.getId(),
                    attempt.getQuizId(),
                    attempt.getStatus(),
                    attempt.getSubmitTime(),
                    persistedResult.correctCount(),
                    persistedResult.totalQuestions(),
                    attempt.getScore() != null ? attempt.getScore() : persistedResult.score()
            );
        }
        if (!QuizAttemptInFlightTracker.isWithinGraceWindow(serverNow, attempt.getEffectiveEndTime())) {
            throw new BusinessException(409, "ATTEMPT_TIME_EXPIRED",
                    "Đã hết thời gian nộp bài thủ công cho lượt làm bài này");
        }

        SubmitSnapshot snapshot = normalizeSubmitSnapshot(body);
        validateSubmitSnapshotBelongsToQuiz(attempt.getQuizId(), snapshot);

        replaceAttemptAnswers(attempt.getId(), snapshot.selectedByQuestion(), serverNow);
        QuizScoringService.ScoreResult scoreResult =
                quizScoringService.scoreAnswers(attempt.getQuizId(), snapshot.selectedByQuestion());

        attempt.setStatus(QuizAttemptStatus.SUBMITTED);
        attempt.setSubmitTime(serverNow);
        attempt.setScore(scoreResult.score());
        quizAttemptRepository.saveAndFlush(attempt);

        return new SubmitAttemptResponse(
                attempt.getId(),
                attempt.getQuizId(),
                attempt.getStatus(),
                attempt.getSubmitTime(),
                scoreResult.correctCount(),
                scoreResult.totalQuestions(),
                scoreResult.score()
        );
    }

    private void replaceAttemptAnswers(Long attemptId, Map<Long, Long> selectedByQuestion, Instant serverNow) {
        List<QuizAnswer> existingAnswers = quizAnswerRepository.findByAttemptId(attemptId);
        Map<Long, QuizAnswer> existingByQuestion = new LinkedHashMap<>(existingAnswers.size());
        List<QuizAnswer> toDelete = new ArrayList<>();
        for (QuizAnswer ans : existingAnswers) {
            existingByQuestion.put(ans.getQuestionId(), ans);
            if (!selectedByQuestion.containsKey(ans.getQuestionId())) {
                toDelete.add(ans);
            }
        }
        if (!toDelete.isEmpty()) {
            quizAnswerRepository.deleteAll(toDelete);
        }

        List<QuizAnswer> toSave = new ArrayList<>(selectedByQuestion.size());
        for (Map.Entry<Long, Long> entry : selectedByQuestion.entrySet()) {
            QuizAnswer ans = existingByQuestion.get(entry.getKey());
            if (ans == null) {
                ans = new QuizAnswer(attemptId, entry.getKey(), entry.getValue(), serverNow);
            } else {
                ans.setSelectedOptionId(entry.getValue());
                ans.setUpdatedAt(serverNow);
            }
            toSave.add(ans);
        }
        if (!toSave.isEmpty()) {
            quizAnswerRepository.saveAll(toSave);
        }
        quizAnswerRepository.flush();
    }

    void validateSubmitSnapshotBelongsToQuiz(Long quizId, SubmitSnapshot snapshot) {
        List<Question> quizQuestions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quizId);
        Set<Long> validQuestionIds = quizQuestions.stream()
                .map(Question::getId)
                .collect(Collectors.toSet());

        for (Long qId : snapshot.seenQuestionIds()) {
            if (!validQuestionIds.contains(qId)) {
                throw new BusinessException(400, "INVALID_ANSWER",
                        "Câu hỏi không thuộc đề của lượt làm bài này");
            }
        }

        if (!snapshot.selectedByQuestion().isEmpty()) {
            Map<Long, List<QuestionOption>> optionsByQuestion = loadOptionsByQuestion(quizQuestions);
            for (Map.Entry<Long, Long> entry : snapshot.selectedByQuestion().entrySet()) {
                Long qId = entry.getKey();
                Long optId = entry.getValue();
                boolean belongs = optionsByQuestion.getOrDefault(qId, List.of())
                        .stream()
                        .anyMatch(o -> optId.equals(o.getId()));
                if (!belongs) {
                    throw new BusinessException(400, "INVALID_ANSWER",
                            "Lựa chọn không thuộc câu hỏi này");
                }
            }
        }
    }

    void validateAnswerBelongsToAttempt(Long quizId, Long questionId, Long optionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new BusinessException(400, "INVALID_ANSWER",
                        "Câu hỏi không thuộc đề của lượt làm bài này"));
        if (!quizId.equals(question.getQuizId())) {
            throw new BusinessException(400, "INVALID_ANSWER",
                    "Câu hỏi không thuộc đề của lượt làm bài này");
        }

        QuestionOption option = questionOptionRepository.findById(optionId)
                .orElseThrow(() -> new BusinessException(400, "INVALID_ANSWER",
                        "Lựa chọn không thuộc câu hỏi này"));
        if (!question.getId().equals(option.getQuestionId())) {
            throw new BusinessException(400, "INVALID_ANSWER",
                    "Lựa chọn không thuộc câu hỏi này");
        }
    }

    /**
     * SUP-01: hai pha nối tiếp, mỗi pha một giao dịch riêng nên một request chỉ giữ tối đa 1 DB connection:
     *  1. Tự thu Attempt cũ đã quá hạn. Pha này commit trước, nên `409 ATTEMPT_ALREADY_SUBMITTED` ở pha 2
     *     không thể rollback trạng thái `SUBMITTED` vừa chốt.
     *  2. Khóa `quiz` → `class_member`, kiểm quyền rồi trả lượt đang làm hoặc tạo lượt mới.
     */
    QuizAttemptResponse startOrResumeAt(Long quizId, User user, Instant serverNow) {
        quizAttemptRepository.findByQuizIdAndStudentId(quizId, user.getId())
                .filter(attempt -> quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(attempt, serverNow))
                .ifPresent(attempt -> quizAutoSubmitService.tryAutoSubmitAttempt(attempt.getId(), serverNow));
        return txTemplate.execute(status -> startOrResumeLocked(quizId, user, serverNow));
    }

    private QuizAttemptResponse startOrResumeLocked(Long quizId, User user, Instant serverNow) {
        LockedStartContext ctx = lockStartContext(quizId, user);
        Quiz quiz = ctx.quiz();

        Optional<QuizAttempt> existingOpt = quizAttemptRepository.findByQuizIdAndStudentId(quiz.getId(), user.getId());
        if (existingOpt.isPresent()) {
            QuizAttempt existing = existingOpt.get();
            if (existing.getStatus() == QuizAttemptStatus.SUBMITTED) {
                throw new BusinessException(409, "ATTEMPT_ALREADY_SUBMITTED",
                        "Bạn đã nộp bài Quiz này, không thể làm lại");
            }
            return buildAttemptResponse(quiz, existing, serverNow);
        }

        // Spec §5.2 & TC-QZ-04-02: chỉ tạo Attempt mới khi Start Time <= Deadline (cho phép dấu bằng)
        if (quiz.getDeadline() != null && serverNow.isAfter(quiz.getDeadline())) {
            throw new BusinessException(400, "DEADLINE_EXCEEDED", "Quiz đã hết hạn nộp, không thể bắt đầu làm bài");
        }

        Instant effectiveEndTime = computeEffectiveEndTime(serverNow, quiz.getTimeLimit(), quiz.getDeadline());
        List<Question> orderedQuestions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId());
        Map<Long, List<QuestionOption>> optionsByQuestion = loadOptionsByQuestion(orderedQuestions);
        List<PresentationEntry> presentationOrder = buildPresentationOrder(
                orderedQuestions,
                optionsByQuestion,
                quiz.isShuffleQuestions(),
                quiz.isShuffleOptions(),
                ThreadLocalRandom.current());
        String presentationJson = serializePresentationOrder(presentationOrder);

        QuizAttempt created = quizAttemptRepository.saveAndFlush(
                new QuizAttempt(quiz.getId(), user.getId(), serverNow, effectiveEndTime, presentationJson));
        return buildAttemptResponse(quiz, created, serverNow, orderedQuestions, optionsByQuestion);
    }

    /** Spec §5.2: Effective End Time = min(Deadline, Start Time + Time Limit). */
    static Instant computeEffectiveEndTime(Instant startTime, Integer timeLimitMinutes, Instant deadline) {
        Instant limitEnd = startTime.plus(Duration.ofMinutes(timeLimitMinutes));
        if (deadline == null) {
            return limitEnd;
        }
        return deadline.isBefore(limitEnd) ? deadline : limitEnd;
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
        if (!EligibilityPolicy.isEligible(member.getJoinedAt(), quiz.getDeadline())) {
            throw QuizService.quizNotEligible();
        }
        return new LockedStartContext(quiz, member);
    }

    private Map<Long, List<QuestionOption>> loadOptionsByQuestion(List<Question> questions) {
        if (questions.isEmpty()) {
            return Map.of();
        }
        List<Long> qIds = questions.stream().map(Question::getId).toList();
        return questionOptionRepository.findByQuestionIdInOrderByIdAsc(qIds)
                .stream()
                .collect(Collectors.groupingBy(QuestionOption::getQuestionId));
    }

    /**
     * QZ-05.01 & QZ-05.02: Tạo danh sách ID câu hỏi và ID 4 lựa chọn cho Attempt (thuần hàm, nhận {@link Random}
     * để kiểm thử xác định):
     *  - Đọc `shuffleQuestions` và `shuffleOptions` độc lập — mỗi cờ chỉ trộn phần tương ứng.
     *  - Kiểm toàn vẹn trước khi sinh: có ít nhất 1 câu, không trùng `questionId`, mỗi câu có đủ đúng 4 lựa chọn
     *    khác nhau thuộc đúng câu hỏi đó (`Spec.md` QZ-02/QZ-03/QZ-05).
     */
    static List<PresentationEntry> buildPresentationOrder(List<Question> orderedQuestions,
                                                          Map<Long, List<QuestionOption>> optionsByQuestion,
                                                          boolean shuffleQuestions,
                                                          boolean shuffleOptions,
                                                          Random random) {
        Objects.requireNonNull(random, "Random không được rỗng");
        if (orderedQuestions == null || orderedQuestions.isEmpty()) {
            throw new IllegalStateException("Quiz phải có ít nhất 1 câu hỏi để tạo presentation_order");
        }
        Map<Long, List<QuestionOption>> safeOptionsMap = optionsByQuestion != null ? optionsByQuestion : Map.of();

        Set<Long> seenQuestionIds = new LinkedHashSet<>(orderedQuestions.size());
        Map<Long, List<Long>> validatedOptionIdsByQuestion = new LinkedHashMap<>(orderedQuestions.size());
        for (Question q : orderedQuestions) {
            if (q == null || q.getId() == null) {
                throw new IllegalStateException("Câu hỏi không hợp lệ khi tạo presentation_order");
            }
            if (!seenQuestionIds.add(q.getId())) {
                throw new IllegalStateException("Trùng questionId trong đề: " + q.getId());
            }

            List<QuestionOption> opts = safeOptionsMap.get(q.getId());
            if (opts == null || opts.size() != 4) {
                int actual = opts == null ? 0 : opts.size();
                throw new IllegalStateException(
                        "Câu hỏi " + q.getId() + " phải có đủ 4 lựa chọn, thực tế: " + actual);
            }

            Set<Long> seenOptionIds = new LinkedHashSet<>(4);
            List<Long> optionIds = new ArrayList<>(4);
            for (QuestionOption opt : opts) {
                if (opt == null || opt.getId() == null) {
                    throw new IllegalStateException("Lựa chọn không hợp lệ ở câu hỏi " + q.getId());
                }
                if (!q.getId().equals(opt.getQuestionId())) {
                    throw new IllegalStateException(
                            "Lựa chọn " + opt.getId() + " không thuộc câu hỏi " + q.getId());
                }
                if (!seenOptionIds.add(opt.getId())) {
                    throw new IllegalStateException(
                            "Trùng optionId " + opt.getId() + " ở câu hỏi " + q.getId());
                }
                optionIds.add(opt.getId());
            }
            validatedOptionIdsByQuestion.put(q.getId(), optionIds);
        }

        List<Long> questionIds = new ArrayList<>(seenQuestionIds);
        if (shuffleQuestions) {
            Collections.shuffle(questionIds, random);
        }

        List<PresentationEntry> entries = new ArrayList<>(questionIds.size());
        for (Long qId : questionIds) {
            List<Long> optionIds = new ArrayList<>(validatedOptionIdsByQuestion.get(qId));
            if (shuffleOptions) {
                Collections.shuffle(optionIds, random);
            }
            entries.add(new PresentationEntry(qId, List.copyOf(optionIds)));
        }
        return List.copyOf(entries);
    }

    private String serializePresentationOrder(List<PresentationEntry> entries) {
        try {
            return objectMapper.writeValueAsString(entries);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Không thể tuần tự hóa presentation_order", e);
        }
    }

    private QuizAttemptResponse buildAttemptResponse(Quiz quiz, QuizAttempt attempt, Instant serverNow) {
        List<Question> questions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId());
        Map<Long, List<QuestionOption>> optionsByQuestion = loadOptionsByQuestion(questions);
        return buildAttemptResponse(quiz, attempt, serverNow, questions, optionsByQuestion);
    }

    private QuizAttemptResponse buildAttemptResponse(Quiz quiz, QuizAttempt attempt, Instant serverNow,
                                                     List<Question> questions,
                                                     Map<Long, List<QuestionOption>> optionsByQuestion) {
        Map<Long, Question> questionById = new LinkedHashMap<>();
        for (Question q : questions) {
            questionById.put(q.getId(), q);
        }
        Map<Long, QuestionOption> optionById = new LinkedHashMap<>();
        for (List<QuestionOption> opts : optionsByQuestion.values()) {
            for (QuestionOption o : opts) {
                optionById.put(o.getId(), o);
            }
        }

        List<PresentationEntry> order;
        try {
            order = objectMapper.readValue(attempt.getPresentationOrder(), PRESENTATION_LIST_TYPE);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Không thể đọc presentation_order", e);
        }

        List<AttemptQuestionResponse> renderedQuestions = new ArrayList<>();
        for (PresentationEntry entry : order) {
            Question q = questionById.get(entry.questionId());
            if (q == null) continue;
            List<AttemptOptionResponse> renderedOpts = new ArrayList<>();
            for (Long optId : entry.optionIds()) {
                QuestionOption opt = optionById.get(optId);
                if (opt != null && q.getId().equals(opt.getQuestionId())) {
                    renderedOpts.add(AttemptOptionResponse.from(opt));
                }
            }
            renderedQuestions.add(new AttemptQuestionResponse(q.getId(), q.getContent(), renderedOpts));
        }

        Map<Long, Long> savedAnswers = new LinkedHashMap<>();
        for (QuizAnswer ans : quizAnswerRepository.findByAttemptId(attempt.getId())) {
            if (ans.getSelectedOptionId() != null) {
                savedAnswers.put(ans.getQuestionId(), ans.getSelectedOptionId());
            }
        }

        return new QuizAttemptResponse(
                attempt.getId(),
                attempt.getQuizId(),
                attempt.getStudentId(),
                quiz.getTitle(),
                attempt.getStatus(),
                attempt.getStartTime(),
                attempt.getEffectiveEndTime(),
                attempt.getSubmitTime(),
                serverNow,
                attempt.getScore(),
                renderedQuestions,
                savedAnswers
        );
    }
}
