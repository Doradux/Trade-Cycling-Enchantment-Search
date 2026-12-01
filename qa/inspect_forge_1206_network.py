import urllib.request,xml.etree.ElementTree as ET,subprocess
from pathlib import Path
from zipfile import ZipFile
root=Path(__file__).resolve().parents[1].parent/'forge-upstream'/'forge-loader-api';root.mkdir(exist_ok=True)
base='https://maven.minecraftforge.net/net/minecraftforge/forge'
def get(url):
    with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':'Doradux-port-audit'}),timeout=30) as f:return f.read()
versions=[v.text for v in ET.fromstring(get(base+'/maven-metadata.xml')).findall('.//version') if v.text.startswith('1.20.6-')]
versions.sort(key=lambda v:tuple(map(int,v.split('-')[1].split('.'))))
print('Available',versions)
chosen=[v for v in versions if v.startswith('1.20.6-50.0.') and int(v.split('.')[-1]) in (5,6,7,8,9,10)]
for v in dict.fromkeys(chosen):
    jar=root/f'forge-{v}-universal.jar'
    try:
        if not jar.exists():jar.write_bytes(get(f'{base}/{v}/{jar.name}'))
        r=subprocess.run(['javap','-p','-classpath',str(jar),'net.minecraftforge.event.network.CustomPayloadEvent$Context'],capture_output=True,text=True)
        print(v,r.returncode,[line.strip() for line in r.stdout.splitlines() if 'getDirection' in line or 'getSender' in line])
    except Exception as e:print(v,repr(e))
