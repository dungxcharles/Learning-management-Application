package com.learnclass.classes;

import com.learnclass.classes.dto.ClassDetailResponse;
import com.learnclass.classes.dto.ClassListItemResponse;
import com.learnclass.classes.dto.ClassResponse;
import com.learnclass.classes.dto.CreateClassRequest;
import com.learnclass.classes.dto.JoinClassRequest;
import com.learnclass.classes.dto.JoinClassResponse;
import com.learnclass.classes.dto.MemberResponse;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.common.DbClock;
import com.learnclass.notification.NotificationProducer;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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
    private final UserHiddenClassRepository userHiddenClassRepository;
    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate txTemplate;
    private final DbClock dbClock;
    private final NotificationProducer notificationProducer;

    public ClassService(ClassRepository classRepository,
                        ClassMemberRepository memberRepository,
                        UserHiddenClassRepository userHiddenClassRepository,
                        UserRepository userRepository,
                        JdbcTemplate jdbcTemplate,
                        PlatformTransactionManager txManager,
                        DbClock dbClock,
                        NotificationProducer notificationProducer) {
        this.classRepository = classRepository;
        this.memberRepository = memberRepository;
        this.userHiddenClassRepository = userHiddenClassRepository;
        this.userRepository = userRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.txTemplate = new TransactionTemplate(txManager);
        this.dbClock = dbClock;
        this.notificationProducer = notificationProducer;
    }

    /** Không @Transactional: sau lỗi trùng mã, transaction PostgreSQL đã hỏng nên mỗi lần thử cần transaction riêng (SUP-14). */
    public ClassResponse createClass(CreateClassRequest req) {
        // CL-01.02: chỉ Teacher, chủ lớp từ phiên
        if (CurrentUser.role() != Role.TEACHER) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher mới được tạo lớp");
        }
        User teacher = CurrentUser.get();

        // Validation §5.1 (dùng chung với CL-02.03 update)
        Map<String, String> errors = validateClassFields(req.name(), req.description());
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }
        String name = req.name().trim();
        String description = normalizeDescription(req.description());

        // CL-01.03: sinh mã duy nhất, race → unique constraint → thử lại
        for (int attempt = 0; attempt < MAX_CODE_ATTEMPTS; attempt++) {
            String code = generateJoinCode();
            if (classRepository.existsByJoinCode(code)) {
                continue;
            }
            Clazz clazz = new Clazz(name, description, code, teacher.getId());
            try {
                return txTemplate.execute(tx -> ClassResponse.from(classRepository.saveAndFlush(clazz)));
            } catch (DataIntegrityViolationException e) {
                // Mã vừa bị transaction khác chiếm → thử mã mới; vi phạm khác không tự hết khi thử lại
                if (e.getMessage() == null || !e.getMessage().contains("uq_classes_join_code")) {
                    throw e;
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
        String code = req.joinCode() == null ? "" : req.joinCode().trim().toUpperCase(Locale.ROOT);
        if (!JOIN_CODE_PATTERN.matcher(code).matches()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ",
                    Map.of("joinCode", "Mã tham gia phải gồm đúng 6 ký tự chữ in hoa hoặc số"));
        }

        Clazz found = classRepository.findByJoinCode(code)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp với mã này"));

        // STAB-10.03 (STAB-06.02): đọc classId không khóa → khóa dòng `classes` trước → kiểm lại
        // tồn tại & membership → ghi `joined_at = PostgreSQL clock_timestamp()` sau khóa lớp.
        try {
            return txTemplate.execute(tx -> {
                Clazz lockedClass = classRepository.lockById(found.getId())
                        .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp với mã này"));
                var existing = memberRepository.findByClassIdAndStudentId(lockedClass.getId(), student.getId());
                if (existing.isPresent()) {
                    boolean hidden = userHiddenClassRepository.existsByIdUserIdAndIdClassId(
                            student.getId(), lockedClass.getId());
                    return JoinClassResponse.of(lockedClass, existing.get(), true, hidden);
                }
                Instant serverJoinedAt = dbClock.now();
                ClassMember m = memberRepository.saveAndFlush(
                        new ClassMember(lockedClass.getId(), student.getId(), serverJoinedAt));
                // SUP-13: membership mới luôn bắt đầu ở Active, kể cả khi còn sót trạng thái ẩn cũ
                userHiddenClassRepository.deleteByUserIdAndClassId(student.getId(), lockedClass.getId());
                notificationProducer.onClassMemberJoined(m, lockedClass, student);
                return JoinClassResponse.of(lockedClass, m, false, false);
            });
        } catch (DataIntegrityViolationException e) {
            // §11 case 1: lớp bảo vệ bổ sung nếu unique constraint kích hoạt đồng thời
            ClassMember winner = memberRepository.findByClassIdAndStudentId(found.getId(), student.getId())
                    .orElseThrow(() -> new BusinessException(500, "INTERNAL_ERROR", "Lỗi đồng thời khi tham gia lớp"));
            boolean hidden = userHiddenClassRepository.existsByIdUserIdAndIdClassId(student.getId(), found.getId());
            return JoinClassResponse.of(found, winner, true, hidden);
        }
    }

    // ================= CL-02 — danh sách / chi tiết / sửa lớp =================

    /**
     * Validation §5.1 dùng chung cho tạo lớp (CL-01) và sửa lớp (CL-02.03):
     * name bắt buộc 3–150 sau trim; description tùy chọn ≤ 5000.
     */
    private static Map<String, String> validateClassFields(String rawName, String rawDescription) {
        Map<String, String> errors = new LinkedHashMap<>();
        String name = rawName == null ? null : rawName.trim();
        if (name == null || name.isEmpty()) {
            errors.put("name", "Tên lớp không được để trống");
        } else if (name.length() < 3 || name.length() > 150) {
            errors.put("name", "Tên lớp phải từ 3 đến 150 ký tự");
        }
        String description = rawDescription == null ? null : rawDescription.trim();
        if (description != null && description.length() > 5000) {
            errors.put("description", "Mô tả tối đa 5000 ký tự");
        }
        return errors;
    }

    /** KT-009: mô tả rỗng sau trim lưu NULL, như Quiz và Document. */
    private static String normalizeDescription(String raw) {
        if (raw == null) return null;
        String description = raw.trim();
        return description.isEmpty() ? null : description;
    }

    /**
     * CL-02.01 & PB-04 (G08) — GET /classes?includeHidden=false|true theo vai trò:
     * - Teacher: các lớp SỞ HỮU (kèm joinCode).
     * - Student: các lớp ĐÃ THAM GIA (kèm joinedAt của mình, KHÔNG joinCode — U-14).
     * - includeHidden=false (mặc định): loại bỏ lớp bị chính currentUser ẩn trong user_hidden_class.
     * - includeHidden=true: trả đầy đủ kèm trường hidden=true|false.
     */
    @Transactional(readOnly = true)
    public List<ClassListItemResponse> listClasses() {
        return listClasses(false);
    }

    @Transactional(readOnly = true)
    public List<ClassListItemResponse> listClasses(boolean includeHidden) {
        User user = CurrentUser.get();
        Set<Long> hiddenClassIds = userHiddenClassRepository.findHiddenClassIdsByUserId(user.getId());
        if (user.getRole() == Role.TEACHER) {
            return classRepository.findByTeacherIdOrderByCreatedAtDesc(user.getId())
                    .stream()
                    .filter(c -> includeHidden || !hiddenClassIds.contains(c.getId()))
                    .map(c -> ClassListItemResponse.forOwner(c, hiddenClassIds.contains(c.getId())))
                    .toList();
        }
        List<ClassMember> memberships = memberRepository.findByStudentIdOrderByJoinedAtDesc(user.getId());
        Map<Long, Clazz> classesById = new HashMap<>();
        classRepository.findAllById(memberships.stream().map(ClassMember::getClassId).toList())
                .forEach(c -> classesById.put(c.getId(), c));
        List<ClassListItemResponse> result = new ArrayList<>();
        for (ClassMember m : memberships) {
            Clazz c = classesById.get(m.getClassId());
            if (c != null) {
                boolean hidden = hiddenClassIds.contains(c.getId());
                if (includeHidden || !hidden) {
                    result.add(ClassListItemResponse.forMember(c, m, hidden));
                }
            }
        }
        return result;
    }

    /**
     * CL-02.02 — GET /classes/{id} theo vai trò (ma trận §4.2 "Xem thông tin chung của lớp"):
     * - Teacher CHỦ lớp: đầy đủ (kèm joinCode, teacherId, teacherName).
     * - Student THÀNH VIÊN: thông tin chung + teacherName, KHÔNG joinCode (U-14, AC-CL-02).
     * - Teacher khác / Student ngoài lớp: 403, KHÔNG trả dữ liệu (TC-AU-04-01).
     * - Lớp không tồn tại: 404.
     */
    @Transactional(readOnly = true)
    public ClassDetailResponse getClassDetail(Long classId) {
        Clazz clazz = classRepository.findById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        User user = CurrentUser.get();
        String teacherName = userRepository.findById(clazz.getTeacherId())
                .map(User::getDisplayName).orElse(null);
        if (isClassOwner(clazz, user)) {
            return ClassDetailResponse.forOwner(clazz, teacherName);
        }
        if (user.getRole() == Role.STUDENT
                && memberRepository.existsByClassIdAndStudentId(classId, user.getId())) {
            return ClassDetailResponse.forMember(clazz, teacherName);
        }
        throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền xem lớp học này");
    }

    /**
     * CL-02.02 — GET /classes/{id}/members: CHỈ Teacher chủ lớp (U-14 — Student kể cả
     * thành viên cũng 403). Trả {id, username, displayName, joinedAt} theo joinedAt.
     */
    @Transactional(readOnly = true)
    public List<MemberResponse> getMembers(Long classId) {
        requireClassOwner(classId);
        List<ClassMember> members = memberRepository.findByClassIdOrderByJoinedAtAsc(classId);
        Map<Long, User> usersById = new HashMap<>();
        userRepository.findAllById(members.stream().map(ClassMember::getStudentId).toList())
                .forEach(u -> usersById.put(u.getId(), u));
        List<MemberResponse> result = new ArrayList<>();
        for (ClassMember m : members) {
            User u = usersById.get(m.getStudentId());
            if (u != null) {
                result.add(MemberResponse.of(u, m));
            }
        }
        return result;
    }

    /**
     * CL-02.03 — PUT /classes/{id}: chỉ Teacher CHỦ lớp được sửa; validation như CL-01
     * (name 3–150 trim, description ≤ 5000) → 400 fieldErrors. Thành công → 200 ClassResponse mới.
     * KT-001: khóa `classes` trước khi đọc để đua với xóa lớp trả 404 thay vì ghi đè dòng đã mất.
     */
    @Transactional
    public ClassResponse updateClass(Long classId, CreateClassRequest req) {
        Clazz clazz = classRepository.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        if (!isClassOwner(clazz, CurrentUser.get())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới có quyền này");
        }
        Map<String, String> errors = validateClassFields(req.name(), req.description());
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }
        clazz.setName(req.name().trim());
        clazz.setDescription(normalizeDescription(req.description()));
        Clazz saved = classRepository.save(clazz);
        boolean hidden = userHiddenClassRepository.existsByIdUserIdAndIdClassId(
                CurrentUser.get().getId(), saved.getId());
        return ClassResponse.from(saved, hidden);
    }

    /**
     * PB-04 (G08) — POST /classes/{id}/hide: ẩn lớp cá nhân (idempotent, ON CONFLICT DO NOTHING).
     * Chỉ Teacher chủ lớp hoặc Student thành viên của lớp được ẩn; ngoài quyền → 403, lớp mất → 404.
     * SUP-13: khóa `classes` trước khi kiểm membership (thứ tự classes → class_member) để không ghi trạng thái
     * ẩn cho người vừa rời hoặc bị xóa khỏi lớp.
     */
    @Transactional
    public void hideClass(Long classId) {
        User user = CurrentUser.get();
        Clazz clazz = classRepository.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireClassMemberOrOwner(clazz, user);
        userHiddenClassRepository.insertIgnore(user.getId(), classId);
    }

    /**
     * PB-04 (G08) — DELETE /classes/{id}/hide: hiện lại lớp đã ẩn (idempotent).
     * Cùng kiểm quyền chủ lớp / thành viên (403 ngoài quyền, 404 lớp không tồn tại).
     */
    @Transactional
    public void unhideClass(Long classId) {
        User user = CurrentUser.get();
        Clazz clazz = classRepository.findById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireClassMemberOrOwner(clazz, user);
        userHiddenClassRepository.deleteByUserIdAndClassId(user.getId(), classId);
    }

    private void requireClassMemberOrOwner(Clazz clazz, User user) {
        if (isClassOwner(clazz, user)) {
            return;
        }
        if (user.getRole() == Role.STUDENT
                && memberRepository.existsByClassIdAndStudentId(clazz.getId(), user.getId())) {
            return;
        }
        throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền thao tác với lớp học này");
    }

    /**
     * Điểm gắn kiểm "chủ lớp" mà AU-04.04 đã hẹn (ma trận §4.2, §11.10–11.11):
     * chỉ Teacher sở hữu lớp mới qua được; Teacher ngoài lớp / Student → 403 FORBIDDEN,
     * lớp không tồn tại → 404. Các case sau (DOC/QZ/AS/LP) tái sử dụng cơ chế này
     * cho tài nguyên con của lớp.
     */
    private Clazz requireClassOwner(Long classId) {
        Clazz clazz = classRepository.findById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        if (!isClassOwner(clazz, CurrentUser.get())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới có quyền này");
        }
        return clazz;
    }

    private static boolean isClassOwner(Clazz clazz, User user) {
        return user.getRole() == Role.TEACHER && clazz.getTeacherId().equals(user.getId());
    }

    // ================= CL-04 — rời lớp / xóa thành viên =================

    /**
     * CL-04.01 — POST /classes/{id}/leave (Student tự rời lớp):
     * lớp không tồn tại → 404; caller không phải STUDENT → 403 (Teacher gọi leave → 403);
     * Student không là thành viên lớp → 403; có hoạt động trong lớp → 409 (xem checkNoActivity);
     * hợp lệ → xóa membership, trả {"message":"Bạn đã rời lớp học"} ở controller.
     *
     * CL-04.03 — cơ chế khóa dùng chung (bàn giao Sprint 2, §11 case 5): trong transaction,
     * (1) PESSIMISTIC_WRITE lock dòng class_member (lockByClassIdAndStudentId),
     * (2) kiểm lại hasActivityInClass, (3) xóa. QZ-04 (bắt đầu làm bài) và AS-03 (nộp bài)
     * ở Sprint 2 PHẢI khóa dòng class_member tương tự trước khi ghi attempt/submission —
     * cùng một hàng khóa ⇒ không thể xảy ra đồng thời "xóa member" và "ghi hoạt động".
     */
    @Transactional
    public void leaveClass(Long classId) {
        // STAB-10.03: thứ tự khóa chuẩn class -> membership
        Clazz clazz = classRepository.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        User user = CurrentUser.get();
        if (user.getRole() != Role.STUDENT) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Student mới được tự rời lớp");
        }
        ClassMember membership = memberRepository.lockByClassIdAndStudentId(clazz.getId(), user.getId())
                .orElseThrow(() -> new BusinessException(403, "FORBIDDEN", "Bạn không phải thành viên của lớp này"));
        checkNoActivity(clazz.getId(), membership.getStudentId());
        memberRepository.delete(membership);
        memberRepository.flush();
        // RMK-05.01 (FUNC-01): dọn trạng thái ẩn cũ để nếu tham gia lại sẽ hiển thị ở Active classes.
        userHiddenClassRepository.deleteByUserIdAndClassId(membership.getStudentId(), clazz.getId());
    }

    /**
     * CL-04.01 — DELETE /classes/{id}/members/{studentId} (Teacher CHỦ lớp xóa thành viên):
     * kiểm quyền chủ lớp trên dòng `classes` đã khóa (Teacher ngoài lớp → 403, lớp không tồn tại → 404);
     * studentId không là thành viên → 404; có hoạt động trong lớp → 409; hợp lệ → xóa membership.
     */
    @Transactional
    public void removeMember(Long classId, Long studentId) {
        // STAB-10.03: thứ tự khóa chuẩn class -> membership
        Clazz clazz = classRepository.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        if (!isClassOwner(clazz, CurrentUser.get())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới có quyền này");
        }
        ClassMember membership = memberRepository.lockByClassIdAndStudentId(clazz.getId(), studentId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Thành viên không thuộc lớp này"));
        checkNoActivity(clazz.getId(), membership.getStudentId());
        memberRepository.delete(membership);
        memberRepository.flush();
        // RMK-05.01 (FUNC-01): dọn trạng thái ẩn cũ để nếu tham gia lại sẽ hiển thị ở Active classes.
        userHiddenClassRepository.deleteByUserIdAndClassId(membership.getStudentId(), clazz.getId());
    }

    /**
     * CL-04.02 — điều kiện 409, giới hạn ĐÚNG phạm vi lớp: chỉ tính Attempt/Submission
     * của học sinh đó trong LỚP ĐÓ (JOIN qua bảng cha đúng class_id); hoạt động ở lớp
     * khác không ảnh hưởng. Nếu có ít nhất 1 attempt HOẶC 1 submission → 409
     * MEMBER_HAS_ACTIVITY, KHÔNG xóa membership (transaction rollback giữ nguyên dữ liệu).
     */
    private void checkNoActivity(Long classId, Long studentId) {
        if (hasActivityInClass(classId, studentId)) {
            throw new BusinessException(409, "MEMBER_HAS_ACTIVITY",
                    "Thành viên đã có Quiz Attempt hoặc Assignment Submission trong lớp này");
        }
    }

    /**
     * CL-04.02 — kiểm hoạt động trong lớp qua JdbcTemplate (chưa có entity QuizAttempt/
     * Submission — Sprint 2 sẽ thay bằng repository check khi entity có thật, giữ nguyên
     * chữ ký method này để các chỗ gọi không đổi).
     */
    private boolean hasActivityInClass(Long classId, Long studentId) {
        Integer attempts = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM quiz_attempt qa JOIN quiz q ON qa.quiz_id = q.id "
                        + "WHERE qa.student_id = ? AND q.class_id = ?",
                Integer.class, studentId, classId);
        Integer submissions = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM submission s JOIN assignment a ON s.assignment_id = a.id "
                        + "WHERE s.student_id = ? AND a.class_id = ?",
                Integer.class, studentId, classId);
        return (attempts != null && attempts > 0) || (submissions != null && submissions > 0);
    }

    // ================= CL-05 — xóa lớp rỗng =================

    /**
     * CL-05 — DELETE /classes/{id}: chỉ Teacher CHỦ lớp (kiểm trên dòng đã lock);
     * lớp không tồn tại → 404. Điều kiện xóa (AC-CL-05, Spec §8.4 hard delete, KHÔNG cascade):
     * 0 class_member, 0 document, 0 quiz (kể cả DRAFT), 0 assignment (kể cả DRAFT).
     * Còn dữ liệu → 409 CLASS_NOT_EMPTY, message liệt kê rõ từng nhóm còn bao nhiêu bản ghi;
     * mọi bản ghi phụ thuộc giữ nguyên 100% (transaction rollback).
     *
     * Cơ chế khóa bàn giao Sprint 2 (giống CL-04.03): trong transaction, (1) PESSIMISTIC_WRITE
     * lock dòng class (lockById), (2) đếm lại 4 nhóm, (3) hard delete. DOC-01/QZ-01/AS-01 ở
     * Sprint 2 PHẢI khóa dòng class tương tự trước khi insert document/quiz/assignment —
     * cùng một hàng khóa ⇒ không thể xảy ra đồng thời "xóa lớp" và "tạo dữ liệu trong lớp".
     */
    @Transactional
    public void deleteClass(Long classId) {
        Clazz clazz = classRepository.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        if (!isClassOwner(clazz, CurrentUser.get())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới có quyền này");
        }

        // Đếm lại 4 nhóm SAU KHI đã lock dòng class (trong cùng transaction)
        long members = memberRepository.countByClassId(classId);
        long documents = countOf("document", classId);
        long quizzes = countOf("quiz", classId);
        long assignments = countOf("assignment", classId);

        List<String> reasons = new ArrayList<>();
        if (members > 0) reasons.add("còn " + members + " thành viên");
        if (documents > 0) reasons.add("còn " + documents + " tài liệu");
        if (quizzes > 0) reasons.add("còn " + quizzes + " quiz (kể cả bản nháp)");
        if (assignments > 0) reasons.add("còn " + assignments + " assignment (kể cả bản nháp)");
        if (!reasons.isEmpty()) {
            throw new BusinessException(409, "CLASS_NOT_EMPTY",
                    "Không thể xóa lớp vì " + String.join("; ", reasons));
        }

        classRepository.delete(clazz); // hard delete, không cascade (§8.4)
    }

    /**
     * CL-05.02 — đếm bản ghi theo class_id bằng JdbcTemplate (chưa có entity Document/Quiz/
     * Assignment — Sprint 2 sẽ thay bằng repository check khi entity có thật, giữ nguyên
     * chữ ký để các chỗ gọi không đổi). Đếm cả bản nháp (DRAFT) vì schema không phân biệt ở đây.
     */
    private long countOf(String table, Long classId) {
        Long n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE class_id = ?", Long.class, classId);
        return n == null ? 0 : n;
    }
}
