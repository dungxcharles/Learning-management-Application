-- STAB-06, contract approved in chat 2026-12-09 (06.02/run-02/approval.json).
-- EXPLICIT ONE-TIME migration, NOT auto-discovered/executed by Spring.
-- Run with psql -X -v ON_ERROR_STOP=1 --single-transaction -f this-file.sql.
-- Snapshot first. Baseline must be the original 11-table schema. No backfill.
SELECT pg_advisory_xact_lock(6020312026);
DO $preflight$
BEGIN
    IF (SELECT array_agg(table_name::text ORDER BY table_name)
        FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE')
       IS DISTINCT FROM ARRAY['assignment','class_member','classes','document','question',
          'question_option','quiz','quiz_answer','quiz_attempt','submission','users']::text[] THEN
        RAISE EXCEPTION 'V001 requires original 11-table baseline; already migrated or unexpected schema';
    END IF;
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public'
       AND ((table_name IN ('quiz','assignment') AND column_name='published_at')
            OR (table_name='submission' AND column_name='grade_revision'))) THEN
        RAISE EXCEPTION 'V001 target columns already exist; inspect migration log/schema, do not replay DDL';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema='public'
        AND table_name='submission' AND column_name='score' AND data_type='numeric'
        AND numeric_precision=4 AND numeric_scale=2) THEN
        RAISE EXCEPTION 'V001 unexpected submission.score baseline type';
    END IF;
END
$preflight$;
LOCK TABLE quiz, assignment, submission IN ACCESS EXCLUSIVE MODE;
ALTER TABLE quiz ADD COLUMN published_at TIMESTAMPTZ NULL,
    ADD CONSTRAINT ck_quiz_published_at CHECK (published_at IS NULL OR status='PUBLISHED');
ALTER TABLE assignment ADD COLUMN published_at TIMESTAMPTZ NULL,
    ADD CONSTRAINT ck_assignment_published_at CHECK (published_at IS NULL OR status='PUBLISHED');
ALTER TABLE submission ADD COLUMN grade_revision BIGINT NOT NULL DEFAULT 0,
    ADD CONSTRAINT ck_submission_grade_revision CHECK (grade_revision>=0);

-- BEGIN STAB06 NOTIFICATION DDL (same definitions as canonical schema.sql).
CREATE TABLE notification_state (
    id SMALLINT PRIMARY KEY CHECK (id=1),
    activated_at TIMESTAMPTZ NULL
);
INSERT INTO notification_state(id,activated_at) VALUES(1,NULL);

-- Single-quoted function body also works with Spring ScriptUtils for fresh schema.
CREATE OR REPLACE FUNCTION protect_notification_state() RETURNS trigger
LANGUAGE plpgsql SET search_path=pg_catalog AS '
BEGIN
    IF TG_OP IN (''DELETE'',''TRUNCATE'') THEN
        RAISE EXCEPTION ''notification_state singleton cannot be removed'' USING ERRCODE=''23514'';
    END IF;
    IF NEW.id IS DISTINCT FROM OLD.id OR
       (OLD.activated_at IS NOT NULL AND NEW.activated_at IS DISTINCT FROM OLD.activated_at) THEN
        RAISE EXCEPTION ''notification activation cutoff is write-once'' USING ERRCODE=''23514'';
    END IF;
    RETURN NEW;
END;';
CREATE TRIGGER guard_notification_state_row BEFORE UPDATE OR DELETE ON notification_state
FOR EACH ROW EXECUTE FUNCTION protect_notification_state();
CREATE TRIGGER guard_notification_state_truncate BEFORE TRUNCATE ON notification_state
FOR EACH STATEMENT EXECUTE FUNCTION protect_notification_state();

CREATE TABLE notification_event (
    id UUID PRIMARY KEY,
    source_type VARCHAR(16) NOT NULL,
    source_id BIGINT NOT NULL CHECK(source_id>0),
    event_family VARCHAR(16) NOT NULL,
    source_version BIGINT NOT NULL CHECK(source_version>=1),
    type VARCHAR(32) NOT NULL,
    class_id BIGINT REFERENCES classes(id) ON DELETE SET NULL,
    actor_id BIGINT NOT NULL REFERENCES users(id),
    target_type VARCHAR(16) NOT NULL,
    target_id BIGINT NOT NULL CHECK(target_id>0),
    title VARCHAR(255) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    score_before NUMERIC(4,2),
    score_after NUMERIC(4,2),
    CONSTRAINT uq_notification_event_source UNIQUE(source_type,source_id,event_family,source_version),
    CONSTRAINT ck_notification_event_identity CHECK (
       (type='DOCUMENT_UPLOADED' AND source_type='DOCUMENT' AND event_family='CREATED'
           AND source_version=1 AND target_type='DOCUMENT' AND target_id=source_id)
       OR (type='QUIZ_PUBLISHED' AND source_type='QUIZ' AND event_family='PUBLISHED'
           AND source_version=1 AND target_type='QUIZ' AND target_id=source_id)
       OR (type='ASSIGNMENT_PUBLISHED' AND source_type='ASSIGNMENT' AND event_family='PUBLISHED'
           AND source_version=1 AND target_type='ASSIGNMENT' AND target_id=source_id)
       OR (type IN ('ASSIGNMENT_GRADED','ASSIGNMENT_GRADE_UPDATED') AND source_type='SUBMISSION'
           AND event_family='GRADE_CHANGED' AND target_type='ASSIGNMENT')
    ),
    CONSTRAINT ck_notification_event_scores CHECK (
       (type IN ('DOCUMENT_UPLOADED','QUIZ_PUBLISHED','ASSIGNMENT_PUBLISHED')
           AND score_before IS NULL AND score_after IS NULL)
       OR (type='ASSIGNMENT_GRADED' AND score_before IS NULL AND score_after IS NOT NULL
           AND score_after BETWEEN 0 AND 10)
       OR (type='ASSIGNMENT_GRADE_UPDATED' AND score_before IS NOT NULL AND score_after IS NOT NULL
           AND score_before BETWEEN 0 AND 10 AND score_after BETWEEN 0 AND 10 AND score_before<>score_after)
    )
);
CREATE TABLE notification (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES notification_event(id),
    recipient_id BIGINT NOT NULL REFERENCES users(id),
    read_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_notification_event_recipient UNIQUE(event_id,recipient_id)
);
CREATE INDEX idx_notification_recipient_id ON notification(recipient_id,id DESC);
CREATE INDEX idx_notification_recipient_read ON notification(recipient_id,read_at);
CREATE INDEX idx_notification_event_occurred ON notification_event(occurred_at DESC,id);
-- END STAB06 NOTIFICATION DDL.
