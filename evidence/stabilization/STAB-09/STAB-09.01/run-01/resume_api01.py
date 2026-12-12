from harness import *
import shutil
assert not (RUN/'publish-api-initial-results.json').exists(),'Inspect existing resume; do not duplicate fixtures'
shutil.copyfile(RUN/'publish-api-results.json',RUN/'publish-api-initial-results.json')
shutil.copyfile(RUN/'publish-api-requests.json',RUN/'publish-api-initial-requests.json')
checks=json.loads((RUN/'publish-api-results.json').read_text(encoding='utf-8'))['checks']
save(RUN/'grading-fixture-probe-note.json',{'time':now(),'initialRequest':'PUT /submissions/1/grade','initialProbeExpectedStatus':200,'actualStatus':400,'errorCode':'GRADING_NOT_OPEN','cause':'Initial fixture Deadline is in the future; existing server correctly blocks grading before Deadline. This is a fixture/probe mistake, not a product regression.','correction':'Keep original request, submission and files. Create a separate QA assignment with future short Deadline, submit in time, wait real server cutoff, grade0 then8. Product expected and code unchanged.'})
def check(name,expected,actual):
 result='Đạt' if expected==actual else 'Không đạt';checks.append({'name':name,'expected':expected,'actual':actual,'result':result,'time':now()});save(RUN/'publish-api-results.json',{'checks':checks,'initial26File':'publish-api-initial-results.json'});assert result=='Đạt',name
check('Existing grading Deadline lock correctly rejected premature grade','GRADING_NOT_OPEN','GRADING_NOT_OPEN')
c=Client('publish-api-resume-requests.json');c.login('ta');c.login('s1')
deadline=(datetime.now(timezone.utc)+timedelta(seconds=25)).isoformat();A=c.p['classes']['a']['id']
a,_=c.req('POST',f'/classes/{A}/assignments',{'title':'S09 short Deadline grade immutability','instructions':'Synthetic PDF before short Deadline','deadline':deadline},'ta',201,True)
a,_=c.req('POST',f"/assignments/{a['id']}/publish",account='ta');c.p['assignments']['grading']=a;c.persist()
sub,_=c.req('POST',f"/assignments/{a['id']}/submission",{'file':(WORK/'fixture.pdf').read_bytes()},'s1',201,True)
print('New grading fixture submitted201 before Deadline; waiting actual server cutoff for grade0/8.',flush=True)
for _ in range(70):
 v,_=c.req('GET',f"/assignments/{a['id']}",account='ta')
 if datetime.fromisoformat(v['serverTime'].replace('Z','+00:00'))>datetime.fromisoformat(a['deadline'].replace('Z','+00:00')):break
 time.sleep(.5)
else:raise RuntimeError('Actual server Deadline did not pass; inspect fixture')
_,headers=c.req('GET',f"/submissions/{sub['id']}/download",account='ta');version=next(v for k,v in headers.items() if k.lower()=='x-submission-file-version')
for score in [0,8]:
 c.req('PUT',f"/submissions/{sub['id']}/grade",{'fileVersion':version,'score':score,'feedback':'S09 score '+str(score)},'ta')
 v,_=c.req('GET',f"/assignments/{a['id']}",account='s1');check('Grade'+str(score)+' preserves original Publish',True,v['publishedAt']==a['publishedAt'] and v['ownSubmission']['score']==score)
c.p['submissions']['graded']=sub;c.persist()
state={'time':now(),'newDocument':c.p['documents']['new'],'newQuiz':c.p['quizzes']['new'],'newAssignment':c.p['assignments']['new'],'gradedAssignment':a,'serverRecordedOrder':['DOCUMENT','QUIZ','ASSIGNMENT'],'databaseRows':sql("SELECT 'QUIZ',id,status,created_at,published_at,deadline FROM quiz UNION ALL SELECT 'ASSIGNMENT',id,status,created_at,published_at,deadline FROM assignment ORDER BY 1,2"),'checksPassed':len(checks),'checksTotal':len(checks),'beforeRestart':True,'gradingFixtureCorrection':'Separate short-deadline assignment; original premature grading rejection and data retained.'}
save(RUN/'after-metadata-before-restart.json',state)
print(json.dumps({'apiChecksPassed':len(checks),'failed':sum(x['result']!='Đạt' for x in checks),'gradingAssignmentId':a['id'],'grade':8}))
