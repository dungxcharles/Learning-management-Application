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

        if (currentUser.getRole() == Role.TEACHER) {
            return new NotificationListResponse(List.of(), 0L, null, serverTime);
        }
        if (currentUser.getRole() != Role.STUDENT) {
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

        List<NotificationItemResponse> items = projectItems(page, recipientId);
        return new NotificationListResponse(items, unreadCount, nextCursor, serverTime);
    }

    @Transactional
    public NotificationReadResponse markRead(Long id) {
        User currentUser = CurrentUser.get();
        if (currentUser.getRole() != Role.STUDENT) {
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

    private List<NotificationItemResponse> projectItems(List<Notification> page, Long recipientId) {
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
                case ASSIGNMENT_GRADED, ASSIGNMENT_GRADE_UPDATED -> {
                    submissionIds.add(event.getSourceId());
                    assignmentIds.add(event.getTargetId());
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
        documents.values().forEach(d -> classIds.add(d.getClassId()));
        quizzes.values().forEach(q -> classIds.add(q.getClassId()));
        assignments.values().forEach(a -> classIds.add(a.getClassId()));

        Map<Long, Clazz> classes = classIds.isEmpty()
                ? Map.of()
                : classRepository.findAllById(classIds).stream()
                        .collect(Collectors.toMap(Clazz::getId, Function.identity()));

        Map<Long, ClassMember> memberships = new HashMap<>();
        for (ClassMember member : classMemberRepository.findByStudentIdOrderByJoinedAtDesc(recipientId)) {
            memberships.put(member.getClassId(), member);
        }

        List<NotificationItemResponse> result = new ArrayList<>(page.size());
        for (Notification notification : page) {
            result.add(toItemResponse(notification, recipientId, documents, quizzes, assignments, submissions, classes, memberships));
        }
        return result;
    }

    private NotificationItemResponse toItemResponse(
            Notification notification,
            Long recipientId,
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

        Clazz availableClass = resolveAuthorizedClass(event, recipientId, documents, quizzes, assignments, submissions, classes, memberships);
        if (availableClass == null) {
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

    private Clazz resolveAuthorizedClass(
            NotificationEvent event,
            Long recipientId,
            Map<Long, Document> documents,
            Map<Long, Quiz> quizzes,
            Map<Long, Assignment> assignments,
            Map<Long, Submission> submissions,
            Map<Long, Clazz> classes,
            Map<Long, ClassMember> memberships
    ) {
        return switch (event.getType()) {
            case DOCUMENT_UPLOADED -> {
                Document doc = documents.get(event.getTargetId());
                if (doc == null || !matchesEventClass(event, doc.getClassId())) {
                    yield null;
                }
                yield memberships.containsKey(doc.getClassId()) ? classes.get(doc.getClassId()) : null;
            }
            case QUIZ_PUBLISHED -> {
                Quiz quiz = quizzes.get(event.getTargetId());
                if (quiz == null || quiz.getStatus() != QuizStatus.PUBLISHED
                        || !matchesEventClass(event, quiz.getClassId())) {
                    yield null;
                }
                ClassMember member = memberships.get(quiz.getClassId());
                if (member == null || !EligibilityPolicy.isEligible(member.getJoinedAt(), quiz.getDeadline())) {
                    yield null;
                }
                yield classes.get(quiz.getClassId());
            }
            case ASSIGNMENT_PUBLISHED -> {
                Assignment assignment = assignments.get(event.getTargetId());
                if (assignment == null || assignment.getStatus() != AssignmentStatus.PUBLISHED
                        || !matchesEventClass(event, assignment.getClassId())) {
                    yield null;
                }
                yield memberships.containsKey(assignment.getClassId()) ? classes.get(assignment.getClassId()) : null;
            }
            case ASSIGNMENT_GRADED, ASSIGNMENT_GRADE_UPDATED -> {
                Submission submission = submissions.get(event.getSourceId());
                if (submission == null
                        || !recipientId.equals(submission.getStudentId())
                        || !event.getTargetId().equals(submission.getAssignmentId())) {
                    yield null;
                }
                Assignment assignment = assignments.get(event.getTargetId());
                if (assignment == null || assignment.getStatus() != AssignmentStatus.PUBLISHED
                        || !matchesEventClass(event, assignment.getClassId())) {
                    yield null;
                }
                yield memberships.containsKey(assignment.getClassId()) ? classes.get(assignment.getClassId()) : null;
            }
        };
    }

    private static boolean matchesEventClass(NotificationEvent event, Long liveClassId) {
        return liveClassId != null && liveClassId.equals(event.getClassId());
    }
}
