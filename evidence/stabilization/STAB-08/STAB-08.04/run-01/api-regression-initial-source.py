from harness import *
R4=ROOT/'evidence/stabilization/STAB-08/STAB-08.04/run-01'
c=Client('api-regression-requests.json',run=R4);checks=[]
def check(name,expected,actual):
 result='Đạt' if actual==expected else 'Không đạt';checks.append({'name':name,'expected':expected,'actual':actual,'result':result,'time':now()});save(R4/'api-regression-results.json',{'checks':checks});assert result=='Đạt',('Application acceptance failure',name)
for who in ['ta','tb','s1','late','s0']:c.login(who)
A=c.p['classes']['a']['id'];B=c.p['classes']['b']['id'];O=c.p['classes']['other']['id']
qkeys={'ta':['live','draft','closed','b'],'tb':['other'],'s1':['live','closed','b'],'late':['live','b'],'s0':[]}
akeys={'ta':['todo','submitted','processing','graded','missing','draft','b'],'tb':['other'],'s1':['todo','submitted','processing','graded','missing','b'],'late':['todo','submitted','processing','graded','missing','b'],'s0':[]}
snapshots={}
for who in ['ta','tb','s1','late','s0']:
 classes,_=c.req('GET','/classes',account=who);expectedClasses=[A,B] if who in ['ta','s1','late'] else [O] if who=='tb' else []
 check(who+' exact authorized classes',sorted(expectedClasses),sorted(x['id'] for x in classes))
 for kind,keys in [('quizzes',qkeys[who]),('assignments',akeys[who])]:
  rows=[]
  for cl in classes:
   v,_=c.req('GET',f"/classes/{cl['id']}/{kind}",account=who);rows+=v
  expected=[c.p[kind][key] for key in keys];check(who+' '+kind+' exact allowed IDs',sorted(x['id'] for x in expected),sorted(x['id'] for x in rows))
  expectedMeta=sorted([(v['id'],v['classId'],v['title'],v['deadline'],v['status']) for v in expected]);actualMeta=sorted([(v['id'],v['classId'],v['title'],v['deadline'],v['status']) for v in rows])
  check(who+' '+kind+' exact title/class/deadline/publish state',expectedMeta,actualMeta)
  if who in ['s1','late']:
   check(who+' '+kind+' no Draft/private storage/answers',True,all(v['status']=='PUBLISHED' for v in rows) and 'storedFilePath' not in json.dumps(rows) and 'isCorrect' not in json.dumps(rows) and all('questions' not in v for v in rows))
  snapshots[who+'-'+kind]=rows
save(R4/'api-list-snapshots.json',snapshots)
for key,statusExpected in [('todo','NOT_SUBMITTED'),('processing','NOT_SUBMITTED'),('submitted','SUBMITTED'),('graded','GRADED'),('missing','MISSING'),('b','NOT_SUBMITTED')]:
 item=next(v for v in snapshots['s1-assignments'] if v['id']==c.p['assignments'][key]['id']);check('Student assignment '+key+' status',statusExpected,item['studentStatus'])
