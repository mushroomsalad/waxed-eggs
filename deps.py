"""Fetch exact official build dependencies; no game binaries are included in source."""
import concurrent.futures
import hashlib
import json
from pathlib import Path
from urllib.request import urlopen
from zipfile import ZipFile

root=Path(__file__).resolve().parent
version=json.loads((root/'res'/'fabric.mod.json').read_text())['depends']['minecraft']
p=root/'deps'
p.mkdir(exist_ok=True)
def get(url,timeout=60):
    return urlopen(url,timeout=timeout).read()
def save(target,data,sha=None):
    if sha:
        assert hashlib.sha1(data).hexdigest()==sha, f"SHA1 mismatch: {target}"
    target.write_bytes(data)
def game():
    manifest=json.loads(get('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'))
    v=next(x for x in manifest['versions'] if x['id']==version)
    b=get(v['url']); save(p/'info.json',b,v.get('sha1'))
    info=json.loads(b)
    d=info['downloads']['server']
    if not (p/'server.jar').exists():
        save(p/'server.jar',get(d['url'],120),d['sha1'])
    assert hashlib.sha1((p/'server.jar').read_bytes()).hexdigest()==d['sha1']
    with ZipFile(p/'server.jar') as z:
        for n in z.namelist():
            if n.startswith('META-INF/libraries/') and n.endswith('.jar'):
                dest=p/n; assert dest.resolve().is_relative_to(p.resolve())
                dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(z.read(n))
        (p/'game.jar').write_bytes(z.read(f'META-INF/versions/{version}/server-{version}.jar'))
    print('Verified target server and extracted official libraries')
def fabric():
    b=get('https://meta.fabricmc.net/v2/versions/loader/'+version); save(p/'loaders.json',b)
    x=next(i for i in json.loads(b) if i['loader']['version']=='0.20.1')
    libs=x['launcherMeta']['libraries']['common']+[dict(name=x['loader']['maven'])]
    (p/'lib').mkdir(exist_ok=True)
    def fetch(l):
        g,a,v=l['name'].split(':');fn=f'{a}-{v}.jar'
        url='https://maven.fabricmc.net/'+g.replace('.','/')+'/'+a+'/'+v+'/'+fn
        data=get(url);h=l.get('sha256')
        assert not h or hashlib.sha256(data).hexdigest()==h
        (p/'lib'/fn).write_bytes(data)
    with concurrent.futures.ThreadPoolExecutor(5) as pool: list(pool.map(fetch,libs))
    print('Resolved official Fabric Loader libraries')
with concurrent.futures.ThreadPoolExecutor(2) as pool:
    jobs=[pool.submit(game),pool.submit(fabric)]
    for j in jobs:j.result()

# Exact Fabric API modules used by the test harness and creative tab API.
def api():
    name="fabric-api-0.170.1+26.4.1.jar"
    data=get("https://cdn.modrinth.com/data/P7dR8mSH/versions/PBs6hru1/"+name.replace("+","%2B"))
    assert hashlib.sha512(data).hexdigest()=="376b56e67cd1fba6d07580b5fe905e7a8ae9b624aa19ea5014cee05e077c72153f50a03b6c23dc8f3f28069c86418260149201a787eb21a7aed4c07852d0f5f4", "Fabric API checksum mismatch"
    save(p/name,data)
    (p/"lib").mkdir(exist_ok=True)
    mods=root/"test/run/mods";mods.mkdir(parents=True,exist_ok=True)
    with ZipFile(p/name) as z:
        for n in z.namelist():
            if n.endswith(".jar") and any(q in n for q in ("fabric-api-base-","fabric-creative-tab-api-v1-","fabric-resource-loader-v1-")):
                filename=Path(n).name
                (p/"lib"/filename).write_bytes(z.read(n))
                (mods/filename).write_bytes(z.read(n))
    print("Verified Fabric API and extracted its three required modules")
api()
