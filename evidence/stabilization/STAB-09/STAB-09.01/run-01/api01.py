from harness import *
import html,shutil
assert status('http://127.0.0.1:18094/api/v1/users/me')==401
c=Client('publish-api-requests.json');checks=[]
def check(name,expected,actual):
 def safe(value):
  if isinstance(value,datetime):return value.isoformat()
  if isinstance(value,(list,tuple)):return [safe(x) for x in value]
  return value
 result='Đạt' if actual==expected else 'Không đạt';checks.append({'name':name,'expected':safe(expected),'actual':safe(actual),'result':result,'time':now()});save(RUN/'publish-api-results.json',{'checks':checks});assert result=='Đạt',name
for who in ['ta','tb','s1','s0']:c.login(who)
A=c.p['classes']['a']['id'];future=(datetime.now(timezone.utc)+timedelta(days=2)).isoformat();old=(datetime.now(timezone.utc)-timedelta(days=2)).isoformat()
def create(kind,key,valid=True):
 if kind=='quizzes':
  v,_=c.req('POST',f'/classes/{A}/quizzes',{'title':'S09 '+key+' Quiz','deadline':future if valid else None,'timeLimit':30,'publishedAt':'2000-01-01T00:00:00Z'},'ta',201)
  if valid:c.req('PUT',f"/quizzes/{v['id']}/questions",{'questions':[{'content':'Synthetic question','options':[{'content':str(i),'isCorrect':i==1} for i in range(1,5)]}]},'ta')
 else:v,_=c.req('POST',f'/classes/{A}/assignments',{'title':'S09 '+key+' Assignment','instructions':'Synthetic work' if valid else '','deadline':future if valid else ''},'ta',201,True)
 c.p[kind][key]=v;c.persist();return v
def dbtime(kind,id):
 return sql('SELECT COALESCE(to_char(published_at AT TIME ZONE \'UTC\',\'YYYY-MM-DD"T"HH24:MI:SS.US"Z"\'),\'NULL\') FROM '+('quiz' if kind=='quizzes' else 'assignment')+' WHERE id='+str(id))
def instant(s):return datetime.fromisoformat(s.replace('Z','+00:00'))
for kind in ['quizzes','assignments']:
 v=create(kind,'new');check(kind+' Draft metadata null',None,v.get('publishedAt'));check(kind+' publishedAt response field present',True,'publishedAt' in v)
 table='quiz' if kind=='quizzes' else 'assignment';sql(f"UPDATE {table} SET created_at='{old}' WHERE id={v['id']}")
