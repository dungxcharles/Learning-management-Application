-- PART-B PB-03 (PB-D-04, AC-PB-DB-01): Lean V002 migration from 14-table V001 baseline to 15 tables.
-- EXPLICIT ONE-TIME migration, NOT auto-discovered/executed by Spring.
-- Run with: psql -X -v ON_ERROR_STOP=1 --single-transaction -f this-file.sql
-- Snapshot first. Baseline must be the 14-table V001 schema. No backfill, no changes to legacy data or activated_at.
SELECT pg_advisory_xact_lock(7020312026);
DO $preflight$
BEGIN
    IF (SELECT array_agg(table_name::text ORDER BY table_name)
        FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE')
       IS DISTINCT FROM ARRAY['assignment','class_member','classes','document','notification',
          'notification_event','notification_state','question','question_option','quiz',
          'quiz_answer','quiz_attempt','submission','users']::text[] THEN
        RAISE EXCEPTION 'V002 requires 14-table V001 baseline; already migrated or unexpected schema';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint
        WHERE connamespace='public'::regnamespace
          AND conrelid='public.notification_event'::regclass
          AND conname='ck_notification_event_identity')
       OR NOT EXISTS (SELECT 1 FROM pg_constraint
        WHERE connamespace='public'::regnamespace
          AND conrelid='public.notification_event'::regclass
          AND conname='ck_notification_event_scores') THEN
        RAISE EXCEPTION 'V002 requires V001 notification_event CHECK constraints';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM notification_state WHERE id=1) THEN
        RAISE EXCEPTION 'V002 requires notification_state singleton row id=1';
    END IF;
END
$preflight$;

LOCK TABLE notification_event IN ACCESS EXCLUSIVE MODE;

-- 1. Extend notification_event CHECK constraints (keep 5 Student types + add 2 Teacher types).
ALTER TABLE notification_event
    DROP CONSTRAINT ck_notification_event_identity,
    DROP CONSTRAINT ck_notification_event_scores,
    ADD CONSTRAINT ck_notification_event_identity CHECK (
       (type='DOCUMENT_UPLOADED' AND source_type='DOCUMENT' AND event_family='CREATED'
           AND source_version=1 AND target_type='DOCUMENT' AND target_id=source_id)
       OR (type='QUIZ_PUBLISHED' AND source_type='QUIZ' AND event_family='PUBLISHED'
           AND source_version=1 AND target_type='QUIZ' AND target_id=source_id)
       OR (type='ASSIGNMENT_PUBLISHED' AND source_type='ASSIGNMENT' AND event_family='PUBLISHED'
           AND source_version=1 AND target_type='ASSIGNMENT' AND target_id=source_id)
       OR (type IN ('ASSIGNMENT_GRADED','ASSIGNMENT_GRADE_UPDATED') AND source_type='SUBMISSION'
           AND event_family='GRADE_CHANGED' AND target_type='ASSIGNMENT')
       OR (type='ASSIGNMENT_SUBMITTED' AND source_type='SUBMISSION' AND event_family='SUBMITTED'
           AND source_version=1 AND target_type='ASSIGNMENT')
       OR (type='CLASS_MEMBER_JOINED' AND source_type='CLASS_MEMBER' AND event_family='JOINED'
           AND source_version=1 AND target_type='CLASS')
    ),
    ADD CONSTRAINT ck_notification_event_scores CHECK (
       (type IN ('DOCUMENT_UPLOADED','QUIZ_PUBLISHED','ASSIGNMENT_PUBLISHED','ASSIGNMENT_SUBMITTED','CLASS_MEMBER_JOINED')
           AND score_before IS NULL AND score_after IS NULL)
       OR (type='ASSIGNMENT_GRADED' AND score_before IS NULL AND score_after IS NOT NULL
           AND score_after BETWEEN 0 AND 10)
       OR (type='ASSIGNMENT_GRADE_UPDATED' AND score_before IS NOT NULL AND score_after IS NOT NULL
           AND score_before BETWEEN 0 AND 10 AND score_after BETWEEN 0 AND 10 AND score_before<>score_after)
    );

-- BEGIN PART-B V002 DDL (same definitions as canonical schema.sql).
CREATE TABLE user_hidden_class (
    user_id BIGINT NOT NULL REFERENCES users(id),
    class_id BIGINT NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
    hidden_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    PRIMARY KEY (user_id, class_id)
);
CREATE INDEX idx_user_hidden_class_class_id ON user_hidden_class(class_id);
-- END PART-B V002 DDL.
