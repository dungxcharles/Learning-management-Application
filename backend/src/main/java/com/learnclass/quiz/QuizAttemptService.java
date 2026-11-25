package com.learnclass.quiz;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.quiz.dto.AttemptOptionResponse;
import com.learnclass.quiz.dto.AttemptQuestionResponse;
import com.learnclass.quiz.dto.QuizAttemptResponse;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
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

    private static final TypeReference<List<PresentationEntry>> PRESENTATION_LIST_TYPE = new TypeReference<>() {};

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final ClassMemberRepository classMemberRepository;
    private final ObjectMapper objectMapper;

    public QuizAttemptService(QuizRepository quizRepository,
                              QuestionRepository questionRepository,
                              QuestionOptionRepository questionOptionRepository,
                              QuizAttemptRepository quizAttemptRepository,
                              ClassMemberRepository classMemberRepository,
                              ObjectMapper objectMapper) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.classMemberRepository = classMemberRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public QuizAttemptResponse startOrResume(Long quizId) {
        return startOrResumeAt(quizId, CurrentUser.get(), Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    @Transactional
    QuizAttemptResponse startOrResumeAt(Long quizId, User user, Instant serverNow) {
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
        if (quiz.getDeadline() != null && member.getJoinedAt().isAfter(quiz.getDeadline())) {
            throw new BusinessException(403, "QUIZ_NOT_ELIGIBLE", "Bạn tham gia lớp sau hạn nộp của Quiz này");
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
     * QZ-05.01: Đọc cấu hình `shuffleQuestions` và `shuffleOptions` độc lập —
     * mỗi cờ chỉ trộn phần tương ứng và giữ nguyên phần còn lại theo thứ tự gốc.
     */
    static List<PresentationEntry> buildPresentationOrder(List<Question> orderedQuestions,
                                                          Map<Long, List<QuestionOption>> optionsByQuestion,
                                                          boolean shuffleQuestions,
                                                          boolean shuffleOptions,
                                                          Random random) {
        List<Question> questionOrder = new ArrayList<>(orderedQuestions);
        if (shuffleQuestions) {
            Collections.shuffle(questionOrder, random);
        }

        List<PresentationEntry> entries = new ArrayList<>(questionOrder.size());
        for (Question q : questionOrder) {
            List<Long> optionIds = new ArrayList<>(
                    optionsByQuestion.getOrDefault(q.getId(), List.of())
                            .stream()
                            .map(QuestionOption::getId)
                            .toList());
            if (shuffleOptions) {
                Collections.shuffle(optionIds, random);
            }
            entries.add(new PresentationEntry(q.getId(), List.copyOf(optionIds)));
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
                if (opt != null) {
                    renderedOpts.add(AttemptOptionResponse.from(opt));
                }
            }
            renderedQuestions.add(new AttemptQuestionResponse(q.getId(), q.getContent(), renderedOpts));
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
                renderedQuestions
        );
    }
}
