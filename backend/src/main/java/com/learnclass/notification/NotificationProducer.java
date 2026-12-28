package com.learnclass.notification;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentStatus;
import com.learnclass.assignment.Submission;
import com.learnclass.classes.ClassMember;
import com.learnclass.classes.Clazz;
import com.learnclass.common.EligibilityPolicy;
import com.learnclass.document.Document;
import com.learnclass.quiz.Quiz;
import com.learnclass.quiz.QuizStatus;
import com.learnclass.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Transactional notification producer (contract STAB-06.02, STAB-10.02..03).
 *
 * <p>Always executes inside the caller's active PostgreSQL transaction
 * ({@link Propagation#MANDATORY}), acquires a {@code FOR SHARE} row lock on
 * {@code notification_state(id=1)}, reads PostgreSQL {@code clock_timestamp()} at
 * the linearization point, emits events only when {@code activated_at IS NOT NULL},
 * and handles replay/concurrent duplicate business identities idempotently via
 * {@code INSERT ... ON CONFLICT DO NOTHING} without altering existing payloads or
 * backfilling newly joined recipients.</p>
 */
@Service
public class NotificationProducer {

    private final NotificationEventRepository eventRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationEventStore eventStore;

    public NotificationProducer(
            NotificationEventRepository eventRepository,
            NotificationRepository notificationRepository,
            NotificationEventStore eventStore
    ) {
        this.eventRepository = eventRepository;
        this.notificationRepository = notificationRepository;
        this.eventStore = eventStore;
    }

    /**
     * Acquires {@code FOR SHARE} on {@code notification_state(id=1)} and fetches PostgreSQL
     * {@code clock_timestamp()} so callers such as Quiz/Assignment publish share the exact
     * same linearization timestamp for {@code published_at} and {@code occurred_at}.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public NotificationEventStore.LinearizationState lockStateAndFetchClock() {
        return eventStore.lockStateAndFetchClock();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<UUID> onDocumentUploaded(Document document, Long actorId) {
        NotificationEventStore.LinearizationState state = eventStore.lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return Optional.empty();
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        NotificationEventStore.EventInsertCommand cmd = new NotificationEventStore.EventInsertCommand(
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
        return persistIdempotent(cmd, () -> notificationRepository
                .findStudentMembersEligibleAt(document.getClassId(), occurredAt)
                .stream()
                .map(ClassMember::getStudentId)
                .toList());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<UUID> onQuizPublished(Quiz quiz, Long actorId) {
        return onQuizPublished(quiz, actorId, null);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<UUID> onQuizPublished(
            Quiz quiz,
            Long actorId,
            NotificationEventStore.LinearizationState prelockedState
    ) {
        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            return Optional.empty();
        }
        NotificationEventStore.LinearizationState state =
                prelockedState != null ? prelockedState : eventStore.lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return Optional.empty();
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        NotificationEventStore.EventInsertCommand cmd = new NotificationEventStore.EventInsertCommand(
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
        return persistIdempotent(cmd, () -> notificationRepository
                .findStudentMembersEligibleAt(quiz.getClassId(), occurredAt)
                .stream()
                .filter(member -> EligibilityPolicy.isEligible(member.getJoinedAt(), quiz.getDeadline()))
                .map(ClassMember::getStudentId)
                .toList());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<UUID> onAssignmentPublished(Assignment assignment, Long actorId) {
        return onAssignmentPublished(assignment, actorId, null);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<UUID> onAssignmentPublished(
            Assignment assignment,
            Long actorId,
            NotificationEventStore.LinearizationState prelockedState
    ) {
        if (assignment.getStatus() != AssignmentStatus.PUBLISHED) {
            return Optional.empty();
        }
        NotificationEventStore.LinearizationState state =
                prelockedState != null ? prelockedState : eventStore.lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return Optional.empty();
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        NotificationEventStore.EventInsertCommand cmd = new NotificationEventStore.EventInsertCommand(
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
        // Per STAB-06.02 contract, Assignment publish does NOT apply Quiz's EligibilityPolicy filter.
        return persistIdempotent(cmd, () -> notificationRepository
                .findStudentMembersEligibleAt(assignment.getClassId(), occurredAt)
                .stream()
                .map(ClassMember::getStudentId)
                .toList());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<UUID> onSubmissionGraded(
            Submission submission,
            Assignment assignment,
            Long actorId,
            BigDecimal oldScore,
            BigDecimal newScore
    ) {
        if (newScore == null || (oldScore != null && oldScore.compareTo(newScore) == 0)) {
            return Optional.empty();
        }
        if (submission.getGradeRevision() < 1) {
            throw new IllegalStateException("Submission gradeRevision must be >= 1 before emitting grade notification");
        }

        NotificationEventStore.LinearizationState state = eventStore.lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return Optional.empty();
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        NotificationType type = oldScore == null
                ? NotificationType.ASSIGNMENT_GRADED
                : NotificationType.ASSIGNMENT_GRADE_UPDATED;
        BigDecimal normalizedBefore = oldScore == null ? null : oldScore.setScale(2, RoundingMode.UNNECESSARY);
        BigDecimal normalizedAfter = newScore.setScale(2, RoundingMode.UNNECESSARY);

        NotificationEventStore.EventInsertCommand cmd = new NotificationEventStore.EventInsertCommand(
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
        return persistIdempotent(cmd, () -> {
            boolean ownerEligible = assignment.getStatus() == AssignmentStatus.PUBLISHED
                    && notificationRepository.existsEligibleStudentMemberAt(
                    assignment.getClassId(), submission.getStudentId(), occurredAt);
            return ownerEligible ? List.of(submission.getStudentId()) : List.of();
        });
    }

    /**
     * PB-05.01 (AC-PB-NOTI-01): emits {@code ASSIGNMENT_SUBMITTED} to the class-owner Teacher
     * ONLY on a student's first saved submission ({@code created == true}), inside the caller's
     * active transaction. Never notifies the actor themselves and never backfills pre-cutoff rows.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<UUID> onAssignmentSubmitted(
            Submission submission,
            Assignment assignment,
            Long teacherId,
            Long actorId
    ) {
        if (submission == null || assignment == null || teacherId == null || actorId == null) {
            return Optional.empty();
        }
        if (teacherId.equals(actorId)) {
            return Optional.empty();
        }
        NotificationEventStore.LinearizationState state = eventStore.lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return Optional.empty();
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        NotificationEventStore.EventInsertCommand cmd = new NotificationEventStore.EventInsertCommand(
                UUID.randomUUID(),
                NotificationSourceType.SUBMISSION,
                submission.getId(),
                NotificationEventFamily.SUBMITTED,
                1L,
                NotificationType.ASSIGNMENT_SUBMITTED,
                assignment.getClassId(),
                actorId,
                NotificationTargetType.ASSIGNMENT,
                assignment.getId(),
                normalizeTitle(assignment.getTitle(), "Assignment"),
                occurredAt,
                null,
                null
        );
        return persistIdempotent(cmd, () -> List.of(teacherId));
    }

    /**
     * PB-05.01 (AC-PB-NOTI-01): emits {@code CLASS_MEMBER_JOINED} to the class-owner Teacher
     * ONLY when a new {@link ClassMember} row is persisted via join code, inside the caller's
     * active transaction. Never notifies the actor themselves and never backfills pre-cutoff rows.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<UUID> onClassMemberJoined(
            ClassMember member,
            Clazz clazz,
            User student
    ) {
        if (member == null || clazz == null || student == null) {
            return Optional.empty();
        }
        Long teacherId = clazz.getTeacherId();
        Long actorId = student.getId();
        if (teacherId == null || actorId == null || teacherId.equals(actorId)) {
            return Optional.empty();
        }
        NotificationEventStore.LinearizationState state = eventStore.lockStateAndFetchClock();
        if (state.activatedAt() == null) {
            return Optional.empty();
        }
        Instant occurredAt = requireAtOrAfterCutoff(state);

        String displayTitle = normalizeTitle(student.getDisplayName(), student.getUsername());
        NotificationEventStore.EventInsertCommand cmd = new NotificationEventStore.EventInsertCommand(
                UUID.randomUUID(),
                NotificationSourceType.CLASS_MEMBER,
                member.getId(),
                NotificationEventFamily.JOINED,
                1L,
                NotificationType.CLASS_MEMBER_JOINED,
                clazz.getId(),
                actorId,
                NotificationTargetType.CLASS,
                clazz.getId(),
                displayTitle,
                occurredAt,
                null,
                null
        );
        return persistIdempotent(cmd, () -> List.of(teacherId));
    }

    private static String normalizeTitle(String primary, String fallback) {
        String candidate = primary != null && !primary.isBlank() ? primary.trim() : fallback;
        String safe = candidate != null && !candidate.isBlank() ? candidate.trim() : "Notification";
        return safe.length() <= 255 ? safe : safe.substring(0, 255);
    }

    private Optional<UUID> persistIdempotent(
            NotificationEventStore.EventInsertCommand cmd,
            Supplier<List<Long>> recipientIdsSupplier
    ) {
        Optional<UUID> insertedId = eventStore.insertEventIfAbsent(cmd);
        if (insertedId.isEmpty()) {
            // Replay or concurrent duplicate of an already-committed business identity:
            // return existing event without altering occurred_at/payload/read_at and
            // WITHOUT re-scanning class_member to backfill newly joined recipients.
            return eventRepository
                    .findBySourceTypeAndSourceIdAndEventFamilyAndSourceVersion(
                            cmd.sourceType(),
                            cmd.sourceId(),
                            cmd.eventFamily(),
                            cmd.sourceVersion()
                    )
                    .map(NotificationEvent::getId);
        }
        UUID eventId = insertedId.get();
        List<Long> recipientIds = recipientIdsSupplier.get();
        eventStore.insertRecipientsIfAbsent(eventId, recipientIds, cmd.occurredAt());
        return Optional.of(eventId);
    }

    private static Instant requireAtOrAfterCutoff(NotificationEventStore.LinearizationState state) {
        if (state.serverNow().isBefore(state.activatedAt())) {
            throw new IllegalStateException("PostgreSQL clock_timestamp() precedes notification activation cutoff");
        }
        return state.serverNow();
    }
}
