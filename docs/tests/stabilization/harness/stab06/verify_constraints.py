"""STAB06.04 DB-only contract harness. Not a producer/API/UI acceptance test.
Run cases once on a prepared, disposable isolated DB, restart owned services,
then run --phase persistence. JSON and raw SQL/result records are retained.
"""
from db_tools import *
from datetime import datetime,timezone
from concurrent.futures import ThreadPoolExecutor
import argparse,uuid,sys
p=argparse.ArgumentParser();p.add_argument('--db',required=True);p.add_argument('--container',required=True);p.add_argument('--phase',choices=['cases','persistence'],required=True);p.add_argument('--evidence',type=Path,required=True);a=p.parse_args()
guarded(a.db)
if not a.db.startswith('learnclass_stab06_harness_') or not re.fullmatch(r'learnclass-stab06-harness-[a-z0-9-]+',a.container):raise ValueError('Dedicated STAB06 harness DB/container required')
D=a.evidence;D.mkdir(parents=True,exist_ok=True)
resultFile=D/('harness-results.json' if a.phase=='cases' else 'persistence-results.json');checks=[];operations=[]
def save(path,obj):path.write_text(json.dumps(obj,ensure_ascii=False,indent=2),encoding='utf-8')
def execute(query):return command(['docker','exec','-i',a.container,'psql','-X','-q','-A','-t','-U','learnclass','-d',a.db,'-v','ON_ERROR_STOP=1','-v','VERBOSITY=verbose'],query.encode())
def run(query):
 r=execute(query);operations.append({'sql':query,'exit':r.returncode,'stdout':r.stdout.decode('utf-8','replace'),'stderr':r.stderr.decode('utf-8','replace')});save(D/('sql-operations-'+a.phase+'.json'),operations)
 if r.returncode:raise RuntimeError(r.stderr.decode('utf-8','replace'))
 return r.stdout.decode('utf-8').strip()
def check(code,expected,actual):
 c={'id':code,'expected':expected,'actual':actual,'result':'Đạt' if actual==expected else 'Không đạt'};checks.append(c);save(resultFile,{'time':datetime.now(timezone.utc).isoformat(),'phase':a.phase,'scope':'DB transactions/constraints only, not application producers/API','checks':checks});assert expected==actual,c
def reject(code,query,state):
 r=execute(query);operations.append({'case':code,'sql':query,'exit':r.returncode,'stdout':r.stdout.decode('utf-8','replace'),'stderr':r.stderr.decode('utf-8','replace'),'expectedSqlState':state});save(D/('sql-operations-'+a.phase+'.json'),operations)
 check(code,True,r.returncode!=0 and state in r.stderr.decode('utf-8','replace'))
def snapshot():return json.loads(run("SELECT jsonb_build_object('state',(SELECT jsonb_agg(to_jsonb(s) ORDER BY id) FROM notification_state s),'events',(SELECT jsonb_agg(to_jsonb(e) ORDER BY id) FROM notification_event e),'recipients',(SELECT jsonb_agg(to_jsonb(n) ORDER BY id) FROM notification n));"))
if a.phase=='persistence':
 before=json.loads((D/'persistence-before.json').read_text(encoding='utf-8'));after=snapshot()
 check('RESTART-STATE-EVENT-READAT',before,after);save(D/'persistence-after.json',after)
 check('RESTART-WRITEONCE-STILL-ENFORCED',True,run('SELECT activated_at IS NOT NULL FROM notification_state WHERE id=1')=='t')
 reject('RESTART-CUTOFF-RESET-REJECT','UPDATE notification_state SET activated_at=NULL WHERE id=1;','23514')
 check('RESTART-ROW-COUNTS','9|11|1',run('SELECT (SELECT count(*) FROM notification_event),(SELECT count(*) FROM notification),(SELECT count(*) FROM notification WHERE read_at IS NOT NULL);'))
 print(json.dumps({'phase':a.phase,'passed':len(checks),'total':len(checks)},ensure_ascii=False));sys.exit(0)

