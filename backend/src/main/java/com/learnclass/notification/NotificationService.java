package com.learnclass.notification;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentRepository;
import com.learnclass.assignment.AssignmentStatus;
import com.learnclass.assignment.Submission;
import com.learnclass.assignment.SubmissionRepository;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.classes.Clazz;
import com.learnclass.common.BusinessException;
import com.learnclass.common.CurrentUser;
import com.learnclass.common.EligibilityPolicy;
import com.learnclass.document.Document;
import com.learnclass.document.DocumentRepository;
import com.learnclass.quiz.Quiz;
import com.learnclass.quiz.QuizRepository;
import com.learnclass.quiz.QuizStatus;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * STAB-10.01 notification query and mark-read service (contract STAB-06.02).
 *
 * <p>Recipient identity is always taken from the authenticated JWT session
 * ({@link CurrentUser#get()}); client-supplied recipientId/readAt values are
 * never accepted.</p>
 */
@Service
public class NotificationService {

    static final int DEFAULT_LIMIT = 20;
    static final int MIN_LIMIT = 1;
    static final int MAX_LIMIT = 100;
    static final String UNAVAILABLE_TITLE = "Content unavailable";
    static final String GENERIC_FORBIDDEN_MESSAGE = "Bạn không có quyền truy cập nội dung này";
    static final String GENERIC_NOT_FOUND_MESSAGE = "Nội dung không tồn tại";

    private enum TargetAccessStatus {
        AVAILABLE,
        FORBIDDEN,
        NOT_FOUND
    }

    private record TargetAccessDecision(TargetAccessStatus status, Clazz clazz) {
        static TargetAccessDecision available(Clazz clazz) {
            return new TargetAccessDecision(TargetAccessStatus.AVAILABLE, clazz);
        }

        static TargetAccessDecision forbidden() {
            return new TargetAccessDecision(TargetAccessStatus.FORBIDDEN, null);
        }

        static TargetAccessDecision notFound() {
            return new TargetAccessDecision(TargetAccessStatus.NOT_FOUND, null);
        }
    }

    private final NotificationRepository notificationRepository;
    private final ClassRepository classRepository;
    private final ClassMemberRepository classMemberRepository;
    private final DocumentRepository documentRepository;
    private final QuizRepository quizRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final JdbcTemplate jdbcTemplate;

    public NotificationService(
            NotificationRepository notificationRepository,
            ClassRepository classRepository,
            ClassMemberRepository classMemberRepository,
            DocumentRepository documentRepository,
            QuizRepository quizRepository,
            AssignmentRepository assignmentRepository,
            SubmissionRepository submissionRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this.notificationRepository = notificationRepository;
        this.classRepository = classRepository;
        this.classMemberRepository = classMemberRepository;
        this.documentRepository = documentRepository;
        this.quizRepository = quizRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public NotificationListResponse list(Integer limitParam, String cursorParam) {
        User currentUser = CurrentUser.get();
        int limit = validateLimit(limitParam);
        NotificationCursor cursor = parseOptionalCursor(cursorParam);
        Instant serverTime = fetchServerTime();

        if (currentUser.getRole() != Role.STUDENT && currentUser.getRole() != Role.TEACHER) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền truy cập thông báo");
        }

        Long recipientId = currentUser.getId();
        long unreadCount = notificationRepository.countByRecipientIdAndReadAtIsNull(recipientId);

        PageRequest pageRequest = PageRequest.of(0, limit + 1);
        List<Notification> fetched = cursor == null
                ? notificationRepository.findPageByRecipient(recipientId, pageRequest)
                : notificationRepository.findPageByRecipientAfterCursor(
                        recipientId, cursor.occurredAt(), cursor.id(), pageRequest);

        boolean hasMore = fetched.size() > limit;
        List<Notification> page = hasMore ? fetched.subList(0, limit) : fetched;
        String nextCursor = hasMore
                ? NotificationCursor.encode(
                        page.get(page.size() - 1).getEvent().getOccurredAt(),
                        page.get(page.size() - 1).getId())
                : null;

        List<NotificationItemResponse> items = projectItems(page, recipientId, currentUser.getRole());
        return new NotificationListResponse(items, unreadCount, nextCursor, serverTime);
    }

    @Transactional
    public NotificationReadResponse markRead(Long id) {
        User currentUser = CurrentUser.get();
        if (currentUser.getRole() != Role.STUDENT && currentUser.getRole() != Role.TEACHER) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền đánh dấu thông báo này");
        }
        if (id == null || id <= 0) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy thông báo");
        }

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy thông báo"));
        if (!notification.getRecipientId().equals(currentUser.getId())) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền đánh dấu thông báo này");
        }
        if (notification.getReadAt() != null) {
            return new NotificationReadResponse(notification.getId(), notification.getReadAt(), true);
        }

        int updated = notificationRepository.markReadIfUnread(id, currentUser.getId());
        if (updated == 0) {
            throw new BusinessException(404, "NOT_FOUND", "Không tìm thấy thông báo");
        }

        Notification refreshed = notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", "Không tìm thấy thông báo"));
        Instant readAt = refreshed.getReadAt();
        return new NotificationReadResponse(refreshed.getId(), readAt, readAt != null);
    }

    /**
     * PB-05.03 (AC-PB-NOTI-02): {@code PATCH /api/v1/notifications/read-all}.
     * Marks all currently unread notifications belonging to the authenticated user (Student or Teacher)
     * in one transaction without overwriting existing {@code read_at} timestamps or touching other accounts.
     */
    @Transactional
    public NotificationReadAllResponse markAllRead() {
        User currentUser = CurrentUser.get();
        if (currentUser.getRole() != Role.STUDENT && currentUser.getRole() != Role.TEACHER) {
            throw new BusinessException(403, "FORBIDDEN", "Bạn không có quyền đánh dấu thông báo");
        }
        int updatedCount = notificationRepository.markAllReadForRecipient(currentUser.getId());
        long unreadCount = notificationRepository.countByRecipientIdAndReadAtIsNull(currentUser.getId());
        Instant serverTime = fetchServerTime();
        return new NotificationReadAllResponse(updatedCount, unreadCount, serverTime);
    }

    /**
     * STAB-10.04 (contract STAB-06.02): {@code GET /api/v1/notifications/{id}/target}.
     *
     * <p>Shares {@link #evaluateTargetAccess} with {@link #list} so list availability
     * ({@code AVAILABLE}/{@code UNAVAILABLE}) and target resolution ({@code 200}/{@code 403}/{@code 404})
     * never diverge. Checks {@code STUDENT} role before hitting the database and checks class membership
     * before resource existence so lost class access never creates a resource-existence oracle.</p>
     */
    @Transactional(readOnly = true)
    public NotificationTargetResponse resolveTarget(Long id) {
        User currentUser = CurrentUser.get();
        Role recipientRole = currentUser.getRole();
        if (recipientRole != Role.STUDENT && recipientRole != Role.TEACHER) {
            throw new BusinessException(403, "FORBIDDEN", GENERIC_FORBIDDEN_MESSAGE);
        }
        if (id == null || id <= 0) {
            throw new BusinessException(404, "NOT_FOUND", GENERIC_NOT_FOUND_MESSAGE);
        }

        Notification notification = notificationRepository.findByIdWithEvent(id)
                .orElseThrow(() -> new BusinessException(404, "NOT_FOUND", GENERIC_NOT_FOUND_MESSAGE));
        Long recipientId = currentUser.getId();
        if (!notification.getRecipientId().equals(recipientId)) {
            throw new BusinessException(403, "FORBIDDEN", GENERIC_FORBIDDEN_MESSAGE);
        }

        NotificationEvent event = notification.getEvent();
        Long eventClassId = event.getClassId();

        Map<Long, Clazz> classes = new HashMap<>();
        Map<Long, ClassMember> memberships = new HashMap<>();
        if (eventClassId != null) {
            classRepository.findById(eventClassId).ifPresent(c -> classes.put(c.getId(), c));
            if (recipientRole == Role.STUDENT && classes.containsKey(eventClassId)) {
                classMemberRepository.findByClassIdAndStudentId(eventClassId, recipientId)
                        .ifPresent(m -> memberships.put(eventClassId, m));
            }
        }

        Map<Long, Document> documents = Map.of();
        Map<Long, Quiz> quizzes = Map.of();
        Map<Long, Assignment> assignments = Map.of();
        Map<Long, Submission> submissions = Map.of();

        Clazz loadedClass = eventClassId == null ? null : classes.get(eventClassId);
        if (loadedClass != null) {
            if (recipientRole == Role.TEACHER && recipientId.equals(loadedClass.getTeacherId())) {
                if (event.getType() == NotificationType.ASSIGNMENT_SUBMITTED) {
                    submissions = submissionRepository.findById(event.getSourceId())
                            .map(s -> Map.of(s.getId(), s))
                            .orElse(Map.of());
                    assignments = assignmentRepository.findById(event.getTargetId())
                            .map(a -> Map.of(a.getId(), a))
                            .orElse(Map.of());
                }
            } else if (recipientRole == Role.STUDENT && memberships.containsKey(eventClassId)) {
                switch (event.getType()) {
                    case DOCUMENT_UPLOADED -> documents = documentRepository.findById(event.getTargetId())
                            .map(d -> Map.of(d.getId(), d))
                            .orElse(Map.of());
                    case QUIZ_PUBLISHED -> quizzes = quizRepository.findById(event.getTargetId())
                            .map(q -> Map.of(q.getId(), q))
                            .orElse(Map.of());
                    case ASSIGNMENT_PUBLISHED -> assignments = assignmentRepository.findById(event.getTargetId())
                            .map(a -> Map.of(a.getId(), a))
                            .orElse(Map.of());
                    case ASSIGNMENT_GRADED, ASSIGNMENT_GRADE_UPDATED -> {
                        submissions = submissionRepository.findById(event.getSourceId())
                                .map(s -> Map.of(s.getId(), s))
                                .orElse(Map.of());
                        assignments = assignmentRepository.findById(event.getTargetId())
                                .map(a -> Map.of(a.getId(), a))
                                .orElse(Map.of());
                    }
                    case ASSIGNMENT_SUBMITTED, CLASS_MEMBER_JOINED -> {
                        // Teacher-only events: rejected as 403 in evaluateTargetAccess.
                    }
                }
            }
        }

        TargetAccessDecision decision = evaluateTargetAccess(
                event, recipientId, recipientRole, documents, quizzes, assignments, submissions, classes, memberships);
        return switch (decision.status()) {
            case AVAILABLE -> new NotificationTargetResponse(
                    event.getTargetType(),
                    decision.clazz().getId(),
                    event.getTargetId()
            );
            case FORBIDDEN -> throw new BusinessException(403, "FORBIDDEN", GENERIC_FORBIDDEN_MESSAGE);
            case NOT_FOUND -> throw new BusinessException(404, "NOT_FOUND", GENERIC_NOT_FOUND_MESSAGE);
        };
    }

    private int validateLimit(Integer limitParam) {
        int limit = limitParam == null ? DEFAULT_LIMIT : limitParam;
        if (limit < MIN_LIMIT || limit > MAX_LIMIT) {
            throw new BusinessException(
                    400,
                    "VALIDATION_ERROR",
                    "Dữ liệu đầu vào không hợp lệ",
                    Map.of("limit", "Giới hạn phải từ 1 đến 100")
            );
        }
        return limit;
    }

    private NotificationCursor parseOptionalCursor(String cursorParam) {
        if (cursorParam == null || cursorParam.isEmpty()) {
            return null;
        }
        return NotificationCursor.decode(cursorParam);
    }

    private Instant fetchServerTime() {
        OffsetDateTime dbTime = jdbcTemplate.queryForObject("SELECT clock_timestamp()", OffsetDateTime.class);
        return dbTime != null ? dbTime.toInstant() : Instant.now();
    }

    private List<NotificationItemResponse> projectItems(List<Notification> page, Long recipientId, Role recipientRole) {
        if (page.isEmpty()) {
            return List.of();
        }

        Set<Long> documentIds = new HashSet<>();
        Set<Long> quizIds = new HashSet<>();
        Set<Long> assignmentIds = new HashSet<>();
        Set<Long> submissionIds = new HashSet<>();

        for (Notification notification : page) {
            NotificationEvent event = notification.getEvent();
            switch (event.getType()) {
                case DOCUMENT_UPLOADED -> documentIds.add(event.getTargetId());
                case QUIZ_PUBLISHED -> quizIds.add(event.getTargetId());
                case ASSIGNMENT_PUBLISHED -> assignmentIds.add(event.getTargetId());
                case ASSIGNMENT_GRADED, ASSIGNMENT_GRADE_UPDATED, ASSIGNMENT_SUBMITTED -> {
                    submissionIds.add(event.getSourceId());
                    assignmentIds.add(event.getTargetId());
                }
                case CLASS_MEMBER_JOINED -> {
                    // Target class is collected via event.getClassId() below.
                }
            }
        }

        Map<Long, Document> documents = documentIds.isEmpty()
                ? Map.of()
                : documentRepository.findAllById(documentIds).stream()
                        .collect(Collectors.toMap(Document::getId, Function.identity()));
        Map<Long, Quiz> quizzes = quizIds.isEmpty()
                ? Map.of()
                : quizRepository.findAllById(quizIds).stream()
                        .collect(Collectors.toMap(Quiz::getId, Function.identity()));
        Map<Long, Assignment> assignments = assignmentIds.isEmpty()
                ? Map.of()
                : assignmentRepository.findAllById(assignmentIds).stream()
                        .collect(Collectors.toMap(Assignment::getId, Function.identity()));
        Map<Long, Submission> submissions = submissionIds.isEmpty()
                ? Map.of()
                : submissionRepository.findAllById(submissionIds).stream()
                        .collect(Collectors.toMap(Submission::getId, Function.identity()));

        Set<Long> classIds = new HashSet<>();
        for (Notification notification : page) {
            if (notification.getEvent().getClassId() != null) {
                classIds.add(notification.getEvent().getClassId());
            }
        }
        documents.values().forEach(d -> classIds.add(d.getClassId()));
        quizzes.values().forEach(q -> classIds.add(q.getClassId()));
        assignments.values().forEach(a -> classIds.add(a.getClassId()));

        Map<Long, Clazz> classes = classIds.isEmpty()
                ? Map.of()
                : classRepository.findAllById(classIds).stream()
                        .collect(Collectors.toMap(Clazz::getId, Function.identity()));

        Map<Long, ClassMember> memberships = new HashMap<>();
        if (recipientRole == Role.STUDENT) {
            for (ClassMember member : classMemberRepository.findByStudentIdOrderByJoinedAtDesc(recipientId)) {
                memberships.put(member.getClassId(), member);
            }
        }

        List<NotificationItemResponse> result = new ArrayList<>(page.size());
        for (Notification notification : page) {
            result.add(toItemResponse(
                    notification, recipientId, recipientRole, documents, quizzes, assignments, submissions, classes, memberships));
        }
        return result;
    }

    private NotificationItemResponse toItemResponse(
            Notification notification,
            Long recipientId,
            Role recipientRole,
            Map<Long, Document> documents,
            Map<Long, Quiz> quizzes,
            Map<Long, Assignment> assignments,
            Map<Long, Submission> submissions,
            Map<Long, Clazz> classes,
            Map<Long, ClassMember> memberships
    ) {
        NotificationEvent event = notification.getEvent();
        Instant readAt = notification.getReadAt();
        boolean read = readAt != null;

        TargetAccessDecision decision = evaluateTargetAccess(
                event, recipientId, recipientRole, documents, quizzes, assignments, submissions, classes, memberships);
        if (decision.status() != TargetAccessStatus.AVAILABLE) {
            return new NotificationItemResponse(
                    notification.getId(),
                    event.getType(),
                    event.getOccurredAt(),
                    readAt,
                    read,
                    NotificationTargetState.UNAVAILABLE,
                    UNAVAILABLE_TITLE,
                    null,
                    null,
                    null,
                    null
            );
        }
        Clazz availableClass = decision.clazz();

        boolean isGradeEvent = event.getType() == NotificationType.ASSIGNMENT_GRADED
                || event.getType() == NotificationType.ASSIGNMENT_GRADE_UPDATED;
        BigDecimal scoreBefore = isGradeEvent ? event.getScoreBefore() : null;
        BigDecimal scoreAfter = isGradeEvent ? event.getScoreAfter() : null;

        return new NotificationItemResponse(
                notification.getId(),
                event.getType(),
                event.getOccurredAt(),
                readAt,
                read,
                NotificationTargetState.AVAILABLE,
                event.getTitle(),
                availableClass.getName(),
                new NotificationTargetResponse(event.getTargetType(), availableClass.getId(), event.getTargetId()),
                scoreBefore,
                scoreAfter
        );
    }

    private TargetAccessDecision evaluateTargetAccess(
            NotificationEvent event,
            Long recipientId,
            Role recipientRole,
            Map<Long, Document> documents,
            Map<Long, Quiz> quizzes,
            Map<Long, Assignment> assignments,
            Map<Long, Submission> submissions,
            Map<Long, Clazz> classes,
            Map<Long, ClassMember> memberships
    ) {
        Long eventClassId = event.getClassId();
        if (eventClassId == null) {
            return TargetAccessDecision.notFound();
        }
        Clazz clazz = classes.get(eventClassId);
        if (clazz == null) {
            return TargetAccessDecision.notFound();
        }

        if (recipientRole == Role.TEACHER) {
            // Check class ownership BEFORE resource existence so non-owner teachers never get a resource oracle.
            if (!recipientId.equals(clazz.getTeacherId())) {
                return TargetAccessDecision.forbidden();
            }
            return switch (event.getType()) {
                case ASSIGNMENT_SUBMITTED -> {
                    Assignment assignment = assignments.get(event.getTargetId());
                    Submission submission = submissions.get(event.getSourceId());
                    if (assignment == null
                            || !eventClassId.equals(assignment.getClassId())
                            || submission == null
                            || !event.getTargetId().equals(submission.getAssignmentId())) {
                        yield TargetAccessDecision.notFound();
                    }
                    yield TargetAccessDecision.available(clazz);
                }
                case CLASS_MEMBER_JOINED -> {
                    if (!eventClassId.equals(event.getTargetId())) {
                        yield TargetAccessDecision.notFound();
                    }
                    yield TargetAccessDecision.available(clazz);
                }
                case DOCUMENT_UPLOADED, QUIZ_PUBLISHED, ASSIGNMENT_PUBLISHED,
                        ASSIGNMENT_GRADED, ASSIGNMENT_GRADE_UPDATED -> TargetAccessDecision.forbidden();
            };
        }

        // Check class membership BEFORE resource existence so a student who lost class
        // access always receives 403 FORBIDDEN (no resource-existence oracle).
        ClassMember member = memberships.get(eventClassId);
        if (member == null) {
            return TargetAccessDecision.forbidden();
        }

        return switch (event.getType()) {
            case DOCUMENT_UPLOADED -> {
                Document doc = documents.get(event.getTargetId());
                if (doc == null || !eventClassId.equals(doc.getClassId())) {
                    yield TargetAccessDecision.notFound();
                }
                yield TargetAccessDecision.available(clazz);
            }
            case QUIZ_PUBLISHED -> {
                Quiz quiz = quizzes.get(event.getTargetId());
                if (quiz == null || quiz.getStatus() != QuizStatus.PUBLISHED
                        || !eventClassId.equals(quiz.getClassId())) {
                    yield TargetAccessDecision.notFound();
                }
                if (!EligibilityPolicy.isEligible(member.getJoinedAt(), quiz.getDeadline())) {
                    yield TargetAccessDecision.forbidden();
                }
                yield TargetAccessDecision.available(clazz);
            }
            case ASSIGNMENT_PUBLISHED -> {
                Assignment assignment = assignments.get(event.getTargetId());
                if (assignment == null || assignment.getStatus() != AssignmentStatus.PUBLISHED
                        || !eventClassId.equals(assignment.getClassId())) {
                    yield TargetAccessDecision.notFound();
                }
                yield TargetAccessDecision.available(clazz);
            }
            case ASSIGNMENT_GRADED, ASSIGNMENT_GRADE_UPDATED -> {
                Submission submission = submissions.get(event.getSourceId());
                if (submission == null) {
                    yield TargetAccessDecision.notFound();
                }
                if (!recipientId.equals(submission.getStudentId())) {
                    yield TargetAccessDecision.forbidden();
                }
                if (!event.getTargetId().equals(submission.getAssignmentId())) {
                    yield TargetAccessDecision.notFound();
                }
                Assignment assignment = assignments.get(event.getTargetId());
                if (assignment == null || assignment.getStatus() != AssignmentStatus.PUBLISHED
                        || !eventClassId.equals(assignment.getClassId())) {
                    yield TargetAccessDecision.notFound();
                }
                yield TargetAccessDecision.available(clazz);
            }
            case ASSIGNMENT_SUBMITTED, CLASS_MEMBER_JOINED -> TargetAccessDecision.forbidden();
        };
    }
}
