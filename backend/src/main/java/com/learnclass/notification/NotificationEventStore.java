package com.learnclass.notification;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Low-level PostgreSQL transactional store for STAB-10.03 notification linearization
 * and idempotent conflict-safe writes ({@code INSERT ... ON CONFLICT DO NOTHING}).
 *
 * <p>Always runs inside the caller's active PostgreSQL transaction via the shared
 * {@link JdbcTemplate} connection so any failure atomically rolls back the enclosing
 * business operation.</p>
 */
@Component
public class NotificationEventStore {

    private final JdbcTemplate jdbcTemplate;

    public NotificationEventStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record LinearizationState(Instant activatedAt, Instant serverNow) {}

    public record EventInsertCommand(
            UUID id,
            NotificationSourceType sourceType,
            long sourceId,
            NotificationEventFamily eventFamily,
            long sourceVersion,
            NotificationType type,
            Long classId,
            long actorId,
            NotificationTargetType targetType,
            long targetId,
            String title,
            Instant occurredAt,
            BigDecimal scoreBefore,
            BigDecimal scoreAfter
    ) {}

    /**
     * Acquires {@code FOR SHARE} on {@code notification_state(id=1)} and reads PostgreSQL
     * {@code clock_timestamp()} (UTC microsecond) in one round-trip at the linearization point.
     */
    public LinearizationState lockStateAndFetchClock() {
        List<LinearizationState> rows = jdbcTemplate.query(
                "SELECT activated_at, clock_timestamp() FROM notification_state WHERE id = 1 FOR SHARE",
                (rs, rowNum) -> {
                    OffsetDateTime activated = rs.getObject(1, OffsetDateTime.class);
                    OffsetDateTime dbNow = rs.getObject(2, OffsetDateTime.class);
                    return new LinearizationState(
                            activated == null ? null : activated.toInstant().truncatedTo(ChronoUnit.MICROS),
                            dbNow.toInstant().truncatedTo(ChronoUnit.MICROS)
                    );
                }
        );
        if (rows.isEmpty()) {
            OffsetDateTime dbNow = jdbcTemplate.queryForObject("SELECT clock_timestamp()", OffsetDateTime.class);
            if (dbNow == null) {
                throw new IllegalStateException("PostgreSQL clock_timestamp() returned null");
            }
            return new LinearizationState(null, dbNow.toInstant().truncatedTo(ChronoUnit.MICROS));
        }
        return rows.get(0);
    }

    /**
     * Atomically inserts a new {@code notification_event} if its business identity
     * {@code (source_type, source_id, event_family, source_version)} does not already exist.
     *
     * @return the newly inserted event UUID, or {@link Optional#empty()} when the identity already exists
     */
    public Optional<UUID> insertEventIfAbsent(EventInsertCommand cmd) {
        List<UUID> inserted = jdbcTemplate.query(
                """
                INSERT INTO notification_event (
                    id, source_type, source_id, event_family, source_version,
                    type, class_id, actor_id, target_type, target_id,
                    title, occurred_at, score_before, score_after
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (source_type, source_id, event_family, source_version) DO NOTHING
                RETURNING id
                """,
                ps -> {
                    ps.setObject(1, cmd.id());
                    ps.setString(2, cmd.sourceType().name());
                    ps.setLong(3, cmd.sourceId());
                    ps.setString(4, cmd.eventFamily().name());
                    ps.setLong(5, cmd.sourceVersion());
                    ps.setString(6, cmd.type().name());
                    if (cmd.classId() == null) {
                        ps.setNull(7, Types.BIGINT);
                    } else {
                        ps.setLong(7, cmd.classId());
                    }
                    ps.setLong(8, cmd.actorId());
                    ps.setString(9, cmd.targetType().name());
                    ps.setLong(10, cmd.targetId());
                    ps.setString(11, cmd.title());
                    ps.setObject(12, OffsetDateTime.ofInstant(cmd.occurredAt(), ZoneOffset.UTC));
                    if (cmd.scoreBefore() == null) {
                        ps.setNull(13, Types.NUMERIC);
                    } else {
                        ps.setBigDecimal(13, cmd.scoreBefore());
                    }
                    if (cmd.scoreAfter() == null) {
                        ps.setNull(14, Types.NUMERIC);
                    } else {
                        ps.setBigDecimal(14, cmd.scoreAfter());
                    }
                },
                (rs, rowNum) -> rs.getObject(1, UUID.class)
        );
        return inserted.isEmpty() ? Optional.empty() : Optional.of(inserted.get(0));
    }

    /**
     * Inserts recipient notification rows for a newly created event with
     * {@code ON CONFLICT (event_id, recipient_id) DO NOTHING} protection.
     */
    public int insertRecipientsIfAbsent(UUID eventId, List<Long> recipientIds, Instant createdAt) {
        if (recipientIds == null || recipientIds.isEmpty()) {
            return 0;
        }
        OffsetDateTime createdOffset = OffsetDateTime.ofInstant(createdAt, ZoneOffset.UTC);
        int insertedCount = 0;
        for (Long recipientId : recipientIds.stream().distinct().toList()) {
            insertedCount += jdbcTemplate.update(
                    """
                    INSERT INTO notification (event_id, recipient_id, read_at, created_at)
                    VALUES (?, ?, NULL, ?)
                    ON CONFLICT (event_id, recipient_id) DO NOTHING
                    """,
                    ps -> {
                        ps.setObject(1, eventId);
                        ps.setLong(2, recipientId);
                        ps.setObject(3, createdOffset);
                    }
            );
        }
        return insertedCount;
    }
}
