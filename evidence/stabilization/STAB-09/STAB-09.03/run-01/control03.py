from harness import *
R3=ROOT/'evidence/stabilization/STAB-09/STAB-09.03/run-01';f=json.loads((R3/'tie-fixture.json').read_text(encoding='utf-8'));cid=f['class']['id'];assert cid==5 and f['class']['name']=='S09 TIE Stream'
action=sys.argv[1]
if action=='tie':
 assert not f['equalTimestampControlApplied'];assert (R3/'before-teacher-tie-original-times.jpg').is_file()
 stamp='2026-12-11T17:04:00.123456Z'
 audit=[]
 for kind,table,field in [('documents','document','created_at'),('quizzes','quiz','published_at'),('assignments','assignment','published_at')]:
  ids=[x['id'] for x in f['items'][kind]];assert ids==[6,7]
  q=f"UPDATE {table} SET {field}='{stamp}'::timestamptz WHERE class_id={cid} AND id IN(6,7) RETURNING id,{field}"
  result=sql(q);assert len(result.splitlines())==2
  audit.append({'sql':q,'output':result})
 f.update(equalTimestampControlApplied=True,equalTimestamp=stamp);save(R3/'tie-fixture.json',f)
 save(R3/'tie-controlled-db.json',{'time':now(),'scope':'Only six newly created QA rows in class5; not a Publish writer change, not existing metadata1/2 or userclass4. Original timestamps retained separately.','timestamp':stamp,'operations':audit})
 c=Client('tie-readback-api.json',run=R3)
 for who in ['ta','s1']:
  c.login(who)
  for kind in ['documents','quizzes','assignments']:
   rows,_=c.req('GET',f'/classes/{cid}/{kind}',account=who);assert len(rows)==2
   assert all(datetime.fromisoformat(x['createdAt' if kind=='documents' else 'publishedAt'].replace('Z','+00:00'))==datetime.fromisoformat(stamp.replace('Z','+00:00')) for x in rows)
 print(json.dumps({'controlledClass':cid,'equalTimestamp':stamp,'sixApiReadbacks':True}))
elif action=='leave':
 assert (R3/'before-permission-loss.jpg').is_file()
 c=Client('leave-api.json',run=R3);c.login('s0')
 c.req('POST',f'/classes/{cid}/leave',account='s0')
 c.req('GET',f'/classes/{cid}',account='s0',expected=403)
 rows,_=c.req('GET','/classes',account='s0');assert cid not in [x['id'] for x in rows]
 save(R3/'permission-loss.json',{'time':now(),'account':'S0 test-only','classId':cid,'onlyTemporaryMembershipRemoved':True,'readback403':True,'noUserOrResourceDeleted':True})
 print('Temporary S0 membership removed; current access403 confirmed')
else:raise RuntimeError('Unknown action')
