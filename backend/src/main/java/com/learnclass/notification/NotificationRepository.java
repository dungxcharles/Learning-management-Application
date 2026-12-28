package com.learnclass.notification;

import com.learnclass.classes.ClassMember;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    long countByRecipientIdAndReadAtIsNull(Long recipientId);

    @Query("""
            SELECT n FROM Notification n
            JOIN FETCH n.event
            WHERE n.id = :id
            """)
    Optional<Notification> findByIdWithEvent(@Param("id") Long id);

    @Query("""
            SELECT n FROM Notification n
            JOIN FETCH n.event e
            WHERE n.recipientId = :recipientId
            ORDER BY e.occurredAt DESC, n.id DESC
            """)
    List<Notification> findPageByRecipient(
            @Param("recipientId") Long recipientId,
            Pageable pageable
    );

    @Query("""
            SELECT n FROM Notification n
            JOIN FETCH n.event e
            WHERE n.recipientId = :recipientId
              AND (e.occurredAt < :cursorOccurredAt
                   OR (e.occurredAt = :cursorOccurredAt AND n.id < :cursorId))
            ORDER BY e.occurredAt DESC, n.id DESC
            """)
    List<Notification> findPageByRecipientAfterCursor(
            @Param("recipientId") Long recipientId,
            @Param("cursorOccurredAt") Instant cursorOccurredAt,
            @Param("cursorId") Long cursorId,
            Pageable pageable
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE notification
            SET read_at = COALESCE(read_at, clock_timestamp())
            WHERE id = :id AND recipient_id = :recipientId
            """, nativeQuery = true)
    int markReadIfUnread(@Param("id") Long id, @Param("recipientId") Long recipientId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE notification
            SET read_at = clock_timestamp()
            WHERE recipient_id = :recipientId AND read_at IS NULL
            """, nativeQuery = true)
    int markAllReadForRecipient(@Param("recipientId") Long recipientId);

    @Query("""
            SELECT m FROM ClassMember m
            JOIN User u ON u.id = m.studentId
            WHERE m.classId = :classId
              AND u.role = com.learnclass.user.Role.STUDENT
              AND m.joinedAt <= :occurredAt
            ORDER BY m.studentId ASC
            """)
    List<ClassMember> findStudentMembersEligibleAt(
            @Param("classId") Long classId,
            @Param("occurredAt") Instant occurredAt
    );

    @Query("""
            SELECT COUNT(m) > 0 FROM ClassMember m
            JOIN User u ON u.id = m.studentId
            WHERE m.classId = :classId
              AND m.studentId = :studentId
              AND u.role = com.learnclass.user.Role.STUDENT
              AND m.joinedAt <= :occurredAt
            """)
    boolean existsEligibleStudentMemberAt(
            @Param("classId") Long classId,
            @Param("studentId") Long studentId,
            @Param("occurredAt") Instant occurredAt
    );
}