grade=next(v for v in snapshots['s1-assignments'] if v['id']==c.p['assignments']['graded']['id']);check('Student grade0 preserved',0,grade['ownSubmission']['score'])
ungraded=next(v for v in snapshots['s1-assignments'] if v['id']==c.p['assignments']['submitted']['id']);check('Submitted ungraded remains null',None,ungraded['ownSubmission']['score'])
lateOld=[v for v in snapshots['late-assignments'] if v['id'] in [c.p['assignments'][k]['id'] for k in ['graded','missing']]];check('Late Student old assignments readable but not required',True,len(lateOld)==2 and all(v['studentStatus'] is None and v['ownSubmission'] is None for v in lateOld))
live=c.p['quizzes']['live'];closed=c.p['quizzes']['closed']
locked,_=c.req('GET',f"/attempts/{live['fixtureAttemptId']}/result",account='s1');check('Submitted Quiz score0 visible before Deadline',0,locked['score']);check('Student live Quiz details remain locked',False,locked['detailsUnlocked']);check('No hidden questions/answers in locked response',True,'questions' not in locked and 'isCorrect' not in json.dumps(locked))
unlocked,_=c.req('GET',f"/attempts/{closed['fixtureAttemptId']}/result",account='s1');check('Closed Quiz details unlock after Deadline+5sec',True,unlocked['detailsUnlocked'] and len(unlocked.get('questions',[]))==1)
teacher,_=c.req('GET',f"/attempts/{live['fixtureAttemptId']}/result",account='ta');check('Owner Teacher retains full result details',True,teacher['detailsUnlocked'] and len(teacher.get('questions',[]))==1)
for kind in ['quizzes','assignments']:
 target=c.p[kind]['draft']['id'];c.req('GET',f'/{kind}/{target}',account='s1',expected=404);check('Student '+kind+' Draft direct404',True,True)
 target=c.p[kind]['live' if kind=='quizzes' else 'todo']['id'];c.req('GET',f'/{kind}/{target}',account='tb',expected=403);c.req('GET',f'/{kind}/{target}',account='s0',expected=403);check('Wrong Teacher and nonmember '+kind+' direct403',True,True)
 c.req('GET',f'/{kind}/999999',account='ta',expected=404);check('Missing '+kind+' direct404',True,True)
c.req('GET',f"/quizzes/{closed['id']}",account='late',expected=403);check('Late Student closed Quiz direct403',True,True)
c.req('POST',f"/quizzes/{closed['id']}/attempts",account='late',expected=403);check('Late Student cannot bypass CL06 through start',True,True)
c.req('PUT',f"/quizzes/{live['id']}",{'title':live['title'],'deadline':live['deadline'],'timeLimit':31,'shuffleQuestions':False,'shuffleOptions':False},'ta',expected=409);check('Quiz with attempt retains configuration lock',True,True)
a=c.p['assignments']['graded'];c.req('PUT',f"/assignments/{a['id']}",{'title':a['title'],'instructions':a['instructions'],'deadline':(datetime.now(timezone.utc)+timedelta(hours=5)).isoformat()},'ta',expected=409,multipart=True);check('Grade0 locks Assignment Deadline',True,True)
v,_=c.req('POST',f"/assignments/{c.p['assignments']['missing']['id']}/submission",{'file':(WORK/'answer.pdf').read_bytes()},'s1',expected=400,multipart=True);check('Late file submission rejected by server Deadline','DEADLINE_EXCEEDED',v['errorCode'])
q=c.p['quizzes']['b'];meta,_=c.req('GET',f"/quizzes/{q['id']}",account='ta')
if datetime.fromisoformat(meta['serverTime'].replace('Z','+00:00'))>datetime.fromisoformat(meta['deadline'].replace('Z','+00:00')):
 v,_=c.req('POST',f"/quizzes/{q['id']}/attempts",account='s1',expected=400);check('Eligible Student cannot start Quiz after server Deadline','DEADLINE_EXCEEDED',v['errorCode'])
else:save(R4/'quiz-deadline-pending.json',{'reason':'Real server Deadline not yet elapsed; run after browser phase','id':q['id'],'deadline':meta['deadline']})
for who in ['ta','tb','s1','late','s0']:
 me,_=c.req('GET','/users/me',account=who);check(who+' API session kept after403/404',c.p['accounts'][who]['user']['id'],me['id'])
old=json.loads((R4/'storage-before.json').read_text(encoding='utf-8'));actual={f.name:hashlib.sha256(f.read_bytes()).hexdigest() for f in (WORK/'uploads').iterdir() if f.is_file()};check('Rejected uploads leave original file set unchanged',old,actual)
print(json.dumps({'apiChecksPassed':len(checks),'total':len(checks),'failed':sum(x['result']!='Đạt' for x in checks),'grade':0,'sourceCodeChanges':0},ensure_ascii=False))
