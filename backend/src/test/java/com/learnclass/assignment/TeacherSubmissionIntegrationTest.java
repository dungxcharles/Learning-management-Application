package com.learnclass.assignment;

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
import com.learnclass.storage.StoredFile;
import com.learnclass.storage.FileStorageService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TeacherSubmissionIntegrationTest {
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
    @Autowired FileStorageService storage;
    User owner, otherTeacher, before, atDeadline, late;
    Clazz clazz;
    Assignment assignment;
    String ownerToken, otherToken, studentToken, secondStudentToken, thirdStudentToken;
    Instant deadline;

    @BeforeEach void setUp() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        ownerToken = register("t6o" + suffix, Role.TEACHER);
        otherToken = register("t6t" + suffix, Role.TEACHER);
        studentToken = register("t6a" + suffix, Role.STUDENT);
        secondStudentToken = register("t6b" + suffix, Role.STUDENT);
        thirdStudentToken = register("t6c" + suffix, Role.STUDENT);
        owner = users.findByUsername("t6o" + suffix).orElseThrow();
        otherTeacher = users.findByUsername("t6t" + suffix).orElseThrow();
        before = users.findByUsername("t6a" + suffix).orElseThrow();
        atDeadline = users.findByUsername("t6b" + suffix).orElseThrow();
        late = users.findByUsername("t6c" + suffix).orElseThrow();
        clazz = classes.saveAndFlush(new Clazz("AS06 eligibility", null, suffix.substring(0, 6).toUpperCase(), owner.getId()));
        deadline = Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS);
        members.saveAndFlush(new ClassMember(clazz.getId(), before.getId(), deadline.minusSeconds(1)));
        members.saveAndFlush(new ClassMember(clazz.getId(), atDeadline.getId(), deadline));
        members.saveAndFlush(new ClassMember(clazz.getId(), late.getId(), deadline.plusNanos(1000)));
        assignment = new Assignment(clazz.getId(), "Eligible students", "Instructions", deadline, null, null, null);
        assignment.publish();
        assignment = assignments.saveAndFlush(assignment);
    }

    @AfterEach void tearDown() {
        if (assignment != null) {
            var paths = jdbc.queryForList("SELECT stored_file_path FROM submission WHERE assignment_id = ?", String.class, assignment.getId());
            jdbc.update("DELETE FROM submission WHERE assignment_id = ?", assignment.getId());
            paths.forEach(storage::delete);
            assignments.deleteById(assignment.getId());
        }
        if (clazz != null) {
            members.deleteAll(members.findByClassIdOrderByJoinedAtAsc(clazz.getId()));
            classes.deleteById(clazz.getId());
        }
        for (User user : new User[]{owner, otherTeacher, before, atDeadline, late}) if (user != null) users.delete(user);
    }

    private String register(String username, Role role) {
        auth.register(new RegisterRequest(username, "secret123", "secret123", "AS06 tester", role.name()));
        return auth.login(new LoginRequest(username, "secret123")).accessToken();
    }

    private ResponseEntity<Map[]> list(String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId() + "/submissions",
                HttpMethod.GET, new HttpEntity<>(headers), Map[].class);
    }

    private ResponseEntity<Map> listError(String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId() + "/submissions",
                HttpMethod.GET, new HttpEntity<>(headers), Map.class);
    }

    @Test void onlyOwnerSeesStudentsWhoJoinedByCurrentDeadline() {
        ResponseEntity<Map> unauthorized = listError(null);
        assertEquals(HttpStatus.UNAUTHORIZED, unauthorized.getStatusCode());
        assertEquals("UNAUTHORIZED", unauthorized.getBody().get("errorCode"));
        ResponseEntity<Map> otherTeacher = listError(otherToken);
        assertEquals(HttpStatus.FORBIDDEN, otherTeacher.getStatusCode());
        assertEquals("FORBIDDEN", otherTeacher.getBody().get("errorCode"));
        ResponseEntity<Map> student = listError(studentToken);
        assertEquals(HttpStatus.FORBIDDEN, student.getStatusCode());
        assertEquals("FORBIDDEN", student.getBody().get("errorCode"));
        ResponseEntity<Map[]> result = list(ownerToken);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        Set<Long> ids = Arrays.stream(result.getBody()).map(row -> ((Number) row.get("id")).longValue()).collect(Collectors.toSet());
        assertEquals(Set.of(before.getId(), atDeadline.getId()), ids);
        assertFalse(ids.contains(late.getId()));
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), deadline.plusSeconds(1));
        assignments.saveAndFlush(assignment);
        assertEquals(3, list(ownerToken).getBody().length, "eligible members use the current deadline");
    }

    @Test void listsCurrentFileAndProcessingWithoutExposingStoragePath() {
        Instant past = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), past);
        assignments.saveAndFlush(assignment);
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id IN (?, ?)",
                java.sql.Timestamp.from(past.minusSeconds(1)), clazz.getId(), before.getId(), atDeadline.getId());
        Submission submitted = submissions.saveAndFlush(new Submission(assignment.getId(), before.getId(),
                new StoredFile("internal-only.pdf", "work.pdf", 10, "application/pdf"), past.minusSeconds(2)));

        try (var ignored = processing.register(assignment.getId(), atDeadline.getId(), new SubmissionReceipt(past))) {
            Map[] rows = list(ownerToken).getBody();
            assertEquals(2, rows.length);
            Map<?, ?> done = Arrays.stream(rows).filter(row -> ((Number) row.get("id")).longValue() == before.getId()).findFirst().orElseThrow();
            Map<?, ?> pending = Arrays.stream(rows).filter(row -> ((Number) row.get("id")).longValue() == atDeadline.getId()).findFirst().orElseThrow();
            assertEquals("SUBMITTED", done.get("status"));
            assertEquals(submitted.getId(), ((Number) done.get("submissionId")).longValue());
            assertEquals("work.pdf", done.get("filename"));
            assertEquals(submitted.getSubmittedAt(), Instant.parse((String) done.get("submittedAt")));
            assertFalse(done.containsKey("storedFilePath"));
            assertFalse(done.containsValue("internal-only.pdf"));
            assertEquals("PROCESSING", pending.get("status"));
            assertNull(pending.get("submissionId"));
            assertNull(pending.get("filename"));
            assertNull(pending.get("submittedAt"));
        }
        Map<?, ?> missing = Arrays.stream(list(ownerToken).getBody())
                .filter(row -> ((Number) row.get("id")).longValue() == atDeadline.getId()).findFirst().orElseThrow();
        assertEquals("MISSING", missing.get("status"));
    }

    private ResponseEntity<Map> upload(byte[] content, String filename) {
        return upload(studentToken, content, filename);
    }

    private ResponseEntity<Map> upload(String token, byte[] content, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpHeaders part = new HttpHeaders();
        part.setContentType(MediaType.APPLICATION_PDF);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("file", new HttpEntity<>(new ByteArrayResource(content) {
            @Override public String getFilename() { return filename; }
        }, part));
        return rest.postForEntity("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId() + "/submission",
                new HttpEntity<>(form, headers), Map.class);
    }

    private <T> ResponseEntity<T> download(Long id, String token, Class<T> bodyType) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1/submissions/" + id + "/download",
                HttpMethod.GET, new HttpEntity<>(headers), bodyType);
    }

    @Test void ownerDownloadsCurrentReplacementAndOtherUsersAreDenied() {
        assertEquals(HttpStatus.CREATED, upload(new byte[]{1, 2}, "first.pdf").getStatusCode());
        ResponseEntity<Map> replaced = upload(new byte[]{7, 8, 9}, "replacement.pdf");
        assertEquals(HttpStatus.OK, replaced.getStatusCode());
        Long id = ((Number) replaced.getBody().get("id")).longValue();
        ResponseEntity<byte[]> ownerResponse = download(id, ownerToken, byte[].class);
        assertEquals(HttpStatus.OK, ownerResponse.getStatusCode());
        assertArrayEquals(new byte[]{7, 8, 9}, ownerResponse.getBody());
        assertTrue(ownerResponse.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).contains("replacement.pdf"));
        assertArrayEquals(ownerResponse.getBody(), download(id, studentToken, byte[].class).getBody());
        ResponseEntity<Map> noToken = download(id, null, Map.class);
        assertEquals(HttpStatus.UNAUTHORIZED, noToken.getStatusCode());
        assertEquals("UNAUTHORIZED", noToken.getBody().get("errorCode"));
        for (String token : new String[]{otherToken, secondStudentToken}) {
            ResponseEntity<Map> denied = download(id, token, Map.class);
            assertEquals(HttpStatus.FORBIDDEN, denied.getStatusCode());
            assertEquals("FORBIDDEN", denied.getBody().get("errorCode"));
        }
    }

    private ResponseEntity<Map> grade(Long id, String token, String version, BigDecimal score, String feedback) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        Map<String, Object> body = new HashMap<>();
        body.put("fileVersion", version); body.put("score", score); body.put("feedback", feedback);
        return rest.exchange("http://localhost:" + port + "/api/v1/submissions/" + id + "/grade",
                HttpMethod.PUT, new HttpEntity<>(body, headers), Map.class);
    }

    private Map readStudent(String token) {
        HttpHeaders headers = new HttpHeaders(); headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + assignment.getId(),
                HttpMethod.GET, new HttpEntity<>(headers), Map.class).getBody();
    }

    @Test void firstGradesAreVisibleOnlyOnEachStudentsOwnSubmission() {
        String[] studentTokens = {studentToken, secondStudentToken, thirdStudentToken};
        String[] values = {"0", "10", "7.12"};
        Long[] ids = new Long[3]; String[] versions = new String[3];
        for (int i = 0; i < 3; i++) {
            ResponseEntity<Map> result = upload(studentTokens[i], new byte[]{(byte) (i + 1)}, "work.pdf");
            assertEquals(HttpStatus.CREATED, result.getStatusCode());
            ids[i] = ((Number) result.getBody().get("id")).longValue();
            versions[i] = download(ids[i], ownerToken, byte[].class).getHeaders().getFirst("X-Submission-File-Version");
        }
        ResponseEntity<Map> tooEarly = grade(ids[0], ownerToken, versions[0], BigDecimal.ZERO, null);
        assertEquals(HttpStatus.BAD_REQUEST, tooEarly.getStatusCode());
        assertNull(submissions.findById(ids[0]).orElseThrow().getScore());
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), Instant.now().minusSeconds(10));
        assignments.saveAndFlush(assignment);
        for (int i = 0; i < 3; i++) {
            String feedback = i == 0 ? "Well done" : null;
            ResponseEntity<Map> result = grade(ids[i], ownerToken, versions[i], new BigDecimal(values[i]), feedback);
            assertEquals(HttpStatus.OK, result.getStatusCode());
            assertEquals(0, new BigDecimal(values[i]).compareTo(new BigDecimal(result.getBody().get("score").toString())));
            assertNotNull(result.getBody().get("gradedAt"));
            Map student = readStudent(studentTokens[i]);
            assertEquals("GRADED", student.get("studentStatus"));
            Map own = (Map) student.get("ownSubmission");
            assertEquals(ids[i], ((Number) own.get("id")).longValue());
            assertEquals(0, new BigDecimal(values[i]).compareTo(new BigDecimal(own.get("score").toString())));
            assertEquals(feedback, own.get("feedback"));
            assertNotNull(own.get("gradedAt"));
        }
    }

    @Test void ownerUpdatesExistingGradeAndBothReadsExposeOnlyTheLatestResult() {
        Long id = ((Number) upload(new byte[]{4, 5}, "work.pdf").getBody().get("id")).longValue();
        String version = download(id, ownerToken, byte[].class).getHeaders().getFirst("X-Submission-File-Version");
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), Instant.now().minusSeconds(10));
        assignments.saveAndFlush(assignment);
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?",
                java.sql.Timestamp.from(Instant.now().minusSeconds(30)), clazz.getId(), before.getId());

        assertEquals(HttpStatus.OK, grade(id, ownerToken, version, new BigDecimal("8"), "Old feedback").getStatusCode());
        ResponseEntity<Map> updated = grade(id, ownerToken, version, BigDecimal.ZERO, "New feedback");
        assertEquals(HttpStatus.OK, updated.getStatusCode());
        assertEquals(0, new BigDecimal(updated.getBody().get("score").toString()).compareTo(BigDecimal.ZERO));
        assertEquals("New feedback", updated.getBody().get("feedback"));

        Map student = (Map) readStudent(studentToken).get("ownSubmission");
        assertEquals(0, new BigDecimal(student.get("score").toString()).compareTo(BigDecimal.ZERO));
        assertEquals("New feedback", student.get("feedback"));
        Map teacher = Arrays.stream(list(ownerToken).getBody())
                .filter(row -> id.equals(((Number) row.get("submissionId")).longValue())).findFirst().orElseThrow();
        assertEquals("GRADED", teacher.get("status"));
        assertEquals(0, new BigDecimal(teacher.get("score").toString()).compareTo(BigDecimal.ZERO));
        assertEquals("New feedback", teacher.get("feedback"));

        for (String token : new String[]{otherToken, studentToken}) {
            assertEquals(HttpStatus.FORBIDDEN, grade(id, token, version, BigDecimal.TEN, "Denied").getStatusCode());
        }
        assertEquals(HttpStatus.UNAUTHORIZED, grade(id, null, version, BigDecimal.TEN, "Denied").getStatusCode());
        assertEquals(HttpStatus.CONFLICT, grade(id, ownerToken, "0".repeat(64), BigDecimal.TEN, "Stale file").getStatusCode());
        ResponseEntity<Map> invalid = grade(id, ownerToken, version, new BigDecimal("7.125"), "Invalid");
        assertEquals(HttpStatus.BAD_REQUEST, invalid.getStatusCode());
        assertEquals("VALIDATION_ERROR", invalid.getBody().get("errorCode"));
        Submission unchanged = submissions.findById(id).orElseThrow();
        assertEquals(0, unchanged.getScore().compareTo(BigDecimal.ZERO));
        assertEquals("New feedback", unchanged.getFeedback());
    }

    /** KT-008 (Spec §5.1): trim trước khi kiểm độ dài và lưu; toàn khoảng trắng là không có nhận xét. */
    @Test void feedbackIsTrimmedBeforeLengthCheckAndBlankBecomesNull() {
        Long id = ((Number) upload(new byte[]{4, 5}, "work.pdf").getBody().get("id")).longValue();
        String version = download(id, ownerToken, byte[].class).getHeaders().getFirst("X-Submission-File-Version");
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), Instant.now().minusSeconds(10));
        assignments.saveAndFlush(assignment);

        ResponseEntity<Map> graded = grade(id, ownerToken, version, new BigDecimal("8"), "  Good work\n\tSee page 2  \n");
        assertEquals(HttpStatus.OK, graded.getStatusCode());
        assertEquals("Good work\n\tSee page 2", graded.getBody().get("feedback"));
        assertEquals("Good work\n\tSee page 2", submissions.findById(id).orElseThrow().getFeedback());

        assertEquals(HttpStatus.OK,
                grade(id, ownerToken, version, new BigDecimal("8"), " ".repeat(200) + "x".repeat(5000)).getStatusCode());
        assertEquals("x".repeat(5000), submissions.findById(id).orElseThrow().getFeedback());

        assertEquals(HttpStatus.OK, grade(id, ownerToken, version, new BigDecimal("8"), " \n\t ").getStatusCode());
        assertNull(submissions.findById(id).orElseThrow().getFeedback());
        assertEquals(1, jdbc.queryForObject("SELECT grade_revision FROM submission WHERE id = ?", Integer.class, id),
                "Chỉ đổi nhận xét không được tính là đổi điểm");
    }

    @Test void deniedOrInvalidGradesLeaveSubmissionUnchanged() {
        Long id = ((Number) upload(new byte[]{1}, "work.pdf").getBody().get("id")).longValue();
        String version = download(id, ownerToken, byte[].class).getHeaders().getFirst("X-Submission-File-Version");
        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), Instant.now().minusSeconds(10));
        assignments.saveAndFlush(assignment);
        assertEquals(HttpStatus.UNAUTHORIZED, grade(id, null, version, BigDecimal.ONE, null).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, grade(id, otherToken, version, BigDecimal.ONE, null).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, grade(id, studentToken, version, BigDecimal.ONE, null).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, grade(Long.MAX_VALUE, ownerToken, version, BigDecimal.ONE, null).getStatusCode());
        for (String invalid : new String[]{"7.125", "-0.01", "10.01"}) {
            ResponseEntity<Map> result = grade(id, ownerToken, version, new BigDecimal(invalid), null);
            assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
            assertEquals("VALIDATION_ERROR", result.getBody().get("errorCode"));
            assertTrue(((Map) result.getBody().get("fieldErrors")).containsKey("score"));
        }
        ResponseEntity<Map> longFeedback = grade(id, ownerToken, version, BigDecimal.ONE, "x".repeat(5001));
        assertEquals(HttpStatus.BAD_REQUEST, longFeedback.getStatusCode());
        assertTrue(((Map) longFeedback.getBody().get("fieldErrors")).containsKey("feedback"));
        Submission unchanged = submissions.findById(id).orElseThrow();
        assertNull(unchanged.getScore()); assertNull(unchanged.getFeedback()); assertNull(unchanged.getGradedAt());
    }

    @Test void listExposesFileVersionForDirectGradingAndPreserves409Conflict() {
        Long id = ((Number) upload(new byte[]{7, 8, 9}, "direct.pdf").getBody().get("id")).longValue();
        String downloadHeaderVersion = download(id, ownerToken, byte[].class).getHeaders().getFirst("X-Submission-File-Version");
        String storedPath = submissions.findById(id).orElseThrow().getStoredFilePath();

        assignment.updateDraft(assignment.getTitle(), assignment.getInstructions(), Instant.now().minusSeconds(10));
        assignments.saveAndFlush(assignment);
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?",
                java.sql.Timestamp.from(Instant.now().minusSeconds(30)), clazz.getId(), before.getId());
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?",
                java.sql.Timestamp.from(Instant.now().minusSeconds(30)), clazz.getId(), atDeadline.getId());

        Map[] rows = list(ownerToken).getBody();
        assertNotNull(rows);
        Map submittedRow = Arrays.stream(rows)
                .filter(row -> id.equals(row.get("submissionId") == null ? null : ((Number) row.get("submissionId")).longValue()))
                .findFirst().orElseThrow();
        Map missingRow = Arrays.stream(rows)
                .filter(row -> row.get("submissionId") == null)
                .findFirst().orElseThrow();

        String listedVersion = (String) submittedRow.get("fileVersion");
        assertNotNull(listedVersion);
        assertTrue(listedVersion.matches("[0-9a-f]{64}"), "fileVersion must be 64 lowercase hex chars");
        assertEquals(downloadHeaderVersion, listedVersion);
        assertNull(missingRow.get("fileVersion"));
        assertFalse(submittedRow.toString().contains(storedPath), "Physical storage path must never leak");

        // Grade directly (8) and update (8 -> 9) using listed fileVersion WITHOUT calling /download
        ResponseEntity<Map> firstGrade = grade(id, ownerToken, listedVersion, new BigDecimal("8"), "First direct grade");
        assertEquals(HttpStatus.OK, firstGrade.getStatusCode());
        assertEquals(0, new BigDecimal(firstGrade.getBody().get("score").toString()).compareTo(new BigDecimal("8")));

        ResponseEntity<Map> secondGrade = grade(id, ownerToken, listedVersion, new BigDecimal("9"), "Updated without redownload");
        assertEquals(HttpStatus.OK, secondGrade.getStatusCode());
        assertEquals(0, new BigDecimal(secondGrade.getBody().get("score").toString()).compareTo(new BigDecimal("9")));
        assertEquals("Updated without redownload", secondGrade.getBody().get("feedback"));

        // If submission file changes on server, grading with old listedVersion MUST still return 409 SUBMISSION_CHANGED
        Submission sub = submissions.findById(id).orElseThrow();
        sub.replaceFile(new StoredFile("replaced-" + UUID.randomUUID() + ".pdf", "replaced.pdf", 3L, "application/pdf"), Instant.now());
        submissions.saveAndFlush(sub);

        ResponseEntity<Map> conflict = grade(id, ownerToken, listedVersion, new BigDecimal("10"), "Stale attempt");
        assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());
        assertEquals("SUBMISSION_CHANGED", conflict.getBody().get("errorCode"));
    }
}
