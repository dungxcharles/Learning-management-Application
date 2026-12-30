package com.learnclass.quiz;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.common.DbClock;
import com.learnclass.common.DeadlineRange;
import com.learnclass.common.EligibilityPolicy;
import com.learnclass.notification.NotificationEventStore;
import com.learnclass.notification.NotificationProducer;
import com.learnclass.quiz.dto.CreateQuizRequest;
import com.learnclass.quiz.dto.QuestionOptionRequest;
import com.learnclass.quiz.dto.QuestionRequest;
import com.learnclass.quiz.dto.QuestionResponse;
import com.learnclass.quiz.dto.QuizResponse;
import com.learnclass.quiz.dto.UpdateQuestionsRequest;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * QZ module service — Spec §7.4, §5.1, §8.2.
 *
 * QZ-01.02:
 *  - PESSIMISTIC_WRITE lock dòng `classes` trước khi insert Quiz (bàn giao CL-05.02).
 *  - Chỉ Teacher chủ lớp được tạo Quiz (403/404).
 *  - DRAFT chỉ bắt buộc title (3–200 sau trim); description ≤ 5000, timeLimit nếu có phải 1–180 phút.
 *
 * QZ-01.03:
 *  - Tách truy vấn Teacher và Student: Teacher chủ lớp thấy cả DRAFT và PUBLISHED;
 *    Student thành viên chỉ thấy PUBLISHED và không truy cập trực tiếp được DRAFT.
 */
