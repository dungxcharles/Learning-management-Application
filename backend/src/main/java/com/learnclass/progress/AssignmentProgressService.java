package com.learnclass.progress;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentRepository;
import com.learnclass.assignment.AssignmentStatus;
import com.learnclass.assignment.AssignmentStudentStatus;
import com.learnclass.assignment.Submission;
import com.learnclass.assignment.SubmissionProcessingRegistry;
import com.learnclass.assignment.SubmissionRepository;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.common.EligibilityPolicy;
import com.learnclass.progress.dto.AssignmentProgressResponse;
import com.learnclass.progress.dto.ProgressStats;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import com.learnclass.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AssignmentProgressService {
    private final ClassRepository classes;
    private final AssignmentRepository assignments;
    private final ClassMemberRepository members;
    private final UserRepository users;
    private final SubmissionRepository submissions;
    private final SubmissionProcessingRegistry processing;

    public AssignmentProgressService(ClassRepository classes,
                                     AssignmentRepository assignments,
                                     ClassMemberRepository members,
                                     UserRepository users,
                                     SubmissionRepository submissions,
                                     SubmissionProcessingRegistry processing) {
        this.classes = classes;
        this.assignments = assignments;
        this.members = members;
        this.users = users;
        this.submissions = submissions;
        this.processing = processing;
    }

    @Transactional(readOnly = true)
    public AssignmentProgressResponse getProgress(Long classId, Long assignmentId) {
        return getProgressAt(classId, assignmentId, CurrentUser.get(), Instant.now().truncatedTo(ChronoUnit.MICROS));
    }

    @Transactional(readOnly = true)
    public AssignmentProgressResponse getProgressAt(Long classId, Long assignmentId, User user, Instant serverNow) {
        if (user == null) {
            throw new BusinessException(401, "UNAUTHORIZED", "Vui lòng đăng nhập");
        }
        if (user.getRole() != Role.TEACHER) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới được xem tiến độ");
        }
        Clazz clazz = classes.findById(classId)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy lớp học"));
        if (!clazz.getTeacherId().equals(user.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Chỉ Teacher chủ lớp mới được xem tiến độ");
        }
        // Scope the resource lookup to the already-authorized class before querying roster or submissions.
        Assignment assignment = assignments.findByIdAndClassId(assignmentId, classId)
                .filter(a -> a.getStatus() == AssignmentStatus.PUBLISHED)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy Assignment đã giao trong lớp"));

        Instant deadline = assignment.getDeadline();
        List<AssignmentProgressResponse.Student> rows;
        if (deadline == null) {
            rows = List.of();
        } else {
            List<ClassMember> eligible = members.findByClassIdOrderByJoinedAtAsc(classId).stream()
                    .filter(m -> EligibilityPolicy.isEligible(m.getJoinedAt(), deadline))
                    .sorted(Comparator.comparing(ClassMember::getJoinedAt).thenComparing(ClassMember::getStudentId))
                    .toList();

            // Snapshot in-flight on-time submissions before reading DB submissions to prevent
            // a false MISSING when a first upload commits between the two observations.
            Map<Long, Boolean> processingSnapshot = eligible.stream()
                    .collect(Collectors.toMap(
                            ClassMember::getStudentId,
                            m -> processing.hasOnTime(assignment.getId(), m.getStudentId(), deadline)));

            Map<Long, User> usersById = users.findAllById(
                            eligible.stream().map(ClassMember::getStudentId).toList()).stream()
                    .collect(Collectors.toMap(User::getId, Function.identity()));

            Map<Long, Submission> submissionsByStudent = submissions.findByAssignmentId(assignment.getId()).stream()
                    .collect(Collectors.toMap(Submission::getStudentId, Function.identity()));

            rows = eligible.stream()
                    .filter(m -> usersById.containsKey(m.getStudentId()))
                    .map(m -> {
                        User student = usersById.get(m.getStudentId());
                        Submission submission = submissionsByStudent.get(student.getId());
                        boolean onTimeProcessing = Boolean.TRUE.equals(processingSnapshot.get(student.getId()));
                        String status = AssignmentStudentStatus.resolve(
                                m.getJoinedAt(), deadline, serverNow, submission, onTimeProcessing);
                        return new AssignmentProgressResponse.Student(
                                student.getId(),
                                student.getUsername(),
                                student.getDisplayName(),
                                m.getJoinedAt(),
                                status,
                                submission == null ? null : submission.getId(),
                                submission == null ? null : submission.getSubmittedAt(),
                                onTimeProcessing,
                                submission == null ? null : submission.getScore(),
                                submission == null ? null : submission.getFeedback(),
                                submission == null ? null : submission.getGradedAt()
                        );
                    })
                    .toList();
        }

        ProgressStats stats = ProgressStatsCalculator.forAssignment(rows);
        return new AssignmentProgressResponse(
                new AssignmentProgressResponse.Item(
                        assignment.getId(),
                        classId,
                        assignment.getTitle(),
                        "assignment",
                        deadline
                ),
                serverNow,
                stats,
                rows
        );
    }
}
