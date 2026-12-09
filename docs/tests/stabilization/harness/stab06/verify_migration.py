"""GATE-STAB-06-03: explicit clean/legacy/guard DBs prepared by the operator.
All three must be disposable and named learnclass_stab06_{clean,legacy,guard}_*.
Run once; it intentionally checks duplicate application is rejected atomically.
"""
from db_tools import *
from datetime import datetime,timezone
import argparse,hashlib,sys
p=argparse.ArgumentParser();p.add_argument('--clean',required=True);p.add_argument('--legacy',required=True);p.add_argument('--guard',required=True);p.add_argument('--evidence',type=Path,required=True);p.add_argument('--storage',type=Path,required=True);a=p.parse_args()
for name in [a.clean,a.legacy,a.guard]:guarded(name)
D=a.evidence;D.mkdir(parents=True,exist_ok=True);checks=[]
def save(n,obj):(D/n).write_text(json.dumps(obj,ensure_ascii=False,indent=2),encoding='utf-8')
def check(code,expected,actual):
 result={'id':code,'expected':expected,'actual':actual,'result':'Đạt' if actual==expected else 'Không đạt'};checks.append(result);save('migration-results.json',{'time':datetime.now(timezone.utc).isoformat(),'checks':checks});assert actual==expected,result
def rawhash(db):return {t:sql(db,f"SELECT md5(COALESCE(string_agg((to_jsonb(x)-'published_at'-'grade_revision')::text,'' ORDER BY id),'')) FROM {t} x") for t in TABLES}
def shape(db):
 q="""SELECT jsonb_build_object('columns',(SELECT jsonb_agg(row_to_json(c) ORDER BY table_name,column_name) FROM
 (SELECT table_name,column_name,data_type,is_nullable,column_default,numeric_precision,numeric_scale,character_maximum_length,is_identity,identity_generation FROM information_schema.columns WHERE table_schema='public') c),
 'constraints',(SELECT jsonb_agg(jsonb_build_array(conrelid::regclass::text,conname,pg_get_constraintdef(oid)) ORDER BY conrelid::regclass::text,conname) FROM pg_constraint WHERE connamespace='public'::regnamespace),
 'indexes',(SELECT jsonb_agg(jsonb_build_array(tablename,indexname,indexdef) ORDER BY tablename,indexname) FROM pg_indexes WHERE schemaname='public'),
 'triggers',(SELECT jsonb_agg(pg_get_triggerdef(oid) ORDER BY tgname) FROM pg_trigger WHERE NOT tgisinternal),
 'functions',(SELECT jsonb_agg(jsonb_build_array(proname,prosrc) ORDER BY proname) FROM pg_proc WHERE pronamespace='public'::regnamespace));"""
 result=json.loads(sql(db,q))
 # Approved fix: normalize Windows/Unix line endings in function source only.
 # Names, logic, columns, types, defaults, constraints, indexes and triggers
 # remain exact comparisons; preserve the unnormalized catalog snapshot.
 save(db+'-catalog-raw.json',result)
 for function in result.get('functions') or []:
  function[1]=function[1].replace('\r\n','\n')
 return result
def apply_log(db,file,label):
 r=apply(db,file);(D/(label+'.txt')).write_bytes(r.stdout+r.stderr);return r
canonical=ROOT/'backend/src/main/resources/schema.sql';migration=ROOT/'backend/src/main/resources/db/migration/V001__stabilization_publish_notifications.sql'
before=snapshot(a.legacy);before_hash=rawhash(a.legacy)
files={f.name:hashlib.sha256(f.read_bytes()).hexdigest() for f in a.storage.iterdir() if f.is_file()}
save('legacy-before-fullrow-hashes.json',before_hash)
check('UTF8', ['UTF8']*3,[sql(db,'SHOW server_encoding') for db in [a.clean,a.legacy,a.guard]])
check('CLEAN-APPLY',0,apply_log(a.clean,canonical,'clean-apply').returncode)
check('LEGACY-APPLY',0,apply_log(a.legacy,migration,'legacy-apply').returncode)
for code,db in [('CLEAN',a.clean),('LEGACY',a.legacy)]:
 check(code+'-TABLES','14',sql(db,"SELECT count(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE'"))
 check(code+'-INACTIVE','1|t|0|0',sql(db,'SELECT count(*),bool_and(activated_at IS NULL),(SELECT count(*) FROM notification_event),(SELECT count(*) FROM notification) FROM notification_state'))
 check(code+'-NULL-PUBLISH','0',sql(db,'SELECT (SELECT count(*) FROM quiz WHERE published_at IS NOT NULL)+(SELECT count(*) FROM assignment WHERE published_at IS NOT NULL)'))
 check(code+'-PUBLISH-NO-DEFAULT','2',sql(db,"SELECT count(*) FROM information_schema.columns WHERE table_schema='public' AND table_name IN ('quiz','assignment') AND column_name='published_at' AND is_nullable='YES' AND column_default IS NULL"))
check('LEGACY-ROW-VALUES',before,snapshot(a.legacy));check('LEGACY-ALL-COLUMNS',before_hash,rawhash(a.legacy))
after_files={f.name:hashlib.sha256(f.read_bytes()).hexdigest() for f in a.storage.iterdir() if f.is_file()}
check('LEGACY-FILES',files,after_files);save('files-after.json',after_files);save('legacy-after.json',snapshot(a.legacy))
check('LEGACY-REVISIONS','2|0|0',sql(a.legacy,'SELECT count(*),min(grade_revision),max(grade_revision) FROM submission'))
check('SCHEMA-EQUIVALENCE',shape(a.clean),shape(a.legacy));save('schema-after.json',shape(a.legacy))
saved_shape=shape(a.legacy);r=apply_log(a.legacy,migration,'replay-rejection')
check('REPLAY-REJECT',True,r.returncode!=0 and b'requires original 11-table baseline' in r.stderr)
check('REPLAY-ATOMIC',saved_shape,shape(a.legacy))
sql(a.guard,'ALTER TABLE submission ALTER COLUMN score TYPE TEXT;');guard_before=shape(a.guard)
r=apply_log(a.guard,migration,'wrong-type-rejection')
check('WRONG-TYPE-REJECT',True,r.returncode!=0 and b'unexpected submission.score baseline type' in r.stderr)
check('WRONG-TYPE-ATOMIC',guard_before,shape(a.guard))
sql(a.guard,'ALTER TABLE submission ALTER COLUMN score TYPE NUMERIC(4,2) USING score::numeric; CREATE INDEX idx_notification_recipient_id ON users(token_version);');guard_before=shape(a.guard)
r=apply_log(a.guard,migration,'late-error-rollback')
check('LATE-DDL-FAILURE-REJECT',True,r.returncode!=0 and b'idx_notification_recipient_id' in r.stderr)
check('LATE-DDL-ALL-ROLLED-BACK',guard_before,shape(a.guard))
save('migration-source.json',{'canonicalSha256':hashlib.sha256(canonical.read_bytes()).hexdigest(),'migrationSha256':hashlib.sha256(migration.read_bytes()).hexdigest(),'databases':[a.clean,a.legacy,a.guard],'newProductAcPassed':0})
print(json.dumps({'checksPassed':len(checks),'checksTotal':len(checks),'status':'Đạt mức migration dữ liệu; còn ORM/API/báo cáo trước khi chốt GATE'},ensure_ascii=False))
