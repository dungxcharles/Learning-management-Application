package com.learnclass.progress;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentRepository;
import com.learnclass.assignment.AssignmentStatus;
import com.learnclass.assignment.Submission;
import com.learnclass.assignment.SubmissionProcessingRegistry;
import com.learnclass.assignment.SubmissionRepository;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.storage.FileStorageService;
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
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AssignmentProgressIntegrationTest {
    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassRepository classes;
    @Autowired ClassMemberRepository members;
    @Autowired AssignmentRepository assignments;
    @Autowired SubmissionRepository submissions;
    @Autowired SubmissionProcessingRegistry processing;
    @Autowired AssignmentProgressService assignmentProgress;
    @Autowired FileStorageService storage;
    @Autowired JdbcTemplate jdbc;

    private final List<User> fixtureUsers = new ArrayList<>();
    private final List<Clazz> fixtureClasses = new ArrayList<>();
    private String ownerToken, otherToken, studentAToken, studentBToken;
    private User owner, otherTeacher, studentA, studentB;
    private Clazz clazz;
    private Assignment publishedAssignment;
    private Assignment draftAssignment;
    private Instant deadline;

    @BeforeEach
    void setUp() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        ownerToken = register(Role.TEACHER, "Owner Teacher");
        owner = fixtureUsers.get(0);
        otherToken = register(Role.TEACHER, "Other Teacher");
        otherTeacher = fixtureUsers.get(1);
        studentAToken = register(Role.STUDENT, "Student Alpha");
        studentA = fixtureUsers.get(2);
        studentBToken = register(Role.STUDENT, "Student Beta");
        studentB = fixtureUsers.get(3);

        clazz = newClass(owner, "LP02 Class");
        deadline = Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS);

        members.saveAndFlush(new ClassMember(clazz.getId(), studentA.getId(), deadline.minusSeconds(120)));
        members.saveAndFlush(new ClassMember(clazz.getId(), studentB.getId(), deadline.minusSeconds(60)));

        publishedAssignment = createPublishedAssignment(clazz.getId(), "LP02 Midterm Essay", deadline);
        draftAssignment = assignments.saveAndFlush(new Assignment(
                clazz.getId(), "LP02 Draft Essay", "Draft instructions", deadline, null, null, null));
    }

    @AfterEach
    void tearDown() {
        for (Clazz fixture : fixtureClasses) {
            List<Assignment> classAssignments = assignments.findByClassIdOrderByCreatedAtDescIdDesc(fixture.getId());
            for (Assignment a : classAssignments) {
                List<String> subPaths = jdbc.queryForList(
                        "SELECT stored_file_path FROM submission WHERE assignment_id = ?", String.class, a.getId());
                jdbc.update("DELETE FROM submission WHERE assignment_id = ?", a.getId());
                subPaths.forEach(storage::delete);
                if (a.getAttachmentStoredPath() != null) {
                    storage.delete(a.getAttachmentStoredPath());
                }
                assignments.deleteById(a.getId());
            }
            members.deleteAll(members.findByClassIdOrderByJoinedAtAsc(fixture.getId()));
            classes.deleteById(fixture.getId());
        }
        users.deleteAll(fixtureUsers);
    }

    private String register(Role role, String displayName) {
        String name = "lp2" + UUID.randomUUID().toString().replace("-", "").substring(0, 13);
        auth.register(new RegisterRequest(name, "secret123", "secret123", displayName, role.name()));
        fixtureUsers.add(users.findByUsername(name).orElseThrow());
        return auth.login(new LoginRequest(name, "secret123")).accessToken();
    }

    private Clazz newClass(User teacher, String name) {
        String code = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        Clazz item = classes.saveAndFlush(new Clazz(name, null, code, teacher.getId()));
        fixtureClasses.add(item);
        return item;
    }

    private Assignment createPublishedAssignment(Long classId, String title, Instant due) {
        Assignment a = assignments.saveAndFlush(new Assignment(
                classId, title, "Write a complete solution.", due, null, null, null));
        jdbc.update("UPDATE assignment SET status = ?, published_at = ? WHERE id = ?",
                AssignmentStatus.PUBLISHED.name(), Timestamp.from(Instant.now().truncatedTo(ChronoUnit.MICROS)), a.getId());
        return assignments.findById(a.getId()).orElseThrow();
    }

    private ResponseEntity<Map> getProgress(String token, Long classId, Long assignmentId) {
        return getPath(token, "/classes/" + classId + "/progress?type=assignment&id=" + assignmentId);
    }

    private ResponseEntity<Map> getPath(String token, String path) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path,
                HttpMethod.GET, new HttpEntity<>(headers), Map.class);
    }

    private ResponseEntity<Map> uploadSubmission(String token, Long assignmentId, byte[] content, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpHeaders partHeaders = new HttpHeaders();
        partHeaders.setContentType(MediaType.APPLICATION_PDF);
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("file", new HttpEntity<>(new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return filename;
            }
        }, partHeaders));
        return rest.postForEntity("http://localhost:" + port + "/api/v1/assignments/" + assignmentId + "/submission",
                new HttpEntity<>(form, headers), Map.class);
    }

    private Map[] listTeacherSubmissions(String token, Long assignmentId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1/assignments/" + assignmentId + "/submissions",
                HttpMethod.GET, new HttpEntity<>(headers), Map[].class).getBody();
    }

    private ResponseEntity<Map> gradeSubmission(String token, Long submissionId, String fileVersion, BigDecimal score, String feedback) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        Map<String, Object> body = new HashMap<>();
        body.put("fileVersion", fileVersion);
        body.put("score", score);
        body.put("feedback", feedback);
        return rest.exchange("http://localhost:" + port + "/api/v1/submissions/" + submissionId + "/grade",
                HttpMethod.PUT, new HttpEntity<>(body, headers), Map.class);
    }

    @Test
    void onlyClassOwnerCanReadPublishedAssignmentProgressAndAuthRunsBeforeItemLookup() {
        ResponseEntity<Map> unauth = getProgress(null, clazz.getId(), publishedAssignment.getId());
        assertEquals(HttpStatus.UNAUTHORIZED, unauth.getStatusCode());
        assertEquals("UNAUTHORIZED", unauth.getBody().get("errorCode"));
        assertFalse(unauth.getBody().containsKey("students"));
        assertFalse(unauth.getBody().containsKey("item"));

        for (String deniedToken : List.of(otherToken, studentAToken)) {
            ResponseEntity<Map> deniedPublished = getProgress(deniedToken, clazz.getId(), publishedAssignment.getId());
            assertEquals(HttpStatus.FORBIDDEN, deniedPublished.getStatusCode());
            assertEquals("FORBIDDEN", deniedPublished.getBody().get("errorCode"));
            assertFalse(deniedPublished.getBody().containsKey("students"));
            assertFalse(deniedPublished.getBody().containsKey("item"));

            // Authorization must run BEFORE assignment lookup (returns 403, not 404, even on draft or missing IDs).
            assertEquals(HttpStatus.FORBIDDEN, getProgress(deniedToken, clazz.getId(), draftAssignment.getId()).getStatusCode());
            assertEquals(HttpStatus.FORBIDDEN, getProgress(deniedToken, clazz.getId(), Long.MAX_VALUE).getStatusCode());
        }

        // Student cannot even probe missing class IDs.
        assertEquals(HttpStatus.FORBIDDEN, getProgress(studentAToken, Long.MAX_VALUE, publishedAssignment.getId()).getStatusCode());

        // Owner sees 200 for published assignment in owned class.
        ResponseEntity<Map> ok = getProgress(ownerToken, clazz.getId(), publishedAssignment.getId());
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        Map<?, ?> item = (Map<?, ?>) ok.getBody().get("item");
        assertEquals(publishedAssignment.getId(), ((Number) item.get("id")).longValue());
        assertEquals(clazz.getId(), ((Number) item.get("classId")).longValue());
        assertEquals("LP02 Midterm Essay", item.get("title"));
        assertEquals("assignment", item.get("type"));
        assertEquals(deadline, Instant.parse((String) item.get("deadline")));
        assertNotNull(ok.getBody().get("serverTime"));

        // 404 for missing class, missing assignment, draft assignment, another class of same owner, or foreign class.
        assertEquals(HttpStatus.NOT_FOUND, getProgress(ownerToken, Long.MAX_VALUE, publishedAssignment.getId()).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, getProgress(ownerToken, clazz.getId(), Long.MAX_VALUE).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, getProgress(ownerToken, clazz.getId(), draftAssignment.getId()).getStatusCode());

        Clazz secondOwned = newClass(owner, "LP02 Second Owned Class");
        assertEquals(HttpStatus.NOT_FOUND, getProgress(ownerToken, secondOwned.getId(), publishedAssignment.getId()).getStatusCode());

        Clazz foreignClass = newClass(otherTeacher, "LP02 Foreign Class");
        Assignment foreignAssignment = createPublishedAssignment(foreignClass.getId(), "Foreign Essay", deadline);
        assertEquals(HttpStatus.NOT_FOUND, getProgress(ownerToken, clazz.getId(), foreignAssignment.getId()).getStatusCode());
    }

    @Test
    void missingOrInvalidProgressParamsReturn400ValidationErrorWithFieldErrors() {
        List<Map.Entry<String, String>> cases = List.of(
                Map.entry("?type=assignment", "id"),
                Map.entry("?id=" + publishedAssignment.getId(), "type"),
                Map.entry("?type=invalid&id=" + publishedAssignment.getId(), "type"),
                Map.entry("?type=assignment&id=bad", "id"),
                Map.entry("?type=assignment&id=0", "id"),
                Map.entry("?type=assignment&id=-3", "id")
        );
        for (var testCase : cases) {
            ResponseEntity<Map> res = getPath(ownerToken, "/classes/" + clazz.getId() + "/progress" + testCase.getKey());
            assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode(), testCase.getKey());
            assertEquals("VALIDATION_ERROR", res.getBody().get("errorCode"), testCase.getKey());
            Map<?, ?> fieldErrors = (Map<?, ?>) res.getBody().get("fieldErrors");
            assertNotNull(fieldErrors, testCase.getKey());
            assertTrue(fieldErrors.containsKey(testCase.getValue()), testCase.getKey());
        }

        ResponseEntity<Map> bothMissing = getPath(ownerToken, "/classes/" + clazz.getId() + "/progress");
        assertEquals(HttpStatus.BAD_REQUEST, bothMissing.getStatusCode());
        assertEquals("VALIDATION_ERROR", bothMissing.getBody().get("errorCode"));
        Map<?, ?> bothErrors = (Map<?, ?>) bothMissing.getBody().get("fieldErrors");
        assertTrue(bothErrors.containsKey("type"));
        assertTrue(bothErrors.containsKey("id"));
    }

    @Test
    void filtersByCurrentDeadlineBoundarySortsByJoinedAtThenStudentIdAndUpdatesOnExtensionOrDeparture() {
        register(Role.STUDENT, "Tie One");
        User tie1 = fixtureUsers.get(fixtureUsers.size() - 1);
        register(Role.STUDENT, "Tie Two");
        User tie2 = fixtureUsers.get(fixtureUsers.size() - 1);
        register(Role.STUDENT, "Boundary Student");
        User boundary = fixtureUsers.get(fixtureUsers.size() - 1);
        register(Role.STUDENT, "Late Student");
        User late = fixtureUsers.get(fixtureUsers.size() - 1);

        Instant sharedJoinedAt = deadline.minusSeconds(30);
        // Save higher ID before lower ID with identical joinedAt to prove tie-break by studentId ASC.
        User higherTie = tie1.getId() > tie2.getId() ? tie1 : tie2;
        User lowerTie = tie1.getId() > tie2.getId() ? tie2 : tie1;
        members.saveAndFlush(new ClassMember(clazz.getId(), higherTie.getId(), sharedJoinedAt));
        members.saveAndFlush(new ClassMember(clazz.getId(), lowerTie.getId(), sharedJoinedAt));
        members.saveAndFlush(new ClassMember(clazz.getId(), boundary.getId(), deadline));
        ClassMember lateMember = members.saveAndFlush(
                new ClassMember(clazz.getId(), late.getId(), deadline.plus(1, ChronoUnit.MICROS)));

        var initial = assignmentProgress.getProgressAt(clazz.getId(), publishedAssignment.getId(), owner, deadline.minusSeconds(1));
        assertEquals(
                List.of(studentA.getId(), studentB.getId(), lowerTie.getId(), higherTie.getId(), boundary.getId()),
                initial.students().stream().map(s -> s.studentId()).toList(),
                "Eligible students must include joinedAt == deadline, exclude +1us, and sort by joinedAt ASC, studentId ASC");

        // Extending the deadline includes the previously late student immediately.
        Instant extendedDeadline = deadline.plusSeconds(300).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE assignment SET deadline = ? WHERE id = ?",
                Timestamp.from(extendedDeadline), publishedAssignment.getId());
        var afterExtend = assignmentProgress.getProgressAt(clazz.getId(), publishedAssignment.getId(), owner, deadline.plusSeconds(10));
        assertEquals(6, afterExtend.students().size());
        assertEquals(late.getId(), afterExtend.students().get(5).studentId());
        assertEquals(extendedDeadline, afterExtend.item().deadline());

        // Departed member disappears from roster immediately.
        members.delete(lateMember);
        var afterDeparture = assignmentProgress.getProgressAt(clazz.getId(), publishedAssignment.getId(), owner, deadline.plusSeconds(10));
        assertEquals(5, afterDeparture.students().size());

        // Empty roster returns empty list with 200 OK.
        members.deleteAll(members.findByClassIdOrderByJoinedAtAsc(clazz.getId()));
        ResponseEntity<Map> emptyResponse = getProgress(ownerToken, clazz.getId(), publishedAssignment.getId());
        assertEquals(HttpStatus.OK, emptyResponse.getStatusCode());
        assertTrue(((List<?>) emptyResponse.getBody().get("students")).isEmpty());
    }

    @Test
    void mapsAllStatesIncludingOnTimeProcessingAndNeverExposesStoragePath() {
        register(Role.STUDENT, "Student Gamma");
        User studentC = fixtureUsers.get(fixtureUsers.size() - 1);
        members.saveAndFlush(new ClassMember(clazz.getId(), studentC.getId(), deadline.minusSeconds(30)));

        // Student B uploads via real HTTP endpoint before deadline.
        ResponseEntity<Map> uploaded = uploadSubmission(studentBToken, publishedAssignment.getId(),
                "%PDF-1.4\nLP02 test content".getBytes(), "beta-solution.pdf");
        assertEquals(HttpStatus.CREATED, uploaded.getStatusCode());
        Long subBId = ((Number) uploaded.getBody().get("id")).longValue();
        String storedPath = submissions.findById(subBId).orElseThrow().getStoredFilePath();

        // Simulate Student C having an on-time submission in flight (receivedAt == deadline).
        try (var ignored = processing.registerAt(publishedAssignment.getId(), studentC.getId(), deadline)) {
            // Before deadline: A = NOT_SUBMITTED, B = SUBMITTED, C = PROCESSING (onTimeProcessing = true).
            var before = assignmentProgress.getProgressAt(clazz.getId(), publishedAssignment.getId(), owner, deadline.minusSeconds(5));
            assertEquals(List.of("NOT_SUBMITTED", "SUBMITTED", "PROCESSING"),
                    before.students().stream().map(s -> s.status()).toList());
            assertFalse(before.students().get(0).onTimeProcessing());
            assertNull(before.students().get(0).submissionId());
            assertNull(before.students().get(0).submittedAt());
            assertEquals(subBId, before.students().get(1).submissionId());
            assertNotNull(before.students().get(1).submittedAt());
            assertFalse(before.students().get(1).onTimeProcessing());
            assertTrue(before.students().get(2).onTimeProcessing());
            assertNull(before.students().get(2).submissionId());
            assertNull(before.students().get(2).submittedAt());

            // After deadline while on-time processing is STILL active: A = MISSING, B = SUBMITTED, C = PROCESSING (not false MISSING).
            var afterWhileProcessing = assignmentProgress.getProgressAt(clazz.getId(), publishedAssignment.getId(), owner, deadline.plusSeconds(10));
            assertEquals(List.of("MISSING", "SUBMITTED", "PROCESSING"),
                    afterWhileProcessing.students().stream().map(s -> s.status()).toList());
            assertTrue(afterWhileProcessing.students().get(2).onTimeProcessing());
        }

        // After on-time processing ends without committing a submission: C becomes MISSING.
        var afterProcessingDone = assignmentProgress.getProgressAt(clazz.getId(), publishedAssignment.getId(), owner, deadline.plusSeconds(10));
        assertEquals(List.of("MISSING", "SUBMITTED", "MISSING"),
                afterProcessingDone.students().stream().map(s -> s.status()).toList());
        assertFalse(afterProcessingDone.students().get(2).onTimeProcessing());

        // A late arrival (+1us after deadline) must NOT trigger PROCESSING.
        try (var ignored = processing.registerAt(publishedAssignment.getId(), studentC.getId(), deadline.plus(1, ChronoUnit.MICROS))) {
            var lateArrival = assignmentProgress.getProgressAt(clazz.getId(), publishedAssignment.getId(), owner, deadline.plusSeconds(10));
            assertEquals("MISSING", lateArrival.students().get(2).status());
            assertFalse(lateArrival.students().get(2).onTimeProcessing());
        }

        // Verify HTTP JSON contract never leaks storedFilePath, physical filename, fileVersion, or credentials.
        ResponseEntity<Map> httpRes = getProgress(ownerToken, clazz.getId(), publishedAssignment.getId());
        assertEquals(HttpStatus.OK, httpRes.getStatusCode());
        String rawBody = httpRes.getBody().toString();
        assertFalse(rawBody.contains("storedFilePath"));
        assertFalse(rawBody.contains("fileVersion"));
        assertFalse(rawBody.contains("password"));
        assertFalse(rawBody.contains(storedPath), "Physical storage path must never leak");
    }

    @Test
    void gradingAndUpdatingScoreEightToZeroReflectsImmediatelyInAssignmentProgress() {
        String studentDToken = register(Role.STUDENT, "Student Delta");
        User studentD = fixtureUsers.get(fixtureUsers.size() - 1);
        members.saveAndFlush(new ClassMember(clazz.getId(), studentD.getId(), deadline.minusSeconds(30)));

        // Student B and Student D submit before deadline; Student A does not submit.
        ResponseEntity<Map> subB = uploadSubmission(studentBToken, publishedAssignment.getId(),
                "%PDF-1.4\nStudent B essay".getBytes(), "b-essay.pdf");
        assertEquals(HttpStatus.CREATED, subB.getStatusCode());
        Long subBId = ((Number) subB.getBody().get("id")).longValue();

        ResponseEntity<Map> subD = uploadSubmission(studentDToken, publishedAssignment.getId(),
                "%PDF-1.4\nStudent D essay".getBytes(), "d-essay.pdf");
        assertEquals(HttpStatus.CREATED, subD.getStatusCode());
        Long subDId = ((Number) subD.getBody().get("id")).longValue();

        // Move deadline to the past and adjust joined_at so all three remain eligible.
        Instant pastDeadline = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE assignment SET deadline = ? WHERE id = ?", Timestamp.from(pastDeadline), publishedAssignment.getId());
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?",
                Timestamp.from(pastDeadline.minusSeconds(120)), clazz.getId(), studentA.getId());
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?",
                Timestamp.from(pastDeadline.minusSeconds(60)), clazz.getId(), studentB.getId());
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ? AND student_id = ?",
                Timestamp.from(pastDeadline.minusSeconds(30)), clazz.getId(), studentD.getId());

        // Fetch fileVersion via AS-06 endpoint and grade Student B with 8.00 via AS-07/08 endpoint.
        Map[] teacherRows = listTeacherSubmissions(ownerToken, publishedAssignment.getId());
        String fileVersionB = Arrays.stream(teacherRows)
                .filter(row -> subBId.equals(row.get("submissionId") == null ? null : ((Number) row.get("submissionId")).longValue()))
                .map(row -> (String) row.get("fileVersion"))
                .findFirst()
                .orElseThrow();

        ResponseEntity<Map> firstGrade = gradeSubmission(ownerToken, subBId, fileVersionB, new BigDecimal("8.00"), "Strong draft");
        assertEquals(HttpStatus.OK, firstGrade.getStatusCode());

        ResponseEntity<Map> afterFirstGrade = getProgress(ownerToken, clazz.getId(), publishedAssignment.getId());
        assertEquals(HttpStatus.OK, afterFirstGrade.getStatusCode());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> studentsAfterFirst = (List<Map<String, Object>>) afterFirstGrade.getBody().get("students");
        assertEquals(3, studentsAfterFirst.size());

        // Assert exact contract keys on every row.
        Set<String> expectedKeys = Set.of(
                "studentId", "username", "displayName", "joinedAt", "status",
                "submissionId", "submittedAt", "onTimeProcessing", "score", "feedback", "gradedAt");
        for (Map<String, Object> row : studentsAfterFirst) {
            assertEquals(expectedKeys, row.keySet());
        }

        // Student A: MISSING
        assertEquals("MISSING", studentsAfterFirst.get(0).get("status"));
        assertNull(studentsAfterFirst.get(0).get("submissionId"));
        assertNull(studentsAfterFirst.get(0).get("submittedAt"));
        assertNull(studentsAfterFirst.get(0).get("score"));
        assertNull(studentsAfterFirst.get(0).get("feedback"));
        assertNull(studentsAfterFirst.get(0).get("gradedAt"));

        // Student B: GRADED 8.00
        assertEquals("GRADED", studentsAfterFirst.get(1).get("status"));
        assertEquals(subBId, ((Number) studentsAfterFirst.get(1).get("submissionId")).longValue());
        assertNotNull(studentsAfterFirst.get(1).get("submittedAt"));
        assertEquals(0, new BigDecimal(studentsAfterFirst.get(1).get("score").toString()).compareTo(new BigDecimal("8.00")));
        assertEquals("Strong draft", studentsAfterFirst.get(1).get("feedback"));
        assertNotNull(studentsAfterFirst.get(1).get("gradedAt"));

        // Student D: SUBMITTED (ungraded -> score is null)
        assertEquals("SUBMITTED", studentsAfterFirst.get(2).get("status"));
        assertEquals(subDId, ((Number) studentsAfterFirst.get(2).get("submissionId")).longValue());
        assertNotNull(studentsAfterFirst.get(2).get("submittedAt"));
        assertNull(studentsAfterFirst.get(2).get("score"));
        assertNull(studentsAfterFirst.get(2).get("feedback"));
        assertNull(studentsAfterFirst.get(2).get("gradedAt"));

        // Update Student B grade from 8 -> 0 with new feedback via AS-08; progress must reflect immediately.
        ResponseEntity<Map> regradeToZero = gradeSubmission(ownerToken, subBId, fileVersionB, BigDecimal.ZERO, "Updated to zero");
        assertEquals(HttpStatus.OK, regradeToZero.getStatusCode());

        ResponseEntity<Map> afterRegrade = getProgress(ownerToken, clazz.getId(), publishedAssignment.getId());
        assertEquals(HttpStatus.OK, afterRegrade.getStatusCode());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> studentsAfterRegrade = (List<Map<String, Object>>) afterRegrade.getBody().get("students");
        Map<String, Object> updatedB = studentsAfterRegrade.get(1);
        assertEquals("GRADED", updatedB.get("status"));
        assertNotNull(updatedB.get("score"), "Graded score 0 must remain distinct from null");
        assertEquals(0, new BigDecimal(updatedB.get("score").toString()).compareTo(BigDecimal.ZERO));
        assertEquals("Updated to zero", updatedB.get("feedback"));
        assertNotNull(updatedB.get("gradedAt"));

        // Ungraded Student D still has null score.
        assertEquals("SUBMITTED", studentsAfterRegrade.get(2).get("status"));
        assertNull(studentsAfterRegrade.get(2).get("score"));
    }

    @Test
    void tcLp0302AssignmentStatsExcludeProcessingUntilPersistedAndMatchTenEligibleRoster() {
        // Class starts with 2 eligible members (studentA, studentB). Add 8 more eligible (1 at exact boundary) + 1 late (+1us).
        List<String> extraTokens = new ArrayList<>();
        List<User> extraUsers = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            extraTokens.add(register(Role.STUDENT, "Eligible " + i));
            User u = fixtureUsers.get(fixtureUsers.size() - 1);
            extraUsers.add(u);
            Instant joinedAt = (i == 7) ? deadline : deadline.minusSeconds(50L - i);
            members.saveAndFlush(new ClassMember(clazz.getId(), u.getId(), joinedAt));
        }
        register(Role.STUDENT, "Late Joiner");
        User lateStudent = fixtureUsers.get(fixtureUsers.size() - 1);
        members.saveAndFlush(new ClassMember(clazz.getId(), lateStudent.getId(), deadline.plus(1, ChronoUnit.MICROS)));

        // Persist 6 submissions: studentA, studentB, and extraUsers[0..3].
        List<String> submitterTokens = List.of(
                studentAToken, studentBToken,
                extraTokens.get(0), extraTokens.get(1), extraTokens.get(2), extraTokens.get(3));
        List<Long> subIds = new ArrayList<>();
        for (int i = 0; i < submitterTokens.size(); i++) {
            ResponseEntity<Map> res = uploadSubmission(submitterTokens.get(i), publishedAssignment.getId(),
                    ("%PDF-1.4\nsub-" + i).getBytes(), "sub-" + i + ".pdf");
            assertEquals(HttpStatus.CREATED, res.getStatusCode());
            subIds.add(((Number) res.getBody().get("id")).longValue());
        }

        // Grade 2 of the 6 submissions directly in DB (7.50 and 9.50) to keep deadline open for the 7th in-flight upload.
        Instant gradedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE submission SET score = ?, feedback = ?, graded_at = ? WHERE id = ?",
                new BigDecimal("7.50"), "Solid", Timestamp.from(gradedAt), subIds.get(0));
        jdbc.update("UPDATE submission SET score = ?, feedback = ?, graded_at = ? WHERE id = ?",
                new BigDecimal("9.50"), "Excellent", Timestamp.from(gradedAt), subIds.get(1));

        // 7th student (extraUsers[4]) has an in-flight on-time first upload (PROCESSING, not yet saved in DB).
        User seventh = extraUsers.get(4);
        String seventhToken = extraTokens.get(4);
        try (var ignored = processing.registerAt(publishedAssignment.getId(), seventh.getId(), deadline)) {
            ResponseEntity<Map> whileProcessing = getProgress(ownerToken, clazz.getId(), publishedAssignment.getId());
            assertEquals(HttpStatus.OK, whileProcessing.getStatusCode());
            Map<?, ?> stats = (Map<?, ?>) whileProcessing.getBody().get("stats");
            assertEquals(10, ((Number) stats.get("eligible")).intValue());
            assertEquals(6, ((Number) stats.get("completed")).intValue());
            assertEquals(4, ((Number) stats.get("incomplete")).intValue());
            assertEquals(6, ((Number) stats.get("submitted")).intValue());
            assertEquals(2, ((Number) stats.get("graded")).intValue());
            assertEquals(0, new BigDecimal(stats.get("average").toString()).compareTo(new BigDecimal("8.50")));
            assertEquals(0, new BigDecimal(stats.get("max").toString()).compareTo(new BigDecimal("9.50")));
            assertEquals(0, new BigDecimal(stats.get("min").toString()).compareTo(new BigDecimal("7.50")));
        }

        // Once the 7th submission commits, completed & submitted increment 6 -> 7 while incomplete drops 4 -> 3.
        ResponseEntity<Map> seventhUpload = uploadSubmission(seventhToken, publishedAssignment.getId(),
                "%PDF-1.4\nsub-7".getBytes(), "sub-7.pdf");
        assertEquals(HttpStatus.CREATED, seventhUpload.getStatusCode());

        ResponseEntity<Map> afterCommit = getProgress(ownerToken, clazz.getId(), publishedAssignment.getId());
        assertEquals(HttpStatus.OK, afterCommit.getStatusCode());
        Map<?, ?> updatedStats = (Map<?, ?>) afterCommit.getBody().get("stats");
        assertEquals(10, ((Number) updatedStats.get("eligible")).intValue());
        assertEquals(7, ((Number) updatedStats.get("completed")).intValue());
        assertEquals(3, ((Number) updatedStats.get("incomplete")).intValue());
        assertEquals(7, ((Number) updatedStats.get("submitted")).intValue());
        assertEquals(2, ((Number) updatedStats.get("graded")).intValue());
        assertEquals(0, new BigDecimal(updatedStats.get("average").toString()).compareTo(new BigDecimal("8.50")));
    }

    @Test
    void tcLp0401AssignmentScoreStatsIncludeZeroExcludeUngradedAndMissingAndReturnNullWhenUnscored() {
        String studentCToken = register(Role.STUDENT, "Student Gamma");
        User studentC = fixtureUsers.get(fixtureUsers.size() - 1);
        register(Role.STUDENT, "Student Delta");
        User studentD = fixtureUsers.get(fixtureUsers.size() - 1);

        members.saveAndFlush(new ClassMember(clazz.getId(), studentC.getId(), deadline.minusSeconds(30)));
        members.saveAndFlush(new ClassMember(clazz.getId(), studentD.getId(), deadline.minusSeconds(20)));

        // Student A, B, C submit; Student D does not submit (will become MISSING after deadline).
        Long subAId = ((Number) uploadSubmission(studentAToken, publishedAssignment.getId(),
                "%PDF-1.4\nA".getBytes(), "a.pdf").getBody().get("id")).longValue();
        Long subBId = ((Number) uploadSubmission(studentBToken, publishedAssignment.getId(),
                "%PDF-1.4\nB".getBytes(), "b.pdf").getBody().get("id")).longValue();
        uploadSubmission(studentCToken, publishedAssignment.getId(), "%PDF-1.4\nC".getBytes(), "c.pdf");

        // Second published assignment has 1 ungraded submission and 0 graded submissions.
        Assignment unscoredAssignment = createPublishedAssignment(clazz.getId(), "LP04 Unscored Essay", deadline);
        uploadSubmission(studentAToken, unscoredAssignment.getId(), "%PDF-1.4\nunscored".getBytes(), "unscored.pdf");

        Instant pastDeadline = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE assignment SET deadline = ? WHERE id = ?", Timestamp.from(pastDeadline), publishedAssignment.getId());
        jdbc.update("UPDATE class_member SET joined_at = ? WHERE class_id = ?",
                Timestamp.from(pastDeadline.minusSeconds(120)), clazz.getId());

        Map[] teacherRows = listTeacherSubmissions(ownerToken, publishedAssignment.getId());
        String versionA = Arrays.stream(teacherRows)
                .filter(row -> subAId.equals(row.get("submissionId") == null ? null : ((Number) row.get("submissionId")).longValue()))
                .map(row -> (String) row.get("fileVersion")).findFirst().orElseThrow();
        String versionB = Arrays.stream(teacherRows)
                .filter(row -> subBId.equals(row.get("submissionId") == null ? null : ((Number) row.get("submissionId")).longValue()))
                .map(row -> (String) row.get("fileVersion")).findFirst().orElseThrow();

        assertEquals(HttpStatus.OK, gradeSubmission(ownerToken, subAId, versionA, BigDecimal.ZERO, "Zero score").getStatusCode());
        assertEquals(HttpStatus.OK, gradeSubmission(ownerToken, subBId, versionB, new BigDecimal("8.00"), "Eight score").getStatusCode());

        // Scored assignment: [0, 8] + 1 SUBMITTED ungraded + 1 MISSING -> average=4.00, max=8.00, min=0.00.
        ResponseEntity<Map> scoredRes = getProgress(ownerToken, clazz.getId(), publishedAssignment.getId());
        assertEquals(HttpStatus.OK, scoredRes.getStatusCode());
        Map<?, ?> stats = (Map<?, ?>) scoredRes.getBody().get("stats");
        assertEquals(4, ((Number) stats.get("eligible")).intValue());
        assertEquals(3, ((Number) stats.get("completed")).intValue());
        assertEquals(1, ((Number) stats.get("incomplete")).intValue());
        assertEquals(3, ((Number) stats.get("submitted")).intValue());
        assertEquals(2, ((Number) stats.get("graded")).intValue());
        assertEquals(0, new BigDecimal(stats.get("average").toString()).compareTo(new BigDecimal("4.00")));
        assertEquals(0, new BigDecimal(stats.get("max").toString()).compareTo(new BigDecimal("8.00")));
        assertEquals(0, new BigDecimal(stats.get("min").toString()).compareTo(new BigDecimal("0.00")));

        // Updating B's score 8 -> 0 must update stats immediately to 0.00 / 0.00 / 0.00.
        assertEquals(HttpStatus.OK, gradeSubmission(ownerToken, subBId, versionB, BigDecimal.ZERO, "Now zero").getStatusCode());
        Map<?, ?> regradedStats = (Map<?, ?>) getProgress(ownerToken, clazz.getId(), publishedAssignment.getId()).getBody().get("stats");
        assertEquals(0, new BigDecimal(regradedStats.get("average").toString()).compareTo(new BigDecimal("0.00")));
        assertEquals(0, new BigDecimal(regradedStats.get("max").toString()).compareTo(new BigDecimal("0.00")));
        assertEquals(0, new BigDecimal(regradedStats.get("min").toString()).compareTo(new BigDecimal("0.00")));

        // Unscored assignment: average/max/min must all be null (never 0).
        ResponseEntity<Map> unscoredRes = getProgress(ownerToken, clazz.getId(), unscoredAssignment.getId());
        assertEquals(HttpStatus.OK, unscoredRes.getStatusCode());
        Map<?, ?> unscoredStats = (Map<?, ?>) unscoredRes.getBody().get("stats");
        assertEquals(4, ((Number) unscoredStats.get("eligible")).intValue());
        assertEquals(1, ((Number) unscoredStats.get("completed")).intValue());
        assertEquals(3, ((Number) unscoredStats.get("incomplete")).intValue());
        assertEquals(1, ((Number) unscoredStats.get("submitted")).intValue());
        assertEquals(0, ((Number) unscoredStats.get("graded")).intValue());
        assertNull(unscoredStats.get("average"));
        assertNull(unscoredStats.get("max"));
        assertNull(unscoredStats.get("min"));
    }
}
