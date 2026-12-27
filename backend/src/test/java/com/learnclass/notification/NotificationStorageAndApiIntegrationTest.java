package com.learnclass.notification;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentRepository;
import com.learnclass.assignment.Submission;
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
import com.learnclass.user.AuthService;
import com.learnclass.user.Role;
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
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

/**
 * STAB-10.01 (GATE-STAB-10-01): JPA mapping on 14-table schema, list keyset pagination,
 * live target permission projection, session-scoped authorization, and idempotent DB mark-read.
 *
 * <p>Uses controlled DB fixtures directly on the isolated test database; does NOT exercise
 * STAB-10.02 business producers.</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NotificationStorageAndApiIntegrationTest {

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
    @Autowired NotificationStateRepository stateRepository;
    @Autowired NotificationEventRepository eventRepository;
    @Autowired NotificationRepository notificationRepository;
    @Autowired JdbcTemplate jdbc;

    private Long teacherId, s1Id, s2Id, classId, docId, eligibleQuizId, lateQuizId, assignmentId, s1SubId, s2SubId;
    private String teacherToken, s1Token, s2Token;
    private final List<UUID> createdEventIds = new ArrayList<>();

    @BeforeEach
    void setup() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        String nonce = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        teacherToken = register("nt" + nonce, Role.TEACHER);
        s1Token = register("ns1" + nonce, Role.STUDENT);
        s2Token = register("ns2" + nonce, Role.STUDENT);
        teacherId = users.findByUsername("nt" + nonce).orElseThrow().getId();
        s1Id = users.findByUsername("ns1" + nonce).orElseThrow().getId();
        s2Id = users.findByUsername("ns2" + nonce).orElseThrow().getId();

        Clazz clazz = classes.saveAndFlush(new Clazz("Notification Test Class", "Desc",
                nonce.substring(0, 6).toUpperCase(), teacherId));
        classId = clazz.getId();

        Instant joinedAt = Instant.now().minusSeconds(1800).truncatedTo(ChronoUnit.MICROS);
        members.saveAndFlush(new ClassMember(classId, s1Id, joinedAt));
        members.saveAndFlush(new ClassMember(classId, s2Id, joinedAt));

        Document doc = documents.saveAndFlush(new Document(
                classId, "Lecture 1", "Desc", "lec1.txt", "test-" + nonce + ".txt", "text/plain", 128L));
        docId = doc.getId();

        Quiz eligibleQuiz = new Quiz(classId, "Eligible Quiz", null,
                Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS), 30, false, false);
        eligibleQuiz.setStatus(QuizStatus.PUBLISHED);
        eligibleQuizId = quizzes.saveAndFlush(eligibleQuiz).getId();

        // Closed before S1 joined -> fails EligibilityPolicy (CL-06)
        Quiz lateQuiz = new Quiz(classId, "Closed Before Join Quiz", null,
                joinedAt.minusSeconds(600), 30, false, false);
        lateQuiz.setStatus(QuizStatus.PUBLISHED);
        lateQuizId = quizzes.saveAndFlush(lateQuiz).getId();

        Assignment assignment = assignments.saveAndFlush(new Assignment(
                classId, "HW 1", "Solve all",
                Instant.now().plusSeconds(7200).truncatedTo(ChronoUnit.MICROS),
                null, null, null));
        assignmentId = assignment.getId();
        jdbc.update("UPDATE assignment SET status='PUBLISHED', published_at=clock_timestamp() WHERE id=?", assignmentId);

        s1SubId = jdbc.queryForObject("""
                INSERT INTO submission(assignment_id, student_id, original_file_name, stored_file_path, content_type, file_size, submitted_at, score, feedback, graded_at, grade_revision)
                VALUES (?, ?, 's1.pdf', ?, 'application/pdf', 256, clock_timestamp(), 8.00, 'ok', clock_timestamp(), 2)
                RETURNING id
                """, Long.class, assignmentId, s1Id, "sub-s1-" + nonce + ".pdf");
        s2SubId = jdbc.queryForObject("""
                INSERT INTO submission(assignment_id, student_id, original_file_name, stored_file_path, content_type, file_size, submitted_at, score, feedback, graded_at, grade_revision)
                VALUES (?, ?, 's2.pdf', ?, 'application/pdf', 256, clock_timestamp(), 5.00, 'ok', clock_timestamp(), 1)
                RETURNING id
                """, Long.class, assignmentId, s2Id, "sub-s2-" + nonce + ".pdf");
    }

    @AfterEach
    void cleanup() {
        for (UUID eid : createdEventIds) {
            jdbc.update("DELETE FROM notification WHERE event_id = ?", eid);
            jdbc.update("DELETE FROM notification_event WHERE id = ?", eid);
        }
        createdEventIds.clear();
        if (assignmentId != null) {
            jdbc.update("DELETE FROM submission WHERE assignment_id = ?", assignmentId);
            jdbc.update("DELETE FROM assignment WHERE id = ?", assignmentId);
        }
        if (classId != null) {
            jdbc.update("DELETE FROM quiz WHERE class_id = ?", classId);
            jdbc.update("DELETE FROM document WHERE class_id = ?", classId);
            jdbc.update("DELETE FROM class_member WHERE class_id = ?", classId);
            jdbc.update("DELETE FROM classes WHERE id = ?", classId);
        }
        if (teacherId != null) {
            jdbc.update("DELETE FROM users WHERE id IN (?, ?, ?)", teacherId, s1Id, s2Id);
        }
    }

    private String register(String username, Role role) {
        auth.register(new RegisterRequest(username, "NotiPass123", "NotiPass123", "User " + username, role.name()));
        return auth.login(new LoginRequest(username, "NotiPass123")).accessToken();
    }

    private NotificationEvent insertEvent(
            NotificationSourceType sourceType, Long sourceId, NotificationEventFamily family, long version,
            NotificationType type, Long eventClassId, NotificationTargetType targetType, Long targetId,
            String title, Instant occurredAt, BigDecimal scoreBefore, BigDecimal scoreAfter) {
        UUID id = UUID.randomUUID();
        NotificationEvent event = eventRepository.saveAndFlush(new NotificationEvent(
                id, sourceType, sourceId, family, version, type, eventClassId, teacherId,
                targetType, targetId, title, occurredAt.truncatedTo(ChronoUnit.MICROS), scoreBefore, scoreAfter));
        createdEventIds.add(id);
        return event;
    }

    private Notification insertNotification(NotificationEvent event, Long recipientId) {
        return notificationRepository.saveAndFlush(new Notification(event, recipientId, Instant.now().truncatedTo(ChronoUnit.MICROS)));
    }

    @SuppressWarnings("rawtypes")
    private ResponseEntity<Map> exchange(HttpMethod method, String path, String token, Object body) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) {
            headers.setBearerAuth(token);
        }
        if (body != null) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, method, new HttpEntity<>(body, headers), Map.class);
    }

    @Test
    void ormEntitiesMatch14TableSchemaAndSubmissionGradeRevision() {
        NotificationState state = stateRepository.findById(NotificationState.SINGLETON_ID).orElseThrow();
        assertEquals(Short.valueOf((short) 1), state.getId());

        Submission s1Sub = submissions.findById(s1SubId).orElseThrow();
        assertEquals(2L, s1Sub.getGradeRevision());

        NotificationEvent ev = insertEvent(
                NotificationSourceType.DOCUMENT, docId, NotificationEventFamily.CREATED, 1L,
                NotificationType.DOCUMENT_UPLOADED, classId, NotificationTargetType.DOCUMENT, docId,
                "Lecture 1", Instant.now().minusSeconds(10), null, null);
        Notification n = insertNotification(ev, s1Id);
        assertNotNull(n.getId());
        assertNull(n.getReadAt());
        assertEquals(ev.getId(), eventRepository.findBySourceTypeAndSourceIdAndEventFamilyAndSourceVersion(
                NotificationSourceType.DOCUMENT, docId, NotificationEventFamily.CREATED, 1L).orElseThrow().getId());
    }

    @Test
    void unauthenticatedAndRevokedTokensReturn401() {
        NotificationEvent ev = insertEvent(
                NotificationSourceType.DOCUMENT, docId, NotificationEventFamily.CREATED, 1L,
                NotificationType.DOCUMENT_UPLOADED, classId, NotificationTargetType.DOCUMENT, docId,
                "Lecture 1", Instant.now().minusSeconds(10), null, null);
        Notification n = insertNotification(ev, s1Id);

        assertEquals(HttpStatus.UNAUTHORIZED, exchange(HttpMethod.GET, "/notifications", null, null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, exchange(HttpMethod.PATCH, "/notifications/" + n.getId() + "/read", null, null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, exchange(HttpMethod.GET, "/notifications", "not-a-jwt", null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, exchange(HttpMethod.PATCH, "/notifications/" + n.getId() + "/read", "not-a-jwt", null).getStatusCode());

        // Logout invalidates token_version -> subsequent requests must get 401
        ResponseEntity<Map> logoutResp = exchange(HttpMethod.POST, "/auth/logout", s2Token, null);
        assertEquals(HttpStatus.OK, logoutResp.getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, exchange(HttpMethod.GET, "/notifications", s2Token, null).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, exchange(HttpMethod.PATCH, "/notifications/" + n.getId() + "/read", s2Token, null).getStatusCode());
    }

    @Test
    void teacherGetsEmptyList200AndForbidden403OnMarkRead() {
        NotificationEvent ev = insertEvent(
                NotificationSourceType.DOCUMENT, docId, NotificationEventFamily.CREATED, 1L,
                NotificationType.DOCUMENT_UPLOADED, classId, NotificationTargetType.DOCUMENT, docId,
                "Lecture 1", Instant.now().minusSeconds(10), null, null);
        Notification s1Noti = insertNotification(ev, s1Id);

        ResponseEntity<Map> listResp = exchange(HttpMethod.GET, "/notifications?limit=20", teacherToken, null);
        assertEquals(HttpStatus.OK, listResp.getStatusCode());
        assertNotNull(listResp.getBody());
        assertEquals(List.of(), listResp.getBody().get("items"));
        assertEquals(0, ((Number) listResp.getBody().get("unreadCount")).intValue());
        assertNull(listResp.getBody().get("nextCursor"));
        assertNotNull(listResp.getBody().get("serverTime"));

        // Even with S1's real cursor, Teacher still gets empty list
        String s1Cursor = NotificationCursor.encode(ev.getOccurredAt(), s1Noti.getId());
        ResponseEntity<Map> cursorResp = exchange(HttpMethod.GET, "/notifications?cursor=" + s1Cursor, teacherToken, null);
        assertEquals(HttpStatus.OK, cursorResp.getStatusCode());
        assertEquals(List.of(), cursorResp.getBody().get("items"));

        // Teacher cannot mark-read another user's notification (403); non-existent ID returns 404 (PB-05.02)
        assertEquals(HttpStatus.FORBIDDEN,
                exchange(HttpMethod.PATCH, "/notifications/" + s1Noti.getId() + "/read", teacherToken, Map.of("recipientId", s1Id)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                exchange(HttpMethod.PATCH, "/notifications/99999999/read", teacherToken, null).getStatusCode());
        assertNull(notificationRepository.findById(s1Noti.getId()).orElseThrow().getReadAt());
    }

    @Test
    void validationRejectsInvalidLimitAndCursorWith400() {
        for (String path : List.of(
                "/notifications?limit=0",
                "/notifications?limit=-1",
                "/notifications?limit=101",
                "/notifications?limit=abc",
                "/notifications?cursor=not-valid-base64!!!",
                "/notifications?cursor=%20%20",
                "/notifications?cursor=e30"
        )) {
            ResponseEntity<Map> resp = exchange(HttpMethod.GET, path, s1Token, null);
            assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode(), "Expected 400 for " + path);
            assertEquals("VALIDATION_ERROR", resp.getBody().get("errorCode"), "Expected VALIDATION_ERROR for " + path);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void keysetPaginationTieBreaksAndProjectsAvailableAndUnavailableTargets() {
        Instant t1 = Instant.parse("2026-12-19T08:10:00.111111Z");
        Instant t2 = Instant.parse("2026-12-19T08:20:00.222222Z");
        Instant t3 = Instant.parse("2026-12-19T08:30:00.333333Z");

        NotificationEvent docEv = insertEvent(
                NotificationSourceType.DOCUMENT, docId, NotificationEventFamily.CREATED, 1L,
                NotificationType.DOCUMENT_UPLOADED, classId, NotificationTargetType.DOCUMENT, docId,
                "Lecture 1", t1, null, null);
        NotificationEvent grade0Ev = insertEvent(
                NotificationSourceType.SUBMISSION, s1SubId, NotificationEventFamily.GRADE_CHANGED, 1L,
                NotificationType.ASSIGNMENT_GRADED, classId, NotificationTargetType.ASSIGNMENT, assignmentId,
                "HW 1", t2, null, new BigDecimal("0.00"));
        // Same timestamp t2 -> higher notification.id must appear BEFORE grade0Ev!
        NotificationEvent lateQuizEv = insertEvent(
                NotificationSourceType.QUIZ, lateQuizId, NotificationEventFamily.PUBLISHED, 1L,
                NotificationType.QUIZ_PUBLISHED, classId, NotificationTargetType.QUIZ, lateQuizId,
                "Closed Before Join Quiz", t2, null, null);
        NotificationEvent otherStudentGradeEv = insertEvent(
                NotificationSourceType.SUBMISSION, s2SubId, NotificationEventFamily.GRADE_CHANGED, 1L,
                NotificationType.ASSIGNMENT_GRADED, classId, NotificationTargetType.ASSIGNMENT, assignmentId,
                "Other Student Private Grade", t2.plusSeconds(1), null, new BigDecimal("5.00"));
        NotificationEvent grade8Ev = insertEvent(
                NotificationSourceType.SUBMISSION, s1SubId, NotificationEventFamily.GRADE_CHANGED, 2L,
                NotificationType.ASSIGNMENT_GRADE_UPDATED, classId, NotificationTargetType.ASSIGNMENT, assignmentId,
                "HW 1", t3, new BigDecimal("0.00"), new BigDecimal("8.00"));

        Notification nDoc = insertNotification(docEv, s1Id);
        Notification nGrade0 = insertNotification(grade0Ev, s1Id);
        Notification nLateQuiz = insertNotification(lateQuizEv, s1Id);
        Notification nOtherGrade = insertNotification(otherStudentGradeEv, s1Id);
        Notification nGrade8 = insertNotification(grade8Ev, s1Id);

        // Walk all 5 items with limit=2 via keyset cursor
        List<Map<String, Object>> allItems = new ArrayList<>();
        String cursor = null;
        int pageCount = 0;
        do {
            String path = "/notifications?limit=2" + (cursor == null ? "" : "&cursor=" + cursor);
            ResponseEntity<Map> resp = exchange(HttpMethod.GET, path, s1Token, null);
            assertEquals(HttpStatus.OK, resp.getStatusCode());
            assertEquals(5, ((Number) resp.getBody().get("unreadCount")).intValue());
            assertNotNull(resp.getBody().get("serverTime"));
            List<Map<String, Object>> pageItems = (List<Map<String, Object>>) resp.getBody().get("items");
            allItems.addAll(pageItems);
            cursor = (String) resp.getBody().get("nextCursor");
            pageCount++;
        } while (cursor != null);

        assertEquals(3, pageCount);
        assertEquals(5, allItems.size());

        // Exact order: nGrade8 (t3), nOtherGrade (t2+1s), nLateQuiz (t2, id > nGrade0), nGrade0 (t2), nDoc (t1)
        List<Long> actualIds = allItems.stream().map(i -> ((Number) i.get("id")).longValue()).toList();
        assertEquals(List.of(nGrade8.getId(), nOtherGrade.getId(), nLateQuiz.getId(), nGrade0.getId(), nDoc.getId()), actualIds);
        assertEquals(5, new HashSet<>(actualIds).size());

        // Item 0: ASSIGNMENT_GRADE_UPDATED 0.00 -> 8.00 AVAILABLE
        Map<String, Object> itemGrade8 = allItems.get(0);
        assertEquals("AVAILABLE", itemGrade8.get("targetState"));
        assertEquals("HW 1", itemGrade8.get("title"));
        assertEquals("Notification Test Class", itemGrade8.get("className"));
        assertEquals(0, new BigDecimal(itemGrade8.get("scoreBefore").toString()).compareTo(BigDecimal.ZERO));
        assertEquals(0, new BigDecimal(itemGrade8.get("scoreAfter").toString()).compareTo(new BigDecimal("8")));
        Map<String, Object> target0 = (Map<String, Object>) itemGrade8.get("target");
        assertEquals("ASSIGNMENT", target0.get("kind"));
        assertEquals(classId.longValue(), ((Number) target0.get("classId")).longValue());
        assertEquals(assignmentId.longValue(), ((Number) target0.get("resourceId")).longValue());

        // Item 1: Grade event pointing to S2's submission -> UNAVAILABLE, redacted
        Map<String, Object> itemOtherGrade = allItems.get(1);
        assertEquals("UNAVAILABLE", itemOtherGrade.get("targetState"));
        assertEquals("Content unavailable", itemOtherGrade.get("title"));
        assertNull(itemOtherGrade.get("className"));
        assertNull(itemOtherGrade.get("target"));
        assertNull(itemOtherGrade.get("scoreBefore"));
        assertNull(itemOtherGrade.get("scoreAfter"));

        // Item 2: Ineligible late-join quiz -> UNAVAILABLE, redacted
        Map<String, Object> itemLateQuiz = allItems.get(2);
        assertEquals("UNAVAILABLE", itemLateQuiz.get("targetState"));
        assertEquals("Content unavailable", itemLateQuiz.get("title"));
        assertNull(itemLateQuiz.get("className"));
        assertNull(itemLateQuiz.get("target"));

        // Item 3: ASSIGNMENT_GRADED null -> 0.00 AVAILABLE (0 preserved, not null)
        Map<String, Object> itemGrade0 = allItems.get(3);
        assertEquals("AVAILABLE", itemGrade0.get("targetState"));
        assertNull(itemGrade0.get("scoreBefore"));
        assertNotNull(itemGrade0.get("scoreAfter"));
        assertEquals(0, new BigDecimal(itemGrade0.get("scoreAfter").toString()).compareTo(BigDecimal.ZERO));

        // Item 4: DOCUMENT_UPLOADED AVAILABLE
        Map<String, Object> itemDoc = allItems.get(4);
        assertEquals("AVAILABLE", itemDoc.get("targetState"));
        assertEquals("Lecture 1", itemDoc.get("title"));
        assertNull(itemDoc.get("scoreBefore"));
        assertNull(itemDoc.get("scoreAfter"));
        Map<String, Object> target4 = (Map<String, Object>) itemDoc.get("target");
        assertEquals("DOCUMENT", target4.get("kind"));
        assertEquals(docId.longValue(), ((Number) target4.get("resourceId")).longValue());

        // Generic UNAVAILABLE row can still be marked read by its own recipient
        ResponseEntity<Map> readUnavail = exchange(HttpMethod.PATCH, "/notifications/" + nLateQuiz.getId() + "/read", s1Token, null);
        assertEquals(HttpStatus.OK, readUnavail.getStatusCode());
        assertEquals(Boolean.TRUE, readUnavail.getBody().get("read"));
        assertNotNull(readUnavail.getBody().get("readAt"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void crossAccountIsolationMarkReadIdempotencyAndConcurrency() throws Exception {
        Instant t1 = Instant.parse("2026-12-19T08:10:00.111111Z");
        Instant t2 = Instant.parse("2026-12-19T08:20:00.222222Z");
        Instant t3 = Instant.parse("2026-12-19T08:30:00.333333Z");

        NotificationEvent ev1 = insertEvent(
                NotificationSourceType.DOCUMENT, docId, NotificationEventFamily.CREATED, 1L,
                NotificationType.DOCUMENT_UPLOADED, classId, NotificationTargetType.DOCUMENT, docId,
                "Lecture 1", t1, null, null);
        NotificationEvent ev2 = insertEvent(
                NotificationSourceType.QUIZ, eligibleQuizId, NotificationEventFamily.PUBLISHED, 1L,
                NotificationType.QUIZ_PUBLISHED, classId, NotificationTargetType.QUIZ, eligibleQuizId,
                "Eligible Quiz", t2, null, null);
        NotificationEvent ev3 = insertEvent(
                NotificationSourceType.ASSIGNMENT, assignmentId, NotificationEventFamily.PUBLISHED, 1L,
                NotificationType.ASSIGNMENT_PUBLISHED, classId, NotificationTargetType.ASSIGNMENT, assignmentId,
                "HW 1", t3, null, null);

        Notification s1N1 = insertNotification(ev1, s1Id);
        Notification s1N2 = insertNotification(ev2, s1Id);
        Notification s1N3 = insertNotification(ev3, s1Id);
        Notification s2N1 = insertNotification(ev1, s2Id);

        // S1 fetches page 1 with limit=1 to obtain a real opaque cursor
        ResponseEntity<Map> s1Page1 = exchange(HttpMethod.GET, "/notifications?limit=1", s1Token, null);
        assertEquals(HttpStatus.OK, s1Page1.getStatusCode());
        String s1Cursor = (String) s1Page1.getBody().get("nextCursor");
        assertNotNull(s1Cursor);

        // S2 passes S1's real cursor AND forged recipientId query param -> sees ONLY S2's own items, zero S1 items
        ResponseEntity<Map> s2ListWithS1Cursor = exchange(
                HttpMethod.GET, "/notifications?limit=20&recipientId=" + s1Id + "&cursor=" + s1Cursor, s2Token, null);
        assertEquals(HttpStatus.OK, s2ListWithS1Cursor.getStatusCode());
        assertEquals(1, ((Number) s2ListWithS1Cursor.getBody().get("unreadCount")).intValue());
        List<Map<String, Object>> s2Items = (List<Map<String, Object>>) s2ListWithS1Cursor.getBody().get("items");
        assertEquals(1, s2Items.size());
        assertEquals(s2N1.getId().longValue(), ((Number) s2Items.get(0).get("id")).longValue());

        // S2 cannot mark-read S1's notification (with or without forged recipientId/readAt body)
        assertEquals(HttpStatus.FORBIDDEN,
                exchange(HttpMethod.PATCH, "/notifications/" + s1N3.getId() + "/read", s2Token, null).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                exchange(HttpMethod.PATCH, "/notifications/" + s1N3.getId() + "/read", s2Token,
                        Map.of("recipientId", s1Id, "readAt", "2020-01-01T00:00:00Z")).getStatusCode());
        assertNull(notificationRepository.findById(s1N3.getId()).orElseThrow().getReadAt());

        // S1 gets 404 for unknown notification id
        assertEquals(HttpStatus.NOT_FOUND,
                exchange(HttpMethod.PATCH, "/notifications/99999999/read", s1Token, null).getStatusCode());

        // S1 marks s1N3 read with forged body (recipientId=s2Id, readAt=2020) -> body ignored, DB clock_timestamp used
        Instant beforeMark = Instant.now().minusSeconds(5);
        ResponseEntity<Map> firstRead = exchange(
                HttpMethod.PATCH, "/notifications/" + s1N3.getId() + "/read", s1Token,
                Map.of("recipientId", s2Id, "readAt", "2020-01-01T00:00:00Z"));
        assertEquals(HttpStatus.OK, firstRead.getStatusCode());
        assertEquals(s1N3.getId().longValue(), ((Number) firstRead.getBody().get("id")).longValue());
        assertEquals(Boolean.TRUE, firstRead.getBody().get("read"));
        Instant firstReadAt = Instant.parse((String) firstRead.getBody().get("readAt"));
        assertTrue(firstReadAt.isAfter(beforeMark), "readAt must come from DB server clock, not forged body");

        // Repeat PATCH after brief pause -> must keep exact first read_at timestamp (COALESCE idempotency)
        Thread.sleep(30);
        ResponseEntity<Map> repeatRead = exchange(HttpMethod.PATCH, "/notifications/" + s1N3.getId() + "/read", s1Token, null);
        assertEquals(HttpStatus.OK, repeatRead.getStatusCode());
        assertEquals(firstReadAt, Instant.parse((String) repeatRead.getBody().get("readAt")));

        // Verify unreadCount dropped by 1 (3 -> 2), other S1 items and S2 untouched
        ResponseEntity<Map> s1After = exchange(HttpMethod.GET, "/notifications?limit=20", s1Token, null);
        assertEquals(2, ((Number) s1After.getBody().get("unreadCount")).intValue());
        assertNull(notificationRepository.findById(s1N2.getId()).orElseThrow().getReadAt());
        assertNull(notificationRepository.findById(s1N1.getId()).orElseThrow().getReadAt());
        assertNull(notificationRepository.findById(s2N1.getId()).orElseThrow().getReadAt());

        // Concurrent PATCH on s1N2 -> both return 200 with identical readAt
        CompletableFuture<ResponseEntity<Map>> f1 = CompletableFuture.supplyAsync(
                () -> exchange(HttpMethod.PATCH, "/notifications/" + s1N2.getId() + "/read", s1Token, null));
        CompletableFuture<ResponseEntity<Map>> f2 = CompletableFuture.supplyAsync(
                () -> exchange(HttpMethod.PATCH, "/notifications/" + s1N2.getId() + "/read", s1Token, null));
        ResponseEntity<Map> r1 = f1.get();
        ResponseEntity<Map> r2 = f2.get();
        assertEquals(HttpStatus.OK, r1.getStatusCode());
        assertEquals(HttpStatus.OK, r2.getStatusCode());
        assertEquals(r1.getBody().get("readAt"), r2.getBody().get("readAt"));

        // DB matches exact timestamp
        Timestamp dbReadAt = jdbc.queryForObject("SELECT read_at FROM notification WHERE id = ?", Timestamp.class, s1N3.getId());
        assertNotNull(dbReadAt);
        assertEquals(firstReadAt, dbReadAt.toInstant());
    }
}
