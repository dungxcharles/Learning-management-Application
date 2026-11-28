package com.learnclass.quiz;

import com.learnclass.quiz.dto.AttemptResultResponse;
import com.learnclass.quiz.dto.QuizAttemptResponse;
import com.learnclass.quiz.dto.SaveAnswerRequest;
import com.learnclass.quiz.dto.SaveAnswerResponse;
import com.learnclass.quiz.dto.SubmitAttemptRequest;
import com.learnclass.quiz.dto.SubmitAttemptResponse;
import com.learnclass.quiz.dto.TeacherQuizAttemptResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * QuizAttempt REST controller — /api/v1/quizzes/{quizId}/attempts & /api/v1/attempts/{attemptId}/... (docs/api.md, Spec §7.4 QZ-04..QZ-10).
 */
@RestController
public class QuizAttemptController {

    private final QuizAttemptService quizAttemptService;
    private final QuizAttemptInFlightTracker inFlightTracker;
    private final QuizResultService quizResultService;

    public QuizAttemptController(QuizAttemptService quizAttemptService,
                                 QuizAttemptInFlightTracker inFlightTracker,
                                 QuizResultService quizResultService) {
        this.quizAttemptService = quizAttemptService;
        this.inFlightTracker = inFlightTracker;
        this.quizResultService = quizResultService;
    }

    /** QZ-04: Student bắt đầu hoặc tiếp tục lượt làm Quiz. */
    @PostMapping("/quizzes/{quizId}/attempts")
    public QuizAttemptResponse startOrResume(@PathVariable Long quizId) {
        return quizAttemptService.startOrResume(quizId);
    }

    /** QZ-06 & QZ-07.02: Student autosave lựa chọn theo câu hỏi, ghi nhận receipt timestamp & theo dõi in-flight ngoài giao dịch. */
    @PutMapping("/attempts/{attemptId}/answers/{questionId}")
    public SaveAnswerResponse saveAnswer(@PathVariable Long attemptId,
                                         @PathVariable Long questionId,
                                         @RequestBody(required = false) SaveAnswerRequest body) {
        Instant receivedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        try (QuizAttemptInFlightTracker.Handle handle = inFlightTracker.track(attemptId, receivedAt)) {
            return quizAttemptService.saveAnswer(attemptId, questionId, body, receivedAt, handle);
        }
    }

    /** QZ-08 & QZ-07.02: Student nộp thủ công toàn bộ bộ đáp án trên màn hình, ghi nhận receipt timestamp & theo dõi in-flight ngoài giao dịch. */
    @PostMapping("/attempts/{attemptId}/submit")
    public SubmitAttemptResponse submitAttempt(@PathVariable Long attemptId,
                                               @RequestBody(required = false) SubmitAttemptRequest body) {
        Instant receivedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        try (QuizAttemptInFlightTracker.Handle handle = inFlightTracker.track(attemptId, receivedAt)) {
            return quizAttemptService.submitAttempt(attemptId, body, receivedAt, handle);
        }
    }

    /** QZ-10: Xem kết quả lượt làm Quiz (điểm số & tổng quan ngay khi SUBMITTED; chi tiết theo quyền & mốc Deadline + 5s). */
    @GetMapping("/attempts/{attemptId}")
    public AttemptResultResponse getAttemptResult(@PathVariable Long attemptId) {
        return quizResultService.getAttemptResult(attemptId);
    }

    /** QZ-10.04: Teacher chủ lớp xem danh sách toàn bộ lượt làm bài của Quiz. */
    @GetMapping("/quizzes/{quizId}/attempts")
    public List<TeacherQuizAttemptResponse> getQuizAttemptsForTeacher(@PathVariable Long quizId) {
        return quizResultService.getQuizAttemptsForTeacher(quizId);
    }
}
