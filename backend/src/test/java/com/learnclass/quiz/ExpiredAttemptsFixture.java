package com.learnclass.quiz;

import com.learnclass.TestDbCleaner;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.config.JwtService;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * SUP-01: dữ liệu chung cho các test "nhiều Attempt hết hạn cùng lúc".
 * Mỗi Student có một Attempt IN_PROGRESS cùng `effectiveEndTime`, đã qua ân hạn 5 giây và có đáp án autosave:
 * Student chẵn đúng 2/2 câu (10.00), Student lẻ đúng 1/2 câu (5.00).
 */
abstract class ExpiredAttemptsFixture {

    @LocalServerPort
    int port;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    UserRepository users;
    @Autowired
    ClassRepository classes;
    @Autowired
    ClassMemberRepository members;
    @Autowired
    QuizRepository quizzes;
    @Autowired
    QuestionRepository questions;
    @Autowired
    QuestionOptionRepository options;
    @Autowired
    QuizAttemptRepository attempts;
    @Autowired
    QuizAnswerRepository answers;
    @Autowired
    JwtService jwtService;
    @Autowired
    BCryptPasswordEncoder passwordEncoder;

    final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    Long classId;
    Long quizId;
    Instant effectiveEndTime;
    String teacherToken;
    List<String> studentTokens;

    record Response(int status, String body, long millis) {}

    @BeforeEach
    void cleanBefore() {
        TestDbCleaner.cleanAll(jdbc);
    }

    @AfterEach
    void cleanAfter() {
        TestDbCleaner.cleanAll(jdbc);
    }

    void seed(int studentCount) {
        String hash = passwordEncoder.encode("Pass123!");
        User teacher = users.save(new User("sup01_teacher", hash, "Teacher", Role.TEACHER));
        teacherToken = jwtService.issueToken(teacher);
        classId = classes.save(new Clazz("SUP-01 Class", "Desc", "SUP001", teacher.getId())).getId();

        effectiveEndTime = Instant.now().minusSeconds(6).truncatedTo(ChronoUnit.MICROS);
        Instant startTime = effectiveEndTime.minusSeconds(1800);
        Quiz quiz = new Quiz(classId, "SUP-01 Quiz", "Desc", effectiveEndTime, 30, false, false);
        quiz.setStatus(QuizStatus.PUBLISHED);
        quizId = quizzes.saveAndFlush(quiz).getId();
        Long[] q1 = question(1);
        Long[] q2 = question(2);

        studentTokens = new ArrayList<>();
        for (int i = 0; i < studentCount; i++) {
            User student = users.save(new User("sup01_s" + i, hash, "Student " + i, Role.STUDENT));
            studentTokens.add(jwtService.issueToken(student));
            members.save(new ClassMember(classId, student.getId(), startTime.minusSeconds(3600)));
            Long attemptId = attempts.saveAndFlush(
                    new QuizAttempt(quizId, student.getId(), startTime, effectiveEndTime, "[]")).getId();
            answers.save(new QuizAnswer(attemptId, q1[0], q1[1], startTime));
            answers.save(new QuizAnswer(attemptId, q2[0], i % 2 == 0 ? q2[1] : q2[2], startTime));
        }
    }

    /** Trả {questionId, optionId đúng, optionId sai}. */
    private Long[] question(int order) {
        Long id = questions.saveAndFlush(new Question(quizId, "Q" + order, order)).getId();
        Long correct = options.saveAndFlush(new QuestionOption(id, "A", true)).getId();
        Long wrong = options.saveAndFlush(new QuestionOption(id, "B", false)).getId();
        options.saveAndFlush(new QuestionOption(id, "C", false));
        options.saveAndFlush(new QuestionOption(id, "D", false));
        return new Long[]{id, correct, wrong};
    }

    Response call(String method, String path, String token) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1" + path))
                .header("Authorization", "Bearer " + token)
                .timeout(Duration.ofSeconds(120))
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
        long started = System.nanoTime();
        HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
        return new Response(res.statusCode(), res.body(), (System.nanoTime() - started) / 1_000_000);
    }

    /** Mọi Attempt đã SUBMITTED với submitTime = effectiveEndTime và điểm đúng theo đáp án autosave. */
    void assertAllFinalized() {
        List<Map<String, Object>> rows = attemptRows();
        assertEquals(studentTokens.size(), rows.size());
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            assertEquals("SUBMITTED", row.get("status"), "attempt #" + i);
            assertEquals(effectiveEndTime, ((Timestamp) row.get("submit_time")).toInstant(), "attempt #" + i);
            assertEquals(new BigDecimal(i % 2 == 0 ? "10.00" : "5.00"), row.get("score"), "attempt #" + i);
        }
    }

    /** `xmin` đổi mỗi khi dòng bị ghi lại, nên dùng để chứng minh Attempt không bị chốt lần hai. */
    List<Map<String, Object>> attemptRows() {
        return jdbc.queryForList("SELECT id, xmin::text AS xmin, status, score, submit_time "
                + "FROM quiz_attempt WHERE quiz_id = ? ORDER BY id", quizId);
    }
}
