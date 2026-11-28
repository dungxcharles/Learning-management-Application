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
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-01.03 integration tests — GET /classes/{classId}/quizzes & GET /quizzes/{quizId}.
 * Kiểm chứng tách truy vấn Teacher/Student (TC-QZ-01-01, AC-QZ-01, AC-AU-04).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizReadVisibilityIntegrationTest {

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
    private String memberStudentToken;
    private String outsiderStudentToken;
    private Clazz classA;
    private Clazz classB;
    private Quiz draftA;
    private Quiz publishedA;
    private Quiz publishedB;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        ownerToken = registerAndLogin("qz0103_owner", Role.TEACHER);
        otherTeacherToken = registerAndLogin("qz0103_other", Role.TEACHER);
        memberStudentToken = registerAndLogin("qz0103_member", Role.STUDENT);
        outsiderStudentToken = registerAndLogin("qz0103_outsider", Role.STUDENT);

        User owner = userRepository.findByUsername("qz0103_owner").orElseThrow();
        User member = userRepository.findByUsername("qz0103_member").orElseThrow();

        classA = classRepository.save(new Clazz("Class A", "Desc A", "QZ03AA", owner.getId()));
        classB = classRepository.save(new Clazz("Class B", "Desc B", "QZ03BB", owner.getId()));
        classMemberRepository.save(new ClassMember(classA.getId(), member.getId(), Instant.now()));

        draftA = quizRepository.saveAndFlush(
                new Quiz(classA.getId(), "Draft Quiz A", null, null, null, false, false));

        Quiz pubA = new Quiz(classA.getId(), "Published Quiz A", "Ready", Instant.now().plusSeconds(3600), 30, true, false);
        pubA.setStatus(QuizStatus.PUBLISHED);
        publishedA = quizRepository.saveAndFlush(pubA);

        Quiz pubB = new Quiz(classB.getId(), "Published Quiz B", null, Instant.now().plusSeconds(3600), 20, false, false);
        pubB.setStatus(QuizStatus.PUBLISHED);
        publishedB = quizRepository.saveAndFlush(pubB);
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
    void listQuizzes_teacherSeesDraftAndPublished_studentSeesPublishedOnly() {
        ResponseEntity<List<Map<String, Object>>> teacherRes = rest.exchange(
                base() + "/classes/" + classA.getId() + "/quizzes",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});

        assertEquals(HttpStatus.OK, teacherRes.getStatusCode());
        List<Map<String, Object>> teacherList = teacherRes.getBody();
        assertNotNull(teacherList);
        assertEquals(2, teacherList.size());
        // Descending order: publishedA (newer) before draftA (older); classB not leaked
        assertEquals(publishedA.getId().intValue(), ((Number) teacherList.get(0).get("id")).intValue());
        assertEquals("PUBLISHED", teacherList.get(0).get("status"));
        assertEquals(draftA.getId().intValue(), ((Number) teacherList.get(1).get("id")).intValue());
        assertEquals("DRAFT", teacherList.get(1).get("status"));

        ResponseEntity<List<Map<String, Object>>> studentRes = rest.exchange(
                base() + "/classes/" + classA.getId() + "/quizzes",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders(memberStudentToken)),
                new ParameterizedTypeReference<>() {});

        assertEquals(HttpStatus.OK, studentRes.getStatusCode());
        List<Map<String, Object>> studentList = studentRes.getBody();
        assertNotNull(studentList);
        assertEquals(1, studentList.size());
        assertEquals(publishedA.getId().intValue(), ((Number) studentList.get(0).get("id")).intValue());
        assertEquals("PUBLISHED", studentList.get(0).get("status"));
    }

    @Test
    void listQuizzes_accessControl_401_403_404() {
        ResponseEntity<Map> noAuth = rest.exchange(
                base() + "/classes/" + classA.getId() + "/quizzes",
                HttpMethod.GET, new HttpEntity<>(authHeaders(null)), Map.class);
        assertEquals(HttpStatus.UNAUTHORIZED, noAuth.getStatusCode());

        ResponseEntity<Map> otherTeacher = rest.exchange(
                base() + "/classes/" + classA.getId() + "/quizzes",
                HttpMethod.GET, new HttpEntity<>(authHeaders(otherTeacherToken)), Map.class);
        assertEquals(HttpStatus.FORBIDDEN, otherTeacher.getStatusCode());

        ResponseEntity<Map> outsiderStudent = rest.exchange(
                base() + "/classes/" + classA.getId() + "/quizzes",
                HttpMethod.GET, new HttpEntity<>(authHeaders(outsiderStudentToken)), Map.class);
        assertEquals(HttpStatus.FORBIDDEN, outsiderStudent.getStatusCode());

        ResponseEntity<Map> missingClass = rest.exchange(
                base() + "/classes/999999/quizzes",
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.NOT_FOUND, missingClass.getStatusCode());
    }

    @Test
    void getQuizDetail_teacherSeesDraftAndPublished_studentCannotOpenDraft() {
        // Teacher opens DRAFT and PUBLISHED
        ResponseEntity<Map> teacherDraft = rest.exchange(
                base() + "/quizzes/" + draftA.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.OK, teacherDraft.getStatusCode());
        assertEquals("DRAFT", teacherDraft.getBody().get("status"));
        assertEquals("Draft Quiz A", teacherDraft.getBody().get("title"));

        ResponseEntity<Map> teacherPub = rest.exchange(
                base() + "/quizzes/" + publishedA.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.OK, teacherPub.getStatusCode());
        assertEquals("PUBLISHED", teacherPub.getBody().get("status"));

        // Student member opens PUBLISHED -> 200
        ResponseEntity<Map> studentPub = rest.exchange(
                base() + "/quizzes/" + publishedA.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(memberStudentToken)), Map.class);
        assertEquals(HttpStatus.OK, studentPub.getStatusCode());
        assertEquals("Published Quiz A", studentPub.getBody().get("title"));

        // Student member opens DRAFT directly -> 404, no draft title leaked
        ResponseEntity<String> studentDraft = rest.exchange(
                base() + "/quizzes/" + draftA.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(memberStudentToken)), String.class);
        assertEquals(HttpStatus.NOT_FOUND, studentDraft.getStatusCode());
        assertFalse(studentDraft.getBody().contains("Draft Quiz A"));
    }

    @Test
    void getQuizDetail_accessControl_401_403_404() {
        ResponseEntity<Map> noAuth = rest.exchange(
                base() + "/quizzes/" + publishedA.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(null)), Map.class);
        assertEquals(HttpStatus.UNAUTHORIZED, noAuth.getStatusCode());

        // Outsider student & other teacher cannot access PUBLISHED or DRAFT -> 403
        for (Long qid : List.of(draftA.getId(), publishedA.getId())) {
            ResponseEntity<String> otherTeacher = rest.exchange(
                    base() + "/quizzes/" + qid,
                    HttpMethod.GET, new HttpEntity<>(authHeaders(otherTeacherToken)), String.class);
            assertEquals(HttpStatus.FORBIDDEN, otherTeacher.getStatusCode());
            assertFalse(otherTeacher.getBody().contains("Quiz A"));

            ResponseEntity<String> outsider = rest.exchange(
                    base() + "/quizzes/" + qid,
                    HttpMethod.GET, new HttpEntity<>(authHeaders(outsiderStudentToken)), String.class);
            assertEquals(HttpStatus.FORBIDDEN, outsider.getStatusCode());
            assertFalse(outsider.getBody().contains("Quiz A"));
        }

        // Student member of classA cannot access quiz in classB -> 403
        ResponseEntity<Map> crossClass = rest.exchange(
                base() + "/quizzes/" + publishedB.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(memberStudentToken)), Map.class);
        assertEquals(HttpStatus.FORBIDDEN, crossClass.getStatusCode());

        // Missing quiz -> 404
        ResponseEntity<Map> missing = rest.exchange(
                base() + "/quizzes/999999",
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.NOT_FOUND, missing.getStatusCode());
    }
}
