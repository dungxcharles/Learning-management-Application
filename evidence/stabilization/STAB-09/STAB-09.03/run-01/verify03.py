from harness import *
import shutil
R3=ROOT/'evidence/stabilization/STAB-09/STAB-09.03/run-01';R2=ROOT/'evidence/stabilization/STAB-09/STAB-09.02/run-01'
checks=[]
def check(name,expected,actual):
 result='Đạt' if expected==actual else 'Không đạt';checks.append({'id':name,'expected':expected,'actual':actual,'result':result,'time':now()});save(R3/'readback-results.json',{'checks':checks});assert result=='Đạt',name
c=Client('readback-api.json',run=R3)
for who in ['ta','tb','s1','late','s0']:c.login(who)
before=json.loads((R2/'api-before-ui.json').read_text(encoding='utf-8'))
fields=['id','classId','title','status','createdAt','publishedAt','deadline','originalFileName','fileSize']
norm=lambda rows:sorted([{k:x[k] for k in fields if k in x} for x in rows],key=lambda x:x['id'])
for key,expected in before.items():
 who,cl,kind=key.split('-');rows,_=c.req('GET',f'/classes/{cl}/{kind}',account=who);check(key+'-original-metadata-preserved',norm(expected),norm(rows))
f=json.loads((R3/'tie-fixture.json').read_text(encoding='utf-8'));cid=f['class']['id'];assert cid==5
for who in ['ta','s1']:
 for kind in ['documents','quizzes','assignments']:
  rows,_=c.req('GET',f'/classes/{cid}/{kind}',account=who);field='createdAt' if kind=='documents' else 'publishedAt';check(who+'-tie-'+kind,{'ids':[6,7],'times':[f['equalTimestamp']]},{'ids':sorted(x['id'] for x in rows),'times':sorted(set(x[field] for x in rows))})
for path in ['/classes/5','/documents/6/download']:
 c.req('GET',path,account='s0',expected=403);check('S0-current-denial-'+path,403,c.records[-1]['status'])
rows,_=c.req('GET','/classes',account='s0');check('S0-no-removed-membership',False,any(x['id']==5 for x in rows))
stored=json.loads((WORK/'target02-state.json').read_text(encoding='utf-8'))['filesBefore'];current={str(x.relative_to(WORK/'uploads')).replace('\\','/'):hashlib.sha256(x.read_bytes()).hexdigest() for x in (WORK/'uploads').rglob('*') if x.is_file()};check('Five-original-upload-hashes',True,all(current.get(k)==v for k,v in stored.items()))
counts=json.loads(sql("SELECT json_build_object('attempts',(SELECT count(*) FROM quiz_attempt a JOIN quiz q ON q.id=a.quiz_id WHERE q.class_id IN(1,2,3,5)),'submissions',(SELECT count(*) FROM submission s JOIN assignment a ON a.id=s.assignment_id WHERE a.class_id IN(1,2,3,5)))"));check('QA-no-navigation-mutations',{'attempts':0,'submissions':2},counts)
scores=json.loads(sql("SELECT json_agg(json_build_object('id',id,'score',score) ORDER BY id) FROM submission WHERE id IN(1,2)"));check('Original-NULL-eight-preserved',[{'id':1,'score':None},{'id':2,'score':8.0}],scores)
b=json.loads((R3/'before.json').read_text(encoding='utf-8'));source={str(x.relative_to(ROOT)).replace('\\','/'):hashlib.sha256(x.read_bytes()).hexdigest() for base in ['backend/src/main','backend/src/test','frontend/src','frontend/test'] for x in (ROOT/base).rglob('*') if x.is_file()};check('No-application-source-change',b['sourceHashes'],source)
dist={str(x.relative_to(ROOT/'frontend/dist')).replace('\\','/'):hashlib.sha256(x.read_bytes()).hexdigest() for x in (ROOT/'frontend/dist').rglob('*') if x.is_file()};expected_dist=json.loads((ROOT/'evidence/stabilization/STAB-09/STAB-09.02/run-02/before.json').read_text(encoding='utf-8'))['distHashes'];check('Same-production-build',expected_dist,dist)
test=subprocess.run([str(NODE),'--test','test/streamData.test.js'],cwd=ROOT/'frontend',capture_output=True);(R3/'stream-tests.txt').write_bytes(test.stdout+test.stderr);check('Twelve-stream-unit-tests',True,test.returncode==0 and b'pass 12' in test.stdout and b'fail 0' in test.stdout and b'skipped 0' in test.stdout)
browser=json.loads((R3/'browser-results.json').read_text(encoding='utf-8'))['checks'];proxy=json.loads((R3/'proxy-results.json').read_text(encoding='utf-8'))
for role,tag,prefix in [('S1','s09-03-S1-observed-release','S1-observed-release-'),('TA','s09-03-TA-observed-release','TA-observed-release-'),('Account','s09-03-account-observed-held','Account-observed-release-')]:
 released=next(x for x in proxy if x['tag']==tag and x['event']=='released');finished=[x for x in proxy if x['tag']==tag and x['requestId']==released['requestId'] and x['event'] in ['completed','discarded']];assert finished
 assertions=[x for x in browser if x['id'].startswith(prefix)];check(role+'-UI-asserted-after-transport-release',True,len(assertions)>=2 and all(datetime.fromisoformat(x['time'].replace('Z','+00:00'))>=datetime.fromisoformat(released['at'].replace('Z','+00:00')) for x in assertions))
save(R3/'source-after.json',{'time':now(),'sourceHashes':source,'distHashes':dist,'counts':counts,'scores':scores,'allCurrentUploadHashes':current,'originalFivePreserved':True,'userClass4PreservedAndNotTargeted':True,'controlledNewFixtureClass':5,'runtime':R})
for name in ['fixture03.py','control03.py','verify03.py']:shutil.copyfile(WORK/name,R3/name)
print(json.dumps({'readbackChecks':len(checks),'failed':sum(x['result']!='Đạt' for x in checks),'streamTests':12,'sourceChanged':False,'attempts':0,'submissions':2,'userDataPreserved':True}))
