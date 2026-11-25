package com.learnclass.quiz;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-04.01 & QZ-04.02 integration tests — POST /api/v1/quizzes/{quizId}/attempts
 * (kiểm lớp, Joined At <= Deadline, PUBLISHED và khóa giao dịch PESSIMISTIC_WRITE dùng chung với QuizService & ClassService).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizAttemptStartIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Autowired
    AuthService authService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ClassRepository classRepository;

    @Autowired
    ClassMemberRepository classMemberRepository;

    @Autowired
    QuizRepository quizRepository;

    @Autowired
    QuizAttemptRepository quizAttemptRepository;

    @Autowired
    QuizAttemptService quizAttemptService;

    @Autowired
    org.springframework.transaction.support.TransactionTemplate transactionTemplate;

    @Autowired
    JdbcTemplate jdbc;

    private Clazz clazz;
    private String teacherToken;
    private String eligibleStudentToken;
    private String exactBoundaryStudentToken;
    private String lateStudentToken;
    private String outsiderStudentToken;
    private Quiz draftQuiz;
    private Quiz publishedQuiz;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        teacherToken = registerAndLogin("qz04_teacher", Role.TEACHER);
        eligibleStudentToken = registerAndLogin("qz04_student_ok", Role.STUDENT);
        exactBoundaryStudentToken = registerAndLogin("qz04_student_eq", Role.STUDENT);
        lateStudentToken = registerAndLogin("qz04_student_late", Role.STUDENT);
        outsiderStudentToken = registerAndLogin("qz04_student_out", Role.STUDENT);

        User teacher = userRepository.findByUsername("qz04_teacher").orElseThrow();
        User eligible = userRepository.findByUsername("qz04_student_ok").orElseThrow();
        User exactEq = userRepository.findByUsername("qz04_student_eq").orElseThrow();
        User late = userRepository.findByUsername("qz04_student_late").orElseThrow();

        clazz = classRepository.save(new Clazz("Attempt Class", "Desc", "QZ0401", teacher.getId()));

        Instant deadline = Instant.now().plusSeconds(3600);
        draftQuiz = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Draft QZ04", null, deadline, 30, false, false));

        Quiz pub = new Quiz(clazz.getId(), "Published QZ04", "Ready", deadline, 30, false, false);
        pub.setStatus(QuizStatus.PUBLISHED);
        publishedQuiz = quizRepository.saveAndFlush(pub);

        // Eligible: joined before deadline
        classMemberRepository.save(new ClassMember(clazz.getId(), eligible.getId(), deadline.minusSeconds(1800)));
        // Boundary: joined_at == deadline (CL-06: joined_at <= deadline -> eligible)
        classMemberRepository.save(new ClassMember(clazz.getId(), exactEq.getId(), deadline));
        // Late joiner: joined_at > deadline -> ineligible (CL-06)
        classMemberRepository.save(new ClassMember(clazz.getId(), late.getId(), deadline.plusSeconds(1)));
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

    private String registerAndLogin(String username, Role role) {
        authService.register(new RegisterRequest(username, "secret123", "secret123", "User " + username, role.name()));
        return authService.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    @Test
    void startAttempt_accessControlAndDraftGate_401_403_404() {
        // Unauthenticated -> 401
        assertEquals(HttpStatus.UNAUTHORIZED, rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(null)), Map.class).getStatusCode());

        // Teacher (even class owner) cannot take quiz -> 403 (§4.2)
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(teacherToken)), Map.class).getStatusCode());

        // Student outside class -> 403
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(outsiderStudentToken)), Map.class).getStatusCode());

        // Missing quiz -> 404
        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(
                base() + "/quizzes/999999/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class).getStatusCode());

        // DRAFT quiz -> 404 (not visible/startable by Student)
        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class).getStatusCode());
    }

    @Test
    void startAttempt_lateJoinerAfterDeadline_rejected403QuizNotEligible_CL06() {
        ResponseEntity<Map> lateRes = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(lateStudentToken)), Map.class);

        assertEquals(HttpStatus.FORBIDDEN, lateRes.getStatusCode());
        assertEquals("QUIZ_NOT_ELIGIBLE", lateRes.getBody().get("errorCode"));
    }

    @Test
    void startAttempt_eligibleStudentAndExactBoundary_passEligibilityGate_QZ0401() {
        ResponseEntity<Map> okRes = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
        assertEquals(HttpStatus.OK, okRes.getStatusCode());
        assertEquals(true, okRes.getBody().get("eligible"));

        ResponseEntity<Map> eqRes = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(exactBoundaryStudentToken)), Map.class);
        assertEquals(HttpStatus.OK, eqRes.getStatusCode());
        assertEquals(true, eqRes.getBody().get("eligible"));
    }

    @Test
    void startAttempt_afterStudentLeavesOrRemoved_rejected403_andHoldsSharedRowLocks_QZ0402() throws Exception {
        // 1. After Student leaves class, start attempt is immediately rejected (403)
        ResponseEntity<Map> leaveRes = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/leave",
                HttpMethod.POST, new HttpEntity<>(authHeaders(exactBoundaryStudentToken)), Map.class);
        assertEquals(HttpStatus.OK, leaveRes.getStatusCode());

        ResponseEntity<Map> afterLeave = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(exactBoundaryStudentToken)), Map.class);
        assertEquals(HttpStatus.FORBIDDEN, afterLeave.getStatusCode());

        // 2. Verify PESSIMISTIC_WRITE locks on BOTH `quiz` and `class_member` serialize concurrent ClassService leave
        User eligibleUser = userRepository.findByUsername("qz04_student_ok").orElseThrow();
        CountDownLatch locksAcquired = new CountDownLatch(1);
        CountDownLatch releaseLock = new CountDownLatch(1);
        AtomicBoolean leaveCompletedBeforeRelease = new AtomicBoolean(false);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<?> holder = pool.submit(() -> transactionTemplate.executeWithoutResult(status -> {
                quizAttemptService.lockStartContext(publishedQuiz.getId(), eligibleUser);
                locksAcquired.countDown();
                try {
                    assertTrue(releaseLock.await(5, TimeUnit.SECONDS));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));

            assertTrue(locksAcquired.await(5, TimeUnit.SECONDS));

            // Concurrent leave on the same class_member must wait for the PESSIMISTIC_WRITE lock
            Future<ResponseEntity<Map>> concurrentLeave = pool.submit(() -> {
                ResponseEntity<Map> r = rest.exchange(
                        base() + "/classes/" + clazz.getId() + "/leave",
                        HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
                if (releaseLock.getCount() > 0) {
                    leaveCompletedBeforeRelease.set(true);
                }
                return r;
            });

            // Wait briefly to confirm concurrentLeave is blocked on the row lock
            Thread.sleep(250);
            assertFalse(concurrentLeave.isDone(), "Concurrent leave should block on class_member PESSIMISTIC_WRITE lock");

            releaseLock.countDown();
            holder.get(5, TimeUnit.SECONDS);
            ResponseEntity<Map> leaveResult = concurrentLeave.get(5, TimeUnit.SECONDS);
            assertEquals(HttpStatus.OK, leaveResult.getStatusCode());
            assertFalse(leaveCompletedBeforeRelease.get());
        } finally {
            releaseLock.countDown();
            pool.shutdownNow();
        }
    }
}
