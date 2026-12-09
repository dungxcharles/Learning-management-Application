"""DB helpers for explicit disposable STAB06 databases, using Docker psql only.
Never accepts the application/user database. No Python packages required.
"""
from pathlib import Path
import subprocess,json,re
ROOT=Path(__file__).resolve().parents[5]
TABLES=['assignment','class_member','classes','document','question','question_option','quiz','quiz_answer','quiz_attempt','submission','users']
def guarded(db):
 if not re.fullmatch(r'learnclass_stab06_(clean|legacy|guard|harness)_[a-z0-9_]+',db):raise ValueError('Only explicitly named STAB06 disposable databases are accepted')
 return db
def command(args,stdin=None):
 p=subprocess.run(args,input=stdin,stdout=subprocess.PIPE,stderr=subprocess.PIPE)
 return p
def sql(db,query,container='learnclass-postgres',expect=0):
 guarded(db)
 p=command(['docker','exec','-i',container,'psql','-X','-U','learnclass','-d',db,'-v','ON_ERROR_STOP=1','-A','-t'],query.encode())
 if p.returncode!=expect:raise RuntimeError(f'psql exit={p.returncode}: '+p.stderr.decode('utf-8','replace'))
 return p.stdout.decode('utf-8').strip()
def apply(db,path,container='learnclass-postgres'):
 guarded(db)
 p=command(['docker','exec','-i',container,'psql','-X','-U','learnclass','-d',db,'-v','ON_ERROR_STOP=1','--single-transaction'],Path(path).read_bytes())
 return p
def create(db,container='learnclass-postgres'):
 guarded(db)
 p=command(['docker','exec',container,'createdb','-U','learnclass','-T','template0','-E','UTF8','--locale=C',db])
 if p.returncode:raise RuntimeError(p.stderr.decode())
def snapshot(db,container='learnclass-postgres'):
 # Exclude password hashes from evidence while hashing all original rows separately.
 result={}
 for t in TABLES:
  result[t]=json.loads(sql(db,f"SELECT COALESCE(jsonb_agg(to_jsonb(x) - 'password_hash' - 'published_at' - 'grade_revision' ORDER BY id),'[]') FROM {t} x",container))
 return result
