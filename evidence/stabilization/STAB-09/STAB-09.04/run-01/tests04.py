from harness import *
import re,xml.etree.ElementTree as ET,shutil
R4=ROOT/'evidence/stabilization/STAB-09/STAB-09.04/run-01'
action=sys.argv[1]
env=os.environ.copy();env['PATH']=str(NODE.parent)+os.pathsep+str(JAVA.parent)+os.pathsep+env.get('PATH','')
if action=='frontend':
 npm=NODE.parent/'node_modules/npm/bin/npm-cli.js';totals=[]
 for name in ['test:quiz','test:progress','test:auth','test:documents','test:overview','test:stream','build']:
  result=subprocess.run([str(NODE),str(npm),'run',name],cwd=ROOT/'frontend',env=env,capture_output=True)
  raw=result.stdout+result.stderr;(R4/(name.replace(':','-')+'.txt')).write_bytes(raw)
  assert result.returncode==0,name
  if name!='build':
   s=raw.decode('utf-8','replace');n=int(re.search(r'(?:ℹ|#) tests (\d+)',s).group(1));assert re.search(r'(?:ℹ|#) fail 0',s) and re.search(r'(?:ℹ|#) skipped 0',s);totals.append({'script':name,'tests':n,'fail':0,'skip':0})
 save(R4/'frontend-test-summary.json',{'time':now(),'scripts':totals,'tests':sum(x['tests'] for x in totals),'build':'PASS','sourceChanged':False});print(json.dumps({'frontend':sum(x['tests'] for x in totals),'build':'PASS'}))
elif action=='backend':
 assert R['TestDbName']=='learnclass_stab09_suite_20261211' and R['TestDbName']!=DB
 target=WORK/'backend-checkout';assert all((target/'src'/f.relative_to(ROOT/'backend/src')).read_bytes()==f.read_bytes() for f in (ROOT/'backend/src').rglob('*') if f.is_file())
 p=private();env.update(JAVA_HOME=str(JAVA.parent.parent),DB_HOST='127.0.0.1',DB_PORT='15436',DB_NAME=R['TestDbName'],TEST_DB_NAME=R['TestDbName'],DB_USER='learnclass',DB_PASSWORD=p['dbPassword'],JWT_SECRET=p['jwtSecret'])
 mvn=Path(r'C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.6.1\plugins\maven\lib\maven3\bin\mvn.cmd')
 with (WORK/'backend04-raw.log').open('wb') as out:result=subprocess.run([str(mvn),'-B','-o','-Dtest=PublicationMetadataIntegrationTest','test'],cwd=target,env=env,stdout=out,stderr=subprocess.STDOUT)
 raw=(WORK/'backend04-raw.log').read_bytes();text_=raw.decode('utf-8','backslashreplace');text_,redacted=re.subn(r'Using generated security password: [^\r\n]+','Using generated security password: [REDACTED_EPHEMERAL_FRAMEWORK_PASSWORD]',text_)
 (R4/'backend-publication-tests.txt').write_text(text_,encoding='utf-8');test=target/'target/surefire-reports/TEST-com.learnclass.publication.PublicationMetadataIntegrationTest.xml';root=ET.parse(test).getroot();summary={k:int(root.attrib.get(k,0)) for k in ['tests','failures','errors','skipped']};summary.update(time=now(),exitCode=result.returncode,db=R['TestDbName'],ephemeralFrameworkPasswordsRedacted=redacted,sourceMatched=True)
 save(R4/'backend-test-summary.json',summary);assert summary['tests']==9 and summary['failures']==summary['errors']==summary['skipped']==summary['exitCode']==0
 shutil.copyfile(test,R4/'publication-test-results.xml');print(json.dumps(summary))
else:raise RuntimeError('Unknown test group')
