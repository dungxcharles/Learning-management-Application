BEGIN TRANSACTION READ ONLY;
SELECT current_database() AS database, current_setting('server_encoding') AS encoding;
SELECT table_name,column_name,data_type,character_maximum_length,numeric_precision,numeric_scale,is_nullable
FROM information_schema.columns WHERE table_schema='public'
AND table_name IN ('assignment','submission','quiz','quiz_attempt','quiz_answer','class_member')
ORDER BY table_name,ordinal_position;
SELECT conrelid::regclass AS table_name,conname,contype,convalidated,pg_get_constraintdef(oid) AS definition
FROM pg_constraint WHERE connamespace='public'::regnamespace
AND conrelid::regclass::text IN ('assignment','submission','quiz','quiz_attempt','quiz_answer','class_member')
ORDER BY conrelid::regclass::text,conname;
SELECT tablename,indexname,indexdef FROM pg_indexes WHERE schemaname='public'
AND tablename IN ('assignment','submission','quiz','quiz_attempt','quiz_answer','class_member') ORDER BY tablename,indexname;
SELECT 'invalid_submission_score_or_grade_time' AS check_name,count(*) AS violations FROM submission
WHERE score < 0 OR score > 10 OR (score IS NULL) <> (graded_at IS NULL)
UNION ALL SELECT 'invalid_attempt_state',count(*) FROM quiz_attempt
WHERE score < 0 OR score > 10 OR (status='SUBMITTED' AND (score IS NULL OR submit_time IS NULL))
OR (status='IN_PROGRESS' AND (score IS NOT NULL OR submit_time IS NOT NULL)) OR effective_end_time < start_time
UNION ALL SELECT 'published_assignment_missing_required_values',count(*) FROM assignment
WHERE status='PUBLISHED' AND (deadline IS NULL OR instructions IS NULL OR length(trim(instructions))=0)
UNION ALL SELECT 'published_quiz_invalid_time_limit',count(*) FROM quiz
WHERE status='PUBLISHED' AND (deadline IS NULL OR time_limit IS NULL OR time_limit<1 OR time_limit>180)
UNION ALL SELECT 'orphan_submission',count(*) FROM submission s LEFT JOIN assignment a ON a.id=s.assignment_id
LEFT JOIN users u ON u.id=s.student_id WHERE a.id IS NULL OR u.id IS NULL
UNION ALL SELECT 'orphan_attempt',count(*) FROM quiz_attempt a LEFT JOIN quiz q ON q.id=a.quiz_id
LEFT JOIN users u ON u.id=a.student_id WHERE q.id IS NULL OR u.id IS NULL
UNION ALL SELECT 'answer_outside_attempt_quiz_or_question',count(*) FROM quiz_answer a
LEFT JOIN quiz_attempt t ON t.id=a.attempt_id LEFT JOIN question q ON q.id=a.question_id
LEFT JOIN question_option o ON o.id=a.selected_option_id
WHERE t.id IS NULL OR q.id IS NULL OR t.quiz_id<>q.quiz_id
OR (a.selected_option_id IS NOT NULL AND (o.id IS NULL OR o.question_id<>a.question_id));
SELECT (SELECT count(*) FROM users) AS users,(SELECT count(*) FROM classes) AS classes,
(SELECT count(*) FROM quiz) AS quizzes,(SELECT count(*) FROM quiz_attempt) AS attempts,
(SELECT count(*) FROM assignment) AS assignments,(SELECT count(*) FROM submission) AS submissions;
ROLLBACK;
