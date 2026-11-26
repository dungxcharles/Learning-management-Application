package com.learnclass.quiz;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.quiz.dto.SubmitAttemptRequest;
import com.learnclass.quiz.dto.SubmitAttemptRequest.AnswerItem;
import com.learnclass.quiz.dto.SubmitAttemptResponse;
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
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-08 integration tests — POST /api/v1/attempts/{attemptId}/submit
 * QZ-08.02: Xác minh chủ Attempt (401/403/404), cửa sổ nhận (Effective End Time + 5s),
 *           và quan hệ questionId/optionId thuộc đề (kể cả khi optionId == null), không đổi dữ liệu khi lỗi.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizManualSubmitIntegrationTest {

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

        teacherToken = registerAndLogin("qz08_teacher", Role.TEACHER);
        student1Token = registerAndLogin("qz08_student1", Role.STUDENT);
        student2Token = registerAndLogin("qz08_student2", Role.STUDENT);

        User teacher = userRepository.findByUsername("qz08_teacher").orElseThrow();
        User student1 = userRepository.findByUsername("qz08_student1").orElseThrow();
        User student2 = userRepository.findByUsername("qz08_student2").orElseThrow();

        Clazz clazz = classRepository.save(new Clazz("Submit Class", "Desc", "QZ0801", teacher.getId()));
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

        // Seed an autosaved answer for Q1 (optA) so we can verify rejected submits never mutate DB
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + attemptId + "/answers/" + quizAQ1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", quizAQ1Options.get(0).getId()), authHeaders(student1Token)),
                Map.class).getStatusCode());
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
                new QuestionOption(questionId, prefix + " Opt A", false),
                new QuestionOption(questionId, prefix + " Opt B", true),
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

    private void assertDbUnchanged() {
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId).orElseThrow();
        assertEquals(QuizAttemptStatus.IN_PROGRESS, attempt.getStatus());
        assertNull(attempt.getSubmitTime());
        assertNull(attempt.getScore());
        List<QuizAnswer> answers = quizAnswerRepository.findByAttemptId(attemptId);
        assertEquals(1, answers.size());
        assertEquals(quizAQ1.getId(), answers.get(0).getQuestionId());
        assertEquals(quizAQ1Options.get(0).getId(), answers.get(0).getSelectedOptionId());
    }

    @Test
    void submitAttempt_accessControlAndMissingAttempt_401_403_404_QZ0802() {
        Map<String, Object> validPayload = Map.of("answers", List.of(
                Map.of("questionId", quizAQ1.getId(), "optionId", quizAQ1Options.get(1).getId())
        ));
        String url = base() + "/attempts/" + attemptId + "/submit";

        assertEquals(HttpStatus.UNAUTHORIZED, rest.exchange(
                url, HttpMethod.POST, new HttpEntity<>(validPayload, authHeaders(null)), Map.class).getStatusCode());

        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                url, HttpMethod.POST, new HttpEntity<>(validPayload, authHeaders(teacherToken)), Map.class).getStatusCode());

        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                url, HttpMethod.POST, new HttpEntity<>(validPayload, authHeaders(student2Token)), Map.class).getStatusCode());

        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(
                base() + "/attempts/999999/submit",
                HttpMethod.POST, new HttpEntity<>(validPayload, authHeaders(student1Token)), Map.class).getStatusCode());

        assertDbUnchanged();
    }

    @Test
    void submitAttempt_graceWindowBoundary_exact5sAllowed_after5sRejected409WithoutMutatingDb_QZ0802() {
        User student1 = userRepository.findByUsername("qz08_student1").orElseThrow();
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId).orElseThrow();
        Instant effectiveEnd = attempt.getEffectiveEndTime();

        SubmitAttemptRequest validReq = new SubmitAttemptRequest(List.of(
                new AnswerItem(quizAQ1.getId(), quizAQ1Options.get(1).getId())
        ));

        // 1. Strictly after grace (effectiveEnd + 5s + 1µs) -> 409 ATTEMPT_TIME_EXPIRED, DB unchanged
        BusinessException expiredEx = assertThrows(BusinessException.class, () -> quizAttemptService.submitAttemptAt(
                attemptId, validReq, student1, effectiveEnd.plusSeconds(5).plusNanos(1_000)));
        assertEquals(409, expiredEx.status());
        assertEquals("ATTEMPT_TIME_EXPIRED", expiredEx.errorCode());
        assertDbUnchanged();

        // 2. Exact grace boundary (effectiveEnd + 5s, Spec §5.2 & TC-QZ-08-01) -> allowed, commits SUBMITTED with submitTime == effectiveEnd + 5s
        Instant exactGraceTime = effectiveEnd.plusSeconds(5);
        SubmitAttemptResponse exactGrace = quizAttemptService.submitAttemptAt(
                attemptId, validReq, student1, exactGraceTime);
        assertEquals(attemptId, exactGrace.attemptId());
        assertEquals(QuizAttemptStatus.SUBMITTED, exactGrace.status());
        assertEquals(exactGraceTime, exactGrace.submitTime());
        assertEquals(1, exactGrace.correctCount());
        assertEquals(2, exactGrace.totalQuestions());
        assertEquals(new BigDecimal("5.00"), exactGrace.score());

        // 3. HTTP check on a separate IN_PROGRESS attempt with expired effectiveEndTime -> 409 ATTEMPT_TIME_EXPIRED, DB unchanged
        ResponseEntity<Map> s2Start = rest.exchange(
                base() + "/quizzes/" + quizA.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(student2Token)), Map.class);
        Long s2AttemptId = ((Number) s2Start.getBody().get("id")).longValue();
        QuizAttempt s2Attempt = quizAttemptRepository.findById(s2AttemptId).orElseThrow();
        s2Attempt.setEffectiveEndTime(Instant.now().minusSeconds(10));
        quizAttemptRepository.saveAndFlush(s2Attempt);

        ResponseEntity<Map> httpExpired = rest.exchange(
                base() + "/attempts/" + s2AttemptId + "/submit",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of()), authHeaders(student2Token)),
                Map.class);
        assertEquals(HttpStatus.CONFLICT, httpExpired.getStatusCode());
        assertEquals("ATTEMPT_TIME_EXPIRED", httpExpired.getBody().get("errorCode"));
        assertEquals(QuizAttemptStatus.IN_PROGRESS, quizAttemptRepository.findById(s2AttemptId).orElseThrow().getStatus());
    }

    @Test
    void submitAttempt_rejectsForeignQuestionEvenWithNullOption_andInvalidOptionsWithoutMutatingDb_QZ0802() {
        String url = base() + "/attempts/" + attemptId + "/submit";

        // 1. Missing answers list -> 400 VALIDATION_ERROR
        ResponseEntity<Map> missingAnswers = rest.exchange(
                url, HttpMethod.POST, new HttpEntity<>(Map.of(), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, missingAnswers.getStatusCode());
        assertEquals("VALIDATION_ERROR", missingAnswers.getBody().get("errorCode"));

        // 2. Unknown questionId WITH optionId = null -> MUST still be rejected with 400 INVALID_ANSWER
        Map<String, Object> unknownNullItem = new HashMap<>();
        unknownNullItem.put("questionId", 999999L);
        unknownNullItem.put("optionId", null);
        ResponseEntity<Map> unknownNullRes = rest.exchange(
                url, HttpMethod.POST, new HttpEntity<>(Map.of("answers", List.of(unknownNullItem)), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, unknownNullRes.getStatusCode());
        assertEquals("INVALID_ANSWER", unknownNullRes.getBody().get("errorCode"));

        // 3. Foreign quiz questionId WITH optionId = null -> 400 INVALID_ANSWER
        Map<String, Object> foreignNullItem = new HashMap<>();
        foreignNullItem.put("questionId", quizBQ1.getId());
        foreignNullItem.put("optionId", null);
        ResponseEntity<Map> foreignNullRes = rest.exchange(
                url, HttpMethod.POST, new HttpEntity<>(Map.of("answers", List.of(foreignNullItem)), authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, foreignNullRes.getStatusCode());
        assertEquals("INVALID_ANSWER", foreignNullRes.getBody().get("errorCode"));

        // 4. Cross-question optionId (Q2's option sent for Q1) -> 400 INVALID_ANSWER
        ResponseEntity<Map> crossQuestionRes = rest.exchange(
                url, HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(Map.of("questionId", quizAQ1.getId(), "optionId", quizAQ2Options.get(0).getId()))),
                        authHeaders(student1Token)),
                Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, crossQuestionRes.getStatusCode());
        assertEquals("INVALID_ANSWER", crossQuestionRes.getBody().get("errorCode"));

        // 5. Cross-quiz optionId (Quiz B's option sent for Quiz A Q1) -> 400 INVALID_ANSWER
        ResponseEntity<Map> crossQuizRes = rest.exchange(
                url, HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(Map.of("questionId", quizAQ1.getId(), "optionId", quizBQ1Options.get(0).getId()))),
                        authHeaders(student1Token)),
                Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, crossQuizRes.getStatusCode());
        assertEquals("INVALID_ANSWER", crossQuizRes.getBody().get("errorCode"));

        // 6. Unknown optionId -> 400 INVALID_ANSWER
        ResponseEntity<Map> unknownOptRes = rest.exchange(
                url, HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(Map.of("questionId", quizAQ1.getId(), "optionId", 999999L))),
                        authHeaders(student1Token)),
                Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, unknownOptRes.getStatusCode());
        assertEquals("INVALID_ANSWER", unknownOptRes.getBody().get("errorCode"));

        // After ALL rejected attempts, DB answers and attempt status remain 100% untouched
        assertDbUnchanged();

        // 7. Valid snapshot (Q1 = optB, Q2 = null blank) -> 200 OK
        Map<String, Object> validNullItem = new HashMap<>();
        validNullItem.put("questionId", quizAQ2.getId());
        validNullItem.put("optionId", null);
        ResponseEntity<Map> okRes = rest.exchange(
                url, HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(
                        Map.of("questionId", quizAQ1.getId(), "optionId", quizAQ1Options.get(1).getId()),
                        validNullItem
                )), authHeaders(student1Token)),
                Map.class);
        assertEquals(HttpStatus.OK, okRes.getStatusCode());
        assertEquals(attemptId, ((Number) okRes.getBody().get("attemptId")).longValue());
        assertEquals(2, ((Number) okRes.getBody().get("totalQuestions")).intValue());
    }

    @Test
    void submitAttempt_overridesAutosavedWithScreenSnapshot_scoresAndTransitionsToSubmitted_QZ0803() {
        // Seed a 3-question shuffled quiz (also verifies TC-QZ-05-01 scoring by optionId & AC-QZ-08 / AC-QZ-09 2/3 -> 6.67)
        Quiz shuffledQuiz = new Quiz(quizA.getClassId(), "Shuffled 3Q Quiz", "Desc",
                Instant.now().plusSeconds(3600), 30, true, true);
        shuffledQuiz.setStatus(QuizStatus.PUBLISHED);
        shuffledQuiz = quizRepository.saveAndFlush(shuffledQuiz);

        Question q1 = questionRepository.saveAndFlush(new Question(shuffledQuiz.getId(), "SQ1", 0));
        List<QuestionOption> q1Opts = seedFourOptions(q1.getId(), "SQ1"); // index 1 is correct
        Question q2 = questionRepository.saveAndFlush(new Question(shuffledQuiz.getId(), "SQ2", 1));
        List<QuestionOption> q2Opts = seedFourOptions(q2.getId(), "SQ2"); // index 1 is correct
        Question q3 = questionRepository.saveAndFlush(new Question(shuffledQuiz.getId(), "SQ3", 2));
        List<QuestionOption> q3Opts = seedFourOptions(q3.getId(), "SQ3"); // index 1 is correct

        ResponseEntity<Map> startRes = rest.exchange(
                base() + "/quizzes/" + shuffledQuiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, startRes.getStatusCode());
        Long shuffledAttemptId = ((Number) startRes.getBody().get("id")).longValue();

        // Server autosaved WRONG option A for Q1 and Q3 before screen changed
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + shuffledAttemptId + "/answers/" + q1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", q1Opts.get(0).getId()), authHeaders(student1Token)), Map.class).getStatusCode());
        assertEquals(HttpStatus.OK, rest.exchange(
                base() + "/attempts/" + shuffledAttemptId + "/answers/" + q3.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", q3Opts.get(0).getId()), authHeaders(student1Token)), Map.class).getStatusCode());

        // On-screen snapshot at submit: Q1 = B (correct, overrides autosaved A), Q2 = B (correct, never autosaved), Q3 = omitted (clears autosaved A -> blank)
        Instant beforeSubmit = Instant.now().minusSeconds(1);
        ResponseEntity<Map> submitRes = rest.exchange(
                base() + "/attempts/" + shuffledAttemptId + "/submit",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(
                        Map.of("questionId", q1.getId(), "optionId", q1Opts.get(1).getId()),
                        Map.of("questionId", q2.getId(), "optionId", q2Opts.get(1).getId())
                )), authHeaders(student1Token)),
                Map.class);
        Instant afterSubmit = Instant.now().plusSeconds(1);

        assertEquals(HttpStatus.OK, submitRes.getStatusCode());
        assertEquals("SUBMITTED", submitRes.getBody().get("status"));
        assertEquals(2, ((Number) submitRes.getBody().get("correctCount")).intValue());
        assertEquals(3, ((Number) submitRes.getBody().get("totalQuestions")).intValue());
        assertEquals(0, new BigDecimal("6.67").compareTo(new BigDecimal(submitRes.getBody().get("score").toString())));

        Instant submitTime = Instant.parse((String) submitRes.getBody().get("submitTime"));
        assertFalse(submitTime.isBefore(beforeSubmit) || submitTime.isAfter(afterSubmit));

        // Verify persisted attempt & replaced answers in DB
        QuizAttempt persistedAttempt = quizAttemptRepository.findById(shuffledAttemptId).orElseThrow();
        assertEquals(QuizAttemptStatus.SUBMITTED, persistedAttempt.getStatus());
        assertEquals(submitTime, persistedAttempt.getSubmitTime());
        assertEquals(new BigDecimal("6.67"), persistedAttempt.getScore());

        List<QuizAnswer> persistedAnswers = quizAnswerRepository.findByAttemptId(shuffledAttemptId);
        assertEquals(2, persistedAnswers.size(), "Omitted Q3 must be cleared and only Q1 & Q2 persisted");
        assertEquals(q1Opts.get(1).getId(), quizAnswerRepository.findByAttemptIdAndQuestionId(shuffledAttemptId, q1.getId())
                .orElseThrow().getSelectedOptionId());
        assertEquals(q2Opts.get(1).getId(), quizAnswerRepository.findByAttemptIdAndQuestionId(shuffledAttemptId, q2.getId())
                .orElseThrow().getSelectedOptionId());
        assertTrue(quizAnswerRepository.findByAttemptIdAndQuestionId(shuffledAttemptId, q3.getId()).isEmpty());

        // All-blank snapshot [] clears previously autosaved answer and records real score 0.00 (Spec §11 case 13)
        ResponseEntity<Map> blankSubmit = rest.exchange(
                base() + "/attempts/" + attemptId + "/submit",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of()), authHeaders(student1Token)),
                Map.class);
        assertEquals(HttpStatus.OK, blankSubmit.getStatusCode());
        assertEquals(0, ((Number) blankSubmit.getBody().get("correctCount")).intValue());
        assertEquals(0, new BigDecimal("0.00").compareTo(new BigDecimal(blankSubmit.getBody().get("score").toString())));
        assertTrue(quizAnswerRepository.findByAttemptId(attemptId).isEmpty());
        assertEquals(new BigDecimal("0.00"), quizAttemptRepository.findById(attemptId).orElseThrow().getScore());
    }
}
