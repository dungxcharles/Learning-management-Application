package com.learnclass.quiz;

import com.learnclass.TestDbCleaner;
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
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-07.02: Kiểm tra ghi nhận receipt timestamp và theo dõi request autosave/nộp đến đúng hạn
 * (ngoài ranh giới @Transactional) để không tự thu khi request hợp lệ vẫn đang xử lý (TC-QZ-07-01, TC-QZ-07-02).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizInFlightTrackingTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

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
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionOptionRepository questionOptionRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private QuizAnswerRepository quizAnswerRepository;

    @Autowired
    private QuizAttemptInFlightTracker inFlightTracker;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private String studentToken;
    private Long quizId;
    private Long attemptId;
    private Instant effectiveEndTime;
    private Long questionId;
    private Long optionCorrectId;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    @AfterEach
    void tearDown() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @BeforeEach
    void setUp() {
        TestDbCleaner.cleanAll(jdbc);
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        authService.register(new RegisterRequest("qz0702_teacher", "Pass123!", "Pass123!", "Teacher", Role.TEACHER.name()));
        authService.register(new RegisterRequest("qz0702_student", "Pass123!", "Pass123!", "Student", Role.STUDENT.name()));
        studentToken = authService.login(new LoginRequest("qz0702_student", "Pass123!")).accessToken();

        User teacher = userRepository.findByUsername("qz0702_teacher").orElseThrow();
        User student = userRepository.findByUsername("qz0702_student").orElseThrow();

        Clazz cls = classRepository.save(new Clazz("Quiz InFlight Class", "Desc", "QZ0702", teacher.getId()));
        classMemberRepository.save(new ClassMember(cls.getId(), student.getId(), Instant.now().minusSeconds(3600)));

        Quiz quiz = new Quiz(cls.getId(), "InFlight Quiz", "Desc",
                Instant.now().plusSeconds(1800).truncatedTo(ChronoUnit.MICROS), 30, false, false);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz = quizRepository.save(quiz);
        quizId = quiz.getId();

        Question q1 = questionRepository.save(new Question(quizId, "Q1", 1));
        questionId = q1.getId();
        questionOptionRepository.save(new QuestionOption(questionId, "A", false));
        optionCorrectId = questionOptionRepository.save(new QuestionOption(questionId, "B", true)).getId();
        questionOptionRepository.save(new QuestionOption(questionId, "C", false));
        questionOptionRepository.save(new QuestionOption(questionId, "D", false));

        ResponseEntity<Map> startRes = rest.exchange(
                base() + "/quizzes/" + quizId + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(studentToken)), Map.class);
        assertEquals(HttpStatus.OK, startRes.getStatusCode());
        attemptId = ((Number) startRes.getBody().get("id")).longValue();
        effectiveEndTime = quizAttemptRepository.findById(attemptId).orElseThrow().getEffectiveEndTime();
    }

    @Test
    void graceWindowBoundary_andTrackerIgnoresLateRequests_QZ0702() {
        Instant end = Instant.parse("2026-11-26T10:00:00Z");

        assertTrue(QuizAttemptInFlightTracker.isWithinGraceWindow(end, end));
        assertTrue(QuizAttemptInFlightTracker.isWithinGraceWindow(end.plusSeconds(5), end));
        assertFalse(QuizAttemptInFlightTracker.isWithinGraceWindow(end.plusSeconds(5).plus(1, ChronoUnit.MICROS), end));

        QuizAttemptInFlightTracker tracker = new QuizAttemptInFlightTracker();
        Instant timelyAt = end.plusSeconds(5);
        Instant lateAt = end.plusSeconds(6);

        // Two concurrent timely requests with the exact same timestamp are tracked independently
        QuizAttemptInFlightTracker.Handle h1 = tracker.track(42L, timelyAt);
        QuizAttemptInFlightTracker.Handle h2 = tracker.track(42L, timelyAt);
        h1.bindQuizId(99L);
        h2.bindQuizId(99L);

        assertEquals(2, tracker.getInFlightCountForAttempt(42L));
        assertTrue(tracker.hasInFlightTimelyRequestForAttempt(42L, end));
        assertTrue(tracker.hasInFlightTimelyRequestForQuiz(99L, end));

        // Closing one handle still keeps the second timely request active; double-close is idempotent
        h1.close();
        h1.close();
        assertEquals(1, tracker.getInFlightCountForAttempt(42L));
        assertTrue(tracker.hasInFlightTimelyRequestForAttempt(42L, end));
        assertTrue(tracker.hasInFlightTimelyRequestForQuiz(99L, end));

        h2.close();
        assertEquals(0, tracker.getInFlightCountForAttempt(42L));
        assertFalse(tracker.hasInFlightTimelyRequestForAttempt(42L, end));
        assertFalse(tracker.hasInFlightTimelyRequestForQuiz(99L, end));

        // Late request arriving after grace window must NOT block auto-submit or detail unlock
        try (QuizAttemptInFlightTracker.Handle late = tracker.track(42L, lateAt)) {
            late.bindQuizId(99L);
            assertEquals(1, tracker.getInFlightCountForAttempt(42L));
            assertFalse(tracker.hasInFlightTimelyRequestForAttempt(42L, end));
            assertFalse(tracker.hasInFlightTimelyRequestForQuiz(99L, end));
        }
        assertEquals(0, tracker.getInFlightCountForAttempt(42L));
    }

    @Test
    void httpAutosaveAndSubmit_trackedBeforeLockAcquisitionAndCleanedUpAfterCommitOrError_QZ0702() throws Exception {
        CountDownLatch lockAcquired = new CountDownLatch(1);
        CountDownLatch releaseLock = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        TransactionTemplate tx = new TransactionTemplate(transactionManager);

        try {
            // 1. Hold PESSIMISTIC_WRITE lock on quiz_attempt so the incoming HTTP autosave waits on the DB lock
            Future<?> lockHolder = pool.submit(() -> tx.executeWithoutResult(status -> {
                quizAttemptRepository.lockById(attemptId).orElseThrow();
                lockAcquired.countDown();
                try {
                    assertTrue(releaseLock.await(10, TimeUnit.SECONDS));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));

            assertTrue(lockAcquired.await(5, TimeUnit.SECONDS), "Lock holder must acquire PESSIMISTIC_WRITE lock");

            // Fire real HTTP autosave while attempt row is locked
            Future<ResponseEntity<Map>> autosaveFuture = pool.submit(() -> rest.exchange(
                    base() + "/attempts/" + attemptId + "/answers/" + questionId,
                    HttpMethod.PUT,
                    new HttpEntity<>(Map.of("optionId", optionCorrectId), authHeaders(studentToken)),
                    Map.class));

            // Wait until the controller has registered the timely in-flight request (before DB lock is released)
            long deadlineWait = System.currentTimeMillis() + 5000;
            while (!inFlightTracker.hasInFlightTimelyRequestForAttempt(attemptId, effectiveEndTime)
                    && System.currentTimeMillis() < deadlineWait) {
                Thread.sleep(15);
            }
            assertTrue(inFlightTracker.hasInFlightTimelyRequestForAttempt(attemptId, effectiveEndTime),
                    "Timely HTTP autosave must be visible in inFlightTracker while waiting for DB lock");

            // Release lock -> autosave commits and tracker handle closes strictly after commit
            releaseLock.countDown();
            lockHolder.get(10, TimeUnit.SECONDS);
            ResponseEntity<Map> autosaveRes = autosaveFuture.get(10, TimeUnit.SECONDS);

            assertEquals(HttpStatus.OK, autosaveRes.getStatusCode());
            assertFalse(inFlightTracker.hasInFlightTimelyRequestForAttempt(attemptId, effectiveEndTime));
            assertEquals(0, inFlightTracker.getInFlightCountForAttempt(attemptId));
            assertEquals(optionCorrectId,
                    quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, questionId).orElseThrow().getSelectedOptionId());

            // 2. Failed HTTP submit (invalid payload 400) must also clean up tracker handle cleanly
            ResponseEntity<Map> badSubmit = rest.exchange(
                    base() + "/attempts/" + attemptId + "/submit",
                    HttpMethod.POST,
                    new HttpEntity<>(Map.of(), authHeaders(studentToken)),
                    Map.class);
            assertEquals(HttpStatus.BAD_REQUEST, badSubmit.getStatusCode());
            assertEquals(0, inFlightTracker.getInFlightCountForAttempt(attemptId));
            assertFalse(inFlightTracker.hasInFlightTimelyRequestForQuiz(quizId, effectiveEndTime));

            // 3. Valid HTTP submit commits and cleans up tracker handle cleanly
            ResponseEntity<Map> okSubmit = rest.exchange(
                    base() + "/attempts/" + attemptId + "/submit",
                    HttpMethod.POST,
                    new HttpEntity<>(Map.of("answers", List.of(
                            Map.of("questionId", questionId, "optionId", optionCorrectId)
                    )), authHeaders(studentToken)),
                    Map.class);
            assertEquals(HttpStatus.OK, okSubmit.getStatusCode());
            assertEquals("SUBMITTED", okSubmit.getBody().get("status"));
            assertEquals(0, inFlightTracker.getInFlightCountForAttempt(attemptId));
            assertFalse(inFlightTracker.hasInFlightTimelyRequestForQuiz(quizId, effectiveEndTime));
        } finally {
            releaseLock.countDown();
            pool.shutdownNow();
        }
    }
}
