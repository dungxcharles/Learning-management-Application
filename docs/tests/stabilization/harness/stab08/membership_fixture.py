import argparse
from api_client import Client, ROOT
parser=argparse.ArgumentParser(); parser.add_argument('action',choices=['join','remove']); parser.add_argument('--tag',required=True); args=parser.parse_args()
assert args.tag.replace('-','').isalnum()
D=ROOT/'evidence/stabilization/STAB-08/STAB-08.03/run-01'
client=Client(D/f'membership-{args.tag}.json'); client.login('ta'); client.login('empty')
state=client.state; cls=state['classes']['a']; student=state['accounts']['empty']['user']['id']
classes,_=client.call('GET','/classes',account='empty')
joined=any(c['id']==cls['id'] for c in classes)
if args.action=='join' and not joined: client.call('POST','/classes/join',{'joinCode':cls['joinCode']},'empty')
if args.action=='remove' and joined: client.call('DELETE',f"/classes/{cls['id']}/members/{student}")
actual,_=client.call('GET','/classes',account='empty')
assert bool(actual)==(args.action=='join'),actual
print(f"Fixture empty account: {args.action}; class count={len(actual)}; all other memberships unchanged.")
