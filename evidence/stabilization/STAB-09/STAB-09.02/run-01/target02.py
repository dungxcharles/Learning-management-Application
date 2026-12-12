from harness import *
R2=ROOT/'evidence/stabilization/STAB-09/STAB-09.02/run-01'
state=WORK/'target02-state.json'
def files():
 return {str(f.relative_to(WORK/'uploads')).replace('\\','/'):hashlib.sha256(f.read_bytes()).hexdigest() for f in (WORK/'uploads').rglob('*') if f.is_file()}
action=sys.argv[1]
c=Client('target-'+action+'-api.json',run=R2);c.login('ta')
assert DB=='learnclass_stab09_20261211'
if action=='create':
 assert not state.exists(),'Inspect existing target fixture; do not duplicate'
 before=files()
 d,_=c.req('POST','/classes/1/documents',{'title':'S09 disposable deleted-target check','description':'New isolated QA09 target only; remove after opening; original PDF retained outside uploads.','file':(WORK/'fixture.pdf').read_bytes()},'ta',201,True)
 assert d['id']>3 and d['title']=='S09 disposable deleted-target check'
 save(state,{'doc':d,'filesBefore':before,'createdAt':now(),'deleted':False})
 save(R2/'deleted-target-fixture.json',{'id':d['id'],'classId':d['classId'],'title':d['title'],'originalFilesBefore':before,'disposableQaOnly':True})
 print(json.dumps({'createdDisposableDoc':d['id'],'originalFiles':len(before)}))
elif action=='delete':
 st=json.loads(state.read_text(encoding='utf-8'));assert not st['deleted']
 doc=st['doc'];assert doc['id']>3 and doc['title']=='S09 disposable deleted-target check'
 rows,_=c.req('GET','/classes/1/documents',account='ta');assert next(x for x in rows if x['id']==doc['id'])['title']==doc['title']
 c.req('DELETE','/documents/'+str(doc['id']),account='ta',expected=200)
 after=files();assert all(after.get(k)==v for k,v in st['filesBefore'].items()),'Original files changed'
 assert len(after)==len(st['filesBefore'])
 st.update(deleted=True,deletedAt=now(),filesAfter=after);save(state,st)
 save(R2/'deleted-target-cleanup.json',{'time':now(),'deletedOnlyNewQaDocId':doc['id'],'originalFilesPreserved':True,'fileCountAfter':len(after),'fixturePdfBackupSha256':hashlib.sha256((WORK/'fixture.pdf').read_bytes()).hexdigest()})
 print(json.dumps({'deletedNewQaOnly':doc['id'],'originalFilesPreserved':len(after)}))
elif action=='readback':
 st=json.loads(state.read_text(encoding='utf-8'));doc=st['doc'];assert doc['id']==4
 previous=json.loads((R2/'target-delete-api.json').read_text(encoding='utf-8'))['requests']
 assert any(x['method']=='DELETE' and x['path']=='/documents/4' and x['status']==200 for x in previous)
 rows,_=c.req('GET','/classes/1/documents',account='ta');assert doc['id'] not in [x['id'] for x in rows]
 c.req('GET','/documents/4/download',account='ta',expected=404)
 after=files();assert after==st['filesBefore']
 st.update(deleted=True,deletedAt=now(),filesAfter=after);save(state,st)
 save(R2/'deleted-target-cleanup.json',{'time':now(),'deletedOnlyNewQaDocId':doc['id'],'originalFilesPreserved':True,'fileCountAfter':len(after),'fixturePdfBackupSha256':hashlib.sha256((WORK/'fixture.pdf').read_bytes()).hexdigest(),'probeNote':'First cleanup probe assumed204; unchanged DocumentController returns200. Original successful DELETE200 retained; readback only, no repeat deletion.'})
 print(json.dumps({'deletedTargetMissing':True,'originalFilesPreserved':len(after)}))
else:raise RuntimeError('Unknown action')
