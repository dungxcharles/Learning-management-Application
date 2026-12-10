import argparse, json
from api_client import Client, ROOT
parser=argparse.ArgumentParser(); parser.add_argument('--score',type=int,choices=[0,8],default=0); parser.add_argument('--change-grade',action='store_true'); args=parser.parse_args()
D=ROOT/'evidence/stabilization/STAB-08/STAB-08.02/run-01'
client=Client(D/f'api-score{args.score}-requests.json'); client.login_all(); state=client.state; checks=[]
def check(name,condition):
    checks.append({'name':name,'result':'PASS' if condition else 'FAIL'})
    (D/f'api-score{args.score}-checks.json').write_text(json.dumps(checks,indent=2),encoding='utf8')
    assert condition,name
if args.change_grade:
    submission=state['submissions']['graded_short']['id']
    _,headers=client.call('GET',f'/submissions/{submission}/download')
    version=next(v for k,v in headers.items() if k.lower()=='x-submission-file-version')
    client.call('PUT',f'/submissions/{submission}/grade',{'fileVersion':version,'score':args.score,'feedback':'STAB08 grade update'})
expected_status={'todo':'NOT_SUBMITTED','submitted':'SUBMITTED','graded':'SUBMITTED','missing':'MISSING','graded_short':'GRADED'}
for account in ['ta','tb','s1','late']:
    classes,_=client.call('GET','/classes',account=account); rows=[]
    for cls in classes:
        items,_=client.call('GET',f"/classes/{cls['id']}/assignments",account=account); rows+=items
    allowed=set(state['assignments'])-{'other'} if account=='ta' else {'other'} if account=='tb' else set(state['assignments'])-{'other','draft'}
    check(account+' exact authorized list',{r['id'] for r in rows}=={state['assignments'][k]['id'] for k in allowed})
    check(account+' server title/deadline/status shape',all(r.get('classId') is not None and r.get('title') and r.get('serverTime') and r['status'] in ['DRAFT','PUBLISHED'] for r in rows))
    if account in ['s1','late']:
        check(account+' no Draft or storage path',all(r['status']=='PUBLISHED' for r in rows) and 'storedFilePath' not in json.dumps(rows))
        if account=='s1':
            by_id={r['id']:r for r in rows}
            check('student expected status variants',all(by_id[state['assignments'][k]['id']]['studentStatus']==v for k,v in expected_status.items()))
            graded=by_id[state['assignments']['graded_short']['id']]
            check('student own score exact including zero',graded['ownSubmission']['score']==args.score)
            check('submitted without grade remains null',by_id[state['assignments']['submitted']['id']]['ownSubmission']['score'] is None)
        else:
            missing=next(r for r in rows if r['id']==state['assignments']['missing']['id'])
            check('late join assignment readable but not required',missing['studentStatus'] is None and missing['ownSubmission'] is None)
            check('other student never receives owner submission',all(r['ownSubmission'] is None for r in rows))
client.call('GET',f"/assignments/{state['assignments']['draft']['id']}",account='s1',expected=404)
client.call('GET',f"/assignments/{state['assignments']['other']['id']}",account='s1',expected=403)
check('forbidden and Draft details rejected',True)
print(f'{len(checks)}/{len(checks)} assignment API/data checks PASS; expected grade {args.score}. Processing verified separately with actual in-flight upload.')
