"""Local acceptance client. Never logs login payloads, passwords or tokens."""
import datetime, hashlib, json, pathlib, urllib.request, urllib.error

ROOT = pathlib.Path(__file__).resolve().parents[5]
WORK = ROOT / 'logs/stab08-20261210'

class Client:
    def __init__(self, output):
        runtime = json.loads((WORK/'runtime.json').read_text(encoding='utf-8-sig'))
        assert runtime['DbName']=='learnclass_stab08_20261210' and runtime['BackendPort']==18091
        self.path=WORK/'private-state.json'
        self.state=json.loads(self.path.read_text(encoding='utf8'))
        self.output=pathlib.Path(output); self.records=[]

    def save(self):
        self.path.write_text(json.dumps(self.state,indent=2),encoding='utf8')

    def flush(self):
        self.output.parent.mkdir(parents=True,exist_ok=True)
        self.output.write_text(json.dumps({'at':datetime.datetime.now(datetime.timezone.utc).isoformat(),'requests':self.records},ensure_ascii=False,indent=2),encoding='utf8')

    def call(self,method,path,data=None,account='ta',multipart=False,expected=200,timeout=45):
        headers={'Authorization':'Bearer '+self.state['accounts'][account]['token']}
        body=None
        if multipart:
            boundary='LearnClassStab08ActualFixture'; parts=[]
            for key,value in data.items():
                if isinstance(value,bytes): parts.append(f'--{boundary}\r\nContent-Disposition: form-data; name="{key}"; filename="stab08-answer.pdf"\r\nContent-Type: application/pdf\r\n\r\n'.encode()+value+b'\r\n')
                else: parts.append(f'--{boundary}\r\nContent-Disposition: form-data; name="{key}"\r\n\r\n{value}\r\n'.encode())
            body=b''.join(parts)+f'--{boundary}--\r\n'.encode(); headers['Content-Type']='multipart/form-data; boundary='+boundary
        elif data is not None: body=json.dumps(data).encode(); headers['Content-Type']='application/json'
        try:
            req=urllib.request.Request('http://127.0.0.1:18091/api/v1'+path,data=body,headers=headers,method=method)
            with urllib.request.urlopen(req,timeout=timeout) as res: status=res.status; raw=res.read(); response_headers=dict(res.headers)
        except urllib.error.HTTPError as error: status=error.code; raw=error.read(); response_headers=dict(error.headers)
        is_json='application/json' in next((v for k,v in response_headers.items() if k.lower()=='content-type'),'')
        value=json.loads(raw) if raw and is_json else raw
        self.records.append({'method':method,'path':path,'status':status,'body':None if path.startswith('/auth/') else value if is_json else {'bytes':len(raw),'sha256':hashlib.sha256(raw).hexdigest()},'fileVersion':next((v for k,v in response_headers.items() if k.lower()=='x-submission-file-version'),None)})
        self.flush()
        assert status==expected,(method,path,status,expected,value if is_json else 'binary')
        return value,response_headers

    def login(self,key):
        account=self.state['accounts'][key]
        result,_=self.call('POST','/auth/login',{'username':account['username'],'password':self.state['password']},key)
        account['token']=result['accessToken']; account['user']=result['user']; self.save()

    def login_all(self):
        for key in self.state['accounts']: self.login(key)
