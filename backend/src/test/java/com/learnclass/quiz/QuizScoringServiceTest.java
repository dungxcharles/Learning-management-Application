package com.learnclass.quiz;

import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-09 tests — Tính điểm Quiz dùng chung (Spec QZ-09, AC-QZ-09, §5.1).
 * QZ-09.01: Xác định tập câu hỏi và khóa đáp án chuẩn ở backend từ đề đã chốt (trọng số bằng nhau).
 */
@SpringBootTest
class QuizScoringServiceTest {

    @Autowired
    QuizScoringService quizScoringService;

    @Autowired
    AuthService authService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ClassRepository classRepository;

    @Autowired
    QuizRepository quizRepository;

    @Autowired
    QuestionRepository questionRepository;

    @Autowired
    QuestionOptionRepository questionOptionRepository;

    @Autowired
    QuizAttemptRepository quizAttemptRepository;

    @Autowired
    QuizAnswerRepository quizAnswerRepository;

    @Autowired
    JdbcTemplate jdbc;

    private Clazz clazz;

    @BeforeEach
    void setUp() {
        cleanDb();
        authService.register(new RegisterRequest("qz09_teacher", "secret123", "secret123", "Teacher QZ09", Role.TEACHER.name()));
        User teacher = userRepository.findByUsername("qz09_teacher").orElseThrow();
        clazz = classRepository.save(new Clazz("Scoring Class", "Desc", "QZ0901", teacher.getId()));
    }

    @AfterEach
    void tearDown() {
        cleanDb();
    }

