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
 * QZ-01.01 — Kiểm tra ánh xạ entity Quiz theo lớp và trạng thái DRAFT (schema.sql, Spec §8.1, QZ-01).
 */
@SpringBootTest
class QuizEntityMappingTest {

    @Autowired
    QuizRepository quizRepository;

    @Autowired
    ClassRepository classRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    JdbcTemplate jdbc;

    private Clazz classA;
    private Clazz classB;

    @BeforeEach
    void setUp() {
        cleanDb();
        User teacher = userRepository.save(new User("qz01_teacher", "$2a$10$dummyhashvalue123456789012345678901234567890123456", "Quiz Teacher", Role.TEACHER));
        classA = classRepository.save(new Clazz("Class A", "Desc A", "QZ01AA", teacher.getId()));
        classB = classRepository.save(new Clazz("Class B", "Desc B", "QZ01BB", teacher.getId()));
    }

    @AfterEach
    void tearDown() {
        cleanDb();
    }

    private void cleanDb() {
        jdbc.update("DELETE FROM quiz");
        jdbc.update("DELETE FROM document");
        jdbc.update("DELETE FROM class_member");
        classRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void saveDraftQuiz_defaultsToDraftAndPersistsClassRelation() {
        Quiz saved = quizRepository.saveAndFlush(
                new Quiz(classA.getId(), "Midterm Draft", null, null, null, false, false));

        assertNotNull(saved.getId());
        Quiz loaded = quizRepository.findById(saved.getId()).orElseThrow();
        assertEquals(classA.getId(), loaded.getClassId());
        assertEquals("Midterm Draft", loaded.getTitle());
        assertNull(loaded.getDescription());
        assertEquals(QuizStatus.DRAFT, loaded.getStatus());
        assertNull(loaded.getDeadline());
        assertNull(loaded.getTimeLimit());
        assertFalse(loaded.isShuffleQuestions());
        assertFalse(loaded.isShuffleOptions());
        assertNotNull(loaded.getCreatedAt());
    }

    @Test
    void saveQuiz_withNonExistentClass_violatesForeignKey() {
        Quiz orphan = new Quiz(999999L, "Orphan Quiz", null, null, null, false, false);
        assertThrows(DataIntegrityViolationException.class, () -> quizRepository.saveAndFlush(orphan));
    }

    @Test
    void queryByClassAndStatus_scopesToClassAndFiltersDraft() {
        Quiz draftA = quizRepository.saveAndFlush(
                new Quiz(classA.getId(), "Draft A", null, null, null, false, false));
        Quiz publishedA = new Quiz(classA.getId(), "Published A", null, null, 30, true, false);
        publishedA.setStatus(QuizStatus.PUBLISHED);
        quizRepository.saveAndFlush(publishedA);
        quizRepository.saveAndFlush(
                new Quiz(classB.getId(), "Draft B", null, null, null, false, false));

        List<Quiz> allInA = quizRepository.findByClassIdOrderByCreatedAtDescIdDesc(classA.getId());
        assertEquals(2, allInA.size());
        assertEquals(publishedA.getId(), allInA.get(0).getId());
        assertEquals(draftA.getId(), allInA.get(1).getId());
        assertEquals(2, quizRepository.countByClassId(classA.getId()));

        List<Quiz> publishedInA = quizRepository.findByClassIdAndStatusOrderByCreatedAtDescIdDesc(
                classA.getId(), QuizStatus.PUBLISHED);
        assertEquals(1, publishedInA.size());
        assertEquals("Published A", publishedInA.get(0).getTitle());

        assertTrue(quizRepository.findByIdAndClassId(draftA.getId(), classA.getId()).isPresent());
        assertTrue(quizRepository.findByIdAndClassId(draftA.getId(), classB.getId()).isEmpty());
    }
}
