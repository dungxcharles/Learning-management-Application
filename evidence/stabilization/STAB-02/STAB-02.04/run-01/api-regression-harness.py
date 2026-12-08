from pathlib import Path
from datetime import datetime,timezone,timedelta
import base64,hashlib,json,subprocess,sys,urllib.request,urllib.error

sys.stdout.reconfigure(encoding='utf-8')
ROOT=Path(r'C:\LMS-SE\learning-management-application')
RUN=ROOT/'evidence/stabilization/STAB-02/STAB-02.04/run-01'
QA=Path(r'C:\LMS-SE\.tools\stab02-step04')
fixture=json.loads((QA/'fixture-private.json').read_text())
baseline=json.loads((RUN/'environment-before.json').read_text(encoding='utf-8'))
events=[];checks=[]
def db(sql):
 return subprocess.check_output(['docker','exec','learnclass-postgres','psql','-U','learnclass','-d','learnclass_stab02_20261207','-At','-v','ON_ERROR_STOP=1','-c',sql],text=True).strip()
def snapshot():
 return {'users':int(db('SELECT count(*) FROM users;')),'classes':int(db('SELECT count(*) FROM classes;')),'attempts':int(db('SELECT count(*) FROM quiz_attempt;')),'teacherMatches':int(db("SELECT count(*) FROM users WHERE lower(username)='stab02_teacher_a';")),'untouchedAccountsFingerprint':db("SELECT md5(string_agg(row_to_json(u)::text,'|' ORDER BY id)) FROM users u WHERE username NOT IN ('stab02_teacher_a','stab02_student_step04');"),'teacherIdentityPasswordFingerprint':db("SELECT md5(row_to_json(t)::text) FROM (SELECT id,username,password_hash,display_name,role,created_at FROM users WHERE username='stab02_teacher_a') t;")}
def request(path,data=None,token=None):
 headers={'Content-Type':'application/json'}
 if token:headers['Authorization']='Bearer '+token
 req=urllib.request.Request('http://127.0.0.1:15174/api/v1'+path,data=json.dumps(data).encode() if data is not None else None,headers=headers)
 try:
  with urllib.request.urlopen(req,timeout=15) as r:
   raw=r.read();status=r.status;body=json.loads(raw) if raw else None
 except urllib.error.HTTPError as e:status=e.code;body=json.loads(e.read())
 safe={'time':datetime.now(timezone(timedelta(hours=7))).isoformat(),'method':req.get_method(),'path':path,'status':status}
 if isinstance(body,dict):
  if 'accessToken' in body:safe.update(accessTokenIssued=bool(body['accessToken']),user=body['user'])
  else:safe['response']=body
 elif body is not None:safe['response']=body
 events.append(safe)
 return status,body
def passed(name,actual):checks.append({'case':name,'result':'Đạt','actual':actual})
def login(role):
 name=fixture[role+'Username'];password=fixture[role+'Password']
 status,res=request('/auth/login',{'username':' '+name.upper()+' ','password':password})
 assert status==200 and res['user']['username']==name and res['user']['role']==role.upper()
 token=res['accessToken'];claims=json.loads(base64.urlsafe_b64decode(token.split('.')[1]+'==='))
 assert claims['userId']==res['user']['id'] and claims['username']==name and claims['role']==role.upper() and claims['tokenVersion']==res['user']['tokenVersion']
 assert not any(k in res for k in ['password','passwordHash','password_hash'])
 status,me=request('/users/me',token=token);assert status==200 and me['id']==res['user']['id']
 status,classes=request('/classes',token=token);assert status==200
 return token,claims,res['user']
before=snapshot();assert before['users']==baseline['usersAfterSetup']==4
errors=[]
for name,username,password in [('wrong_password',fixture['teacherUsername'],'STAB04-wrong-password'),('unknown_username','stab04_unknown_20261208','STAB04-wrong-password')]:
 status,res=request('/auth/login',{'username':username,'password':password})
 assert status==401 and res['errorCode']=='AUTH_INVALID' and 'accessToken' not in res
 errors.append(res['message']);passed(name,{'status':status,'errorCode':res['errorCode'],'tokenIssued':False})
assert errors[0]==errors[1]
teacher_token,teacher_claims,teacher=login('teacher');passed('teacher_login_case_insensitive',{'role':teacher['role'],'claims':{k:teacher_claims[k] for k in ['userId','username','role','tokenVersion']},'meAndClasses':200})
student_token,student_claims,student=login('student');passed('student_login_case_insensitive',{'role':student['role'],'claims':{k:student_claims[k] for k in ['userId','username','role','tokenVersion']},'meAndClasses':200})
status,res=request('/classes/1',token=teacher_token);assert status==403
status,me=request('/users/me',token=teacher_token);assert status==200
passed('forbidden_preserves_server_session',{'forbiddenStatus':403,'meAfterForbidden':200})
base={'username':fixture['teacherUsername'],'password':fixture['teacherPassword'],'confirmPassword':fixture['teacherPassword'],'displayName':'STAB04 Register Check','role':'TEACHER'}
for name,payload,field in [('duplicate_exact',base,'username'),('duplicate_case',{**base,'username':base['username'].upper()},'username'),('empty_fields',{**base,'username':'','displayName':'','password':'','confirmPassword':''},'username'),('password_mismatch',{**base,'username':'stab04_invalid_only','confirmPassword':base['password']+'x'},'confirmPassword')]:
 status,res=request('/auth/register',payload);assert status==400 and res['errorCode']=='VALIDATION_ERROR' and field in res['fieldErrors']
 if name.startswith('duplicate'):assert res['fieldErrors']['username']=='Tên đăng nhập đã tồn tại'
 passed(name,{'status':400,'errorCode':res['errorCode'],'fieldErrors':res['fieldErrors']})
for role,token,claims in [('student',student_token,student_claims),('teacher',teacher_token,teacher_claims)]:
 status,res=request('/auth/logout',{},token=token);assert status==200
 status,res=request('/users/me',token=token);assert status==401
 new_token,new_claims,user=login(role)
 assert new_claims['tokenVersion']==claims['tokenVersion']+1
 passed(role+'_logout_revokes_old_token_and_relogin',{'logout':200,'oldTokenMe':401,'newTokenMeClasses':200,'tokenVersionIncrement':1})
after=snapshot();assert after==before
assert after['untouchedAccountsFingerprint']==baseline['untouchedAccountsFingerprint']
passed('database_integrity',{'usersBefore':before['users'],'usersAfter':after['users'],'teacherMatches':after['teacherMatches'],'classesUnchanged':True,'attemptsUnchanged':True,'nonFixtureAccountsUnchanged':True,'teacherIdentityAndPasswordUnchanged':True})
assert len(checks)==12
result={'time':datetime.now(timezone(timedelta(hours=7))).isoformat(),'gate':'GATE-STAB-02-04','passed':len(checks),'total':12,'checks':checks,'requests':events,'databaseBefore':before,'databaseAfter':after,'notes':['Requests use real backend through Vite proxy; JWTs/passwords are omitted. JWT claims are validated against returned user and token accepted by protected endpoints.','Teacher logout deliberately invalidates the existing browser Teacher session for subsequent AUTH-04 UI 401 test. Only fixture tokenVersion changes are expected.','No password or profile update, account deletion, or change to unrelated accounts.']}
(RUN/'api-regression.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(json.dumps({'passed':len(checks),'total':12,'requests':len(events),'usersBefore':before['users'],'usersAfter':after['users'],'browserTeacherSessionNowInvalid':True},ensure_ascii=False))
