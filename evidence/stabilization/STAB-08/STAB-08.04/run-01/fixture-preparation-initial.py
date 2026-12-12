from harness import *
R4=ROOT/'evidence/stabilization/STAB-08/STAB-08.04/run-01'
c=Client('fixture-api-requests.json',run=R4)
assert not (R4/'fixture-after.json').exists(),'Fixture04 already prepared; inspect checkpoint rather than repeating writes'
for key in ['ta','s1','late']:c.login(key)
files={f.name:hashlib.sha256(f.read_bytes()).hexdigest() for f in (WORK/'uploads').iterdir() if f.is_file()};save(R4/'storage-before.json',files)
save(R4/'database-counts-before.json',json.loads(sql("SELECT json_build_object('users',(SELECT count(*) FROM users),'classes',(SELECT count(*) FROM classes),'members',(SELECT count(*) FROM class_member),'quizzes',(SELECT count(*) FROM quiz),'attempts',(SELECT count(*) FROM quiz_attempt),'assignments',(SELECT count(*) FROM assignment),'submissions',(SELECT count(*) FROM submission))")))
names={'a':('STAB08 Long Class Alpha Course '*8)[:150],'b':'B'*150}
for key in ['a','b']:
 cls=c.p['classes'][key];v,_=c.req('PUT',f"/classes/{cls['id']}",{'name':names[key],'description':cls.get('description','')},'ta');c.p['classes'][key]=v;c.persist()
q=c.p['quizzes']['live'];longQuiz=('STAB08 Long Quiz Title With Words '*10)[:200]
v,_=c.req('PUT',f"/quizzes/{q['id']}",{'title':longQuiz},'ta');c.p['quizzes']['live']={**q,**v};c.persist()
a=c.p['assignments']['todo'];longAssignment=('STAB08LongAssignment'+'A'*200)[:200]
v,_=c.req('PUT',f"/assignments/{a['id']}",{'title':longAssignment,'instructions':a['instructions'],'deadline':a['deadline']},'ta',multipart=True);c.p['assignments']['todo']={**a,**v};c.persist()
for key in ['a','b']:c.req('POST','/classes/join',{'joinCode':c.p['classes'][key]['joinCode']},'late')
short=(datetime.now(timezone.utc)+timedelta(seconds=45)).isoformat();q=c.p['quizzes']['b']
v,_=c.req('PUT',f"/quizzes/{q['id']}",{'title':'S08R2 B Closing Unattempted Quiz','deadline':short},'ta');c.p['quizzes']['b']={**q,**v};c.persist()
sub=c.p['submissions']['graded'];v,h=c.req('GET',f"/submissions/{sub['id']}/download",account='ta')
version=next(v for k,v in h.items() if k.lower()=='x-submission-file-version')
assert v['sha256']==hashlib.sha256((WORK/'answer.pdf').read_bytes()).hexdigest()
g,_=c.req('PUT',f"/submissions/{sub['id']}/grade",{'fileVersion':version,'score':0,'feedback':'STAB08 regression initial zero'},'ta');c.p['submissions']['graded']=g;c.persist()
item,_=c.req('GET',f"/assignments/{c.p['assignments']['graded']['id']}",account='s1');assert item['studentStatus']=='GRADED' and item['ownSubmission']['score']==0
fixture={k:({a:{'username':v['username'],'id':v['user']['id'],'role':v['user']['role']} for a,v in c.p[k].items()} if k=='accounts' else c.p[k]) for k in ['accounts','classes','quizzes','assignments','submissions']}
fixture.update({'time':now(),'classNameLengths':[len(v) for v in names.values()],'resourceTitleLengths':[len(longQuiz),len(longAssignment)],'quizBClosingDeadline':short,'initialGrade':0,'realApiWritesOnly':True,'sourceCodeChanged':False})
save(R4/'fixture-after.json',fixture)
print(json.dumps({'fixture04Ready':True,'classNameLengths':[len(v) for v in names.values()],'resourceTitleLengths':[len(longQuiz),len(longAssignment)],'initialGrade':0,'quizBDeadline':short,'originalFilesPreserved':len(files)},ensure_ascii=False))
