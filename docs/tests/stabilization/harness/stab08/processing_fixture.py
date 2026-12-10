import sys, pathlib, subprocess, threading, time, json
R=pathlib.Path(__file__).resolve().parents[5]; sys.path.insert(0,str(R/'docs/tests/stabilization/harness/stab08'))
from api_client import Client, WORK
D=R/'evidence/stabilization/STAB-08/STAB-08.02/run-01'
release=WORK/'processing-release.flag'; assert not release.exists(),'Previous control file exists'
client=Client(D/'processing-upload-requests.json'); client.login('s1')
probe=Client(D/'processing-probe-requests.json'); aid=client.state['assignments']['processing']['id']
def sql(text):
    return subprocess.run(['docker','exec','learnclass-postgres','psql','-X','-qAt','-U','learnclass','-d','learnclass_stab08_20261210','-v','ON_ERROR_STOP=1','-c',text],check=True,capture_output=True,text=True).stdout.strip()
lock_output=open(D/'processing-lock.txt','w',encoding='utf8')
lock=subprocess.Popen(['docker','exec','learnclass-postgres','psql','-X','-qAt','-U','learnclass','-d','learnclass_stab08_20261210','-v','ON_ERROR_STOP=1','-c',f"SET application_name='stab08_processing_hold_1210'; BEGIN; SELECT id FROM assignment WHERE id={aid} FOR UPDATE; SELECT pg_sleep(180); ROLLBACK;"],stdout=lock_output,stderr=subprocess.STDOUT)
result={}; error=[]
def upload():
    try: result['submission']=client.call('POST',f'/assignments/{aid}/submission',{'file':(WORK/'answer.pdf').read_bytes()},'s1',True,201,timeout=160)[0]
    except Exception as e: error.append(str(e))
try:
    for _ in range(60):
        pid=sql("SELECT pid FROM pg_stat_activity WHERE datname='learnclass_stab08_20261210' AND application_name='stab08_processing_hold_1210' AND wait_event='PgSleep'")
        if pid: break
        time.sleep(.1)
    assert pid,'Fixture lock not acquired'
    thread=threading.Thread(target=upload); thread.start()
    for _ in range(80):
        item,_=probe.call('GET',f'/assignments/{aid}',account='s1')
        if item['studentStatus']=='PROCESSING': break
        time.sleep(.1)
    assert item['studentStatus']=='PROCESSING',item
    (WORK/'processing-ready.json').write_text(json.dumps({'assignmentId':aid,'lockBackendPid':int(pid),'status':item['studentStatus'],'ready':True}),encoding='utf8')
    print('Real upload pending; server reports PROCESSING. Waiting for browser capture/release.',flush=True)
    start=time.monotonic()
    while not release.exists() and time.monotonic()-start<120: time.sleep(.2)
finally:
    if 'pid' in locals() and pid: sql(f"SELECT pg_cancel_backend({int(pid)}) WHERE EXISTS(SELECT 1 FROM pg_stat_activity WHERE pid={int(pid)} AND datname='learnclass_stab08_20261210' AND application_name='stab08_processing_hold_1210')")
    lock.wait(timeout=15); lock_output.close()
if 'thread' in locals(): thread.join(timeout=20)
assert not error,error
assert result.get('submission'),result
item,_=probe.call('GET',f'/assignments/{aid}',account='s1'); assert item['studentStatus']=='SUBMITTED',item
(D/'processing-complete.json').write_text(json.dumps({'assignmentId':aid,'before':'PROCESSING','after':item['studentStatus'],'submission':result['submission'],'realUpload':True,'mock':False,'lockScope':'Only isolated STAB08 assignment row; cancelled fixture sleep to release transaction'},indent=2),encoding='utf8')
print('Actual upload completed201; server now SUBMITTED.',flush=True)

