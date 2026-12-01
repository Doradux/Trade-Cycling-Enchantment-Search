"""Verify the NeoForge addon without starting the game."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, json, struct, tomllib, sys
mc = sys.argv[1]
loader_version = sys.argv[2]
tc = '1.0.23+26.1.2' if mc.startswith('26.1') else '1.0.23+' + mc

project = Path(__file__).resolve().parent
jar_path = project / f"build/libs/trade-cycling-enchantment-search-neoforge-{mc}-1.2.0.jar"
with ZipFile(jar_path) as jar:
    metadata = tomllib.loads(jar.read("META-INF/neoforge.mods.toml").decode())
    mod = metadata["mods"][0]
    assert mod["modId"] == "trade_search_cycler" and mod["version"] == "1.2.0"
    deps = {d["modId"]: d for d in metadata["dependencies"]["trade_search_cycler"]}
    assert deps["minecraft"]["versionRange"] == f"[{mc}]"
    assert deps["trade_cycling"]["versionRange"] == f"[{tc},)"
    assert deps["neoforge"]["versionRange"] == f"[{loader_version},)"
    for cls in ("PlatformScreen", "SearchMerchantScreen", "BookCatalog", "TradeCatalog", "TradePalette", "MerchantContext", "TradeRules", "TradeDataReader", "PlatformTradeData", "CycleGate", "SearchLayout", "ClientTradeSearch", "TradeSearchCycler", "PlatformCycling", "ClientConfig"):
        assert f"com/doradux/tradesearchcycler/{cls}.class" in jar.namelist()
    assert b"net/minecraft/client/gui/screens/inventory/MerchantScreen" in jar.read("com/doradux/tradesearchcycler/SearchMerchantScreen.class")
    assert jar.read(mod["logoFile"]) == (project.parent / "src/main/resources/logo.png").read_bytes()
    assert json.loads(jar.read("assets/trade_search_cycler/lang/en_us.json")).keys() == json.loads(jar.read("assets/trade_search_cycler/lang/es_es.json")).keys()
    for name in jar.namelist():
        if name.endswith(".class"):
            assert struct.unpack(">H", jar.read(name)[6:8])[0] == 69
            assert not name.startswith(("net/minecraft/", "de/maxhenkel/", "net/neoforged/"))
            assert "RegressionTests" not in name
print("PASS: NeoForge metadata, icon, translations, Java 25 and clean packaging")
print("SHA256:", hashlib.sha256(jar_path.read_bytes()).hexdigest())
