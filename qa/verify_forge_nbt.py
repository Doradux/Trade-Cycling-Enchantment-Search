import hashlib, json, struct, tomllib, shutil,sys
from pathlib import Path
from zipfile import ZipFile
root=Path(__file__).resolve().parents[1]
mc=sys.argv[1]
t=json.loads((root/'docs/forge-targets.json').read_text())[mc]
modern=mc.startswith('26.') or mc in ('1.20.6','1.21','1.21.1','1.21.3','1.21.4','1.21.5','1.21.6','1.21.7','1.21.8','1.21.9','1.21.10','1.21.11')
module='forge-26x' if mc.startswith('26.') else 'forge-mid-legacy' if mc in ('1.21.3','1.21.4','1.21.5') else 'forge-mid' if mc in ('1.21.6','1.21.7','1.21.8','1.21.9','1.21.10') else 'forge-1.21.11' if mc=='1.21.11' else 'forge-1.21.1' if modern else 'forge-pre120' if mc in ('1.18.2','1.19','1.19.1','1.19.2','1.19.3','1.19.4') else 'forge-nbt'
jar=root/module/'build/libs'/f'trade-cycling-enchantment-search-forge-{mc}-1.2.0.jar'
upstream=root.parent/'forge-upstream'/t['file']
assert hashlib.sha512(upstream.read_bytes()).hexdigest()==t['sha512']
pkg='com/doradux/tradesearchcycler/'
with ZipFile(jar) as z:
    assert z.testzip() is None
    names=set(z.namelist())
    m=tomllib.loads(z.read('META-INF/mods.toml').decode())
    assert m['mods'][0]['modId']=='trade_search_cycler' and m['mods'][0]['version']=='1.2.0'
    d={x['modId']:x['versionRange'] for x in m['dependencies']['trade_search_cycler']}
    assert d['minecraft']==f'[{mc}]' and d['forge']==('[50.0.8]' if mc=='1.20.6' else '[61.2.4,62)' if mc=='1.21.11' else f"[{t['forge']},)") and d['trade_cycling']==f"[{t['upstream_version']},)"
    for c in ('TradeCatalog','TradePalette','TradeRules','SearchMerchantScreen','MerchantContext','TradeDataReader' if mc.startswith('26.') else 'ForgeTradeListings','ClientTradeSearch'):
        assert pkg+c+'.class' in names,c
    if mc.startswith('26.'):
        assert b'net/minecraftforge/fml/ModList' in z.read(pkg+'TradeDataReader.class')
    elif modern:
        assert b'emeraldCost' in z.read(pkg+'ForgeTradeListings.class')
    else:
        assert b'f_35805_' in z.read(pkg+'ForgeTradeListings.class'),'map field was not reobfuscated'
        assert z.read('META-INF/accesstransformer.cfg')==(root/f'{module}/src/at/{mc}/META-INF/accesstransformer.cfg').read_bytes()
    for n in names:
        if n.endswith('.class'):
            assert not n.startswith(('net/minecraft/','net/minecraftforge/','de/maxhenkel/'))
            assert 'Tests' not in n
            assert struct.unpack('>H',z.read(n)[6:8])[0]==(69 if mc.startswith('26.') else 65 if modern else 61)
    en=json.loads(z.read('assets/trade_search_cycler/lang/en_us.json'))
    es=json.loads(z.read('assets/trade_search_cycler/lang/es_es.json'))
    assert en.keys()==es.keys() and 'trade_search_cycler.trade_locked' in en
    assert z.read(m['mods'][0]['logoFile'])==(root/'src/main/resources/logo.png').read_bytes()
sha=hashlib.sha256(jar.read_bytes()).hexdigest()
dest=root.parent/'verified-forge-ports';dest.mkdir(exist_ok=True)
shutil.copy2(jar,dest/jar.name)
out={'minecraft':mc,'loader':'forge','forge_version':t['forge'],'upstream_id':t['upstream_id'],'upstream_version':t['upstream_version'],'file':jar.name,'sha256':sha,'build':'passed','runtime':'pending'}
(dest/f'{mc}.json').write_text(json.dumps(out,indent=2)+'\n')
print(json.dumps(out,indent=2))
