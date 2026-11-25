package com.learnclass.quiz;

import com.learnclass.quiz.dto.QuizAttemptResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * QuizAttempt REST controller — /api/v1/quizzes/{quizId}/attempts (docs/api.md, Spec §7.4 QZ-04..QZ-10).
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
}
