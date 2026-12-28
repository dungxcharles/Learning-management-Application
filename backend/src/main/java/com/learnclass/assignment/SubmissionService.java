package com.learnclass.assignment;

import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.ClassService;
import com.learnclass.classes.dto.MemberResponse;
import com.learnclass.common.BusinessException;
import com.learnclass.common.EligibilityPolicy;
import com.learnclass.notification.NotificationProducer;
import com.learnclass.storage.AllowedType;
import com.learnclass.storage.FileStorageService;
import com.learnclass.storage.StoredFile;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.InputStreamResource;
import com.learnclass.user.Role;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.time.Instant;

@Service
class SubmissionService {
    record SubmitResult(AssignmentResponse.OwnSubmission submission, boolean created) {}
    private final AssignmentRepository assignments;
    private final ClassRepository classRepository;
    private final ClassMemberRepository members;
    private final SubmissionRepository submissions;
    private final SubmissionAccessPolicy policy;
    private final FileStorageService storage;
    private final ClassService classes;
    private final SubmissionProcessingRegistry processing;
    private final NotificationProducer notificationProducer;

    SubmissionService(AssignmentRepository assignments, ClassRepository classRepository,
                      ClassMemberRepository members, SubmissionRepository submissions,
                      SubmissionAccessPolicy policy, FileStorageService storage,
                      ClassService classes, SubmissionProcessingRegistry processing,
                      NotificationProducer notificationProducer) {
        this.assignments = assignments;
        this.classRepository = classRepository;
        this.members = members;
        this.submissions = submissions;
        this.policy = policy;
        this.storage = storage;
        this.classes = classes;
        this.processing = processing;
        this.notificationProducer = notificationProducer;
    }

    @Transactional(readOnly = true)
    public List<TeacherSubmissionResponse> eligibleMembers(Long assignmentId) {
        Assignment assignment = assignments.findById(assignmentId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        // CL-02 validates Teacher ownership before returning current class members.
        List<MemberResponse> current = classes.getMembers(assignment.getClassId());
        if (assignment.getDeadline() == null) return List.of();
        // CL-06.04: cùng tiêu chí §5.5 với Quiz — Student vào lớp sau hạn không nằm trong mẫu số.
        List<MemberResponse> eligible = current.stream()
                .filter(member -> EligibilityPolicy.isEligible(member.joinedAt(), assignment.getDeadline())).toList();
        // Snapshot processing before querying submissions to avoid a false Missing
        // when the first upload commits between the two observations.
        Map<Long, Boolean> processingSnapshot = eligible.stream().collect(Collectors.toMap(MemberResponse::id,
                member -> processing.hasOnTime(assignmentId, member.id(), assignment.getDeadline())));
        Map<Long, Submission> byStudent = submissions.findByAssignmentId(assignmentId).stream()
                .collect(Collectors.toMap(Submission::getStudentId, Function.identity()));
        Instant now = Instant.now();
        return eligible.stream()
                .map(member -> {
                    Submission submission = byStudent.get(member.id());
                    boolean onTimeProcessing = processingSnapshot.get(member.id());
                    String status = AssignmentStudentStatus.resolve(member.joinedAt(), assignment.getDeadline(), now,
                            submission, onTimeProcessing);
                    return new TeacherSubmissionResponse(member.id(), member.username(), member.displayName(), member.joinedAt(),
                            status, submission == null ? null : submission.getId(),
                            submission == null ? null : submission.getOriginalFileName(),
                            submission == null ? null : submission.getSubmittedAt(), onTimeProcessing,
                            submission == null ? null : submission.getScore(), submission == null ? null : submission.getFeedback(),
                            submission == null ? null : submission.getGradedAt(),
                            submission == null ? null : SubmissionFileVersion.of(submission));
                }).toList();
    }

    @Transactional
    public SubmitResult submit(Long id, User user, MultipartFile file, SubmissionReceipt receipt) {
        Assignment assignment = assignments.lockById(id)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        // Lock the same membership row used by CL-04 before checking or writing activity.
        members.lockByClassIdAndStudentId(assignment.getClassId(), user.getId())
                .orElseThrow(() -> new BusinessException(403, "FORBIDDEN", "Bạn không thuộc lớp học"));
        policy.validate(assignment, user, file, receipt);
        Submission existing = submissions.findByAssignmentIdAndStudentId(id, user.getId()).orElse(null);
        String previousPath = existing == null ? null : existing.getStoredFilePath();
        StoredFile stored = storage.store(file, AllowedType.AS);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) storage.delete(previousPath);
                else storage.delete(stored.storedPath());
            }
        });
        boolean created = existing == null;
        if (created) existing = new Submission(id, user.getId(), stored, receipt.receivedAt());
        else existing.replaceFile(stored, receipt.receivedAt());
        Submission saved = submissions.saveAndFlush(existing);
        if (created) {
            // Read Clazz without acquiring a classes row lock to preserve classes -> assignment lock order.
            classRepository.findById(assignment.getClassId())
                    .ifPresent(clazz -> notificationProducer.onAssignmentSubmitted(
                            saved, assignment, clazz.getTeacherId(), user.getId()));
        }
        return new SubmitResult(new AssignmentResponse.OwnSubmission(saved.getId(), saved.getOriginalFileName(), saved.getSubmittedAt(), saved.getScore(), saved.getFeedback(), saved.getGradedAt()), created);
    }

    @Transactional(readOnly = true)
    public AssignmentDownload download(Long submissionId, User user) {
        Submission submission = submissions.findById(submissionId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài nộp"));
        Assignment assignment = assignments.findById(submission.getAssignmentId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        if (user.getRole() == Role.TEACHER) {
            classes.getMembers(assignment.getClassId()); // Reuse CL's owner authorization.
        } else if (user.getRole() != Role.STUDENT || !submission.getStudentId().equals(user.getId())
                || !members.existsByClassIdAndStudentId(assignment.getClassId(), user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền tải bài nộp này");
        }
        try {
            return new AssignmentDownload(new InputStreamResource(storage.openStream(submission.getStoredFilePath())),
                    submission.getOriginalFileName(), submission.getFileSize(), SubmissionFileVersion.of(submission));
        } catch (IOException ex) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy file bài nộp");
        }
    }
}
