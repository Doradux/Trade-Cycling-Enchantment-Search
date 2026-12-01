from pathlib import Path
from zipfile import ZipFile
cache=Path.home()/'.gradle/caches/forge_gradle'
for mc in ['1.20.6','1.21','1.21.1']:
    m=cache/f'minecraft_repo/versions/{mc}/client_mappings.txt'
    s=cache/f'mcp_repo/de/oceanlabs/mcp/mcp_config/{mc}/mcp_config-{mc}-obf_to_srg.tsrg'
    print(mc,m.exists(),s.exists())
    if not m.exists() or not s.exists():continue
    a=m.read_text(encoding='utf-8').splitlines();i=next(i for i,l in enumerate(a) if l.startswith('net.minecraft.world.entity.npc.VillagerTrades$TreasureMapForEmeralds -> '))
    print('\n'.join(a[i:i+12]));obf=a[i].split(' -> ')[1].rstrip(':')
    b=s.read_text(encoding='utf-8').splitlines();j=next(i for i,l in enumerate(b) if l.startswith(obf+' '))
    print('\n'.join(b[j:j+12]))
for j in (cache/'maven_downloader/net/minecraftforge/forge').rglob('forge-1.21.1-52.1.20-universal.jar'):
    with ZipFile(j) as z:
        a=z.read('META-INF/accesstransformer.cfg').decode()
        print('FORGE AT',a[:3000])
