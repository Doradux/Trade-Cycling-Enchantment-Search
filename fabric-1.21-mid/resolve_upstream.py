"""Resolve pinned upstream versions and confirm loader/Minecraft metadata without launching Minecraft."""
import json, sys, urllib.request, urllib.parse
mc = sys.argv[1]
targets = {"1.21.3":["1.21.3-1.0.15","aYrM4NZY"],"1.21.4":["1.21.4-1.0.20","Qi9Krhbc"],"1.21.5":["1.21.5-1.0.20","tZFQXmUX"],"1.21.6":["1.21.6-1.0.19","vRzvpr9S"],"1.21.7":["1.21.7-1.0.19","dRyLEQiG"],"1.21.8":["1.21.8-1.0.20","OEQWLuja"],"1.21.9":["1.21.9-1.0.19","8gUJobPK"],"1.21.10":["1.21.10-1.0.20","U95L1wcI"]}
version, expected_id = targets[mc]
params = urllib.parse.urlencode({"loaders": json.dumps(["fabric"]), "game_versions": json.dumps([mc])})
req = urllib.request.Request("https://api.modrinth.com/v2/project/qpPoAL6m/version?" + params, headers={"User-Agent": "Doradux/Trade-Cycling-Enchantment-Search CI (GitHub)"})
with urllib.request.urlopen(req, timeout=30) as resp:
    versions = json.load(resp)
matches = [v for v in versions if v["version_number"] == "fabric-" + version and mc in v["game_versions"] and "fabric" in v["loaders"] and (not expected_id or v["id"] == expected_id)]
assert len(matches) == 1, (mc, version, expected_id, len(matches))
v = matches[0]
print(f"Verified upstream {v['version_number']} {v['id']} for Minecraft {mc}", file=sys.stderr)
print(v["id"])
