from pathlib import Path
import json,subprocess,os,sys,socket,time,secrets,hashlib,urllib.request,urllib.error,difflib
from datetime import datetime,timezone,timedelta
ROOT=Path(r'C:\LMS-SE\learning-management-application');WORK=Path(__file__).parent
RUN=ROOT/'evidence/stabilization/STAB-08/STAB-08.03/run-02'
R=json.loads((WORK/'runtime.json').read_text(encoding='utf-8'));CONTAINER=R['Container'];DB=R['DbName']
OLD=Path(r'C:\LMS-SE\.tools\stab06-final');NODE=Path(r'C:\LMS-SE\.tools\node-v24.22.3-win-x64\node.exe');JAVA=Path(r'C:\LMS-SE\.tools\jdk-21.0.13.1+2\bin\java.exe');JAR=OLD/'backend-checkout/target/learnclass-backend-0.1.0-SNAPSHOT.jar'
sys.stdout.reconfigure(encoding='utf-8');sys.dont_write_bytecode=True
def now():return datetime.now(timezone(timedelta(hours=7))).isoformat()
def save(p,x):p.write_text(json.dumps(x,ensure_ascii=False,indent=2),encoding='utf-8')
def call(args,data=None):
 p=subprocess.run(args,input=data,stdout=subprocess.PIPE,stderr=subprocess.PIPE,cwd=ROOT)
 if p.returncode:raise RuntimeError('Command failed: '+str(args[:3])+'; '+p.stderr.decode('utf-8','replace')[:500])
 return p.stdout.decode('utf-8','replace').strip()
def sql(q,db=DB):return call(['docker','exec','-i',CONTAINER,'psql','-X','-U','learnclass','-d',db,'-qAt','-v','ON_ERROR_STOP=1'],q.encode('utf-8'))
def free(port):
 with socket.socket() as s:return s.connect_ex(('127.0.0.1',port))!=0
def status(url):
 try:
  with urllib.request.urlopen(url,timeout=4) as r:return r.status
 except urllib.error.HTTPError as e:return e.code
 except (urllib.error.URLError,TimeoutError,ConnectionError):return None
def private():return json.loads((WORK/'private-state.json').read_text(encoding='utf-8'))
def spawn(args,env,label,cwd=ROOT):
 out=(WORK/(label+'.out.log')).open('ab');err=(WORK/(label+'.err.log')).open('ab')
 p=subprocess.Popen(args,cwd=cwd,env=env,stdout=out,stderr=err,creationflags=subprocess.CREATE_NO_WINDOW)
 R[label+'Pid']=p.pid;save(WORK/'runtime.json',R);return p.pid
def prepare():
 assert DB=='learnclass_stab08_recheck_20261210' and R['DbPort']==15436
 assert call(['docker','inspect','--format','{{index .Config.Labels "learnclass.task"}}',CONTAINER])=='STAB-06-final'
 if call(['docker','inspect','--format','{{.State.Running}}',CONTAINER])!='true':call(['docker','start',CONTAINER])
 for _ in range(50):
  p=subprocess.run(['docker','exec',CONTAINER,'pg_isready','-U','learnclass'],capture_output=True)
  if p.returncode==0:break
  time.sleep(.2)
 assert p.returncode==0,'Dedicated PostgreSQL not ready'
 existing=sql('SELECT datname FROM pg_database WHERE NOT datistemplate ORDER BY datname','postgres').splitlines();assert DB not in existing,'New DB already exists; inspect checkpoint, do not reset'
 old=json.loads((OLD/'private.json').read_text(encoding='utf-8'))
 state={'password':secrets.token_urlsafe(24),'jwtSecret':secrets.token_urlsafe(48),'dbPassword':old['password'],'accounts':{},'classes':{},'quizzes':{},'assignments':{},'submissions':{}}
 save(WORK/'private-state.json',state);(WORK/'uploads').mkdir(exist_ok=True)
 sql('CREATE DATABASE '+DB+' TEMPLATE template0 ENCODING \'UTF8\'','postgres')
 schema=ROOT/'backend/src/main/resources/schema.sql';result=sql(schema.read_text(encoding='utf-8'))
 (RUN/'schema-apply.txt').write_text(result,encoding='utf-8')
 tables=sql("SELECT count(*) FROM information_schema.tables WHERE table_schema='public'")
 save(RUN/'environment-prepare.json',{'time':now(),'container':CONTAINER,'db':DB,'dbPort':15436,'existingDatabasesPreserved':existing,'newTables':int(tables),'schemaSha256':hashlib.sha256(schema.read_bytes()).hexdigest(),'userEnvironment':'5173/8080/5433 kept','originalDataReset':False})
 print(json.dumps({'prepared':DB,'tables':tables}))