doc,_=c.req('POST',f'/classes/{A}/documents',{'title':'S09 new Document before Publish','description':'Real upload before Quiz and Assignment Publish','file':(WORK/'fixture.pdf').read_bytes()},'ta',201,True)
c.p['documents']['new']=doc;c.persist();previous=instant(doc['createdAt']);published={}
for kind in ['quizzes','assignments']:
 item=c.p[kind]['new'];start=datetime.now(timezone.utc);v,_=c.req('POST',f"/{kind}/{item['id']}/publish",account='ta');end=datetime.now(timezone.utc)
 when=instant(v['publishedAt']);check(kind+' Publish within request/server time',True,start-timedelta(microseconds=1)<=when<=end)
 check(kind+' ordered after preceding Document/Publish',True,when>=previous);previous=when
 check(kind+' Publish differs from old Draft and Deadline',True,when>instant(v['createdAt']) and when!=instant(v['deadline']))
 check(kind+' API timestamp exactly equals DB',when,instant(dbtime(kind,item['id'])))
 # JSON fixture stores strings rather than datetime objects in check records.
 c.p[kind]['new']=v;c.persist();published[kind]=v
 for who in ['ta','s1']:
  detail,_=c.req('GET',f"/{kind}/{item['id']}",account=who);rows,_=c.req('GET',f'/classes/{A}/{kind}',account=who)
  check(who+' '+kind+' detail/list timestamp same',True,detail['publishedAt']==v['publishedAt'] and next(x for x in rows if x['id']==item['id'])['publishedAt']==v['publishedAt'])
 c.req('POST',f"/{kind}/{item['id']}/publish",account='ta',expected=409);check(kind+' repeated Publish keeps timestamp',when,instant(dbtime(kind,item['id'])))
 for who in ['tb','s1','s0']:c.req('POST',f"/{kind}/{item['id']}/publish",account=who,expected=403)
 check(kind+' role failures preserve publication',when,instant(dbtime(kind,item['id'])))
 bad=create(kind,'invalid',False);c.req('POST',f"/{kind}/{bad['id']}/publish",account='ta',expected=400)
 state,_=c.req('GET',f"/{kind}/{bad['id']}",account='ta');check(kind+' failed validation leaves Draft and null',('DRAFT',None),(state['status'],state['publishedAt']))
 legacy,_=c.req('GET',f"/{kind}/{c.p[kind]['legacy']['id']}",account='ta');check(kind+' legacy remains null',None,legacy['publishedAt'])
 # Ordinary updates must preserve the original publication time.
 if kind=='quizzes':
  changed,_=c.req('PUT',f"/{kind}/{item['id']}",{'title':v['title']+' edited','deadline':(datetime.now(timezone.utc)+timedelta(days=3)).isoformat(),'timeLimit':30,'shuffleQuestions':False,'shuffleOptions':False,'publishedAt':'2000-01-01T00:00:00Z'},'ta')
 else:changed,_=c.req('PUT',f"/{kind}/{item['id']}",{'title':v['title']+' edited','instructions':'Edited work','deadline':(datetime.now(timezone.utc)+timedelta(days=3)).isoformat()},'ta',multipart=True)
 check(kind+' title/Deadline edit preserves timestamp',v['publishedAt'],changed['publishedAt']);c.p[kind]['new']=changed;c.persist()
a=c.p['assignments']['new'];submission,_=c.req('POST',f"/assignments/{a['id']}/submission",{'file':(WORK/'fixture.pdf').read_bytes()},'s1',201,True)
_,headers=c.req('GET',f"/submissions/{submission['id']}/download",account='ta');version=next(v for k,v in headers.items() if k.lower()=='x-submission-file-version')
c.req('PUT',f"/submissions/{submission['id']}/grade",{'fileVersion':version,'score':0,'feedback':'S09 first zero'},'ta')
v,_=c.req('GET',f"/assignments/{a['id']}",account='s1');check('Grade0 does not rewrite assignment Publish',True,v['publishedAt']==a['publishedAt'] and v['ownSubmission']['score']==0)
c.req('PUT',f"/submissions/{submission['id']}/grade",{'fileVersion':version,'score':8,'feedback':'S09 grade eight'},'ta')
v,_=c.req('GET',f"/assignments/{a['id']}",account='s1');check('Regrade8 does not rewrite assignment Publish',True,v['publishedAt']==a['publishedAt'] and v['ownSubmission']['score']==8)
c.p['submissions']['graded']=submission;c.persist()
state={'time':now(),'newDocument':doc,'newQuiz':c.p['quizzes']['new'],'newAssignment':c.p['assignments']['new'],'serverRecordedOrder':['DOCUMENT','QUIZ','ASSIGNMENT'],'databaseRows':sql("SELECT 'QUIZ',id,status,created_at,published_at,deadline FROM quiz UNION ALL SELECT 'ASSIGNMENT',id,status,created_at,published_at,deadline FROM assignment ORDER BY 1,2"),'checksPassed':len(checks),'checksTotal':len(checks),'beforeRestart':True}
save(RUN/'after-metadata-before-restart.json',state)
print(json.dumps({'apiChecksPassed':len(checks),'failed':sum(x['result']!='Đạt' for x in checks),'newQuizId':state['newQuiz']['id'],'newAssignmentId':state['newAssignment']['id'],'grade':8}))
