import urllib.request
from pathlib import Path
suffix='/net/minecraftforge/forge/1.20.1-47.4.22/forge-1.20.1-47.4.22-installer.jar'
for root in ('https://maven.minecraftforge.net','https://files.minecraftforge.net/maven'):
    for end in ('.sha1',''):
        u=root+suffix+end
        try:
            with urllib.request.urlopen(urllib.request.Request(u,headers={'User-Agent':'Doradux-TradeCycling-runtime-audit/1.0'}),timeout=15) as f:
                print(u,f.status,f.headers.get('Content-Length'),f.read(64) if end else 'JAR available')
        except Exception as e: print(u,repr(e))
print('Local installer copies:')
for root in (Path.home()/'.gradle/caches',Path.home()/'TradeCyclingTest'):
    for f in root.rglob('forge-1.20.1-47.4.22-installer.jar'):print(f)
