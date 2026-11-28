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
 * QZ-02.02 integration tests — PUT & GET /api/v1/quizzes/{quizId}/questions (TC-QZ-02-01, Spec §5.1, QZ-02).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizQuestionsIntegrationTest {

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
    JdbcTemplate jdbc;

    private String ownerToken;
    private String otherTeacherToken;
    private String studentToken;
    private Quiz draftQuiz;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    @BeforeEach
    void setUp() {
        cleanDb();
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        ownerToken = registerAndLogin("qz0202_owner", Role.TEACHER);
        otherTeacherToken = registerAndLogin("qz0202_other", Role.TEACHER);
        studentToken = registerAndLogin("qz0202_student", Role.STUDENT);

        User owner = userRepository.findByUsername("qz0202_owner").orElseThrow();
        User student = userRepository.findByUsername("qz0202_student").orElseThrow();
        Clazz clazz = classRepository.save(new Clazz("Algorithms", "Algo", "QZ0202", owner.getId()));
        classMemberRepository.save(new ClassMember(clazz.getId(), student.getId(), Instant.now()));

        draftQuiz = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Draft Quiz QZ02", null, null, null, false, false));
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
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            headers.setBearerAuth(token);
        }
        return headers;
    }

    private Map<String, Object> validQuestion(String content, int correctIdx) {
        return Map.of(
                "content", content,
                "options", List.of(
                        Map.of("content", "Option A", "isCorrect", correctIdx == 0),
                        Map.of("content", "Option B", "isCorrect", correctIdx == 1),
                        Map.of("content", "Option C", "isCorrect", correctIdx == 2),
                        Map.of("content", "Option D", "isCorrect", correctIdx == 3)
                )
        );
    }

    @Test
    @SuppressWarnings("unchecked")
    void addEditDeleteQuestions_TC_QZ_02_01_preservesContentOrderAndOptions() {
        // 1. Add 2 questions
        Map<String, Object> addPayload = Map.of("questions", List.of(
                validQuestion("  What is 2 + 2?  ", 1),
                validQuestion("What is Big-O of binary search?", 2)
        ));
        ResponseEntity<List<Map<String, Object>>> added = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(addPayload, authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});

        assertEquals(HttpStatus.OK, added.getStatusCode());
        assertNotNull(added.getBody());
        assertEquals(2, added.getBody().size());
        assertEquals("What is 2 + 2?", added.getBody().get(0).get("content"));
        assertEquals(0, ((Number) added.getBody().get(0).get("orderIndex")).intValue());
        assertEquals(1, ((Number) added.getBody().get(1).get("orderIndex")).intValue());
        List<Map<String, Object>> q0Opts = (List<Map<String, Object>>) added.getBody().get(0).get("options");
        assertEquals(4, q0Opts.size());
        assertEquals(true, q0Opts.get(1).get("isCorrect"));

        // 2. Edit first question & reorder / delete second question -> 1 question remains
        Map<String, Object> editPayload = Map.of("questions", List.of(
                validQuestion("Updated Q1", 3)
        ));
        ResponseEntity<List<Map<String, Object>>> edited = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(editPayload, authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});

        assertEquals(HttpStatus.OK, edited.getStatusCode());
        assertEquals(1, edited.getBody().size());
        assertEquals("Updated Q1", edited.getBody().get(0).get("content"));
        assertEquals(0, ((Number) edited.getBody().get(0).get("orderIndex")).intValue());
        assertEquals(1, questionRepository.countByQuizId(draftQuiz.getId()));

        // Verify via GET /quizzes/{id}/questions
        ResponseEntity<List<Map<String, Object>>> fetched = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, fetched.getStatusCode());
        assertEquals(1, fetched.getBody().size());
        assertEquals("Updated Q1", fetched.getBody().get(0).get("content"));

        // 3. Delete remaining question (empty list allowed on DRAFT)
        ResponseEntity<List<Map<String, Object>>> cleared = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", List.of()), authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, cleared.getStatusCode());
        assertTrue(cleared.getBody().isEmpty());
        assertEquals(0, questionRepository.countByQuizId(draftQuiz.getId()));
    }

    @Test
    @SuppressWarnings("unchecked")
    void invalidQuestions_returns400WithFieldErrors_andKeepsPreviousData() {
        // Seed 1 valid question first
        ResponseEntity<List<Map<String, Object>>> seed = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", List.of(validQuestion("Original Q", 0))), authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, seed.getStatusCode());

        // Null body -> 400 fieldErrors.questions
        ResponseEntity<Map> nullBody = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(null, authHeaders(ownerToken)),
                Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, nullBody.getStatusCode());
        assertTrue(((Map<String, String>) nullBody.getBody().get("fieldErrors")).containsKey("questions"));

        // Blank question content, wrong option count (3), blank option -> 400
        Map<String, Object> bad1 = Map.of("questions", List.of(
                Map.of("content", "   ", "options", List.of(
                        Map.of("content", "A", "isCorrect", true),
                        Map.of("content", "  ", "isCorrect", false),
                        Map.of("content", "C", "isCorrect", false)
                ))
        ));
        ResponseEntity<Map> resBad1 = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(bad1, authHeaders(ownerToken)),
                Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resBad1.getStatusCode());
        Map<String, String> fe1 = (Map<String, String>) resBad1.getBody().get("fieldErrors");
        assertTrue(fe1.containsKey("questions[0].content"));
        assertTrue(fe1.containsKey("questions[0].options"));
        assertTrue(fe1.containsKey("questions[0].options[1].content"));

        // 0 correct answers -> 400 fieldErrors.questions[0].correctOption
        Map<String, Object> noCorrect = Map.of("questions", List.of(
                Map.of("content", "Q?", "options", List.of(
                        Map.of("content", "A", "isCorrect", false),
                        Map.of("content", "B", "isCorrect", false),
                        Map.of("content", "C", "isCorrect", false),
                        Map.of("content", "D", "isCorrect", false)
                ))
        ));
        ResponseEntity<Map> resNoCorrect = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(noCorrect, authHeaders(ownerToken)),
                Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resNoCorrect.getStatusCode());
        assertTrue(((Map<String, String>) resNoCorrect.getBody().get("fieldErrors"))
                .containsKey("questions[0].correctOption"));

        // 2 correct answers -> 400 fieldErrors.questions[0].correctOption
        Map<String, Object> twoCorrect = Map.of("questions", List.of(
                Map.of("content", "Q?", "options", List.of(
                        Map.of("content", "A", "isCorrect", true),
                        Map.of("content", "B", "isCorrect", true),
                        Map.of("content", "C", "isCorrect", false),
                        Map.of("content", "D", "isCorrect", false)
                ))
        ));
        ResponseEntity<Map> resTwoCorrect = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(twoCorrect, authHeaders(ownerToken)),
                Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resTwoCorrect.getStatusCode());
        assertTrue(((Map<String, String>) resTwoCorrect.getBody().get("fieldErrors"))
                .containsKey("questions[0].correctOption"));

        // Content > 2000 chars and option > 500 chars -> 400
        Map<String, Object> tooLong = Map.of("questions", List.of(
                Map.of("content", "q".repeat(2001), "options", List.of(
                        Map.of("content", "o".repeat(501), "isCorrect", true),
                        Map.of("content", "B", "isCorrect", false),
                        Map.of("content", "C", "isCorrect", false),
                        Map.of("content", "D", "isCorrect", false)
                ))
        ));
        ResponseEntity<Map> resLong = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(tooLong, authHeaders(ownerToken)),
                Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resLong.getStatusCode());
        Map<String, String> feLong = (Map<String, String>) resLong.getBody().get("fieldErrors");
        assertTrue(feLong.containsKey("questions[0].content"));
        assertTrue(feLong.containsKey("questions[0].options[0].content"));

        // Existing question preserved intact
        List<Question> stillThere = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(draftQuiz.getId());
        assertEquals(1, stillThere.size());
        assertEquals("Original Q", stillThere.get(0).getContent());
    }

    @Test
    void validBoundaries_2000CharQuestionAnd500CharOption_pass() {
        String maxQ = "q".repeat(2000);
        String maxOpt = "o".repeat(500);
        Map<String, Object> boundary = Map.of("questions", List.of(
                Map.of("content", maxQ, "options", List.of(
                        Map.of("content", maxOpt, "isCorrect", true),
                        Map.of("content", "B", "isCorrect", false),
                        Map.of("content", "C", "isCorrect", false),
                        Map.of("content", "D", "isCorrect", false)
                ))
        ));
        ResponseEntity<List<Map<String, Object>>> res = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(boundary, authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(maxQ, res.getBody().get(0).get("content"));
    }

    @Test
    void accessControl_onlyTeacherOwnerCanReadOrWriteQuestions() {
        Map<String, Object> body = Map.of("questions", List.of(validQuestion("Q1", 0)));

        // Unauthenticated -> 401
        assertEquals(HttpStatus.UNAUTHORIZED, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT, new HttpEntity<>(body, authHeaders(null)), Map.class).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.GET, new HttpEntity<>(authHeaders(null)), Map.class).getStatusCode());

        // Student in class -> 403 (never exposes isCorrect or allows writes)
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT, new HttpEntity<>(body, authHeaders(studentToken)), Map.class).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.GET, new HttpEntity<>(authHeaders(studentToken)), Map.class).getStatusCode());

        // Other teacher -> 403
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT, new HttpEntity<>(body, authHeaders(otherTeacherToken)), Map.class).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.GET, new HttpEntity<>(authHeaders(otherTeacherToken)), Map.class).getStatusCode());

        // Missing quiz -> 404
        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(
                base() + "/quizzes/999999/questions",
                HttpMethod.PUT, new HttpEntity<>(body, authHeaders(ownerToken)), Map.class).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(
                base() + "/quizzes/999999/questions",
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerToken)), Map.class).getStatusCode());
    }

    @Test
    @SuppressWarnings("unchecked")
    void publishedQuiz_rejectsEmptyQuestionsList_400_andPreservesExistingQuestions() {
        // Seed 1 valid question and mark quiz PUBLISHED (unlocked, 0 attempts)
        ResponseEntity<List<Map<String, Object>>> seed = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", List.of(validQuestion("Published Q1", 0))), authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, seed.getStatusCode());

        draftQuiz.setStatus(QuizStatus.PUBLISHED);
        draftQuiz.setDeadline(Instant.now().plusSeconds(3600));
        draftQuiz.setTimeLimit(30);
        quizRepository.saveAndFlush(draftQuiz);

        ResponseEntity<Map> res = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", List.of()), authHeaders(ownerToken)),
                Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("VALIDATION_ERROR", res.getBody().get("errorCode"));
        assertTrue(((Map<String, String>) res.getBody().get("fieldErrors")).containsKey("questions"));

        // Existing question preserved intact
        List<Question> stillThere = questionRepository.findByQuizIdOrderByOrderIndexAscIdAsc(draftQuiz.getId());
        assertEquals(1, stillThere.size());
        assertEquals("Published Q1", stillThere.get(0).getContent());
    }

    @Test
    void replaceQuestions_whenQuizHasAttempt_returns409QuizLocked_andPreservesQuestions() {
        // Seed 1 question and publish quiz
        ResponseEntity<List<Map<String, Object>>> seed = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", List.of(validQuestion("Locked Q1", 2))), authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, seed.getStatusCode());

        draftQuiz.setStatus(QuizStatus.PUBLISHED);
        draftQuiz.setDeadline(Instant.now().plusSeconds(3600));
        draftQuiz.setTimeLimit(30);
        quizRepository.saveAndFlush(draftQuiz);

        // With 0 attempts, PUBLISHED quiz is still unlocked and editable (QZ-11 case 1)
        ResponseEntity<List<Map<String, Object>>> unlockedEdit = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", List.of(validQuestion("Edited Before Attempt", 1))), authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, unlockedEdit.getStatusCode());
        assertEquals("Edited Before Attempt", unlockedEdit.getBody().get(0).get("content"));

        // Insert a quiz_attempt (IN_PROGRESS) -> quiz is now locked
        User student = userRepository.findByUsername("qz0202_student").orElseThrow();
        Instant now = Instant.now();
        jdbc.update(
                "INSERT INTO quiz_attempt (quiz_id, student_id, start_time, effective_end_time, status, presentation_order) " +
                "VALUES (?, ?, ?, ?, 'IN_PROGRESS', '[]'::jsonb)",
                draftQuiz.getId(), student.getId(), java.sql.Timestamp.from(now), java.sql.Timestamp.from(now.plusSeconds(1800)));

        ResponseEntity<Map> lockedRes = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", List.of(validQuestion("Should Fail", 0))), authHeaders(ownerToken)),
                Map.class);
        assertEquals(HttpStatus.CONFLICT, lockedRes.getStatusCode());
        assertEquals("QUIZ_LOCKED", lockedRes.getBody().get("errorCode"));

        // Teacher can still read questions (GET 200) and previous content is untouched
        ResponseEntity<List<Map<String, Object>>> afterLock = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/questions",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders(ownerToken)),
                new ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, afterLock.getStatusCode());
        assertEquals(1, afterLock.getBody().size());
        assertEquals("Edited Before Attempt", afterLock.getBody().get(0).get("content"));
    }
}
