package com.learnclass.quiz;

import com.learnclass.classes.*;
import com.learnclass.quiz.dto.CreateQuizRequest;
import com.learnclass.user.*;
import com.learnclass.user.dto.LoginRequest;
import com.learnclass.user.dto.RegisterRequest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizEditIntegrationTest {
    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;
    @Autowired AuthService auth;
    @Autowired UserRepository users;
    @Autowired ClassRepository classes;
    @Autowired ClassMemberRepository members;
    @SpyBean QuizRepository quizzes;
    @SpyBean QuizAttemptRepository attempts;
    @Autowired QuestionRepository questions;
    @Autowired QuestionOptionRepository options;
    @Autowired JdbcTemplate jdbc;
    @Autowired QuizResultService results;
    @Autowired org.springframework.transaction.support.TransactionTemplate transactions;
    @PersistenceContext EntityManager em;
    private final List<User> fixtureUsers = new ArrayList<>();
    private String ownerToken, otherToken, studentToken;
    private User owner, student;
    private Clazz clazz;

    @BeforeEach void setUp() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        ownerToken = register("qeo" + suffix, Role.TEACHER);
        owner = fixtureUsers.get(0);
        otherToken = register("qet" + suffix, Role.TEACHER);
        studentToken = register("qes" + suffix, Role.STUDENT);
        student = fixtureUsers.get(2);
        clazz = classes.saveAndFlush(new Clazz("QZ11 review", null, suffix.substring(0, 6).toUpperCase(), owner.getId()));
        members.saveAndFlush(new ClassMember(clazz.getId(), student.getId(), Instant.now().minusSeconds(7200)));
    }

    @AfterEach void tearDown() {
        reset(quizzes, attempts);
        if (clazz != null) {
            for (Quiz quiz : quizzes.findByClassIdOrderByCreatedAtDescIdDesc(clazz.getId())) {
                jdbc.update("DELETE FROM quiz_attempt WHERE quiz_id = ?", quiz.getId());
                quizzes.deleteById(quiz.getId());
            }
            members.deleteAll(members.findByClassIdOrderByJoinedAtAsc(clazz.getId()));
            classes.deleteById(clazz.getId());
        }
        users.deleteAll(fixtureUsers);
        fixtureUsers.clear();
    }

    private String register(String name, Role role) {
        auth.register(new RegisterRequest(name, "secret123", "secret123", "QZ11 tester", role.name()));
        fixtureUsers.add(users.findByUsername(name).orElseThrow());
        return auth.login(new LoginRequest(name, "secret123")).accessToken();
    }

    private Quiz quiz(Instant deadline) {
        Quiz quiz = new Quiz(clazz.getId(), "Original Quiz", "Original description", deadline, 30, false, false);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz = quizzes.saveAndFlush(quiz);
        Question question = questions.saveAndFlush(new Question(quiz.getId(), "Original question", 0));
        options.saveAllAndFlush(List.of(new QuestionOption(question.getId(), "A", true),
                new QuestionOption(question.getId(), "B", false), new QuestionOption(question.getId(), "C", false),
                new QuestionOption(question.getId(), "D", false)));
        return quiz;
    }

    private <T> ResponseEntity<T> request(HttpMethod method, String path, String token, Object body, Class<T> type) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) headers.setBearerAuth(token);
        return rest.exchange("http://localhost:" + port + "/api/v1" + path, method, new HttpEntity<>(body, headers), type);
    }

    private Object questionBody() {
        return Map.of("questions", List.of(Map.of("content", "Updated question", "options", List.of(
                Map.of("content", "A", "isCorrect", false), Map.of("content", "B", "isCorrect", true),
                Map.of("content", "C", "isCorrect", false), Map.of("content", "D", "isCorrect", false)))));
    }

    @Test void fractionalTimeLimitCannotMutatePublishedOrLockedQuiz() {
        Quiz quiz = quiz(Instant.now().plusSeconds(600));
        String path = "/quizzes/" + quiz.getId();
        for (boolean started : List.of(false, true)) {
            if (started) {
                assertTrue(request(HttpMethod.POST, path + "/attempts", studentToken, null, Map.class)
                        .getStatusCode().is2xxSuccessful());
            }
            var invalid = Map.of("title", "Must not save fractional limit",
                    "deadline", quiz.getDeadline().toString(), "timeLimit", new BigDecimal("30.9"),
                    "shuffleQuestions", false, "shuffleOptions", false);
            assertEquals(HttpStatus.BAD_REQUEST,
                    request(HttpMethod.PUT, path, ownerToken, invalid, Map.class).getStatusCode());
            Quiz unchanged = quizzes.findById(quiz.getId()).orElseThrow();
            assertEquals("Original Quiz", unchanged.getTitle());
            assertEquals(30, unchanged.getTimeLimit());
        }
    }

    @Test void fractionalTimeLimitCannotCreateQuiz() {
        for (String limit : List.of("1.9", "180.9")) {
            var invalid = Map.of("title", "Invalid fractional limit", "timeLimit", new BigDecimal(limit));
            assertEquals(HttpStatus.BAD_REQUEST, request(HttpMethod.POST,
                    "/classes/" + clazz.getId() + "/quizzes", ownerToken, invalid, Map.class).getStatusCode());
            assertEquals(0, quizzes.countByClassId(clazz.getId()));
        }
    }

    @Test void zeroAttemptsAllowsEditingExpiredPublishedQuizAndDeletingChildren() {
        Instant old = Instant.now().minusSeconds(600).truncatedTo(ChronoUnit.MICROS);
        Quiz quiz = quiz(old);
        var edited = request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                new CreateQuizRequest("Corrected Quiz", "Updated description", old, 15, true, true), Map.class);
        assertEquals(HttpStatus.OK, edited.getStatusCode());
        assertEquals(false, edited.getBody().get("isLocked"));
        assertEquals(15, edited.getBody().get("timeLimit"));
        assertEquals(HttpStatus.OK, request(HttpMethod.PUT, "/quizzes/" + quiz.getId() + "/questions", ownerToken,
                questionBody(), List.class).getStatusCode());
        var ids = questions.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId()).stream().map(Question::getId).toList();
        assertFalse(options.findByQuestionIdInOrderByIdAsc(ids).isEmpty());
        assertEquals(HttpStatus.NO_CONTENT, request(HttpMethod.DELETE, "/quizzes/" + quiz.getId(), ownerToken, null, Void.class).getStatusCode());
        assertFalse(quizzes.existsById(quiz.getId()));
        assertTrue(questions.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId()).isEmpty());
        assertTrue(options.findByQuestionIdInOrderByIdAsc(ids).isEmpty());
        assertEquals(HttpStatus.NOT_FOUND, request(HttpMethod.GET, "/quizzes/" + quiz.getId(), ownerToken, null, Map.class).getStatusCode());
        Quiz draft = quizzes.saveAndFlush(new Quiz(clazz.getId(), "Draft Quiz", null, null, null, false, false));
        assertEquals(HttpStatus.NO_CONTENT, request(HttpMethod.DELETE, "/quizzes/" + draft.getId(), ownerToken, null, Void.class).getStatusCode());
    }

    /** KT-006 (D1): Quiz đã giao, 0 Attempt chỉ được giữ hạn cũ hoặc chọn hạn tương lai. */
    @Test void publishedQuizWithoutAttemptsRejectsAnotherPastDeadlineAndKeepsData() {
        for (Instant current : List.of(Instant.now().plusSeconds(600), Instant.now().minusSeconds(600))) {
            Quiz quiz = quiz(current.truncatedTo(ChronoUnit.MICROS));
            for (Instant past : List.of(Instant.now().minusSeconds(86_400), Instant.now().minusMillis(1),
                    quiz.getDeadline().isBefore(Instant.now()) ? quiz.getDeadline().plusSeconds(60) : Instant.EPOCH)) {
                var rejected = request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                        new CreateQuizRequest("Must not save", "Must not save", past, 15, true, true), Map.class);
                assertEquals(HttpStatus.BAD_REQUEST, rejected.getStatusCode(), "deadline " + past);
                assertEquals("VALIDATION_ERROR", rejected.getBody().get("errorCode"));
                assertEquals(Set.of("deadline"), ((Map) rejected.getBody().get("fieldErrors")).keySet());
                Quiz unchanged = quizzes.findById(quiz.getId()).orElseThrow();
                assertEquals("Original Quiz", unchanged.getTitle());
                assertEquals(quiz.getDeadline(), unchanged.getDeadline());
                assertEquals(30, unchanged.getTimeLimit());
            }
        }
    }

    @Test void expiredPublishedQuizKeepsOldDeadlineEvenWithExtraSubMicrosecondDigits() {
        Quiz quiz = quiz(Instant.now().minusSeconds(600).truncatedTo(ChronoUnit.MICROS));
        var edited = request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                new CreateQuizRequest("Corrected title", null, quiz.getDeadline().plusNanos(999), 30, false, false), Map.class);
        assertEquals(HttpStatus.OK, edited.getStatusCode());
        assertEquals(quiz.getDeadline(), quizzes.findById(quiz.getId()).orElseThrow().getDeadline());
    }

    @Test void draftMayStillStoreAPastDeadlineUntilItIsPublished() {
        Quiz draft = quizzes.saveAndFlush(new Quiz(clazz.getId(), "Draft Quiz", null, null, 30, false, false));
        assertEquals(HttpStatus.OK, request(HttpMethod.PUT, "/quizzes/" + draft.getId(), ownerToken,
                new CreateQuizRequest("Draft Quiz", null, Instant.now().minusSeconds(60), 30, false, false), Map.class).getStatusCode());
    }

    @Test void onlyOwnerCanEditAndAttemptsLockStructureAndDeletionButAllowTitle() {
        Quiz quiz = quiz(Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS));
        String path = "/quizzes/" + quiz.getId();
        for (String token : new String[]{null, otherToken, studentToken}) {
            HttpStatus expected = token == null ? HttpStatus.UNAUTHORIZED : HttpStatus.FORBIDDEN;
            assertEquals(expected, request(HttpMethod.PUT, path, token,
                    new CreateQuizRequest("Denied Quiz", null, quiz.getDeadline(), 30, false, false), Map.class).getStatusCode());
            assertEquals(expected, request(HttpMethod.DELETE, path, token, null, Map.class).getStatusCode());
        }
        Map started = request(HttpMethod.POST, path + "/attempts", studentToken, null, Map.class).getBody();
        long attemptId = ((Number) started.get("id")).longValue();
        String presentation = attempts.findById(attemptId).orElseThrow().getPresentationOrder();
        var allowed = request(HttpMethod.PUT, path, ownerToken,
                new CreateQuizRequest("Corrected title", "Corrected description", null, null, null, null), Map.class);
        assertEquals(HttpStatus.OK, allowed.getStatusCode());
        assertEquals(true, allowed.getBody().get("isLocked"));
        assertEquals(1, ((Number) allowed.getBody().get("attemptCount")).intValue());
        for (var invalid : List.of(
                new CreateQuizRequest("Denied Quiz", null, quiz.getDeadline(), 31, false, false),
                new CreateQuizRequest("Denied Quiz", null, quiz.getDeadline(), 30, true, false),
                new CreateQuizRequest("Denied Quiz", null, quiz.getDeadline(), 30, false, true))) {
            assertEquals(HttpStatus.CONFLICT, request(HttpMethod.PUT, path, ownerToken, invalid, Map.class).getStatusCode());
        }
        assertEquals(HttpStatus.CONFLICT, request(HttpMethod.PUT, path + "/questions", ownerToken, questionBody(), Map.class).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, request(HttpMethod.DELETE, path, ownerToken, null, Map.class).getStatusCode());
        assertEquals("Corrected title", quizzes.findById(quiz.getId()).orElseThrow().getTitle());
        assertEquals("Original question", questions.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId()).get(0).getContent());
        assertEquals(presentation, attempts.findById(attemptId).orElseThrow().getPresentationOrder());
    }

    private void awaitQuizLockWaits(int expected) throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (System.nanoTime() < until) {
            int waiting = jdbc.queryForObject("SELECT count(*) FROM pg_stat_activity WHERE datname = current_database() "
                    + "AND pid <> pg_backend_pid() AND wait_event_type = 'Lock' AND query ILIKE '%quiz%'", Integer.class);
            if (waiting >= expected) return;
            Thread.sleep(25);
        }
        fail("Competing request did not reach the Quiz lock");
    }

    @Test void firstAttemptCommitWinsAgainstStructureEditAndDelete() throws Exception {
        Quiz quiz = quiz(Instant.now().plusSeconds(600));
        CountDownLatch starting = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> {
            starting.countDown(); assertTrue(proceed.await(15, TimeUnit.SECONDS));
            QuizAttempt attempt = invocation.getArgument(0);
            em.persist(attempt); em.flush(); return attempt;
        }).when(attempts).saveAndFlush(any(QuizAttempt.class));
        ExecutorService pool = Executors.newFixedThreadPool(3);
        try {
            Future<ResponseEntity<Map>> start = pool.submit(() -> request(HttpMethod.POST, "/quizzes/" + quiz.getId() + "/attempts", studentToken, null, Map.class));
            assertTrue(starting.await(10, TimeUnit.SECONDS));
            Future<ResponseEntity<Map>> edit = pool.submit(() -> request(HttpMethod.PUT, "/quizzes/" + quiz.getId() + "/questions", ownerToken, questionBody(), Map.class));
            Future<ResponseEntity<Map>> delete = pool.submit(() -> request(HttpMethod.DELETE, "/quizzes/" + quiz.getId(), ownerToken, null, Map.class));
            awaitQuizLockWaits(2);
            proceed.countDown();
            assertEquals(HttpStatus.OK, start.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals(HttpStatus.CONFLICT, edit.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals(HttpStatus.CONFLICT, delete.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals(1, attempts.countByQuizId(quiz.getId()));
            assertEquals("Original question", questions.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId()).get(0).getContent());
        } finally { proceed.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS)); }
    }

    @Test void deletionCommitWinsAgainstStartWithoutOrphanAttempt() throws Exception {
        Quiz quiz = quiz(Instant.now().plusSeconds(600));
        CountDownLatch deleting = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> {
            deleting.countDown(); assertTrue(proceed.await(15, TimeUnit.SECONDS));
            em.flush(); return null;
        }).when(quizzes).flush();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Void>> delete = pool.submit(() -> request(HttpMethod.DELETE, "/quizzes/" + quiz.getId(), ownerToken, null, Void.class));
            assertTrue(deleting.await(10, TimeUnit.SECONDS));
            Future<ResponseEntity<Map>> start = pool.submit(() -> request(HttpMethod.POST, "/quizzes/" + quiz.getId() + "/attempts", studentToken, null, Map.class));
            awaitQuizLockWaits(1);
            proceed.countDown();
            assertEquals(HttpStatus.NO_CONTENT, delete.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals(HttpStatus.NOT_FOUND, start.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals(0, attempts.countByQuizId(quiz.getId()));
        } finally { proceed.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS)); }
    }

    @Test void deadlineCannotBeShortenedOrExtendedAfterClosingButTitleRemainsEditable() {
        Instant deadline = Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS);
        Quiz quiz = quiz(deadline);
        String path = "/quizzes/" + quiz.getId();
        assertEquals(HttpStatus.OK, request(HttpMethod.POST, path + "/attempts", studentToken, null, Map.class).getStatusCode());
        var shortened = request(HttpMethod.PUT, path, ownerToken,
                new CreateQuizRequest("Must not save", null, deadline.minusSeconds(60), 30, false, false), Map.class);
        assertEquals(HttpStatus.CONFLICT, shortened.getStatusCode());
        assertEquals("QUIZ_DEADLINE_NOT_EXTENDED", shortened.getBody().get("errorCode"));
        assertEquals(deadline, quizzes.findById(quiz.getId()).orElseThrow().getDeadline());
        Instant past = Instant.now().minusSeconds(1).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE quiz SET deadline = ? WHERE id = ?", java.sql.Timestamp.from(past), quiz.getId());
        var closed = request(HttpMethod.PUT, path, ownerToken,
                new CreateQuizRequest("Must not save", null, deadline.plusSeconds(60), 30, false, false), Map.class);
        assertEquals(HttpStatus.CONFLICT, closed.getStatusCode());
        assertEquals("QUIZ_DEADLINE_CLOSED", closed.getBody().get("errorCode"));
        assertEquals("Original Quiz", quizzes.findById(quiz.getId()).orElseThrow().getTitle());
        assertEquals(past, quizzes.findById(quiz.getId()).orElseThrow().getDeadline());
        assertEquals(HttpStatus.OK, request(HttpMethod.PUT, path, ownerToken,
                new CreateQuizRequest("Corrected closed Quiz", "Updated description", null, null, null, null), Map.class).getStatusCode());
    }

    private String additionalStudent() {
        String token = register("qen" + UUID.randomUUID().toString().replace("-", "").substring(0, 10), Role.STUDENT);
        User user = fixtureUsers.get(fixtureUsers.size() - 1);
        members.saveAndFlush(new ClassMember(clazz.getId(), user.getId(), Instant.now().minusSeconds(7200)));
        return token;
    }

    private long start(Quiz quiz, String token) {
        ResponseEntity<Map> response = request(HttpMethod.POST, "/quizzes/" + quiz.getId() + "/attempts", token, null, Map.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        return ((Number) response.getBody().get("id")).longValue();
    }

    private Object submissionBody(Quiz quiz) {
        Question question = questions.findByQuizIdOrderByOrderIndexAscIdAsc(quiz.getId()).get(0);
        QuestionOption correct = options.findByQuestionIdOrderByIdAsc(question.getId()).stream()
                .filter(QuestionOption::isCorrect).findFirst().orElseThrow();
        return Map.of("answers", List.of(Map.of("questionId", question.getId(), "optionId", correct.getId())));
    }

    @Test void extensionUpdatesOnlyOpenAttemptsWithinTheirOriginalTimeLimit() {
        Quiz quiz = quiz(Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS));
        long first = start(quiz, studentToken);
        String secondToken = additionalStudent();
        long second = start(quiz, secondToken);
        String submittedToken = additionalStudent();
        long submitted = start(quiz, submittedToken);
        assertEquals(HttpStatus.OK, request(HttpMethod.POST, "/attempts/" + submitted + "/submit", submittedToken,
                submissionBody(quiz), Map.class).getStatusCode());
        QuizAttempt before = attempts.findById(submitted).orElseThrow();
        Instant olderStart = attempts.findById(second).orElseThrow().getStartTime().minusSeconds(25 * 60);
        Instant capped = olderStart.plusSeconds(30 * 60);
        jdbc.update("UPDATE quiz_attempt SET start_time = ?, effective_end_time = ? WHERE id = ?",
                java.sql.Timestamp.from(olderStart), java.sql.Timestamp.from(capped), second);
        Instant extended = quiz.getDeadline().plusSeconds(30 * 60);
        assertEquals(HttpStatus.OK, request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                new CreateQuizRequest("Extended Quiz", "Updated description", extended, 30, false, false), Map.class).getStatusCode());
        QuizAttempt firstAfter = attempts.findById(first).orElseThrow();
        assertEquals(firstAfter.getStartTime().plusSeconds(30 * 60), firstAfter.getEffectiveEndTime());
        assertEquals(capped, attempts.findById(second).orElseThrow().getEffectiveEndTime());
        QuizAttempt after = attempts.findById(submitted).orElseThrow();
        assertEquals(QuizAttemptStatus.SUBMITTED, after.getStatus());
        assertEquals(before.getEffectiveEndTime(), after.getEffectiveEndTime());
        assertEquals(before.getStartTime(), after.getStartTime());
        assertEquals(before.getSubmitTime(), after.getSubmitTime());
        assertEquals(before.getScore(), after.getScore());
        assertEquals(before.getPresentationOrder(), after.getPresentationOrder());
        Map resumed = request(HttpMethod.POST, "/quizzes/" + quiz.getId() + "/attempts", studentToken, null, Map.class).getBody();
        assertEquals(first, ((Number) resumed.get("id")).longValue());
        assertEquals(firstAfter.getEffectiveEndTime(), Instant.parse((String) resumed.get("effectiveEndTime")));
        assertEquals(HttpStatus.CONFLICT, request(HttpMethod.POST, "/quizzes/" + quiz.getId() + "/attempts", submittedToken, null, Map.class).getStatusCode());
    }

    @Test void createdDeadlineMatchesPersistedValueAtSubMicrosecondInputPrecision() {
        Instant preciseDeadline = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.SECONDS).plusNanos(123456789);
        var created = request(HttpMethod.POST, "/classes/" + clazz.getId() + "/quizzes", ownerToken,
                new CreateQuizRequest("Precise draft", null, preciseDeadline, 30, false, false), Map.class);
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        long id = ((Number) created.getBody().get("id")).longValue();
        assertEquals(Instant.parse((String) created.getBody().get("deadline")), quizzes.findById(id).orElseThrow().getDeadline());
    }

    @Test void extensionWaitingOnAttemptLockCannotReopenAfterOldDeadline() throws Exception {
        Instant deadline = Instant.now().plusSeconds(10).truncatedTo(ChronoUnit.MICROS);
        Quiz quiz = quiz(deadline);
        long attemptId = start(quiz, studentToken);
        CountDownLatch locked = new CountDownLatch(1), release = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<?> holder = pool.submit(() -> transactions.execute(status -> {
                attempts.lockById(attemptId).orElseThrow();
                locked.countDown();
                try { assertTrue(release.await(20, TimeUnit.SECONDS)); }
                catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new IllegalStateException(ex); }
                return null;
            }));
            assertTrue(locked.await(10, TimeUnit.SECONDS));
            Future<ResponseEntity<Map>> extension = pool.submit(() -> request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                    new CreateQuizRequest("Must not reopen", null, deadline.plusSeconds(600), 30, false, false), Map.class));
            awaitQuizLockWaits(1);
            assertFalse(extension.isDone());
            while (!Instant.now().isAfter(deadline)) Thread.sleep(20);
            release.countDown();
            holder.get(10, TimeUnit.SECONDS);
            var rejected = extension.get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.CONFLICT, rejected.getStatusCode());
            assertEquals("QUIZ_DEADLINE_CLOSED", rejected.getBody().get("errorCode"));
            assertEquals(deadline, quizzes.findById(quiz.getId()).orElseThrow().getDeadline());
            assertEquals(deadline, attempts.findById(attemptId).orElseThrow().getEffectiveEndTime());
        } finally { release.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS)); }
    }

    @Test void returnedDeadlineCanBeReusedAfterFirstAttemptWithoutFalseShorteningConflict() {
        Quiz quiz = quiz(Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS));
        Instant preciseDeadline = Instant.now().plusSeconds(3600).truncatedTo(ChronoUnit.SECONDS).plusNanos(123456789);
        var edited = request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                new CreateQuizRequest("Precise deadline", null, preciseDeadline, 30, false, false), Map.class);
        assertEquals(HttpStatus.OK, edited.getStatusCode());
        Instant returnedDeadline = Instant.parse((String) edited.getBody().get("deadline"));
        start(quiz, studentToken);
        var titleOnly = request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                new CreateQuizRequest("Title correction", null, returnedDeadline, 30, false, false), Map.class);
        assertEquals(HttpStatus.OK, titleOnly.getStatusCode(), "Reusing the deadline returned by the server must not look like shortening");
        assertEquals(returnedDeadline, quizzes.findById(quiz.getId()).orElseThrow().getDeadline());
    }

    @Test void failedExtensionRollsBackQuizAndAttemptTimesTogether() {
        Quiz quiz = quiz(Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS));
        long attemptId = start(quiz, studentToken);
        Instant oldEnd = attempts.findById(attemptId).orElseThrow().getEffectiveEndTime();
        doThrow(new DataIntegrityViolationException("simulated QZ11 extension failure")).when(quizzes).saveAndFlush(any(Quiz.class));
        assertEquals(HttpStatus.CONFLICT, request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                new CreateQuizRequest("Must roll back", null, quiz.getDeadline().plusSeconds(300), 30, false, false), Map.class).getStatusCode());
        assertEquals(quiz.getDeadline(), quizzes.findById(quiz.getId()).orElseThrow().getDeadline());
        assertEquals("Original Quiz", quizzes.findById(quiz.getId()).orElseThrow().getTitle());
        assertEquals(oldEnd, attempts.findById(attemptId).orElseThrow().getEffectiveEndTime());
    }

    @Test void reopeningUnattemptedExpiredQuizRecomputesLateStudentEligibility() {
        Quiz quiz = quiz(Instant.now().minusSeconds(600).truncatedTo(ChronoUnit.MICROS));
        String lateToken = register("qel" + UUID.randomUUID().toString().replace("-", "").substring(0, 10), Role.STUDENT);
        User late = fixtureUsers.get(fixtureUsers.size() - 1);
        members.saveAndFlush(new ClassMember(clazz.getId(), late.getId(), Instant.now()));
        String path = "/quizzes/" + quiz.getId();
        List<Map> before = request(HttpMethod.GET, "/classes/" + clazz.getId() + "/quizzes", lateToken, null, List.class).getBody();
        assertTrue(before.isEmpty());
        var denied = request(HttpMethod.GET, path, lateToken, null, Map.class);
        assertEquals(HttpStatus.FORBIDDEN, denied.getStatusCode());
        assertEquals("QUIZ_NOT_ELIGIBLE", denied.getBody().get("errorCode"));
        Instant reopened = Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS);
        assertEquals(HttpStatus.OK, request(HttpMethod.PUT, path, ownerToken,
                new CreateQuizRequest("Reopened Quiz", null, reopened, 30, false, false), Map.class).getStatusCode());
        List<Map> after = request(HttpMethod.GET, "/classes/" + clazz.getId() + "/quizzes", lateToken, null, List.class).getBody();
        assertEquals(List.of(quiz.getId()), after.stream().map(q -> ((Number) q.get("id")).longValue()).toList());
        assertEquals(HttpStatus.OK, request(HttpMethod.GET, path, lateToken, null, Map.class).getStatusCode());
        long attemptId = start(quiz, lateToken);
        assertEquals(reopened, attempts.findById(attemptId).orElseThrow().getEffectiveEndTime());
    }

    @Test void submittedResultUnlockUsesExtendedCurrentDeadline() {
        Instant oldDeadline = Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS);
        Quiz quiz = quiz(oldDeadline);
        long attemptId = start(quiz, studentToken);
        assertEquals(HttpStatus.OK, request(HttpMethod.POST, "/attempts/" + attemptId + "/submit", studentToken,
                submissionBody(quiz), Map.class).getStatusCode());
        QuizAttempt before = attempts.findById(attemptId).orElseThrow();
        Instant extended = oldDeadline.plusSeconds(600);
        assertEquals(HttpStatus.OK, request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                new CreateQuizRequest("Extended Quiz", null, extended, 30, false, false), Map.class).getStatusCode());
        var afterOldRelease = results.getAttemptResultAt(attemptId, student, oldDeadline.plusSeconds(6));
        assertFalse(afterOldRelease.detailsUnlocked());
        assertNull(afterOldRelease.questions());
        assertEquals(extended, afterOldRelease.deadline());
        assertEquals(extended.plusSeconds(5), afterOldRelease.unlockTime());
        assertEquals(before.getScore(), afterOldRelease.score());
        assertEquals(before.getStartTime(), afterOldRelease.startTime());
        assertEquals(before.getSubmitTime(), afterOldRelease.submitTime());
        assertFalse(results.getAttemptResultAt(attemptId, student, extended.plusSeconds(5)).detailsUnlocked());
        var released = results.getAttemptResultAt(attemptId, student, extended.plusSeconds(5).plus(1, ChronoUnit.MICROS));
        assertTrue(released.detailsUnlocked());
        assertEquals(1, released.questions().size());
        assertTrue(results.getAttemptResultAt(attemptId, owner, oldDeadline).detailsUnlocked());
        assertEquals(HttpStatus.CONFLICT, request(HttpMethod.POST, "/quizzes/" + quiz.getId() + "/attempts", studentToken, null, Map.class).getStatusCode());
        assertEquals(1, attempts.countByQuizId(quiz.getId()));
    }

    @Test void submittedCommitWhileExtensionWaitsNeverReopensTheAttempt() throws Exception {
        Quiz quiz = quiz(Instant.now().plusSeconds(600).truncatedTo(ChronoUnit.MICROS));
        long attemptId = start(quiz, studentToken);
        Instant oldEnd = attempts.findById(attemptId).orElseThrow().getEffectiveEndTime();
        Object answers = submissionBody(quiz);
        CountDownLatch submitting = new CountDownLatch(1), proceed = new CountDownLatch(1);
        doAnswer(invocation -> {
            submitting.countDown(); assertTrue(proceed.await(15, TimeUnit.SECONDS));
            em.flush(); return invocation.getArgument(0);
        }).when(attempts).saveAndFlush(any(QuizAttempt.class));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<ResponseEntity<Map>> submit = pool.submit(() -> request(HttpMethod.POST, "/attempts/" + attemptId + "/submit", studentToken, answers, Map.class));
            assertTrue(submitting.await(10, TimeUnit.SECONDS));
            Future<ResponseEntity<Map>> extension = pool.submit(() -> request(HttpMethod.PUT, "/quizzes/" + quiz.getId(), ownerToken,
                    new CreateQuizRequest("Extended Quiz", null, quiz.getDeadline().plusSeconds(300), 30, false, false), Map.class));
            awaitQuizLockWaits(1);
            proceed.countDown();
            assertEquals(HttpStatus.OK, submit.get(10, TimeUnit.SECONDS).getStatusCode());
            assertEquals(HttpStatus.OK, extension.get(10, TimeUnit.SECONDS).getStatusCode());
            QuizAttempt saved = attempts.findById(attemptId).orElseThrow();
            assertEquals(QuizAttemptStatus.SUBMITTED, saved.getStatus());
            assertEquals(oldEnd, saved.getEffectiveEndTime());
            assertEquals(0, saved.getScore().compareTo(java.math.BigDecimal.TEN));
        } finally { proceed.countDown(); pool.shutdownNow(); assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS)); }
    }
}
