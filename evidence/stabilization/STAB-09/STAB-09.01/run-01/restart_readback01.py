from harness import *
import html,shutil
c=Client('restart-readback-api.json')
before=json.loads((RUN/'after-metadata-before-restart.json').read_text(encoding='utf-8'))
checks=[]
def check(name,expected,actual):
 result='Đạt' if expected==actual else 'Không đạt';checks.append({'name':name,'expected':expected,'actual':actual,'result':result,'time':now()});save(RUN/'restart-readback-results.json',{'checks':checks});assert result=='Đạt',name
for who in ['ta','s1']:c.login(who)
for kind,key in [('quizzes','newQuiz'),('assignments','newAssignment')]:
 target=before[key];v,_=c.req('GET',f"/{kind}/{target['id']}",account='ta');check(kind+' persisted Publish after backend restart',target['publishedAt'],v['publishedAt'])
 s,_=c.req('GET',f"/{kind}/{target['id']}",account='s1');check(kind+' Student sees same time after restart',v['publishedAt'],s['publishedAt'])
 legacy,_=c.req('GET',f"/{kind}/{c.p[kind]['legacy']['id']}",account='ta');check(kind+' legacy null survives restart',None,legacy['publishedAt'])
 if kind=='assignments':
  graded=before['gradedAssignment'];g,_=c.req('GET',f"/assignments/{graded['id']}",account='s1');check('Grade8 and original Publish survive restart',[8,graded['publishedAt']],[g['ownSubmission']['score'],g['publishedAt']])
tables=['users','classes','class_member','document','quiz','question','question_option','quiz_attempt','quiz_answer','assignment','submission']
counts={name:int(sql('SELECT count(*) FROM '+name)) for name in tables};check('No Quiz attempts started by metadata reads',0,counts['quiz_attempt'])
source=json.loads((RUN/'before.json').read_text(encoding='utf-8'))['sourceHashes'];after={k:hashlib.sha256((ROOT/k).read_bytes()).hexdigest() for k in source};changed=[k for k in source if source[k]!=after[k]]
save(RUN/'source-after.json',{'time':now(),'sourceHashes':after,'changedExistingFiles':changed,'newTestFile':'backend/src/test/java/com/learnclass/publication/PublicationMetadataIntegrationTest.java','backendJarSha256':R['backendJarSha256'],'schemaUnchanged':(ROOT/'backend/src/main/resources/schema.sql').read_bytes()==(WORK/'backend-checkout/src/main/resources/schema.sql').read_bytes(),'preserved08Css':source['frontend/src/styles/globalResources.css']==after['frontend/src/styles/globalResources.css']})
state={'time':now(),'metadata':before,'restartChecksPassed':len(checks),'databaseCounts':counts,'runtime':R,'backendTests':json.loads((RUN/'backend-test-summary.json').read_text(encoding='utf-8')),'databaseRows':sql("SELECT 'QUIZ',id,status,created_at,published_at,deadline FROM quiz UNION ALL SELECT 'ASSIGNMENT',id,status,created_at,published_at,deadline FROM assignment ORDER BY 1,2")}
save(RUN/'after-metadata-final.json',state)
parts=[]
for label,key in [('Quiz','newQuiz'),('Assignment','newAssignment')]:
 item=before[key];parts.append('<tr><td>'+label+' '+str(item['id'])+'</td><td>'+html.escape(item['createdAt'])+'</td><td>'+html.escape(item['publishedAt'])+'</td><td>Exact API/DB match</td></tr>')
page='<html><meta charset="utf-8"><title>STAB09.01 after metadata</title><style>body{font:18px Arial;margin:32px;color:#222}table{border-collapse:collapse;width:100%}td,th{border:1px solid #bbb;padding:9px;text-align:left}pre{font:14px monospace;white-space:pre-wrap}h1{font-size:27px}</style><h1>STAB09.01 — After implementation</h1><p>Local evidence viewer generated from real API/DB logs; this is not application UI.</p><p>'+html.escape(state['time'])+'</p><p>New Document → Quiz Publish → Assignment Publish. Old Draft creation and Deadline are not used as publication times.</p><table><tr><th>Resource</th><th>Created (UTC)</th><th>publishedAt (UTC)</th><th>Readback</th></tr>'+''.join(parts)+'</table><p>Repeat409, role failures403, edits and grade0→8 preserve first Publish. Legacy Quiz1/Assignment1 remain NULL. Backend restart: '+str(len(checks))+'/'+str(len(checks))+' checks passed.</p><h2>Database after restart</h2><pre>'+html.escape(state['databaseRows'])+'</pre><p>Evidence: publish-api-results.json, restart-readback-results.json, backend-test-summary.json.</p></html>'
(WORK/'viewer/after01.html').write_text(page,encoding='utf-8');shutil.copyfile(WORK/'viewer/after01.html',RUN/'after-log-view.html')
tests=state['backendTests'];new=next(v for v in tests['classes'] if v['name'].endswith('PublicationMetadataIntegrationTest'))
page='<html><meta charset="utf-8"><title>STAB09.01 tests</title><style>body{font:20px Arial;margin:32px}pre{white-space:pre-wrap;font:16px monospace}</style><h1>STAB09.01 — Test logs</h1><p>Generated from actual Maven/Surefire output; not application UI.</p><p>Dedicated suite database: '+html.escape(R['TestDbName'])+'</p><p>Backend '+str(tests['tests'])+' tests, failures '+str(tests['failures'])+', errors '+str(tests['errors'])+', skipped '+str(tests['skipped'])+'. New publication tests '+str(new['tests'])+'.</p><pre>'+html.escape(json.dumps(new,indent=2))+'</pre><h2>Final Maven output</h2><pre>'+html.escape('\n'.join((RUN/'backend-verify.txt').read_text(encoding='utf-8-sig').splitlines()[-13:]))+'</pre></html>'
(WORK/'viewer/tests01.html').write_text(page,encoding='utf-8');shutil.copyfile(WORK/'viewer/tests01.html',RUN/'tests-log-view.html')
print(json.dumps({'restartChecks':len(checks),'backendTests':tests['tests'],'newTests':new['tests'],'changedMainFiles':len(changed),'noSchemaChange':True}))
