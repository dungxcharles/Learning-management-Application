import argparse, json, uuid
from api_client import WORK
parser=argparse.ArgumentParser(); parser.add_argument('--tag',required=True); parser.add_argument('--mode',choices=['normal','fail','hold-request','hold-response'],default='normal'); parser.add_argument('--path'); parser.add_argument('--count',type=int,default=1); parser.add_argument('--release',action='store_true'); args=parser.parse_args()
assert args.mode=='normal' or args.path and args.path.startswith('/api/v1/classes')
data={'tag':args.tag,'releaseAll':args.release,'rules':[]}
if args.mode!='normal': data['rules']=[{'id':uuid.uuid4().hex,'path':args.path,'mode':args.mode,'count':args.count}]
temp=WORK/'proxy-control.next.json'; temp.write_text(json.dumps(data),encoding='utf8'); temp.replace(WORK/'proxy-control.json')
print(json.dumps(data))
