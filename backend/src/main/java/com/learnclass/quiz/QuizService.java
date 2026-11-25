package com.learnclass.quiz;

import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.quiz.dto.CreateQuizRequest;
import com.learnclass.quiz.dto.QuizResponse;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * QZ module service — Spec §7.4, §5.1, §8.2.
 *
 * QZ-01.02:
 *  - PESSIMISTIC_WRITE lock dòng `classes` trước khi insert Quiz (bàn giao CL-05.02).
 *  - Chỉ Teacher chủ lớp được tạo Quiz (403/404).
 *  - DRAFT chỉ bắt buộc title (3–200 sau trim); description ≤ 5000, timeLimit nếu có phải 1–180 phút.
 */
@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final ClassRepository classRepository;

    public QuizService(QuizRepository quizRepository, ClassRepository classRepository) {
        this.quizRepository = quizRepository;
        this.classRepository = classRepository;
    }

    // ================= QZ-01 =================

    @Transactional
    public QuizResponse createDraft(Long classId, CreateQuizRequest req) {
        Clazz clazz = classRepository.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);

        CreateQuizRequest body = req == null
                ? new CreateQuizRequest(null, null, null, null, null, null)
                : req;

        Map<String, String> errors = validateDraft(body);
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }

        Quiz quiz = new Quiz(
                clazz.getId(),
                body.title().trim(),
                normalizeDescription(body.description()),
                body.deadline(),
                body.timeLimit(),
                Boolean.TRUE.equals(body.shuffleQuestions()),
                Boolean.TRUE.equals(body.shuffleOptions())
        );
        return QuizResponse.from(quizRepository.saveAndFlush(quiz));
    }

    // ================= helpers =================

    /** Ma trận §4.2: Tạo/Sửa/Xóa/Giao Quiz — chỉ Teacher chủ lớp. */
    private static void requireOwner(Clazz clazz) {
        User user = CurrentUser.get();
        if (user.getRole() != Role.TEACHER || !clazz.getTeacherId().equals(user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới có quyền này");
        }
    }

    /** §5.1 & QZ-01: DRAFT bắt buộc title 3–200 sau trim; description ≤ 5000; timeLimit nếu có 1–180 phút. */
    private static Map<String, String> validateDraft(CreateQuizRequest req) {
        Map<String, String> errors = new LinkedHashMap<>();
        String title = req.title() == null ? "" : req.title().trim();
        if (title.isEmpty()) {
            errors.put("title", "Tiêu đề không được để trống");
        } else if (title.length() < 3 || title.length() > 200) {
            errors.put("title", "Tiêu đề phải từ 3 đến 200 ký tự");
        }
        if (req.description() != null && req.description().trim().length() > 5000) {
            errors.put("description", "Mô tả tối đa 5000 ký tự");
        }
        if (req.timeLimit() != null && (req.timeLimit() < 1 || req.timeLimit() > 180)) {
            errors.put("timeLimit", "Thời gian làm bài phải từ 1 đến 180 phút");
        }
        return errors;
    }

    private static String normalizeDescription(String raw) {
        if (raw == null) return null;
        String d = raw.trim();
        return d.isEmpty() ? null : d;
    }
}
