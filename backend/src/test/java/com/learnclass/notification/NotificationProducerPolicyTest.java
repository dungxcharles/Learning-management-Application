package com.learnclass.notification;

import com.learnclass.assignment.Assignment;
import com.learnclass.assignment.AssignmentStatus;
import com.learnclass.classes.ClassMember;
import com.learnclass.quiz.Quiz;
import com.learnclass.quiz.QuizStatus;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying Quiz EligibilityPolicy filtering vs Assignment non-exclusion
 * and pre-activation no-op behavior in {@link NotificationProducer}.
 */
class NotificationProducerPolicyTest {

    @SuppressWarnings("unchecked")
    private NotificationProducer producerWithState(NotificationEventRepository eventRepo,
                                                   NotificationRepository notiRepo,
                                                   Instant activatedAt,
                                                   Instant serverNow) throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.query(contains("notification_state"), any(RowMapper.class))).thenAnswer(inv -> {
            var rs = mock(java.sql.ResultSet.class);
            when(rs.getObject(1, java.time.OffsetDateTime.class))
                    .thenReturn(activatedAt == null ? null : activatedAt.atOffset(java.time.ZoneOffset.UTC));
            when(rs.getObject(2, java.time.OffsetDateTime.class))
                    .thenReturn(serverNow.atOffset(java.time.ZoneOffset.UTC));
            RowMapper<?> mapper = inv.getArgument(1);
            return List.of(mapper.mapRow(rs, 0));
        });
        return new NotificationProducer(eventRepo, notiRepo, jdbc);
    }

    @Test
    @SuppressWarnings("unchecked")
    void quizPublishAppliesEligibilityPolicyWhileAssignmentPublishIncludesAllMembers() throws Exception {
        NotificationEventRepository eventRepo = mock(NotificationEventRepository.class);
        NotificationRepository notiRepo = mock(NotificationRepository.class);
        when(eventRepo.saveAndFlush(any(NotificationEvent.class))).thenAnswer(inv -> inv.getArgument(0));

        Instant cutoff = Instant.parse("2026-12-20T08:00:00Z");
        Instant now = Instant.parse("2026-12-20T09:00:00Z");
        Instant deadline = Instant.parse("2026-12-20T08:30:00Z"); // earlier than lateMember joinedAt

        ClassMember eligibleMember = new ClassMember(1L, 101L, Instant.parse("2026-12-20T08:10:00Z"));
        ClassMember ineligibleForQuiz = new ClassMember(1L, 102L, Instant.parse("2026-12-20T08:45:00Z"));
        when(notiRepo.findStudentMembersEligibleAt(1L, now)).thenReturn(List.of(eligibleMember, ineligibleForQuiz));

        NotificationProducer producer = producerWithState(eventRepo, notiRepo, cutoff, now);

        Quiz quiz = new Quiz(1L, "Quiz 1", null, deadline, 30, false, false);
        ReflectionTestUtils.setField(quiz, "id", 10L);
        quiz.setStatus(QuizStatus.PUBLISHED);
        producer.onQuizPublished(quiz, 99L);

        ArgumentCaptor<List<Notification>> quizRecipients = ArgumentCaptor.forClass(List.class);
        verify(notiRepo, times(1)).saveAllAndFlush(quizRecipients.capture());
        assertEquals(List.of(101L), quizRecipients.getValue().stream().map(Notification::getRecipientId).toList());

        Assignment assignment = new Assignment(1L, "Assignment 1", "Do it", deadline, null, null, null);
        ReflectionTestUtils.setField(assignment, "id", 20L);
        ReflectionTestUtils.setField(assignment, "status", AssignmentStatus.PUBLISHED);
        producer.onAssignmentPublished(assignment, 99L);

        ArgumentCaptor<List<Notification>> asgRecipients = ArgumentCaptor.forClass(List.class);
        verify(notiRepo, times(2)).saveAllAndFlush(asgRecipients.capture());
        assertEquals(List.of(101L, 102L), asgRecipients.getValue().stream().map(Notification::getRecipientId).toList());
    }

    @Test
    void preActivationCutoffNullEmitsZeroEvents() throws Exception {
        NotificationEventRepository eventRepo = mock(NotificationEventRepository.class);
        NotificationRepository notiRepo = mock(NotificationRepository.class);
        Instant now = Instant.parse("2026-12-20T09:00:00Z");
        NotificationProducer producer = producerWithState(eventRepo, notiRepo, null, now);

        Quiz quiz = new Quiz(1L, "Quiz 1", null, now.plusSeconds(3600), 30, false, false);
        ReflectionTestUtils.setField(quiz, "id", 10L);
        quiz.setStatus(QuizStatus.PUBLISHED);
        producer.onQuizPublished(quiz, 99L);

        verify(eventRepo, never()).saveAndFlush(any());
        verify(notiRepo, never()).saveAllAndFlush(any());
    }
}
