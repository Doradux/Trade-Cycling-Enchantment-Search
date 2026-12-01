"""Generate completion documentation only after every exact Forge JAR passes QA."""
from pathlib import Path
import json
import hashlib
r=Path(__file__).resolve().parents[1]
a=json.loads((r/'docs/forge-runtime-audit.json').read_text())
targets=json.loads((r/'docs/forge-targets.json').read_text())
assert len(targets)==27==a['total']==len(a['passed']) and not a['pending']
assert set(targets)=={x['minecraft'] for x in a['passed']}
for row in a['passed']:
    mc=row['minecraft']
    m=json.loads((r.parent/'verified-forge-ports'/f'{mc}.json').read_text())
    result=json.loads((r.parent/'forge-runtime-audit/instances'/mc/'result.json').read_text())
    jar=r.parent/'verified-forge-ports'/m['file']
    assert hashlib.sha256(jar.read_bytes()).hexdigest()==row['sha256']==m['sha256']==result['sha256']
    assert result['status']=='passed' and result['exit_code']==0
    assert row['forge']==targets[mc]['forge']==m['forge_version']
f=r/'README.md'
t=f.read_text(encoding='utf-8-sig')
a1=t.index('- Fabric 1.20.1: user-confirmed runtime test.')
b=t.index('\nDownload the Fabric profession-catalogue',a1)
t=t[:a1]+'''- Fabric: 28/28 upstream targets compiled, packaged and startup-tested. Fabric 1.20.1 was additionally tested manually by the user. For the 26.x builds use the corrected [Fabric hotfix prerelease](https://github.com/Doradux/Trade-Cycling-Enchantment-Search/releases/tag/v1.2.0-profession-fabric-26x-hotfix).
- Forge: 27/27 upstream targets compiled and passed functional integrated-world QA with the exact production JARs. See [the runtime audit](docs/forge-runtime-audit.json) and [pinned upstream dependencies](docs/forge-targets.json). Forge 1.20.6 requires loader 50.0.8 because of upstream Trade Cycling network API incompatibility with later loaders. Other Forge loader builds were not exhaustively tested.
- NeoForge and Quilt: profession-catalogue migration pending. Quilt support must be verified separately even when the dependency lists both Fabric and Quilt.

Forge QA covers startup, farmer and librarian catalogues, higher-tier locks, exact offer matching, upstream cycling, collapse/expand, workstation palettes and clean shutdown. The isolated test world generator now uses superflat for faster execution. Tests do not establish exhaustive compatibility with every modded trade factory, resource pack or multiplayer server. Forge candidate JARs are validated locally; a separate release has not yet been published.
'''+t[b:]
t=t.replace('## Supported releases','## Previously published releases')
t=t.replace('All listed targets have passed a clean build and package checks. No Minecraft runtime testing was performed.', 'The previously published releases listed here predate the profession-catalogue migration. See the migration status above for the newer runtime-tested candidates.')
f.write_text(t,encoding='utf-8-sig')
print('27 exact Forge artifact hashes and runtime results verified; README updated')
