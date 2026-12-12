from harness import *
R3=ROOT/'evidence/stabilization/STAB-09/STAB-09.03/run-01'
c=Client('fixture-api.json',run=R3);assert 'tie' not in c.p['classes']
for who in ['ta','s1','s0']:c.login(who)
cl,_=c.req('POST','/classes',{'name':'S09 TIE Stream','description':'New QA09 only; equal-time ordering and temporary membership checks.'},'ta',201);c.p['classes']['tie']=cl;c.persist();cid=cl['id']
for who in ['s1','s0']:c.req('POST','/classes/join',{'joinCode':cl['joinCode']},who)
future=(datetime.now(timezone.utc)+timedelta(days=3)).isoformat();items={'documents':[],'quizzes':[],'assignments':[]}
for i in [1,2]:
 d,_=c.req('POST',f'/classes/{cid}/documents',{'title':f'S09 tie Document {i}','description':'Synthetic equal-time fixture only','file':(WORK/'fixture.pdf').read_bytes()},'ta',201,True);items['documents'].append(d)
 q,_=c.req('POST',f'/classes/{cid}/quizzes',{'title':f'S09 tie Quiz {i}','deadline':future,'timeLimit':30},'ta',201)
 c.req('PUT',f"/quizzes/{q['id']}/questions",{'questions':[{'content':'Tie check question','options':[{'content':str(k),'isCorrect':k==1} for k in range(1,5)]}]},'ta')
 q,_=c.req('POST',f"/quizzes/{q['id']}/publish",account='ta');items['quizzes'].append(q)
 a,_=c.req('POST',f'/classes/{cid}/assignments',{'title':f'S09 tie Assignment {i}','instructions':'Tie fixture only','deadline':future},'ta',201,True);a,_=c.req('POST',f"/assignments/{a['id']}/publish",account='ta');items['assignments'].append(a)
c.p['tieItems']=items;c.persist()
save(R3/'tie-fixture.json',{'time':now(),'class':cl,'items':items,'equalTimestampControlApplied':False,'temporaryMembership':'S0 joined new tieclass only; remove only this membership after browser partial-error baseline.','originalFixturesPreserved':True})
save(R3/'tie-original-db.json',{'time':now(),'rows':json.loads(sql(f"SELECT json_agg(row_to_json(x)) FROM (SELECT 'DOCUMENT' kind,id,class_id,created_at,published_at FROM (SELECT id,class_id,created_at,NULL::timestamptz published_at FROM document WHERE class_id={cid}) d UNION ALL SELECT 'QUIZ',id,class_id,created_at,published_at FROM quiz WHERE class_id={cid} UNION ALL SELECT 'ASSIGNMENT',id,class_id,created_at,published_at FROM assignment WHERE class_id={cid}) x"))})
print(json.dumps({'tieClass':cid,'items':{k:[x['id'] for x in v] for k,v in items.items()},'temporaryS0MembershipCreated':True}))
