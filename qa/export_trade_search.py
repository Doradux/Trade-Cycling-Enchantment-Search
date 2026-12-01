"""Export verified production JARs under the new public filename without modifying their bytes."""
from pathlib import Path
import hashlib, json, shutil

repo = Path(__file__).resolve().parents[1]
root = repo.parent
out = root / "curseforge-trade-search"
def read(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))
def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()
rows = []
sources = []
forge = read(repo / "docs/forge-runtime-audit.json")
assert forge["total"] == len(forge["passed"]) == 27 and not forge["pending"]
for row in forge["passed"]:
    mc = row["minecraft"]
    m = read(root / "verified-forge-ports" / f"{mc}.json")
    r = read(root / "forge-runtime-audit" / "instances" / mc / "result.json")
    src = root / "verified-forge-ports" / m["file"]
    assert r["status"] == "passed" and r["exit_code"] == 0
    assert digest(src) == m["sha256"] == r["sha256"] == row["sha256"]
    sources.append(("forge", mc, src, row["sha256"], "functional", row["forge"]))
fabric = read(root / "runtime-audit" / "candidate-manifest.json")
assert len(fabric) == 28
for mc, m in fabric.items():
    r = read(root / "runtime-audit" / "results" / f"{mc}.json")
    assert r["status"] == "passed" and r["exit_code"] == 0
    assert r["addon_sha256"] == m["sha256"]
    folder = "runtime-audit/candidates" if mc.startswith("26.") else "verified-profession-ports"
    src = root / folder / m["file"]
    assert digest(src) == m["sha256"], src
    sources.append(("fabric", mc, src, m["sha256"], "startup", r["loader"]))
assert len(sources) == 55
for loader, mc, src, sha, qa, loader_version in sources:
    name = f"trade-cycling-trade-search-{loader}-{mc}-1.2.0.jar"
    dest = out / loader / name
    dest.parent.mkdir(parents=True, exist_ok=True)
    if dest.exists():
        assert digest(dest) == sha, f"Existing file differs: {dest}"
    else:
        shutil.copy2(src, dest)
    assert digest(dest) == sha
    rows.append(dict(loader=loader, minecraft=mc, file=f"{loader}/{name}", sha256=sha, qa=qa, tested_loader=loader_version))
assert {p.relative_to(out).as_posix() for p in out.rglob("*.jar")} == {r["file"] for r in rows}
(out / "manifest.json").write_text(json.dumps(rows, indent=2) + "\n", encoding="utf-8")
(out / "SHA256SUMS.txt").write_text("".join(f"{r['sha256']}  {r['file']}\n" for r in rows), encoding="utf-8")
print("55/55 exact verified JARs exported; Forge 27, Fabric 28 (5 corrected 26.x)")
print(out)
