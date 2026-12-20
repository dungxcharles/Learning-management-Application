package com.learnclass.common;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Single PostgreSQL server clock ({@code clock_timestamp()}, UTC microsecond precision)
 * shared across membership join, Quiz/Assignment publication, and notification linearization
 * per contract STAB-06.02.
 */
@Component
public class DbClock {

    private final JdbcTemplate jdbcTemplate;

    public DbClock(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Instant now() {
        OffsetDateTime ts = jdbcTemplate.queryForObject("SELECT clock_timestamp()", OffsetDateTime.class);
        if (ts == null) {
            throw new IllegalStateException("PostgreSQL clock_timestamp() returned null");
        }
        return ts.toInstant().truncatedTo(ChronoUnit.MICROS);
    }
}
