from harness import *
c=Client('document-readback-api.json');c.login('ta');doc=c.p['documents']['new'];A=c.p['classes']['a']['id']
rows,_=c.req('GET',f'/classes/{A}/documents',account='ta');v=next(x for x in rows if x['id']==doc['id'])
db=sql('SELECT to_char(created_at AT TIME ZONE \'UTC\',\'YYYY-MM-DD"T"HH24:MI:SS.US"Z"\') FROM document WHERE id='+str(doc['id']))
as_time=lambda x:datetime.fromisoformat(x.replace('Z','+00:00'))
checks=[]
def check(name,expected,actual):
 result='Đạt' if expected==actual else 'Không đạt';checks.append({'name':name,'expected':expected,'actual':actual,'result':result,'time':now()});save(RUN/'document-readback-results.json',{'checks':checks,'documentAfterRestart':v,'documentCreatedAtDb':db});assert result=='Đạt',name
check('Document createdAt API equals PostgreSQL after restart',True,as_time(v['createdAt'])==as_time(db))
check('Original Document upload time preserved at PostgreSQL microsecond precision',True,abs((as_time(v['createdAt'])-as_time(doc['createdAt'])).total_seconds())<=.000001)
content,_=c.req('GET',f"/documents/{doc['id']}/download",account='ta')
check('Document file bytes unchanged across backend restarts',hashlib.sha256((WORK/'fixture.pdf').read_bytes()).hexdigest(),content['sha256'])
print(json.dumps({'documentReadback':len(checks),'failed':sum(x['result']!='Đạt' for x in checks)}))
