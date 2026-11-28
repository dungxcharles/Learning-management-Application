package com.learnclass.quiz;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.quiz.dto.SaveAnswerRequest;
import com.learnclass.quiz.dto.SaveAnswerResponse;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-06 integration tests — Autosave và khôi phục lượt làm (PUT /api/v1/attempts/{attemptId}/answers/{questionId}).
 * QZ-06.01: Ánh xạ QuizAnswer (UNIQUE attempt_id, question_id), kiểm quyền sở hữu Attempt,
 *           và kiểm questionId/optionId thuộc đúng đề và câu hỏi của Attempt.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizAutosaveIntegrationTest {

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
    QuizAnswerRepository quizAnswerRepository;

    @Autowired
    QuizAttemptService quizAttemptService;

    @Autowired
    JdbcTemplate jdbc;

    private String teacherToken;
    private String student1Token;
    private String student2Token;

    private Quiz quizA;
    private Question quizAQ1;
    private Question quizAQ2;
    private List<QuestionOption> quizAQ1Options;
    private List<QuestionOption> quizAQ2Options;

    private Quiz quizB;
    private Question quizBQ1;
    private List<QuestionOption> quizBQ1Options;

    private Long attemptId;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        teacherToken = registerAndLogin("qz06_teacher", Role.TEACHER);
        student1Token = registerAndLogin("qz06_student1", Role.STUDENT);
        student2Token = registerAndLogin("qz06_student2", Role.STUDENT);

        User teacher = userRepository.findByUsername("qz06_teacher").orElseThrow();
        User student1 = userRepository.findByUsername("qz06_student1").orElseThrow();
        User student2 = userRepository.findByUsername("qz06_student2").orElseThrow();

        Clazz clazz = classRepository.save(new Clazz("Autosave Class", "Desc", "QZ0601", teacher.getId()));
        Instant joinedAt = Instant.now().minusSeconds(1800);
        classMemberRepository.save(new ClassMember(clazz.getId(), student1.getId(), joinedAt));
        classMemberRepository.save(new ClassMember(clazz.getId(), student2.getId(), joinedAt));

        Instant deadline = Instant.now().plusSeconds(3600);
        quizA = new Quiz(clazz.getId(), "Quiz A", "Desc", deadline, 30, false, false);
        quizA.setStatus(QuizStatus.PUBLISHED);
        quizA = quizRepository.saveAndFlush(quizA);
        quizAQ1 = questionRepository.saveAndFlush(new Question(quizA.getId(), "Quiz A Q1", 0));
        quizAQ1Options = seedFourOptions(quizAQ1.getId(), "AQ1");
        quizAQ2 = questionRepository.saveAndFlush(new Question(quizA.getId(), "Quiz A Q2", 1));
        quizAQ2Options = seedFourOptions(quizAQ2.getId(), "AQ2");

        quizB = new Quiz(clazz.getId(), "Quiz B", "Desc", deadline, 30, false, false);
        quizB.setStatus(QuizStatus.PUBLISHED);
        quizB = quizRepository.saveAndFlush(quizB);
        quizBQ1 = questionRepository.saveAndFlush(new Question(quizB.getId(), "Quiz B Q1", 0));
        quizBQ1Options = seedFourOptions(quizBQ1.getId(), "BQ1");

        ResponseEntity<Map> startRes = rest.exchange(
                base() + "/quizzes/" + quizA.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, startRes.getStatusCode());
        attemptId = ((Number) startRes.getBody().get("id")).longValue();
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

    private List<QuestionOption> seedFourOptions(Long questionId, String prefix) {
        return questionOptionRepository.saveAllAndFlush(List.of(
                new QuestionOption(questionId, prefix + " Opt A", true),
                new QuestionOption(questionId, prefix + " Opt B", false),
                new QuestionOption(questionId, prefix + " Opt C", false),
                new QuestionOption(questionId, prefix + " Opt D", false)
        ));
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) {
            headers.setBearerAuth(token);
        }
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @Test
    void saveAnswer_accessControlAndMissingAttempt_401_403_404_QZ0601() {
        Map<String, Object> validBody = Map.of("optionId", quizAQ1Options.get(0).getId());
        String url = base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId();

        // Unauthenticated -> 401
        assertEquals(HttpStatus.UNAUTHORIZED, rest.exchange(
                url, HttpMethod.PUT, new HttpEntity<>(validBody, authHeaders(null)), Map.class).getStatusCode());

        // Teacher -> 403
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                url, HttpMethod.PUT, new HttpEntity<>(validBody, authHeaders(teacherToken)), Map.class).getStatusCode());

        // Another student -> 403
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                url, HttpMethod.PUT, new HttpEntity<>(validBody, authHeaders(student2Token)), Map.class).getStatusCode());

        // Missing attempt -> 404
        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(
                base() + "/attempts/999999/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(validBody, authHeaders(student1Token)), Map.class).getStatusCode());
    }

    @Test
    void saveAnswer_validatesPayloadAndOptionBelongsToAttemptQuestion_QZ0601() {
        // 1. Missing optionId -> 400 VALIDATION_ERROR
        ResponseEntity<Map> missingOpt = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of(), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, missingOpt.getStatusCode());
        assertEquals("VALIDATION_ERROR", missingOpt.getBody().get("errorCode"));

        // 2. Non-existent questionId -> 400 INVALID_ANSWER
        ResponseEntity<Map> missingQ = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/999999",
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", quizAQ1Options.get(0).getId()), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, missingQ.getStatusCode());
        assertEquals("INVALID_ANSWER", missingQ.getBody().get("errorCode"));

        // 3. Question from another quiz (Quiz B) -> 400 INVALID_ANSWER
        ResponseEntity<Map> otherQuizQ = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizBQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", quizBQ1Options.get(0).getId()), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, otherQuizQ.getStatusCode());
        assertEquals("INVALID_ANSWER", otherQuizQ.getBody().get("errorCode"));

        // 4. Option from Question 2 sent for Question 1 of the SAME quiz -> 400 INVALID_ANSWER
        ResponseEntity<Map> crossQuestionOpt = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", quizAQ2Options.get(0).getId()), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, crossQuestionOpt.getStatusCode());
        assertEquals("INVALID_ANSWER", crossQuestionOpt.getBody().get("errorCode"));

        // 5. Option from another quiz (Quiz B) sent for Quiz A Q1 -> 400 INVALID_ANSWER
        ResponseEntity<Map> crossQuizOpt = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", quizBQ1Options.get(0).getId()), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, crossQuizOpt.getStatusCode());
        assertEquals("INVALID_ANSWER", crossQuizOpt.getBody().get("errorCode"));

        // 6. Non-existent optionId -> 400 INVALID_ANSWER
        ResponseEntity<Map> missingOption = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", 999999L), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, missingOption.getStatusCode());
        assertEquals("INVALID_ANSWER", missingOption.getBody().get("errorCode"));

        // 7. Valid questionId & optionId belonging to Attempt's quiz -> 200 OK
        Long validOptId = quizAQ1Options.get(2).getId();
        ResponseEntity<Map> okRes = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", validOptId), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, okRes.getStatusCode());
        assertEquals(attemptId, ((Number) okRes.getBody().get("attemptId")).longValue());
        assertEquals(quizAQ1.getId(), ((Number) okRes.getBody().get("questionId")).longValue());
        assertEquals(validOptId, ((Number) okRes.getBody().get("optionId")).longValue());
        assertNotNull(okRes.getBody().get("savedAt"));
    }

    @Test
    void quizAnswerEntity_enforcesUniqueAttemptAndQuestion_QZ0601() {
        Instant now = Instant.now();
        QuizAnswer saved = quizAnswerRepository.saveAndFlush(
                new QuizAnswer(attemptId, quizAQ1.getId(), quizAQ1Options.get(0).getId(), now));
        assertNotNull(saved.getId());
        assertEquals(quizAQ1Options.get(0).getId(),
                quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ1.getId()).orElseThrow().getSelectedOptionId());

        assertThrows(DataIntegrityViolationException.class, () -> quizAnswerRepository.saveAndFlush(
                new QuizAnswer(attemptId, quizAQ1.getId(), quizAQ1Options.get(1).getId(), now)));
    }

    @Test
    void saveAnswer_insertsAndUpdatesQuizAnswerUpsert_QZ0602() {
        Long optA = quizAQ1Options.get(0).getId();
        Long optB = quizAQ1Options.get(1).getId();
        Long q2OptC = quizAQ2Options.get(2).getId();

        // 1. Insert first answer for Q1
        ResponseEntity<Map> res1 = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", optA), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, res1.getStatusCode());
        QuizAnswer saved1 = quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ1.getId()).orElseThrow();
        assertEquals(optA, saved1.getSelectedOptionId());
        assertEquals(1, quizAnswerRepository.findByAttemptId(attemptId).size());

        // 2. Update Q1 to optB -> upserts same row (no duplicate)
        ResponseEntity<Map> res2 = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", optB), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, res2.getStatusCode());
        QuizAnswer saved2 = quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ1.getId()).orElseThrow();
        assertEquals(saved1.getId(), saved2.getId());
        assertEquals(optB, saved2.getSelectedOptionId());
        assertFalse(saved2.getUpdatedAt().isBefore(saved1.getUpdatedAt()));
        assertEquals(1, quizAnswerRepository.findByAttemptId(attemptId).size());

        // 3. Save Q2 -> creates second row
        ResponseEntity<Map> res3 = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ2.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", q2OptC), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, res3.getStatusCode());
        assertEquals(2, quizAnswerRepository.findByAttemptId(attemptId).size());
        assertEquals(q2OptC, quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ2.getId())
                .orElseThrow().getSelectedOptionId());
    }

    @Test
    void saveAnswer_graceWindowBoundary_exact5sAllowed_after5sRejected409_QZ0602() {
        User student1 = userRepository.findByUsername("qz06_student1").orElseThrow();
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId).orElseThrow();
        Instant effectiveEnd = attempt.getEffectiveEndTime();

        Long optA = quizAQ1Options.get(0).getId();
        Long optB = quizAQ1Options.get(1).getId();
        Long optC = quizAQ1Options.get(2).getId();
        Long optD = quizAQ1Options.get(3).getId();

        // At effectiveEndTime -> allowed
        SaveAnswerResponse atEnd = quizAttemptService.saveAnswerAt(
                attemptId, quizAQ1.getId(), new SaveAnswerRequest(optA), student1, effectiveEnd);
        assertEquals(optA, atEnd.optionId());

        // Inside 5s grace (effectiveEnd + 3s) -> allowed
        SaveAnswerResponse inGrace = quizAttemptService.saveAnswerAt(
                attemptId, quizAQ1.getId(), new SaveAnswerRequest(optB), student1, effectiveEnd.plusSeconds(3));
        assertEquals(optB, inGrace.optionId());

        // Exact grace boundary (effectiveEnd + 5s, Spec §5.2 & AC-QZ-07) -> allowed
        SaveAnswerResponse exactGrace = quizAttemptService.saveAnswerAt(
                attemptId, quizAQ1.getId(), new SaveAnswerRequest(optC), student1, effectiveEnd.plusSeconds(5));
        assertEquals(optC, exactGrace.optionId());
        assertEquals(optC, quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ1.getId())
                .orElseThrow().getSelectedOptionId());

        // Strictly after grace (effectiveEnd + 5s + 1µs) -> 409 ATTEMPT_TIME_EXPIRED, does NOT overwrite optC
        BusinessException expiredEx = assertThrows(BusinessException.class, () -> quizAttemptService.saveAnswerAt(
                attemptId, quizAQ1.getId(), new SaveAnswerRequest(optD), student1,
                effectiveEnd.plusSeconds(5).plusNanos(1_000)));
        assertEquals(409, expiredEx.status());
        assertEquals("ATTEMPT_TIME_EXPIRED", expiredEx.errorCode());
        assertEquals(optC, quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ1.getId())
                .orElseThrow().getSelectedOptionId());

        // HTTP check with expired effectiveEndTime in DB -> 409 ATTEMPT_TIME_EXPIRED
        attempt.setEffectiveEndTime(Instant.now().minusSeconds(10));
        quizAttemptRepository.saveAndFlush(attempt);
        ResponseEntity<Map> httpExpired = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", optD), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.CONFLICT, httpExpired.getStatusCode());
        assertEquals("ATTEMPT_TIME_EXPIRED", httpExpired.getBody().get("errorCode"));
        assertEquals(optC, quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ1.getId())
                .orElseThrow().getSelectedOptionId());
    }

    @Test
    void saveAnswer_whenAttemptSubmitted_rejected409AndNeverOverwrites_QZ0602() {
        Long optA = quizAQ1Options.get(0).getId();
        Long optB = quizAQ1Options.get(1).getId();

        // Save optA while IN_PROGRESS
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", optA), authHeaders(student1Token)), Map.class).getStatusCode());

        // Mark attempt SUBMITTED even though effectiveEndTime is still in the future
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId).orElseThrow();
        attempt.setStatus(QuizAttemptStatus.SUBMITTED);
        attempt.setSubmitTime(Instant.now());
        quizAttemptRepository.saveAndFlush(attempt);

        // Attempt to overwrite Q1 -> 409 ATTEMPT_ALREADY_SUBMITTED, optA preserved
        ResponseEntity<Map> overwriteRes = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", optB), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.CONFLICT, overwriteRes.getStatusCode());
        assertEquals("ATTEMPT_ALREADY_SUBMITTED", overwriteRes.getBody().get("errorCode"));
        assertEquals(optA, quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ1.getId())
                .orElseThrow().getSelectedOptionId());

        // Attempt to insert new answer for Q2 -> 409 ATTEMPT_ALREADY_SUBMITTED, no row created
        ResponseEntity<Map> insertRes = rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ2.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", quizAQ2Options.get(0).getId()), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.CONFLICT, insertRes.getStatusCode());
        assertEquals("ATTEMPT_ALREADY_SUBMITTED", insertRes.getBody().get("errorCode"));
        assertTrue(quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ2.getId()).isEmpty());
    }

    @Test
    void saveAnswer_concurrentTwoTabsOnSameQuestion_serializedLastWriteWins_TC_QZ_06_02() throws Exception {
        Long optA = quizAQ1Options.get(0).getId();
        Long optB = quizAQ1Options.get(1).getId();
        Long optC = quizAQ1Options.get(2).getId();

        CyclicBarrier barrier = new CyclicBarrier(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> tab1 = pool.submit(() -> {
                barrier.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                        HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", optA), authHeaders(student1Token)), Map.class);
            });
            Future<ResponseEntity<Map>> tab2 = pool.submit(() -> {
                barrier.await(5, TimeUnit.SECONDS);
                return rest.exchange(
                        base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                        HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", optB), authHeaders(student1Token)), Map.class);
            });

            ResponseEntity<Map> res1 = tab1.get(10, TimeUnit.SECONDS);
            ResponseEntity<Map> res2 = tab2.get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.OK, res1.getStatusCode());
            assertEquals(HttpStatus.OK, res2.getStatusCode());

            List<QuizAnswer> answers = quizAnswerRepository.findByAttemptId(attemptId);
            assertEquals(1, answers.size(), "Concurrent upserts must produce exactly 1 QuizAnswer row");
            assertTrue(Set.of(optA, optB).contains(answers.get(0).getSelectedOptionId()));

            // Subsequent write from either tab cleanly becomes the latest persisted value
            ResponseEntity<Map> res3 = rest.exchange(
                    base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                    HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", optC), authHeaders(student1Token)), Map.class);
            assertEquals(HttpStatus.OK, res3.getStatusCode());
            assertEquals(optC, quizAnswerRepository.findByAttemptIdAndQuestionId(attemptId, quizAQ1.getId())
                    .orElseThrow().getSelectedOptionId());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void resumeAttempt_restoresSavedAnswersFromServerScopedPerStudentAndQuiz_TC_QZ_06_01() {
        Long s1Q1Initial = quizAQ1Options.get(0).getId();
        Long s1Q1Updated = quizAQ1Options.get(1).getId();
        Long s1Q2Saved = quizAQ2Options.get(2).getId();
        Long s2Q1Saved = quizAQ1Options.get(3).getId();
        Long s1QuizBQ1Saved = quizBQ1Options.get(1).getId();

        // Student 1 saves Q1 -> updates Q1 -> saves Q2 on Quiz A
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", s1Q1Initial), authHeaders(student1Token)), Map.class).getStatusCode());
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", s1Q1Updated), authHeaders(student1Token)), Map.class).getStatusCode());
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ2.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", s1Q2Saved), authHeaders(student1Token)), Map.class).getStatusCode());

        // Student 2 starts Quiz A and saves a different option for Q1
        ResponseEntity<Map> s2Start = rest.exchange(
                base() + "/quizzes/" + quizA.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(student2Token)), Map.class);
        assertEquals(HttpStatus.OK, s2Start.getStatusCode());
        Long s2AttemptId = ((Number) s2Start.getBody().get("id")).longValue();
        assertTrue(((Map<?, ?>) s2Start.getBody().get("savedAnswers")).isEmpty(),
                "New attempt for student 2 must start with empty savedAnswers");
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + s2AttemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", s2Q1Saved), authHeaders(student2Token)), Map.class).getStatusCode());

        // Student 1 starts Quiz B and saves an option for Quiz B Q1
        ResponseEntity<Map> s1QuizBStart = rest.exchange(
                base() + "/quizzes/" + quizB.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, s1QuizBStart.getStatusCode());
        Long s1QuizBAttemptId = ((Number) s1QuizBStart.getBody().get("id")).longValue();
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + s1QuizBAttemptId + "/answers/" + quizBQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", s1QuizBQ1Saved), authHeaders(student1Token)), Map.class).getStatusCode());

        // Student 1 reloads/resumes Quiz A -> recovers exact server-saved answers for Student 1 + Quiz A only
        ResponseEntity<Map> s1ResumeA = rest.exchange(
                base() + "/quizzes/" + quizA.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, s1ResumeA.getStatusCode());
        assertEquals(attemptId, ((Number) s1ResumeA.getBody().get("id")).longValue());
        Map<String, Object> s1SavedA = (Map<String, Object>) s1ResumeA.getBody().get("savedAnswers");
        assertEquals(2, s1SavedA.size());
        assertEquals(s1Q1Updated, ((Number) s1SavedA.get(String.valueOf(quizAQ1.getId()))).longValue());
        assertEquals(s1Q2Saved, ((Number) s1SavedA.get(String.valueOf(quizAQ2.getId()))).longValue());

        // Student 2 resumes Quiz A -> isolated from Student 1
        ResponseEntity<Map> s2ResumeA = rest.exchange(
                base() + "/quizzes/" + quizA.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(student2Token)), Map.class);
        assertEquals(HttpStatus.OK, s2ResumeA.getStatusCode());
        Map<String, Object> s2SavedA = (Map<String, Object>) s2ResumeA.getBody().get("savedAnswers");
        assertEquals(1, s2SavedA.size());
        assertEquals(s2Q1Saved, ((Number) s2SavedA.get(String.valueOf(quizAQ1.getId()))).longValue());

        // Student 1 resumes Quiz B -> isolated from Quiz A
        ResponseEntity<Map> s1ResumeB = rest.exchange(
                base() + "/quizzes/" + quizB.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, s1ResumeB.getStatusCode());
        Map<String, Object> s1SavedB = (Map<String, Object>) s1ResumeB.getBody().get("savedAnswers");
        assertEquals(1, s1SavedB.size());
        assertEquals(s1QuizBQ1Saved, ((Number) s1SavedB.get(String.valueOf(quizBQ1.getId()))).longValue());
    }
}
