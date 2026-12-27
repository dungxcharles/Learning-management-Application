"""DB helpers for explicit disposable PB-03 (V002) databases.

Supports both direct psql/createdb over TCP (--host/--port/--user) and
Docker exec (--container). Uses Python stdlib only.
Never accepts application/dev databases (learnclass, learnclass_test, etc.).
"""
from dataclasses import dataclass
from pathlib import Path
import json
import os
import re
import subprocess

ROOT = Path(__file__).resolve().parents[5]

V001_TABLES = [
    'assignment',
    'class_member',
    'classes',
    'document',
    'notification',
    'notification_event',
    'notification_state',
    'question',
    'question_option',
    'quiz',
    'quiz_answer',
    'quiz_attempt',
    'submission',
    'users',
]

V002_TABLES = sorted(V001_TABLES + ['user_hidden_class'])

DB_NAME_PATTERN = re.compile(r'learnclass_pb03_(clean|legacy|guard)_[a-z0-9_]+')


@dataclass(frozen=True)
class DbConn:
    host: str = '127.0.0.1'
    port: int = 5432
    user: str = 'postgres'
    password: str = ''
    container: str = ''


def guarded(db: str) -> str:
    if not DB_NAME_PATTERN.fullmatch(db or ''):
        raise ValueError(
            f"Refused non-PB03 database name {db!r}; must match ^{DB_NAME_PATTERN.pattern}$"
        )
    return db


def _env(conn: DbConn):
    env = os.environ.copy()
    if conn.password and not conn.container:
        env['PGPASSWORD'] = conn.password
    return env


def _psql_prefix(db: str, conn: DbConn):
    guarded(db)
    if conn.container:
        return ['docker', 'exec', '-i', conn.container, 'psql', '-X', '-U', conn.user, '-d', db]
    return ['psql', '-X', '-h', conn.host, '-p', str(conn.port), '-U', conn.user, '-d', db]


def command(args, stdin=None, env=None):
    return subprocess.run(args, input=stdin, stdout=subprocess.PIPE, stderr=subprocess.PIPE, env=env)


def sql(db: str, query: str, conn: DbConn, expect: int = 0) -> str:
    args = _psql_prefix(db, conn) + ['-v', 'ON_ERROR_STOP=1', '-A', '-t']
    p = command(args, stdin=query.encode('utf-8'), env=_env(conn))
    if p.returncode != expect:
        raise RuntimeError(f'psql exit={p.returncode}: ' + p.stderr.decode('utf-8', 'replace'))
    return p.stdout.decode('utf-8').strip()


def sql_verbose(db: str, query: str, conn: DbConn):
    args = _psql_prefix(db, conn) + ['-q', '-A', '-t', '-v', 'ON_ERROR_STOP=1', '-v', 'VERBOSITY=verbose']
    return command(args, stdin=query.encode('utf-8'), env=_env(conn))


def apply_file(db: str, path: Path, conn: DbConn):
    args = _psql_prefix(db, conn) + ['-v', 'ON_ERROR_STOP=1', '--single-transaction']
    return command(args, stdin=Path(path).read_bytes(), env=_env(conn))


def create_db(db: str, conn: DbConn):
    guarded(db)
    if conn.container:
        args = ['docker', 'exec', conn.container, 'createdb', '-U', conn.user,
                '-T', 'template0', '-E', 'UTF8', '--locale=C', db]
    else:
        args = ['createdb', '-h', conn.host, '-p', str(conn.port), '-U', conn.user,
                '-T', 'template0', '-E', 'UTF8', '--locale=C', db]
    p = command(args, env=_env(conn))
    if p.returncode != 0:
        raise RuntimeError(p.stderr.decode('utf-8', 'replace'))


def snapshot_v001_tables(db: str, conn: DbConn) -> dict:
    """Capture ordered JSON rows of all 14 V001 tables, stripping users.password_hash from evidence."""
    result = {}
    for table in V001_TABLES:
        expr = "to_jsonb(x) - 'password_hash'" if table == 'users' else 'to_jsonb(x)'
        q = f"SELECT COALESCE(jsonb_agg({expr} ORDER BY id), '[]') FROM {table} x;"
        result[table] = json.loads(sql(db, q, conn))
    return result


def hash_v001_tables(db: str, conn: DbConn) -> dict:
    """Hash every column (including password_hash) of all 14 V001 tables with MD5 and SHA-256."""
    import hashlib
    hashes = {}
    for table in V001_TABLES:
        md5_val = sql(
            db,
            f"SELECT md5(COALESCE(string_agg(to_jsonb(x)::text, '' ORDER BY id), '')) FROM {table} x;",
            conn,
        )
        full_dump = sql(
            db,
            f"SELECT COALESCE(string_agg(to_jsonb(x)::text, E'\\n' ORDER BY id), '') FROM {table} x;",
            conn,
        )
        row_count = int(sql(db, f'SELECT count(*) FROM {table};', conn))
        hashes[table] = {
            'rows': row_count,
            'md5': md5_val,
            'sha256': hashlib.sha256(full_dump.encode('utf-8')).hexdigest(),
        }
    return hashes


def add_conn_args(parser):
    parser.add_argument('--host', default='127.0.0.1')
    parser.add_argument('--port', type=int, default=5432)
    parser.add_argument('--user', default='postgres')
    parser.add_argument('--password', default='')
    parser.add_argument('--container', default='')
    return parser


def conn_from_args(args) -> DbConn:
    return DbConn(
        host=args.host,
        port=args.port,
        user=args.user,
        password=args.password,
        container=args.container,
    )
