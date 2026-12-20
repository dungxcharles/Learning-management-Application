package com.learnclass.assignment;

import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.Instant;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Serializes grading against both registration and the assignment lock used by replacement. */
@Service
class SubmissionGradeCoordinator {
    private final SubmissionRepository submissions;
    private final AssignmentRepository assignments;
    private final ClassRepository classes;
    private final SubmissionProcessingRegistry processing;
    private final TransactionTemplate transactions;

    SubmissionGradeCoordinator(SubmissionRepository submissions, AssignmentRepository assignments,
                               ClassRepository classes, SubmissionProcessingRegistry processing,
                               TransactionTemplate transactions) {
        this.submissions = submissions;
        this.assignments = assignments;
        this.classes = classes;
        this.processing = processing;
        this.transactions = transactions;
    }

    <T> T withCurrentSubmission(Long submissionId, User teacher, String fileVersion, Function<Submission, T> action) {
        return withCurrentSubmission(submissionId, teacher, fileVersion, (submission, assignment) -> action.apply(submission));
    }

    <T> T withCurrentSubmission(Long submissionId, User teacher, String fileVersion, BiFunction<Submission, Assignment, T> action) {
        Submission initial = submissions.findById(submissionId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài nộp"));
        Assignment current = assignments.findById(initial.getAssignmentId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
        Clazz clazz = classes.findById(current.getClassId())
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        AssignmentService.requireOwner(clazz, teacher);
        return processing.withGradingGate(initial.getAssignmentId(), initial.getStudentId(), () -> {
            // Check before waiting for the assignment row, so an in-flight upload gets an immediate 409.
            if (processing.hasOnTime(current.getId(), initial.getStudentId(), current.getDeadline())) throw pending();
            return transactions.execute(status -> {
                // STAB-10.03: thứ tự khóa chuẩn class -> assignment -> submission
                Clazz lockedClass = classes.lockById(current.getClassId())
                        .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
                Assignment locked = assignments.lockById(initial.getAssignmentId())
                        .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập"));
                if (!locked.getClassId().equals(lockedClass.getId())) {
                    throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài tập");
                }
                Submission submission = submissions.findById(submissionId)
                        .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài nộp"));
                if (!submission.getAssignmentId().equals(locked.getId())) {
                    throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy bài nộp");
                }
                SubmissionGradePolicy.requireEligible(submission, locked, lockedClass, teacher, Instant.now());
                if (processing.hasOnTime(locked.getId(), submission.getStudentId(), locked.getDeadline())) throw pending();
                if (!SubmissionFileVersion.of(submission).equals(fileVersion)) {
                    throw new BusinessException(409, "SUBMISSION_CHANGED", "File bài nộp đã thay đổi; hãy tải lại");
                }
                return action.apply(submission, locked);
            });
        });
    }

    private static BusinessException pending() {
        return new BusinessException(409, "SUBMISSION_PROCESSING", "Bài nộp đúng hạn đang được xử lý");
    }
}
