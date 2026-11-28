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
 * QZ-01.02 integration tests — POST /api/v1/classes/{classId}/quizzes (Spec §5.1, §7.4 QZ-01, §10.2).
 * Server thật RANDOM_PORT.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizCreateDraftIntegrationTest {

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
    private Clazz clazz;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        ownerToken = registerAndLogin("qz01_owner", Role.TEACHER);
        otherTeacherToken = registerAndLogin("qz01_other", Role.TEACHER);
        studentToken = registerAndLogin("qz01_student", Role.STUDENT);

        User owner = userRepository.findByUsername("qz01_owner").orElseThrow();
        User student = userRepository.findByUsername("qz01_student").orElseThrow();
        clazz = classRepository.save(new Clazz("Software Engineering", "SE Class", "QZ0102", owner.getId()));
        classMemberRepository.save(new ClassMember(clazz.getId(), student.getId(), Instant.now()));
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
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    @SuppressWarnings("unchecked")
    private ResponseEntity<Map<String, Object>> postDraft(Long classId, String token, Map<String, Object> body) {
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, authHeaders(token));
        return (ResponseEntity<Map<String, Object>>) (ResponseEntity<?>) rest.exchange(
                base() + "/classes/" + classId + "/quizzes", HttpMethod.POST, entity, Map.class);
    }

    @Test
    void teacherOwner_createsDraftWithTitleOnly_201() {
        ResponseEntity<Map<String, Object>> res = postDraft(clazz.getId(), ownerToken,
                Map.of("title", "  Midterm Quiz Draft  "));

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        Map<String, Object> body = res.getBody();
        assertNotNull(body);
        assertNotNull(body.get("id"));
        assertEquals(clazz.getId().intValue(), ((Number) body.get("classId")).intValue());
        assertEquals("Midterm Quiz Draft", body.get("title"));
        assertNull(body.get("description"));
        assertEquals("DRAFT", body.get("status"));
        assertNull(body.get("deadline"));
        assertNull(body.get("timeLimit"));
        assertEquals(false, body.get("shuffleQuestions"));
        assertEquals(false, body.get("shuffleOptions"));
        assertNotNull(body.get("createdAt"));

        assertEquals(1, quizRepository.countByClassId(clazz.getId()));
    }

    @Test
    void teacherOwner_createsDraftWithOptionalFields_201AndAlwaysDraft() {
        String deadline = "2026-12-01T10:00:00Z";
        ResponseEntity<Map<String, Object>> res = postDraft(clazz.getId(), ownerToken, Map.of(
                "title", "Week 1 Quiz",
                "description", "  Covers chapter 1  ",
                "deadline", deadline,
                "timeLimit", 45,
                "shuffleQuestions", true,
                "shuffleOptions", true
        ));

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        Map<String, Object> body = res.getBody();
        assertNotNull(body);
        assertEquals("DRAFT", body.get("status"));
        assertEquals("Week 1 Quiz", body.get("title"));
        assertEquals("Covers chapter 1", body.get("description"));
        assertEquals(deadline, body.get("deadline"));
        assertEquals(45, ((Number) body.get("timeLimit")).intValue());
        assertEquals(true, body.get("shuffleQuestions"));
        assertEquals(true, body.get("shuffleOptions"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void invalidPayload_returns400WithFieldErrors_andSavesNothing() {
        // Blank title
        ResponseEntity<Map<String, Object>> blank = postDraft(clazz.getId(), ownerToken, Map.of("title", "   "));
        assertEquals(HttpStatus.BAD_REQUEST, blank.getStatusCode());
        assertEquals("VALIDATION_ERROR", blank.getBody().get("errorCode"));
        assertTrue(((Map<String, String>) blank.getBody().get("fieldErrors")).containsKey("title"));

        // Too short title (2 chars)
        ResponseEntity<Map<String, Object>> shortTitle = postDraft(clazz.getId(), ownerToken, Map.of("title", "ab"));
        assertEquals(HttpStatus.BAD_REQUEST, shortTitle.getStatusCode());
        assertTrue(((Map<String, String>) shortTitle.getBody().get("fieldErrors")).containsKey("title"));

        // Too long title (201 chars)
        ResponseEntity<Map<String, Object>> longTitle = postDraft(clazz.getId(), ownerToken,
                Map.of("title", "a".repeat(201)));
        assertEquals(HttpStatus.BAD_REQUEST, longTitle.getStatusCode());
        assertTrue(((Map<String, String>) longTitle.getBody().get("fieldErrors")).containsKey("title"));

        // Description > 5000 chars + timeLimit out of range (0 and 181)
        ResponseEntity<Map<String, Object>> badOptional = postDraft(clazz.getId(), ownerToken, Map.of(
                "title", "Valid Title",
                "description", "d".repeat(5001),
                "timeLimit", 0
        ));
        assertEquals(HttpStatus.BAD_REQUEST, badOptional.getStatusCode());
        Map<String, String> fe = (Map<String, String>) badOptional.getBody().get("fieldErrors");
        assertTrue(fe.containsKey("description"));
        assertTrue(fe.containsKey("timeLimit"));

        ResponseEntity<Map<String, Object>> overLimit = postDraft(clazz.getId(), ownerToken, Map.of(
                "title", "Valid Title",
                "timeLimit", 181
        ));
        assertEquals(HttpStatus.BAD_REQUEST, overLimit.getStatusCode());
        assertTrue(((Map<String, String>) overLimit.getBody().get("fieldErrors")).containsKey("timeLimit"));

        assertEquals(0, quizRepository.countByClassId(clazz.getId()));
    }

    @Test
    void accessControl_401Unauthenticated_403StudentAndOtherTeacher_404MissingClass() {
        ResponseEntity<Map<String, Object>> noAuth = postDraft(clazz.getId(), null, Map.of("title", "No Auth"));
        assertEquals(HttpStatus.UNAUTHORIZED, noAuth.getStatusCode());

        ResponseEntity<Map<String, Object>> studentRes = postDraft(clazz.getId(), studentToken,
                Map.of("title", "Student Quiz"));
        assertEquals(HttpStatus.FORBIDDEN, studentRes.getStatusCode());

        ResponseEntity<Map<String, Object>> otherRes = postDraft(clazz.getId(), otherTeacherToken,
                Map.of("title", "Other Teacher Quiz"));
        assertEquals(HttpStatus.FORBIDDEN, otherRes.getStatusCode());

        ResponseEntity<Map<String, Object>> missingClass = postDraft(999999L, ownerToken,
                Map.of("title", "Missing Class"));
        assertEquals(HttpStatus.NOT_FOUND, missingClass.getStatusCode());

        assertEquals(0, quizRepository.countByClassId(clazz.getId()));
    }

    @Test
    void draftQuizBlocksClassDelete_CL05() {
        // Remove student so only the draft quiz remains
        jdbc.update("DELETE FROM class_member");

        ResponseEntity<Map<String, Object>> created = postDraft(clazz.getId(), ownerToken,
                Map.of("title", "Draft Blocking Delete"));
        assertEquals(HttpStatus.CREATED, created.getStatusCode());

        ResponseEntity<Map> deleteRes = rest.exchange(
                base() + "/classes/" + clazz.getId(),
                HttpMethod.DELETE,
                new HttpEntity<>(authHeaders(ownerToken)),
                Map.class);
        assertEquals(HttpStatus.CONFLICT, deleteRes.getStatusCode());
        assertEquals("CLASS_NOT_EMPTY", deleteRes.getBody().get("errorCode"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void emptyBody_returns400ValidationError_andValidBoundariesPass_201() {
        // Null/empty request body -> 400 fieldErrors.title
        ResponseEntity<Map<String, Object>> emptyBody = postDraft(clazz.getId(), ownerToken, null);
        assertEquals(HttpStatus.BAD_REQUEST, emptyBody.getStatusCode());
        assertEquals("VALIDATION_ERROR", emptyBody.getBody().get("errorCode"));
        assertTrue(((Map<String, String>) emptyBody.getBody().get("fieldErrors")).containsKey("title"));
        assertEquals(0, quizRepository.countByClassId(clazz.getId()));

        // Lower valid boundaries: title length 3, timeLimit 1
        ResponseEntity<Map<String, Object>> lower = postDraft(clazz.getId(), ownerToken, Map.of(
                "title", "abc",
                "timeLimit", 1
        ));
        assertEquals(HttpStatus.CREATED, lower.getStatusCode());
        assertEquals("abc", lower.getBody().get("title"));
        assertEquals(1, ((Number) lower.getBody().get("timeLimit")).intValue());

        // Upper valid boundaries: title length 200, description length 5000, timeLimit 180
        String maxTitle = "t".repeat(200);
        String maxDesc = "d".repeat(5000);
        ResponseEntity<Map<String, Object>> upper = postDraft(clazz.getId(), ownerToken, Map.of(
                "title", maxTitle,
                "description", maxDesc,
                "timeLimit", 180
        ));
        assertEquals(HttpStatus.CREATED, upper.getStatusCode());
        assertEquals(maxTitle, upper.getBody().get("title"));
        assertEquals(maxDesc, upper.getBody().get("description"));
        assertEquals(180, ((Number) upper.getBody().get("timeLimit")).intValue());

        assertEquals(2, quizRepository.countByClassId(clazz.getId()));
    }
}
