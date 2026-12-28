package com.learnclass.progress;

import com.learnclass.common.BusinessException;
import com.learnclass.quiz.QuizProgressService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class ProgressController {
    private final QuizProgressService quizProgress;
    private final AssignmentProgressService assignmentProgress;

    public ProgressController(QuizProgressService quizProgress, AssignmentProgressService assignmentProgress) {
        this.quizProgress = quizProgress;
        this.assignmentProgress = assignmentProgress;
    }

    @GetMapping("/classes/{classId}/progress")
    public Object get(@PathVariable Long classId,
                      @RequestParam(required = false) String type,
                      @RequestParam(required = false) Long id) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        boolean validType = "quiz".equals(type) || "assignment".equals(type);
        if (!validType) {
            fieldErrors.put("type", "Giá trị không hợp lệ");
        }
        if (id == null || id <= 0) {
            fieldErrors.put("id", "Giá trị không hợp lệ");
        }
        if (!fieldErrors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Cần loại tiến độ và mã bài hợp lệ", fieldErrors);
        }
        if ("quiz".equals(type)) {
            return quizProgress.getProgress(classId, id);
        }
        return assignmentProgress.getProgress(classId, id);
    }
}
