import json,urllib.request
from pathlib import Path
from zipfile import ZipFile
root=Path(__file__).resolve().parents[1]
targets=json.loads((root/'docs/forge-targets.json').read_text())
cache=root.parent/'forge-upstream';cache.mkdir(exist_ok=True)
for mc in ['1.20','1.20.2','1.20.4','1.20.6','1.21','1.21.1','1.21.11','26.3']:
    t=targets[mc]
    with urllib.request.urlopen(urllib.request.Request('https://api.modrinth.com/v2/version/'+t['upstream_id'],headers={'User-Agent':'Doradux-port-audit'}),timeout=30) as f:v=json.load(f)
    file=next(f for f in v['files'] if f.get('primary') and f['filename'].endswith('.jar'))
    p=cache/file['filename']
    if not p.exists():
        with urllib.request.urlopen(urllib.request.Request(file['url'],headers={'User-Agent':'Doradux-port-audit'}),timeout=45) as f:p.write_bytes(f.read())
    import hashlib
    assert hashlib.sha512(p.read_bytes()).hexdigest()==file['hashes']['sha512']
    with ZipFile(p) as z:
        print(mc,p.name)
        print([n for n in z.namelist() if n.startswith('de/maxhenkel/tradecycling/') and n.endswith('.class') and ('ClientMod' in n or 'ForgeTradeCyclingMod' in n or 'CycleTradesButton' in n or 'Packet' in n)])
        for n in ('META-INF/mods.toml','META-INF/neoforge.mods.toml'):
            if n in z.namelist():
                print(z.read(n).decode()[:2500])
