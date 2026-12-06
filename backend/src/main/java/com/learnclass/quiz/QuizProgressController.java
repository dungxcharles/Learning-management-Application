package com.learnclass.quiz;

import com.learnclass.common.BusinessException;
import com.learnclass.quiz.dto.QuizProgressResponse;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class QuizProgressController {
    private final QuizProgressService progress;

    public QuizProgressController(QuizProgressService progress) { this.progress = progress; }

    @GetMapping("/classes/{classId}/progress")
    public QuizProgressResponse get(@PathVariable Long classId,
                                    @RequestParam(required = false) String type,
                                    @RequestParam(required = false) Long id) {
        if (!"quiz".equals(type) || id == null) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Cần loại tiến độ và mã Quiz hợp lệ",
                    Map.of(id == null ? "id" : "type", "Giá trị không hợp lệ"));
        }
        return progress.getProgress(classId, id);
    }
}
