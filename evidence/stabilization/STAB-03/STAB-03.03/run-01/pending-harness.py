from api_helpers import *
from concurrent.futures import ThreadPoolExecutor
import time,sys
sys.stdout.reconfigure(encoding='utf-8')
RUN=ROOT/'evidence/stabilization/STAB-03/STAB-03.03/run-01';case=json.loads((QA/'step03-fixture.json').read_text());release=QA/'release-pending.flag'
assert not release.exists()
assert int(db(f"SELECT class_id FROM assignment WHERE id={int(case['assignmentId'])};"))==FIXTURE['classId']
events=[];teacher=login('teacher',events);student=login('student',events)
psql=subprocess.Popen(['docker','exec','-i','-e','PGAPPNAME=stab03_pending_fixture','learnclass-postgres','psql','-U','learnclass','-d','learnclass_stab02_20261207','-At','-v','ON_ERROR_STOP=1'],stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.PIPE,text=True)
pool=ThreadPoolExecutor(max_workers=1);future=None;raw=[]
try:
 psql.stdin.write(f"BEGIN;\nSELECT id FROM assignment WHERE id={int(case['assignmentId'])} FOR UPDATE;\nSELECT 'STAB03_LOCK_READY';\n");psql.stdin.flush()
 for _ in range(10):
  line=psql.stdout.readline().strip();raw.append(line)
  if line=='STAB03_LOCK_READY':break
 else:raise RuntimeError('Did not acquire fixture row lock')
 future=pool.submit(request,f"/assignments/{case['assignmentId']}/submission",{},student,files=[('file',case['newFilename'],Path(case['newFilePath']).read_bytes())],events=events,timeout=600)
 for _ in range(20):
  status,rows,_=request(f"/assignments/{case['assignmentId']}/submissions",token=teacher)
  if status==200 and rows[0]['onTimeProcessing']:break
  time.sleep(.2)
 else:raise RuntimeError('Real upload did not enter Processing')
 ready={'time':datetime.now(timezone(timedelta(hours=7))).isoformat(),'assignmentId':case['assignmentId'],'submissionId':case['submissionId'],'deadline':case['deadline'],'realPendingObserved':True,'rows':rows,'rowLockHeld':True,'releaseFlag':str(release)}
 (RUN/'pending-held.json').write_text(json.dumps(ready,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print(json.dumps({'pending':True,'assignmentId':case['assignmentId'],'deadline':case['deadline'],'releaseFlag':str(release)}),flush=True)
 start=time.monotonic()
 while not release.exists():
  if future.done():raise RuntimeError('Upload unexpectedly completed while row lock was held')
  if time.monotonic()-start>540:raise RuntimeError('Pending fixture safety timeout')
  time.sleep(.25)
 psql.stdin.write('COMMIT;\n\\q\n');psql.stdin.flush();psql.stdin.close();psql.wait(timeout=15)
 status,res,_=future.result(timeout=30);assert status==200
 status,content,headers=request(f"/submissions/{case['submissionId']}/download",token=teacher,events=events);assert status==200 and hashlib.sha256(content).hexdigest()==case['newFileSha256']
 new_version=headers['X-Submission-File-Version'];assert new_version!=case['oldVersion']
 status,rows,_=request(f"/assignments/{case['assignmentId']}/submissions",token=teacher,events=events);assert status==200 and not rows[0]['onTimeProcessing'] and rows[0]['score'] is None
 result={'time':datetime.now(timezone(timedelta(hours=7))).isoformat(),'realPendingObserved':True,'rowLockReleased':True,'uploadCompletedStatus':200,'newFilename':case['newFilename'],'newSha256':case['newFileSha256'],'newVersion':new_version,'oldVersion':case['oldVersion'],'scoreRemainsNull':True,'rows':rows,'events':events,'lockOutput':raw,'lockProcessExitCode':psql.returncode}
 (RUN/'pending-released.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print(json.dumps({'pendingReleased':True,'upload':200,'versionChanged':True,'score':None}),flush=True)
finally:
 if psql.poll() is None:
  try:psql.stdin.write('ROLLBACK;\n\\q\n');psql.stdin.flush();psql.stdin.close();psql.wait(timeout=15)
  except Exception:psql.terminate()
 pool.shutdown(wait=True)
