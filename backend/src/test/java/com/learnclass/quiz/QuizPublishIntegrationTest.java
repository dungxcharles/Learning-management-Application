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
    QuestionRepository questionRepository;

    @Autowired
    QuestionOptionRepository questionOptionRepository;

    @Autowired
    JdbcTemplate jdbc;

    private String ownerToken;
    private String otherTeacherToken;
    private String studentToken;
    private Clazz clazz;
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
        clazz = classRepository.save(new Clazz("Publish Class", "Desc", "QZ0301", owner.getId()));
        classMemberRepository.save(new ClassMember(clazz.getId(), student.getId(), Instant.now()));

        draftQuiz = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Draft Quiz", null, Instant.now().plusSeconds(3600), 30, false, false));
        seedValidQuestion(draftQuiz.getId());

        Quiz pub = new Quiz(clazz.getId(), "Already Published", null, Instant.now().plusSeconds(3600), 30, false, false);
        pub.setStatus(QuizStatus.PUBLISHED);
        publishedQuiz = quizRepository.saveAndFlush(pub);
    }

    private void seedValidQuestion(Long quizId) {
        Question q = questionRepository.saveAndFlush(new Question(quizId, "Valid Q?", 0));
        questionOptionRepository.saveAllAndFlush(java.util.List.of(
                new QuestionOption(q.getId(), "A", true),
                new QuestionOption(q.getId(), "B", false),
                new QuestionOption(q.getId(), "C", false),
                new QuestionOption(q.getId(), "D", false)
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
    @SuppressWarnings("unchecked")
    void publish_validDraft_transitionsToPublished_andVisibleToStudent_TC_QZ_03_01() {
        // Before publish: Student cannot see draft in list or open directly
        assertEquals(HttpStatus.NOT_FOUND, rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(studentToken)), Map.class).getStatusCode());

        // Publish valid draft -> 200 PUBLISHED + questionCount
        ResponseEntity<Map> res = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(draftQuiz.getId().intValue(), ((Number) res.getBody().get("id")).intValue());
        assertEquals("PUBLISHED", res.getBody().get("status"));
        assertEquals(1, ((Number) res.getBody().get("questionCount")).intValue());
        assertEquals(QuizStatus.PUBLISHED, quizRepository.findById(draftQuiz.getId()).orElseThrow().getStatus());

        // Teacher sees PUBLISHED + questionCount in class list
        ResponseEntity<java.util.List<Map<String, Object>>> teacherList = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/quizzes",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders(ownerToken)),
                new org.springframework.core.ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, teacherList.getStatusCode());
        Map<String, Object> teacherRow = teacherList.getBody().stream()
                .filter(m -> ((Number) m.get("id")).longValue() == draftQuiz.getId())
                .findFirst().orElseThrow();
        assertEquals("PUBLISHED", teacherRow.get("status"));
        assertEquals(1, ((Number) teacherRow.get("questionCount")).intValue());

        // Enrolled Student now sees the published quiz in class list and can open detail
        ResponseEntity<java.util.List<Map<String, Object>>> studentList = rest.exchange(
                base() + "/classes/" + clazz.getId() + "/quizzes",
                HttpMethod.GET,
                new HttpEntity<>(authHeaders(studentToken)),
                new org.springframework.core.ParameterizedTypeReference<>() {});
        assertEquals(HttpStatus.OK, studentList.getStatusCode());
        Map<String, Object> studentRow = studentList.getBody().stream()
                .filter(m -> ((Number) m.get("id")).longValue() == draftQuiz.getId())
                .findFirst().orElseThrow();
        assertEquals("PUBLISHED", studentRow.get("status"));
        assertEquals(1, ((Number) studentRow.get("questionCount")).intValue());

        ResponseEntity<Map> studentDetail = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId(),
                HttpMethod.GET, new HttpEntity<>(authHeaders(studentToken)), Map.class);
        assertEquals(HttpStatus.OK, studentDetail.getStatusCode());
        assertEquals("PUBLISHED", studentDetail.getBody().get("status"));
        assertEquals(1, ((Number) studentDetail.getBody().get("questionCount")).intValue());

        // Second publish attempt -> 409 QUIZ_ALREADY_PUBLISHED
        ResponseEntity<Map> secondPublish = rest.exchange(
                base() + "/quizzes/" + draftQuiz.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.CONFLICT, secondPublish.getStatusCode());
        assertEquals("QUIZ_ALREADY_PUBLISHED", secondPublish.getBody().get("errorCode"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void publish_invalidConfig_TC_QZ_03_02_returns400FieldErrorsAndKeepsDraft() {
        // 1. Missing deadline
        Quiz noDeadline = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "No Deadline", null, null, 30, false, false));
        seedValidQuestion(noDeadline.getId());
        ResponseEntity<Map> resNoDeadline = rest.exchange(
                base() + "/quizzes/" + noDeadline.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resNoDeadline.getStatusCode());
        assertEquals("VALIDATION_ERROR", resNoDeadline.getBody().get("errorCode"));
        assertTrue(((Map<String, String>) resNoDeadline.getBody().get("fieldErrors")).containsKey("deadline"));
        assertEquals(QuizStatus.DRAFT, quizRepository.findById(noDeadline.getId()).orElseThrow().getStatus());

        // 2. Past deadline (server UTC)
        Quiz pastDeadline = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Past Deadline", null, Instant.now().minusSeconds(60), 30, false, false));
        seedValidQuestion(pastDeadline.getId());
        ResponseEntity<Map> resPast = rest.exchange(
                base() + "/quizzes/" + pastDeadline.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resPast.getStatusCode());
        assertTrue(((Map<String, String>) resPast.getBody().get("fieldErrors")).containsKey("deadline"));
        assertEquals(QuizStatus.DRAFT, quizRepository.findById(pastDeadline.getId()).orElseThrow().getStatus());

        // 3. Invalid timeLimit: null, 0, 181
        for (Integer badLimit : new Integer[]{null, 0, 181}) {
            Quiz badTimeQuiz = quizRepository.saveAndFlush(
                    new Quiz(clazz.getId(), "Bad Limit " + badLimit, null, Instant.now().plusSeconds(3600), badLimit, false, false));
            seedValidQuestion(badTimeQuiz.getId());
            ResponseEntity<Map> resTime = rest.exchange(
                    base() + "/quizzes/" + badTimeQuiz.getId() + "/publish",
                    HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
            assertEquals(HttpStatus.BAD_REQUEST, resTime.getStatusCode());
            assertTrue(((Map<String, String>) resTime.getBody().get("fieldErrors")).containsKey("timeLimit"));
            assertEquals(QuizStatus.DRAFT, quizRepository.findById(badTimeQuiz.getId()).orElseThrow().getStatus());
        }

        // 4. Zero questions
        Quiz noQuestions = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "No Questions", null, Instant.now().plusSeconds(3600), 30, false, false));
        ResponseEntity<Map> resNoQ = rest.exchange(
                base() + "/quizzes/" + noQuestions.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resNoQ.getStatusCode());
        assertTrue(((Map<String, String>) resNoQ.getBody().get("fieldErrors")).containsKey("questions"));
        assertEquals(QuizStatus.DRAFT, quizRepository.findById(noQuestions.getId()).orElseThrow().getStatus());

        // 5. All missing together -> collected into ONE fieldErrors map
        Quiz allMissing = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "All Missing", null, null, null, false, false));
        ResponseEntity<Map> resAll = rest.exchange(
                base() + "/quizzes/" + allMissing.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resAll.getStatusCode());
        Map<String, String> allFe = (Map<String, String>) resAll.getBody().get("fieldErrors");
        assertTrue(allFe.containsKey("deadline"));
        assertTrue(allFe.containsKey("timeLimit"));
        assertTrue(allFe.containsKey("questions"));
    }

    @Test
    void publish_validBoundaries_timeLimit1And180_passConfigValidation() {
        for (int validLimit : new int[]{1, 180}) {
            Quiz q = quizRepository.saveAndFlush(
                    new Quiz(clazz.getId(), "Valid Limit " + validLimit, null, Instant.now().plusSeconds(3600), validLimit, false, false));
            seedValidQuestion(q.getId());
            ResponseEntity<Map> res = rest.exchange(
                    base() + "/quizzes/" + q.getId() + "/publish",
                    HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
            assertEquals(HttpStatus.OK, res.getStatusCode());
            assertEquals("PUBLISHED", res.getBody().get("status"));
            assertEquals(1, ((Number) res.getBody().get("questionCount")).intValue());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void publish_invalidQuestionsInDb_TC_QZ_02_02_returns400IndexedFieldErrorsAndKeepsDraft() {
        // 1. Question with only 3 options
        Quiz threeOpts = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Three Opts", null, Instant.now().plusSeconds(3600), 30, false, false));
        Question q3 = questionRepository.saveAndFlush(new Question(threeOpts.getId(), "Q3?", 0));
        questionOptionRepository.saveAllAndFlush(java.util.List.of(
                new QuestionOption(q3.getId(), "A", true),
                new QuestionOption(q3.getId(), "B", false),
                new QuestionOption(q3.getId(), "C", false)
        ));
        ResponseEntity<Map> res3 = rest.exchange(
                base() + "/quizzes/" + threeOpts.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, res3.getStatusCode());
        assertTrue(((Map<String, String>) res3.getBody().get("fieldErrors")).containsKey("questions[0].options"));
        assertEquals(QuizStatus.DRAFT, quizRepository.findById(threeOpts.getId()).orElseThrow().getStatus());

        // 2. Question with 4 options but one blank option
        Quiz blankOpt = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Blank Opt", null, Instant.now().plusSeconds(3600), 30, false, false));
        Question qBlank = questionRepository.saveAndFlush(new Question(blankOpt.getId(), "QBlank?", 0));
        questionOptionRepository.saveAllAndFlush(java.util.List.of(
                new QuestionOption(qBlank.getId(), "A", true),
                new QuestionOption(qBlank.getId(), "B", false),
                new QuestionOption(qBlank.getId(), "   ", false),
                new QuestionOption(qBlank.getId(), "D", false)
        ));
        ResponseEntity<Map> resBlank = rest.exchange(
                base() + "/quizzes/" + blankOpt.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resBlank.getStatusCode());
        assertTrue(((Map<String, String>) resBlank.getBody().get("fieldErrors"))
                .containsKey("questions[0].options[2].content"));
        assertEquals(QuizStatus.DRAFT, quizRepository.findById(blankOpt.getId()).orElseThrow().getStatus());

        // 3. Question with 0 correct answers
        Quiz zeroCorrect = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Zero Correct", null, Instant.now().plusSeconds(3600), 30, false, false));
        Question q0 = questionRepository.saveAndFlush(new Question(zeroCorrect.getId(), "Q0?", 0));
        questionOptionRepository.saveAllAndFlush(java.util.List.of(
                new QuestionOption(q0.getId(), "A", false),
                new QuestionOption(q0.getId(), "B", false),
                new QuestionOption(q0.getId(), "C", false),
                new QuestionOption(q0.getId(), "D", false)
        ));
        ResponseEntity<Map> res0 = rest.exchange(
                base() + "/quizzes/" + zeroCorrect.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, res0.getStatusCode());
        assertTrue(((Map<String, String>) res0.getBody().get("fieldErrors")).containsKey("questions[0].correctOption"));
        assertEquals(QuizStatus.DRAFT, quizRepository.findById(zeroCorrect.getId()).orElseThrow().getStatus());

        // 4. Question with 2 correct answers
        Quiz twoCorrect = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Two Correct", null, Instant.now().plusSeconds(3600), 30, false, false));
        Question q2 = questionRepository.saveAndFlush(new Question(twoCorrect.getId(), "Q2?", 0));
        questionOptionRepository.saveAllAndFlush(java.util.List.of(
                new QuestionOption(q2.getId(), "A", true),
                new QuestionOption(q2.getId(), "B", true),
                new QuestionOption(q2.getId(), "C", false),
                new QuestionOption(q2.getId(), "D", false)
        ));
        ResponseEntity<Map> res2 = rest.exchange(
                base() + "/quizzes/" + twoCorrect.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, res2.getStatusCode());
        assertTrue(((Map<String, String>) res2.getBody().get("fieldErrors")).containsKey("questions[0].correctOption"));
        assertEquals(QuizStatus.DRAFT, quizRepository.findById(twoCorrect.getId()).orElseThrow().getStatus());

        // 5. Combined config + per-question errors in a single response (Q0 valid, Q1 broken + missing deadline)
        Quiz combined = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Combined Errors", null, null, 30, false, false));
        seedValidQuestion(combined.getId()); // orderIndex 0 (valid)
        Question qBad = questionRepository.saveAndFlush(new Question(combined.getId(), "Broken Q1?", 1));
        questionOptionRepository.saveAllAndFlush(java.util.List.of(
                new QuestionOption(qBad.getId(), "A", false),
                new QuestionOption(qBad.getId(), "  ", false),
                new QuestionOption(qBad.getId(), "C", false),
                new QuestionOption(qBad.getId(), "D", false)
        ));
        ResponseEntity<Map> resCombined = rest.exchange(
                base() + "/quizzes/" + combined.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.BAD_REQUEST, resCombined.getStatusCode());
        Map<String, String> combinedFe = (Map<String, String>) resCombined.getBody().get("fieldErrors");
        assertTrue(combinedFe.containsKey("deadline"));
        assertTrue(combinedFe.containsKey("questions[1].options[1].content"));
        assertTrue(combinedFe.containsKey("questions[1].correctOption"));
        assertFalse(combinedFe.keySet().stream().anyMatch(k -> k.startsWith("questions[0]")));
        assertEquals(QuizStatus.DRAFT, quizRepository.findById(combined.getId()).orElseThrow().getStatus());
    }

    @Test
    @SuppressWarnings("unchecked")
    void titleOnlyDraft_updateMetadataAddQuestionAndPublish_endToEnd_andLocked409() {
        // 1. Create title-only draft (no deadline, no timeLimit, no questions)
        HttpHeaders jsonHeaders = authHeaders(ownerToken);
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);

        Quiz titleOnly = quizRepository.saveAndFlush(
                new Quiz(clazz.getId(), "Title Only Draft", null, null, null, false, false));

        // 2. Update metadata via PUT /quizzes/{id}
        String futureDeadline = Instant.now().plusSeconds(7200).toString();
        ResponseEntity<Map> updated = rest.exchange(
                base() + "/quizzes/" + titleOnly.getId(),
                HttpMethod.PUT,
                new HttpEntity<>(Map.of(
                        "title", "Ready To Publish",
                        "description", "Updated instructions",
                        "deadline", futureDeadline,
                        "timeLimit", 25,
                        "shuffleQuestions", true,
                        "shuffleOptions", true
                ), jsonHeaders),
                Map.class);
        assertEquals(HttpStatus.OK, updated.getStatusCode());
        assertEquals("Ready To Publish", updated.getBody().get("title"));
        assertEquals(25, ((Number) updated.getBody().get("timeLimit")).intValue());
        assertEquals(true, updated.getBody().get("shuffleQuestions"));
        assertEquals(0, ((Number) updated.getBody().get("questionCount")).intValue());

        // 3. Add 1 valid question, then publish
        seedValidQuestion(titleOnly.getId());
        ResponseEntity<Map> pubRes = rest.exchange(
                base() + "/quizzes/" + titleOnly.getId() + "/publish",
                HttpMethod.POST, new HttpEntity<>(authHeaders(ownerToken)), Map.class);
        assertEquals(HttpStatus.OK, pubRes.getStatusCode());
        assertEquals("PUBLISHED", pubRes.getBody().get("status"));
        assertEquals(1, ((Number) pubRes.getBody().get("questionCount")).intValue());

        // 4. Non-owner PUT -> 403
        HttpHeaders studentJson = authHeaders(studentToken);
        studentJson.setContentType(MediaType.APPLICATION_JSON);
        assertEquals(HttpStatus.FORBIDDEN, rest.exchange(
                base() + "/quizzes/" + titleOnly.getId(),
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("title", "Hack"), studentJson),
                Map.class).getStatusCode());

        // 5. QZ-11 allows Title/Description, but changing Time Limit after an attempt remains locked.
        User student = userRepository.findByUsername("qz03_student").orElseThrow();
        Instant now = Instant.now();
        jdbc.update(
                "INSERT INTO quiz_attempt (quiz_id, student_id, start_time, effective_end_time, status, presentation_order) " +
                "VALUES (?, ?, ?, ?, 'IN_PROGRESS', '[]'::jsonb)",
                titleOnly.getId(), student.getId(), java.sql.Timestamp.from(now), java.sql.Timestamp.from(now.plusSeconds(1500)));

        ResponseEntity<Map> lockedPut = rest.exchange(
                base() + "/quizzes/" + titleOnly.getId(),
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("title", "Locked Edit", "deadline", futureDeadline, "timeLimit", 26), jsonHeaders),
                Map.class);
        assertEquals(HttpStatus.CONFLICT, lockedPut.getStatusCode());
        assertEquals("QUIZ_LOCKED", lockedPut.getBody().get("errorCode"));
    }
}
