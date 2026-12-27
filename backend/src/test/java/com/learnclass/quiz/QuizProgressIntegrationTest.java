package com.learnclass.quiz;

import com.learnclass.classes.*;
import com.learnclass.user.*;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizProgressIntegrationTest {
    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassRepository classes;
    @Autowired ClassMemberRepository members;
    @Autowired QuizRepository quizzes;
    @Autowired QuizAttemptRepository attempts;
    @Autowired JdbcTemplate jdbc;
    @Autowired QuizProgressService progress;
    @Autowired QuestionRepository questions;
    @Autowired QuestionOptionRepository options;
    @Autowired QuizAnswerRepository answers;
    @Autowired QuizAttemptInFlightTracker inFlight;
    private final List<User> fixtureUsers = new ArrayList<>();
    private final List<Clazz> fixtureClasses = new ArrayList<>();
    private String ownerToken, otherToken, studentToken;
    private User owner, student;
    private Clazz clazz;
    private Quiz quiz;

    @BeforeEach void setUp() {
        ownerToken = register(Role.TEACHER); owner = fixtureUsers.get(0);
        otherToken = register(Role.TEACHER);
        studentToken = register(Role.STUDENT); student = fixtureUsers.get(2);
        clazz = newClass(owner);
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), Instant.now().minusSeconds(7200)));
        quiz = quizzes.saveAndFlush(new Quiz(clazz.getId(), "LP01 Quiz", null,
                Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.MICROS), 30, false, false));
        quiz.setStatus(QuizStatus.PUBLISHED); quiz = quizzes.saveAndFlush(quiz);
        Question question = questions.saveAndFlush(new Question(quiz.getId(), "LP01 question", 0));
        options.saveAllAndFlush(List.of(new QuestionOption(question.getId(), "A", true),
                new QuestionOption(question.getId(), "B", false), new QuestionOption(question.getId(), "C", false),
                new QuestionOption(question.getId(), "D", false)));
    }

    @AfterEach void tearDown() {
        for (Clazz fixture : fixtureClasses) {
            for (Quiz item : quizzes.findByClassIdOrderByCreatedAtDescIdDesc(fixture.getId())) {
                jdbc.update("DELETE FROM quiz_attempt WHERE quiz_id = ?", item.getId());
                quizzes.deleteById(item.getId());
            }
            members.deleteAll(members.findByClassIdOrderByJoinedAtAsc(fixture.getId()));
            classes.deleteById(fixture.getId());
        }
        users.deleteAll(fixtureUsers);
    }

    private String register(Role role) {
        String name = "lp" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        auth.register(new RegisterRequest(name, "secret123", "secret123", "LP01 tester", role.name()));
        fixtureUsers.add(users.findByUsername(name).orElseThrow());
        return auth.login(new LoginRequest(name, "secret123")).accessToken();
    }

    private Clazz newClass(User teacher) {
        Clazz item = classes.saveAndFlush(new Clazz("LP01 class", null,
                UUID.randomUUID().toString().substring(0, 6).toUpperCase(), teacher.getId()));
        fixtureClasses.add(item); return item;
    }

    private ResponseEntity<Map> get(String token, Long classId, Long quizId) {
        return getPath(token, "/classes/" + classId + "/progress?type=quiz&id=" + quizId);
    }

    private ResponseEntity<Map> getPath(String token, String path) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path,
                HttpMethod.GET, new HttpEntity<>(headers), Map.class);
    }

    @Test void onlyOwnerCanReadPublishedQuizProgressWithinTheSelectedClass() {
        for (String token : new String[]{null, otherToken, studentToken}) {
            var denied = get(token, clazz.getId(), quiz.getId());
            assertEquals(token == null ? HttpStatus.UNAUTHORIZED : HttpStatus.FORBIDDEN, denied.getStatusCode());
            assertFalse(denied.getBody().containsKey("students"));
            assertFalse(denied.getBody().containsKey("item"));
        }
        var allowed = get(ownerToken, clazz.getId(), quiz.getId());
        assertEquals(HttpStatus.OK, allowed.getStatusCode());
        assertEquals(quiz.getId(), ((Number) ((Map) allowed.getBody().get("item")).get("id")).longValue());
        assertEquals(HttpStatus.NOT_FOUND, get(ownerToken, clazz.getId(), Long.MAX_VALUE).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, get(ownerToken, Long.MAX_VALUE, quiz.getId()).getStatusCode());
        Clazz second = newClass(owner);
        assertEquals(HttpStatus.NOT_FOUND, get(ownerToken, second.getId(), quiz.getId()).getStatusCode());
        Quiz foreign = quizzes.saveAndFlush(new Quiz(newClass(fixtureUsers.get(1)).getId(), "Foreign private quiz",
                null, quiz.getDeadline(), 30, false, false));
        assertEquals(HttpStatus.NOT_FOUND, get(ownerToken, clazz.getId(), foreign.getId()).getStatusCode());
        quiz.setStatus(QuizStatus.DRAFT); quizzes.saveAndFlush(quiz);
        assertEquals(HttpStatus.NOT_FOUND, get(ownerToken, clazz.getId(), quiz.getId()).getStatusCode());
    }

    @Test void rosterUsesCurrentDeadlineIncludesBoundaryAndRemovesDepartedMembers() {
        Instant deadline = Instant.now().minusSeconds(600).truncatedTo(ChronoUnit.MICROS);
        quiz.setDeadline(deadline); quizzes.saveAndFlush(quiz);
        register(Role.STUDENT); User boundary = fixtureUsers.get(fixtureUsers.size() - 1);
        register(Role.STUDENT); User late = fixtureUsers.get(fixtureUsers.size() - 1);
        members.saveAndFlush(new ClassMember(clazz.getId(), boundary.getId(), deadline));
        ClassMember lateMember = members.saveAndFlush(new ClassMember(clazz.getId(), late.getId(), deadline.plus(1, ChronoUnit.MICROS)));
        var before = progress.getProgressAt(clazz.getId(), quiz.getId(), owner, Instant.now());
        assertEquals(List.of(student.getId(), boundary.getId()), before.students().stream().map(s -> s.studentId()).toList());
        // A valid zero-attempt reopening must recompute the roster using the new deadline.
        quiz.setDeadline(Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS)); quizzes.saveAndFlush(quiz);
        var reopened = progress.getProgressAt(clazz.getId(), quiz.getId(), owner, Instant.now());
        assertEquals(3, reopened.students().size());
        assertEquals(quiz.getDeadline(), reopened.item().deadline());
        members.delete(lateMember);
        assertEquals(2, progress.getProgressAt(clazz.getId(), quiz.getId(), owner, Instant.now()).students().size());
        members.deleteAll(members.findByClassIdOrderByJoinedAtAsc(clazz.getId()));
        assertTrue(progress.getProgressAt(clazz.getId(), quiz.getId(), owner, Instant.now()).students().isEmpty());
    }

    private User additionalMember() {
        register(Role.STUDENT);
        User member = fixtureUsers.get(fixtureUsers.size() - 1);
        members.saveAndFlush(new ClassMember(clazz.getId(), member.getId(), Instant.now().minusSeconds(7200)));
        return member;
    }

    private QuizAttempt openAttempt(User member, Instant end) {
        return attempts.saveAndFlush(new QuizAttempt(quiz.getId(), member.getId(), end.minusSeconds(600), end, "[]"));
    }

    private void correctAnswer(QuizAttempt attempt) {
        Question question = questions.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId()).get(0);
        Long correct = options.findByQuestionIdOrderByIdAsc(question.getId()).stream()
                .filter(QuestionOption::isCorrect).findFirst().orElseThrow().getId();
        answers.saveAndFlush(new QuizAnswer(attempt.getId(), question.getId(), correct, attempt.getStartTime()));
    }

    @Test void mapsFourStatesAndKeepsPendingAutoCollectionInProgressThenFinalizesSavedAnswers() {
        Instant deadline = quiz.getDeadline();
        User working = additionalMember(), submitted = additionalMember();
        QuizAttempt open = openAttempt(working, deadline); correctAnswer(open);
        QuizAttempt done = openAttempt(submitted, deadline);
        done.setStatus(QuizAttemptStatus.SUBMITTED); done.setScore(new BigDecimal("0.00"));
        done.setSubmitTime(deadline.minusSeconds(30)); attempts.saveAndFlush(done);
        var before = progress.getProgressAt(clazz.getId(), quiz.getId(), owner, deadline);
        assertEquals(List.of("NOT_STARTED", "IN_PROGRESS", "SUBMITTED"), before.students().stream().map(s -> s.status()).toList());
        assertNull(before.students().get(0).score());
        assertNull(before.students().get(1).score());
        assertEquals(new BigDecimal("0.00"), before.students().get(2).score());
        try (var handle = inFlight.track(open.getId(), deadline)) {
            handle.bindQuizId(quiz.getId());
            var grace = progress.getProgressAt(clazz.getId(), quiz.getId(), owner, deadline.plusSeconds(5));
            assertEquals(List.of("EXPIRED", "IN_PROGRESS", "SUBMITTED"), grace.students().stream().map(s -> s.status()).toList());
            var pending = progress.getProgressAt(clazz.getId(), quiz.getId(), owner, deadline.plusSeconds(6));
            assertEquals("IN_PROGRESS", pending.students().get(1).status());
            assertNull(pending.students().get(1).score());
        }
        var finalized = progress.getProgressAt(clazz.getId(), quiz.getId(), owner, deadline.plusSeconds(6));
        var row = finalized.students().get(1);
        assertEquals("SUBMITTED", row.status());
        assertEquals(new BigDecimal("10.00"), row.score());
        assertEquals(deadline, row.submittedAt());
        assertEquals(QuizAttemptStatus.SUBMITTED, attempts.findById(open.getId()).orElseThrow().getStatus());
        assertEquals(done.getSubmitTime(), attempts.findById(done.getId()).orElseThrow().getSubmitTime());
    }

    @Test void teacherHttpReadAutoSubmitsExpiredAttemptAndNeverLeaksAnswersOrCredentials() {
        Instant past = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
        quiz.setDeadline(past); quizzes.saveAndFlush(quiz);
        QuizAttempt attempt = openAttempt(student, past); correctAnswer(attempt);
        var result = get(ownerToken, clazz.getId(), quiz.getId());
        assertEquals(HttpStatus.OK, result.getStatusCode());
        Map row = (Map) ((List) result.getBody().get("students")).get(0);
        assertEquals("SUBMITTED", row.get("status"));
        assertEquals(10.0, ((Number) row.get("score")).doubleValue());
        assertEquals(past, Instant.parse((String) row.get("submittedAt")));
        String body = result.getBody().toString();
        for (String secret : List.of("password", "presentationOrder", "correctOption", "LP01 question")) {
            assertFalse(body.contains(secret));
        }
    }

    @Test void invalidProgressSelectionReturns400InsteadOf500() {
        for (String query : List.of("?type=quiz", "?id=" + quiz.getId(), "?type=unknown&id=" + quiz.getId(),
                "?type=quiz&id=bad")) {
            assertEquals(HttpStatus.BAD_REQUEST, getPath(ownerToken, "/classes/" + clazz.getId() + "/progress" + query).getStatusCode());
        }
    }

    @Test void tcLp0301QuizCompletionStatsExcludeLateJoinersAndInProgressAttempts() {
        Instant deadline = quiz.getDeadline();
        // setUp already enrolled 1 eligible student; add 9 more eligible (last at exact boundary) + 1 late (+1us).
        List<User> eligibleStudents = new ArrayList<>();
        eligibleStudents.add(student);
        for (int i = 0; i < 9; i++) {
            register(Role.STUDENT);
            User u = fixtureUsers.get(fixtureUsers.size() - 1);
            Instant joinedAt = (i == 8) ? deadline : deadline.minusSeconds(3600L - i);
            members.saveAndFlush(new ClassMember(clazz.getId(), u.getId(), joinedAt));
            eligibleStudents.add(u);
        }
        register(Role.STUDENT);
        User lateStudent = fixtureUsers.get(fixtureUsers.size() - 1);
        members.saveAndFlush(new ClassMember(clazz.getId(), lateStudent.getId(), deadline.plus(1, ChronoUnit.MICROS)));

        // 6 SUBMITTED attempts + 1 IN_PROGRESS attempt + 3 NOT_STARTED.
        for (int i = 0; i < 6; i++) {
            QuizAttempt done = openAttempt(eligibleStudents.get(i), deadline);
            done.setStatus(QuizAttemptStatus.SUBMITTED);
            done.setScore(new BigDecimal("8.00"));
            done.setSubmitTime(deadline.minusSeconds(60));
            attempts.saveAndFlush(done);
        }
        openAttempt(eligibleStudents.get(6), deadline); // remains IN_PROGRESS

        ResponseEntity<Map> res = get(ownerToken, clazz.getId(), quiz.getId());
        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(10, ((List<?>) res.getBody().get("students")).size());
        Map<?, ?> stats = (Map<?, ?>) res.getBody().get("stats");
        assertNotNull(stats);
        assertEquals(10, ((Number) stats.get("eligible")).intValue());
        assertEquals(6, ((Number) stats.get("completed")).intValue());
        assertEquals(4, ((Number) stats.get("incomplete")).intValue());
        assertNull(stats.get("submitted"));
        assertNull(stats.get("graded"));
        assertEquals(0, new BigDecimal(stats.get("average").toString()).compareTo(new BigDecimal("8.00")));
        assertEquals(0, new BigDecimal(stats.get("max").toString()).compareTo(new BigDecimal("8.00")));
        assertEquals(0, new BigDecimal(stats.get("min").toString()).compareTo(new BigDecimal("8.00")));
    }

    @Test void tcLp0402QuizScoreStatsUseHalfUpIncludeZeroExcludeNonSubmittedAndReturnNullWhenEmpty() {
        Instant deadline = quiz.getDeadline();
        User s2 = additionalMember();
        User s3 = additionalMember();
        User s4 = additionalMember();

        // student -> SUBMITTED 0.00; s2 -> SUBMITTED 6.67; s3 -> IN_PROGRESS; s4 -> NOT_STARTED
        QuizAttempt a1 = openAttempt(student, deadline);
        a1.setStatus(QuizAttemptStatus.SUBMITTED);
        a1.setScore(new BigDecimal("0.00"));
        a1.setSubmitTime(deadline.minusSeconds(120));
        attempts.saveAndFlush(a1);

        QuizAttempt a2 = openAttempt(s2, deadline);
        a2.setStatus(QuizAttemptStatus.SUBMITTED);
        a2.setScore(new BigDecimal("6.67"));
        a2.setSubmitTime(deadline.minusSeconds(90));
        attempts.saveAndFlush(a2);

        openAttempt(s3, deadline); // IN_PROGRESS (must not enter denominator)

        ResponseEntity<Map> res = get(ownerToken, clazz.getId(), quiz.getId());
        assertEquals(HttpStatus.OK, res.getStatusCode());
        Map<?, ?> stats = (Map<?, ?>) res.getBody().get("stats");
        assertEquals(4, ((Number) stats.get("eligible")).intValue());
        assertEquals(2, ((Number) stats.get("completed")).intValue());
        assertEquals(2, ((Number) stats.get("incomplete")).intValue());
        assertNull(stats.get("submitted"));
        assertNull(stats.get("graded"));
        assertEquals(0, new BigDecimal(stats.get("average").toString()).compareTo(new BigDecimal("3.34")));
        assertEquals(0, new BigDecimal(stats.get("max").toString()).compareTo(new BigDecimal("6.67")));
        assertEquals(0, new BigDecimal(stats.get("min").toString()).compareTo(new BigDecimal("0.00")));

        // Second published quiz with 0 submitted attempts -> average/max/min must all be null.
        Quiz emptyQuiz = quizzes.saveAndFlush(new Quiz(clazz.getId(), "LP04 Empty Scores Quiz", null,
                deadline, 30, false, false));
        emptyQuiz.setStatus(QuizStatus.PUBLISHED);
        emptyQuiz = quizzes.saveAndFlush(emptyQuiz);
        attempts.saveAndFlush(new QuizAttempt(emptyQuiz.getId(), s3.getId(), deadline.minusSeconds(300), deadline, "[]"));

        ResponseEntity<Map> unscoredRes = get(ownerToken, clazz.getId(), emptyQuiz.getId());
        assertEquals(HttpStatus.OK, unscoredRes.getStatusCode());
        Map<?, ?> unscoredStats = (Map<?, ?>) unscoredRes.getBody().get("stats");
        assertEquals(4, ((Number) unscoredStats.get("eligible")).intValue());
        assertEquals(0, ((Number) unscoredStats.get("completed")).intValue());
        assertEquals(4, ((Number) unscoredStats.get("incomplete")).intValue());
        assertNull(unscoredStats.get("submitted"));
        assertNull(unscoredStats.get("graded"));
        assertNull(unscoredStats.get("average"));
        assertNull(unscoredStats.get("max"));
        assertNull(unscoredStats.get("min"));
    }
}
