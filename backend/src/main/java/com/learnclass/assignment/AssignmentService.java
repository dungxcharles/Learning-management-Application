package com.learnclass.assignment;

import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.common.DbClock;
import com.learnclass.common.DeadlineRange;
import com.learnclass.notification.NotificationEventStore;
import com.learnclass.notification.NotificationProducer;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.storage.AllowedType;
import com.learnclass.storage.FileStorageService;
import com.learnclass.storage.StoredFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.InputStreamResource;
import java.io.IOException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Objects;

@Service
public class AssignmentService {
    private final AssignmentRepository assignments;
    private final ClassRepository classes;
    private final ClassMemberRepository members;
    private final SubmissionRepository submissions;
    private final FileStorageService storage;
    private final SubmissionProcessingRegistry processing;
    private final NotificationProducer notificationProducer;
    private final DbClock dbClock;

    public AssignmentService(AssignmentRepository assignments, ClassRepository classes, ClassMemberRepository members,
                             SubmissionRepository submissions, FileStorageService storage, SubmissionProcessingRegistry processing,
                             NotificationProducer notificationProducer, DbClock dbClock) {
        this.assignments = assignments;
        this.classes = classes;
        this.members = members;
        this.submissions = submissions;
        this.storage = storage;
        this.processing = processing;
        this.notificationProducer = notificationProducer;
        this.dbClock = dbClock;
    }

    @Transactional
    public AssignmentResponse createDraft(Long classId, String rawTitle, String rawInstructions, Instant deadline, MultipartFile file) {
        Clazz clazz = classes.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);