def start_backend():
 assert free(18092),'Port18092 in use; inspect identity'
 p=private();env=os.environ.copy();env.update(DB_HOST='127.0.0.1',DB_PORT='15436',DB_NAME=DB,DB_USER='learnclass',DB_PASSWORD=p['dbPassword'],JWT_SECRET=p['jwtSecret'],FILE_STORAGE_DIR=str(WORK/'uploads'),SPRING_SQL_INIT_MODE='never')
 source=ROOT/'backend/src/main';copy=OLD/'backend-checkout/src/main'
 assert all((copy/f.relative_to(source)).read_bytes()==f.read_bytes() for f in source.rglob('*') if f.is_file())
 pid=spawn([str(JAVA),'-jar',str(JAR),'--server.port=18092','--server.address=127.0.0.1'],env,'backend',OLD/'backend-checkout');print(json.dumps({'backendPid':pid}))
def start_proxy():
 assert free(19092),'Port19092 occupied'
 src=(ROOT/'docs/tests/stabilization/harness/stab08/network_proxy.mjs').read_text(encoding='utf-8')
 text=src.replace("path.resolve('logs/stab08-20261210')",'path.resolve('+json.dumps(str(WORK).replace('\\','/'))+')').replace('learnclass_stab08_20261210',DB).replace('18091','18092').replace('19091','19092')
 (WORK/'network_proxy.mjs').write_text(text,encoding='utf-8')
 (RUN/'proxy-adaptation.diff').write_text(''.join(difflib.unified_diff(src.splitlines(True),text.splitlines(True),fromfile='original-network_proxy.mjs',tofile='recheck-network_proxy.mjs')),encoding='utf-8')
 save(WORK/'proxy-control.json',{'tag':'startup','rules':[],'releaseAll':True})
 pid=spawn([str(NODE),str(WORK/'network_proxy.mjs')],os.environ.copy(),'proxy');print(json.dumps({'proxyPid':pid}))
def start_frontend():
 assert free(15192),'Port15192 occupied'
 env=os.environ.copy();env['LEARNCLASS_API_TARGET']='http://127.0.0.1:19092';env['PATH']=str(NODE.parent)+os.pathsep+env.get('PATH','')
 pid=spawn([str(NODE),str(ROOT/'frontend/node_modules/vite/bin/vite.js'),'--host','localhost','--port','15192','--strictPort'],env,'frontend',ROOT/'frontend');print(json.dumps({'frontendPid':pid}))
class Client:
 def __init__(self,output='fixture-api-requests.json'):self.p=private();self.records=[];self.output=output
 def req(self,method,path,data=None,account=None,expected=200,multipart=False,timeout=20):
  headers={};body=None
  if account:headers['Authorization']='Bearer '+self.p['accounts'][account]['token']
  if multipart:
   boundary='S08RecheckBoundary';parts=[]
   for k,v in data.items():
    if isinstance(v,bytes):parts.append(f'--{boundary}\r\nContent-Disposition: form-data; name="{k}"; filename="s08-recheck.pdf"\r\nContent-Type: application/pdf\r\n\r\n'.encode()+v+b'\r\n')
    else:parts.append(f'--{boundary}\r\nContent-Disposition: form-data; name="{k}"\r\n\r\n{v}\r\n'.encode())
   body=b''.join(parts)+f'--{boundary}--\r\n'.encode();headers['Content-Type']='multipart/form-data; boundary='+boundary
  elif data is not None:body=json.dumps(data).encode();headers['Content-Type']='application/json'
  request=urllib.request.Request('http://127.0.0.1:18092/api/v1'+path,data=body,headers=headers,method=method)
  try:
   with urllib.request.urlopen(request,timeout=timeout) as r:code=r.status;raw=r.read();h=dict(r.headers)
  except urllib.error.HTTPError as r:code=r.code;raw=r.read();h=dict(r.headers)
  try:value=json.loads(raw) if raw else None
  except (ValueError,UnicodeDecodeError):value={'bytes':len(raw),'sha256':hashlib.sha256(raw).hexdigest()}
  self.records.append({'time':now(),'method':method,'path':path,'account':account,'status':code,'body':None if path.startswith('/auth/') else value})
  save(RUN/self.output,{'requests':self.records})
  assert code==expected,(method,path,code,expected)
  return value,h
 def persist(self):save(WORK/'private-state.json',self.p)
 def login(self,key):
  a=self.p['accounts'][key];v,_=self.req('POST','/auth/login',{'username':a['username'],'password':self.p['password']});a['token']=v['accessToken'];a['user']=v['user'];self.persist()
