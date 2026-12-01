"""Audit the current Forge candidates against their actual runtime reports."""
import hashlib
import json
from pathlib import Path

root = Path(__file__).resolve().parents[1]
targets = json.loads((root / "docs/forge-targets.json").read_text())
verified = root.parent / "verified-forge-ports"
instances = root.parent / "forge-runtime-audit" / "instances"
passed = []
pending = []
for mc in sorted(targets, key=lambda x: tuple(map(int, x.split(".")))):
    manifest = verified / f"{mc}.json"
    result = instances / mc / "result.json"
    if not manifest.exists() or not result.exists():
        pending.append(mc)
        continue
    m = json.loads(manifest.read_text())
    r = json.loads(result.read_text())
    digest = hashlib.sha256((verified / m["file"]).read_bytes()).hexdigest()
    if (m["sha256"] == digest == r["sha256"]
            and r["status"] == "passed" and r["exit_code"] == 0
            and m["forge_version"] == targets[mc]["forge"]
            and "Cycle request sent through real upstream connection" in r["detail"]
            and "Librarian has distinct novice enchanted books" in r["detail"]):
        passed.append({"minecraft": mc, "forge": m["forge_version"], "sha256": digest, "seconds": r["seconds"]})
    else:
        pending.append(mc)
report = {"total": len(targets), "passed": passed, "pending": pending}
print(json.dumps(report, indent=2))
(root / "docs/forge-runtime-audit.json").write_text(json.dumps(report, indent=2) + "\n")