check('INITIAL-INACTIVE-EMPTY','1|t|0|0',run('SELECT count(*),bool_and(activated_at IS NULL),(SELECT count(*) FROM notification_event),(SELECT count(*) FROM notification) FROM notification_state'))
run('BEGIN; UPDATE notification_state SET activated_at=clock_timestamp() WHERE id=1 AND activated_at IS NULL; ROLLBACK;')
check('ACTIVATION-ROLLBACK','t',run('SELECT activated_at IS NULL FROM notification_state WHERE id=1'))
cutoff=run('UPDATE notification_state SET activated_at=clock_timestamp() WHERE id=1 AND activated_at IS NULL; SELECT activated_at::text FROM notification_state WHERE id=1')
check('ACTIVATED-ONCE',True,bool(cutoff))
run('UPDATE notification_state SET activated_at=activated_at WHERE id=1;')
check('SAME-CUTOFF-UPDATE-OK',cutoff,run('SELECT activated_at::text FROM notification_state WHERE id=1'))
for code,query in [('CUTOFF-RESET','UPDATE notification_state SET activated_at=NULL WHERE id=1;'),('CUTOFF-CHANGE',"UPDATE notification_state SET activated_at=activated_at+interval '1 second' WHERE id=1;"),('STATE-DELETE','DELETE FROM notification_state;'),('STATE-TRUNCATE','TRUNCATE notification_state;'),('STATE-ID','INSERT INTO notification_state(id) VALUES(2);')]:reject(code,query,'23514')
ids={key:str(uuid.uuid4()) for key in ['grade0','grade8','grade0again','s2grade0','doc1','doc2','legacyUpdate','rollbackPublish','rollbackGrade','lifecycle','raceA','raceB']}
timestamp="(SELECT activated_at+interval '1 second' FROM notification_state WHERE id=1)"
def event(uid,source,sid,family,version,kind,target,tid,before='NULL',after='NULL',classid='1'):
 return f"INSERT INTO notification_event(id,source_type,source_id,event_family,source_version,type,class_id,actor_id,target_type,target_id,title,occurred_at,score_before,score_after) VALUES('{uid}','{source}',{sid},'{family}',{version},'{kind}',{classid},1,'{target}',{tid},'Harness event',{timestamp},{before},{after});"
def notify(uid,recipient):return f"INSERT INTO notification(event_id,recipient_id) VALUES('{uid}',{recipient});"
def grade(uid,new,before,revision,kind,sub=1,student=2,assignment=1):
 return f"BEGIN; UPDATE submission SET score={new},grade_revision=grade_revision+1 WHERE id={sub} AND score IS DISTINCT FROM {new}; "+event(uid,'SUBMISSION',sub,'GRADE_CHANGED',revision,kind,'ASSIGNMENT',assignment,before,str(new))+notify(uid,student)+' COMMIT;'
for code,key,new,previous,rev,kind in [('FIRST-NULL-TO-ZERO','grade0',0,'NULL',1,'ASSIGNMENT_GRADED'),('UPDATE-ZERO-TO-EIGHT','grade8',8,'0',2,'ASSIGNMENT_GRADE_UPDATED'),('UPDATE-EIGHT-TO-ZERO','grade0again',0,'8',3,'ASSIGNMENT_GRADE_UPDATED')]:
 run(grade(ids[key],new,previous,rev,kind));check(code,f'{new:.2f}|{rev}',run('SELECT score,grade_revision FROM submission WHERE id=1'))
