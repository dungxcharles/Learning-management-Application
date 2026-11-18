package com.learnclass.classes;

import com.learnclass.classes.dto.ClassResponse;
import com.learnclass.classes.dto.CreateClassRequest;
import com.learnclass.classes.dto.JoinClassRequest;
import com.learnclass.classes.dto.JoinClassResponse;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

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
    private static final Pattern JOIN_CODE_PATTERN = Pattern.compile("^[A-Z0-9]{6}$");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ClassRepository classRepository;
    private final ClassMemberRepository memberRepository;
    private final TransactionTemplate txTemplate;

    public ClassService(ClassRepository classRepository,
                        ClassMemberRepository memberRepository,
                        PlatformTransactionManager txManager) {
        this.classRepository = classRepository;
        this.memberRepository = memberRepository;
        this.txTemplate = new TransactionTemplate(txManager);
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

    /**
     * CL-03 — Student tham gia lớp bằng Join Code (AC-CL-03, §11 case 1).
     *
     * CL-03.02: chuẩn hóa trim + UPPERCASE (§5.1); chỉ STUDENT được join (ma trận §4.2)
     *           → Teacher/role khác: 403. Mã sai định dạng: 400 fieldErrors.joinCode.
     * CL-03.01: mã đúng định dạng nhưng không tồn tại → 404 NOT_FOUND.
     * CL-03.03: đã là thành viên → 200 idempotent (trả joinedAt GỐC). Chưa → tạo membership
     *           joined_at = giờ server; race 2 request đồng thời bị uq_class_member chặn
     *           → catch DataIntegrityViolationException NGOÀI transaction (TransactionTemplate,
     *           saveAndFlush để exception ném qua repository proxy) → re-fetch và trả 200.
     */
    public JoinClassResponse joinClass(JoinClassRequest req) {
        // Vai trò trước (ma trận §4.2: Teacher không tham gia lớp)
        if (CurrentUser.role() != Role.STUDENT) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Student mới được tham gia lớp bằng mã");
        }
        User student = CurrentUser.get();

        // Chuẩn hóa + kiểm định dạng §5.1
        String code = req.joinCode() == null ? "" : req.joinCode().trim().toUpperCase();
        if (!JOIN_CODE_PATTERN.matcher(code).matches()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ",
                    Map.of("joinCode", "Mã tham gia phải gồm đúng 6 ký tự chữ in hoa hoặc số"));
        }

        Clazz clazz = classRepository.findByJoinCode(code)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp với mã này"));

        // Đã là thành viên → idempotent 200, joinedAt gốc
        var existing = memberRepository.findByClassIdAndStudentId(clazz.getId(), student.getId());
        if (existing.isPresent()) {
            return JoinClassResponse.of(clazz, existing.get());
        }

        // Chưa là thành viên → ghi trong transaction riêng; race → unique constraint
        try {
            return txTemplate.execute(tx -> {
                ClassMember m = memberRepository.saveAndFlush(
                        new ClassMember(clazz.getId(), student.getId(), Instant.now()));
                return JoinClassResponse.of(clazz, m);
            });
        } catch (DataIntegrityViolationException e) {
            // §11 case 1: request đồng thời — chỉ một bản ghi thắng, bên thua nhận bản ghi thắng
            ClassMember winner = memberRepository.findByClassIdAndStudentId(clazz.getId(), student.getId())
                    .orElseThrow(() -> new BusinessException(500, "INTERNAL_ERROR", "Lỗi đồng thời khi tham gia lớp"));
            return JoinClassResponse.of(clazz, winner);
        }
    }
}
