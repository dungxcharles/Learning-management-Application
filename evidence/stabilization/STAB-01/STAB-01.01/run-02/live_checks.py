"""Local read-only diagnostic endpoints for actual browser evidence; no product changes."""
from pathlib import Path
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlparse, parse_qs
from datetime import datetime, timezone
import subprocess, json, hashlib, urllib.request, urllib.error

ROOT=Path(__file__).resolve().parents[2]
OUT=ROOT/'logs/stab-01-20261207-run02'
EVIDENCE=ROOT/'evidence/stabilization/STAB-01'
def command(args):
    r=subprocess.run(args,cwd=ROOT,capture_output=True,timeout=30)
    if r.returncode:raise RuntimeError('Read-only command failed: '+args[0])
    return r.stdout.decode('utf-8-sig',errors='replace').strip()
def sql(db,q):
    return command(['docker','exec','learnclass-postgres','psql','-U','learnclass','-d',db,'-At','-v','ON_ERROR_STOP=1','-c',q])
def counts(db):
    tables=['users','classes','document','quiz','quiz_attempt','assignment','submission']
    return dict((t,int(sql(db,'SELECT count(*) FROM '+t))) for t in tables)
def http(url):
    try:
        with urllib.request.urlopen(url,timeout=10) as r:return {'url':url,'status':r.status}
    except urllib.error.HTTPError as e:return {'url':url,'status':e.code}
def snapshot(kind):
    base={'tool':'LearnClass local read-only diagnostic endpoint; not a product feature',
          'observed_at_utc':datetime.now(timezone.utc).isoformat(),
          'mode':'Live commands/queries executed on this HTTP request. No database writes.'}
    if kind=='identity':
        base.update(branch=command(['git','branch','--show-current']),head=command(['git','rev-parse','HEAD']),
           application_diff=command(['git','diff','--name-only','--','backend','frontend']),
           jar_sha256=hashlib.sha256((ROOT/'backend/target/learnclass-backend-0.1.0-SNAPSHOT.jar').read_bytes()).hexdigest(),
           docker_status=command(['docker','inspect','learnclass-postgres','--format','{{.State.Status}}/{{.State.Health.Status}}']),
           docker_ports=command(['docker','port','learnclass-postgres']),
           docker_volume=command(['docker','inspect','learnclass-postgres','--format','{{range .Mounts}}{{.Name}} {{end}}']),
           processes=json.loads(command(['powershell','-NoProfile','-Command',
              'Get-CimInstance Win32_Process -Filter "ProcessId=34340 OR ProcessId=34000 OR ProcessId=7788" | Select-Object ProcessId,Name,ExecutablePath,CommandLine | ConvertTo-Json'])),
           dev_database_counts=counts('learnclass'))
    elif kind=='fixtures':
        base.update(database='learnclass_stab_20261207',
          encoding=sql('learnclass_stab_20261207',"SELECT pg_encoding_to_char(encoding) FROM pg_database WHERE datname=current_database()"),
          public_table_count=sql('learnclass_stab_20261207',"SELECT count(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE'"),
          counts=counts('learnclass_stab_20261207'),
          accounts=sql('learnclass_stab_20261207','SELECT id,username,role FROM users ORDER BY id'),
          class_ids=sql('learnclass_stab_20261207','SELECT id,teacher_id,length(name) FROM classes ORDER BY id'),
          deadlines=sql('learnclass_stab_20261207','SELECT id,status,deadline FROM assignment ORDER BY id'),
          score_and_file_versions=sql('learnclass_stab_20261207',"SELECT id,assignment_id,student_id,length(original_file_name),COALESCE(score::text,'NULL'),submitted_at,graded_at FROM submission ORDER BY id"),
          memberships=sql('learnclass_stab_20261207','SELECT class_id,student_id,joined_at FROM class_member ORDER BY id'))
    elif kind=='runtime':
        base.update(frontend=http('http://127.0.0.1:15174/'),
          backend_unauthenticated=http('http://127.0.0.1:18080/api/v1/users/me'),
          proxy_unauthenticated=http('http://127.0.0.1:15174/api/v1/users/me'),
          database='learnclass_stab_20261207',database_port=5434,backend_port=18080,frontend_port=15174,
          jar_sha256=hashlib.sha256((ROOT/'backend/target/learnclass-backend-0.1.0-SNAPSHOT.jar').read_bytes()).hexdigest(),
          build_policy='Reuse successful run-01 builds only if source diff is empty and JAR/source hashes match; package used skipTests.')
    else:raise ValueError('Unknown endpoint')
    return base
class Handler(BaseHTTPRequestHandler):
    def log_message(self,*args):pass
    def do_GET(self):
        u=urlparse(self.path);kind=u.path.strip('/');phase=parse_qs(u.query).get('phase',[''])[0]
        if kind not in ['identity','fixtures','runtime'] or phase not in ['before','after']:
            self.send_error(404);return
        try:
            data=snapshot(kind);data['phase']=phase
            body=json.dumps(data,ensure_ascii=False,indent=2).encode('utf-8')
            step={'identity':1,'fixtures':2,'runtime':3}[kind]
            dest=EVIDENCE/f'STAB-01.{step:02d}'/'run-02';dest.mkdir(parents=True,exist_ok=True)
            (dest/f'{phase}-live-query.json').write_bytes(body)
            self.send_response(200);self.send_header('Content-Type','application/json; charset=utf-8')
            self.send_header('Cache-Control','no-store');self.send_header('Content-Length',str(len(body)));self.end_headers();self.wfile.write(body)
        except Exception as e:
            self.send_error(500,str(e))
if __name__=='__main__':
    ThreadingHTTPServer(('127.0.0.1',15176),Handler).serve_forever()
