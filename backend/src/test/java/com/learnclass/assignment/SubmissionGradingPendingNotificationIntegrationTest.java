package com.learnclass.assignment;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.storage.StoredFile;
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

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * STAB-10.02 (TC-STAB-NOTI-04): verifies that grading rejected with 409 SUBMISSION_PROCESSING
 * (pending on-time upload) does NOT increment {@code submission.grade_revision} and does NOT
 * emit any notification when cutoff is active.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SubmissionGradingPendingNotificationIntegrationTest {

    private static final String SCHEMA = "stab10_02_pend_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);

    private static String jdbcBaseUrl() {
        String host = System.getenv().getOrDefault("DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("DB_PORT", "5432");
        String db = System.getenv().getOrDefault("TEST_DB_NAME", "learnclass_test");
        return "jdbc:postgresql://" + host + ":" + port + "/" + db;
    }

    @DynamicPropertySource
    static void registerSchema(DynamicPropertyRegistry registry) {
        try (Connection c = DriverManager.getConnection(
                jdbcBaseUrl(),
                System.getenv().getOrDefault("DB_USER", "learnclass"),
                System.getenv().getOrDefault("DB_PASSWORD", "learnclass"));
             Statement st = c.createStatement()) {
            st.execute("CREATE SCHEMA " + SCHEMA);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create schema " + SCHEMA, e);
        }
        registry.add("spring.datasource.url", () -> jdbcBaseUrl() + "?currentSchema=" + SCHEMA);
    }

    @AfterAll
    static void dropSchema() {
        try (Connection c = DriverManager.getConnection(
                jdbcBaseUrl(),
                System.getenv().getOrDefault("DB_USER", "learnclass"),
                System.getenv().getOrDefault("DB_PASSWORD", "learnclass"));
             Statement st = c.createStatement()) {
            st.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to drop schema " + SCHEMA, e);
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
    @Autowired SubmissionProcessingRegistry processing;
    @Autowired JdbcTemplate jdbc;

    private Long teacherId, studentId, classId, assignmentId, submissionId;
    private String teacherToken;

    @BeforeEach
    void setup() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        jdbc.update("UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL");

        String nonce = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        auth.register(new RegisterRequest("pt" + nonce, "PendPass123", "PendPass123", "Pending Teacher", Role.TEACHER.name()));
        auth.register(new RegisterRequest("ps" + nonce, "PendPass123", "PendPass123", "Pending Student", Role.STUDENT.name()));
        teacherToken = auth.login(new LoginRequest("pt" + nonce, "PendPass123")).accessToken();
        teacherId = users.findByUsername("pt" + nonce).orElseThrow().getId();
        studentId = users.findByUsername("ps" + nonce).orElseThrow().getId();

        classId = classes.saveAndFlush(new Clazz("Pending Guard Class", null, ("P" + nonce.substring(0, 5)).toUpperCase(), teacherId)).getId();
        Instant pastDeadline = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        members.saveAndFlush(new ClassMember(classId, studentId, pastDeadline.minusSeconds(120)));

        Assignment asg = new Assignment(classId, "Pending HW", "Instructions", pastDeadline, null, null, null);
        asg.publish();
        assignmentId = assignments.saveAndFlush(asg).getId();

        Submission sub = submissions.saveAndFlush(new Submission(
                assignmentId, studentId,
                new StoredFile("pend-" + nonce + ".pdf", "work.pdf", 64L, "application/pdf"),
                pastDeadline.minusSeconds(10)));
        submissionId = sub.getId();
    }

    @AfterEach
    void cleanup() {
        jdbc.update("DELETE FROM notification WHERE recipient_id IN (?, ?)", teacherId, studentId);
        jdbc.update("DELETE FROM notification_event WHERE actor_id IN (?, ?)", teacherId, studentId);
        jdbc.update("DELETE FROM submission WHERE assignment_id = ?", assignmentId);
        jdbc.update("DELETE FROM assignment WHERE id = ?", assignmentId);
        jdbc.update("DELETE FROM class_member WHERE class_id = ?", classId);
        jdbc.update("DELETE FROM classes WHERE id = ?", classId);
        jdbc.update("DELETE FROM users WHERE id IN (?, ?)", teacherId, studentId);
    }

    @Test
    @SuppressWarnings("rawtypes")
    void gradingWhileOnTimeUploadPendingReturns409AndEmitsNoNotification() {
        Submission sub = submissions.findById(submissionId).orElseThrow();
        Assignment asg = assignments.findById(assignmentId).orElseThrow();
        String fileVersion = SubmissionFileVersion.of(sub);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(teacherToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        try (var ignored = processing.register(assignmentId, studentId, new SubmissionReceipt(asg.getDeadline()))) {
            ResponseEntity<Map> resp = rest.exchange(
                    "http://localhost:" + port + "/api/v1/submissions/" + submissionId + "/grade",
                    HttpMethod.PUT,
                    new HttpEntity<>(Map.of("fileVersion", fileVersion, "score", 8, "feedback", "blocked"), headers),
                    Map.class);
            assertEquals(HttpStatus.CONFLICT, resp.getStatusCode());
            assertEquals("SUBMISSION_PROCESSING", resp.getBody().get("errorCode"));
        }

        assertEquals(0L, submissions.findById(submissionId).orElseThrow().getGradeRevision());
        assertNull(submissions.findById(submissionId).orElseThrow().getScore());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification_event", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM notification", Integer.class));
    }

    @Test
    @SuppressWarnings("rawtypes")
    void directGradingAndRegradingFromListedFileVersionEmitsGradedAndGradeUpdatedNotifications() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(teacherToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<Map[]> listResp = rest.exchange(
                "http://localhost:" + port + "/api/v1/assignments/" + assignmentId + "/submissions",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Map[].class);
        assertEquals(HttpStatus.OK, listResp.getStatusCode());
        assertNotNull(listResp.getBody());
        assertEquals(1, listResp.getBody().length);
        String listedFileVersion = (String) listResp.getBody()[0].get("fileVersion");
        assertNotNull(listedFileVersion);
        assertTrue(listedFileVersion.matches("[0-9a-f]{64}"));

        ResponseEntity<Map> grade1 = rest.exchange(
                "http://localhost:" + port + "/api/v1/submissions/" + submissionId + "/grade",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("fileVersion", listedFileVersion, "score", 8, "feedback", "Initial"), headers),
                Map.class);
        assertEquals(HttpStatus.OK, grade1.getStatusCode());

        ResponseEntity<Map> grade2 = rest.exchange(
                "http://localhost:" + port + "/api/v1/submissions/" + submissionId + "/grade",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("fileVersion", listedFileVersion, "score", 9, "feedback", "Revised"), headers),
                Map.class);
        assertEquals(HttpStatus.OK, grade2.getStatusCode());

        var types = jdbc.queryForList("SELECT type FROM notification_event ORDER BY source_version ASC", String.class);
        assertEquals(java.util.List.of("ASSIGNMENT_GRADED", "ASSIGNMENT_GRADE_UPDATED"), types);
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE recipient_id = ?", Integer.class, studentId));
    }
}
