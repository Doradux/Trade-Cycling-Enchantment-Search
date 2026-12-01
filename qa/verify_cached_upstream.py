from pathlib import Path
import sys,json,hashlib,shutil
r=Path(__file__).resolve().parents[1]
mc=sys.argv[1]
t=json.loads((r/'docs/forge-targets.json').read_text())[mc]
cache=Path.home()/'.gradle/caches/modules-2/files-2.1/maven.modrinth/qpPoAL6m'/t['upstream_id']
matches=[x for x in cache.rglob('*.jar') if hashlib.sha512(x.read_bytes()).hexdigest()==t['sha512']]
assert matches, f'No verified official upstream JAR in cache for {mc}'
shutil.copy2(matches[0],r.parent/'forge-upstream'/t['file'])
print('Verified upstream',mc,t['upstream_id'])
