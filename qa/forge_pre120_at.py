from pathlib import Path
import re
root=Path(__file__).resolve().parents[1]
cache=Path.home()/'.gradle/caches/forge_gradle'
target='net.minecraft.world.entity.npc.VillagerTrades$TreasureMapForEmeralds'
for mc in ('1.18.2','1.19','1.19.1','1.19.2','1.19.3','1.19.4'):
    m=(cache/f'minecraft_repo/versions/{mc}/client_mappings.txt').read_text(encoding='utf-8').splitlines()
    s=(cache/f'mcp_repo/de/oceanlabs/mcp/mcp_config/{mc}/mcp_config-{mc}-obf_to_srg.tsrg').read_text(encoding='utf-8').splitlines()
    i=next(i for i,l in enumerate(m) if l.startswith(target+' -> '))
    obf=m[i].split(' -> ')[1].rstrip(':')
    fields={}
    for l in m[i+1:]:
        if l.startswith('#'):continue
        if not l.startswith(' '):break
        match=re.fullmatch(r'    (?:int|java.lang.String) (emeraldCost|displayName|maxUses|villagerXp) -> (\w+)',l)
        if match:fields[match[1]]=match[2]
    j=next(i for i,l in enumerate(s) if l.startswith(obf+' '))
    names={}
    for l in s[j+1:]:
        if not l.startswith('\t'):break
        a=l.strip().split()
        if len(a)==2:names[a[0]]=a[1]
    assert len(fields)==4,(mc,fields)
    lines=['public net.minecraft.world.entity.npc.VillagerTrades$EnchantBookForEmeralds','public '+target]
    for name,obf in fields.items():lines.append(f'public {target} {names[obf]} # {name}')
    p=root/f'forge-pre120/src/at/{mc}/META-INF/accesstransformer.cfg'
    p.parent.mkdir(parents=True,exist_ok=True)
    p.write_text('\n'.join(lines)+'\n')
    print(mc,lines)
