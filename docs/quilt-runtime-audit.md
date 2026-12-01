# Quilt profession-catalog compatibility audit

2026-12-01, local PC marcos, Quilt Loader 0.30.2. The upstream Modrinth API reports 22 Quilt combinations. This is a compatibility audit of the actual existing Fabric-format addon JARs, not a separate relabelled release. Each row below uses its own exact Minecraft build, the upstream version tagged for Quilt, and the original SHA-256. No GitHub Actions or CurseForge uploads were performed.

| Minecraft | Upstream Modrinth ID | Original addon SHA-256 | In-game QA |
|---|---|---|---|
| 1.20.5 | `TEg4Zwjn` | `44318debf063116c419337e2d0a6c175735a169ea7d0b3f74b654ab1da96a0e0` | passed |
| 1.20.6 | `pCRH0GhH` | `e1c531bc0c2f0c12fa2bb8b8abd9f81d19596766781503724f39958eb7ae002a` | passed |
| 1.21 | `MLsKtoqa` | `f68dbe1f4df199717d133468bf245510e811c1b0dc160406f34aea823cf9a767` | passed |
| 1.21.1 | `MLsKtoqa` | `ad15a8509a03b2e67e0e40c72eb8494230fb7fdb8b0c2cbe5d43e2ab22e10867` | passed |
| 1.21.11 | `PTZrdjTZ` | `5d16cd7fc1ec0202c75de9a8e1ff3c1180d6a63485abd7cb23713226af581988` | passed |

## Verified behavior
- Client startup, class loading and 100 title ticks; clean exit code 0.
- Disposable superflat integrated singleplayer server.
- Real farmer and librarian merchant screens; populated profession catalogue.
- Higher-tier golden carrot entry locked, novice offer recognized, exact existing offer stops cycling.
- Search for golden carrot, different profession texture-derived palettes, multiple novice enchanted books.
- Real upstream cycling request; collapsing stops cycling and sends no further requests; expanding restores catalogue.

## Outstanding
- Remaining 17 upstream Quilt combinations (including 1.20.2).
- 1.20.2 rejected at loader dependency resolution: upstream Quilt-tagged version is 1.0.7; existing addon requires 1.0.8. No dependency requirement was bypassed.
- Full coverage of exact enchantment levels, experienced-villager guard, settings reload across restarts, disabled mode, translated UI, visual review and modded profession compatibility was not tested by this probe. Do not equate core in-game QA with exhaustive validation or publish untested Quilt compatibility.
- Local logs and scripts are retained under TradeCyclingTest/quilt-runtime-b and quilt-functional-qa on marcos. The test-only probe is not part of the production artifact.

The master issue remains open. See the JSON records alongside this document.
