"""Verify the remapped release JAR without launching Minecraft."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, json, struct, sys

project = Path(__file__).resolve().parent
mc, tc = sys.argv[1:3]
jar_path = project / f"build/libs/trade-cycling-enchantment-search-fabric-{mc}-1.2.0.jar"
with ZipFile(jar_path) as jar:
    mod = json.loads(jar.read("fabric.mod.json"))
    assert mod["id"] == "trade_search_cycler" and mod["version"] == "1.2.0"
    assert mod["environment"] == "client" and mod["depends"]["minecraft"] == mc
    assert mod["depends"]["trade_cycling"] == ">=" + tc
    assert jar.read(mod["icon"]) == (project.parent / "src/main/resources/logo.png").read_bytes()
    assert json.loads(jar.read("assets/trade_search_cycler/lang/en_us.json")).keys() == json.loads(jar.read("assets/trade_search_cycler/lang/es_es.json")).keys()
    for name in jar.namelist():
        if name.endswith(".class"):
            assert struct.unpack(">H", jar.read(name)[6:8])[0] == 61
            assert not name.startswith(("net/minecraft/", "de/maxhenkel/", "net/fabricmc/"))
            assert "RegressionTests" not in name
    package = "com/doradux/tradesearchcycler/"
    mixins = json.loads(jar.read("trade_search_cycler.mixins.json"))
    assert mixins["package"] == "com.doradux.tradesearchcycler.mixin"
    assert set(mixins["client"]) == {"MinecraftScreenMixin","KeyboardSearchMixin","MerchantInteractionMixin","VanillaBookListingMixin","VanillaMapListingMixin"}
    for c in mixins["client"]:
        assert package + "mixin/" + c + ".class" in jar.namelist()
    assert mixins["refmap"] in jar.namelist()
    refs = jar.read(mixins["refmap"])
    for c in ["MerchantInteractionMixin","VanillaMapListingMixin","VanillaBookListingMixin"]:
        assert c.encode() in refs
    for c in ["TradeCatalog","TradePalette","TradeRules","MerchantContext","SearchMerchantScreen"]:
        assert package + c + ".class" in jar.namelist()
    assert b"net/minecraft/class_492" in jar.read(package+"SearchMerchantScreen.class")
    assert "trade_search_cycler.trade_locked" in json.loads(jar.read("assets/trade_search_cycler/lang/en_us.json"))
print("PASS: Fabric metadata, icon, translations, mixins, Java 17 and clean packaging")
print("SHA256:", hashlib.sha256(jar_path.read_bytes()).hexdigest())
