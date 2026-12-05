package com.learnclass.quiz;

import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.quiz.dto.AttemptResultResponse;
import com.learnclass.quiz.dto.ResultQuestionResponse;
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
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * QZ-10.02: HTTP integration tests cho GET /api/v1/attempts/{attemptId}:
 *  - Kiểm soát truy cập 401 (chưa đăng nhập), 403 (học sinh/giáo viên khác, không lộ dữ liệu), 404 (không tồn tại).
 *  - Trả 409 ATTEMPT_NOT_SUBMITTED khi Attempt đang IN_PROGRESS còn giờ.
 *  - Trả payload tổng quan (score, correctCount, totalQuestions, startTime, submitTime, deadline, unlockTime, serverTime, detailsUnlocked)
 *    không lộ câu hỏi/đáp án khi chưa mở chi tiết.
 *  - Cả đường đọc Student và Teacher đều kích hoạt lazy-read auto-submit cho Attempt quá hạn + qua ân hạn.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuizResultIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private ClassMemberRepository classMemberRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionOptionRepository questionOptionRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private QuizResultService quizResultService;

    @Autowired
    private QuizAttemptInFlightTracker inFlightTracker;

    private String ownerTeacherToken;
    private String otherTeacherToken;
    private String student1Token;
    private String student2Token;
    private String student3Token;
    private Quiz quiz;
    private Question q1;
    private Question q2;
    private Question q3;
    private Long q1Correct;
    private Long q2Correct;

    private String base() {
        return "http://localhost:" + port + "/api/v1";
    }

    private HttpHeaders authHeaders(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    @BeforeEach
    void setUp() {
        jdbc.execute("TRUNCATE TABLE quiz_answer, quiz_attempt, question_option, question, quiz, document, class_member, classes, users RESTART IDENTITY CASCADE");
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());

        authService.register(new RegisterRequest("qz1002_t1", "Pass123!", "Pass123!", "Owner Teacher", Role.TEACHER.name()));
        authService.register(new RegisterRequest("qz1002_t2", "Pass123!", "Pass123!", "Other Teacher", Role.TEACHER.name()));
        authService.register(new RegisterRequest("qz1002_s1", "Pass123!", "Pass123!", "Student 1", Role.STUDENT.name()));
        authService.register(new RegisterRequest("qz1002_s2", "Pass123!", "Pass123!", "Student 2", Role.STUDENT.name()));
        authService.register(new RegisterRequest("qz1002_s3", "Pass123!", "Pass123!", "Student 3", Role.STUDENT.name()));

        ownerTeacherToken = authService.login(new LoginRequest("qz1002_t1", "Pass123!")).accessToken();
        otherTeacherToken = authService.login(new LoginRequest("qz1002_t2", "Pass123!")).accessToken();
        student1Token = authService.login(new LoginRequest("qz1002_s1", "Pass123!")).accessToken();
        student2Token = authService.login(new LoginRequest("qz1002_s2", "Pass123!")).accessToken();
        student3Token = authService.login(new LoginRequest("qz1002_s3", "Pass123!")).accessToken();

        User ownerTeacher = userRepository.findByUsername("qz1002_t1").orElseThrow();
        User student1 = userRepository.findByUsername("qz1002_s1").orElseThrow();
        User student2 = userRepository.findByUsername("qz1002_s2").orElseThrow();
        User student3 = userRepository.findByUsername("qz1002_s3").orElseThrow();

        Clazz clazz = classRepository.save(new Clazz("Result Summary Class", "Desc", "QZ1002", ownerTeacher.getId()));
        Instant joinedAt = Instant.now().minusSeconds(3600).truncatedTo(ChronoUnit.MICROS);
        classMemberRepository.save(new ClassMember(clazz.getId(), student1.getId(), joinedAt));
        classMemberRepository.save(new ClassMember(clazz.getId(), student2.getId(), joinedAt));
        classMemberRepository.save(new ClassMember(clazz.getId(), student3.getId(), joinedAt));

        quiz = new Quiz(clazz.getId(), "Summary Quiz", "Desc",
                Instant.now().plusSeconds(1800).truncatedTo(ChronoUnit.MICROS), 30, false, false);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz = quizRepository.saveAndFlush(quiz);

        q1 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q1?", 1));
        questionOptionRepository.saveAndFlush(new QuestionOption(q1.getId(), "Q1-A", false));
        q1Correct = questionOptionRepository.saveAndFlush(new QuestionOption(q1.getId(), "Q1-B", true)).getId();
        questionOptionRepository.saveAndFlush(new QuestionOption(q1.getId(), "Q1-C", false));
        questionOptionRepository.saveAndFlush(new QuestionOption(q1.getId(), "Q1-D", false));

        q2 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q2?", 2));
        questionOptionRepository.saveAndFlush(new QuestionOption(q2.getId(), "Q2-A", false));
        q2Correct = questionOptionRepository.saveAndFlush(new QuestionOption(q2.getId(), "Q2-B", true)).getId();
        questionOptionRepository.saveAndFlush(new QuestionOption(q2.getId(), "Q2-C", false));
        questionOptionRepository.saveAndFlush(new QuestionOption(q2.getId(), "Q2-D", false));

        q3 = questionRepository.saveAndFlush(new Question(quiz.getId(), "Q3?", 3));
        questionOptionRepository.saveAndFlush(new QuestionOption(q3.getId(), "Q3-A", false));
        questionOptionRepository.saveAndFlush(new QuestionOption(q3.getId(), "Q3-B", true));
        questionOptionRepository.saveAndFlush(new QuestionOption(q3.getId(), "Q3-C", false));
        questionOptionRepository.saveAndFlush(new QuestionOption(q3.getId(), "Q3-D", false));
    }

    @AfterEach
    void tearDown() {
        // Leave no Quiz fixture for a subsequent Maven invocation's Assignment tests.
        if (quiz != null) {
            jdbc.update("DELETE FROM quiz_attempt WHERE quiz_id = ?", quiz.getId());
            jdbc.update("DELETE FROM quiz WHERE id = ?", quiz.getId());
            jdbc.update("DELETE FROM class_member WHERE class_id = ?", quiz.getClassId());
            jdbc.update("DELETE FROM classes WHERE id = ?", quiz.getClassId());
        }
        jdbc.update("DELETE FROM users WHERE username IN ('qz1002_t1','qz1002_t2','qz1002_s1','qz1002_s2','qz1002_s3')");
    }

    @Test
    void getAttemptResult_accessControl_401_403WithoutLeakage_404_QZ1002() {
        ResponseEntity<Map> startRes = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student1Token)), Map.class);
        Long attemptId = ((Number) startRes.getBody().get("id")).longValue();

        rest.exchange(
                base() + "/attempts/" + attemptId + "/submit",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(
                        Map.of("questionId", q1.getId(), "optionId", q1Correct)
                )), authHeaders(student1Token)),
                Map.class);

        // 1. Unauthenticated -> 401
        ResponseEntity<String> unauth = rest.getForEntity(base() + "/attempts/" + attemptId, String.class);
        assertEquals(HttpStatus.UNAUTHORIZED, unauth.getStatusCode());

        // 2. Other student in same class -> 403 with zero payload leakage
        ResponseEntity<String> otherStudent = rest.exchange(
                base() + "/attempts/" + attemptId,
                HttpMethod.GET, new HttpEntity<>(authHeaders(student2Token)), String.class);
        assertEquals(HttpStatus.FORBIDDEN, otherStudent.getStatusCode());
        assertFalse(otherStudent.getBody().contains("Summary Quiz"));
        assertFalse(otherStudent.getBody().contains("correctCount"));

        // 3. Other teacher -> 403 with zero payload leakage
        ResponseEntity<String> otherTeacher = rest.exchange(
                base() + "/attempts/" + attemptId,
                HttpMethod.GET, new HttpEntity<>(authHeaders(otherTeacherToken)), String.class);
        assertEquals(HttpStatus.FORBIDDEN, otherTeacher.getStatusCode());
        assertFalse(otherTeacher.getBody().contains("Summary Quiz"));
        assertFalse(otherTeacher.getBody().contains("correctCount"));

        // 4. Missing attempt -> 404
        ResponseEntity<Map> missing = rest.exchange(
                base() + "/attempts/999999",
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerTeacherToken)), Map.class);
        assertEquals(HttpStatus.NOT_FOUND, missing.getStatusCode());
    }

    @Test
    void getAttemptResult_summaryPayload_inProgress409_andLazyReadAutoSubmitForTeacherAndStudent_QZ1002() {
        // 1. Student 1 starts attempt (IN_PROGRESS) -> GET result returns 409 ATTEMPT_NOT_SUBMITTED
        ResponseEntity<Map> s1Start = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student1Token)), Map.class);
        Long s1AttemptId = ((Number) s1Start.getBody().get("id")).longValue();

        ResponseEntity<Map> inProgressRes = rest.exchange(
                base() + "/attempts/" + s1AttemptId,
                HttpMethod.GET, new HttpEntity<>(authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.CONFLICT, inProgressRes.getStatusCode());
        assertEquals("ATTEMPT_NOT_SUBMITTED", inProgressRes.getBody().get("errorCode"));

        // 2. Student 1 submits 2/3 correct -> GET result returns summary without questions/answers
        rest.exchange(
                base() + "/attempts/" + s1AttemptId + "/submit",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(
                        Map.of("questionId", q1.getId(), "optionId", q1Correct),
                        Map.of("questionId", q2.getId(), "optionId", q2Correct)
                )), authHeaders(student1Token)),
                Map.class);

        ResponseEntity<String> rawStudentResult = rest.exchange(
                base() + "/attempts/" + s1AttemptId,
                HttpMethod.GET, new HttpEntity<>(authHeaders(student1Token)), String.class);
        assertEquals(HttpStatus.OK, rawStudentResult.getStatusCode());
        assertFalse(rawStudentResult.getBody().contains("\"questions\""));
        assertFalse(rawStudentResult.getBody().contains("isCorrect"));
        assertFalse(rawStudentResult.getBody().contains("Q1?"));

        ResponseEntity<Map> studentResult = rest.exchange(
                base() + "/attempts/" + s1AttemptId,
                HttpMethod.GET, new HttpEntity<>(authHeaders(student1Token)), Map.class);
        assertEquals(HttpStatus.OK, studentResult.getStatusCode());
        assertEquals("SUBMITTED", studentResult.getBody().get("status"));
        assertEquals("Summary Quiz", studentResult.getBody().get("quizTitle"));
        assertEquals(2, ((Number) studentResult.getBody().get("correctCount")).intValue());
        assertEquals(3, ((Number) studentResult.getBody().get("totalQuestions")).intValue());
        assertEquals(0, new BigDecimal("6.67").compareTo(new BigDecimal(studentResult.getBody().get("score").toString())));
        assertEquals(Boolean.FALSE, studentResult.getBody().get("detailsUnlocked"));
        assertEquals(quiz.getDeadline().plusSeconds(5), Instant.parse((String) studentResult.getBody().get("unlockTime")));
        assertNotNull(studentResult.getBody().get("serverTime"));

        // 3. Student 2 expires past grace with 1/3 autosaved -> Teacher read triggers lazy auto-submit immediately
        ResponseEntity<Map> s2Start = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student2Token)), Map.class);
        Long s2AttemptId = ((Number) s2Start.getBody().get("id")).longValue();
        rest.exchange(
                base() + "/attempts/" + s2AttemptId + "/answers/" + q1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", q1Correct), authHeaders(student2Token)), Map.class);
        Instant pastEnd2 = Instant.now().minusSeconds(12).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE quiz_attempt SET start_time = ?, effective_end_time = ? WHERE id = ?",
                Timestamp.from(pastEnd2.minusSeconds(600)), Timestamp.from(pastEnd2), s2AttemptId);

        ResponseEntity<Map> teacherReadExpired = rest.exchange(
                base() + "/attempts/" + s2AttemptId,
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerTeacherToken)), Map.class);
        assertEquals(HttpStatus.OK, teacherReadExpired.getStatusCode());
        assertEquals("SUBMITTED", teacherReadExpired.getBody().get("status"));
        assertEquals(1, ((Number) teacherReadExpired.getBody().get("correctCount")).intValue());
        assertEquals(3, ((Number) teacherReadExpired.getBody().get("totalQuestions")).intValue());
        assertEquals(0, new BigDecimal("3.33").compareTo(new BigDecimal(teacherReadExpired.getBody().get("score").toString())));
        assertEquals(pastEnd2, Instant.parse((String) teacherReadExpired.getBody().get("submitTime")));

        // 4. Student 3 expires past grace with 0 answers -> Student read triggers lazy auto-submit with real score 0.00
        ResponseEntity<Map> s3Start = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student3Token)), Map.class);
        Long s3AttemptId = ((Number) s3Start.getBody().get("id")).longValue();
        Instant pastEnd3 = Instant.now().minusSeconds(12).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE quiz_attempt SET start_time = ?, effective_end_time = ? WHERE id = ?",
                Timestamp.from(pastEnd3.minusSeconds(600)), Timestamp.from(pastEnd3), s3AttemptId);

        ResponseEntity<Map> studentReadExpired = rest.exchange(
                base() + "/attempts/" + s3AttemptId,
                HttpMethod.GET, new HttpEntity<>(authHeaders(student3Token)), Map.class);
        assertEquals(HttpStatus.OK, studentReadExpired.getStatusCode());
        assertEquals("SUBMITTED", studentReadExpired.getBody().get("status"));
        assertEquals(0, ((Number) studentReadExpired.getBody().get("correctCount")).intValue());
        assertEquals(3, ((Number) studentReadExpired.getBody().get("totalQuestions")).intValue());
        assertEquals(0, new BigDecimal("0.00").compareTo(new BigDecimal(studentReadExpired.getBody().get("score").toString())));
        assertEquals(pastEnd3, Instant.parse((String) studentReadExpired.getBody().get("submitTime")));
    }

    @Test
    void getAttemptResult_studentDetailUnlockBoundaryAndPreLockInFlightGating_TC_QZ_10_01() {
        User student1 = userRepository.findByUsername("qz1002_s1").orElseThrow();

        // Student 1 submits 2/3 correct (Q1=correct, Q2=correct, Q3=blank -> 6.67)
        ResponseEntity<Map> s1Start = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student1Token)), Map.class);
        Long s1AttemptId = ((Number) s1Start.getBody().get("id")).longValue();
        rest.exchange(
                base() + "/attempts/" + s1AttemptId + "/submit",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(
                        Map.of("questionId", q1.getId(), "optionId", q1Correct),
                        Map.of("questionId", q2.getId(), "optionId", q2Correct)
                )), authHeaders(student1Token)),
                Map.class);

        // Student 2 has an IN_PROGRESS attempt on the SAME quiz
        ResponseEntity<Map> s2Start = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student2Token)), Map.class);
        Long s2AttemptId = ((Number) s2Start.getBody().get("id")).longValue();
        QuizAttempt s2Attempt = quizAttemptRepository.findById(s2AttemptId).orElseThrow();

        Instant deadline = quiz.getDeadline();
        Instant exactUnlockBoundary = deadline.plusSeconds(5);
        Instant afterUnlock = deadline.plusSeconds(5).plus(1, ChronoUnit.MICROS);

        // 1. At exact Deadline + 5s -> details STILL locked (questions == null)
        AttemptResultResponse atExactBoundary = quizResultService.getAttemptResultAt(s1AttemptId, student1, exactUnlockBoundary);
        assertFalse(atExactBoundary.detailsUnlocked());
        assertNull(atExactBoundary.questions());

        // 2. After Deadline + 5s, while Student 2 has a timely request tracked ONLY in byAttempt (pre-lock, bindQuizId NOT called!)
        //    -> details MUST stay locked (closes QZ-07.02 byQuiz pre-lock visibility gap)
        try (QuizAttemptInFlightTracker.Handle preLockTimely =
                     inFlightTracker.track(s2AttemptId, s2Attempt.getEffectiveEndTime().plusSeconds(4))) {
            AttemptResultResponse duringPreLock = quizResultService.getAttemptResultAt(s1AttemptId, student1, afterUnlock);
            assertFalse(duringPreLock.detailsUnlocked());
            assertNull(duringPreLock.questions());

            // Also locked when bound to byQuiz
            preLockTimely.bindQuizId(quiz.getId());
            AttemptResultResponse duringBound = quizResultService.getAttemptResultAt(s1AttemptId, student1, afterUnlock);
            assertFalse(duringBound.detailsUnlocked());
            assertNull(duringBound.questions());
        }

        // 3. After timely request completes & past Deadline + 5s -> Student details UNLOCKED with full breakdown
        AttemptResultResponse unlocked = quizResultService.getAttemptResultAt(s1AttemptId, student1, afterUnlock);
        assertTrue(unlocked.detailsUnlocked());
        assertNotNull(unlocked.questions());
        assertEquals(3, unlocked.questions().size());

        ResultQuestionResponse rq1 = unlocked.questions().get(0);
        assertEquals(q1.getId(), rq1.id());
        assertEquals(q1Correct, rq1.selectedOptionId());
        assertEquals(q1Correct, rq1.correctOptionId());
        assertTrue(rq1.correct());
        assertEquals(4, rq1.options().size());
        assertEquals(1, rq1.options().stream().filter(o -> o.isCorrect()).count());

        ResultQuestionResponse rq3 = unlocked.questions().get(2);
        assertEquals(q3.getId(), rq3.id());
        assertNull(rq3.selectedOptionId());
        assertNotNull(rq3.correctOptionId());
        assertFalse(rq3.correct());

        // 4. Live HTTP check: move quiz.deadline to 10s in the past -> HTTP GET returns detailsUnlocked=true & questions
        Instant pastDeadline = Instant.now().minusSeconds(10).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE quiz SET deadline = ? WHERE id = ?", Timestamp.from(pastDeadline), quiz.getId());
        ResponseEntity<String> unlockedHttp = rest.exchange(
                base() + "/attempts/" + s1AttemptId,
                HttpMethod.GET, new HttpEntity<>(authHeaders(student1Token)), String.class);
        assertEquals(HttpStatus.OK, unlockedHttp.getStatusCode());
        assertTrue(unlockedHttp.getBody().contains("\"detailsUnlocked\":true"));
        assertTrue(unlockedHttp.getBody().contains("\"questions\":["));
        assertTrue(unlockedHttp.getBody().contains("\"isCorrect\":true"));
    }

    @Test
    void getAttemptResultAndList_teacherImmediateDetail_shuffledOrder_andLazyAutoSubmit_QZ1004() {
        User student1 = userRepository.findByUsername("qz1002_s1").orElseThrow();

        // Student 1 starts and submits 2/3 correct
        ResponseEntity<Map> s1Start = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student1Token)), Map.class);
        Long s1AttemptId = ((Number) s1Start.getBody().get("id")).longValue();

        // Store an explicit reversed presentation_order ([Q3, Q2, Q1] with reversed option IDs on Q3) to verify shuffled breakdown ordering
        List<Long> q3OptIds = questionOptionRepository.findByQuestionIdInOrderByIdAsc(List.of(q3.getId()))
                .stream().map(QuestionOption::getId).toList();
        List<Long> q3ReversedOptIds = List.of(q3OptIds.get(3), q3OptIds.get(2), q3OptIds.get(1), q3OptIds.get(0));
        List<Long> q2OptIds = questionOptionRepository.findByQuestionIdInOrderByIdAsc(List.of(q2.getId()))
                .stream().map(QuestionOption::getId).toList();
        List<Long> q1OptIds = questionOptionRepository.findByQuestionIdInOrderByIdAsc(List.of(q1.getId()))
                .stream().map(QuestionOption::getId).toList();
        String reversedPresentationJson = String.format(
                "[{\"questionId\":%d,\"optionIds\":%s},{\"questionId\":%d,\"optionIds\":%s},{\"questionId\":%d,\"optionIds\":%s}]",
                q3.getId(), q3ReversedOptIds, q2.getId(), q2OptIds, q1.getId(), q1OptIds);
        jdbc.update("UPDATE quiz_attempt SET presentation_order = CAST(? AS jsonb) WHERE id = ?",
                reversedPresentationJson, s1AttemptId);

        rest.exchange(
                base() + "/attempts/" + s1AttemptId + "/submit",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("answers", List.of(
                        Map.of("questionId", q1.getId(), "optionId", q1Correct),
                        Map.of("questionId", q2.getId(), "optionId", q2Correct)
                )), authHeaders(student1Token)),
                Map.class);

        // 1. Before Deadline + 5s: Teacher sees full detail IMMEDIATELY in the attempt's saved presentation_order (TC-QZ-10-01)
        ResponseEntity<Map> teacherDetail = rest.exchange(
                base() + "/attempts/" + s1AttemptId,
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerTeacherToken)), Map.class);
        assertEquals(HttpStatus.OK, teacherDetail.getStatusCode());
        assertEquals(Boolean.TRUE, teacherDetail.getBody().get("detailsUnlocked"));
        List<Map<String, Object>> teacherQuestions = (List<Map<String, Object>>) teacherDetail.getBody().get("questions");
        assertNotNull(teacherQuestions);
        assertEquals(List.of(q3.getId(), q2.getId(), q1.getId()),
                teacherQuestions.stream().map(q -> ((Number) q.get("id")).longValue()).toList());
        List<Map<String, Object>> teacherQ3Opts = (List<Map<String, Object>>) teacherQuestions.get(0).get("options");
        assertEquals(q3ReversedOptIds,
                teacherQ3Opts.stream().map(o -> ((Number) o.get("id")).longValue()).toList());

        // Unlocked Student past Deadline + 5s sees the EXACT SAME saved presentation_order
        AttemptResultResponse unlockedStudent = quizResultService.getAttemptResultAt(
                s1AttemptId, student1, quiz.getDeadline().plusSeconds(10));
        assertTrue(unlockedStudent.detailsUnlocked());
        assertEquals(List.of(q3.getId(), q2.getId(), q1.getId()),
                unlockedStudent.questions().stream().map(ResultQuestionResponse::id).toList());
        assertEquals(q3ReversedOptIds,
                unlockedStudent.questions().get(0).options().stream().map(o -> o.id()).toList());

        // 2. Student 2 expires past grace with 1/3 autosaved -> GET /quizzes/{id}/attempts triggers lazy auto-submit
        ResponseEntity<Map> s2Start = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.POST, new HttpEntity<>(null, authHeaders(student2Token)), Map.class);
        Long s2AttemptId = ((Number) s2Start.getBody().get("id")).longValue();
        rest.exchange(
                base() + "/attempts/" + s2AttemptId + "/answers/" + q1.getId(),
                HttpMethod.PUT, new HttpEntity<>(Map.of("optionId", q1Correct), authHeaders(student2Token)), Map.class);
        Instant pastEnd = Instant.now().minusSeconds(12).truncatedTo(ChronoUnit.MICROS);
        jdbc.update("UPDATE quiz_attempt SET start_time = ?, effective_end_time = ? WHERE id = ?",
                Timestamp.from(pastEnd.minusSeconds(600)), Timestamp.from(pastEnd), s2AttemptId);

        // Access control on GET /quizzes/{id}/attempts: 401 / 403 / 404
        assertEquals(HttpStatus.UNAUTHORIZED,
                rest.getForEntity(base() + "/quizzes/" + quiz.getId() + "/attempts", String.class).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                rest.exchange(base() + "/quizzes/" + quiz.getId() + "/attempts",
                        HttpMethod.GET, new HttpEntity<>(authHeaders(student1Token)), String.class).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                rest.exchange(base() + "/quizzes/" + quiz.getId() + "/attempts",
                        HttpMethod.GET, new HttpEntity<>(authHeaders(otherTeacherToken)), String.class).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                rest.exchange(base() + "/quizzes/999999/attempts",
                        HttpMethod.GET, new HttpEntity<>(authHeaders(ownerTeacherToken)), Map.class).getStatusCode());

        // Owner Teacher gets all attempts with username, displayName, and Student 2 newly auto-submitted (3.33)
        ResponseEntity<List> listRes = rest.exchange(
                base() + "/quizzes/" + quiz.getId() + "/attempts",
                HttpMethod.GET, new HttpEntity<>(authHeaders(ownerTeacherToken)), List.class);
        assertEquals(HttpStatus.OK, listRes.getStatusCode());
        List<Map<String, Object>> rows = listRes.getBody();
        assertEquals(2, rows.size());

        Map<String, Object> s2Row = rows.stream()
                .filter(r -> "qz1002_s2".equals(r.get("username")))
                .findFirst().orElseThrow();
        assertEquals("Student 2", s2Row.get("displayName"));
        assertEquals("SUBMITTED", s2Row.get("status"));
        assertEquals(0, new BigDecimal("3.33").compareTo(new BigDecimal(s2Row.get("score").toString())));
        assertEquals(pastEnd, Instant.parse((String) s2Row.get("submitTime")));
    }
}