    private void cleanDb() {
        jdbc.update("DELETE FROM quiz_answer");
        jdbc.update("DELETE FROM quiz_attempt");
        jdbc.update("DELETE FROM question_option");
        jdbc.update("DELETE FROM question");
        jdbc.update("DELETE FROM quiz");
        jdbc.update("DELETE FROM document");
        jdbc.update("DELETE FROM class_member");
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void loadAnswerKey_resolvesLockedQuestionSetAndCorrectOptionIdsScopedToQuiz_QZ0901() {
        Instant deadline = Instant.now().plusSeconds(3600);
        Quiz quiz1 = new Quiz(clazz.getId(), "Quiz 1 (3 Qs)", "Desc", deadline, 30, true, true);
        quiz1.setStatus(QuizStatus.PUBLISHED);
        quiz1 = quizRepository.saveAndFlush(quiz1);

        Question q1 = questionRepository.saveAndFlush(new Question(quiz1.getId(), "Q1", 0));
        List<QuestionOption> q1Opts = questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q1.getId(), "A", false),
                new QuestionOption(q1.getId(), "B", true),
                new QuestionOption(q1.getId(), "C", false),
                new QuestionOption(q1.getId(), "D", false)
        ));

        Question q2 = questionRepository.saveAndFlush(new Question(quiz1.getId(), "Q2", 1));
        List<QuestionOption> q2Opts = questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q2.getId(), "A", false),
                new QuestionOption(q2.getId(), "B", false),
                new QuestionOption(q2.getId(), "C", false),
                new QuestionOption(q2.getId(), "D", true)
        ));

        Question q3 = questionRepository.saveAndFlush(new Question(quiz1.getId(), "Q3", 2));
        List<QuestionOption> q3Opts = questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q3.getId(), "A", true),
                new QuestionOption(q3.getId(), "B", false),
                new QuestionOption(q3.getId(), "C", false),
                new QuestionOption(q3.getId(), "D", false)
        ));

        // Seed a second quiz to ensure no cross-quiz leakage
        Quiz quiz2 = new Quiz(clazz.getId(), "Quiz 2 (1 Q)", "Desc", deadline, 15, false, false);
        quiz2.setStatus(QuizStatus.PUBLISHED);
        quiz2 = quizRepository.saveAndFlush(quiz2);
        Question otherQ = questionRepository.saveAndFlush(new Question(quiz2.getId(), "Other Q", 0));
        questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(otherQ.getId(), "A", true),
                new QuestionOption(otherQ.getId(), "B", false),
                new QuestionOption(otherQ.getId(), "C", false),
                new QuestionOption(otherQ.getId(), "D", false)
        ));

        QuizScoringService.AnswerKey key = quizScoringService.loadAnswerKey(quiz1.getId());
        assertEquals(quiz1.getId(), key.quizId());
        assertEquals(3, key.totalQuestions(), "Total question count must come strictly from locked quiz");
        assertEquals(q1Opts.get(1).getId(), key.correctOptionIdFor(q1.getId()));
        assertEquals(q2Opts.get(3).getId(), key.correctOptionIdFor(q2.getId()));
        assertEquals(q3Opts.get(0).getId(), key.correctOptionIdFor(q3.getId()));
        assertNull(key.correctOptionIdFor(otherQ.getId()), "Questions from another quiz must not be included");
    }

    @Test
    void buildAnswerKey_rejectsEmptyQuiz_zeroCorrect_andMultipleCorrect_QZ0901() {
        // 1. Empty question list
        assertThrows(IllegalStateException.class, () -> QuizScoringService.buildAnswerKey(1L, List.of(), List.of()));

        // Seed a real question in DB to obtain valid IDs for negative cases
        Quiz quiz = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Malformed Quiz", null, Instant.now().plusSeconds(3600), 20, false, false));
        Question q = questionRepository.saveAndFlush(new Question(quiz.getId(), "Bad Q", 0));

        // 2. Question with 0 correct options
        List<QuestionOption> zeroCorrect = questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q.getId(), "A", false),
                new QuestionOption(q.getId(), "B", false),
                new QuestionOption(q.getId(), "C", false),
                new QuestionOption(q.getId(), "D", false)
        ));
        assertThrows(IllegalStateException.class,
                () -> QuizScoringService.buildAnswerKey(quiz.getId(), List.of(q), zeroCorrect));

        // 3. Question with 2 correct options
        zeroCorrect.get(0).setCorrect(true);
        zeroCorrect.get(1).setCorrect(true);
        assertThrows(IllegalStateException.class,
                () -> QuizScoringService.buildAnswerKey(quiz.getId(), List.of(q), zeroCorrect));
    }

    @Test
    void countCorrectAnswers_comparesActualOptionIdRegardlessOfShuffledPresentationOrder_QZ0902() {
        Instant deadline = Instant.now().plusSeconds(3600);
        Quiz quiz = new Quiz(clazz.getId(), "Shuffled Scoring Quiz", "Desc", deadline, 30, true, true);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz = quizRepository.saveAndFlush(quiz);

        Question q1 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q1", 0));
        List<QuestionOption> q1Opts = questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q1.getId(), "Q1 Opt A", true),
                new QuestionOption(q1.getId(), "Q1 Opt B", false),
                new QuestionOption(q1.getId(), "Q1 Opt C", false),
                new QuestionOption(q1.getId(), "Q1 Opt D", false)
        ));

        Question q2 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q2", 1));
        List<QuestionOption> q2Opts = questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q2.getId(), "Q2 Opt A", false),
                new QuestionOption(q2.getId(), "Q2 Opt B", true),
                new QuestionOption(q2.getId(), "Q2 Opt C", false),
                new QuestionOption(q2.getId(), "Q2 Opt D", false)
        ));

        Question q3 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q3", 2));
        List<QuestionOption> q3Opts = questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q3.getId(), "Q3 Opt A", false),
                new QuestionOption(q3.getId(), "Q3 Opt B", false),
                new QuestionOption(q3.getId(), "Q3 Opt C", true),
                new QuestionOption(q3.getId(), "Q3 Opt D", false)
        ));

        // Build a shuffled presentation order where display indices (A/B/C/D) differ from DB indices
        List<Question> orderedQuestions = List.of(q1, q2, q3);
        Map<Long, List<QuestionOption>> optionsByQ = new LinkedHashMap<>();
        optionsByQ.put(q1.getId(), q1Opts);
        optionsByQ.put(q2.getId(), q2Opts);
        optionsByQ.put(q3.getId(), q3Opts);
        List<QuizAttemptService.PresentationEntry> shuffled = QuizAttemptService.buildPresentationOrder(
                orderedQuestions, optionsByQ, true, true, new Random(42L));
        assertEquals(3, shuffled.size());

        QuizScoringService.AnswerKey key = quizScoringService.loadAnswerKey(quiz.getId());

        // Select actual correct optionIds for 2 questions (independent of shuffled positions) and leave 1 blank
        Map<Long, Long> twoCorrectOneBlank = Map.of(
                q1.getId(), q1Opts.get(0).getId(),
                q2.getId(), q2Opts.get(1).getId()
        );
        assertEquals(2, QuizScoringService.countCorrectAnswers(key, twoCorrectOneBlank));

        // Select all 3 actual correct optionIds via QuizAnswer list (simulating DB autosave rows)
        List<QuizAnswer> allThreeCorrectRows = List.of(
                new QuizAnswer(100L, q3.getId(), q3Opts.get(2).getId(), Instant.now()),
                new QuizAnswer(100L, q1.getId(), q1Opts.get(0).getId(), Instant.now()),
                new QuizAnswer(100L, q2.getId(), q2Opts.get(1).getId(), Instant.now())
        );
        assertEquals(3, QuizScoringService.countCorrectAnswers(key, allThreeCorrectRows));
    }

    @Test
    void countCorrectAnswers_treatsBlankWrongAndForeignAnswersAsIncorrect_QZ0902() {
        QuizScoringService.AnswerKey key = new QuizScoringService.AnswerKey(1L, Map.of(
                10L, 101L,
                20L, 202L,
                30L, 303L
        ));

        // Null / empty maps -> 0
        assertEquals(0, QuizScoringService.countCorrectAnswers(key, (Map<Long, Long>) null));
        assertEquals(0, QuizScoringService.countCorrectAnswers(key, Map.of()));
        assertEquals(0, QuizScoringService.countCorrectAnswers(key, (List<QuizAnswer>) null));

        // Blank (null value), wrong optionId, cross-question optionId, and unknown questionId
        Map<Long, Long> mixed = new HashMap<>();
        mixed.put(10L, null);     // blank -> 0
        mixed.put(20L, 101L);     // Q1's correct optionId sent for Q2 -> 0
        mixed.put(30L, 303L);     // valid correct optionId -> 1
        mixed.put(999L, 9999L);   // unknown questionId -> ignored
        assertEquals(1, QuizScoringService.countCorrectAnswers(key, mixed));
    }

    @Test
    void calculateScore_roundsHalfUpToTwoDecimalsOnTenPointScale_QZ0903() {
        // AC-QZ-09 / TC-QZ-09-01: 2/3 -> 6.67
        QuizScoringService.ScoreResult twoOfThree = QuizScoringService.calculateScore(2, 3);
        assertEquals(2, twoOfThree.correctCount());
        assertEquals(3, twoOfThree.totalQuestions());
        assertEquals(new BigDecimal("6.67"), twoOfThree.score());

        // 1/3 -> 3.33
        assertEquals(new BigDecimal("3.33"), QuizScoringService.calculateScore(1, 3).score());

        // 0/N -> 0.00 (scale 2, Spec §11 case 13)
        assertEquals(new BigDecimal("0.00"), QuizScoringService.calculateScore(0, 3).score());

        // N/N -> 10.00
        assertEquals(new BigDecimal("10.00"), QuizScoringService.calculateScore(3, 3).score());

        // Exact decimal and .xx5 HALF_UP boundaries: 1/8 = 1.25, 1/16 = 0.625 -> 0.63, 3/16 = 1.875 -> 1.88
        assertEquals(new BigDecimal("1.25"), QuizScoringService.calculateScore(1, 8).score());
        assertEquals(new BigDecimal("0.63"), QuizScoringService.calculateScore(1, 16).score());
        assertEquals(new BigDecimal("1.88"), QuizScoringService.calculateScore(3, 16).score());

        // Guard invalid inputs
        assertThrows(IllegalArgumentException.class, () -> QuizScoringService.calculateScore(0, 0));
        assertThrows(IllegalArgumentException.class, () -> QuizScoringService.calculateScore(-1, 3));
        assertThrows(IllegalArgumentException.class, () -> QuizScoringService.calculateScore(4, 3));
    }

    @Test
    void evaluate_returnsScoreResultAndAlignsNullAnswerKeyGuardOnListOverload_QZ0903() {
        // Aligned null-guard on List overload (matches Map overload)
        assertThrows(IllegalArgumentException.class,
                () -> QuizScoringService.countCorrectAnswers(null, (List<QuizAnswer>) null));
        assertThrows(IllegalArgumentException.class,
                () -> QuizScoringService.countCorrectAnswers(null, List.of()));

        QuizScoringService.AnswerKey key = new QuizScoringService.AnswerKey(1L, Map.of(
                10L, 101L,
                20L, 202L,
                30L, 303L
        ));

        QuizScoringService.ScoreResult fromMap = QuizScoringService.evaluate(key, Map.of(
                10L, 101L,
                20L, 202L
        ));
        QuizScoringService.ScoreResult fromList = QuizScoringService.evaluate(key, List.of(
                new QuizAnswer(50L, 10L, 101L, Instant.now()),
                new QuizAnswer(50L, 20L, 202L, Instant.now())
        ));

        assertEquals(new QuizScoringService.ScoreResult(2, 3, new BigDecimal("6.67")), fromMap);
        assertEquals(fromMap, fromList);
    }

    @Test
    void sharedScoringEntryPoint_producesIdenticalResultForManualMapAndPersistedAttemptAnswers_QZ0904() {
        authService.register(new RegisterRequest("qz09_student", "secret123", "secret123", "Student QZ09", Role.STUDENT.name()));
        User student = userRepository.findByUsername("qz09_student").orElseThrow();

        Instant deadline = Instant.now().plusSeconds(3600);
        Quiz quiz = new Quiz(clazz.getId(), "Shared Scoring Quiz", "Desc", deadline, 30, true, true);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz = quizRepository.saveAndFlush(quiz);

        Question q1 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q1", 0));
        List<QuestionOption> q1Opts = questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q1.getId(), "A", false),
                new QuestionOption(q1.getId(), "B", true),
                new QuestionOption(q1.getId(), "C", false),
                new QuestionOption(q1.getId(), "D", false)
        ));

        Question q2 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q2", 1));
        List<QuestionOption> q2Opts = questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q2.getId(), "A", false),
                new QuestionOption(q2.getId(), "B", false),
                new QuestionOption(q2.getId(), "C", true),
                new QuestionOption(q2.getId(), "D", false)
        ));

        Question q3 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q3", 2));
        questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q3.getId(), "A", true),
                new QuestionOption(q3.getId(), "B", false),
                new QuestionOption(q3.getId(), "C", false),
                new QuestionOption(q3.getId(), "D", false)
        ));

        // Create an attempt with 0 saved answers -> scores 0.00 (not null, Spec §11 case 13)
        QuizAttempt attempt = quizAttemptRepository.saveAndFlush(
                new QuizAttempt(quiz.getId(), student.getId(), Instant.now(), deadline, "[]"));
        assertEquals(
                new QuizScoringService.ScoreResult(0, 3, new BigDecimal("0.00")),
                quizScoringService.scorePersistedAttempt(quiz.getId(), attempt.getId()));

        // Persist 2 correct answers + 1 blank (AC-QZ-09 / TC-QZ-09-01)
        quizAnswerRepository.saveAllAndFlush(List.of(
                new QuizAnswer(attempt.getId(), q1.getId(), q1Opts.get(1).getId(), Instant.now()),
                new QuizAnswer(attempt.getId(), q2.getId(), q2Opts.get(2).getId(), Instant.now())
        ));

        Map<Long, Long> manualSubmittedMap = Map.of(
                q1.getId(), q1Opts.get(1).getId(),
                q2.getId(), q2Opts.get(2).getId()
        );

        QuizScoringService.ScoreResult manualPathResult = quizScoringService.scoreAnswers(quiz.getId(), manualSubmittedMap);
        QuizScoringService.ScoreResult persistedPathResult = quizScoringService.scorePersistedAttempt(quiz.getId(), attempt.getId());

        assertEquals(new QuizScoringService.ScoreResult(2, 3, new BigDecimal("6.67")), manualPathResult);
        assertEquals(manualPathResult, persistedPathResult,
                "Manual submit and auto-submit scoring entry points must produce identical ScoreResult for the same answer set");
    }
}