def seed():
 assert status('http://127.0.0.1:18092/api/v1/users/me')==401
 c=Client();assert not c.p['accounts'],'Fixture already seeded; inspect instead of duplicating'
 for k,role in [('ta','TEACHER'),('tb','TEACHER'),('t7','TEACHER'),('s1','STUDENT'),('s0','STUDENT'),('dq','STUDENT'),('da','STUDENT'),('late','STUDENT')]:
  username='s08r2_'+k;display='S08 Recheck '+k.upper()
  c.req('POST','/auth/register',{'username':username,'displayName':display,'role':role,'password':c.p['password'],'confirmPassword':c.p['password']},expected=201)
  c.p['accounts'][k]={'username':username};c.login(k)
 def cls(key,name,owner):
  v,_=c.req('POST','/classes',{'name':name,'description':'Isolated STAB08 recheck fixture'},owner,201);c.p['classes'][key]=v;c.persist();return v
 cls('a','S08R2 Class A One','ta');cls('b','S08R2 Class A Two','ta');cls('other','S08R2 Teacher B Private','tb')
 for i in range(7):cls('many'+str(i),'S08R2 Many '+str(i+1),'t7')
 for account,keys in [('s1',['a','b']),('dq',['a']),('da',['a'])]:
  for key in keys:c.req('POST','/classes/join',{'joinCode':c.p['classes'][key]['joinCode']},account)
 stamp=datetime.now(timezone.utc);future=(stamp+timedelta(hours=4)).isoformat();short=(stamp+timedelta(seconds=100)).isoformat()
 def quiz(key,title,cl,owner,published=True,deadline=future):
  v,_=c.req('POST',f"/classes/{c.p['classes'][cl]['id']}/quizzes",{'title':title,'deadline':deadline,'timeLimit':30},owner,201)
  c.req('PUT',f"/quizzes/{v['id']}/questions",{'questions':[{'content':'Recheck isolated question','options':[{'content':'Option '+str(i+1),'isCorrect':i==0} for i in range(4)]}]},owner)
  if published:v,_=c.req('POST',f"/quizzes/{v['id']}/publish",account=owner)
  c.p['quizzes'][key]=v;c.persist()
 quiz('live','S08R2 A Live Quiz','a','ta');quiz('draft','S08R2 A Draft Quiz','a','ta',False);quiz('closed','S08R2 A Closing Quiz','a','ta',deadline=short);quiz('b','S08R2 B Live Quiz','b','ta');quiz('other','S08R2 Private Quiz','other','tb')
 def ass(key,title,cl,owner,published=True,deadline=future):
  v,_=c.req('POST',f"/classes/{c.p['classes'][cl]['id']}/assignments",{'title':title,'instructions':'Read the isolated task and submit a PDF.','deadline':deadline},owner,201,True)
  if published:v,_=c.req('POST',f"/assignments/{v['id']}/publish",account=owner)
  c.p['assignments'][key]=v;c.persist()
 for key,title,published,dl in [('todo','S08R2 A Todo',True,future),('submitted','S08R2 A Submitted',True,future),('processing','S08R2 A Processing',True,future),('graded','S08R2 A Graded',True,short),('missing','S08R2 A Missing',True,short),('draft','S08R2 A Draft',False,future)]:ass(key,title,'a','ta',published,dl)
 ass('b','S08R2 B Assignment','b','ta');ass('other','S08R2 Private Assignment','other','tb')
 from reportlab.pdfgen import canvas
 p=WORK/'answer.pdf';pdf=canvas.Canvas(str(p));pdf.drawString(72,760,'STAB08 isolated synthetic answer');pdf.save();data=p.read_bytes()
 for key in ['submitted','graded']:
  v,_=c.req('POST',f"/assignments/{c.p['assignments'][key]['id']}/submission",{'file':data},'s1',201,True);c.p['submissions'][key]=v;c.persist()
 for key in ['live','closed']:
  a,_=c.req('POST',f"/quizzes/{c.p['quizzes'][key]['id']}/attempts",account='s1')
  c.req('POST',f"/attempts/{a['id']}/submit",{'answers':[]},'s1');c.p['quizzes'][key]['fixtureAttemptId']=a['id'];c.persist()
 fixture={k:({a:{'username':v['username'],'id':v['user']['id'],'role':v['user']['role']} for a,v in c.p[k].items()} if k=='accounts' else c.p[k]) for k in ['accounts','classes','quizzes','assignments','submissions']}
 fixture.update({'time':now(),'shortDeadline':short,'futureDeadline':future,'businessDataFromRealAPI':True,'database':DB})
 save(RUN/'fixture.json',fixture);print(json.dumps({'fixtureReady':True,'accounts':len(c.p['accounts']),'classes':len(c.p['classes']),'quizzes':len(c.p['quizzes']),'assignments':len(c.p['assignments']),'shortDeadline':short}))
def control(tag,mode='normal',path=None,count=1,release=False):
 v={'tag':tag,'rules':[],'releaseAll':release}
 if mode!='normal':v['rules']=[{'id':secrets.token_hex(8),'path':path,'mode':mode,'count':count}]
 tmp=WORK/'proxy-control.next.json';save(tmp,v);tmp.replace(WORK/'proxy-control.json');return v
if __name__=='__main__':
 action=sys.argv[1]
 if action in ['prepare','start_backend','start_proxy','start_frontend','seed']:globals()[action]()
 elif action=='ready':print(json.dumps({'backend':status('http://127.0.0.1:18092/api/v1/users/me'),'frontend':status('http://localhost:15192/login'),'proxy':status('http://localhost:15192/api/v1/users/me')}))
 elif action=='control':print(json.dumps(control(*sys.argv[2:5])))
