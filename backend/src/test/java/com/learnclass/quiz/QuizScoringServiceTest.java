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

import java.time.Instant;
import java.util.List;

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
}
