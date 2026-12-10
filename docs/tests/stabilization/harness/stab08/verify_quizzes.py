import json, pathlib, urllib.request, urllib.error, datetime
R=pathlib.Path(__file__).resolve().parents[5]; W=R/'logs/stab08-20261210'
S=W/'private-state.json'; state=json.loads(S.read_text(encoding='utf8'))
D=R/'evidence/stabilization/STAB-08/STAB-08.01/run-01'
records=[]; checks=[]
def call(method,path,data=None,account='s1',expected=200):
    a=state['accounts'][account]
    headers={'Content-Type':'application/json'}
    if 'token' in a: headers['Authorization']='Bearer '+a['token']
    req=urllib.request.Request('http://127.0.0.1:18091/api/v1'+path,data=json.dumps(data).encode() if data is not None else None,headers=headers,method=method)
    try:
        with urllib.request.urlopen(req,timeout=30) as res: status=res.status; body=res.read()
    except urllib.error.HTTPError as error: status=error.code; body=error.read()
    result=json.loads(body) if body else None
    if '/auth/login' not in path: records.append({'method':method,'path':path,'status':status,'body':result})
    assert status==expected,(path,status,expected,result)
    return result
for k,a in state['accounts'].items():
    login=call('POST','/auth/login',{'username':a['username'],'password':state['password']},k)
    a['token']=login['accessToken']
S.write_text(json.dumps(state,indent=2),encoding='utf8')
q=state['quizzes']; c=state['classes']
existing=call('GET',f"/quizzes/{q['live']['id']}")
if existing['studentStatus'] in ['NOT_STARTED','IN_PROGRESS']:
    attempt=call('POST',f"/quizzes/{q['live']['id']}/attempts",{},expected=200)
    call('POST',f"/attempts/{attempt['id']}/submit",{'answers':[]})
def check(name,condition):
    checks.append({'name':name,'result':'PASS' if condition else 'FAIL'}); assert condition,name
expected={'ta':{'a','b'},'tb':{'foreign'},'s1':{'a','b'},'late':{'a','b'},'empty':set()}
for account,allowed in expected.items():
    classes=call('GET','/classes',account=account)
    check(account+' authorized classes',{x['id'] for x in classes}=={c[k]['id'] for k in allowed})
    rows=[]
    for cls in classes: rows+=call('GET',f"/classes/{cls['id']}/quizzes",account=account)
    ids={x['id'] for x in rows}
    wanted={'ta':{'draft','live','closed','biology'},'tb':{'other'},'s1':{'live','closed','biology'},'late':{'live','biology'},'empty':set()}[account]
    check(account+' exact resource set',ids=={q[k]['id'] for k in wanted})
    if account in ['s1','late']:
        check(account+' no answer metadata',not any(key in json.dumps(rows) for key in ['isCorrect','correctOptionId','passwordHash','storedFilePath']))
        check(account+' no Draft',all(row['status']=='PUBLISHED' for row in rows))
detail=call('GET',f"/quizzes/{q['live']['id']}")
check('submitted zero distinct null',detail['studentStatus']=='SUBMITTED' and detail['score']==0)
result=call('GET',f"/attempts/{detail['attemptId']}")
check('answer details remain locked',result['detailsUnlocked'] is False and 'questions' not in result)
call('GET',f"/quizzes/{q['draft']['id']}",expected=404)
call('GET',f"/quizzes/{q['closed']['id']}",account='late',expected=403)
call('GET',f"/classes/{c['foreign']['id']}/quizzes",expected=403)
check('forbidden direct targets rejected',True)
out={'at':datetime.datetime.now(datetime.timezone(datetime.timedelta(hours=7))).isoformat(),'checks':checks,'requests':records}
(D/'api-checks.json').write_text(json.dumps(out,ensure_ascii=False,indent=2),encoding='utf8')
print(f'{len(checks)}/{len(checks)} API/data checks PASS; {len(records)} recorded requests')

