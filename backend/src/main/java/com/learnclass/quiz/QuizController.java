package com.learnclass.quiz;

import com.learnclass.quiz.dto.CreateQuizRequest;
import com.learnclass.quiz.dto.QuestionResponse;
import com.learnclass.quiz.dto.QuizResponse;
import com.learnclass.quiz.dto.UpdateQuestionsRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * QZ module REST controller — /api/v1/classes/{classId}/quizzes, /api/v1/quizzes/{quizId} (docs/api.md, Spec §7.4).
 */
@RestController
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    /** QZ-01: Danh sách Quiz theo lớp (Teacher thấy cả DRAFT; Student chỉ thấy PUBLISHED). */
    @GetMapping("/classes/{classId}/quizzes")
    public List<QuizResponse> listByClass(@PathVariable Long classId) {
        return quizService.listByClass(classId);
    }

    /** QZ-01: Teacher chủ lớp tạo Quiz nháp (DRAFT). */
    @PostMapping("/classes/{classId}/quizzes")
    public ResponseEntity<QuizResponse> createDraft(
            @PathVariable Long classId,
            @RequestBody(required = false) CreateQuizRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(quizService.createDraft(classId, request));
    }

    /** QZ-01: Chi tiết Quiz (Teacher xem được DRAFT/PUBLISHED; Student chỉ xem được PUBLISHED). */
    @GetMapping("/quizzes/{quizId}")
    public QuizResponse getDetail(@PathVariable Long quizId) {
        return quizService.getDetail(quizId);
    }

    /** QZ-11: Teacher chủ lớp sửa cấu hình hoặc Title/Description/gia hạn theo trạng thái. */
    @PutMapping("/quizzes/{quizId}")
    public QuizResponse updateMetadata(
            @PathVariable Long quizId,
            @RequestBody(required = false) CreateQuizRequest request) {
        return quizService.updateMetadata(quizId, request);
    }

    @DeleteMapping("/quizzes/{quizId}")
    public ResponseEntity<Void> delete(@PathVariable Long quizId) {
        quizService.delete(quizId);
        return ResponseEntity.noContent().build();
    }

    /** QZ-02: Teacher chủ lớp xem danh sách câu hỏi và đáp án đúng để soạn đề. */
    @GetMapping("/quizzes/{quizId}/questions")
    public List<QuestionResponse> getQuestions(@PathVariable Long quizId) {
        return quizService.getQuestionsForTeacher(quizId);
    }

    /** QZ-02: Teacher chủ lớp cập nhật toàn bộ danh sách câu hỏi (4 lựa chọn, 1 đáp án đúng). */
    @PutMapping("/quizzes/{quizId}/questions")
    public List<QuestionResponse> replaceQuestions(
            @PathVariable Long quizId,
            @RequestBody(required = false) UpdateQuestionsRequest request) {
        return quizService.replaceQuestions(quizId, request);
    }

    /** QZ-03: Teacher chủ lớp giao Quiz (DRAFT -> PUBLISHED). */
    @PostMapping("/quizzes/{quizId}/publish")
    public QuizResponse publish(@PathVariable Long quizId) {
        return quizService.publish(quizId);
    }
}
