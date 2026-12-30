package com.learnclass.quiz;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SUP-01 (NFR-10, Spec §11.8): 50 Attempt hết hạn cùng lúc, 50 Student cùng gọi API qua HTTP thật.
 *
 * Pool cố định 10 connection (mặc định của HikariCP) chứ không dùng cỡ pool của sản phẩm: nếu một request
 * lại cần 2 connection cùng lúc thì test phải đỏ, không được che bằng cách tăng pool.
 *
 * Tính đúng (status, số bài đã thu, không ghi lại Attempt) luôn được kiểm và p50/p95/max luôn được in.
 * Ngưỡng 1,5 giây phụ thuộc máy nên chỉ làm test đỏ khi chạy riêng với {@code -Dlearnclass.perf=true}
 * (KT-025, docs/tests/sprint-3/qa-02.md).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.hikari.maximum-pool-size=10",
        "learnclass.quiz.auto-submit-interval-ms=3600000"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class QuizDeadlineStressIntegrationTest extends ExpiredAttemptsFixture {

    private static final int STUDENTS = 50;
    private static final long NFR_10_MILLIS = 1500;
    private static final boolean ENFORCE_NFR_10 = Boolean.getBoolean("learnclass.perf");

    @Test
    void fiftyStudentsPollDetailAtTheSameDeadline() throws Exception {
        seed(STUDENTS);
        List<Response> first = burst("GET detail", perStudent("GET", "/quizzes/" + quizId));
        assertHealthy(first, 200);
        assertTrue(first.stream().allMatch(r -> r.body().contains("\"SUBMITTED\"")), "poll phải thấy SUBMITTED");
        assertAllFinalized();

        List<Map<String, Object>> finalized = attemptRows();
        assertHealthy(burst("GET detail (again)", perStudent("GET", "/quizzes/" + quizId)), 200);
        assertEquals(finalized, attemptRows(), "Attempt đã chốt không được ghi lại");
    }

    @Test
    void fiftyStudentsListQuizzesAtTheSameDeadline() throws Exception {
        seed(STUDENTS);
        assertHealthy(burst("GET list", perStudent("GET", "/classes/" + classId + "/quizzes")), 200);
        assertAllFinalized();
    }

    @Test
    void fiftyStudentsReopenExpiredAttempt_get409AndKeepTheAutoSubmittedResult() throws Exception {
        seed(STUDENTS);
        List<Response> responses = burst("POST start", perStudent("POST", "/quizzes/" + quizId + "/attempts"));
        assertHealthy(responses, 409);
        assertTrue(responses.stream().allMatch(r -> r.body().contains("ATTEMPT_ALREADY_SUBMITTED")));
        assertAllFinalized();
    }

    @Test
    void teacherProgressRunsWhileFiftyStudentsPoll() throws Exception {
        seed(STUDENTS);
        List<Callable<Response>> calls = perStudent("GET", "/quizzes/" + quizId);
        for (int i = 0; i < 5; i++) {
            calls.add(() -> call("GET", "/classes/" + classId + "/progress?type=quiz&id=" + quizId, teacherToken));
        }
        assertHealthy(burst("GET detail + teacher progress", calls), 200);
        assertAllFinalized();
    }

    private List<Callable<Response>> perStudent(String method, String path) {
        return studentTokens.stream()
                .map(token -> (Callable<Response>) () -> call(method, path, token))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private List<Response> burst(String name, List<Callable<Response>> calls) throws Exception {
        // Làm nóng servlet/JPA để đo hành vi đồng thời, không đo chi phí khởi động JVM.
        for (int i = 0; i < 20; i++) {
            call("GET", "/classes", studentTokens.get(i));
        }
        ExecutorService pool = Executors.newFixedThreadPool(calls.size());
        try {
            CyclicBarrier barrier = new CyclicBarrier(calls.size());
            List<Future<Response>> futures = new ArrayList<>();
            for (Callable<Response> c : calls) {
                futures.add(pool.submit(() -> {
                    barrier.await();
                    return c.call();
                }));
            }
            List<Response> responses = new ArrayList<>();
            for (Future<Response> f : futures) {
                responses.add(f.get());
            }
            long[] sorted = responses.stream().mapToLong(Response::millis).sorted().toArray();
            Map<Integer, Long> byStatus = responses.stream()
                    .collect(Collectors.groupingBy(Response::status, TreeMap::new, Collectors.counting()));
            System.out.printf("[SUP-01] %s: requests=%d status=%s p50=%dms p95=%dms max=%dms submitted=%d/%d threshold=%s%n",
                    name, responses.size(), byStatus, sorted[sorted.length / 2],
                    sorted[(int) Math.ceil(sorted.length * 0.95) - 1], sorted[sorted.length - 1],
                    attemptRows().stream().filter(r -> "SUBMITTED".equals(r.get("status"))).count(), STUDENTS,
                    ENFORCE_NFR_10 ? NFR_10_MILLIS + "ms" : "off");
            return responses;
        } finally {
            pool.shutdownNow();
        }
    }

    private static void assertHealthy(List<Response> responses, int expectedStatus) {
        for (Response r : responses) {
            assertEquals(expectedStatus, r.status(), r.body());
        }
        if (!ENFORCE_NFR_10) {
            return;
        }
        long max = responses.stream().mapToLong(Response::millis).max().orElseThrow();
        assertTrue(max < NFR_10_MILLIS, "NFR-10: request chậm nhất " + max + "ms");
    }
}
