"""Verify the remapped release JAR without launching Minecraft."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, json, struct, sys
mc = sys.argv[1] if len(sys.argv) > 1 else '1.21.10'

project = Path(__file__).resolve().parent
jar_path = project / f"build/libs/trade-cycling-enchantment-search-fabric-{mc}-1.2.0.jar"
with ZipFile(jar_path) as jar:
    mod = json.loads(jar.read("fabric.mod.json"))
    assert mod["id"] == "trade_search_cycler" and mod["version"] == "1.2.0"
    assert mod["environment"] == "client" and mod["depends"]["minecraft"] == mc
    tc = sys.argv[2]
    assert mod["depends"]["trade_cycling"] == ">=" + tc
    for cls in ("SearchMerchantScreen", "BookCatalog", "CycleGate", "SearchLayout", "KeyboardSearchMixin", "MinecraftScreenMixin", "PlatformCycling", "ClientConfig", "ModMenuIntegration"):
        assert f"com/doradux/tradesearchcycler/{cls}.class" in jar.namelist()
    screen = jar.read("com/doradux/tradesearchcycler/SearchMerchantScreen.class")
    assert b"net/minecraft/class_492" in screen, "Expected intermediary merchant-screen mapping"
    assert jar.read(mod["icon"]) == (project.parent / "src/main/resources/logo.png").read_bytes()
    assert json.loads(jar.read("assets/trade_search_cycler/lang/en_us.json")).keys() == json.loads(jar.read("assets/trade_search_cycler/lang/es_es.json")).keys()
    for name in jar.namelist():
        if name.endswith(".class"):
            assert struct.unpack(">H", jar.read(name)[6:8])[0] == 65
            assert not name.startswith(("net/minecraft/", "de/maxhenkel/", "net/fabricmc/"))
            assert "RegressionTests" not in name
    assert "trade_search_cycler.mixins.json" in jar.namelist()
print("PASS: Fabric metadata, icon, translations, mixins, Java 21 and clean packaging")
print("SHA256:", hashlib.sha256(jar_path.read_bytes()).hexdigest())
