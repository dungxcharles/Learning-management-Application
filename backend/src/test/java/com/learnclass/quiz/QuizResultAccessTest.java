package com.learnclass.quiz;

import com.learnclass.TestDbCleaner;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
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
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-10.01: Kiểm tra xác định phạm vi chủ lượt (Student) và chủ lớp (Teacher)
 * trước khi truy vấn kết quả Quiz — tuyệt đối không trả dữ liệu của học sinh hoặc lớp khác.
 */
@SpringBootTest
class QuizResultAccessTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private ClassMemberRepository classMemberRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private QuizResultService quizResultService;

    private User ownerTeacher;
    private User otherTeacher;
    private User studentOwner;
    private User otherStudentInClass;
    private User outsiderStudent;
    private Quiz quiz;
    private QuizAttempt attempt;

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @BeforeEach
    void setUp() {
        TestDbCleaner.cleanAll(jdbc);

        authService.register(new RegisterRequest("qz1001_t1", "Pass123!", "Pass123!", "Owner Teacher", Role.TEACHER.name()));
        authService.register(new RegisterRequest("qz1001_t2", "Pass123!", "Pass123!", "Other Teacher", Role.TEACHER.name()));
        authService.register(new RegisterRequest("qz1001_s1", "Pass123!", "Pass123!", "Student 1", Role.STUDENT.name()));
        authService.register(new RegisterRequest("qz1001_s2", "Pass123!", "Pass123!", "Student 2", Role.STUDENT.name()));
        authService.register(new RegisterRequest("qz1001_s3", "Pass123!", "Pass123!", "Outsider", Role.STUDENT.name()));

        ownerTeacher = userRepository.findByUsername("qz1001_t1").orElseThrow();
        otherTeacher = userRepository.findByUsername("qz1001_t2").orElseThrow();
        studentOwner = userRepository.findByUsername("qz1001_s1").orElseThrow();
        otherStudentInClass = userRepository.findByUsername("qz1001_s2").orElseThrow();
        outsiderStudent = userRepository.findByUsername("qz1001_s3").orElseThrow();

        Clazz clazz = classRepository.save(new Clazz("Result Class", "Desc", "QZ1001", ownerTeacher.getId()));
        Instant joinedAt = Instant.now().minusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        classMemberRepository.save(new ClassMember(clazz.getId(), studentOwner.getId(), joinedAt));
        classMemberRepository.save(new ClassMember(clazz.getId(), otherStudentInClass.getId(), joinedAt));

        quiz = new Quiz(clazz.getId(), "Result Quiz", "Desc",
                Instant.now().plusSeconds(1800).truncatedTo(ChronoUnit.MICROS), 30, false, false);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz = quizRepository.saveAndFlush(quiz);

        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        attempt = quizAttemptRepository.saveAndFlush(
                new QuizAttempt(quiz.getId(), studentOwner.getId(), now.minusSeconds(60), now.plusSeconds(1740), "[]"));
    }

    @Test
    void resolveAttemptResultAccess_allowsOwnerStudentAndOwnerTeacher_rejectsOthers403AndMissing404_QZ1001() {
        // 1. Owner Student -> allowed (teacherOwner = false)
        QuizResultService.AttemptResultAccess studentAccess =
                quizResultService.resolveAttemptResultAccess(attempt.getId(), studentOwner);
        assertFalse(studentAccess.teacherOwner());
        assertEquals(attempt.getId(), studentAccess.attempt().getId());
        assertEquals(quiz.getId(), studentAccess.quiz().getId());

        // 2. Owner Teacher -> allowed (teacherOwner = true)
        QuizResultService.AttemptResultAccess teacherAccess =
                quizResultService.resolveAttemptResultAccess(attempt.getId(), ownerTeacher);
        assertTrue(teacherAccess.teacherOwner());
        assertEquals(attempt.getId(), teacherAccess.attempt().getId());

        // 3. Another Student in the SAME class -> 403 FORBIDDEN
        BusinessException otherStudentErr = assertThrows(BusinessException.class,
                () -> quizResultService.resolveAttemptResultAccess(attempt.getId(), otherStudentInClass));
        assertEquals(403, otherStudentErr.status());

        // 4. Outsider Student -> 403 FORBIDDEN
        BusinessException outsiderErr = assertThrows(BusinessException.class,
                () -> quizResultService.resolveAttemptResultAccess(attempt.getId(), outsiderStudent));
        assertEquals(403, outsiderErr.status());

        // 5. Another Teacher (different class) -> 403 FORBIDDEN
        BusinessException otherTeacherErr = assertThrows(BusinessException.class,
                () -> quizResultService.resolveAttemptResultAccess(attempt.getId(), otherTeacher));
        assertEquals(403, otherTeacherErr.status());

        // 6. Missing attempt -> 404 NOT_FOUND
        BusinessException missingErr = assertThrows(BusinessException.class,
                () -> quizResultService.resolveAttemptResultAccess(999999L, ownerTeacher));
        assertEquals(404, missingErr.status());
    }

    @Test
    void resolveTeacherQuizAccess_allowsOwnerTeacherOnly_rejectsStudentsOtherTeachers403AndMissing404_QZ1001() {
        // 1. Owner Teacher -> allowed
        QuizResultService.QuizAttemptsAccess access =
                quizResultService.resolveTeacherQuizAccess(quiz.getId(), ownerTeacher);
        assertEquals(quiz.getId(), access.quiz().getId());

        // 2. Other Teacher -> 403 FORBIDDEN
        BusinessException otherTeacherErr = assertThrows(BusinessException.class,
                () -> quizResultService.resolveTeacherQuizAccess(quiz.getId(), otherTeacher));
        assertEquals(403, otherTeacherErr.status());

        // 3. Student (even enrolled attempt owner) -> 403 FORBIDDEN
        BusinessException studentErr = assertThrows(BusinessException.class,
                () -> quizResultService.resolveTeacherQuizAccess(quiz.getId(), studentOwner));
        assertEquals(403, studentErr.status());

        // 4. Missing quiz -> 404 NOT_FOUND
        BusinessException missingErr = assertThrows(BusinessException.class,
                () -> quizResultService.resolveTeacherQuizAccess(999999L, ownerTeacher));
        assertEquals(404, missingErr.status());
    }
}
