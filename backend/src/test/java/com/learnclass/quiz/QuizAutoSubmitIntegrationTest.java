package com.learnclass.quiz;

import com.learnclass.TestDbCleaner;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.quiz.QuizAutoSubmitService.EligibilityStatus;
import com.learnclass.quiz.dto.SaveAnswerRequest;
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

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-07.04: Kiểm tra khóa Attempt, tự thu đúng một lần qua job & API đọc,
 * chấm đáp án autosave qua QuizScoringService.scorePersistedAttempt, ghi Submit Time = Effective End Time,
 * nhánh nộp thủ công đến trễ sau ân hạn (TC-QZ-08-02) và tương đương điểm 2 luồng (TC-QZ-09-01).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizAutoSubmitIntegrationTest {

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
    private QuizAttemptService quizAttemptService;

    @Autowired
    private QuizAttemptInFlightTracker inFlightTracker;

    @Autowired
    private QuizAutoSubmitService quizAutoSubmitService;

    private String student1Token;
    private String student2Token;
    private User student1;
    private User student2;
    private Quiz quiz;
    private Question q1;
    private Question q2;
    private Question q3;
    private Long q1Wrong;
    private Long q1Correct;
    private Long q2Correct;
    private Long q3Correct;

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

        authService.register(new RegisterRequest("qz0704_teacher", "Pass123!", "Pass123!", "Teacher", Role.TEACHER.name()));
        authService.register(new RegisterRequest("qz0704_s1", "Pass123!", "Pass123!", "Student 1", Role.STUDENT.name()));
        authService.register(new RegisterRequest("qz0704_s2", "Pass123!", "Pass123!", "Student 2", Role.STUDENT.name()));

        student1Token = authService.login(new LoginRequest("qz0704_s1", "Pass123!")).accessToken();
        student2Token = authService.login(new LoginRequest("qz0704_s2", "Pass123!")).accessToken();

        User teacher = userRepository.findByUsername("qz0704_teacher").orElseThrow();
        student1 = userRepository.findByUsername("qz0704_s1").orElseThrow();
        student2 = userRepository.findByUsername("qz0704_s2").orElseThrow();

        Clazz cls = classRepository.save(new Clazz("AutoSubmit Finalize Class", "Desc", "QZ0704", teacher.getId()));
        Instant joinedAt = Instant.now().minusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        classMemberRepository.save(new ClassMember(cls.getId(), student1.getId(), joinedAt));
        classMemberRepository.save(new ClassMember(cls.getId(), student2.getId(), joinedAt));

        quiz = new Quiz(cls.getId(), "3Q Shuffled Quiz", "Desc",
                Instant.now().plusSeconds(1800).truncatedTo(ChronoUnit.MICROS), 30, true, true);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz = quizRepository.saveAndFlush(quiz);

        q1 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q1", 1));
        q1Wrong = questionOptionRepository.saveAndFlush(new QuestionOption(q1.getId(), "Q1-A", false)).getId();
        q1Correct = questionOptionRepository.saveAndFlush(new QuestionOption(q1.getId(), "Q1-B", true)).getId();
        questionOptionRepository.saveAndFlush(new QuestionOption(q1.getId(), "Q1-C", false));
        questionOptionRepository.saveAndFlush(new QuestionOption(q1.getId(), "Q1-D", false));

        q2 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q2", 2));
        questionOptionRepository.saveAndFlush(new QuestionOption(q2.getId(), "Q2-A", false));
        q2Correct = questionOptionRepository.saveAndFlush(new QuestionOption(q2.getId(), "Q2-B", true)).getId();
        questionOptionRepository.saveAndFlush(new QuestionOption(q2.getId(), "Q2-C", false));
        questionOptionRepository.saveAndFlush(new QuestionOption(q2.getId(), "Q2-D", false));

        q3 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q3", 3));
        questionOptionRepository.saveAndFlush(new QuestionOption(q3.getId(), "Q3-A", false));
        q3Correct = questionOptionRepository.saveAndFlush(new QuestionOption(q3.getId(), "Q3-B", true)).getId();
        questionOptionRepository.saveAndFlush(new QuestionOption(q3.getId(), "Q3-C", false));
        questionOptionRepository.saveAndFlush(new QuestionOption(q3.getId(), "Q3-D", false));
    }

    @Test
    void evaluateEligibility_nullEffectiveEndTimeReturnsWithinGraceNotEligible_QZ0704() {
        QuizAttempt badInMemory = new QuizAttempt(quiz.getId(), student1.getId(), Instant.now(), null, "[]");
        assertEquals(EligibilityStatus.STILL_WITHIN_GRACE_WINDOW,
                quizAutoSubmitService.evaluateEligibility(badInMemory, Instant.now().plusSeconds(60)));
        assertFalse(quizAutoSubmitService.isEligibleForAutoSubmit(badInMemory, Instant.now().plusSeconds(60)));
    }

    @Test
    void autoSubmit_defersDuringInFlightTimelyAutosavePastGrace_thenFinalizesOnceForJobAndRead_TC_QZ_07_02() throws Exception {
        // Start attempt & autosave initial wrong answer on Q1
        ResponseEntity<Map> startRes = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, startRes.getStatusCode());
        Long attemptId = ((Number) startRes.getBody().get("id")).longValue();

        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + q1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", q1Wrong), authHeaders(student1Token)), Map.class).getStatusCode());

        // Move effective_end_time to 10s in the past so wall clock is past Effective End Time + 5s
        Instant pastEnd = Instant.now().minusSeconds(10).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE quiz_attempt SET start_time = ?, effective_end_time = ? WHERE id = ?",
                Timestamp.from(pastEnd.minusSeconds(600)), Timestamp.from(pastEnd), attemptId);

        // Timely autosave arrived at exact Effective End Time + 5s and is still in flight past +5s
        Instant timelyReceivedAt = pastEnd.plusSeconds(5);
        try (QuizAttemptInFlightTracker.Handle timelyHandle = inFlightTracker.track(attemptId, timelyReceivedAt)) {
            timelyHandle.bindQuizId(quiz.getId());

            // Both job and read API encounter the expired attempt -> MUST defer while timely autosave is in flight
            assertEquals(0, quizAutoSubmitService.autoSubmitAllEligible(Instant.now().truncatedTo(ChronoUnit.MICROS)));

            ResponseEntity<Map> readDuringInFlight = rest.exchange(
                    base() + "/quizzes/" + quiz.getId(),
                    HttpMethod.GET, new HttpEntity<>(authHeaders(student1Token)), Map.class);
            assertEquals(HttpStatus.OK, readDuringInFlight.getStatusCode());
            assertEquals("IN_PROGRESS", readDuringInFlight.getBody().get("studentStatus"));

            // Timely autosave acquires DB lock past +5s wall clock using its timely receipt timestamp (Spec §5.2)
            quizAttemptService.saveAnswerAt(attemptId, q1.getId(), new SaveAnswerRequest(q1Correct), student1, timelyReceivedAt, timelyHandle);
            quizAttemptService.saveAnswerAt(attemptId, q2.getId(), new SaveAnswerRequest(q2Correct), student1, timelyReceivedAt, timelyHandle);
        }

        // Now race @Scheduled job AND read API simultaneously after timely autosave has committed
        CyclicBarrier barrier = new CyclicBarrier(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> jobFuture = pool.submit(() -> {
                barrier.await(5, TimeUnit.SECONDS);
                return quizAutoSubmitService.autoSubmitAllEligible(Instant.now().truncatedTo(ChronoUnit.MICROS));
            });
            Future<ResponseEntity<Map>> readFuture = pool.submit(() -> {
                barrier.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/quizzes/" + quiz.getId(),
                        HttpMethod.GET, new HttpEntity<>(authHeaders(student1Token)), Map.class);
            });

            Integer jobCount = jobFuture.get(10, TimeUnit.SECONDS);
            ResponseEntity<Map> readRes = readFuture.get(10, TimeUnit.SECONDS);

            assertEquals(HttpStatus.OK, readRes.getStatusCode());
            assertEquals("SUBMITTED", readRes.getBody().get("studentStatus"));
            assertEquals(0, new BigDecimal("6.67").compareTo(new BigDecimal(readRes.getBody().get("score").toString())));
            assertTrue(jobCount == 0 || jobCount == 1, "At most one path may perform the single auto-submit transition");
        } finally {
            pool.shutdownNow();
        }

        // Verify DB persisted state: SUBMITTED, submitTime == effectiveEndTime, score == 6.67 (2/3 newly autosaved)
        QuizAttempt finalized = quizAttemptRepository.findById(attemptId).orElseThrow();
        assertEquals(QuizAttemptStatus.SUBMITTED, finalized.getStatus());
        assertEquals(pastEnd, finalized.getSubmitTime());
        assertEquals(new BigDecimal("6.67"), finalized.getScore());

        // Subsequent job run does nothing; resume attempt is rejected 409 ATTEMPT_ALREADY_SUBMITTED
        assertEquals(0, quizAutoSubmitService.autoSubmitAllEligible(Instant.now().truncatedTo(ChronoUnit.MICROS)));
        ResponseEntity<Map> resumeAfterAutoSubmit = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.CONFLICT, resumeAfterAutoSubmit.getStatusCode());
        assertEquals("ATTEMPT_ALREADY_SUBMITTED", resumeAfterAutoSubmit.getBody().get("errorCode"));
    }

    @Test
    void lateFirstManualSubmit_rejected409WithoutMutatingAnswers_thenAutoSubmittedFromAutosaved_TC_QZ_08_02() {
        ResponseEntity<Map> startRes = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student1Token)), Map.class);
        Long attemptId = ((Number) startRes.getBody().get("id")).longValue();

        // Server autosaved only Q1 = correct (1/3 = 3.33)
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + q1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", q1Correct), authHeaders(student1Token)), Map.class).getStatusCode());

        // Expire past grace window (+5s)
        Instant pastEnd = Instant.now().minusSeconds(12).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE quiz_attempt SET start_time = ?, effective_end_time = ? WHERE id = ?",
                Timestamp.from(pastEnd.minusSeconds(600)), Timestamp.from(pastEnd), attemptId);

        // Late first manual submit with different snapshot (all 3 correct = 10.00) -> 409 ATTEMPT_TIME_EXPIRED, answers untouched
        ResponseEntity<Map> lateSubmit = rest.exchange(
                base() + "/attempts/" + attemptId + "/submit",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(
                        Map.of("questionId", q1.getId(), "optionId", q1Correct),
                        Map.of("questionId", q2.getId(), "optionId", q2Correct),
                        Map.of("questionId", q3.getId(), "optionId", q3Correct)
                )), authHeaders(student1Token)),
                Map.class);
        assertEquals(HttpStatus.CONFLICT, lateSubmit.getStatusCode());
        assertEquals("ATTEMPT_TIME_EXPIRED", lateSubmit.getBody().get("errorCode"));
        assertEquals(1, quizAnswerRepository.findByAttemptId(attemptId).size());

        // Reading quiz detail triggers auto-submit from server's autosaved answers (1/3 = 3.33, submitTime = effectiveEndTime)
        ResponseEntity<Map> detailRes = rest.exchange(
                base() + "/quizzes/" + quiz.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, detailRes.getStatusCode());
        assertEquals("SUBMITTED", detailRes.getBody().get("studentStatus"));
        assertEquals(0, new BigDecimal("3.33").compareTo(new BigDecimal(detailRes.getBody().get("score").toString())));

        QuizAttempt finalized = quizAttemptRepository.findById(attemptId).orElseThrow();
        assertEquals(QuizAttemptStatus.SUBMITTED, finalized.getStatus());
        assertEquals(pastEnd, finalized.getSubmitTime());
        assertEquals(new BigDecimal("3.33"), finalized.getScore());
    }

    @Test
    void twoFlowScoringEquivalence_manualSubmitAndAutoSubmitProduceIdenticalScore_TC_QZ_09_01() {
        // Student 1: Manual submit with 2 correct + 1 blank -> 6.67
        ResponseEntity<Map> s1Start = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student1Token)), Map.class);
        Long s1AttemptId = ((Number) s1Start.getBody().get("id")).longValue();

        ResponseEntity<Map> s1Submit = rest.exchange(
                base() + "/attempts/" + s1AttemptId + "/submit",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(
                        Map.of("questionId", q1.getId(), "optionId", q1Correct),
                        Map.of("questionId", q2.getId(), "optionId", q2Correct)
                )), authHeaders(student1Token)),
                Map.class);
        assertEquals(HttpStatus.OK, s1Submit.getStatusCode());
        assertEquals(2, ((Number) s1Submit.getBody().get("correctCount")).intValue());
        assertEquals(3, ((Number) s1Submit.getBody().get("totalQuestions")).intValue());
        BigDecimal manualScore = new BigDecimal(s1Submit.getBody().get("score").toString());
        assertEquals(0, new BigDecimal("6.67").compareTo(manualScore));

        // Student 2: Autosave exact same 2 correct + 1 blank, then auto-submit via scheduled job path -> 6.67
        ResponseEntity<Map> s2Start = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student2Token)), Map.class);
        Long s2AttemptId = ((Number) s2Start.getBody().get("id")).longValue();

        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + s2AttemptId + "/answers/" + q1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", q1Correct), authHeaders(student2Token)), Map.class).getStatusCode());
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + s2AttemptId + "/answers/" + q2.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", q2Correct), authHeaders(student2Token)), Map.class).getStatusCode());

        Instant pastEnd = Instant.now().minusSeconds(15).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE quiz_attempt SET start_time = ?, effective_end_time = ? WHERE id = ?",
                Timestamp.from(pastEnd.minusSeconds(600)), Timestamp.from(pastEnd), s2AttemptId);

        assertEquals(1, quizAutoSubmitService.autoSubmitAllEligible(Instant.now().truncatedTo(ChronoUnit.MICROS)));

        QuizAttempt s2Final = quizAttemptRepository.findById(s2AttemptId).orElseThrow();
        assertEquals(QuizAttemptStatus.SUBMITTED, s2Final.getStatus());
        assertEquals(pastEnd, s2Final.getSubmitTime());
        assertEquals(0, manualScore.compareTo(s2Final.getScore()),
                "Manual submit (QZ-08) and auto-submit (QZ-07) must produce identical score 6.67 (TC-QZ-09-01)");
    }
}