check('GRADE-CYCLE-THREE-EVENTS','1:0.00,2:8.00,3:0.00',run("SELECT string_agg(source_version::text||':'||score_after::text,',' ORDER BY source_version) FROM notification_event WHERE source_type='SUBMISSION' AND source_id=1"))
run(grade(ids['s2grade0'],0,'NULL',1,'ASSIGNMENT_GRADED',sub=2,student=3))
check('INDEPENDENT-SAME-SCORE-SAME-TIME','2|1|1',run(f"SELECT count(*),count(DISTINCT occurred_at),count(DISTINCT score_after) FROM notification_event WHERE id IN ('{ids['grade0']}','{ids['s2grade0']}')"))
for key,sid in [('doc1',1),('doc2',2)]:run('BEGIN; '+event(ids[key],'DOCUMENT',sid,'CREATED',1,'DOCUMENT_UPLOADED','DOCUMENT',sid)+notify(ids[key],2)+notify(ids[key],3)+' COMMIT;')
check('SAME-FILENAME-TWO-EVENTS','2|4',run("SELECT (SELECT count(*) FROM notification_event WHERE source_type='DOCUMENT'),(SELECT count(*) FROM notification n JOIN notification_event e ON n.event_id=e.id WHERE e.source_type='DOCUMENT')"))
reject('DUPLICATE-EVENT-PK',event(ids['grade0'],'SUBMISSION',1,'GRADE_CHANGED',1,'ASSIGNMENT_GRADED','ASSIGNMENT',1,'NULL','0'),'23505')
reject('DUPLICATE-BUSINESS-IDENTITY',event(str(uuid.uuid4()),'SUBMISSION',1,'GRADE_CHANGED',1,'ASSIGNMENT_GRADED','ASSIGNMENT',1,'NULL','0'),'23505')
reject('DUPLICATE-EVENT-RECIPIENT',notify(ids['grade0'],2),'23505')
before=snapshot()
run("BEGIN; UPDATE submission SET score=0,grade_revision=grade_revision+1 WHERE id=1 AND score IS DISTINCT FROM 0; UPDATE submission SET feedback='feedback-only' WHERE id=1; COMMIT;")
check('SAME-SCORE-FEEDBACK-NO-EVENT',before,snapshot());check('SAME-SCORE-NO-REVISION','3',run('SELECT grade_revision FROM submission WHERE id=1'))
rollback='BEGIN; UPDATE quiz SET status=\'PUBLISHED\',published_at=clock_timestamp() WHERE id=1; '+event(ids['rollbackPublish'],'QUIZ',1,'PUBLISHED',1,'QUIZ_PUBLISHED','QUIZ',1)+notify(ids['rollbackPublish'],2)+' ROLLBACK;'
run(rollback);check('PUBLISH-ROLLBACK','DRAFT|t|0',run(f"SELECT status,published_at IS NULL,(SELECT count(*) FROM notification_event WHERE id='{ids['rollbackPublish']}') FROM quiz WHERE id=1"));check('PUBLISH-ROLLBACK-NO-NOTI','0',run(f"SELECT count(*) FROM notification WHERE event_id='{ids['rollbackPublish']}'"))
run(grade(ids['rollbackGrade'],8,'0',4,'ASSIGNMENT_GRADE_UPDATED').replace('COMMIT;','ROLLBACK;'))
check('GRADE-ROLLBACK','0.00|3|0',run(f"SELECT score,grade_revision,(SELECT count(*) FROM notification_event WHERE id='{ids['rollbackGrade']}') FROM submission WHERE id=1"));check('GRADE-ROLLBACK-NO-NOTI','0',run(f"SELECT count(*) FROM notification WHERE event_id='{ids['rollbackGrade']}'"))
run("INSERT INTO assignment(class_id,title,status,deadline,created_at) VALUES(1,'Legacy graded','PUBLISHED',now()-interval '1 hour',now()-interval '1 day'); INSERT INTO submission(assignment_id,student_id,original_file_name,stored_file_path,file_size,submitted_at,score,graded_at) VALUES(2,2,'legacy.txt','legacy-source',1,now()-interval '2 hours',0,now()-interval '30 minutes');")
run(grade(ids['legacyUpdate'],8,'0',1,'ASSIGNMENT_GRADE_UPDATED',sub=3,student=2,assignment=2));check('LEGACY-GRADED-REVISION-ONE','8.00|1',run('SELECT score,grade_revision FROM submission WHERE id=3'))
for code,query,state in [
 ('SAME-GRADE-EVENT-REJECT',event(str(uuid.uuid4()),'SUBMISSION',1,'GRADE_CHANGED',99,'ASSIGNMENT_GRADE_UPDATED','ASSIGNMENT',1,'0','0'),'23514'),
 ('FIRST-GRADE-BEFORE-NONNULL',event(str(uuid.uuid4()),'SUBMISSION',1,'GRADE_CHANGED',99,'ASSIGNMENT_GRADED','ASSIGNMENT',1,'0','8'),'23514'),
 ('GRADE-OUT-OF-RANGE',event(str(uuid.uuid4()),'SUBMISSION',1,'GRADE_CHANGED',99,'ASSIGNMENT_GRADED','ASSIGNMENT',1,'NULL','11'),'23514'),
 ('UNKNOWN-TYPE',event(str(uuid.uuid4()),'DOCUMENT',999,'CREATED',1,'UNKNOWN','DOCUMENT',999),'23514'),
 ('TARGET-TYPE-MISMATCH',event(str(uuid.uuid4()),'DOCUMENT',999,'CREATED',1,'DOCUMENT_UPLOADED','QUIZ',999),'23514'),
 ('TARGET-ID-MISMATCH',event(str(uuid.uuid4()),'DOCUMENT',999,'CREATED',1,'DOCUMENT_UPLOADED','DOCUMENT',998),'23514'),
 ('EVENT-ZERO-REVISION',event(str(uuid.uuid4()),'SUBMISSION',1,'GRADE_CHANGED',0,'ASSIGNMENT_GRADED','ASSIGNMENT',1,'NULL','0'),'23514'),
 ('SUBMISSION-NEGATIVE-REVISION','UPDATE submission SET grade_revision=-1 WHERE id=1;','23514'),
 ('DRAFT-PUBLISH-TIME-REJECT','UPDATE quiz SET published_at=clock_timestamp() WHERE id=1;','23514'),
 ('UNKNOWN-RECIPIENT-FK',notify(ids['grade0'],99999),'23503')]:reject(code,query,state)
