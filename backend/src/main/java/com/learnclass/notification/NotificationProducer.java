package com.learnclass.notification;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentStatus;
import com.learnclass.assignment.Submission;
import com.learnclass.classes.ClassMember;
import com.learnclass.common.EligibilityPolicy;
import com.learnclass.document.Document;
import com.learnclass.quiz.Quiz;
import com.learnclass.quiz.QuizStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * STAB-10.02 transactional notification producer (contract STAB-06.02).
 *
 * <p>Always executes inside the caller's active PostgreSQL transaction
 * ({@link Propagation#MANDATORY}), acquires a {@code FOR SHARE} row lock on
 * {@code notification_state(id=1)}, reads PostgreSQL {@code clock_timestamp()} at
 * the linearization point, and emits events only when {@code activated_at IS NOT NULL}.
 * No events are ever emitted for Teachers, Drafts, unchanged scores, feedback-only
 * updates, or failed/rolled-back operations.</p>
 */
@Service
public class NotificationProducer {

    private final NotificationEventRepository eventRepository;
    private final NotificationRepository notificationRepository;
    private final JdbcTemplate jdbcTemplate;

    public NotificationProducer(
            NotificationEventRepository eventRepository,
            NotificationRepository notificationRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this.eventRepository = eventRepository;
        this.notificationRepository = notificationRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void onDocumentUploaded(Document document, Long actorId) {
        StateClock state = lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return;
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        List<Long> recipientIds = notificationRepository
                .findStudentMembersEligibleAt(document.getClassId(), occurredAt)
                .stream()
                .map(ClassMember::getStudentId)
                .toList();

        NotificationEvent event = new NotificationEvent(
                UUID.randomUUID(),
                NotificationSourceType.DOCUMENT,
                document.getId(),
                NotificationEventFamily.CREATED,
                1L,
                NotificationType.DOCUMENT_UPLOADED,
                document.getClassId(),
                actorId,
                NotificationTargetType.DOCUMENT,
                document.getId(),
                document.getTitle(),
                occurredAt,
                null,
                null
        );
        persistEventAndRecipients(event, recipientIds, occurredAt);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void onQuizPublished(Quiz quiz, Long actorId) {
        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            return;
        }
        StateClock state = lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return;
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        List<Long> recipientIds = notificationRepository
                .findStudentMembersEligibleAt(quiz.getClassId(), occurredAt)
                .stream()
                .filter(member -> EligibilityPolicy.isEligible(member.getJoinedAt(), quiz.getDeadline()))
                .map(ClassMember::getStudentId)
                .toList();

        NotificationEvent event = new NotificationEvent(
                UUID.randomUUID(),
                NotificationSourceType.QUIZ,
                quiz.getId(),
                NotificationEventFamily.PUBLISHED,
                1L,
                NotificationType.QUIZ_PUBLISHED,
                quiz.getClassId(),
                actorId,
                NotificationTargetType.QUIZ,
                quiz.getId(),
                quiz.getTitle(),
                occurredAt,
                null,
                null
        );
        persistEventAndRecipients(event, recipientIds, occurredAt);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void onAssignmentPublished(Assignment assignment, Long actorId) {
        if (assignment.getStatus() != AssignmentStatus.PUBLISHED) {
            return;
        }
        StateClock state = lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return;
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        // Per STAB-06.02 contract, Assignment publish does NOT apply Quiz's EligibilityPolicy filter.
        List<Long> recipientIds = notificationRepository
                .findStudentMembersEligibleAt(assignment.getClassId(), occurredAt)
                .stream()
                .map(ClassMember::getStudentId)
                .toList();

        NotificationEvent event = new NotificationEvent(
                UUID.randomUUID(),
                NotificationSourceType.ASSIGNMENT,
                assignment.getId(),
                NotificationEventFamily.PUBLISHED,
                1L,
                NotificationType.ASSIGNMENT_PUBLISHED,
                assignment.getClassId(),
                actorId,
                NotificationTargetType.ASSIGNMENT,
                assignment.getId(),
                assignment.getTitle(),
                occurredAt,
                null,
                null
        );
        persistEventAndRecipients(event, recipientIds, occurredAt);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void onSubmissionGraded(
            Submission submission,
            Assignment assignment,
            Long actorId,
            BigDecimal oldScore,
            BigDecimal newScore
    ) {
        if (newScore == null || (oldScore != null && oldScore.compareTo(newScore) == 0)) {
            return;
        }
        if (submission.getGradeRevision() < 1) {
            throw new IllegalStateException("Submission gradeRevision must be >= 1 before emitting grade notification");
        }

        StateClock state = lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return;
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        NotificationType type = oldScore == null
                ? NotificationType.ASSIGNMENT_GRADED
                : NotificationType.ASSIGNMENT_GRADE_UPDATED;
        BigDecimal normalizedBefore = oldScore == null ? null : oldScore.setScale(2, RoundingMode.UNNECESSARY);
        BigDecimal normalizedAfter = newScore.setScale(2, RoundingMode.UNNECESSARY);

        boolean ownerEligible = assignment.getStatus() == AssignmentStatus.PUBLISHED
                && notificationRepository.existsEligibleStudentMemberAt(
                        assignment.getClassId(), submission.getStudentId(), occurredAt);
        List<Long> recipientIds = ownerEligible ? List.of(submission.getStudentId()) : List.of();

        NotificationEvent event = new NotificationEvent(
                UUID.randomUUID(),
                NotificationSourceType.SUBMISSION,
                submission.getId(),
                NotificationEventFamily.GRADE_CHANGED,
                submission.getGradeRevision(),
                type,
                assignment.getClassId(),
                actorId,
                NotificationTargetType.ASSIGNMENT,
                assignment.getId(),
                assignment.getTitle(),
                occurredAt,
                normalizedBefore,
                normalizedAfter
        );
        persistEventAndRecipients(event, recipientIds, occurredAt);
    }

    private void persistEventAndRecipients(NotificationEvent event, List<Long> recipientIds, Instant createdAt) {
        NotificationEvent savedEvent = eventRepository.saveAndFlush(event);
        if (recipientIds.isEmpty()) {
            return;
        }
        List<Notification> rows = recipientIds.stream()
                .map(recipientId -> new Notification(savedEvent, recipientId, createdAt))
                .toList();
        notificationRepository.saveAllAndFlush(rows);
    }

    private StateClock lockStateAndFetchClock() {
        List<StateClock> rows = jdbcTemplate.query(
                "SELECT activated_at, clock_timestamp() FROM notification_state WHERE id = 1 FOR SHARE",
                (rs, rowNum) -> {
                    OffsetDateTime activated = rs.getObject(1, OffsetDateTime.class);
                    OffsetDateTime dbNow = rs.getObject(2, OffsetDateTime.class);
                    return new StateClock(
                            activated == null ? null : activated.toInstant(),
                            dbNow.toInstant()
                    );
                }
        );
        if (rows.isEmpty()) {
            return new StateClock(null, Instant.now());
        }
        return rows.get(0);
    }

    private static Instant requireAtOrAfterCutoff(StateClock state) {
        if (state.serverNow().isBefore(state.activatedAt())) {
            throw new IllegalStateException("PostgreSQL clock_timestamp() precedes notification activation cutoff");
        }
        return state.serverNow();
    }

    private record StateClock(Instant activatedAt, Instant serverNow) {}
}
