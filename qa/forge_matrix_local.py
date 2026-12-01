"""Single-run local build and functional QA for modern Forge targets.
Sequential by design; no schedules, publication, or remote CI."""
from pathlib import Path
import sys, os, json, subprocess, hashlib
root=Path(__file__).resolve().parents[1]
parent=root.parent
toolchains=parent/'toolchains'
jdk25=toolchains/'jdk25/jdk-25.0.5.1+2'
jdk21=toolchains/'jdk21/jdk-21.0.13.1+2'
gradle=toolchains/'gradle-9.5.1/bin/gradle.bat'
logs=parent/'forge-runtime-audit'/'matrix-build-logs';logs.mkdir(parents=True,exist_ok=True)
targets=json.loads((root/'docs/forge-targets.json').read_text())
def module(mc):
    if mc.startswith('26.'): return 'forge-26x'
    if mc in ('1.21.3','1.21.4','1.21.5'): return 'forge-mid-legacy'
    if mc in ('1.21.6','1.21.7','1.21.8','1.21.9','1.21.10'): return 'forge-mid'
    raise ValueError(f'Unsupported target: {mc}')
def run(args, log, env=None):
    with log.open('wb') as f:
        subprocess.run(args,cwd=root,env=env,stdout=f,stderr=subprocess.STDOUT,check=True)
def main():
    if len(sys.argv)<2: raise SystemExit('Specify targets explicitly')
    for mc in sys.argv[1:]:
        mod=module(mc); assert mc in targets
        env=os.environ.copy();env['JAVA_HOME']=str(jdk25)
        print(f'{mc}: BUILD',flush=True)
        run([str(gradle),'-p',mod,'-Pmc='+mc,'-Porg.gradle.java.installations.paths='+str(jdk21)+','+str(jdk25),'clean','build','forgeProbeJar','--no-daemon','--console=plain'],logs/f'{mc}-build.log',env)
        b=(logs/f'{mc}-build.log').read_text(errors='replace')
        assert 'BUILD SUCCESSFUL' in b and 'PASS: 488 layout and cycle regression checks' in b and 'PASS: 180 trade level and catalogue merge checks' in b
        print(f'{mc}: VERIFY',flush=True)
        for script in ('verify_cached_upstream.py','verify_forge_nbt.py'):
            run([sys.executable,str(root/'qa'/script),mc],logs/f'{mc}-{script}.log')
        result=parent/'forge-runtime-audit'/'instances'/mc/'result.json'
        result.unlink(missing_ok=True)
        print(f'{mc}: RUNTIME',flush=True)
        run([sys.executable,str(root/'qa/forge_runtime.py'),mc],logs/f'{mc}-runtime.log')
        m=json.loads((parent/'verified-forge-ports'/f'{mc}.json').read_text())
        r=json.loads(result.read_text())
        jar=parent/'verified-forge-ports'/m['file']
        assert hashlib.sha256(jar.read_bytes()).hexdigest()==r['sha256']==m['sha256']
        assert r['status']=='passed' and r['exit_code']==0, r.get('detail')
        for marker in ('Superflat world generator verified','Golden carrot locked at higher tier','Cycle request sent through real upstream connection','Librarian has distinct novice enchanted books','Profession workstation palette differs'):
            assert marker in r['detail'],marker
        print(f'{mc}: PASS {r["seconds"]}s SHA256={r["sha256"]}',flush=True)
        subprocess.run([sys.executable,str(root/'qa/audit_forge_runtime.py')],cwd=root,stdout=subprocess.DEVNULL,check=True)
if __name__=='__main__':main()