# Class/resource deletion retains history but does not assert target authorization.
run('BEGIN; '+event(ids['lifecycle'],'DOCUMENT',999,'CREATED',1,'DOCUMENT_UPLOADED','DOCUMENT',999,classid='2')+notify(ids['lifecycle'],2)+' DELETE FROM classes WHERE id=2; DELETE FROM document WHERE id=2; COMMIT;')
check('CLASS-DELETE-RETAINS-HISTORY','t|1',run(f"SELECT class_id IS NULL,(SELECT count(*) FROM notification WHERE event_id='{ids['lifecycle']}') FROM notification_event WHERE id='{ids['lifecycle']}'"))
check('RESOURCE-DELETE-RETAINS-HISTORY','1|2',run(f"SELECT (SELECT count(*) FROM notification_event WHERE id='{ids['doc2']}'),(SELECT count(*) FROM notification WHERE event_id='{ids['doc2']}')"))
run("INSERT INTO document(class_id,title,original_file_name,stored_file_path,file_size) VALUES(1,'Race source','same-name.txt','h-doc-race',1);")
queries=['BEGIN; '+event(ids[k],'DOCUMENT',3,'CREATED',1,'DOCUMENT_UPLOADED','DOCUMENT',3)+notify(ids[k],2)+' COMMIT;' for k in ['raceA','raceB']]
with ThreadPoolExecutor(max_workers=2) as pool:rs=list(pool.map(execute,queries))
save(D/'concurrent-replay.json',[{'sql':q,'exit':r.returncode,'stdout':r.stdout.decode('utf-8','replace'),'stderr':r.stderr.decode('utf-8','replace')} for q,r in zip(queries,rs)])
check('CONCURRENT-IDENTITY-ONE-COMMIT',1,sum(r.returncode==0 for r in rs));check('CONCURRENT-IDENTITY-UNIQUE-REJECT',1,sum(r.returncode!=0 and b'23505' in r.stderr for r in rs))
check('CONCURRENT-ONE-EVENT-RECIPIENT','1|1',run("SELECT count(*),(SELECT count(*) FROM notification n JOIN notification_event e ON e.id=n.event_id WHERE e.source_type='DOCUMENT' AND e.source_id=3) FROM notification_event WHERE source_type='DOCUMENT' AND source_id=3"))
readat=run(f"UPDATE notification SET read_at=COALESCE(read_at,clock_timestamp()) WHERE event_id='{ids['grade0']}' AND recipient_id=2; SELECT read_at::text FROM notification WHERE event_id='{ids['grade0']}' AND recipient_id=2;")
run(f"UPDATE notification SET read_at=COALESCE(read_at,clock_timestamp()) WHERE event_id='{ids['grade0']}' AND recipient_id=2;")
check('READ-IDEMPOTENT-FIRST-TIMESTAMP',readat,run(f"SELECT read_at::text FROM notification WHERE event_id='{ids['grade0']}' AND recipient_id=2"))
check('READ-ONLY-ONE-ITEM','1',run('SELECT count(*) FROM notification WHERE read_at IS NOT NULL'))
check('READ-ACCOUNT-SCOPE-PATTERN','0',run(f"WITH updated AS (UPDATE notification SET read_at=clock_timestamp() WHERE event_id='{ids['grade0']}' AND recipient_id=3 RETURNING id) SELECT count(*) FROM updated"))
check('SECOND-ACCOUNT-UNREAD','3',run('SELECT count(*) FROM notification WHERE recipient_id=3 AND read_at IS NULL'))
check('FINAL-COUNTS','9|11|1',run('SELECT (SELECT count(*) FROM notification_event),(SELECT count(*) FROM notification),(SELECT count(*) FROM notification WHERE read_at IS NOT NULL)'))
before=snapshot();r=apply(a.db,ROOT/'backend/src/main/resources/schema.sql',a.container);save(D/'canonical-reapply.json',{'exit':r.returncode,'stdout':r.stdout.decode('utf-8','replace'),'stderr':r.stderr.decode('utf-8','replace')});check('CANONICAL-REAPPLY-OK',0,r.returncode);check('CANONICAL-REAPPLY-NO-CUTOFF-READ-RESET',before,snapshot())
save(D/'persistence-before.json',snapshot());save(D/'harness-fixtures.json',{'cutoff':cutoff,'eventIds':ids,'readAt':readat,'database':a.db,'container':a.container,'cases':len(checks),'boundary':'SQL fixture only; recipient/target API authorization and producer eligibility/concurrency remain10/12'})
print(json.dumps({'phase':a.phase,'passed':len(checks),'total':len(checks),'events':9,'notifications':11,'read':1,'next':'owned app+DB restart then persistence phase'},ensure_ascii=False))
