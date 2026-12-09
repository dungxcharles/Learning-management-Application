from pathlib import Path
from datetime import datetime,timezone,timedelta
import hashlib,json,subprocess,urllib.request,urllib.error,uuid
ROOT=Path(r'C:\LMS-SE\learning-management-application');QA=Path(r'C:\LMS-SE\.tools\stab03')
FIXTURE=json.loads((QA/'fixture-private.json').read_text())
def db(sql):return subprocess.check_output(['docker','exec','learnclass-postgres','psql','-U','learnclass','-d','learnclass_stab02_20261207','-At','-v','ON_ERROR_STOP=1','-c',sql],text=True).strip()
def request(path,data=None,token=None,method=None,files=None,events=None,timeout=20):
 headers={};body=None
 if token:headers['Authorization']='Bearer '+token
 if files is not None:
  boundary='stab03'+uuid.uuid4().hex;chunks=[]
  for key,value in (data or {}).items():chunks.append(f'--{boundary}\r\nContent-Disposition: form-data; name="{key}"\r\n\r\n{value}\r\n'.encode())
  for key,name,content in files:chunks.append(f'--{boundary}\r\nContent-Disposition: form-data; name="{key}"; filename="{name}"\r\nContent-Type: application/pdf\r\n\r\n'.encode()+content+b'\r\n')
  body=b''.join(chunks)+f'--{boundary}--\r\n'.encode();headers['Content-Type']='multipart/form-data; boundary='+boundary
 elif data is not None:body=json.dumps(data).encode();headers['Content-Type']='application/json'
 req=urllib.request.Request('http://127.0.0.1:15174/api/v1'+path,data=body,headers=headers,method=method)
 try:
  with urllib.request.urlopen(req,timeout=timeout) as r:status=r.status;response_headers=r.headers;raw=r.read()
 except urllib.error.HTTPError as e:status=e.code;response_headers=e.headers;raw=e.read()
 if 'download' in path and status==200:result=raw
 else:result=json.loads(raw) if raw else None
 if events is not None:
  event={'time':datetime.now(timezone(timedelta(hours=7))).isoformat(),'method':req.get_method(),'path':path,'status':status}
  if isinstance(result,bytes):event.update(bytes=len(result),sha256=hashlib.sha256(result).hexdigest(),fileVersion=response_headers.get('X-Submission-File-Version'))
  elif isinstance(result,dict) and 'accessToken' in result:event.update(user=result['user'],tokenOmitted=True)
  else:event['response']=result
  events.append(event)
 return status,result,response_headers
def login(role,events=None):
 if role=='outside':username='stab02_teacher_b_step02';password=FIXTURE['teacherPassword']
 else:username=FIXTURE[role+'Username'];password=FIXTURE[role+'Password']
 status,res,_=request('/auth/login',{'username':username,'password':password},events=events);assert status==200
 return res['accessToken']
def create_submission(title,seconds,events):
 teacher=login('teacher',events);student=login('student',events)
 deadline=(datetime.now(timezone.utc)+timedelta(seconds=seconds)).isoformat()
 status,assignment,_=request(f"/classes/{FIXTURE['classId']}/assignments",{'title':title,'instructions':'Isolated real API grading regression fixture.','deadline':deadline},teacher,files=[],events=events);assert status==201
 status,res,_=request(f"/assignments/{assignment['id']}/publish",{},teacher,events=events);assert status==200
 content=Path(FIXTURE['filePath']).read_bytes()
 status,submission,_=request(f"/assignments/{assignment['id']}/submission",{},student,files=[('file',FIXTURE['filename'],content)],events=events);assert status==201
 return {'assignmentId':assignment['id'],'submissionId':submission['id'],'deadline':deadline,'title':title}
