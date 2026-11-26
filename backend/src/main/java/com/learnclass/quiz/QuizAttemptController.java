package com.learnclass.quiz;

import com.learnclass.quiz.dto.QuizAttemptResponse;
import com.learnclass.quiz.dto.SaveAnswerRequest;
import com.learnclass.quiz.dto.SaveAnswerResponse;
import com.learnclass.quiz.dto.SubmitAttemptRequest;
import com.learnclass.quiz.dto.SubmitAttemptResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * QuizAttempt REST controller — /api/v1/quizzes/{quizId}/attempts & /api/v1/attempts/{attemptId}/... (docs/api.md, Spec §7.4 QZ-04..QZ-10).
 */
@RestController
public class QuizAttemptController {

    private final QuizAttemptService quizAttemptService;

    public QuizAttemptController(QuizAttemptService quizAttemptService) {
        this.quizAttemptService = quizAttemptService;
    }

    /** QZ-04: Student bắt đầu hoặc tiếp tục lượt làm Quiz. */
    @PostMapping("/quizzes/{quizId}/attempts")
    public QuizAttemptResponse startOrResume(@PathVariable Long quizId) {
        return quizAttemptService.startOrResume(quizId);
    }

    /** QZ-06: Student autosave lựa chọn theo câu hỏi trong lượt làm bài. */
    @PutMapping("/attempts/{attemptId}/answers/{questionId}")
    public SaveAnswerResponse saveAnswer(@PathVariable Long attemptId,
                                         @PathVariable Long questionId,
                                         @RequestBody(required = false) SaveAnswerRequest body) {
        return quizAttemptService.saveAnswer(attemptId, questionId, body);
    }

    /** QZ-08: Student nộp thủ công toàn bộ bộ đáp án đang hiện trên màn hình. */
    @PostMapping("/attempts/{attemptId}/submit")
    public SubmitAttemptResponse submitAttempt(@PathVariable Long attemptId,
                                               @RequestBody(required = false) SubmitAttemptRequest body) {
        return quizAttemptService.submitAttempt(attemptId, body);
    }
}
