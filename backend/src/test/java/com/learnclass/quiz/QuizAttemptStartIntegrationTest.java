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

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-04.01..QZ-04.04 integration tests — POST /api/v1/quizzes/{quizId}/attempts
 * (kiểm lớp, Joined At <= Deadline, PUBLISHED, khóa giao dịch PESSIMISTIC_WRITE, Start Time / Effective End Time,
 * biên deadline, idempotent 2 tab đồng thời, chặn SUBMITTED và cạnh tranh CL-04.05 với leave/remove).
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
    QuestionRepository questionRepository;

    @Autowired
    QuestionOptionRepository questionOptionRepository;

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
        seedQuestion(publishedQuiz.getId(), "Q1?");

        // Eligible: joined in the past (well before deadline)
        classMemberRepository.save(new ClassMember(clazz.getId(), eligible.getId(), Instant.now().minusSeconds(1800)));
        // Boundary: joined_at == deadline (CL-06: joined_at <= deadline -> eligible)
        classMemberRepository.save(new ClassMember(clazz.getId(), exactEq.getId(), deadline));
        // Late joiner: joined_at > deadline -> ineligible (CL-06)
        classMemberRepository.save(new ClassMember(clazz.getId(), late.getId(), deadline.plusSeconds(1)));
    }

    private void seedQuestion(Long quizId, String content) {
        Question q = questionRepository.saveAndFlush(new Question(quizId, content, 0));
        questionOptionRepository.saveAllAndFlush(java.util.List.of(
                new QuestionOption(q.getId(), "Opt A", true),
                new QuestionOption(q.getId(), "Opt B", false),
                new QuestionOption(q.getId(), "Opt C", false),
                new QuestionOption(q.getId(), "Opt D", false)
        ));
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
    @SuppressWarnings("unchecked")
    void startAttempt_createsAttemptWithMinEffectiveEndTime_andNeverLeaksIsCorrect_QZ0403() {
        // Case A: deadline (now + 60m) > start + timeLimit (30m) -> effectiveEndTime == startTime + 30m
        ResponseEntity<String> rawRes = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), String.class);
        assertEquals(HttpStatus.OK, rawRes.getStatusCode());
        assertFalse(rawRes.getBody().contains("isCorrect"), "Attempt response must never expose isCorrect");

        QuizAttempt saved = quizAttemptRepository.findByQuizIdAndStudentId(
                publishedQuiz.getId(), userRepository.findByUsername("qz04_student_ok").orElseThrow().getId()).orElseThrow();
        assertEquals(QuizAttemptStatus.IN_PROGRESS, saved.getStatus());
        assertEquals(saved.getStartTime().plusSeconds(30 * 60), saved.getEffectiveEndTime());

        // Starting an attempt locks quiz edits (409 QUIZ_LOCKED) and student leave (409 MEMBER_HAS_ACTIVITY)
        HttpHeaders teacherJson = authHeaders(teacherToken);
        teacherJson.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> lockedEdit = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", java.util.List.of()), teacherJson),
                Map.class);
        assertEquals(HttpStatus.CONFLICT, lockedEdit.getStatusCode());
        assertEquals("QUIZ_LOCKED", lockedEdit.getBody().get("errorCode"));

        ResponseEntity<Map> lockedLeave = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/leave",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
        assertEquals(HttpStatus.CONFLICT, lockedLeave.getStatusCode());
        assertEquals("MEMBER_HAS_ACTIVITY", lockedLeave.getBody().get("errorCode"));

        // Case B (TC-QZ-04-01): deadline (now + 10m) < start + timeLimit (30m) -> effectiveEndTime == deadline
        Instant shortDeadline = Instant.now().plusSeconds(600).truncatedTo(java.time.temporal.ChronoUnit.MILLIS);
        Quiz shortQuiz = new Quiz(clazz.getId(), "Short Deadline Quiz", null, shortDeadline, 30, false, false);
        shortQuiz.setStatus(QuizStatus.PUBLISHED);
        shortQuiz = quizRepository.saveAndFlush(shortQuiz);
        seedQuestion(shortQuiz.getId(), "Short Q?");

        ResponseEntity<Map> shortRes = rest.exchange(
                base() + "/quizzes/" + shortQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
        assertEquals(HttpStatus.OK, shortRes.getStatusCode());
        assertEquals(shortDeadline, Instant.parse((String) shortRes.getBody().get("effectiveEndTime")));
        assertNotNull(shortRes.getBody().get("serverTime"));
    }

    @Test
    void startAttempt_deadlineBoundary_TC_QZ_04_02_pastRejected400_exactEqualityAllowed() {
        // 1. Past deadline -> 400 DEADLINE_EXCEEDED, no attempt created
        Instant pastDeadline = Instant.now().minusSeconds(30).truncatedTo(java.time.temporal.ChronoUnit.MILLIS);
        Quiz expiredQuiz = new Quiz(clazz.getId(), "Expired Quiz", null, pastDeadline, 30, false, false);
        expiredQuiz.setStatus(QuizStatus.PUBLISHED);
        expiredQuiz = quizRepository.saveAndFlush(expiredQuiz);
        seedQuestion(expiredQuiz.getId(), "Expired Q?");

        // Make eligibleUser joined before pastDeadline so CL-06 passes and deadline check runs
        User eligibleUser = userRepository.findByUsername("qz04_student_ok").orElseThrow();
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?",
                java.sql.Timestamp.from(pastDeadline.minusSeconds(120)), clazz.getId(), eligibleUser.getId());

        ResponseEntity<Map> pastRes = rest.exchange(
                base() + "/quizzes/" + expiredQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, pastRes.getStatusCode());
        assertEquals("DEADLINE_EXCEEDED", pastRes.getBody().get("errorCode"));
        assertFalse(quizAttemptRepository.existsByQuizId(expiredQuiz.getId()));

        // 2. Exact equality boundary: startTime == deadline -> allowed (Spec §5.2, TC-QZ-04-02)
        com.learnclass.quiz.dto.QuizAttemptResponse exactRes = quizAttemptService.startOrResumeAt(
                expiredQuiz.getId(), eligibleUser, pastDeadline);
        assertNotNull(exactRes.id());
        assertEquals(pastDeadline, exactRes.startTime());
        assertEquals(pastDeadline, exactRes.effectiveEndTime());
        assertEquals(QuizAttemptStatus.IN_PROGRESS, exactRes.status());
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

    @Test
    void startAttempt_concurrentTwoTabsAndReload_idempotentSameAttempt_TC_QZ_04_01() throws Exception {
        // TC-QZ-04-01: Deadline (now + 10m) < Start + TimeLimit (30m) -> Effective End Time == Deadline
        Instant shortDeadline = Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MILLIS);
        Quiz shortQuiz = new Quiz(clazz.getId(), "Concurrent 2-Tab Quiz", null, shortDeadline, 30, false, false);
        shortQuiz.setStatus(QuizStatus.PUBLISHED);
        shortQuiz = quizRepository.saveAndFlush(shortQuiz);
        seedQuestion(shortQuiz.getId(), "Concurrent Q?");
        Long quizId = shortQuiz.getId();

        CyclicBarrier barrier = new CyclicBarrier(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> tab1 = pool.submit(() -> {
                barrier.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/quizzes/" + quizId + "/attempts",
                        HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
            });
            Future<ResponseEntity<Map>> tab2 = pool.submit(() -> {
                barrier.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/quizzes/" + quizId + "/attempts",
                        HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
            });

            ResponseEntity<Map> res1 = tab1.get(10, TimeUnit.SECONDS);
            ResponseEntity<Map> res2 = tab2.get(10, TimeUnit.SECONDS);

            assertEquals(HttpStatus.OK, res1.getStatusCode());
            assertEquals(HttpStatus.OK, res2.getStatusCode());
            assertEquals(res1.getBody().get("id"), res2.getBody().get("id"),
                    "Two concurrent tabs must receive the exact same Attempt ID");
            assertEquals(res1.getBody().get("startTime"), res2.getBody().get("startTime"));
            assertEquals(shortDeadline, Instant.parse((String) res1.getBody().get("effectiveEndTime")));
            assertEquals(shortDeadline, Instant.parse((String) res2.getBody().get("effectiveEndTime")));
            assertEquals(1L, quizAttemptRepository.countByQuizId(quizId));

            // Simulate F5 reload -> resumes the exact same attempt without creating a second one
            ResponseEntity<Map> reloadRes = rest.exchange(
                    base() + "/quizzes/" + quizId + "/attempts",
                    HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
            assertEquals(HttpStatus.OK, reloadRes.getStatusCode());
            assertEquals(res1.getBody().get("id"), reloadRes.getBody().get("id"));
            assertEquals(1L, quizAttemptRepository.countByQuizId(quizId));
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void startAttempt_whenAlreadySubmitted_rejected409AndUniqueConstraintEnforced_TC_QZ_04_02() {
        ResponseEntity<Map> first = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
        assertEquals(HttpStatus.OK, first.getStatusCode());
        assertEquals(1L, quizAttemptRepository.countByQuizId(publishedQuiz.getId()));

        User eligible = userRepository.findByUsername("qz04_student_ok").orElseThrow();
        QuizAttempt attempt = quizAttemptRepository.findByQuizIdAndStudentId(publishedQuiz.getId(), eligible.getId())
                .orElseThrow();
        attempt.setStatus(QuizAttemptStatus.SUBMITTED);
        attempt.setSubmitTime(Instant.now());
        attempt.setScore(new BigDecimal("10.00"));
        quizAttemptRepository.saveAndFlush(attempt);

        // Retry after SUBMITTED -> 409 ATTEMPT_ALREADY_SUBMITTED, no new attempt created
        ResponseEntity<Map> retry = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
        assertEquals(HttpStatus.CONFLICT, retry.getStatusCode());
        assertEquals("ATTEMPT_ALREADY_SUBMITTED", retry.getBody().get("errorCode"));
        assertEquals(1L, quizAttemptRepository.countByQuizId(publishedQuiz.getId()));

        // DB UNIQUE(quiz_id, student_id) constraint rejects duplicate insert at schema level
        assertThrows(DataIntegrityViolationException.class, () -> quizAttemptRepository.saveAndFlush(
                new QuizAttempt(publishedQuiz.getId(), eligible.getId(),
                        Instant.now(), publishedQuiz.getDeadline(), "[]")));
    }

    @Test
    void startAttempt_concurrentWithTeacherRemoveAndStudentLeave_mutuallyExclusive_CL0405() throws Exception {
        User eligible = userRepository.findByUsername("qz04_student_ok").orElseThrow();
        User exactEq = userRepository.findByUsername("qz04_student_eq").orElseThrow();

        // Race A: Student start attempt vs Teacher DELETE /classes/{id}/members/{studentId}
        CyclicBarrier barrierA = new CyclicBarrier(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> startFutureA = pool.submit(() -> {
                barrierA.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                        HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
            });
            Future<ResponseEntity<Map>> removeFutureA = pool.submit(() -> {
                barrierA.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/classes/" + clazz.getId() + "/members/" + eligible.getId(),
                        HttpMethod.DELETE, new HttpEntity<>(authHeaders(teacherToken)), Map.class);
            });

            ResponseEntity<Map> startResA = startFutureA.get(10, TimeUnit.SECONDS);
            ResponseEntity<Map> removeResA = removeFutureA.get(10, TimeUnit.SECONDS);

            if (startResA.getStatusCode() == HttpStatus.OK) {
                assertEquals(HttpStatus.CONFLICT, removeResA.getStatusCode());
                assertEquals("MEMBER_HAS_ACTIVITY", removeResA.getBody().get("errorCode"));
                assertTrue(quizAttemptRepository.findByQuizIdAndStudentId(publishedQuiz.getId(), eligible.getId()).isPresent());
                assertTrue(classMemberRepository.existsByClassIdAndStudentId(clazz.getId(), eligible.getId()));
            } else {
                assertEquals(HttpStatus.FORBIDDEN, startResA.getStatusCode());
                assertEquals(HttpStatus.OK, removeResA.getStatusCode());
                assertTrue(quizAttemptRepository.findByQuizIdAndStudentId(publishedQuiz.getId(), eligible.getId()).isEmpty());
                assertFalse(classMemberRepository.existsByClassIdAndStudentId(clazz.getId(), eligible.getId()));
            }

            // Race B: Student start attempt vs Student POST /classes/{id}/leave
            CyclicBarrier barrierB = new CyclicBarrier(2);
            Future<ResponseEntity<Map>> startFutureB = pool.submit(() -> {
                barrierB.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                        HttpMethod.POST, new HttpEntity<>(authHeaders(exactBoundaryStudentToken)), Map.class);
            });
            Future<ResponseEntity<Map>> leaveFutureB = pool.submit(() -> {
                barrierB.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/classes/" + clazz.getId() + "/leave",
                        HttpMethod.POST, new HttpEntity<>(authHeaders(exactBoundaryStudentToken)), Map.class);
            });

            ResponseEntity<Map> startResB = startFutureB.get(10, TimeUnit.SECONDS);
            ResponseEntity<Map> leaveResB = leaveFutureB.get(10, TimeUnit.SECONDS);

            if (startResB.getStatusCode() == HttpStatus.OK) {
                assertEquals(HttpStatus.CONFLICT, leaveResB.getStatusCode());
                assertEquals("MEMBER_HAS_ACTIVITY", leaveResB.getBody().get("errorCode"));
                assertTrue(quizAttemptRepository.findByQuizIdAndStudentId(publishedQuiz.getId(), exactEq.getId()).isPresent());
                assertTrue(classMemberRepository.existsByClassIdAndStudentId(clazz.getId(), exactEq.getId()));
            } else {
                assertEquals(HttpStatus.FORBIDDEN, startResB.getStatusCode());
                assertEquals(HttpStatus.OK, leaveResB.getStatusCode());
                assertTrue(quizAttemptRepository.findByQuizIdAndStudentId(publishedQuiz.getId(), exactEq.getId()).isEmpty());
                assertFalse(classMemberRepository.existsByClassIdAndStudentId(clazz.getId(), exactEq.getId()));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void listAndDetailQuizzes_enrichStudentStatusAndTeacherLockSummary_QZ0405() {
        // Seed an expired published quiz (no attempt) so Student sees EXPIRED
        Instant pastDeadline = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MILLIS);
        Quiz expiredQuiz = new Quiz(clazz.getId(), "Expired Summary Quiz", null, pastDeadline, 15, false, false);
        expiredQuiz.setStatus(QuizStatus.PUBLISHED);
        expiredQuiz = quizRepository.saveAndFlush(expiredQuiz);
        seedQuestion(expiredQuiz.getId(), "Expired Q?");

        // Before start: Student sees NOT_STARTED on publishedQuiz, EXPIRED on expiredQuiz; Teacher sees attemptCount=0, isLocked=false
        ResponseEntity<java.util.List> studentListBefore = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/quizzes",
                HttpMethod.GET, new HttpEntity<>(authHeaders(eligibleStudentToken)), java.util.List.class);
        assertEquals(HttpStatus.OK, studentListBefore.getStatusCode());
        Map<String, Object> pubBefore = findQuizInList(studentListBefore.getBody(), publishedQuiz.getId());
        Map<String, Object> expBefore = findQuizInList(studentListBefore.getBody(), expiredQuiz.getId());
        assertEquals("NOT_STARTED", pubBefore.get("studentStatus"));
        assertNull(pubBefore.get("attemptId"));
        assertEquals("EXPIRED", expBefore.get("studentStatus"));
        assertNotNull(pubBefore.get("serverTime"));

        ResponseEntity<java.util.List> teacherListBefore = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/quizzes",
                HttpMethod.GET, new HttpEntity<>(authHeaders(teacherToken)), java.util.List.class);
        Map<String, Object> teacherPubBefore = findQuizInList(teacherListBefore.getBody(), publishedQuiz.getId());
        assertEquals(0, ((Number) teacherPubBefore.get("attemptCount")).intValue());
        assertEquals(false, teacherPubBefore.get("isLocked"));

        // Student starts publishedQuiz -> IN_PROGRESS + attemptId + effectiveEndTime; Teacher sees attemptCount=1, isLocked=true
        ResponseEntity<Map> started = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
        assertEquals(HttpStatus.OK, started.getStatusCode());
        Long attemptId = ((Number) started.getBody().get("id")).longValue();

        ResponseEntity<Map> studentDetailInProgress = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(eligibleStudentToken)), Map.class);
        assertEquals(HttpStatus.OK, studentDetailInProgress.getStatusCode());
        assertEquals("IN_PROGRESS", studentDetailInProgress.getBody().get("studentStatus"));
        assertEquals(attemptId, ((Number) studentDetailInProgress.getBody().get("attemptId")).longValue());
        assertNotNull(studentDetailInProgress.getBody().get("effectiveEndTime"));
        assertNotNull(studentDetailInProgress.getBody().get("serverTime"));

        ResponseEntity<java.util.List> teacherListAfter = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/quizzes",
                HttpMethod.GET, new HttpEntity<>(authHeaders(teacherToken)), java.util.List.class);
        Map<String, Object> teacherPubAfter = findQuizInList(teacherListAfter.getBody(), publishedQuiz.getId());
        assertEquals(1, ((Number) teacherPubAfter.get("attemptCount")).intValue());
        assertEquals(true, teacherPubAfter.get("isLocked"));

        // Mark attempt SUBMITTED -> Student sees SUBMITTED + score
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId).orElseThrow();
        attempt.setStatus(QuizAttemptStatus.SUBMITTED);
        attempt.setSubmitTime(Instant.now());
        attempt.setScore(new BigDecimal("8.50"));
        quizAttemptRepository.saveAndFlush(attempt);

        ResponseEntity<java.util.List> studentListSubmitted = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/quizzes",
                HttpMethod.GET, new HttpEntity<>(authHeaders(eligibleStudentToken)), java.util.List.class);
        Map<String, Object> pubSubmitted = findQuizInList(studentListSubmitted.getBody(), publishedQuiz.getId());
        assertEquals("SUBMITTED", pubSubmitted.get("studentStatus"));
        assertEquals(attemptId, ((Number) pubSubmitted.get("attemptId")).longValue());
        assertEquals(0, new BigDecimal("8.50").compareTo(new BigDecimal(pubSubmitted.get("score").toString())));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> findQuizInList(java.util.List<?> list, Long quizId) {
        for (Object item : list) {
            Map<String, Object> m = (Map<String, Object>) item;
            if (quizId.equals(((Number) m.get("id")).longValue())) {
                return m;
            }
        }
        fail("Quiz id " + quizId + " not found in list");
        return Map.of();
    }
}
