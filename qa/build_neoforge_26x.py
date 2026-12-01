from pathlib import Path
import os,subprocess,sys
root=Path(__file__).resolve().parents[1]
tools=root.parent/'toolchains'
jdk=next((tools/'jdk25').glob('jdk-*'))
env=dict(os.environ,JAVA_HOME=str(jdk))
env['PATH']=str(jdk/'bin')+os.pathsep+env['PATH']
gradle=tools/'gradle-9.5.1'/'bin'/'gradle.bat'
if not gradle.exists(): gradle=next((tools/'gradle-9.5.1').rglob('gradle.bat'))
base=root/'neoforge-26x'
mc=sys.argv[1]
cmd=[str(gradle),'-p',str(base),'-Pmc='+mc,'--console=plain','--no-daemon','check','build','neoForgeProbeJar']
with (base/f'build-{mc}.log').open('wb') as log:
 p=subprocess.run(cmd,cwd=root,env=env,stdout=log,stderr=subprocess.STDOUT)
(base/f'build-{mc}.exit').write_text(str(p.returncode))
if p.returncode==0:
 print('Built',mc)
else:
 print((base/f'build-{mc}.log').read_text(errors='replace')[-6000:])
sys.exit(p.returncode)
