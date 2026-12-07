from pathlib import Path
import urllib.request,urllib.error,json,subprocess,hashlib
R=Path.cwd();W=R/'logs/stab-01-20261207';S=json.loads((W/'private-state.json').read_text())
records=[]
def api(method,path,token=None,data=None,expected=200,raw=False):
    h={'Content-Type':'application/json'}
    if token:h['Authorization']='Bearer '+token
    try:
        with urllib.request.urlopen(urllib.request.Request('http://127.0.0.1:18080/api/v1'+path,data=json.dumps(data).encode() if data is not None else None,headers=h,method=method),timeout=10) as r:code=r.status;b=r.read()
    except urllib.error.HTTPError as e:code=e.code;b=e.read()
    records.append({'method':method,'path':path,'expected':expected,'actual':code})
    assert code==expected,(path,code,b[:250])
    return b if raw else json.loads(b) if b else None
tokens={}
for key,a in S['accounts'].items():
    tokens[key]=api('POST','/auth/login',data={'username':a['username'],'password':S['password']})['accessToken']
expected_classes={'ta':3,'tb':1,'s1':2,'s2':1,'s3':1,'snew':1}
for key,n in expected_classes.items():assert len(api('GET','/classes',tokens[key]))==n,(key,n)
cid=S['classes']['main']['id'];other=S['classes']['other']['id'];empty=S['classes']['empty']['id']
assert len(api('GET',f'/classes/{cid}/quizzes',tokens['ta']))==2
assert len(api('GET',f'/classes/{cid}/quizzes',tokens['s1']))==1
assert len(api('GET',f'/classes/{cid}/documents',tokens['ta']))==1
assert len(api('GET',f'/classes/{cid}/assignments',tokens['ta']))==3
assert len(api('GET',f'/classes/{cid}/assignments',tokens['s1']))==2
late_assignments=api('GET',f'/classes/{cid}/assignments',tokens['snew'])
# Spec CL-06 hides ineligible quizzes; assignments remain readable but not required.
assert len(late_assignments)==2
late_closed=next(a for a in late_assignments if a['id']==S['assignments']['closed']['id'])
assert late_closed['studentStatus'] is None and late_closed['ownSubmission'] is None
for route in ['documents','quizzes','assignments']:assert api('GET',f'/classes/{empty}/{route}',tokens['ta'])==[]
for actor,path in [('tb',f'/classes/{cid}'),('s3',f'/classes/{cid}'),('s1',f'/classes/{cid}/members'),('ta',f'/classes/{other}')]:api('GET',path,tokens[actor],expected=403)
for key in ['zero','eight','ungraded']:
    sid=S['submissions'][key]['id'];b=api('GET',f'/submissions/{sid}/download',tokens['ta'],raw=True)
    assert hashlib.sha256(b).digest()==hashlib.sha256((W/'fixture.pdf').read_bytes()).digest()
def sql(query):
    p=subprocess.run(['docker','exec','learnclass-postgres','psql','-U','learnclass','-d','learnclass_stab_20261207','-At','-v','ON_ERROR_STOP=1','-c',query],capture_output=True,check=True)
    return p.stdout.decode()
scores=sql("SELECT COALESCE(score::text,'NULL') FROM submission ORDER BY id;")
assert scores.split()==['0.00','8.00','NULL'],scores
timecheck=sql("SELECT bool_and(s.submitted_at<=a.deadline AND (s.graded_at IS NULL OR s.graded_at>=a.deadline)) FROM submission s JOIN assignment a ON a.id=s.assignment_id;")
assert timecheck.strip()=='t',timecheck
counts=sql("SELECT 'users',count(*) FROM users UNION ALL SELECT 'classes',count(*) FROM classes UNION ALL SELECT 'document',count(*) FROM document UNION ALL SELECT 'quiz',count(*) FROM quiz UNION ALL SELECT 'assignment',count(*) FROM assignment UNION ALL SELECT 'submission',count(*) FROM submission;")
assert counts.splitlines()==['users|6','classes|4','document|1','quiz|2','assignment|3','submission|3'],counts
assert (W/'dev-counts-before.txt').read_bytes()==(W/'dev-counts-after.txt').read_bytes()
result={'status':'PASS','api_checks':len(records),'all_expected_statuses':all(r['expected']==r['actual'] for r in records),'fixture_counts':counts.splitlines(),'scores':scores.split(),'submission_and_grading_times_valid':True,'dev_counts_unchanged':True,'requests':records}
(R/'evidence/stabilization/STAB-01/STAB-01.02/run-02/verification.json').write_text(json.dumps(result,indent=2),encoding='utf-8')
print(json.dumps({k:v for k,v in result.items() if k!='requests'}))
