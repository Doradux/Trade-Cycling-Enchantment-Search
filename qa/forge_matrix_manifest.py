import json,urllib.request
from pathlib import Path
from collections import defaultdict
root=Path(__file__).resolve().parents[1]
def get(u):
    with urllib.request.urlopen(urllib.request.Request(u,headers={'User-Agent':'Doradux-TradeCycling-runtime-audit/1.0'}),timeout=30) as f:return json.load(f)
versions=get('https://api.modrinth.com/v2/project/trade-cycling/version')
promos=get('https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json')['promos']
by=defaultdict(list)
for v in versions:
    if 'forge' in v['loaders']:
        for mc in v['game_versions']:by[mc].append(v)
targets={}
for mc,vs in sorted(by.items(),key=lambda i:tuple(map(int,i[0].split('.')))):
    v=sorted(vs,key=lambda v:v['date_published'],reverse=True)[0]
    f=next(x for x in v['files'] if x.get('primary') and x['filename'].endswith('.jar'))
    forge=promos.get(mc+'-recommended') or promos.get(mc+'-latest')
    targets[mc]={'forge':forge,'upstream_id':v['id'],'upstream_version':v['version_number'].removeprefix('forge-'),'file':f['filename'],'sha512':f['hashes']['sha512']}
targets['1.18.2']={'forge':promos.get('1.18.2-recommended') or promos.get('1.18.2-latest'),'upstream_id':'CurseForge:3669601','upstream_version':'1.18.2-1.0.2'}
targets['1.20.1']['forge']='47.4.22'
# Trade Cycling 1.0.11 calls Context.getDirection(), removed in Forge 50.0.9.
targets['1.20.6']['forge']='50.0.8'
(root/'docs/forge-targets.json').write_text(json.dumps(targets,indent=2)+'\n')
for mc,v in targets.items():print(mc,v['forge'],v['upstream_id'],v['upstream_version'])
print('TOTAL',len(targets))
