package com.learnclass.notification;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentRepository;
import com.learnclass.assignment.SubmissionRepository;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.document.Document;
import com.learnclass.document.DocumentRepository;
import com.learnclass.quiz.Quiz;
import com.learnclass.quiz.QuizRepository;
import com.learnclass.quiz.QuizStatus;
import com.learnclass.storage.FileStorageService;
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
import com.learnclass.user.UserRepository;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.postgresql.util.PSQLException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.dao.DataAccessException;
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
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.reset;

/**
 * STAB-10.04 (GATE-STAB-10-04): production PostgreSQL integration tests for
 * TC-STAB-NOTI-06, TC-STAB-NOTI-07, and TC-STAB-DATA-02 (cutoff pre-activation,
 * one-time activation with zero backfill, write-once trigger ERRCODE 23514,
 * post-cutoff regrade of pre-cutoff assignment, Draft-before-join / Publish-after-join,
 * EligibilityPolicy Quiz vs Assignment, and exact microsecond boundary joined_at == occurred_at vs >).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class NotificationCutoffAndMembershipIntegrationTest {

    private static final String SCHEMA = "stab10_04_cm_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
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
    @Autowired DocumentRepository documents;
    @Autowired QuizRepository quizzes;
    @Autowired AssignmentRepository assignments;
    @Autowired SubmissionRepository submissions;
    @Autowired FileStorageService storage;
    @Autowired NotificationProducer notificationProducer;
    @Autowired TransactionTemplate txTemplate;
    @Autowired JdbcTemplate jdbc;

    @SpyBean NotificationEventStore eventStore;

    private final List<Long> createdClassIds = new ArrayList<>();
    private final List<Long> createdUserIds = new ArrayList<>();

    @BeforeEach
    void initClient() {
        reset(eventStore);
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
    }

    @AfterEach
    void cleanup() {
        reset(eventStore);
        List<String> files = new ArrayList<>();
        for (Long cid : createdClassIds) {
            files.addAll(jdbc.queryForList("SELECT stored_file_path FROM document WHERE class_id = ?", String.class, cid));
            files.addAll(jdbc.queryForList(
                    "SELECT stored_file_path FROM submission WHERE assignment_id IN (SELECT id FROM assignment WHERE class_id = ?)",
                    String.class, cid));
        }
        if (!createdUserIds.isEmpty()) {
            String ph = String.join(",", createdUserIds.stream().map(id -> "?").toList());
            Object[] uids = createdUserIds.toArray();
            jdbc.update("DELETE FROM notification WHERE recipient_id IN (" + ph + ")", uids);
            jdbc.update("DELETE FROM notification_event WHERE actor_id IN (" + ph + ")", uids);
        }
        for (Long cid : createdClassIds) {
            jdbc.update("DELETE FROM submission WHERE assignment_id IN (SELECT id FROM assignment WHERE class_id = ?)", cid);
            jdbc.update("DELETE FROM question_option WHERE question_id IN (SELECT id FROM question WHERE quiz_id IN (SELECT id FROM quiz WHERE class_id = ?))", cid);
            jdbc.update("DELETE FROM question WHERE quiz_id IN (SELECT id FROM quiz WHERE class_id = ?)", cid);
            jdbc.update("DELETE FROM quiz WHERE class_id = ?", cid);
            jdbc.update("DELETE FROM assignment WHERE class_id = ?", cid);
            jdbc.update("DELETE FROM document WHERE class_id = ?", cid);
            jdbc.update("DELETE FROM class_member WHERE class_id = ?", cid);
            jdbc.update("DELETE FROM classes WHERE id = ?", cid);
        }
        for (Long uid : createdUserIds) {
            jdbc.update("DELETE FROM users WHERE id = ?", uid);
        }
        createdClassIds.clear();
        createdUserIds.clear();
        files.forEach(storage::delete);
    }

    private record Actor(Long id, String username, String token) {}

    private Actor register(String prefix, Role role) {
        String uname = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 7);
        auth.register(new RegisterRequest(uname, "CutoffPass123", "CutoffPass123", "User " + uname, role.name()));
        String token = auth.login(new LoginRequest(uname, "CutoffPass123")).accessToken();
        Long id = users.findByUsername(uname).orElseThrow().getId();
        createdUserIds.add(id);
        return new Actor(id, uname, token);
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

    private ByteArrayResource filePart(String filename, byte[] bytes) {
        return new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
    }

    private String downloadFileVersion(long submissionId, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<byte[]> dl = rest.exchange(
                "http://localhost:" + port + "/api/v1/submissions/" + submissionId + "/download",
                HttpMethod.GET, new HttpEntity<>(headers), byte[].class);
        assertEquals(HttpStatus.OK, dl.getStatusCode());
        return dl.getHeaders().getFirst("X-Submission-File-Version");
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> listItems(String token) {
        ResponseEntity<Map> resp = jsonReq(HttpMethod.GET, "/notifications?limit=100", token, null);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        return (List<Map<String, Object>>) resp.getBody().get("items");
    }

    private Instant dbInstant(String sql, Object... args) {
        OffsetDateTime odt = jdbc.queryForObject(sql, (rs, rowNum) -> rs.getObject(1, OffsetDateTime.class), args);
        return odt == null ? null : odt.toInstant().truncatedTo(ChronoUnit.MICROS);
    }

    private long createReadyDraftQuiz(Long classId, String teacherToken, String title, Instant deadline) {
        ResponseEntity<Map> draft = jsonReq(HttpMethod.POST, "/classes/" + classId + "/quizzes", teacherToken, Map.of(
                "title", title,
                "deadline", deadline.truncatedTo(ChronoUnit.MICROS).toString(),
                "timeLimit", 30,
                "shuffleQuestions", false,
                "shuffleOptions", false
        ));
        assertEquals(HttpStatus.CREATED, draft.getStatusCode());
        long quizId = ((Number) draft.getBody().get("id")).longValue();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(teacherToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<List> putQ = rest.exchange(
                "http://localhost:" + port + "/api/v1/quizzes/" + quizId + "/questions",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("questions", List.of(Map.of(
                        "content", "2 + 2 = ?",
                        "options", List.of(
                                Map.of("content", "4", "isCorrect", true),
                                Map.of("content", "3", "isCorrect", false),
                                Map.of("content", "5", "isCorrect", false),
                                Map.of("content", "6", "isCorrect", false)
                        )
                ))), headers),
                List.class
        );
        assertEquals(HttpStatus.OK, putQ.getStatusCode());
        return quizId;
    }

    private long createReadyDraftAssignment(Long classId, String teacherToken, String title, Instant deadline) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("title", title);
        body.add("instructions", "Complete work");
        body.add("deadline", deadline.truncatedTo(ChronoUnit.MICROS).toString());
        ResponseEntity<Map> draft = multipartReq(HttpMethod.POST, "/classes/" + classId + "/assignments", teacherToken, body);
        assertEquals(HttpStatus.CREATED, draft.getStatusCode());
        return ((Number) draft.getBody().get("id")).longValue();
    }

    private void assertSqlState23514(Runnable action) {
        DataAccessException ex = assertThrows(DataAccessException.class, action::run);
        Throwable cur = ex;
        String sqlState = null;
        while (cur != null) {
            if (cur instanceof PSQLException psqlEx) {
                sqlState = psqlEx.getSQLState();
                break;
            }
            cur = cur.getCause();
        }
        assertEquals("23514", sqlState, "Expected PostgreSQL ERRCODE 23514 from protect_notification_state trigger");
    }

    // ==================== 1. TC-STAB-NOTI-06 & TC-STAB-DATA-02: Pre-cutoff -> Activation -> Write-once -> Old Regrade ====================

    @Test
    @Order(1)
    void tcNoti06PreCutoffZeroEventsActivationNoBackfillWriteOnceTriggerAndOldAssignmentRegrade() {
        // Fresh isolated schema starts with activated_at = NULL
        assertNull(dbInstant("SELECT activated_at FROM notification_state WHERE id = 1"));

        Actor teacher = register("c4t", Role.TEACHER);
        Actor s1 = register("c4s1", Role.STUDENT);
        Actor s2 = register("c4s2", Role.STUDENT);
        Actor snew = register("c4sn", Role.STUDENT);

        ResponseEntity<Map> clsResp = jsonReq(HttpMethod.POST, "/classes", teacher.token(), Map.of("name", "Pre-Cutoff Class"));
        assertEquals(HttpStatus.CREATED, clsResp.getStatusCode());
        long classId = ((Number) clsResp.getBody().get("id")).longValue();
        String joinCode = (String) clsResp.getBody().get("joinCode");
        createdClassIds.add(classId);

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s1.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", s2.token(), Map.of("joinCode", joinCode)).getStatusCode());

        // 1. Pre-cutoff business operations: upload Document, Publish Quiz, Publish Assignment, submit & initial grade 5
        MultiValueMap<String, Object> docBody = new LinkedMultiValueMap<>();
        docBody.add("title", "Pre-Cutoff Syllabus");
        docBody.add("file", filePart("old-doc.txt", "pre-cutoff doc".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.CREATED, multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacher.token(), docBody).getStatusCode());

        Instant futureDl = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        long oldQuizId = createReadyDraftQuiz(classId, teacher.token(), "Pre-Cutoff Quiz", futureDl);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/quizzes/" + oldQuizId + "/publish", teacher.token(), null).getStatusCode());
        assertNotNull(dbInstant("SELECT published_at FROM quiz WHERE id = ?", oldQuizId), "published_at must still be written pre-cutoff");

        long oldAsgId = createReadyDraftAssignment(classId, teacher.token(), "Pre-Cutoff Assignment", futureDl);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + oldAsgId + "/publish", teacher.token(), null).getStatusCode());
        assertNotNull(dbInstant("SELECT published_at FROM assignment WHERE id = ?", oldAsgId));

        MultiValueMap<String, Object> subBody = new LinkedMultiValueMap<>();
        subBody.add("file", filePart("old-sub.pdf", MINIMAL_PDF));
        ResponseEntity<Map> subResp = multipartReq(HttpMethod.POST, "/assignments/" + oldAsgId + "/submission", s1.token(), subBody);
        assertEquals(HttpStatus.CREATED, subResp.getStatusCode());
        long subId = ((Number) subResp.getBody().get("id")).longValue();
        String fileVersion = downloadFileVersion(subId, teacher.token());

        jdbc.update("UPDATE assignment SET deadline = clock_timestamp() - interval '60 seconds' WHERE id = ?", oldAsgId);
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacher.token(),
                Map.of("fileVersion", fileVersion, "score", 5, "feedback", "Pre-cutoff grade")).getStatusCode());
        assertEquals(1L, submissions.findById(subId).orElseThrow().getGradeRevision());

        // Zero notification events/rows while activated_at IS NULL
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification_event", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification", Integer.class));
        assertEquals(0, listItems(s1.token()).size());
        assertEquals(0, listItems(s2.token()).size());
        assertEquals(0, listItems(teacher.token()).size());

        // 2. Activate cutoff once via PostgreSQL clock_timestamp() -> 0 backfill on API read & new student join
        assertEquals(1, jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL"));
        Instant activatedAt = dbInstant("SELECT activated_at FROM notification_state WHERE id = 1");
        assertNotNull(activatedAt);

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", snew.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(0, listItems(s1.token()).size());
        assertEquals(0, listItems(s2.token()).size());
        assertEquals(0, listItems(snew.token()).size());
        // PB-05.01: post-cutoff join of snew emits exact 1 CLASS_MEMBER_JOINED to Teacher (0 pre-cutoff backfill)
        List<Map<String, Object>> teacherPostJoin = listItems(teacher.token());
        assertEquals(1, teacherPostJoin.size());
        assertEquals("CLASS_MEMBER_JOINED", teacherPostJoin.get(0).get("type"));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM notification_event", Integer.class));

        // 3. Write-once database trigger blocks reset/change/delete with ERRCODE 23514
        assertSqlState23514(() -> jdbc.update("UPDATE notification_state SET activated_at = NULL WHERE id = 1"));
        assertSqlState23514(() -> jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() + interval '5 seconds' WHERE id = 1"));
        assertSqlState23514(() -> jdbc.update("DELETE FROM notification_state WHERE id = 1"));
        assertEquals(activatedAt, dbInstant("SELECT activated_at FROM notification_state WHERE id = 1"));

        // 4. Post-cutoff regrade (5 -> 9) on pre-cutoff Assignment STILL emits ASSIGNMENT_GRADE_UPDATED for S1 only
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.PUT, "/submissions/" + subId + "/grade", teacher.token(),
                Map.of("fileVersion", fileVersion, "score", 9, "feedback", "Post-cutoff regrade")).getStatusCode());
        assertEquals(2L, submissions.findById(subId).orElseThrow().getGradeRevision());

        List<Map<String, Object>> s1Items = listItems(s1.token());
        assertEquals(1, s1Items.size());
        assertEquals("ASSIGNMENT_GRADE_UPDATED", s1Items.get(0).get("type"));
        assertEquals("AVAILABLE", s1Items.get(0).get("targetState"));
        assertEquals(0, new BigDecimal(s1Items.get(0).get("scoreBefore").toString()).compareTo(new BigDecimal("5")));
        assertEquals(0, new BigDecimal(s1Items.get(0).get("scoreAfter").toString()).compareTo(new BigDecimal("9")));
        assertEquals(0, listItems(s2.token()).size());
        assertEquals(0, listItems(snew.token()).size());
        // Teacher still has only the 1 CLASS_MEMBER_JOINED event from snew (0 from own regrade)
        assertEquals(1, listItems(teacher.token()).size());

        long notiId = ((Number) s1Items.get(0).get("id")).longValue();
        ResponseEntity<Map> targetResp = jsonReq(HttpMethod.GET, "/notifications/" + notiId + "/target", s1.token(), null);
        assertEquals(HttpStatus.OK, targetResp.getStatusCode());
        assertEquals("ASSIGNMENT", targetResp.getBody().get("kind"));
        assertEquals(classId, ((Number) targetResp.getBody().get("classId")).longValue());
        assertEquals(oldAsgId, ((Number) targetResp.getBody().get("resourceId")).longValue());
    }

    // ==================== 2. TC-STAB-NOTI-07: Draft-before-join / Publish-after-join + Eligibility + Exact Boundary ====================

    @Test
    @Order(2)
    void tcNoti07DraftBeforeJoinPublishAfterJoinEligibilityAndExactTimestampBoundary() {
        jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL");

        Actor teacher = register("m4t", Role.TEACHER);
        Actor sEarly = register("m4se", Role.STUDENT);
        Actor sNew = register("m4sn", Role.STUDENT);

        ResponseEntity<Map> clsResp = jsonReq(HttpMethod.POST, "/classes", teacher.token(), Map.of("name", "Membership Boundary Class"));
        assertEquals(HttpStatus.CREATED, clsResp.getStatusCode());
        long classId = ((Number) clsResp.getBody().get("id")).longValue();
        String joinCode = (String) clsResp.getBody().get("joinCode");
        createdClassIds.add(classId);

        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", sEarly.token(), Map.of("joinCode", joinCode)).getStatusCode());

        // Upload a pre-join Document AND create Draft Quiz & Draft Assignment BEFORE sNew joins
        MultiValueMap<String, Object> preDoc = new LinkedMultiValueMap<>();
        preDoc.add("title", "Pre-Join Document");
        preDoc.add("file", filePart("pre.txt", "before sNew".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HttpStatus.CREATED, multipartReq(HttpMethod.POST, "/classes/" + classId + "/documents", teacher.token(), preDoc).getStatusCode());

        Instant futureDl = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        long draftQuizId = createReadyDraftQuiz(classId, teacher.token(), "Draft Before Join Quiz", futureDl);
        long draftAsgId = createReadyDraftAssignment(classId, teacher.token(), "Draft Before Join Asg", futureDl);

        // sNew joins AFTER preDoc and AFTER drafts were created, BEFORE both are published
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/classes/join", sNew.token(), Map.of("joinCode", joinCode)).getStatusCode());
        assertEquals(0, listItems(sNew.token()).size(), "sNew must not receive pre-join Document");

        // Publish both Drafts -> sNew MUST receive both QUIZ_PUBLISHED and ASSIGNMENT_PUBLISHED
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/quizzes/" + draftQuizId + "/publish", teacher.token(), null).getStatusCode());
        assertEquals(HttpStatus.OK, jsonReq(HttpMethod.POST, "/assignments/" + draftAsgId + "/publish", teacher.token(), null).getStatusCode());

        List<Map<String, Object>> sNewItems = listItems(sNew.token());
        assertEquals(2, sNewItems.size());
        assertEquals(List.of("ASSIGNMENT_PUBLISHED", "QUIZ_PUBLISHED"),
                sNewItems.stream().map(i -> (String) i.get("type")).toList());
        assertEquals(3, listItems(sEarly.token()).size(), "sEarly receives preDoc + Quiz + Assignment");

        // Controlled exact microsecond boundary: joined_at == occurred_at (INCLUDED) vs joined_at == occurred_at + 1us (EXCLUDED)
        // plus Quiz EligibilityPolicy (joined_at > quiz.deadline -> excluded) vs Assignment (included)
        Actor sBoundaryEq = register("m4eq", Role.STUDENT);
        Actor sBoundaryAfter = register("m4gt", Role.STUDENT);
        Instant cutoff = dbInstant("SELECT activated_at FROM notification_state WHERE id = 1");
        Instant tExact = cutoff.plusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        Instant tAfter1Us = tExact.plus(1, ChronoUnit.MICROS);

        members.saveAndFlush(new ClassMember(classId, sBoundaryEq.id(), tExact));
        members.saveAndFlush(new ClassMember(classId, sBoundaryAfter.id(), tAfter1Us));

        Document boundaryDoc = documents.saveAndFlush(new Document(
                classId, "Exact Boundary Doc", null, "b.txt", "boundary-uuid.txt", "text/plain", 10L));
        doReturn(new NotificationEventStore.LinearizationState(cutoff, tExact))
                .when(eventStore).lockStateAndFetchClock();

        txTemplate.executeWithoutResult(st -> notificationProducer.onDocumentUploaded(boundaryDoc, teacher.id()));

        List<Map<String, Object>> eqItems = listItems(sBoundaryEq.token());
        List<Map<String, Object>> gtItems = listItems(sBoundaryAfter.token());
        assertEquals(1, eqItems.size(), "joined_at == occurred_at must be INCLUDED");
        assertEquals("Exact Boundary Doc", eqItems.get(0).get("title"));
        assertEquals(0, gtItems.size(), "joined_at == occurred_at + 1us must be EXCLUDED");

        // Quiz EligibilityPolicy vs Assignment non-exclusion at exact timestamp tExact when deadline < tExact
        Instant earlierDeadline = tExact.minusSeconds(10);
        Quiz closedQuiz = new Quiz(classId, "Closed Deadline Quiz", null, earlierDeadline, 20, false, false);
        closedQuiz.setStatus(QuizStatus.PUBLISHED);
        Quiz savedClosedQuiz = quizzes.saveAndFlush(closedQuiz);

        Assignment closedAsg = new Assignment(classId, "Closed Deadline Asg", "Work", earlierDeadline, null, null, null);
        jdbc.update("INSERT INTO assignment(class_id, title, instructions, status, deadline, created_at, published_at) VALUES (?, ?, ?, 'PUBLISHED', ?, clock_timestamp(), ?)",
                classId, closedAsg.getTitle(), closedAsg.getInstructions(),
                java.sql.Timestamp.from(earlierDeadline), java.sql.Timestamp.from(tExact));
        Long savedClosedAsgId = jdbc.queryForObject(
                "SELECT id FROM assignment WHERE class_id = ? AND title = 'Closed Deadline Asg' ORDER BY id DESC LIMIT 1",
                Long.class, classId);
        Assignment loadedClosedAsg = assignments.findById(savedClosedAsgId).orElseThrow();

        txTemplate.executeWithoutResult(st -> {
            notificationProducer.onQuizPublished(savedClosedQuiz, teacher.id());
            notificationProducer.onAssignmentPublished(loadedClosedAsg, teacher.id());
        });

        // sBoundaryEq has joined_at = tExact > earlierDeadline: EXCLUDED from QUIZ_PUBLISHED, INCLUDED in ASSIGNMENT_PUBLISHED
        List<String> eqTypes = listItems(sBoundaryEq.token()).stream().map(i -> (String) i.get("type")).toList();
        assertFalse(eqTypes.contains("QUIZ_PUBLISHED"), "Ineligible student (joined_at > quiz.deadline) must be excluded from QUIZ_PUBLISHED");
        assertTrue(eqTypes.contains("ASSIGNMENT_PUBLISHED"), "Student must still receive ASSIGNMENT_PUBLISHED regardless of Quiz EligibilityPolicy");
        assertEquals(0, listItems(sBoundaryAfter.token()).size(), "Student with joined_at > occurred_at must receive 0");
    }
}
