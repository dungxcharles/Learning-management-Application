package com.learnclass.quiz;

import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-02.01 — Kiểm tra ánh xạ entity Question & QuestionOption theo Quiz, thứ tự order_index và FK/cascade (schema.sql, Spec §8.1, QZ-02).
 */
@SpringBootTest
class QuestionEntityMappingTest {

    @Autowired
    QuestionRepository questionRepository;

    @Autowired
    QuestionOptionRepository questionOptionRepository;

    @Autowired
    QuizRepository quizRepository;

    @Autowired
    ClassRepository classRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    JdbcTemplate jdbc;

    private Quiz quizA;
    private Quiz quizB;

    @BeforeEach
    void setUp() {
        cleanDb();
        User teacher = userRepository.save(new User(
                "qz02_teacher",
                "$2a$10$dummyhashvalue123456789012345678901234567890123456",
                "QZ02 Teacher",
                Role.TEACHER));
        Clazz clazz = classRepository.save(new Clazz("Quiz Mapping Class", "Desc", "QZ0201", teacher.getId()));
        quizA = quizRepository.saveAndFlush(new Quiz(clazz.getId(), "Quiz A", null, null, null, false, false));
        quizB = quizRepository.saveAndFlush(new Quiz(clazz.getId(), "Quiz B", null, null, null, false, false));
    }

    @AfterEach
    void tearDown() {
        cleanDb();
    }

    private void cleanDb() {
        jdbc.update("DELETE FROM question_option");
        jdbc.update("DELETE FROM question");
        jdbc.update("DELETE FROM quiz");
        jdbc.update("DELETE FROM document");
        jdbc.update("DELETE FROM class_member");
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void saveQuestionsAndOptions_scopesToQuiz_preservesOrderIndexAndOptionOwnership() {
        // Save orderIndex=1 before orderIndex=0 to verify explicit order_index ASC sorting
        Question qSecond = questionRepository.saveAndFlush(new Question(quizA.getId(), "Second question?", 1));
        Question qFirst = questionRepository.saveAndFlush(new Question(quizA.getId(), "First question?", 0));
        Question qOtherQuiz = questionRepository.saveAndFlush(new Question(quizB.getId(), "Quiz B question?", 0));

        questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(qFirst.getId(), "Opt A", false),
                new QuestionOption(qFirst.getId(), "Opt B", true),
                new QuestionOption(qFirst.getId(), "Opt C", false),
                new QuestionOption(qFirst.getId(), "Opt D", false)
        ));
        questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(qSecond.getId(), "S1", true),
                new QuestionOption(qSecond.getId(), "S2", false),
                new QuestionOption(qSecond.getId(), "S3", false),
                new QuestionOption(qSecond.getId(), "S4", false)
        ));
        questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(qOtherQuiz.getId(), "B1", true),
                new QuestionOption(qOtherQuiz.getId(), "B2", false),
                new QuestionOption(qOtherQuiz.getId(), "B3", false),
                new QuestionOption(qOtherQuiz.getId(), "B4", false)
        ));

        List<Question> quizAQuestions = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(quizA.getId());
        assertEquals(2, quizAQuestions.size());
        assertEquals(2, questionRepository.countByQuizId(quizA.getId()));
        assertEquals(qFirst.getId(), quizAQuestions.get(0).getId());
        assertEquals(0, quizAQuestions.get(0).getOrderIndex());
        assertEquals(qSecond.getId(), quizAQuestions.get(1).getId());
        assertEquals(1, quizAQuestions.get(1).getOrderIndex());

        List<QuestionOption> firstOptions = questionOptionRepository.findByQuestionIdOrderByIdAsc(qFirst.getId());
        assertEquals(4, firstOptions.size());
        assertEquals(List.of("Opt A", "Opt B", "Opt C", "Opt D"),
                firstOptions.stream().map(QuestionOption::getContent).toList());
        assertEquals(1, firstOptions.stream().filter(QuestionOption::isCorrect).count());
        assertTrue(firstOptions.get(1).isCorrect());

        List<QuestionOption> batchOptions = questionOptionRepository.findByQuestionIdInOrderByIdAsc(
                List.of(qFirst.getId(), qSecond.getId()));
        assertEquals(8, batchOptions.size());
        assertTrue(batchOptions.stream().noneMatch(o -> o.getQuestionId().equals(qOtherQuiz.getId())));
    }

    @Test
    void foreignKeys_rejectOrphanQuestionAndOption() {
        assertThrows(DataIntegrityViolationException.class,
                () -> questionRepository.saveAndFlush(new Question(999999L, "Orphan Q", 0)));

        assertThrows(DataIntegrityViolationException.class,
                () -> questionOptionRepository.saveAndFlush(new QuestionOption(999999L, "Orphan Opt", false)));
    }

    @Test
    void deleteCascade_removesOptionsWhenQuestionOrQuizDeleted() {
        Question q1 = questionRepository.saveAndFlush(new Question(quizA.getId(), "Q1", 0));
        Question q2 = questionRepository.saveAndFlush(new Question(quizA.getId(), "Q2", 1));
        questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(q1.getId(), "A", true),
                new QuestionOption(q2.getId(), "B", true)
        ));

        // Deleting a single question cascades to its options
        questionRepository.deleteById(q1.getId());
        questionRepository.flush();
        assertTrue(questionOptionRepository.findByQuestionIdOrderByIdAsc(q1.getId()).isEmpty());
        assertEquals(1, questionOptionRepository.findByQuestionIdOrderByIdAsc(q2.getId()).size());

        // Deleting the quiz cascades to remaining questions and options
        quizRepository.deleteById(quizA.getId());
        quizRepository.flush();
        assertEquals(0, questionRepository.countByQuizId(quizA.getId()));
        assertTrue(questionOptionRepository.findByQuestionIdOrderByIdAsc(q2.getId()).isEmpty());
    }
}
