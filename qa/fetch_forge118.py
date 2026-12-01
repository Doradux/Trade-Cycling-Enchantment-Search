from pathlib import Path
import urllib.request, hashlib, json
from zipfile import ZipFile
r=Path(__file__).resolve().parents[1]
name='trade-cycling-forge-1.18.2-1.0.2.jar'
p=r.parent/'forge-upstream'/name
urls=['https://mediafilez.forgecdn.net/files/3669/601/'+name,'https://www.cursemaven.com/curse/maven/trade-cycling-570431/3669601/trade-cycling-570431-3669601.jar']
for url in urls:
    try:
        with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':'Doradux-port-audit'}),timeout=30) as f: data=f.read()
        p.write_bytes(data)
        with ZipFile(p) as z:
            assert z.testzip() is None
            print(z.read('META-INF/mods.toml').decode())
        print('SHA512',hashlib.sha512(data).hexdigest())
        t=r/'docs/forge-targets.json'; m=json.loads(t.read_text())
        m['1.18.2'].update(file=name,sha512=hashlib.sha512(data).hexdigest(),source_url=url)
        t.write_text(json.dumps(m,indent=2)+'\n')
        break
    except Exception as e: print(url,repr(e),flush=True)
else: raise RuntimeError('Official legacy download unavailable')
