from harness import *
import shutil
R2=ROOT/'evidence/stabilization/STAB-09/STAB-09.02/run-01'
c=Client('readback-api.json',run=R2);checks=[]
def check(name,expected,actual):
 result='Đạt' if expected==actual else 'Không đạt'
 checks.append({'id':name,'expected':expected,'actual':actual,'result':result,'time':now()})
 save(R2/'readback-results.json',{'checks':checks});assert result=='Đạt',name
before=json.loads((R2/'api-before-ui.json').read_text(encoding='utf-8'))
for who in ['ta','tb','s1','late','s0']:c.login(who)
snapshot={}
for key,expected in before.items():
 who,cl,kind=key.split('-');rows,_=c.req('GET',f'/classes/{cl}/{kind}',account=who);snapshot[key]=rows
 fields=['id','classId','title','status','publishedAt','createdAt','deadline','originalFileName','fileSize']
 norm=lambda items:sorted([{k:x[k] for k in fields if k in x} for x in items],key=lambda x:x['id'])
 check(key+'-metadata-preserved',norm(expected),norm(rows))
for path,who,expected in [('/quizzes/5','late',403),('/classes/1','tb',403),('/classes/1','s0',403),('/classes/1',None,401),('/documents/2/download','s0',403),('/documents/2/download','tb',403),('/documents/4/download','ta',404)]:
 _,_=c.req('GET',path,account=who,expected=expected);check(str(who)+'-'+path+'-status',expected,c.records[-1]['status'])
sha=hashlib.sha256((WORK/'fixture.pdf').read_bytes()).hexdigest()
for who,doc in [('ta',1),('ta',2),('tb',3),('s1',2),('late',2)]:
 content,_=c.req('GET',f'/documents/{doc}/download',account=who);check(who+'-document-'+str(doc)+'-actual-bytes',sha,content['sha256'])
counts=json.loads(sql("SELECT json_build_object('users',(SELECT count(*) FROM users),'classes',(SELECT count(*) FROM classes),'documents',(SELECT count(*) FROM document),'quizzes',(SELECT count(*) FROM quiz),'assignments',(SELECT count(*) FROM assignment),'attempts',(SELECT count(*) FROM quiz_attempt),'submissions',(SELECT count(*) FROM submission))"))
check('No-click-created-attempt-or-submission',{'users':5,'classes':3,'documents':3,'quizzes':5,'assignments':5,'attempts':0,'submissions':2},counts)
scores=json.loads(sql("SELECT json_agg(json_build_object('id',id,'score',score) ORDER BY id) FROM submission"))
check('Original-null-and-grade-eight-preserved',[{'id':1,'score':None},{'id':2,'score':8.0}],scores)
st=json.loads((WORK/'target02-state.json').read_text(encoding='utf-8'))
actual_files={str(f.relative_to(WORK/'uploads')).replace('\\','/'):hashlib.sha256(f.read_bytes()).hexdigest() for f in (WORK/'uploads').rglob('*') if f.is_file()}
check('All-five-original-upload-files-preserved',st['filesBefore'],actual_files)
b=json.loads((R2/'before.json').read_text(encoding='utf-8'));hashes={str(f.relative_to(ROOT)).replace('\\','/'):hashlib.sha256(f.read_bytes()).hexdigest() for name in ['backend/src/main','backend/src/test','frontend/src','frontend/test'] for f in (ROOT/name).rglob('*') if f.is_file()}
backend_old={k:v for k,v in b['sourceHashes'].items() if k.startswith('backend/')}
check('Backend-main-tests-unchanged-from09-01',backend_old,{k:v for k,v in hashes.items() if k.startswith('backend/')})
check('Class-shell-and-StrictMode-unchanged',True,all(hashes[k]==b['sourceHashes'][k] for k in ['frontend/src/main.jsx','frontend/src/pages/ClassDetailPage.jsx','frontend/src/services/classService.js']))
check('STAB08-CSS-preserved',b['sourceHashes']['frontend/src/styles/globalResources.css'],hashes['frontend/src/styles/globalResources.css'])
check('Running-JAR-matches09-01',R['backendJarSha256'],hashlib.sha256(Path(R['backendJar']).read_bytes()).hexdigest())
tests=(R2/'frontend-tests.txt').read_text(encoding='utf-8');check('Frontend-88-no-fail-skip',True,all(x in tests for x in ['tests 88','pass 88','fail 0','skipped 0','cancelled 0']))
build=(R2/'frontend-build.txt').read_text(encoding='utf-8');check('Frontend-build-success',True,'built in' in build and 'index-BKcuUeKO.js' in build)
save(R2/'source-after.json',{'time':now(),'sourceHashes':hashes,'changed':[k for k,v in hashes.items() if b['sourceHashes'].get(k)!=v],'jarSha256':R['backendJarSha256'],'counts':counts,'scores':scores,'uploadHashes':actual_files,'runtime':R,'packageJsonSha256':hashlib.sha256((ROOT/'frontend/package.json').read_bytes()).hexdigest()})
save(R2/'api-after-ui.json',snapshot)
shutil.copyfile(WORK/'verify02.py',R2/'verify02.py');shutil.copyfile(WORK/'target02.py',R2/'target02.py')
print(json.dumps({'readbackChecks':len(checks),'failed':sum(x['result']!='Đạt' for x in checks),'apiRequests':len(c.records),'attempts':counts['attempts'],'submissions':counts['submissions'],'originalFiles':len(actual_files)}))
