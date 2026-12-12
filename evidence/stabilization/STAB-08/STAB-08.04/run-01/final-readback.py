from harness import *
import re, shutil
R4=ROOT/'evidence/stabilization/STAB-08/STAB-08.04/run-01'
c=Client('final-readback-api-requests.json',run=R4);checks=[]
def check(name,expected,actual):
 result='Đạt' if expected==actual else 'Không đạt'
 checks.append({'name':name,'expected':expected,'actual':actual,'result':result,'time':now()})
 save(R4/'final-readback-results.json',{'checks':checks})
 assert result=='Đạt',name
for who in ['ta','s1','late']:c.login(who)
A=c.p['classes']['a']['id']
items,_=c.req('GET',f'/classes/{A}/assignments',account='s1')
def item(key):return next(x for x in items if x['id']==c.p['assignments'][key]['id'])
check('Final Student grade8 and UI feedback persisted',(8,'STAB08 UI regression grade eight'),(item('graded')['ownSubmission']['score'],item('graded')['ownSubmission']['feedback']))
check('Final graded status','GRADED',item('graded')['studentStatus'])
check('Ungraded Submitted retains null',('SUBMITTED',None),(item('submitted')['studentStatus'],item('submitted')['ownSubmission']['score']))
check('Actual Processing upload now Submitted null',('SUBMITTED',None),(item('processing')['studentStatus'],item('processing')['ownSubmission']['score']))
check('Missing and NotSubmitted unchanged',('MISSING','NOT_SUBMITTED'),(item('missing')['studentStatus'],item('todo')['studentStatus']))
check('Final Student no Draft, stored path or questions',True,all(x['status']=='PUBLISHED' for x in items) and 'storedFilePath' not in json.dumps(items) and 'questions' not in json.dumps(items))
for key,unlocked in [('live',False),('closed',True)]:
 v,_=c.req('GET',f"/attempts/{c.p['quizzes'][key]['fixtureAttemptId']}",account='s1')
 check('Quiz '+key+' answer-lock and score0',(unlocked,0),(v['detailsUnlocked'],v['score']))
 check('Quiz '+key+' questions privacy',unlocked,bool(v.get('questions')))
late,_=c.req('GET',f'/classes/{A}/assignments',account='late')
old=[x for x in late if x['id'] in [c.p['assignments'][k]['id'] for k in ['graded','missing']]]
check('Late Student old assignments remain readable not required',True,len(old)==2 and all(x['studentStatus'] is None and x['ownSubmission'] is None for x in old))
counts={key:int(sql('SELECT count(*) FROM '+table)) for key,table in [('users','users'),('classes','classes'),('members','class_member'),('quizzes','quiz'),('questions','question'),('attempts','quiz_attempt'),('assignments','assignment'),('submissions','submission')]}
check('Final fixture exact counts; no implicit Quiz attempt',{'users':8,'classes':10,'members':4,'quizzes':5,'questions':5,'attempts':2,'assignments':8,'submissions':3},counts)
save(R4/'database-counts-after.json',counts)
check('Fixture Processing transaction released',0,int(sql("SELECT count(*) FROM pg_stat_activity WHERE application_name='stab08_recheck_processing04'")))
oldfiles=json.loads((R4/'storage-before.json').read_text(encoding='utf-8'))
files={f.name:hashlib.sha256(f.read_bytes()).hexdigest() for f in (WORK/'uploads').iterdir() if f.is_file()}
check('Two original upload files retained unchanged',oldfiles,{name:files.get(name) for name in oldfiles})
newfiles={name:sha for name,sha in files.items() if name not in oldfiles}
check('Exactly one new actual-upload PDF with expected bytes',[hashlib.sha256((WORK/'answer.pdf').read_bytes()).hexdigest()],list(newfiles.values()))
refs=sql('SELECT stored_file_path FROM submission ORDER BY id').splitlines()
check('All current submission files exist',True,len(refs)==3 and all((WORK/'uploads'/name).is_file() for name in refs))
save(R4/'storage-after.json',{'files':files,'newFiles':newfiles,'referencedFiles':refs})
before=json.loads((R4/'before.json').read_text(encoding='utf-8'))['sourceHashes']
after={name:hashlib.sha256((ROOT/name).read_bytes()).hexdigest() for name in before}
changed=[name for name in before if before[name]!=after[name]]
check('Only approved CSS source changed',['frontend/src/styles/globalResources.css'],changed)
css=(ROOT/'frontend/src/styles/globalResources.css').read_text(encoding='utf-8')
original=(R4/'globalResources.css.before-fix').read_text(encoding='utf-8')
check('CSS diff equals approved one line',original,css.replace('.global-message li { overflow-wrap: anywhere; }\n','',1))
be=ROOT/'backend/src/main';copy=OLD/'backend-checkout/src/main'
check('Backend runtime source and POM match current repo',True,all((copy/f.relative_to(be)).read_bytes()==f.read_bytes() for f in be.rglob('*') if f.is_file()) and (ROOT/'backend/pom.xml').read_bytes()==(OLD/'backend-checkout/pom.xml').read_bytes())
save(R4/'source-after.json',{'time':now(),'sourceFilesChecked':len(before),'unchanged':len(before)-len(changed),'changed':changed,'hashes':after,'backendJarSha256':hashlib.sha256(JAR.read_bytes()).hexdigest()})
tests=(R4/'frontend-tests-after-css.txt').read_text(encoding='utf-8-sig')
check('Final full frontend 76 pass zero fail skip cancel',True,all(re.search(r'\b'+key+r'\s+'+str(value)+r'\b',tests) for key,value in [('tests',76),('pass',76),('fail',0),('skipped',0),('cancelled',0)]))
check('Final production build completed',True,'built in' in (R4/'build-after-css.txt').read_text(encoding='utf-8-sig'))
control('handoff-normal',release=True)
shutil.copyfile(WORK/'proxy.jsonl',R4/'proxy-events-final.jsonl')
shutil.copyfile(Path(__file__),R4/'final-readback.py')
print(json.dumps({'finalReadbackChecks':len(checks),'failed':sum(x['result']!='Đạt' for x in checks),'sourceFiles':len(before),'sourceChanged':changed,'counts':counts},ensure_ascii=False))
