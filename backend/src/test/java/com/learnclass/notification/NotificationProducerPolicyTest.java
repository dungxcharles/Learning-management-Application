package com.learnclass.notification;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentStatus;
import com.learnclass.classes.ClassMember;
import com.learnclass.document.Document;
import com.learnclass.quiz.Quiz;
import com.learnclass.quiz.QuizStatus;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying Quiz EligibilityPolicy filtering vs Assignment non-exclusion,
 * pre-activation no-op behavior, and replay conflict no-backfill behavior in {@link NotificationProducer}.
 */
class NotificationProducerPolicyTest {

    private NotificationProducer producerWithState(
            NotificationEventRepository eventRepo,
            NotificationRepository notiRepo,
            NotificationEventStore store,
            Instant activatedAt,
            Instant serverNow
    ) {
        when(store.lockStateAndFetchClock())
                .thenReturn(new NotificationEventStore.LinearizationState(activatedAt, serverNow));
        when(store.insertEventIfAbsent(any(NotificationEventStore.EventInsertCommand.class)))
                .thenAnswer(inv -> Optional.of(inv.getArgument(0, NotificationEventStore.EventInsertCommand.class).id()));
        return new NotificationProducer(eventRepo, notiRepo, store);
    }

    @Test
    @SuppressWarnings("unchecked")
    void quizPublishAppliesEligibilityPolicyWhileAssignmentPublishIncludesAllMembers() {
        NotificationEventRepository eventRepo = mock(NotificationEventRepository.class);
        NotificationRepository notiRepo = mock(NotificationRepository.class);
        NotificationEventStore store = mock(NotificationEventStore.class);

        Instant cutoff = Instant.parse("2026-12-20T08:00:00Z");
        Instant now = Instant.parse("2026-12-20T09:00:00Z");
        Instant deadline = Instant.parse("2026-12-20T08:30:00Z"); // earlier than lateMember joinedAt

        ClassMember eligibleMember = new ClassMember(1L, 101L, Instant.parse("2026-12-20T08:10:00Z"));
        ClassMember ineligibleForQuiz = new ClassMember(1L, 102L, Instant.parse("2026-12-20T08:45:00Z"));
        when(notiRepo.findStudentMembersEligibleAt(1L, now)).thenReturn(List.of(eligibleMember, ineligibleForQuiz));

        NotificationProducer producer = producerWithState(eventRepo, notiRepo, store, cutoff, now);

        Quiz quiz = new Quiz(1L, "Quiz 1", null, deadline, 30, false, false);
        ReflectionTestUtils.setField(quiz, "id", 10L);
        quiz.setStatus(QuizStatus.PUBLISHED);
        producer.onQuizPublished(quiz, 99L);

        ArgumentCaptor<List<Long>> quizRecipients = ArgumentCaptor.forClass(List.class);
        verify(store, times(1)).insertRecipientsIfAbsent(any(UUID.class), quizRecipients.capture(), eq(now));
        assertEquals(List.of(101L), quizRecipients.getValue());

        Assignment assignment = new Assignment(1L, "Assignment 1", "Do it", deadline, null, null, null);
        ReflectionTestUtils.setField(assignment, "id", 20L);
        ReflectionTestUtils.setField(assignment, "status", AssignmentStatus.PUBLISHED);
        producer.onAssignmentPublished(assignment, 99L);

        ArgumentCaptor<List<Long>> asgRecipients = ArgumentCaptor.forClass(List.class);
        verify(store, times(2)).insertRecipientsIfAbsent(any(UUID.class), asgRecipients.capture(), eq(now));
        assertEquals(List.of(101L, 102L), asgRecipients.getValue());
    }

    @Test
    void preActivationCutoffNullEmitsZeroEvents() {
        NotificationEventRepository eventRepo = mock(NotificationEventRepository.class);
        NotificationRepository notiRepo = mock(NotificationRepository.class);
        NotificationEventStore store = mock(NotificationEventStore.class);
        Instant now = Instant.parse("2026-12-20T09:00:00Z");
        NotificationProducer producer = producerWithState(eventRepo, notiRepo, store, null, now);

        Quiz quiz = new Quiz(1L, "Quiz 1", null, now.plusSeconds(3600), 30, false, false);
        ReflectionTestUtils.setField(quiz, "id", 10L);
        quiz.setStatus(QuizStatus.PUBLISHED);
        assertTrue(producer.onQuizPublished(quiz, 99L).isEmpty());

        verify(store, never()).insertEventIfAbsent(any());
        verify(store, never()).insertRecipientsIfAbsent(any(), any(), any());
    }

    @Test
    void replayConflictReturnsExistingEventWithoutScanningOrBackfillingMembers() {
        NotificationEventRepository eventRepo = mock(NotificationEventRepository.class);
        NotificationRepository notiRepo = mock(NotificationRepository.class);
        NotificationEventStore store = mock(NotificationEventStore.class);

        Instant cutoff = Instant.parse("2026-12-20T08:00:00Z");
        Instant now = Instant.parse("2026-12-20T09:00:00Z");
        UUID existingId = UUID.randomUUID();
        NotificationEvent existingEvent = new NotificationEvent(
                existingId,
                NotificationSourceType.DOCUMENT,
                77L,
                NotificationEventFamily.CREATED,
                1L,
                NotificationType.DOCUMENT_UPLOADED,
                1L,
                99L,
                NotificationTargetType.DOCUMENT,
                77L,
                "Original Doc",
                Instant.parse("2026-12-20T08:30:00Z"),
                null,
                null
        );

        when(store.lockStateAndFetchClock())
                .thenReturn(new NotificationEventStore.LinearizationState(cutoff, now));
        when(store.insertEventIfAbsent(any())).thenReturn(Optional.empty());
        when(eventRepo.findBySourceTypeAndSourceIdAndEventFamilyAndSourceVersion(
                NotificationSourceType.DOCUMENT, 77L, NotificationEventFamily.CREATED, 1L))
                .thenReturn(Optional.of(existingEvent));

        NotificationProducer producer = new NotificationProducer(eventRepo, notiRepo, store);
        Document doc = new Document(1L, "Original Doc", null, "a.txt", "uuid-a.txt", "text/plain", 10L);
        ReflectionTestUtils.setField(doc, "id", 77L);

        Optional<UUID> returned = producer.onDocumentUploaded(doc, 99L);
        assertEquals(Optional.of(existingId), returned);
        verify(notiRepo, never()).findStudentMembersEligibleAt(anyLong(), any());
        verify(store, never()).insertRecipientsIfAbsent(any(), any(), any());
    }
}
