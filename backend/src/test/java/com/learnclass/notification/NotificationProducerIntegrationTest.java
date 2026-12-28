package com.learnclass.notification;

import com.learnclass.assignment.AssignmentRepository;
import com.learnclass.assignment.SubmissionRepository;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.storage.FileStorageService;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * STAB-10.02 (GATE-STAB-10-02): real HTTP business-API producer integration tests
 * covering TC-STAB-NOTI-01, 02, 03, 04, and 08.
 *
 * <p>Runs against a dedicated temporary PostgreSQL schema initialized from canonical
 * {@code schema.sql} (14 tables + write-once {@code protect_notification_state} trigger)
 * so activating {@code notification_state.activated_at} once for producer tests does not
 * mutate the {@code public} schema used by pre-STAB-10 baseline tests.</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class NotificationProducerIntegrationTest {

    private static final String SCHEMA = "stab10_02_it_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    private static final byte[] MINIMAL_PDF = "%PDF-1.4\n1 0 obj<<>>endobj\ntrailer<<>>\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);

    private static String jdbcBaseUrl() {
        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("DB_PORT", "5432");
        String db = System.getenv().getOrDefault("TEST_DB_NAME", "learnclass_test");
        return "jdbc:postgresql://" + host + ":" + port + "/" + db;
    }

    private static String dbUser() {
        return System.getenv().getOrDefault("DB_USER", "learnclass");
    }

    private static String dbPassword() {
        return System.getenv().getOrDefault("DB_PASSWORD", "learnclass");
    }

    @DynamicPropertySource
    static void registerIsolatedSchema(DynamicPropertyRegistry registry) {
        try (Connection c = DriverManager.getConnection(jdbcBaseUrl(), dbUser(), dbPassword());
             Statement st = c.createStatement()) {
            st.execute("CREATE SCHEMA " + SCHEMA);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create isolated schema " + SCHEMA, e);
        }
        registry.add("spring.datasource.url", () -> jdbcBaseUrl() + "?currentSchema=" + SCHEMA);
    }

    @AfterAll
    static void dropIsolatedSchema() {
        try (Connection c = DriverManager.getConnection(jdbcBaseUrl(), dbUser(), dbPassword());
             Statement st = c.createStatement()) {
            st.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to drop isolated schema " + SCHEMA, e);
        }
    }

    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassRepository classes;
    @Autowired ClassMemberRepository members;
    @Autowired AssignmentRepository assignments;
    @Autowired SubmissionRepository submissions;
    @Autowired FileStorageService storage;
    @Autowired JdbcTemplate jdbc;

    private Long teacherId, otherTeacherId, s1Id, s2Id, s3Id, classAId, classBId;
    private String teacherToken, otherTeacherToken, s1Token, s2Token, s3Token;

    @BeforeEach
    void setup() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL");

        String nonce = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        teacherToken = register("p2t" + nonce, Role.TEACHER);
        otherTeacherToken = register("p2o" + nonce, Role.TEACHER);
        s1Token = register("p2s1" + nonce, Role.STUDENT);
        s2Token = register("p2s2" + nonce, Role.STUDENT);
        s3Token = register("p2s3" + nonce, Role.STUDENT);

        teacherId = users.findByUsername("p2t" + nonce).orElseThrow().getId();
        otherTeacherId = users.findByUsername("p2o" + nonce).orElseThrow().getId();
        s1Id = users.findByUsername("p2s1" + nonce).orElseThrow().getId();
        s2Id = users.findByUsername("p2s2" + nonce).orElseThrow().getId();
        s3Id = users.findByUsername("p2s3" + nonce).orElseThrow().getId();

        classAId = classes.saveAndFlush(new Clazz("Producer Class A", "Desc A", ("A" + nonce.substring(0, 5)).toUpperCase(), teacherId)).getId();
        classBId = classes.saveAndFlush(new Clazz("Producer Class B", "Desc B", ("B" + nonce.substring(0, 5)).toUpperCase(), teacherId)).getId();

        Instant joinedEarlier = Instant.now().minusSeconds(300).truncatedTo(ChronoUnit.MICROS);
        members.saveAndFlush(new ClassMember(classAId, s1Id, joinedEarlier));
        members.saveAndFlush(new ClassMember(classAId, s2Id, joinedEarlier));
        members.saveAndFlush(new ClassMember(classBId, s3Id, joinedEarlier));
    }

    @AfterEach
    void cleanup() {
        List<String> docPaths = jdbc.queryForList("SELECT stored_file_path FROM document WHERE class_id IN (?, ?)", String.class, classAId, classBId);
        List<String> subPaths = jdbc.queryForList("SELECT stored_file_path FROM submission WHERE assignment_id IN (SELECT id FROM assignment WHERE class_id IN (?, ?))", String.class, classAId, classBId);
        jdbc.update("DELETE FROM notification WHERE recipient_id IN (?, ?, ?, ?, ?)", teacherId, otherTeacherId, s1Id, s2Id, s3Id);
        jdbc.update("DELETE FROM notification_event WHERE actor_id IN (?, ?, ?, ?, ?)", teacherId, otherTeacherId, s1Id, s2Id, s3Id);
        jdbc.update("DELETE FROM submission WHERE assignment_id IN (SELECT id FROM assignment WHERE class_id IN (?, ?))", classAId, classBId);
        jdbc.update("DELETE FROM question_option WHERE question_id IN (SELECT id FROM question WHERE quiz_id IN (SELECT id FROM quiz WHERE class_id IN (?, ?)))", classAId, classBId);
        jdbc.update("DELETE FROM question WHERE quiz_id IN (SELECT id FROM quiz WHERE class_id IN (?, ?))", classAId, classBId);
        jdbc.update("DELETE FROM quiz WHERE class_id IN (?, ?)", classAId, classBId);
        jdbc.update("DELETE FROM assignment WHERE class_id IN (?, ?)", classAId, classBId);
        jdbc.update("DELETE FROM document WHERE class_id IN (?, ?)", classAId, classBId);
        jdbc.update("DELETE FROM class_member WHERE class_id IN (?, ?)", classAId, classBId);
        jdbc.update("DELETE FROM classes WHERE id IN (?, ?)", classAId, classBId);
        jdbc.update("DELETE FROM users WHERE id IN (?, ?, ?, ?, ?)", teacherId, otherTeacherId, s1Id, s2Id, s3Id);
        docPaths.forEach(storage::delete);
        subPaths.forEach(storage::delete);
    }

    private String register(String username, Role role) {
        auth.register(new RegisterRequest(username, "ProdPass123", "ProdPass123", "User " + username, role.name()));
        return auth.login(new LoginRequest(username, "ProdPass123")).accessToken();
    }

    @SuppressWarnings("rawtypes")
    private ResponseEntity<Map> jsonReq(HttpMethod method, String path, String token, Object body) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        if (body != null) headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, method, new HttpEntity<>(body, headers), Map.class);
    }

    @SuppressWarnings("rawtypes")
    private ResponseEntity<Map> multipartReq(HttpMethod method, String path, String token, MultiValueMap<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, method, new HttpEntity<>(body, headers), Map.class);
    }

    private String downloadFileVersion(long submissionId, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<byte[]> dl = rest.exchange(
                "http://localhost:" + port + "/api/v1/submissions/" + submissionId + "/download",
                HttpMethod.GET, new HttpEntity<>(headers), byte[].class);
        assertEquals(HttpStatus.OK, dl.getStatusCode());
        String version = dl.getHeaders().getFirst("X-Submission-File-Version");
        assertNotNull(version);
        return version;
    }

    private ByteArrayResource filePart(String filename, byte[] bytes) {
        return new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> listItems(String token) {
        ResponseEntity<Map> resp = jsonReq(HttpMethod.GET, "/notifications?limit=50", token, null);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        return (List<Map<String, Object>>) resp.getBody().get("items");
    }

    @Test
    @SuppressWarnings("unchecked")
    void tcNoti01DocumentUploadNotifiesOnlyClassStudentsAndEditOrFailProducesZero() {
        // Invalid upload (title too short) -> 400, 0 notifications
        MultiValueMap<String, Object> badBody = new LinkedMultiValueMap<>();
        badBody.add("title", "ab");
        badBody.add("file", filePart("bad.txt", "hello".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.BAD_REQUEST, multipartReq(HttpMethod.POST, "/classes/" + classAId + "/documents", teacherToken, badBody).getStatusCode());
        assertEquals(0, listItems(s1Token).size());

        // Valid upload -> 201, S1 & S2 get 1 unread DOCUMENT_UPLOADED; S3 & Teacher get 0
        MultiValueMap<String, Object> okBody = new LinkedMultiValueMap<>();
        okBody.add("title", "Lecture Week 1");
        okBody.add("description", "Intro");
        okBody.add("file", filePart("week1.txt", "Lecture notes".getBytes(StandardCharsets.UTF_8)));
        ResponseEntity<Map> uploaded = multipartReq(HttpMethod.POST, "/classes/" + classAId + "/documents", teacherToken, okBody);
        assertEquals(HttpStatus.CREATED, uploaded.getStatusCode());
        long docId = ((Number) uploaded.getBody().get("id")).longValue();

        List<Map<String, Object>> s1Items = listItems(s1Token);
        List<Map<String, Object>> s2Items = listItems(s2Token);
        assertEquals(1, s1Items.size());
        assertEquals(1, s2Items.size());
        assertEquals(0, listItems(s3Token).size());
        assertEquals(0, listItems(teacherToken).size());

        Map<String, Object> item = s1Items.get(0);
        assertEquals("DOCUMENT_UPLOADED", item.get("type"));
        assertEquals(Boolean.FALSE, item.get("read"));
        assertEquals("AVAILABLE", item.get("targetState"));
        assertEquals("Lecture Week 1", item.get("title"));
        assertEquals("Producer Class A", item.get("className"));
        assertNull(item.get("scoreBefore"));
        assertNull(item.get("scoreAfter"));
        Map<String, Object> target = (Map<String, Object>) item.get("target");
        assertEquals("DOCUMENT", target.get("kind"));
        assertEquals(classAId.longValue(), ((Number) target.get("classId")).longValue());
        assertEquals(docId, ((Number) target.get("resourceId")).longValue());

        // Edit metadata & replace file on existing Document -> 200, MUST NOT create new notification
        MultiValueMap<String, Object> editBody = new LinkedMultiValueMap<>();
        editBody.add("title", "Lecture Week 1 Revised");
        editBody.add("file", filePart("week1-v2.txt", "Revised content".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.OK, multipartReq(HttpMethod.PUT, "/documents/" + docId, teacherToken, editBody).getStatusCode());
        assertEquals(1, listItems(s1Token).size());
        assertEquals(1, listItems(s2Token).size());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherId));
    }

    @Test
    @SuppressWarnings("unchecked")
    void tcNoti02QuizAndAssignmentDraftAndFailedPublishProduceZeroValidPublishNotifiesProperScope() {
        Instant futureDeadline = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);

        // 1. Draft Quiz + failed Publish (0 questions) -> 0 notifications
        ResponseEntity<Map> quizDraft = jsonReq(HttpMethod.POST, "/classes/" + classAId + "/quizzes", teacherToken, Map.of(
                "title", "Midterm Quiz",
                "deadline", futureDeadline.toString(),
                "timeLimit", 30,
                "shuffleQuestions", false,
                "shuffleOptions", false
        ));
        assertEquals(HttpStatus.CREATED, quizDraft.getStatusCode());
        long quizId = ((Number) quizDraft.getBody().get("id")).longValue();
        assertEquals(0, listItems(s1Token).size());

        assertEquals(HttpStatus.BAD_REQUEST, jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null).getStatusCode());
        assertEquals(0, listItems(s1Token).size());

        // Add valid question -> still DRAFT, 0 notifications (endpoint returns JSON array)
        HttpHeaders qHeaders = new HttpHeaders();
        qHeaders.setBearerAuth(teacherToken);
        qHeaders.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<List> putQ = rest.exchange(
                "http://localhost:" + port + "/api/v1/quizzes/" + quizId + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of(
                        "questions", List.of(Map.of(
                                "content", "1 + 1 = ?",
                                "options", List.of(
                                        Map.of("content", "1", "isCorrect", false),
                                        Map.of("content", "2", "isCorrect", true),
                                        Map.of("content", "3", "isCorrect", false),
                                        Map.of("content", "4", "isCorrect", false)
                                )
                        ))
                ), qHeaders),
                List.class);
        assertEquals(HttpStatus.OK, putQ.getStatusCode());
        assertEquals(0, listItems(s1Token).size());

        // Valid Quiz Publish -> 200, S1 & S2 get QUIZ_PUBLISHED; S3 & Teacher get 0
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, jsonReq(HttpMethod.POST, "/quizzes/" + quizId + "/publish", teacherToken, null).getStatusCode());

        assertEquals(1, listItems(s1Token).size());
        assertEquals("QUIZ_PUBLISHED", listItems(s1Token).get(0).get("type"));
        Map<String, Object> qTarget = (Map<String, Object>) listItems(s1Token).get(0).get("target");
        assertEquals("QUIZ", qTarget.get("kind"));
        assertEquals(quizId, ((Number) qTarget.get("resourceId")).longValue());
        assertEquals(1, listItems(s2Token).size());
        assertEquals(0, listItems(s3Token).size());
        assertEquals(0, listItems(teacherToken).size());

        // 2. Draft Assignment (no instructions) + failed Publish -> 0 new notifications
        MultiValueMap<String, Object> asgDraftBody = new LinkedMultiValueMap<>();
        asgDraftBody.add("title", "Homework 1");
        asgDraftBody.add("deadline", futureDeadline.toString());
        ResponseEntity<Map> asgDraft = multipartReq(HttpMethod.POST, "/classes/" + classAId + "/assignments", teacherToken, asgDraftBody);
        assertEquals(HttpStatus.CREATED, asgDraft.getStatusCode());
        long asgId = ((Number) asgDraft.getBody().get("id")).longValue();
        assertEquals(HttpStatus.BAD_REQUEST, jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode());
        assertEquals(1, listItems(s1Token).size());

        // Update Draft with instructions then Publish -> 200, S1 & S2 get ASSIGNMENT_PUBLISHED
        MultiValueMap<String, Object> asgFix = new LinkedMultiValueMap<>();
        asgFix.add("title", "Homework 1");
        asgFix.add("instructions", "Complete all problems");
        asgFix.add("deadline", futureDeadline.toString());
        assertEquals(HttpStatus.OK, multipartReq(HttpMethod.PUT, "/assignments/" + asgId, teacherToken, asgFix).getStatusCode());
        assertEquals(1, listItems(s1Token).size());

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode());

        List<Map<String, Object>> s1All = listItems(s1Token);
        assertEquals(2, s1All.size());
        assertEquals("ASSIGNMENT_PUBLISHED", s1All.get(0).get("type"));
        Map<String, Object> aTarget = (Map<String, Object>) s1All.get(0).get("target");
        assertEquals("ASSIGNMENT", aTarget.get("kind"));
        assertEquals(asgId, ((Number) aTarget.get("resourceId")).longValue());
        assertEquals(2, listItems(s2Token).size());
        assertEquals(0, listItems(s3Token).size());
        assertEquals(0, listItems(teacherToken).size());
    }

    @Test
    void tcNoti03And04GradingNullTo0To8To0AndNoEventOnSameScoreFeedbackOrErrors() {
        // Create & publish assignment via real API, submit PDF via real API
        MultiValueMap<String, Object> createAsg = new LinkedMultiValueMap<>();
        createAsg.add("title", "Graded HW");
        createAsg.add("instructions", "Submit your PDF");
        createAsg.add("deadline", Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS).toString());
        ResponseEntity<Map> created = multipartReq(HttpMethod.POST, "/classes/" + classAId + "/assignments", teacherToken, createAsg);
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        long asgId = ((Number) created.getBody().get("id")).longValue();
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + asgId + "/publish", teacherToken, null).getStatusCode());

        MultiValueMap<String, Object> uploadSub = new LinkedMultiValueMap<>();
        uploadSub.add("file", filePart("s1-hw.pdf", MINIMAL_PDF));
        ResponseEntity<Map> subResp = multipartReq(HttpMethod.POST, "/assignments/" + asgId + "/submission", s1Token, uploadSub);
        assertEquals(HttpStatus.CREATED, subResp.getStatusCode());
        long subId = ((Number) subResp.getBody().get("id")).longValue();
        String fileVersion = downloadFileVersion(subId, teacherToken);

        // Before deadline -> 400 GRADING_NOT_OPEN, rev stays 0, 0 grade notifications
        assertEquals(HttpStatus.BAD_REQUEST, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", 7, "feedback", "too early")).getStatusCode());
        assertEquals(0L, submissions.findById(subId).orElseThrow().getGradeRevision());
        assertEquals(1, listItems(s1Token).size()); // only ASSIGNMENT_PUBLISHED so far

        // Close deadline in DB for grading phase (keeping joined_at earlier than deadline)
        jdbc.update("UPDATE assignment SET deadline = clock_timestamp() - interval '60 seconds' WHERE id = ?", asgId);

        // 1. Grade null -> 0 (ASSIGNMENT_GRADED, rev 1)
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", 0, "feedback", "Zero initial")).getStatusCode());
        assertEquals(1L, submissions.findById(subId).orElseThrow().getGradeRevision());

        // 2. Re-save same score 0.00 (different scale) + feedback-only -> 0 new notifications, rev stays 1
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", new BigDecimal("0.00"), "feedback", "Updated comment only")).getStatusCode());
        assertEquals(1L, submissions.findById(subId).orElseThrow().getGradeRevision());
        assertEquals(2, listItems(s1Token).size()); // publish + graded(0)

        // 3. Grade 0 -> 8 (ASSIGNMENT_GRADE_UPDATED, rev 2)
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", 8, "feedback", "Good")).getStatusCode());
        assertEquals(2L, submissions.findById(subId).orElseThrow().getGradeRevision());

        // 4. Grade 8 -> 0 (separate ASSIGNMENT_GRADE_UPDATED, rev 3 — NOT deduplicated!)
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", 0, "feedback", "Reverted")).getStatusCode());
        assertEquals(3L, submissions.findById(subId).orElseThrow().getGradeRevision());

        // 5. Failed grading attempts: invalid score (400), stale fileVersion (409), forbidden (403)
        assertEquals(HttpStatus.BAD_REQUEST, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", 10.5, "feedback", "invalid")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", fileVersion, "score", new BigDecimal("7.125"), "feedback", "invalid")).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacherToken,
                Map.of("fileVersion", "0".repeat(64), "score", 9, "feedback", "stale")).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", otherTeacherToken,
                Map.of("fileVersion", fileVersion, "score", 9, "feedback", "wrong teacher")).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", s1Token,
                Map.of("fileVersion", fileVersion, "score", 9, "feedback", "student")).getStatusCode());

        // Verify exact 3 grade notifications (+ 1 ASSIGNMENT_PUBLISHED) for S1; S2 only has ASSIGNMENT_PUBLISHED
        assertEquals(3L, submissions.findById(subId).orElseThrow().getGradeRevision());
        List<Map<String, Object>> s1Items = listItems(s1Token);
        assertEquals(4, s1Items.size());

        assertEquals("ASSIGNMENT_GRADE_UPDATED", s1Items.get(0).get("type"));
        assertEquals(0, new BigDecimal(s1Items.get(0).get("scoreBefore").toString()).compareTo(new BigDecimal("8")));
        assertEquals(0, new BigDecimal(s1Items.get(0).get("scoreAfter").toString()).compareTo(BigDecimal.ZERO));

        assertEquals("ASSIGNMENT_GRADE_UPDATED", s1Items.get(1).get("type"));
        assertEquals(0, new BigDecimal(s1Items.get(1).get("scoreBefore").toString()).compareTo(BigDecimal.ZERO));
        assertEquals(0, new BigDecimal(s1Items.get(1).get("scoreAfter").toString()).compareTo(new BigDecimal("8")));

        assertEquals("ASSIGNMENT_GRADED", s1Items.get(2).get("type"));
        assertNull(s1Items.get(2).get("scoreBefore"));
        assertEquals(0, new BigDecimal(s1Items.get(2).get("scoreAfter").toString()).compareTo(BigDecimal.ZERO));

        assertEquals("ASSIGNMENT_PUBLISHED", s1Items.get(3).get("type"));

        // S2 only has ASSIGNMENT_PUBLISHED (0 grade events of S1); S3 has 0;
        // PB-05.01: Teacher receives exact 1 ASSIGNMENT_SUBMITTED from S1's first submit (0 from own publish/grading)
        List<Map<String, Object>> s2Items = listItems(s2Token);
        assertEquals(1, s2Items.size());
        assertEquals("ASSIGNMENT_PUBLISHED", s2Items.get(0).get("type"));
        assertEquals(0, listItems(s3Token).size());
        List<Map<String, Object>> teacherItems = listItems(teacherToken);
        assertEquals(1, teacherItems.size());
        assertEquals("ASSIGNMENT_SUBMITTED", teacherItems.get(0).get("type"));
    }

    @Test
    void tcNoti08CrossClassAndSubmissionOwnerIsolationAndNoTeacherEvents() {
        MultiValueMap<String, Object> docB = new LinkedMultiValueMap<>();
        docB.add("title", "Class B Secret Doc");
        docB.add("file", filePart("b.txt", "Class B content".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.CREATED, multipartReq(HttpMethod.POST, "/classes/" + classBId + "/documents", teacherToken, docB).getStatusCode());

        MultiValueMap<String, Object> asgA = new LinkedMultiValueMap<>();
        asgA.add("title", "Class A Open Assignment");
        asgA.add("instructions", "Upload PDF");
        asgA.add("deadline", Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS).toString());
        ResponseEntity<Map> createdA = multipartReq(HttpMethod.POST, "/classes/" + classAId + "/assignments", teacherToken, asgA);
        assertEquals(HttpStatus.CREATED, createdA.getStatusCode());
        long asgAId = ((Number) createdA.getBody().get("id")).longValue();
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + asgAId + "/publish", teacherToken, null).getStatusCode());

        // Student submit & replace -> MUST NOT notify Teacher or create notification
        MultiValueMap<String, Object> sub1 = new LinkedMultiValueMap<>();
        sub1.add("file", filePart("attempt1.pdf", MINIMAL_PDF));
        assertEquals(HttpStatus.CREATED, multipartReq(HttpMethod.POST, "/assignments/" + asgAId + "/submission", s1Token, sub1).getStatusCode());
        MultiValueMap<String, Object> sub2 = new LinkedMultiValueMap<>();
        sub2.add("file", filePart("attempt2.pdf", MINIMAL_PDF));
        assertEquals(HttpStatus.OK, multipartReq(HttpMethod.POST, "/assignments/" + asgAId + "/submission", s1Token, sub2).getStatusCode());

        List<Map<String, Object>> s1Items = listItems(s1Token);
        List<Map<String, Object>> s2Items = listItems(s2Token);
        List<Map<String, Object>> s3Items = listItems(s3Token);
        assertEquals(1, s1Items.size());
        assertEquals("Class A Open Assignment", s1Items.get(0).get("title"));
        assertEquals(1, s2Items.size());
        assertEquals("Class A Open Assignment", s2Items.get(0).get("title"));
        assertEquals(1, s3Items.size());
        assertEquals("Class B Secret Doc", s3Items.get(0).get("title"));
        // PB-05.01: Student first submit notifies Teacher once (ASSIGNMENT_SUBMITTED); file replace creates 0 additional events;
        // Teacher receives 0 self-notifications from Doc upload or Assignment publish.
        List<Map<String, Object>> teacherItems = listItems(teacherToken);
        assertEquals(1, teacherItems.size());
        assertEquals("ASSIGNMENT_SUBMITTED", teacherItems.get(0).get("type"));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, teacherId));
    }
}
