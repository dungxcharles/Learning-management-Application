from harness import *
import shutil
R4=ROOT/'evidence/stabilization/STAB-08/STAB-08.04/run-01'
assert not (R4/'final-readback-before-photo-results.json').exists(),'Already finalized; inspect instead of duplicate checks'
shutil.copyfile(R4/'final-readback-results.json',R4/'final-readback-before-photo-results.json')
checks=json.loads((R4/'final-readback-results.json').read_text(encoding='utf-8'))['checks'];assert len(checks)==21
def check(name,expected,actual):
 result='Đạt' if expected==actual else 'Không đạt';checks.append({'name':name,'expected':expected,'actual':actual,'time':now(),'phase':'after supplemental real Late upload for photo','result':result});save(R4/'final-readback-results.json',{'checks':checks,'original21Checks':'final-readback-before-photo-results.json','supplementalChecks':8});assert result=='Đạt',name
counts={key:int(sql('SELECT count(*) FROM '+table)) for key,table in [('users','users'),('classes','classes'),('members','class_member'),('quizzes','quiz'),('questions','question'),('attempts','quiz_attempt'),('assignments','assignment'),('submissions','submission')]}
check('Final counts after new Late fixture upload',{'users':8,'classes':10,'members':4,'quizzes':5,'questions':5,'attempts':2,'assignments':8,'submissions':4},counts)
save(R4/'database-counts-after-photo.json',counts)
old=json.loads((R4/'processing-photo-storage-before.json').read_text(encoding='utf-8'));files={f.name:hashlib.sha256(f.read_bytes()).hexdigest() for f in (WORK/'uploads').iterdir() if f.is_file()}
check('Three prior files kept; one new Late PDF',True,len(files)==4 and all(files.get(k)==v for k,v in old.items()) and list(v for k,v in files.items() if k not in old)==[hashlib.sha256((WORK/'answer.pdf').read_bytes()).hexdigest()])
refs=sql('SELECT stored_file_path FROM submission ORDER BY id').splitlines();check('All four referenced files exist',True,len(refs)==4 and all((WORK/'uploads'/f).is_file() for f in refs))
check('All QA Processing locks released',0,int(sql("SELECT count(*) FROM pg_stat_activity WHERE application_name IN ('stab08_recheck_processing04','stab08_recheck_processing_photo04')")))
c=Client('post-photo-final-api-requests.json',run=R4)
for who in ['s1','late']:c.login(who)
v,_=c.req('GET',f"/assignments/{c.p['assignments']['graded']['id']}",account='s1');check('S1 grade8 unchanged after Late upload',8,v['ownSubmission']['score'])
v,_=c.req('GET',f"/assignments/{c.p['assignments']['processing']['id']}",account='late');check('Late new submission Submitted ungraded',('SUBMITTED',None),(v['studentStatus'],v['ownSubmission']['score']))
after=json.loads((R4/'source-after.json').read_text(encoding='utf-8'))['hashes'];check('243 source hashes unchanged since final tests',after,{name:hashlib.sha256((ROOT/name).read_bytes()).hexdigest() for name in after})
check('Final direct runtime ready; temporary ports stopped',(200,401,True,True),(status('http://localhost:15192/login'),status('http://localhost:15192/api/v1/users/me'),free(15193),free(19092)))
save(R4/'storage-after-photo.json',{'files':files,'referencedFiles':refs,'priorThreeFilesPreserved':True,'newLateSubmissionAdded':True})
save(R4/'processing-photo-evidence-note.json',{'time':now(),'rejectedImages':['processing-real-upload-pending.jpg','processing-after-complete.jpg'],'reason':'First shows Loading; second does not show Assignment3 row. Neither proves Processing/Submitted visually. Preserve originals and original API/AX results.','supplementalImages':['verified-processing-late-pending.jpg','verified-processing-late-complete.jpg'],'fixtureDifference':'New real upload by existing Late Student to Assignment3; no prior submission/file replaced. Original S1 upload remains. Now4 submissions/files instead of3.','browserChecksStill':301,'finalReadbackChecks':29,'mock':False})
shutil.copyfile(Path(__file__),R4/'post-photo-final.py')
print(json.dumps({'finalReadbackChecks':len(checks),'failed':sum(x['result']!='Đạt' for x in checks),'submissions':4,'files':4},ensure_ascii=False))
