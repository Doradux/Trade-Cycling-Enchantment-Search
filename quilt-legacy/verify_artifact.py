"""Verify new legacy Quilt JAR, exact upstream bytes, and package; never launch Minecraft."""
import hashlib,json,os,re,struct,sys,urllib.request,shutil
from pathlib import Path
from zipfile import ZipFile
MC=sys.argv[1]
UPSTREAM={'1.20.1':'9Vwmj6aI','1.20.2':'zwealt1L','1.20.4':'fmvZUa2M'}
PROJECT=Path(__file__).resolve().parent
REPO=PROJECT.parent
ROOT=REPO.parent
VERSION='1.2.1-quilt'
jar_path=PROJECT/'build/libs'/f'trade-cycling-enchantment-search-quilt-{MC}-{VERSION}.jar'
def digest(path,algorithm='sha256'):return hashlib.new(algorithm,path.read_bytes()).hexdigest()
with ZipFile(jar_path) as jar:
    mod=json.loads(jar.read('fabric.mod.json'))
    assert mod['id']=='trade_search_cycler' and mod['version']==VERSION
    assert mod['environment']=='client' and mod['depends']['minecraft']==MC
    assert mod['depends']['trade_cycling'] in (MC+'-1.0.7','>='+MC+'-1.0.7')
    assert jar.read(mod['icon'])==(REPO/'src/main/resources/logo.png').read_bytes()
    assert json.loads(jar.read('assets/trade_search_cycler/lang/en_us.json')).keys()==json.loads(jar.read('assets/trade_search_cycler/lang/es_es.json')).keys()
    names=jar.namelist()
    for name in names:
        if name.endswith('.class'):
            assert struct.unpack('>H',jar.read(name)[6:8])[0]==61
            assert not name.startswith(('net/minecraft/','de/maxhenkel/','net/fabricmc/'))
            assert 'RegressionTests' not in name
    for name in ('TradeCatalog','SearchMerchantScreen','TradeRules','BookCatalog','ClientConfig','MerchantContext','TradePalette'):
        assert f'com/doradux/tradesearchcycler/{name}.class' in names
    for f in mod['mixins']:
        mix=json.loads(jar.read(f))
        if mix.get('refmap'):assert mix['refmap'] in names
        for cls in mix.get('client',[])+mix.get('mixins',[]):
            assert (mix['package']+'.'+cls).replace('.','/')+'.class' in names
        print('MIXIN',f,'refmap',mix.get('refmap'),flush=True)
    # Ensure no named Minecraft bytecode slipped into the remapped production package.
    assert b'net/minecraft/class_' in jar.read('com/doradux/tradesearchcycler/SearchMerchantScreen.class')
upstream=UPSTREAM[MC]
request=urllib.request.Request('https://api.modrinth.com/v2/version/'+upstream,headers={'User-Agent':'Doradux-Quilt-QA/1.0'})
with urllib.request.urlopen(request,timeout=30) as f:remote=json.load(f)
assert MC in remote['game_versions'] and 'quilt' in remote['loaders']
file=next(x for x in remote['files'] if x.get('primary') and x['filename'].endswith('.jar'))
instance=ROOT/'quilt-runtime-b'/'instances'/MC
upstream_file=instance/'mods'/file['filename']
assert digest(upstream_file,'sha512')==file['hashes']['sha512']
gradle_cache=Path(os.environ.get('GRADLE_USER_HOME',str(Path.home()/'.gradle')))/'caches/modules-2/files-2.1/maven.modrinth/qpPoAL6m'/upstream
matches=[p for p in gradle_cache.rglob('*.jar') if digest(p,'sha512')==file['hashes']['sha512']]
assert matches, f'Exact upstream jar not found in Gradle cache: {gradle_cache}'
record={'minecraft':MC,'version':VERSION,'file':jar_path.name,'sha256':digest(jar_path),'upstream_id':upstream,'upstream_sha512':file['hashes']['sha512'],'upstream_requirement':mod['depends']['trade_cycling'],'metadata_and_class_checks':'passed','clean_build_regression':'see build log'}
out=ROOT/'verified-quilt-ports';out.mkdir(exist_ok=True)
shutil.copy2(jar_path,out/jar_path.name)
(out/f'{MC}.json').write_text(json.dumps(record,indent=2)+'\n',encoding='utf-8')
# Only modify this dedicated test instance. Keep the original Fabric releases untouched.
for p in (instance/'mods').glob('trade-cycling-enchantment-search-*.jar'):p.unlink()
shutil.copy2(jar_path,instance/'mods'/jar_path.name)
resultfile=ROOT/'quilt-runtime-b'/'results'/f'{MC}.json'
result=json.loads(resultfile.read_text())
assert result['upstream']==upstream
result.update(status='prepared',stage='setup-only',addon_sha256=record['sha256'],addon_file=jar_path.name)
resultfile.write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
print('VERIFIED',json.dumps(record),flush=True)
