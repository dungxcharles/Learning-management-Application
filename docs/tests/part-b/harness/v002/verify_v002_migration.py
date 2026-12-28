"""GATE-PB-03-02: Two-path V002 migration verification harness (clean vs legacy V001 -> V002) + guard rollback.

Requires 3 explicit disposable UTF-8 databases matching:
    ^learnclass_pb03_(clean|legacy|guard)_[a-z0-9_]+$
- clean:  empty UTF-8 DB (this script applies canonical 15-table schema.sql)
- legacy: seeded 14-table V001 DB with notification_state.activated_at enabled once
- guard:  14-table V001 DB used to verify atomic rollback on late DDL failure
"""
from datetime import datetime, timezone
from pathlib import Path
import argparse
import hashlib
import json

from db_tools import (
    ROOT,
    V001_TABLES,
    V002_TABLES,
    add_conn_args,
    apply_file,
    conn_from_args,
    guarded,
    hash_v001_tables,
    snapshot_v001_tables,
    sql,
)


def main():
    parser = argparse.ArgumentParser(description='Verify PB-03 V002 migration across clean, legacy, and guard DBs.')
    parser.add_argument('--clean', required=True)
    parser.add_argument('--legacy', required=True)
    parser.add_argument('--guard', required=True)
    parser.add_argument('--evidence', type=Path, required=True)
    add_conn_args(parser)
    args = parser.parse_args()

    conn = conn_from_args(args)
    for db_name in (args.clean, args.legacy, args.guard):
        guarded(db_name)

    evidence_dir = args.evidence
    evidence_dir.mkdir(parents=True, exist_ok=True)
    checks = []

    def save(filename: str, payload):
        (evidence_dir / filename).write_text(
            json.dumps(payload, ensure_ascii=False, indent=2),
            encoding='utf-8',
        )

    def check(code: str, expected, actual):
        entry = {
            'id': code,
            'expected': expected,
            'actual': actual,
            'result': 'Đạt' if actual == expected else 'Không đạt',
        }
        checks.append(entry)
        save(
            'migration-results.json',
            {
                'time': datetime.now(timezone.utc).isoformat(),
                'scope': 'PB-03.02 V002 two-path migration & atomic rollback',
                'checks': checks,
            },
        )
        assert actual == expected, f'Check failed: {entry}'

    def shape(db: str, raw_label: str = ''):
        query = """
        SELECT jsonb_build_object(
            'columns', (
                SELECT jsonb_agg(row_to_json(c) ORDER BY table_name, column_name)
                FROM (
                    SELECT table_name, column_name, data_type, is_nullable, column_default,
                           numeric_precision, numeric_scale, character_maximum_length,
                           is_identity, identity_generation
                    FROM information_schema.columns
                    WHERE table_schema = 'public'
                ) c
            ),
            'constraints', (
                SELECT jsonb_agg(
                    jsonb_build_array(conrelid::regclass::text, conname, pg_get_constraintdef(oid))
                    ORDER BY conrelid::regclass::text, conname
                )
                FROM pg_constraint
                WHERE connamespace = 'public'::regnamespace
            ),
            'indexes', (
                SELECT jsonb_agg(
                    jsonb_build_array(tablename, indexname, indexdef)
                    ORDER BY tablename, indexname
                )
                FROM pg_indexes
                WHERE schemaname = 'public'
            ),
            'triggers', (
                SELECT jsonb_agg(pg_get_triggerdef(oid) ORDER BY tgname)
                FROM pg_trigger
                WHERE NOT tgisinternal
            ),
            'functions', (
                SELECT jsonb_agg(jsonb_build_array(proname, prosrc) ORDER BY proname)
                FROM pg_proc
                WHERE pronamespace = 'public'::regnamespace
            )
        );
        """
        result = json.loads(sql(db, query, conn))
        # Preserve unnormalized raw catalog snapshot; normalize ONLY CRLF -> LF in function prosrc
        # (matching approved STAB-06.03 policy).
        if raw_label:
            save(f'{raw_label}-catalog-raw.json', result)
        for fn in result.get('functions') or []:
            fn[1] = fn[1].replace('\r\n', '\n')
        return result

    def apply_with_log(db: str, sql_path: Path, log_name: str):
        proc = apply_file(db, sql_path, conn)
        (evidence_dir / f'{log_name}.txt').write_bytes(proc.stdout + proc.stderr)
        return proc

    canonical_sql = ROOT / 'backend/src/main/resources/schema.sql'
    v001_sql = ROOT / 'backend/src/main/resources/db/migration/V001__stabilization_publish_notifications.sql'
    v002_sql = ROOT / 'backend/src/main/resources/db/migration/V002__part_b_hide_and_notifications.sql'

    # 0. Guard rejects dev/test database names.
    rejected_dev_names = []
    for forbidden in ('learnclass', 'learnclass_test', 'postgres', 'learnclass_pb03_dev_1'):
        try:
            guarded(forbidden)
        except ValueError:
            rejected_dev_names.append(forbidden)
    check('DB-NAME-GUARD', ['learnclass', 'learnclass_test', 'postgres', 'learnclass_pb03_dev_1'], rejected_dev_names)

    # 1. All 3 DBs are UTF-8.
    check('UTF8', ['UTF8', 'UTF8', 'UTF8'], [sql(db, 'SHOW server_encoding;', conn) for db in (args.clean, args.legacy, args.guard)])

    # 2. Verify legacy starts as seeded 14-table V001 baseline with activated_at already set.
    legacy_pre_tables = json.loads(
        sql(
            args.legacy,
            "SELECT jsonb_agg(table_name ORDER BY table_name) FROM information_schema.tables "
            "WHERE table_schema = 'public' AND table_type = 'BASE TABLE';",
            conn,
        )
    )
    check('LEGACY-PRE-14-TABLES', V001_TABLES, legacy_pre_tables)

    before_snapshot = snapshot_v001_tables(args.legacy, conn)
    before_hashes = hash_v001_tables(args.legacy, conn)
    activated_at_before = sql(args.legacy, 'SELECT activated_at::text FROM notification_state WHERE id = 1;', conn)
    event_count_before = int(sql(args.legacy, 'SELECT count(*) FROM notification_event;', conn))
    noti_count_before = int(sql(args.legacy, 'SELECT count(*) FROM notification;', conn))

    save('legacy-before-snapshot.json', before_snapshot)
    save('legacy-before-hashes.json', {
        'activatedAt': activated_at_before,
        'notificationEventCount': event_count_before,
        'notificationCount': noti_count_before,
        'tables': before_hashes,
    })

    check('LEGACY-SEEDED-ALL-14-TABLES', True, all(before_hashes[t]['rows'] >= 1 for t in V001_TABLES))
    check('LEGACY-ACTIVATED-BEFORE', True, bool(activated_at_before))

    # 3. Apply canonical 15-table schema.sql to clean and V002 to legacy.
    check('CLEAN-APPLY', 0, apply_with_log(args.clean, canonical_sql, 'clean-apply').returncode)
    check('LEGACY-APPLY', 0, apply_with_log(args.legacy, v002_sql, 'legacy-apply').returncode)

    # 4. Verify exact 15 BASE TABLEs on both clean and legacy.
    for code, db in (('CLEAN', args.clean), ('LEGACY', args.legacy)):
        tables_after = json.loads(
            sql(
                db,
                "SELECT jsonb_agg(table_name ORDER BY table_name) FROM information_schema.tables "
                "WHERE table_schema = 'public' AND table_type = 'BASE TABLE';",
                conn,
            )
        )
        check(f'{code}-15-TABLES-COUNT', 15, len(tables_after))
        check(f'{code}-15-TABLES-NAMES', V002_TABLES, tables_after)
        check(f'{code}-USER-HIDDEN-CLASS-EMPTY', '0', sql(db, 'SELECT count(*) FROM user_hidden_class;', conn))

    # 5. Compare complete catalog shape() between clean (schema.sql 15) and legacy (V001 -> V002).
    clean_shape = shape(args.clean, raw_label=args.clean)
    legacy_shape = shape(args.legacy, raw_label=args.legacy)
    check('SCHEMA-EQUIVALENCE', clean_shape, legacy_shape)
    save('schema-after.json', legacy_shape)

    # 6. Verify 100% data preservation, microsecond activated_at preservation, and zero backfill.
    after_snapshot = snapshot_v001_tables(args.legacy, conn)
    after_hashes = hash_v001_tables(args.legacy, conn)
    activated_at_after = sql(args.legacy, 'SELECT activated_at::text FROM notification_state WHERE id = 1;', conn)
    event_count_after = int(sql(args.legacy, 'SELECT count(*) FROM notification_event;', conn))
    noti_count_after = int(sql(args.legacy, 'SELECT count(*) FROM notification;', conn))

    save('legacy-after-snapshot.json', after_snapshot)
    save('legacy-after-hashes.json', {
        'activatedAt': activated_at_after,
        'notificationEventCount': event_count_after,
        'notificationCount': noti_count_after,
        'tables': after_hashes,
    })

    check('LEGACY-ROW-VALUES', before_snapshot, after_snapshot)
    check('LEGACY-ALL-COLUMNS-HASH', before_hashes, after_hashes)
    check('LEGACY-ACTIVATED-AT-EXACT', activated_at_before, activated_at_after)
    check('LEGACY-NO-BACKFILL', [event_count_before, noti_count_before], [event_count_after, noti_count_after])

    # 7. Canonical schema.sql re-apply idempotency on clean (needed by Spring test spring.sql.init.mode=always).
    check('CLEAN-REAPPLY-IDEMPOTENT', 0, apply_with_log(args.clean, canonical_sql, 'clean-reapply').returncode)
    check('CLEAN-REAPPLY-SHAPE', clean_shape, shape(args.clean))

    # 8. Replay V002 a second time on legacy: must fail & preserve exact shape and hashes.
    replay_proc = apply_with_log(args.legacy, v002_sql, 'replay-rejection')
    check(
        'REPLAY-REJECT',
        True,
        replay_proc.returncode != 0 and b'V002 requires 14-table V001 baseline' in replay_proc.stderr,
    )
    check('REPLAY-ATOMIC-SHAPE', legacy_shape, shape(args.legacy))
    check('REPLAY-ATOMIC-HASH', after_hashes, hash_v001_tables(args.legacy, conn))

    # 9. Late DDL conflict on guard (14-table V001 baseline): create conflicting index name beforehand,
    # run V002, verify failure & 100% atomic rollback (neither altered constraints nor user_hidden_class remain).
    guard_pre_tables = json.loads(
        sql(
            args.guard,
            "SELECT jsonb_agg(table_name ORDER BY table_name) FROM information_schema.tables "
            "WHERE table_schema = 'public' AND table_type = 'BASE TABLE';",
            conn,
        )
    )
    check('GUARD-PRE-14-TABLES', V001_TABLES, guard_pre_tables)
    sql(args.guard, 'CREATE INDEX idx_user_hidden_class_class_id ON users(token_version);', conn)
    guard_before_shape = shape(args.guard, raw_label=f'{args.guard}-before')

    late_proc = apply_with_log(args.guard, v002_sql, 'late-error-rollback')
    check(
        'LATE-DDL-FAILURE-REJECT',
        True,
        late_proc.returncode != 0 and b'idx_user_hidden_class_class_id' in late_proc.stderr,
    )
    check('LATE-DDL-ALL-ROLLED-BACK', guard_before_shape, shape(args.guard, raw_label=f'{args.guard}-after'))
    check(
        'LATE-DDL-NO-ORPHAN-TABLE',
        't',
        sql(args.guard, "SELECT to_regclass('public.user_hidden_class') IS NULL;", conn),
    )

    save(
        'migration-source.json',
        {
            'canonicalSchemaSha256': hashlib.sha256(canonical_sql.read_bytes()).hexdigest(),
            'v001MigrationSha256': hashlib.sha256(v001_sql.read_bytes()).hexdigest(),
            'v002MigrationSha256': hashlib.sha256(v002_sql.read_bytes()).hexdigest(),
            'databases': {
                'clean': args.clean,
                'legacy': args.legacy,
                'guard': args.guard,
            },
            'boundary': 'PB-03 schema/migration verification only; PB-04 (G08) and PB-05 (Notifications) remain Chưa chạy',
            'newProductAcPassed': 0,
        },
    )

    print(
        json.dumps(
            {
                'checksPassed': len(checks),
                'checksTotal': len(checks),
                'status': 'GATE-PB-03-02 PASS (two-path equivalence, data preservation, replay & rollback verified)',
            },
            ensure_ascii=False,
        )
    )


if __name__ == '__main__':
    main()
