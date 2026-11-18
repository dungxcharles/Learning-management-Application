package com.learnclass.classes;

import com.learnclass.classes.dto.ClassResponse;
import com.learnclass.classes.dto.CreateClassRequest;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * CL-01 — Teacher tạo lớp, hệ thống tự sinh Join Code 6 ký tự duy nhất.
 *
 * CL-01.02: chủ lớp lấy từ phiên đã xác minh (CurrentUser), KHÔNG nhận từ payload;
 *           chỉ TEACHER được tạo → 403 FORBIDDEN (AC-CL-01).
 * CL-01.03: join code ^[A-Z0-9]{6}$; trùng thì sinh lại (tối đa 10 lần); race condition
 *           được unique constraint uq_classes_join_code bắt → thử mã mới.
 * Validation §5.1: name bắt buộc 3–150 (trim); description tùy chọn ≤ 5000.
 */
@Service
public class ClassService {

    private static final String CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;
    private static final int MAX_CODE_ATTEMPTS = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ClassRepository classRepository;

    public ClassService(ClassRepository classRepository) {
        this.classRepository = classRepository;
    }

    @Transactional
    public ClassResponse createClass(CreateClassRequest req) {
        // CL-01.02: chỉ Teacher, chủ lớp từ phiên
        if (CurrentUser.role() != Role.TEACHER) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher mới được tạo lớp");
        }
        User teacher = CurrentUser.get();

        // Validation §5.1
        Map<String, String> errors = new LinkedHashMap<>();
        String name = req.name() == null ? null : req.name().trim();
        if (name == null || name.isEmpty()) {
            errors.put("name", "Tên lớp không được để trống");
        } else if (name.length() < 3 || name.length() > 150) {
            errors.put("name", "Tên lớp phải từ 3 đến 150 ký tự");
        }
        String description = req.description() == null ? null : req.description().trim();
        if (description != null && description.length() > 5000) {
            errors.put("description", "Mô tả tối đa 5000 ký tự");
        }
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }

        // CL-01.03: sinh mã duy nhất, race → unique constraint → thử lại
        for (int attempt = 0; attempt < MAX_CODE_ATTEMPTS; attempt++) {
            String code = generateJoinCode();
            if (classRepository.existsByJoinCode(code)) {
                continue;
            }
            Clazz clazz = new Clazz(name, description, code, teacher.getId());
            try {
                return ClassResponse.from(classRepository.save(clazz));
            } catch (DataIntegrityViolationException e) {
                // Mã vừa bị transaction khác chiếm (uq_classes_join_code) → thử mã mới
                if (attempt == MAX_CODE_ATTEMPTS - 1) {
                    throw new BusinessException(500, "INTERNAL_ERROR", "Không sinh được mã tham gia duy nhất");
                }
            }
        }
        throw new BusinessException(500, "INTERNAL_ERROR", "Không sinh được mã tham gia duy nhất");
    }

    private static String generateJoinCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
