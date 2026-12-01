"""Record only a passed runtime test, checking exact production-JAR identity."""
from pathlib import Path
import hashlib,json,shutil,sys
root=Path(__file__).resolve().parents[1]
mc=sys.argv[1]
result=root.parent/'neoforge-runtime-audit'/'instances'/mc/'result.json'
r=json.loads(result.read_text())
assert r['version']==mc and r['status']=='passed' and r['exit_code']==0
source=root/'neoforge-26x'/'build'/'libs'/r['file']
assert hashlib.sha256(source.read_bytes()).hexdigest()==r['sha256']
dest=root.parent/'verified-neoforge-ports'
dest.mkdir(exist_ok=True)
target=dest/f'trade-cycling-trade-search-neoforge-{mc}-1.2.0.jar'
shutil.copy2(source,target)
r['file']=target.name
r['qa']='functional'
(dest/f'{mc}.json').write_text(json.dumps(r,indent=2)+'\n')
report=root/'docs'/'neoforge-runtime-audit.json'
records=json.loads(report.read_text()) if report.exists() else {}
r.pop('log',None)
records[mc]=r
report.write_text(json.dumps(dict(sorted(records.items(),key=lambda x:tuple(map(int,x[0].split('.'))))),indent=2)+'\n')
print(f'Verified and recorded {target.name}: {r["sha256"]}')