        Map<String, String> errors = new LinkedHashMap<>();
        String title = rawTitle == null ? "" : rawTitle.trim();
        if (title.length() < 3 || title.length() > 200) {
            errors.put("title", "Tiêu đề phải từ 3 đến 200 ký tự");
        }
        String instructions = rawInstructions == null ? null : rawInstructions.trim();
        if (instructions != null && instructions.length() > 5000) {
            errors.put("instructions", "Yêu cầu tối đa 5000 ký tự");
        }
        if (DeadlineRange.isOutside(deadline)) errors.put("deadline", DeadlineRange.MESSAGE);
        if (file != null && file.getOriginalFilename() != null && file.getOriginalFilename().length() > 255) {
            errors.put("file", "Tên file tối đa 255 ký tự");
        }
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        }
        if (instructions != null && instructions.isEmpty()) instructions = null;
        StoredFile stored = file == null ? null : storage.store(file, AllowedType.AS);
        if (stored != null) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) storage.delete(stored.storedPath());
                }
            });
        }
        Instant persistedDeadline = deadline == null ? null : deadline.truncatedTo(ChronoUnit.MICROS);
        Assignment assignment = new Assignment(clazz.getId(), title, instructions, persistedDeadline,
                stored == null ? null : stored.originalName(), stored == null ? null : stored.storedPath(),
                stored == null ? null : stored.size());
        return AssignmentResponse.from(assignments.saveAndFlush(assignment));
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> listDrafts(Long classId) {
        Clazz clazz = classes.findById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        User user = CurrentUser.get();
        if (user.getRole() == Role.TEACHER && clazz.getTeacherId().equals(user.getId())) {
            return assignments.findByClassIdOrderByCreatedAtDescIdDesc(classId).stream().map(AssignmentResponse::from).toList();
        }
        if (user.getRole() == Role.STUDENT && members.existsByClassIdAndStudentId(classId, user.getId())) {
            return assignments.findByClassIdAndStatusOrderByCreatedAtDescIdDesc(classId, AssignmentStatus.PUBLISHED)
                    .stream().map(assignment -> studentResponse(assignment, user.getId())).toList();
        }
        throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền xem bài tập của lớp này");
    }

    @Transactional
    public AssignmentResponse publish(Long assignmentId) {
        // STAB-10.03: đọc scalar classId không nạp entity vào L1 cache → khóa `classes` → khóa `assignment` → kiểm lại quyền/trạng thái mới nhất
        Long classId = assignments.findClassIdById(assignmentId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        Clazz clazz = classes.lockById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        Assignment assignment = assignments.lockById(assignmentId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        if (!assignment.getClassId().equals(clazz.getId())) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập");
        }
        User actor = CurrentUser.get();
        validateForPublish(assignment, clazz, actor, dbClock.now());
        // STAB-10.03: linearization clock_timestamp() taken after locks & validation under FOR SHARE on notification_state
        NotificationEventStore.LinearizationState state = notificationProducer.lockStateAndFetchClock();
        Instant publishNow = state.serverNow();
        validateForPublish(assignment, clazz, actor, publishNow);
        assignment.publish(publishNow);
        Assignment saved = assignments.saveAndFlush(assignment);
        notificationProducer.onAssignmentPublished(saved, actor.getId(), state);
        return AssignmentResponse.from(saved);
    }

    @Transactional
    public AssignmentResponse update(Long assignmentId, String rawTitle, String rawInstructions,
                                     Instant deadline, MultipartFile file, boolean removeAttachment) {
        Assignment assignment = assignments.lockById(assignmentId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        Clazz clazz = classes.findById(assignment.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);
        // Submission and grading writers take this same assignment lock, so these
        // counts reflect the state when the edit is actually applied.
        boolean hasSubmission = submissions.existsByAssignmentId(assignmentId);
        boolean hasGraded = hasSubmission && submissions.existsByAssignmentIdAndScoreIsNotNull(assignmentId);
        boolean published = assignment.getStatus() == AssignmentStatus.PUBLISHED;
        String title = rawTitle == null ? "" : rawTitle.trim();
        String instructions = rawInstructions == null && published ? assignment.getInstructions()
                : rawInstructions == null ? null : rawInstructions.trim();
        Instant nextDeadline = deadline == null && published ? assignment.getDeadline() : deadline;
        // Avoid treating a round-tripped API deadline as an edit after DB rounding.
        if (nextDeadline != null) nextDeadline = nextDeadline.truncatedTo(ChronoUnit.MICROS);
        Map<String, String> errors = new LinkedHashMap<>();
        if (title.length() < 3 || title.length() > 200) errors.put("title", "Tiêu đề phải từ 3 đến 200 ký tự");
        if (instructions != null && instructions.length() > 5000) errors.put("instructions", "Yêu cầu tối đa 5000 ký tự");
        if (DeadlineRange.isOutside(deadline)) errors.put("deadline", DeadlineRange.MESSAGE);
        if (file != null && file.getOriginalFilename() != null && file.getOriginalFilename().length() > 255) errors.put("file", "Tên file tối đa 255 ký tự");
        if (file != null && removeAttachment) errors.put("file", "Không thể vừa thay vừa xóa file đề");
        if (published && (instructions == null || instructions.isEmpty())) errors.put("instructions", "Yêu cầu bài tập là bắt buộc");
        if (instructions != null && instructions.isEmpty()) instructions = null;
        if (hasSubmission && !Objects.equals(instructions, assignment.getInstructions())) {
            throw new BusinessException(409, "ASSIGNMENT_INSTRUCTIONS_LOCKED", "Không thể sửa yêu cầu khi đã có bài nộp");
        }
        if (hasSubmission && (file != null || (removeAttachment && assignment.getAttachmentStoredPath() != null))) {
            throw new BusinessException(409, "ASSIGNMENT_ATTACHMENT_LOCKED", "Không thể thay hoặc xóa file đề khi đã có bài nộp");
        }
        if (!errors.isEmpty()) throw new BusinessException(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", errors);
        if (published && !Objects.equals(nextDeadline, assignment.getDeadline())) {
            if (hasGraded) {
                throw new BusinessException(409, "ASSIGNMENT_DEADLINE_LOCKED", "Không thể đổi hạn khi đã có bài chấm");
            }
            if (hasSubmission && (nextDeadline == null || !nextDeadline.isAfter(assignment.getDeadline()))) {
                throw new BusinessException(409, "ASSIGNMENT_DEADLINE_SHORTENED", "Không thể rút ngắn hạn khi đã có bài nộp");
            }
            if (nextDeadline == null || !nextDeadline.isAfter(Instant.now())) {
                throw new BusinessException(400, "VALIDATION_ERROR", "Hạn mới phải ở trong tương lai",
                        Map.of("deadline", "Hạn mới phải ở trong tương lai"));
            }
        }
        if (file != null) {
            StoredFile stored = storage.store(file, AllowedType.AS);
            String previous = assignment.getAttachmentStoredPath();
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCompletion(int status) {
                    if (status == STATUS_COMMITTED) storage.delete(previous);
                    else storage.delete(stored.storedPath());
                }
            });
            assignment.replaceAttachment(stored.originalName(), stored.storedPath(), stored.size());
        } else if (removeAttachment && assignment.getAttachmentStoredPath() != null) {
            String previous = assignment.getAttachmentStoredPath();
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCompletion(int status) {
                    if (status == STATUS_COMMITTED) storage.delete(previous);
                }
            });
            assignment.removeAttachment();
        }
        assignment.updateDraft(title, instructions, nextDeadline);
        return AssignmentResponse.from(assignments.saveAndFlush(assignment));
    }

    @Transactional
    public void delete(Long assignmentId) {
        Assignment assignment = assignments.lockById(assignmentId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        Clazz clazz = classes.findById(assignment.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        requireOwner(clazz);
        // Submit uses this same row lock. Recheck after acquiring it, even for a stale confirmation.
        if (submissions.existsByAssignmentId(assignmentId)) {
            throw new BusinessException(409, "ASSIGNMENT_HAS_SUBMISSIONS", "Không thể xóa bài tập đã có bài nộp");
        }
        String attachment = assignment.getAttachmentStoredPath();
        assignments.delete(assignment);
        assignments.flush();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { storage.delete(attachment); }
        });
    }

    @Transactional(readOnly = true)
    public AssignmentResponse getDraft(Long id) {
        Assignment assignment = assignments.findById(id)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        Clazz clazz = classes.findById(assignment.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        User user = CurrentUser.get();
        if (user.getRole() == Role.TEACHER && clazz.getTeacherId().equals(user.getId())) {
            return AssignmentResponse.from(assignment);
        }
        if (user.getRole() == Role.STUDENT && members.existsByClassIdAndStudentId(clazz.getId(), user.getId())) {
            if (assignment.getStatus() != AssignmentStatus.PUBLISHED) {
                throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập");
            }
            return studentResponse(assignment, user.getId());
        }
        throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền xem bài tập này");
    }

    private AssignmentResponse studentResponse(Assignment assignment, Long studentId) {
        ClassMember membership = members.findByClassIdAndStudentId(assignment.getClassId(), studentId)
                .orElseThrow(() -> new BusinessException(403, "FORBIDDEN", "Bạn không thuộc lớp học"));
        // Read the in-flight marker before the database: a marker is removed only
        // after commit, so an absent marker followed by a DB read cannot combine a
        // pre-commit empty result with a post-commit registry state.
        boolean onTimeProcessing = processing.hasOnTime(assignment.getId(), studentId, assignment.getDeadline());
        Submission submission = submissions.findByAssignmentIdAndStudentId(assignment.getId(), studentId).orElse(null);
        Instant now = Instant.now();
        // CL-06.04: trạng thái theo tiêu chí chung §5.5 (EligibilityPolicy) qua AssignmentStudentStatus.
        String status = AssignmentStudentStatus.resolve(membership.getJoinedAt(), assignment.getDeadline(), now, submission,
                onTimeProcessing);
        return AssignmentResponse.from(assignment, status, submission, now);
    }

    @Transactional(readOnly = true)
    public AssignmentDownload downloadAttachment(Long id) {
        getDraft(id); // shared owner/member and publication checks
        Assignment assignment = assignments.findById(id)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        if (assignment.getAttachmentStoredPath() == null) {
            throw new BusinessException(404, "NOT_FOUND", "Bài tập không có file đề");
        }
        try {
            return new AssignmentDownload(new InputStreamResource(storage.openStream(assignment.getAttachmentStoredPath())),
                    assignment.getAttachmentOriginalName(), assignment.getAttachmentSize());
        } catch (IOException e) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy file đề");
        }
    }

    private static void requireOwner(Clazz clazz) {
        requireOwner(clazz, CurrentUser.get());
    }

    static void requireOwner(Clazz clazz, User user) {
        if (user.getRole() != Role.TEACHER || !clazz.getTeacherId().equals(user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới có quyền này");
        }
    }

    /** AS-02.01: inspect only; the transactional caller performs the transition. */
    static void validateForPublish(Assignment assignment, Clazz clazz, User user, Instant now) {
        requireOwner(clazz, user);
        if (assignment.getStatus() != AssignmentStatus.DRAFT) {
            throw new BusinessException(409, "ASSIGNMENT_ALREADY_PUBLISHED", "Bài tập đã được giao");
        }
        Map<String, String> errors = new LinkedHashMap<>();
        String title = assignment.getTitle() == null ? "" : assignment.getTitle().trim();
        if (title.length() < 3 || title.length() > 200) {
            errors.put("title", "Tiêu đề phải từ 3 đến 200 ký tự");
        }
        String instructions = assignment.getInstructions() == null ? "" : assignment.getInstructions().trim();
        if (instructions.isEmpty() || instructions.length() > 5000) {
            errors.put("instructions", "Yêu cầu bài tập là bắt buộc và tối đa 5000 ký tự");
        }
        if (assignment.getDeadline() == null || !assignment.getDeadline().isAfter(now)) {
            errors.put("deadline", "Hạn nộp phải ở trong tương lai");
        }
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "VALIDATION_ERROR", "Bài tập chưa đủ điều kiện để giao", errors);
        }
    }
}
