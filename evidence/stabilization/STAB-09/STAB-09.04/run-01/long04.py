from harness import *
R4=ROOT/'evidence/stabilization/STAB-09/STAB-09.04/run-01';state=R4/'long-title-fixture.json';c=Client('long-title-'+sys.argv[1]+'-api.json',run=R4);c.login('ta')
rows,_=c.req('GET','/classes/5/documents',account='ta');doc=next(x for x in rows if x['id']==6);assert doc['classId']==5
if sys.argv[1]=='set':
 assert not state.exists();assert doc['title']=='S09 tie Document 1'
 title='S09long_'+'x'*172;assert len(title)==180
 result,_=c.req('PUT','/documents/6',{'title':title,'description':doc['description']},'ta',200,True)
 assert result['createdAt']==doc['createdAt'] and result['fileSize']==doc['fileSize'] and result['originalFileName']==doc['originalFileName']
 save(state,{'time':now(),'before':doc,'long':result,'length':len(title),'onlyNewQaDocument6Modified':True,'createdAtAndFilePreserved':True})
 print('QA Doc6 title180 set; createdAt/file metadata preserved')
elif sys.argv[1]=='restore':
 st=json.loads(state.read_text(encoding='utf-8'));assert doc['title']==st['long']['title']
 restored,_=c.req('PUT','/documents/6',{'title':st['before']['title'],'description':st['before']['description']},'ta',200,True)
 assert restored['createdAt']==st['before']['createdAt'] and restored['title']==st['before']['title']
 st.update(restoredAt=now(),restored=restored);save(state,st);print('QA Doc6 original title restored; original file/time preserved')
else:raise RuntimeError('Unknown phase')
