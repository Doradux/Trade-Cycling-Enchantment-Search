"""Verify the NeoForge addon without starting the game."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, json, struct, tomllib

project = Path(__file__).resolve().parent
jar_path = project / "build/libs/trade-cycling-enchantment-search-neoforge-1.21.1-1.2.0.jar"
with ZipFile(jar_path) as jar:
    metadata = tomllib.loads(jar.read("META-INF/neoforge.mods.toml").decode())
    mod = metadata["mods"][0]
    assert mod["modId"] == "trade_search_cycler" and mod["version"] == "1.2.0"
    assert jar.read(mod["logoFile"]) == (project.parent / "src/main/resources/logo.png").read_bytes()
    assert json.loads(jar.read("assets/trade_search_cycler/lang/en_us.json")).keys() == json.loads(jar.read("assets/trade_search_cycler/lang/es_es.json")).keys()
    for name in jar.namelist():
        if name.endswith(".class"):
            assert struct.unpack(">H", jar.read(name)[6:8])[0] == 65
            assert not name.startswith(("net/minecraft/", "de/maxhenkel/", "net/neoforged/"))
            assert "RegressionTests" not in name
print("PASS: NeoForge metadata, icon, translations, Java 21 and clean packaging")
print("SHA256:", hashlib.sha256(jar_path.read_bytes()).hexdigest())
