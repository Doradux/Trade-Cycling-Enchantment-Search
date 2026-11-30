import hashlib, json, struct, tomllib, shutil
from pathlib import Path
from zipfile import ZipFile
root=Path(__file__).resolve().parent
jar=root/'build/libs/trade-cycling-enchantment-search-forge-1.20.1-1.2.0.jar'
pkg='com/doradux/tradesearchcycler/'
with ZipFile(jar) as z:
    assert z.testzip() is None
    names=set(z.namelist())
    m=tomllib.loads(z.read('META-INF/mods.toml').decode())
    assert m['mods'][0]['modId']=='trade_search_cycler' and m['mods'][0]['version']=='1.2.0'
    assert any(d['modId']=='minecraft' and d['versionRange']=='[1.20.1,1.20.2)' for d in m['dependencies']['trade_search_cycler'])
    assert any(d['modId']=='trade_cycling' and d['versionRange']=='[1.0.18,)' for d in m['dependencies']['trade_search_cycler'])
    for c in ('TradeCatalog','TradePalette','TradeRules','SearchMerchantScreen','MerchantContext','ForgeTradeListings','ClientTradeSearch'):
        assert pkg+c+'.class' in names,c
    assert b'f_35805_' in z.read(pkg+'ForgeTradeListings.class'),'map field was not reobfuscated'
    assert 'META-INF/accesstransformer.cfg' in names
    for n in names:
        if n.endswith('.class'):
            assert not n.startswith(('net/minecraft/','net/minecraftforge/','de/maxhenkel/'))
            assert 'Tests' not in n
            assert struct.unpack('>H',z.read(n)[6:8])[0]==61
    en=json.loads(z.read('assets/trade_search_cycler/lang/en_us.json'))
    es=json.loads(z.read('assets/trade_search_cycler/lang/es_es.json'))
    assert en.keys()==es.keys() and 'trade_search_cycler.trade_locked' in en
    assert z.read(m['mods'][0]['logoFile'])==(root/'src/main/resources/logo.png').read_bytes()
sha=hashlib.sha256(jar.read_bytes()).hexdigest()
dest=root.parent/'verified-forge-ports'
dest.mkdir(exist_ok=True)
shutil.copy2(jar,dest/jar.name)
out={'minecraft':'1.20.1','loader':'forge','forge_version':'47.4.22','upstream_id':'W1h55dwF','upstream_version':'1.0.18','file':jar.name,'sha256':sha,'build':'passed','runtime':'pending'}
(dest/'1.20.1.json').write_text(json.dumps(out,indent=2)+'\n')
print(json.dumps(out,indent=2))
