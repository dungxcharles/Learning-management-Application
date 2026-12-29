package com.learnclass.quiz;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * SUP-01: mỗi request chỉ được giữ tối đa 1 DB connection tại một thời điểm, kể cả khi nó kích hoạt tự thu bài.
 * Pool đúng 1 connection nên mọi giao dịch lồng cần connection thứ hai sẽ luôn hết giờ chờ — không phụ thuộc may rủi
 * về thời điểm như test tải.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.hikari.maximum-pool-size=1",
        "spring.datasource.hikari.connection-timeout=2000",
        "learnclass.quiz.auto-submit-interval-ms=3600000"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class QuizSingleConnectionIntegrationTest extends ExpiredAttemptsFixture {

    @Test
    void studentDetail() throws Exception {
        assertAutoSubmitsWithOneConnection("GET", "/quizzes/%d", 200, false);
    }

    @Test
    void studentList() throws Exception {
        assertAutoSubmitsWithOneConnection("GET", "/classes/%2$d/quizzes", 200, false);
    }

    @Test
    void studentReopensExpiredAttempt() throws Exception {
        assertAutoSubmitsWithOneConnection("POST", "/quizzes/%d/attempts", 409, false);
    }

    @Test
    void teacherProgress() throws Exception {
        assertAutoSubmitsWithOneConnection("GET", "/classes/%2$d/progress?type=quiz&id=%1$d", 200, true);
    }

    @Test
    void teacherAttemptList() throws Exception {
        assertAutoSubmitsWithOneConnection("GET", "/quizzes/%d/attempts", 200, true);
    }

    private void assertAutoSubmitsWithOneConnection(String method, String path, int status, boolean teacher)
            throws Exception {
        seed(1);
        Response res = call(method, String.format(path, quizId, classId),
                teacher ? teacherToken : studentTokens.get(0));
        assertEquals(status, res.status(), res.body());
        assertAllFinalized();
    }
}