@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAutoSubmitService quizAutoSubmitService;
    private final ClassRepository classRepository;
    private final ClassMemberRepository classMemberRepository;
    private final NotificationProducer notificationProducer;
    private final DbClock dbClock;

    public QuizService(QuizRepository quizRepository,
                       QuestionRepository questionRepository,
                       QuestionOptionRepository questionOptionRepository,
                       QuizAttemptRepository quizAttemptRepository,
                       QuizAutoSubmitService quizAutoSubmitService,
                       ClassRepository classRepository,
                       ClassMemberRepository classMemberRepository,
                       NotificationProducer notificationProducer,
                       DbClock dbClock) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.quizAutoSubmitService = quizAutoSubmitService;
        this.classRepository = classRepository;
        this.classMemberRepository = classMemberRepository;
        this.notificationProducer = notificationProducer;
        this.dbClock = dbClock;
    }

    // ================= QZ-01 =================

    /**
     * SUP-01: cố ý KHÔNG bọc `@Transactional`. Đường đọc này có thể gọi `tryAutoSubmitAttempt` (`REQUIRES_NEW`);
     * nếu bọc giao dịch bên ngoài, mỗi request giữ 2 connection và pool sẽ cạn khi cả lớp cùng hết giờ.
     */
    public List<QuizResponse> listByClass(Long classId) {
        Clazz clazz = classRepository.findById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        User user = CurrentUser.get();
        boolean owner = isOwner(clazz, user);
        List<Quiz> quizzes;
        if (owner) {
            quizzes = quizRepository.findByClassIdOrderByCreatedAtDescIdDesc(classId);
        } else {
            ClassMember membership = classMemberRepository.findByClassIdAndStudentId(classId, user.getId())
                    .filter(m -> user.getRole() == Role.STUDENT)
                    .orElseThrow(() -> new BusinessException(403, "FORBIDDEN",
                            "Bạn không có quyền xem danh sách Quiz của lớp này"));
            quizzes = quizRepository.findByClassIdAndStatusOrderByCreatedAtDescIdDesc(classId, QuizStatus.PUBLISHED);
            // CL-06.02 (§5.5, U-08): ẩn Quiz đã đóng TRƯỚC thời điểm Student vào lớp.
            Instant joinedAt = membership.getJoinedAt();
            quizzes = quizzes.stream()
                    .filter(q -> EligibilityPolicy.isEligible(joinedAt, q.getDeadline()))
                    .toList();
        }
        if (quizzes.isEmpty()) {
            return List.of();
        }
        Instant serverNow = Instant.now();
        List<Long> quizIds = quizzes.stream().map(Quiz::getId).toList();
        Map<Long, Long> questionCounts = new LinkedHashMap<>();
        for (Object[] row : questionRepository.countGroupedByQuizIds(quizIds)) {
            questionCounts.put((Long) row[0], ((Number) row[1]).longValue());
        }
        if (owner) {
            Map<Long, Long> attemptCounts = new LinkedHashMap<>();
            for (Object[] row : quizAttemptRepository.countGroupedByQuizIds(quizIds)) {
                attemptCounts.put((Long) row[0], ((Number) row[1]).longValue());
            }
            return quizzes.stream()
                    .map(q -> QuizResponse.forTeacher(
                            q,
                            questionCounts.getOrDefault(q.getId(), 0L),
                            attemptCounts.getOrDefault(q.getId(), 0L),
                            serverNow))
                    .toList();
        }
        Map<Long, QuizAttempt> attemptsByQuizId = new LinkedHashMap<>();
        for (QuizAttempt attempt : quizAttemptRepository.findByQuizIdInAndStudentId(quizIds, user.getId())) {
            QuizAttempt resolved = attempt;
            if (quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(attempt, serverNow)) {
                QuizAutoSubmitService.AutoSubmitOutcome outcome =
                        quizAutoSubmitService.tryAutoSubmitAttempt(attempt.getId(), serverNow);
                if (outcome != null && outcome.attempt() != null) {
                    resolved = outcome.attempt();
                }
            }
            attemptsByQuizId.put(resolved.getQuizId(), resolved);
        }
        return quizzes.stream()
                .map(q -> QuizResponse.forStudent(
                        q,
                        questionCounts.getOrDefault(q.getId(), 0L),
                        attemptsByQuizId.get(q.getId()),
                        serverNow))
                .toList();
    }

    /** SUP-01: cố ý KHÔNG bọc `@Transactional`, lý do như `listByClass`. */
    public QuizResponse getDetail(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        Clazz clazz = classRepository.findById(quiz.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        User user = CurrentUser.get();
        Instant serverNow = Instant.now();
        if (isOwner(clazz, user)) {
            long questionCount = questionRepository.countByQuizId(quiz.getId());
            long attemptCount = quizAttemptRepository.countByQuizId(quiz.getId());
            return QuizResponse.forTeacher(quiz, questionCount, attemptCount, serverNow);
        }
        if (isStudentMember(clazz.getId(), user)) {
            if (quiz.getStatus() != QuizStatus.PUBLISHED) {
                throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz");
            }
            ClassMember membership = classMemberRepository.findByClassIdAndStudentId(clazz.getId(), user.getId())
                    .orElseThrow(() -> new BusinessException(403, "FORBIDDEN",
                            "Bạn không có quyền truy cập Quiz này"));
            // CL-06.03 (§5.5): link trực tiếp không lách được điều kiện CL-06 — cùng
            // errorCode/message với QZ-04 (start attempt) qua quizNotEligible().
            if (!EligibilityPolicy.isEligible(membership.getJoinedAt(), quiz.getDeadline())) {
                throw quizNotEligible();
            }
            long questionCount = questionRepository.countByQuizId(quiz.getId());
            QuizAttempt attempt = quizAttemptRepository.findByQuizIdAndStudentId(quiz.getId(), user.getId()).orElse(null);
            if (attempt != null && quizAutoSubmitService.isEligibleForReadTriggeredAutoSubmit(attempt, serverNow)) {
                QuizAutoSubmitService.AutoSubmitOutcome outcome =
                        quizAutoSubmitService.tryAutoSubmitAttempt(attempt.getId(), serverNow);
                if (outcome != null && outcome.attempt() != null) {
                    attempt = outcome.attempt();
                }
            }
            return QuizResponse.forStudent(quiz, questionCount, attempt, serverNow);
        }
        throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền truy cập Quiz này");
    }

    @Transactional
    public QuizResponse createDraft(Long classId, CreateQuizRequest req) {
        Clazz clazz = classRepository.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);

        CreateQuizRequest body = req == null
                ? new CreateQuizRequest(null, null, null, null, null, null)
                : req;

        Map<String, String> errors = validateDraft(body);
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }

        Quiz quiz = new Quiz(
                clazz.getId(),
                body.title().trim(),
                normalizeDescription(body.description()),
                body.deadline() == null ? null : body.deadline().truncatedTo(ChronoUnit.MICROS),
                body.timeLimit(),
                Boolean.TRUE.equals(body.shuffleQuestions()),
                Boolean.TRUE.equals(body.shuffleOptions())
        );
        return QuizResponse.from(quizRepository.saveAndFlush(quiz));
    }

    /** QZ-11: all writes serialize with start; extension also locks the open attempts. */
    @Transactional
    public QuizResponse updateMetadata(Long quizId, CreateQuizRequest req) {
        Quiz quiz = quizRepository.lockById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        Clazz clazz = classRepository.findById(quiz.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);
        long attemptCount = quizAttemptRepository.countByQuizId(quizId);
        boolean locked = attemptCount > 0;
        CreateQuizRequest body = req == null
                ? new CreateQuizRequest(null, null, null, null, null, null)
                : req;
        if (locked) QuizEditPolicy.requireUnchangedStructure(quiz, body);
        Instant nextDeadline = locked && body.deadline() == null ? quiz.getDeadline() : body.deadline();
        // Compare and return the same precision PostgreSQL can persist.
        if (nextDeadline != null) nextDeadline = nextDeadline.truncatedTo(ChronoUnit.MICROS);
        Integer nextLimit = locked && body.timeLimit() == null ? quiz.getTimeLimit() : body.timeLimit();
        Map<String, String> errors = validateDraft(body);
        if (quiz.getStatus() == QuizStatus.PUBLISHED) {
            // QZ-11 permits editing a published quiz with zero attempts even after its deadline.
            if (nextDeadline == null) {
                errors.put("deadline", "Hạn nộp là bắt buộc cho Quiz đã giao");
            } else if (!locked && !Objects.equals(nextDeadline, quiz.getDeadline())
                    && !nextDeadline.isAfter(Instant.now())) {
                // KT-006: an expired deadline may be kept, but a changed one must be in the future.
                errors.putIfAbsent("deadline", "Hạn mới phải ở trong tương lai");
            }
            if (nextLimit == null) {
                errors.put("timeLimit", "Thời gian làm bài phải từ 1 đến 180 phút");
            }
        }
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }

        if (locked && !Objects.equals(nextDeadline, quiz.getDeadline())) {
            List<QuizAttempt> open = quizAttemptRepository.lockByQuizIdAndStatus(quizId, QuizAttemptStatus.IN_PROGRESS);
            // Check server time after acquiring every lock; a wait must not reopen a closed quiz.
            QuizEditPolicy.requireAllowedExtension(quiz.getDeadline(), nextDeadline, Instant.now());
            for (QuizAttempt attempt : open) {
                attempt.setEffectiveEndTime(QuizAttemptService.computeEffectiveEndTime(
                        attempt.getStartTime(), quiz.getTimeLimit(), nextDeadline));
            }
        }

        quiz.setTitle(body.title().trim());
        quiz.setDescription(normalizeDescription(body.description()));
        quiz.setDeadline(nextDeadline);
        quiz.setTimeLimit(nextLimit);
        if (!locked || body.shuffleQuestions() != null) quiz.setShuffleQuestions(Boolean.TRUE.equals(body.shuffleQuestions()));
        if (!locked || body.shuffleOptions() != null) quiz.setShuffleOptions(Boolean.TRUE.equals(body.shuffleOptions()));
        return QuizResponse.forTeacher(quizRepository.saveAndFlush(quiz),
                questionRepository.countByQuizId(quizId), attemptCount, Instant.now());
    }

    @Transactional
    public void delete(Long quizId) {
        Quiz quiz = quizRepository.lockById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        Clazz clazz = classRepository.findById(quiz.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);
        if (quizAttemptRepository.existsByQuizId(quizId)) {
            throw new BusinessException(409, "QUIZ_HAS_ATTEMPTS", "Không thể xóa Quiz đã có lượt làm");
        }
        // Question/option children cascade in the schema; attempts are never cascaded.
        quizRepository.delete(quiz);
        quizRepository.flush();
    }

    // ================= QZ-02 =================

    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsForTeacher(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        Clazz clazz = classRepository.findById(quiz.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);

        List<Question> questions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quizId);
        if (questions.isEmpty()) {
            return List.of();
        }
        List<Long> qIds = questions.stream().map(Question::getId).toList();
        Map<Long, List<QuestionOption>> optionsByQuestion = questionOptionRepository
                .findByQuestionIdInOrderByIdAsc(qIds)
                .stream()
                .collect(Collectors.groupingBy(QuestionOption::getQuestionId));

        return questions.stream()
                .map(q -> QuestionResponse.from(q, optionsByQuestion.getOrDefault(q.getId(), List.of())))
                .toList();
    }

    @Transactional
    public List<QuestionResponse> replaceQuestions(Long quizId, UpdateQuestionsRequest req) {
        Quiz quiz = quizRepository.lockById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        Clazz clazz = classRepository.findById(quiz.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);
        requireUnlockedForStructureEdit(quiz.getId());

        Map<String, String> errors = validateQuestions(req, quiz.getStatus());
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }

        questionRepository.deleteByQuizId(quiz.getId());
        questionRepository.flush();

        List<QuestionResponse> savedResponses = new ArrayList<>();
        List<QuestionRequest> items = req.questions();
        for (int i = 0; i < items.size(); i++) {
            QuestionRequest item = items.get(i);
            Question savedQ = questionRepository.saveAndFlush(
                    new Question(quiz.getId(), item.content().trim(), i));
            List<QuestionOption> optsToSave = item.options().stream()
                    .map(opt -> new QuestionOption(
                            savedQ.getId(),
                            opt.content().trim(),
                            Boolean.TRUE.equals(opt.isCorrect())))
                    .toList();
            List<QuestionOption> savedOpts = questionOptionRepository.saveAllAndFlush(optsToSave);
            savedResponses.add(QuestionResponse.from(savedQ, savedOpts));
        }
        return savedResponses;
    }

    // ================= QZ-03 =================

    /**
     * QZ-03.01..QZ-03.04: POST /quizzes/{id}/publish.
     *  - QZ-03.01: Khóa `quiz` (PESSIMISTIC_WRITE) → kiểm tồn tại (404), chủ lớp (403), trạng thái DRAFT (409).
     *  - QZ-03.02: Gom lỗi cấu hình (title, deadline tương lai theo giờ server UTC §5.2/NFR-07,
     *    timeLimit 1–180 phút, số câu ≥1) vào map `fieldErrors`.
     *  - QZ-03.03: Kiểm từng câu trong DB (nội dung 1–2000, đủ 4 lựa chọn 1–500 khác rỗng, đúng 1 đáp án đúng)
     *    và gom `questions[i].*` vào cùng map `fieldErrors` → 400 VALIDATION_ERROR, giữ DRAFT (AC-QZ-02, TC-QZ-02-02).
     *  - QZ-03.04: Chuyển trạng thái sang PUBLISHED trong cùng transaction và trả QuizResponse kèm questionCount.
     */
    @Transactional
    public QuizResponse publish(Long quizId) {
        Quiz quiz = loadDraftForPublish(quizId);
        Map<String, String> errors = new LinkedHashMap<>();
        List<Question> questions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId());
        Instant validationNow = dbClock.now();
        validatePublishConfig(quiz, questions.size(), validationNow, errors);
        if (!questions.isEmpty()) {
            List<Long> qIds = questions.stream().map(Question::getId).toList();
            Map<Long, List<QuestionOption>> optionsByQuestion = questionOptionRepository
                    .findByQuestionIdInOrderByIdAsc(qIds)
                    .stream()
                    .collect(Collectors.groupingBy(QuestionOption::getQuestionId));
            validatePublishQuestions(questions, optionsByQuestion, errors);
        }
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Quiz chưa đủ điều kiện để giao", errors);
        }
        // STAB-10.03: linearization clock_timestamp() taken after locks & validation under FOR SHARE on notification_state
        NotificationEventStore.LinearizationState state = notificationProducer.lockStateAndFetchClock();
        Instant publishNow = state.serverNow();
        if (quiz.getDeadline() == null || !quiz.getDeadline().isAfter(publishNow)) {
            errors.put("deadline", "Hạn nộp phải lớn hơn thời điểm hiện tại");
            throw new BusinessException(400, "VALIDATION_ERROR", "Quiz chưa đủ điều kiện để giao", errors);
        }
        quiz.publish(publishNow);
        Quiz saved = quizRepository.saveAndFlush(quiz);
        notificationProducer.onQuizPublished(saved, CurrentUser.get().getId(), state);
        return QuizResponse.from(saved, questions.size());
    }

    static void validatePublishQuestions(List<Question> questions,
                                         Map<Long, List<QuestionOption>> optionsByQuestion,
                                         Map<String, String> errors) {
        for (int i = 0; i < questions.size(); i++) {
            String prefix = "questions[" + i + "]";
            Question q = questions.get(i);
            String qContent = q.getContent() == null ? "" : q.getContent().trim();
            if (qContent.isEmpty()) {
                errors.put(prefix + ".content", "Nội dung câu hỏi không được để trống");
            } else if (qContent.length() > 2000) {
                errors.put(prefix + ".content", "Nội dung câu hỏi tối đa 2000 ký tự");
            }

            List<QuestionOption> opts = optionsByQuestion.getOrDefault(q.getId(), List.of());
            if (opts.size() != 4) {
                errors.put(prefix + ".options", "Mỗi câu hỏi phải có đúng 4 lựa chọn");
            }
            int correctCount = 0;
            for (int j = 0; j < opts.size(); j++) {
                QuestionOption opt = opts.get(j);
                String optContent = opt.getContent() == null ? "" : opt.getContent().trim();
                if (optContent.isEmpty()) {
                    errors.put(prefix + ".options[" + j + "].content", "Nội dung lựa chọn không được để trống");
                } else if (optContent.length() > 500) {
                    errors.put(prefix + ".options[" + j + "].content", "Nội dung lựa chọn tối đa 500 ký tự");
                }
                if (opt.isCorrect()) {
                    correctCount++;
                }
            }
            if (opts.size() == 4 && correctCount != 1) {
                errors.put(prefix + ".correctOption", "Mỗi câu hỏi phải có đúng 1 đáp án đúng");
            }
        }
    }

    static void validatePublishConfig(Quiz quiz, long questionCount, Instant serverNow, Map<String, String> errors) {
        String title = quiz.getTitle() == null ? "" : quiz.getTitle().trim();
        if (title.isEmpty()) {
            errors.put("title", "Tiêu đề không được để trống");
        } else if (title.length() < 3 || title.length() > 200) {
            errors.put("title", "Tiêu đề phải từ 3 đến 200 ký tự");
        }
        if (quiz.getDeadline() == null) {
            errors.put("deadline", "Hạn nộp là bắt buộc khi giao Quiz");
        } else if (!quiz.getDeadline().isAfter(serverNow)) {
            errors.put("deadline", "Hạn nộp phải lớn hơn thời điểm hiện tại");
        }
        if (quiz.getTimeLimit() == null || quiz.getTimeLimit() < 1 || quiz.getTimeLimit() > 180) {
            errors.put("timeLimit", "Thời gian làm bài phải từ 1 đến 180 phút");
        }
        if (questionCount < 1) {
            errors.put("questions", "Quiz phải có ít nhất 1 câu hỏi trước khi giao");
        }
    }

    Quiz loadDraftForPublish(Long quizId) {
        // STAB-10.03: đọc scalar classId không nạp entity vào L1 cache → khóa `classes` → khóa `quiz` → kiểm lại quyền/trạng thái mới nhất
        Long classId = quizRepository.findClassIdById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        Clazz clazz = classRepository.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        Quiz quiz = quizRepository.lockById(quizId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz"));
        if (!quiz.getClassId().equals(clazz.getId())) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy Quiz");
        }
        requireOwner(clazz);
        if (quiz.getStatus() != QuizStatus.DRAFT) {
            throw new BusinessException(409, "QUIZ_ALREADY_PUBLISHED", "Quiz đã được giao trước đó");
        }
        return quiz;
    }

    // ================= helpers =================

    /**
     * CL-06.03 — Quiz đã đóng trước thời điểm Student vào lớp: một nguồn duy nhất cho
     * errorCode/message, dùng chung với QZ-04 (start attempt) để mọi route trả giống nhau.
     */
    static final String QUIZ_NOT_ELIGIBLE_CODE = "QUIZ_NOT_ELIGIBLE";
    static final String QUIZ_NOT_ELIGIBLE_MESSAGE = "Bạn tham gia lớp sau hạn nộp của Quiz này";

    static BusinessException quizNotEligible() {
        return new BusinessException(403, QUIZ_NOT_ELIGIBLE_CODE, QUIZ_NOT_ELIGIBLE_MESSAGE);
    }

    /** Ma trận §4.2: Tạo/Sửa/Xóa/Giao Quiz — chỉ Teacher chủ lớp. */
    private static void requireOwner(Clazz clazz) {
        if (!isOwner(clazz, CurrentUser.get())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới có quyền này");
        }
    }

    private static boolean isOwner(Clazz clazz, User user) {
        return user.getRole() == Role.TEACHER && clazz.getTeacherId().equals(user.getId());
    }

    private boolean isStudentMember(Long classId, User user) {
        return user.getRole() == Role.STUDENT
                && classMemberRepository.existsByClassIdAndStudentId(classId, user.getId());
    }

    /**
     * QZ-02.03 / QZ-11 (§5.4, §11 case 3): Kiểm tra lại trạng thái mới nhất trong DB dưới khóa
     * PESSIMISTIC_WRITE trên dòng `quiz` (`quizRepository.lockById`). Khi đã có ≥1 bản ghi
     * `quiz_attempt`, khóa chỉnh sửa cấu trúc câu hỏi và trả `409 QUIZ_LOCKED`.
     */
    private void requireUnlockedForStructureEdit(Long quizId) {
        if (quizAttemptRepository.existsByQuizId(quizId)) {
            throw new BusinessException(409, "QUIZ_LOCKED",
                    "Quiz đã có học sinh bắt đầu làm, không thể chỉnh sửa câu hỏi");
        }
    }

    /** §5.1 & QZ-01: DRAFT bắt buộc title 3–200 sau trim; description ≤ 5000; timeLimit nếu có 1–180 phút. */
    private static Map<String, String> validateDraft(CreateQuizRequest req) {
        Map<String, String> errors = new LinkedHashMap<>();
        String title = req.title() == null ? "" : req.title().trim();
        if (title.isEmpty()) {
            errors.put("title", "Tiêu đề không được để trống");
        } else if (title.length() < 3 || title.length() > 200) {
            errors.put("title", "Tiêu đề phải từ 3 đến 200 ký tự");
        }
        if (req.description() != null && req.description().trim().length() > 5000) {
            errors.put("description", "Mô tả tối đa 5000 ký tự");
        }
        if (DeadlineRange.isOutside(req.deadline())) {
            errors.put("deadline", DeadlineRange.MESSAGE);
        }
        if (req.timeLimit() != null && (req.timeLimit() < 1 || req.timeLimit() > 180)) {
            errors.put("timeLimit", "Thời gian làm bài phải từ 1 đến 180 phút");
        }
        return errors;
    }

    private static String normalizeDescription(String raw) {
        if (raw == null) return null;
        String d = raw.trim();
        return d.isEmpty() ? null : d;
    }

    /**
     * §5.1 & QZ-02: Mỗi câu 1–2000 ký tự sau trim, đúng 4 lựa chọn (1–500 ký tự), đúng 1 đáp án đúng.
     * Quiz đã PUBLISHED phải giữ ít nhất 1 câu hỏi (bất biến QZ-03 / QZ-09); DRAFT cho phép danh sách rỗng.
     */
    private static Map<String, String> validateQuestions(UpdateQuestionsRequest req, QuizStatus status) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (req == null || req.questions() == null) {
            errors.put("questions", "Danh sách câu hỏi không được để trống");
            return errors;
        }
        List<QuestionRequest> questions = req.questions();
        if (status == QuizStatus.PUBLISHED && questions.isEmpty()) {
            errors.put("questions", "Quiz đã giao phải có ít nhất 1 câu hỏi");
            return errors;
        }
        for (int i = 0; i < questions.size(); i++) {
            String prefix = "questions[" + i + "]";
            QuestionRequest q = questions.get(i);
            if (q == null) {
                errors.put(prefix, "Câu hỏi không hợp lệ");
                continue;
            }
            String qContent = q.content() == null ? "" : q.content().trim();
            if (qContent.isEmpty()) {
                errors.put(prefix + ".content", "Nội dung câu hỏi không được để trống");
            } else if (qContent.length() > 2000) {
                errors.put(prefix + ".content", "Nội dung câu hỏi tối đa 2000 ký tự");
            }

            List<QuestionOptionRequest> opts = q.options();
            if (opts == null || opts.size() != 4) {
                errors.put(prefix + ".options", "Mỗi câu hỏi phải có đúng 4 lựa chọn");
            }
            if (opts != null) {
                int correctCount = 0;
                for (int j = 0; j < opts.size(); j++) {
                    QuestionOptionRequest opt = opts.get(j);
                    String optContent = (opt == null || opt.content() == null) ? "" : opt.content().trim();
                    if (optContent.isEmpty()) {
                        errors.put(prefix + ".options[" + j + "].content", "Nội dung lựa chọn không được để trống");
                    } else if (optContent.length() > 500) {
                        errors.put(prefix + ".options[" + j + "].content", "Nội dung lựa chọn tối đa 500 ký tự");
                    }
                    if (opt != null && Boolean.TRUE.equals(opt.isCorrect())) {
                        correctCount++;
                    }
                }
                if (opts.size() == 4 && correctCount != 1) {
                    errors.put(prefix + ".correctOption", "Mỗi câu hỏi phải có đúng 1 đáp án đúng");
                }
            }
        }
        return errors;
    }
}
