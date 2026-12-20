package com.learnclass.notification;

import com.learnclass.assignment.AssignmentRepository;
import com.learnclass.assignment.SubmissionRepository;
import com.learnclass.classes.ClassMemberRepository;
import com.learnclass.classes.ClassRepository;
import com.learnclass.document.DocumentRepository;
import com.learnclass.quiz.QuizRepository;
import com.learnclass.user.Role;
import com.learnclass.user.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Verifies STAB-10.01 review improvement: {@link NotificationService#markRead(Long)}
 * short-circuits without issuing a no-op DB UPDATE when {@code readAt != null}.
 */
class NotificationServiceMarkReadTest {

    private NotificationRepository notificationRepository;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        service = new NotificationService(
                notificationRepository,
                mock(ClassRepository.class),
                mock(ClassMemberRepository.class),
                mock(DocumentRepository.class),
                mock(QuizRepository.class),
                mock(AssignmentRepository.class),
                mock(SubmissionRepository.class),
                mock(JdbcTemplate.class)
        );
        User student = new User("s1", "hash", "Student One", Role.STUDENT);
        ReflectionTestUtils.setField(student, "id", 10L);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(student, null, List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void markReadReturnsImmediatelyWithoutDbUpdateWhenAlreadyRead() {
        Instant originalReadAt = Instant.parse("2026-12-20T09:00:00.123456Z");
        Notification alreadyRead = new Notification(null, 10L, originalReadAt.minusSeconds(60));
        ReflectionTestUtils.setField(alreadyRead, "id", 55L);
        ReflectionTestUtils.setField(alreadyRead, "readAt", originalReadAt);

        when(notificationRepository.findById(55L)).thenReturn(Optional.of(alreadyRead));

        NotificationReadResponse response = service.markRead(55L);

        assertEquals(55L, response.id());
        assertEquals(originalReadAt, response.readAt());
        assertTrue(response.read());
        verify(notificationRepository, never()).markReadIfUnread(anyLong(), anyLong());
        verify(notificationRepository, times(1)).findById(55L);
    }

    @Test
    void markReadExecutesAtomicUpdateWhenUnread() {
        Instant serverReadAt = Instant.parse("2026-12-20T09:05:00.654321Z");
        Notification unread = new Notification(null, 10L, serverReadAt.minusSeconds(60));
        ReflectionTestUtils.setField(unread, "id", 56L);
        Notification updated = new Notification(null, 10L, serverReadAt.minusSeconds(60));
        ReflectionTestUtils.setField(updated, "id", 56L);
        ReflectionTestUtils.setField(updated, "readAt", serverReadAt);

        when(notificationRepository.findById(56L)).thenReturn(Optional.of(unread), Optional.of(updated));
        when(notificationRepository.markReadIfUnread(56L, 10L)).thenReturn(1);

        NotificationReadResponse response = service.markRead(56L);

        assertEquals(56L, response.id());
        assertEquals(serverReadAt, response.readAt());
        assertTrue(response.read());
        verify(notificationRepository, times(1)).markReadIfUnread(56L, 10L);
    }
}
