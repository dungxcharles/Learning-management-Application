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
}
