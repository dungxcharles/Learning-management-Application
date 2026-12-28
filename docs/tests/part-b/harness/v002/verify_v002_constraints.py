"""GATE-PB-03-03 (SQL layer): Verify V002 constraints on an upgraded 15-table DB.

Checks:
1. user_hidden_class: valid insert, duplicate PK (23505), ON CONFLICT DO NOTHING idempotency,
   ON DELETE CASCADE when deleting an empty class (CL-05), and FK rejection (23503).
2. notification_event: valid ASSIGNMENT_SUBMITTED & CLASS_MEMBER_JOINED, rejection of every
   invalid source_type/event_family/target_type/source_version/score combination (23514),
   duplicate business identity rejection (23505), and preservation of all 5 existing Student branches.
3. notification_state: write-once trigger still blocks reset/change/delete/truncate/extra-id (23514).
"""
from datetime import datetime, timezone
from pathlib import Path
import argparse
import json
import uuid

from db_tools import add_conn_args, conn_from_args, guarded, sql_verbose


def main():
    parser = argparse.ArgumentParser(description='Verify PB-03 V002 SQL constraints on an upgraded 15-table DB.')
    parser.add_argument('--db', required=True)
    parser.add_argument('--evidence', type=Path, required=True)
    add_conn_args(parser)
    args = parser.parse_args()

    guarded(args.db)
    conn = conn_from_args(args)
    evidence_dir = args.evidence
    evidence_dir.mkdir(parents=True, exist_ok=True)

    checks = []
    operations = []

    def save(filename: str, payload):
        (evidence_dir / filename).write_text(
            json.dumps(payload, ensure_ascii=False, indent=2),
            encoding='utf-8',
        )

    def run(query: str) -> str:
        proc = sql_verbose(args.db, query, conn)
        operations.append(
            {
                'sql': query,
                'exit': proc.returncode,
                'stdout': proc.stdout.decode('utf-8', 'replace'),
                'stderr': proc.stderr.decode('utf-8', 'replace'),
            }
        )
        save('constraints-sql-ops.json', operations)
        if proc.returncode != 0:
            raise RuntimeError(proc.stderr.decode('utf-8', 'replace'))
        return proc.stdout.decode('utf-8').strip()

    def check(code: str, expected, actual):
        entry = {
            'id': code,
            'expected': expected,
            'actual': actual,
            'result': 'Đạt' if actual == expected else 'Không đạt',
        }
        checks.append(entry)
        save(
            'constraints-results.json',
            {
                'time': datetime.now(timezone.utc).isoformat(),
                'database': args.db,
                'scope': 'PB-03.03 SQL constraints only; PB-04/PB-05 APIs & producers out of scope',
                'checks': checks,
            },
        )
        assert actual == expected, f'Check failed: {entry}'

    def reject(code: str, query: str, sqlstate: str):
        proc = sql_verbose(args.db, query, conn)
        stderr_text = proc.stderr.decode('utf-8', 'replace')
        operations.append(
            {
                'case': code,
                'sql': query,
                'exit': proc.returncode,
                'stdout': proc.stdout.decode('utf-8', 'replace'),
                'stderr': stderr_text,
                'expectedSqlState': sqlstate,
            }
        )
        save('constraints-sql-ops.json', operations)
        check(code, True, proc.returncode != 0 and sqlstate in stderr_text)

    # Locate seeded teacher, student, and class ids; create a dedicated empty class for CL-05 cascade check.
    teacher_id = int(run("SELECT id FROM users WHERE role = 'TEACHER' ORDER BY id LIMIT 1;"))
    student_id = int(run("SELECT id FROM users WHERE role = 'STUDENT' ORDER BY id LIMIT 1;"))
    existing_class_id = int(run("SELECT id FROM classes ORDER BY id LIMIT 1;"))
    empty_class_id = int(
        run(
            f"INSERT INTO classes(name, description, join_code, teacher_id) "
            f"VALUES('PB03 Empty Class Cascade Test', 'Empty class for ON DELETE CASCADE check', 'PB03CS', {teacher_id}) "
            f"RETURNING id;"
        )
    )

    # 1. user_hidden_class constraints & ON DELETE CASCADE.
    hidden_at = run(
        f"INSERT INTO user_hidden_class(user_id, class_id) VALUES({teacher_id}, {existing_class_id}) "
        f"RETURNING hidden_at::text;"
    )
    check('UHC-INSERT-VALID', True, bool(hidden_at))

    reject(
        'UHC-DUPLICATE-PK-REJECT',
        f"INSERT INTO user_hidden_class(user_id, class_id) VALUES({teacher_id}, {existing_class_id});",
        '23505',
    )

    run(
        f"INSERT INTO user_hidden_class(user_id, class_id) VALUES({teacher_id}, {existing_class_id}) "
        f"ON CONFLICT (user_id, class_id) DO NOTHING;"
    )
    check(
        'UHC-ON-CONFLICT-IDEMPOTENT',
        f'1|{hidden_at}',
        run(
            f"SELECT count(*), min(hidden_at::text) FROM user_hidden_class "
            f"WHERE user_id = {teacher_id} AND class_id = {existing_class_id};"
        ),
    )

    run(
        f"INSERT INTO user_hidden_class(user_id, class_id) "
        f"VALUES({teacher_id}, {empty_class_id}), ({student_id}, {empty_class_id});"
    )
    check(
        'UHC-BEFORE-CLASS-DELETE',
        '2',
        run(f"SELECT count(*) FROM user_hidden_class WHERE class_id = {empty_class_id};"),
    )
    run(f"DELETE FROM classes WHERE id = {empty_class_id};")
    check(
        'UHC-ON-DELETE-CASCADE-CL05',
        '0|1',
        run(
            f"SELECT (SELECT count(*) FROM user_hidden_class WHERE class_id = {empty_class_id}), "
            f"(SELECT count(*) FROM user_hidden_class WHERE class_id = {existing_class_id});"
        ),
    )
    reject(
        'UHC-UNKNOWN-CLASS-FK',
        f"INSERT INTO user_hidden_class(user_id, class_id) VALUES({teacher_id}, 999999);",
        '23503',
    )
    reject(
        'UHC-UNKNOWN-USER-FK',
        f"INSERT INTO user_hidden_class(user_id, class_id) VALUES(999999, {existing_class_id});",
        '23503',
    )

    # 2. notification_event: 2 new Teacher types (valid + invalid rejections) + 5 existing Student types.
    ts_expr = "(SELECT activated_at + interval '10 seconds' FROM notification_state WHERE id = 1)"

    def event_sql(uid, source_type, source_id, family, version, kind, target_type, target_id,
                  before='NULL', after='NULL', actor=None, class_id=None):
        a_id = student_id if actor is None else actor
        c_id = existing_class_id if class_id is None else class_id
        return (
            "INSERT INTO notification_event("
            "id, source_type, source_id, event_family, source_version, type, "
            "class_id, actor_id, target_type, target_id, title, occurred_at, score_before, score_after"
            f") VALUES('{uid}', '{source_type}', {source_id}, '{family}', {version}, '{kind}', "
            f"{c_id}, {a_id}, '{target_type}', {target_id}, 'PB03 constraint check', {ts_expr}, {before}, {after});"
        )

    uid_sub = str(uuid.uuid4())
    uid_join = str(uuid.uuid4())
    run(event_sql(uid_sub, 'SUBMISSION', 9101, 'SUBMITTED', 1, 'ASSIGNMENT_SUBMITTED', 'ASSIGNMENT', 7101))
    check(
        'NE-ASSIGNMENT-SUBMITTED-VALID',
        'ASSIGNMENT_SUBMITTED|SUBMISSION|SUBMITTED|1|ASSIGNMENT|t|t',
        run(
            f"SELECT type, source_type, event_family, source_version, target_type, "
            f"score_before IS NULL, score_after IS NULL FROM notification_event WHERE id = '{uid_sub}';"
        ),
    )

    run(event_sql(uid_join, 'CLASS_MEMBER', 9102, 'JOINED', 1, 'CLASS_MEMBER_JOINED', 'CLASS', existing_class_id))
    check(
        'NE-CLASS-MEMBER-JOINED-VALID',
        'CLASS_MEMBER_JOINED|CLASS_MEMBER|JOINED|1|CLASS|t|t',
        run(
            f"SELECT type, source_type, event_family, source_version, target_type, "
            f"score_before IS NULL, score_after IS NULL FROM notification_event WHERE id = '{uid_join}';"
        ),
    )

    # Duplicate business identity on new types must still hit uq_notification_event_source (23505).
    reject(
        'NE-ASSIGNMENT-SUBMITTED-DUP-IDENTITY',
        event_sql(str(uuid.uuid4()), 'SUBMISSION', 9101, 'SUBMITTED', 1, 'ASSIGNMENT_SUBMITTED', 'ASSIGNMENT', 7101),
        '23505',
    )
    reject(
        'NE-CLASS-MEMBER-JOINED-DUP-IDENTITY',
        event_sql(str(uuid.uuid4()), 'CLASS_MEMBER', 9102, 'JOINED', 1, 'CLASS_MEMBER_JOINED', 'CLASS', existing_class_id),
        '23505',
    )

    # Reject invalid combinations for ASSIGNMENT_SUBMITTED and CLASS_MEMBER_JOINED (23514).
    invalid_teacher_events = [
        ('NE-SUB-WRONG-SOURCE-TYPE', event_sql(str(uuid.uuid4()), 'ASSIGNMENT', 9201, 'SUBMITTED', 1, 'ASSIGNMENT_SUBMITTED', 'ASSIGNMENT', 7201)),
        ('NE-SUB-WRONG-FAMILY', event_sql(str(uuid.uuid4()), 'SUBMISSION', 9202, 'CREATED', 1, 'ASSIGNMENT_SUBMITTED', 'ASSIGNMENT', 7202)),
        ('NE-SUB-WRONG-TARGET-TYPE', event_sql(str(uuid.uuid4()), 'SUBMISSION', 9203, 'SUBMITTED', 1, 'ASSIGNMENT_SUBMITTED', 'CLASS', 7203)),
        ('NE-SUB-WRONG-VERSION-2', event_sql(str(uuid.uuid4()), 'SUBMISSION', 9204, 'SUBMITTED', 2, 'ASSIGNMENT_SUBMITTED', 'ASSIGNMENT', 7204)),
        ('NE-SUB-SCORE-AFTER-NONNULL', event_sql(str(uuid.uuid4()), 'SUBMISSION', 9205, 'SUBMITTED', 1, 'ASSIGNMENT_SUBMITTED', 'ASSIGNMENT', 7205, after='8.00')),
        ('NE-SUB-SCORE-BEFORE-NONNULL', event_sql(str(uuid.uuid4()), 'SUBMISSION', 9206, 'SUBMITTED', 1, 'ASSIGNMENT_SUBMITTED', 'ASSIGNMENT', 7206, before='0.00')),
        ('NE-JOIN-WRONG-SOURCE-TYPE', event_sql(str(uuid.uuid4()), 'CLASS', 9301, 'JOINED', 1, 'CLASS_MEMBER_JOINED', 'CLASS', existing_class_id)),
        ('NE-JOIN-WRONG-FAMILY', event_sql(str(uuid.uuid4()), 'CLASS_MEMBER', 9302, 'CREATED', 1, 'CLASS_MEMBER_JOINED', 'CLASS', existing_class_id)),
        ('NE-JOIN-WRONG-TARGET-TYPE', event_sql(str(uuid.uuid4()), 'CLASS_MEMBER', 9303, 'JOINED', 1, 'CLASS_MEMBER_JOINED', 'USER', existing_class_id)),
        ('NE-JOIN-WRONG-VERSION-2', event_sql(str(uuid.uuid4()), 'CLASS_MEMBER', 9304, 'JOINED', 2, 'CLASS_MEMBER_JOINED', 'CLASS', existing_class_id)),
        ('NE-JOIN-SCORE-AFTER-NONNULL', event_sql(str(uuid.uuid4()), 'CLASS_MEMBER', 9305, 'JOINED', 1, 'CLASS_MEMBER_JOINED', 'CLASS', existing_class_id, after='8.00')),
        ('NE-JOIN-SCORE-BEFORE-NONNULL', event_sql(str(uuid.uuid4()), 'CLASS_MEMBER', 9306, 'JOINED', 1, 'CLASS_MEMBER_JOINED', 'CLASS', existing_class_id, before='0.00')),
    ]
    for code, query in invalid_teacher_events:
        reject(code, query, '23514')

    # Verify all 5 existing Student event branches still work after V002 constraint update.
    student_events = [
        ('NE-LEGACY-DOCUMENT-UPLOADED', 'DOCUMENT', 9401, 'CREATED', 1, 'DOCUMENT_UPLOADED', 'DOCUMENT', 9401, 'NULL', 'NULL'),
        ('NE-LEGACY-QUIZ-PUBLISHED', 'QUIZ', 9402, 'PUBLISHED', 1, 'QUIZ_PUBLISHED', 'QUIZ', 9402, 'NULL', 'NULL'),
        ('NE-LEGACY-ASSIGNMENT-PUBLISHED', 'ASSIGNMENT', 9403, 'PUBLISHED', 1, 'ASSIGNMENT_PUBLISHED', 'ASSIGNMENT', 9403, 'NULL', 'NULL'),
        ('NE-LEGACY-ASSIGNMENT-GRADED-ZERO', 'SUBMISSION', 9404, 'GRADE_CHANGED', 1, 'ASSIGNMENT_GRADED', 'ASSIGNMENT', 7404, 'NULL', '0.00'),
        ('NE-LEGACY-ASSIGNMENT-GRADE-UPDATED', 'SUBMISSION', 9404, 'GRADE_CHANGED', 2, 'ASSIGNMENT_GRADE_UPDATED', 'ASSIGNMENT', 7404, '0.00', '8.50'),
    ]
    for code, src, sid, fam, ver, kind, tgt, tid, sb, sa in student_events:
        uid = str(uuid.uuid4())
        run(event_sql(uid, src, sid, fam, ver, kind, tgt, tid, before=sb, after=sa, actor=teacher_id))
        check(code, kind, run(f"SELECT type FROM notification_event WHERE id = '{uid}';"))

    # Verify legacy invalid checks remain enforced.
    reject(
        'NE-LEGACY-SAME-SCORE-REJECT',
        event_sql(str(uuid.uuid4()), 'SUBMISSION', 9404, 'GRADE_CHANGED', 3, 'ASSIGNMENT_GRADE_UPDATED', 'ASSIGNMENT', 7404, before='8.50', after='8.50', actor=teacher_id),
        '23514',
    )
    reject(
        'NE-LEGACY-DOC-TARGET-MISMATCH',
        event_sql(str(uuid.uuid4()), 'DOCUMENT', 9405, 'CREATED', 1, 'DOCUMENT_UPLOADED', 'DOCUMENT', 9999, actor=teacher_id),
        '23514',
    )
    reject(
        'NE-LEGACY-UNKNOWN-TYPE',
        event_sql(str(uuid.uuid4()), 'DOCUMENT', 9406, 'CREATED', 1, 'UNKNOWN_TYPE', 'DOCUMENT', 9406, actor=teacher_id),
        '23514',
    )

    # 3. notification_state write-once trigger still enforced after V002.
    check('NS-ACTIVATED-STILL-SET', 't', run('SELECT activated_at IS NOT NULL FROM notification_state WHERE id = 1;'))
    for code, query in [
        ('NS-RESET-NULL-REJECT', 'UPDATE notification_state SET activated_at = NULL WHERE id = 1;'),
        ('NS-CHANGE-VALUE-REJECT', "UPDATE notification_state SET activated_at = activated_at + interval '1 second' WHERE id = 1;"),
        ('NS-DELETE-REJECT', 'DELETE FROM notification_state;'),
        ('NS-TRUNCATE-REJECT', 'TRUNCATE notification_state;'),
        ('NS-SECOND-ROW-REJECT', 'INSERT INTO notification_state(id) VALUES(2);'),
    ]:
        reject(code, query, '23514')

    print(
        json.dumps(
            {
                'checksPassed': len(checks),
                'checksTotal': len(checks),
                'status': 'GATE-PB-03-03 SQL constraints PASS',
            },
            ensure_ascii=False,
        )
    )


if __name__ == '__main__':
    main()
