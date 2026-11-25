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

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-03.01 integration tests — POST /api/v1/quizzes/{quizId}/publish (chủ lớp & trạng thái DRAFT).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizPublishIntegrationTest {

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
    JdbcTemplate jdbc;

    private String ownerToken;
    private String otherTeacherToken;
    private String studentToken;
    private Quiz draftQuiz;
    private Quiz publishedQuiz;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        ownerToken = registerAndLogin("qz03_owner", Role.TEACHER);
        otherTeacherToken = registerAndLogin("qz03_other", Role.TEACHER);
        studentToken = registerAndLogin("qz03_student", Role.STUDENT);

        User owner = userRepository.findByUsername("qz03_owner").orElseThrow();
        User student = userRepository.findByUsername("qz03_student").orElseThrow();
        Clazz clazz = classRepository.save(new Clazz("Publish Class", "Desc", "QZ0301", owner.getId()));
        classMemberRepository.save(new ClassMember(clazz.getId(), student.getId(), Instant.now()));

        draftQuiz = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Draft Quiz", null, Instant.now().plusSeconds(3600), 30, false, false));

        Quiz pub = new Quiz(clazz.getId(), "Already Published", null, Instant.now().plusSeconds(3600), 30, false, false);
        pub.setStatus(QuizStatus.PUBLISHED);
        publishedQuiz = quizRepository.saveAndFlush(pub);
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
    void publish_accessControl_401_403_404() {
        assertEquals(HttpStatus.UNAUTHORIZED, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(null)), Map.class).getStatusCode());

        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(studentToken)), Map.class).getStatusCode());

        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(otherTeacherToken)), Map.class).getStatusCode());

        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(
                base() + "/quizzes/999999/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class).getStatusCode());
    }

    @Test
    void publish_alreadyPublished_returns409QuizAlreadyPublished() {
        ResponseEntity<Map> res = rest.exchange(
                base() + "/quizzes/" + publishedQuiz.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);

        assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
        assertEquals("QUIZ_ALREADY_PUBLISHED", res.getBody().get("errorCode"));
        assertEquals(QuizStatus.PUBLISHED, quizRepository.findById(publishedQuiz.getId()).orElseThrow().getStatus());
    }

    @Test
    void publish_teacherOwnerOnDraft_passesEligibilityGate_QZ0301() {
        ResponseEntity<Map> res = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(draftQuiz.getId().intValue(), ((Number) res.getBody().get("id")).intValue());
        // Remains DRAFT until QZ-03.02..QZ-03.04 add validation and state transition
        assertEquals("DRAFT", res.getBody().get("status"));
    }
}
