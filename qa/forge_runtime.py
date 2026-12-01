"""Isolated Forge client smoke test. Never touches the official launcher profiles or saves."""
import sys, os, json, shutil, hashlib, subprocess, time, urllib.request, uuid
from pathlib import Path
from zipfile import ZipFile
ROOT=Path(__file__).resolve().parents[1]
PARENT=ROOT.parent
sys.path.insert(0,str(PARENT/'runtime-audit'))
import runtime_matrix as rt
MC=sys.argv[1] if len(sys.argv)>1 else '1.20.1'
TARGET=json.loads((ROOT/'docs/forge-targets.json').read_text())[MC]
FORGE=TARGET['forge']
BASE=PARENT/'forge-runtime-audit'
INSTALL=BASE/('installation' if MC=='1.20.1' else f'installation-{MC}')
INSTANCE=BASE/'instances'/MC
for p in (INSTALL,INSTANCE):p.mkdir(parents=True,exist_ok=True)
def main():
    # A previous test worker must not be running concurrently.
    pidfile=PARENT/'runtime-audit'/'worker.pid'
    if pidfile.exists():
        pid=int(pidfile.read_text().strip())
        import ctypes
        handle=ctypes.windll.kernel32.OpenProcess(0x1000,False,pid)
        if handle:
            ctypes.windll.kernel32.CloseHandle(handle)
            raise RuntimeError(f'Previous QA worker PID {pid} still exists; do not overlap clients')
    manifest=json.loads((PARENT/'verified-forge-ports'/f'{MC}.json').read_text())
    jar=PARENT/'verified-forge-ports'/manifest['file']
    assert rt.digest(jar,'sha256')==manifest['sha256']
    java=rt.java_exe(25 if MC.startswith('26.') else 21 if MC in ('1.20.6','1.21','1.21.1','1.21.3','1.21.4','1.21.5','1.21.6','1.21.7','1.21.8','1.21.9','1.21.10','1.21.11') else 17)
    m=rt.get_json('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json')
    e=next(v for v in m['versions'] if v['id']==MC)
    versiondir=INSTALL/'versions'/MC
    basepath=rt.fetch(e['url'],versiondir/f'{MC}.json',rt.sha_from(e),rt.OFFICIAL/'versions'/MC/f'{MC}.json')
    base=json.loads(basepath.read_text())
    d=base['downloads']['client']
    client=rt.fetch(d['url'],versiondir/f'{MC}.jar',rt.sha_from(d),rt.OFFICIAL/'versions'/MC/f'{MC}.jar')
    (INSTALL/'launcher_profiles.json').write_text('{"profiles":{}}',encoding='utf-8')
    ident=f'{MC}-forge-{FORGE}'
    profilepath=INSTALL/'versions'/ident/f'{ident}.json'
    if not profilepath.exists() or not (INSTALL/'forge-install-ok.txt').exists():
        url=f'https://maven.minecraftforge.net/net/minecraftforge/forge/{MC}-{FORGE}/forge-{MC}-{FORGE}-installer.jar'
        with urllib.request.urlopen(urllib.request.Request(url+'.sha1',headers=rt.HEADER),timeout=30) as f:sha=f.read().decode().strip().split()[0]
        installer=rt.fetch(url,BASE/f'installer-{MC}.jar',{'sha1':sha})
        # Seed verified vanilla libraries to avoid unnecessary downloads.
        for lib in base['libraries']:
            d=lib.get('downloads',{}).get('artifact')
            if d and rt.allowed(lib):
                rel=d['path']
                rt.fetch(d['url'],INSTALL/'libraries'/rel,rt.sha_from(d),rt.OFFICIAL/'libraries'/rel)
        with (BASE/f'installer-{MC}.log').open('wb') as log:
            r=subprocess.run([str(java),'-jar',str(installer),'--installClient',str(INSTALL)],cwd=BASE,stdout=log,stderr=subprocess.STDOUT,timeout=240)
        if r.returncode or not profilepath.exists():raise RuntimeError('Forge installer failed; inspect installer.log')
        (INSTALL/'forge-install-ok.txt').write_text(ident)
    profile=json.loads(profilepath.read_text())
    print('Forge installation ready',ident,flush=True)
    mods=INSTANCE/'mods';mods.mkdir(exist_ok=True)
    for f in mods.glob('*.jar'):f.unlink()
    shutil.copy2(jar,mods/jar.name)
    if MC=='1.18.2':
        assert manifest['upstream_id']=='CurseForge:3669601'
        cached=PARENT/'forge-upstream'/TARGET['file']
        assert rt.digest(cached,'sha512')==TARGET['sha512']
        shutil.copy2(cached,mods/cached.name)
        seen={manifest['upstream_id']}
    else:
        upstream=rt.get_json(f'https://api.modrinth.com/v2/version/{manifest["upstream_id"]}')
        assert MC in upstream['game_versions'] and 'forge' in upstream['loaders']
        seen=set()
        def dep(v):
            if v['id'] in seen:return
            seen.add(v['id'])
            assert MC in v['game_versions'] and 'forge' in v['loaders']
            f=next(x for x in v['files'] if x.get('primary') and x['filename'].endswith('.jar'))
            cached=rt.fetch(f['url'],BASE/'dependency-cache'/v['id']/f['filename'],f.get('hashes',{}))
            shutil.copy2(cached,mods/cached.name)
            for d in v.get('dependencies',[]):
                if d['dependency_type']!='required':continue
                if d.get('version_id'):dep(rt.get_json(f'https://api.modrinth.com/v2/version/{d["version_id"]}'))
                else:raise RuntimeError('Unresolved required dependency '+str(d))
        dep(upstream)
    probe_root=ROOT if MC=='1.20.1' else ROOT/('forge-26x' if MC.startswith('26.') else 'forge-1.21.1' if MC in ('1.20.6','1.21','1.21.1') else 'forge-mid-legacy' if MC in ('1.21.3','1.21.4','1.21.5') else 'forge-mid' if MC in ('1.21.6','1.21.7','1.21.8','1.21.9','1.21.10') else 'forge-1.21.11' if MC=='1.21.11' else 'forge-pre120' if MC in ('1.18.2','1.19','1.19.1','1.19.2','1.19.3','1.19.4') else 'forge-nbt')
    shutil.copy2(probe_root/'build/libs/local-forge-runtime-probe-1.0.0.jar',mods/'local-forge-runtime-probe.jar')
    natives=INSTANCE/'natives';natives.mkdir(exist_ok=True)
    merged={}
    for l in base['libraries']+profile['libraries']:
        if not rt.allowed(l):continue
        x=l['name'].split(':');merged[tuple(x[:2]+x[3:])]=l
    cp=[]
    for l in merged.values():
        d=l.get('downloads',{}).get('artifact')
        if d:
            rel=d['path'];f=INSTALL/'libraries'/rel
            # Forge installer produces some libraries locally; their URL is empty.
            if not d.get('url'):
                if not f.exists():raise RuntimeError('Missing installer artifact '+str(f))
            else:rt.fetch(d['url'],f,rt.sha_from(d),rt.OFFICIAL/'libraries'/rel)
            cp.append(f)
        elif 'natives' not in l:
            rel=rt.maven_path(l['name']);f=INSTALL/'libraries'/rel
            if not f.exists():rt.fetch(l.get('url','https://libraries.minecraft.net/').rstrip('/')+'/'+rel,f)
            cp.append(f)
        if 'windows' in l.get('natives',{}):
            cls=l['natives']['windows'].replace(chr(36)+'{arch}','64')
            d=l.get('downloads',{}).get('classifiers',{}).get(cls)
            if d:
                f=rt.fetch(d['url'],INSTALL/'libraries'/d['path'],rt.sha_from(d),rt.OFFICIAL/'libraries'/d['path'])
                with ZipFile(f) as z:
                    for n in z.namelist():
                        if n.lower().endswith('.dll'):(natives/Path(n).name).write_bytes(z.read(n))
    assets,index=rt.asset_setup(base)
    values={'natives_directory':str(natives),'launcher_name':'TradeCyclingLocalAudit','launcher_version':'1.0','classpath':os.pathsep.join(map(str,cp)),
      'classpath_separator':os.pathsep,'library_directory':str(INSTALL/'libraries'),'version_name':ident,'version_type':'release',
      'game_directory':str(INSTANCE),'assets_root':str(assets),'assets_index_name':str(index),'game_assets':str(assets),
      'auth_player_name':'TradeAudit','auth_uuid':uuid.uuid5(uuid.NAMESPACE_DNS,'local-trade-cycling-audit').hex,
      'auth_access_token':'0','auth_session':'0','auth_xuid':'0','clientid':'0','user_type':'legacy','user_properties':'{}',
      'resolution_width':'854','resolution_height':'480'}
    def expand(v):
        for k,r in values.items():v=v.replace(chr(36)+'{'+k+'}',r)
        if chr(36)+'{' in v:raise RuntimeError('Unresolved placeholder '+v)
        return v
    jvm=rt.args_for(base['arguments']['jvm'])+rt.args_for(profile.get('arguments',{}).get('jvm',[]))
    game=rt.args_for(base['arguments']['game'])+rt.args_for(profile.get('arguments',{}).get('game',[]))
    full=['-Xms512m','-Xmx2500m']+[expand(v) for v in jvm]+[profile['mainClass']]+[expand(v) for v in game]+['--disableMultiplayer','--disableChat']
    argfile=INSTANCE/'launch.args';argfile.write_text('\n'.join(rt.quote_arg(x) for x in full),encoding='utf-8')
    (INSTANCE/'options.txt').write_text('fullscreen:false\npauseOnLostFocus:false\nrenderDistance:4\nsimulationDistance:5\n',encoding='utf-8')
    marker=INSTANCE/'runtime-probe-pass.txt';fail=INSTANCE/'runtime-probe-fail.txt'
    marker.unlink(missing_ok=True);fail.unlink(missing_ok=True)
    log=INSTANCE/'stdout.log'
    start=time.monotonic();status='timeout';detail='No probe marker'
    with log.open('wb') as out:
        p=subprocess.Popen([str(java),'@'+str(argfile)],cwd=INSTANCE,stdout=out,stderr=subprocess.STDOUT,creationflags=subprocess.CREATE_NEW_PROCESS_GROUP)
        try:
            while time.monotonic()-start<90:
                if fail.exists():status='failed';detail=fail.read_text();break
                if p.poll() is not None:status='crashed';detail='Exit '+str(p.returncode);break
                if marker.exists():
                    time.sleep(2)
                    if p.poll() is not None:status='crashed';detail='Exited after probe'
                    else:status='passed';detail=marker.read_text().strip()
                    break
                time.sleep(1)
        finally:shutdown=rt.close_process(p)
    result={**manifest,'status':status,'detail':detail,'exit_code':p.returncode,'seconds':round(time.monotonic()-start,1),'shutdown':shutdown,'log':str(log),'dependencies':sorted(seen)}
    (INSTANCE/'result.json').write_text(json.dumps(result,indent=2))
    print(json.dumps(result),flush=True)
if __name__=='__main__':main()
