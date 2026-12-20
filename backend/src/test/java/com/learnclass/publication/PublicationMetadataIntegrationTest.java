package com.learnclass.publication;

import com.learnclass.assignment.*;
import com.learnclass.classes.*;
import com.learnclass.quiz.*;
import com.learnclass.user.*;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** STAB-09.01: real transactions, API DTOs and PostgreSQL timestamp round trips. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PublicationMetadataIntegrationTest {
    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassRepository classes;
    @Autowired ClassMemberRepository members;
    @Autowired QuestionRepository questions;
    @Autowired QuestionOptionRepository options;
    @Autowired JdbcTemplate jdbc;
    @SpyBean QuizRepository quizzes;
    @SpyBean AssignmentRepository assignments;
    private Long classId, ownerId, studentId;
    private String ownerToken, studentToken;

    @BeforeEach void setup() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        String nonce = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        ownerToken = register("pubt" + nonce, Role.TEACHER);
        studentToken = register("pubs" + nonce, Role.STUDENT);
        ownerId = users.findByUsername("pubt" + nonce).orElseThrow().getId();
        studentId = users.findByUsername("pubs" + nonce).orElseThrow().getId();
        classId = classes.saveAndFlush(new Clazz("Publication metadata", null,
                nonce.substring(0, 6).toUpperCase(), ownerId)).getId();
        members.saveAndFlush(new ClassMember(classId, studentId, Instant.now().minusSeconds(3600)));
    }

    @AfterEach void cleanup() {
        reset(quizzes, assignments);
        if (classId == null) return;
        jdbc.update("DELETE FROM question_option WHERE question_id IN (SELECT id FROM question WHERE quiz_id IN (SELECT id FROM quiz WHERE class_id=?))", classId);
        jdbc.update("DELETE FROM question WHERE quiz_id IN (SELECT id FROM quiz WHERE class_id=?)", classId);
        jdbc.update("DELETE FROM quiz WHERE class_id=?", classId);
        jdbc.update("DELETE FROM assignment WHERE class_id=?", classId);
        jdbc.update("DELETE FROM class_member WHERE class_id=?", classId);
        jdbc.update("DELETE FROM classes WHERE id=?", classId);
        jdbc.update("DELETE FROM users WHERE id IN (?,?)", ownerId, studentId);
    }

    private String register(String name, Role role) {
        auth.register(new RegisterRequest(name, "Publication123", "Publication123", "Publication test", role.name()));
        return auth.login(new LoginRequest(name, "Publication123")).accessToken();
    }

    private ResponseEntity<Map> request(HttpMethod method, String path, String token, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token); headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, method, new HttpEntity<>(body, headers), Map.class);
    }

    private Long draft(String kind, boolean valid) {
        if (kind.equals("quizzes")) {
            Quiz q = quizzes.saveAndFlush(new Quiz(classId, "Old draft quiz", null,
                    Instant.now().plusSeconds(86400), 30, false, false));
            if (valid) {
                Question question = questions.saveAndFlush(new Question(q.getId(), "Valid question?", 0));
                options.saveAllAndFlush(List.of(new QuestionOption(question.getId(), "A", true),
                        new QuestionOption(question.getId(), "B", false), new QuestionOption(question.getId(), "C", false),
                        new QuestionOption(question.getId(), "D", false)));
            }
            return q.getId();
        }
        return assignments.saveAndFlush(new Assignment(classId, "Old draft assignment", valid ? "Do the work" : null,
                Instant.now().plusSeconds(86400), null, null, null)).getId();
    }

    private Map get(String kind, Long id, String token) {
        ResponseEntity<Map> response = request(HttpMethod.GET, "/" + kind + "/" + id, token, null);
        assertEquals(HttpStatus.OK, response.getStatusCode()); return response.getBody();
    }
    private ResponseEntity<Map> publish(String kind, Long id, String token) {
        return request(HttpMethod.POST, "/" + kind + "/" + id + "/publish", token, null);
    }
    private Instant dbTime(String kind, Long id) {
        return jdbc.queryForObject("SELECT published_at FROM " + (kind.equals("quizzes") ? "quiz" : "assignment") + " WHERE id=?",
                (rs, n) -> rs.getTimestamp(1) == null ? null : rs.getTimestamp(1).toInstant(), id);
    }

    private Instant dbNow() {
        return jdbc.queryForObject("SELECT clock_timestamp()",
                (rs, n) -> rs.getObject(1, java.time.OffsetDateTime.class).toInstant().truncatedTo(ChronoUnit.MICROS));
    }

    private void successfulPublish(String kind) {
        Long id = draft(kind, true);
        String table = kind.equals("quizzes") ? "quiz" : "assignment";
        Instant old = Instant.now().minusSeconds(172800).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE " + table + " SET created_at=? WHERE id=?", java.sql.Timestamp.from(old), id);
        Map initial = get(kind, id, ownerToken);
        assertTrue(initial.containsKey("publishedAt")); assertNull(initial.get("publishedAt"));
        Instant before = dbNow();
        ResponseEntity<Map> response = publish(kind, id, ownerToken);
        Instant after = dbNow();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Instant actual = Instant.parse((String) response.getBody().get("publishedAt"));
        assertFalse(actual.isBefore(before)); assertFalse(actual.isAfter(after));
        assertEquals(actual.truncatedTo(ChronoUnit.MICROS), actual);
        assertEquals(old, Instant.parse((String) response.getBody().get("createdAt")));
        assertNotEquals(Instant.parse((String) response.getBody().get("deadline")), actual);
        assertEquals(actual, dbTime(kind, id));
        assertEquals(actual.toString(), get(kind, id, studentToken).get("publishedAt"));
        assertEquals(HttpStatus.CONFLICT, publish(kind, id, ownerToken).getStatusCode());
        assertEquals(actual, dbTime(kind, id));
    }
    @Test void quizPublishUsesServerTimeAndSurvivesRepeat() { successfulPublish("quizzes"); }
    @Test void assignmentPublishUsesServerTimeAndSurvivesRepeat() { successfulPublish("assignments"); }

    private void rejectedPublish(String kind) {
        Long id = draft(kind, false);
        assertEquals(HttpStatus.FORBIDDEN, publish(kind, id, studentToken).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, publish(kind, id, ownerToken).getStatusCode());
        assertEquals("DRAFT", get(kind, id, ownerToken).get("status")); assertNull(dbTime(kind, id));
    }
    @Test void quizFailuresDoNotWritePublicationTime() { rejectedPublish("quizzes"); }
    @Test void assignmentFailuresDoNotWritePublicationTime() { rejectedPublish("assignments"); }

    private void rollback(String kind) {
        Long id = draft(kind, true);
        // Controlled persistence failure after the managed entity has changed: transaction must roll back both fields.
        if (kind.equals("quizzes")) doThrow(new IllegalStateException("STAB09 controlled rollback")).when(quizzes).saveAndFlush(any(Quiz.class));
        else doThrow(new IllegalStateException("STAB09 controlled rollback")).when(assignments).saveAndFlush(any(Assignment.class));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, publish(kind, id, ownerToken).getStatusCode());
        reset(quizzes, assignments);
        assertEquals("DRAFT", get(kind, id, ownerToken).get("status")); assertNull(dbTime(kind, id));
    }
    @Test void quizPersistenceFailureRollsBackStatusAndTimestamp() { rollback("quizzes"); }
    @Test void assignmentPersistenceFailureRollsBackStatusAndTimestamp() { rollback("assignments"); }

    private void concurrent(String kind) {
        Long id = draft(kind, true);
        var first = CompletableFuture.supplyAsync(() -> publish(kind, id, ownerToken));
        var second = CompletableFuture.supplyAsync(() -> publish(kind, id, ownerToken));
        List<ResponseEntity<Map>> responses = List.of(first.join(), second.join());
        assertEquals(List.of(200, 409), responses.stream().map(r -> r.getStatusCode().value()).sorted().toList());
        Map winner = responses.stream().filter(r -> r.getStatusCode().value() == 200).findFirst().orElseThrow().getBody();
        assertEquals(Instant.parse((String) winner.get("publishedAt")), dbTime(kind, id));
    }
    @Test void concurrentQuizPublishRetainsWinningTimestamp() { concurrent("quizzes"); }
    @Test void concurrentAssignmentPublishRetainsWinningTimestamp() { concurrent("assignments"); }

    @Test void legacyPublishedRowsStayNullForBothRolesAndKinds() {
        for (String kind : List.of("quizzes", "assignments")) {
            Long id = draft(kind, true);
            jdbc.update("UPDATE " + (kind.equals("quizzes") ? "quiz" : "assignment") + " SET status='PUBLISHED' WHERE id=?", id);
            for (String token : List.of(ownerToken, studentToken)) {
                Map value = get(kind, id, token); assertTrue(value.containsKey("publishedAt")); assertNull(value.get("publishedAt"));
            }
            assertEquals(HttpStatus.CONFLICT, publish(kind, id, ownerToken).getStatusCode()); assertNull(dbTime(kind, id));
        }
    }
}
