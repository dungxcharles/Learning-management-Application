package com.learnclass.quiz;

import com.learnclass.quiz.dto.CreateQuizRequest;
import com.learnclass.quiz.dto.QuizResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * QZ module REST controller — /api/v1/classes/{classId}/quizzes (docs/api.md, Spec §7.4).
 */
@RestController
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    /** QZ-01: Teacher chủ lớp tạo Quiz nháp (DRAFT). */
    @PostMapping("/classes/{classId}/quizzes")
    public ResponseEntity<QuizResponse> createDraft(
            @PathVariable Long classId,
            @RequestBody(required = false) CreateQuizRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(quizService.createDraft(classId, request));
    }
}
