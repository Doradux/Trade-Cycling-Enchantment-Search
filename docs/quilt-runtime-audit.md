# Quilt profession-catalog compatibility audit

2026-12-01, local PC marcos, Quilt Loader 0.30.2. The upstream Modrinth API reports 22 Quilt combinations. All 22 passed the core in-game merchant QA in a disposable integrated singleplayer world. Each row uses its exact Minecraft build and upstream version tagged for Quilt; every tested addon SHA-256 was independently matched to its original file.

Nineteen existing Fabric-format artifacts (including five corrected 26.x hotfix candidates) were reused unchanged because Quilt genuinely loads and runs them. Three new independent builds, `1.2.1-quilt` for 1.20.1, 1.20.2 and 1.20.4, were compiled against the older official Quilt-tagged upstream 1.0.7. All three passed clean Gradle builds, 488 layout/cycle + 180 trade-rule checks, upstream SHA-512 comparison, metadata, classes and refmap verification before in-game testing. No binary was relabelled.

| Minecraft | Upstream Modrinth ID | Exact addon SHA-256 | In-game QA | Artifact |
|---|---|---|---|---|
| 1.19.2 | `Hcju6Vth` | `0853ef692439df3704fcdedc4cfae0f31fc1c5283e30cc04e06ef66e5170f7c4` | passed | 1.2.0 Fabric-format |
| 1.20.1 | `9Vwmj6aI` | `13fb78ec8db0a82ded223fa4fd8a8615f5b773ca7924207c6b7ce0ce7d41e93d` | passed | 1.2.1-quilt |
| 1.20.2 | `zwealt1L` | `32cf4a4f77858233700fddb5c45bdfd6fec7d9228f4b99afae4029576c3d0145` | passed | 1.2.1-quilt |
| 1.20.4 | `fmvZUa2M` | `80e78f0acb6336695463d4df9e7434b4fd6dda8163a893a34de9608bc6d4a534` | passed | 1.2.1-quilt |
| 1.20.5 | `TEg4Zwjn` | `44318debf063116c419337e2d0a6c175735a169ea7d0b3f74b654ab1da96a0e0` | passed | 1.2.0 Fabric-format |
| 1.20.6 | `pCRH0GhH` | `e1c531bc0c2f0c12fa2bb8b8abd9f81d19596766781503724f39958eb7ae002a` | passed | 1.2.0 Fabric-format |
| 1.21 | `MLsKtoqa` | `f68dbe1f4df199717d133468bf245510e811c1b0dc160406f34aea823cf9a767` | passed | 1.2.0 Fabric-format |
| 1.21.1 | `MLsKtoqa` | `ad15a8509a03b2e67e0e40c72eb8494230fb7fdb8b0c2cbe5d43e2ab22e10867` | passed | 1.2.0 Fabric-format |
| 1.21.3 | `aYrM4NZY` | `88725fe5ee865bf083b24b520373a8490c0d0ee2edf3c8171fba7e04bba66d29` | passed | 1.2.0 Fabric-format |
| 1.21.4 | `Qi9Krhbc` | `c78de661222ae7cfb83a7f642b37366706d8e5fb4375dece95dfa5c129ecda99` | passed | 1.2.0 Fabric-format |
| 1.21.5 | `tZFQXmUX` | `07461b691e76c2d21c65e1a7552c14b0ae1fe2c807f4944a5f34e32d1dde3163` | passed | 1.2.0 Fabric-format |
| 1.21.6 | `vRzvpr9S` | `8899aac7f2ef859dce75ac7c6d19d2feff097af1f4ee82fa899b3dbcb6361ffe` | passed | 1.2.0 Fabric-format |
| 1.21.7 | `dRyLEQiG` | `0ad243d7c2eed589a1da6c57c73192529e5ec454912871e564333c44deb61b2e` | passed | 1.2.0 Fabric-format |
| 1.21.8 | `OEQWLuja` | `c1c7a21708d29790ae2d112d817adfa46fbff12f23a35461914c4e6c8a962a49` | passed | 1.2.0 Fabric-format |
| 1.21.9 | `8gUJobPK` | `b8dc6dd1bfc27504c730bad5177b8bf230e715c8804c11ecf95eb083030100af` | passed | 1.2.0 Fabric-format |
| 1.21.10 | `U95L1wcI` | `026b19bc4381795d3a74bf7e76928e778d69239bafef534aa22e7f790255494b` | passed | 1.2.0 Fabric-format |
| 1.21.11 | `PTZrdjTZ` | `5d16cd7fc1ec0202c75de9a8e1ff3c1180d6a63485abd7cb23713226af581988` | passed | 1.2.0 Fabric-format |
| 26.1 | `xWYUI8bE` | `64e73d17ffe6858907138cfe2349a3126874efae08b3a570bdbc9ca98f21ba65` | passed | 1.2.0 hotfix |
| 26.1.1 | `xWYUI8bE` | `9236bf80029126af346033283bacd2df2d3c526cdb4325286d128ec7346d0cbc` | passed | 1.2.0 hotfix |
| 26.1.2 | `xWYUI8bE` | `b8b90409be6528708b35ec04529bd44d7c907cfbb237f7591d844eda3c76a454` | passed | 1.2.0 hotfix |
| 26.2 | `TtF324s9` | `7f231c9253e8a7aab66410cde6082483111223ab20790e2bf144692b161ae03c` | passed | 1.2.0 hotfix |
| 26.3 | `FKbMeHEw` | `60131cf1790b8f51f4b7c4e9cb634a006dd98678d32aa9c68ffee80bd8269b9d` | passed | 1.2.0 hotfix |

## Verified behavior
- Client startup, class loading and 100 title ticks; clean exit code 0.
- Disposable superflat integrated singleplayer server.
- Real farmer and librarian merchant screens; populated profession catalogue.
- Higher-tier golden carrot entry locked, novice offer recognized, exact existing offer stops cycling.
- Search for golden carrot, different profession texture-derived palettes, multiple novice enchanted books.
- Real upstream cycling request; collapsing stops cycling and sends no further requests; expanding restores catalogue.

## Reproducible legacy builds
From this repository, with JDK 17 installed, run `gradlew -p quilt-legacy -Pmc=1.20.1 clean build` (or 1.20.2/1.20.4). Each target uses a pinned Modrinth version ID. The three dedicated artifacts are independent of the normal Fabric build. The local verification script checks the exact upstream file in Gradle's cache against Modrinth, then checks the artifact. The script also stages the verified JAR in the prepared local QA directory layout on marcos; use that layout when running the verifier.

## Silent QA
The last 17 runs used master/music volume 0 and a test-only MouseHandler mixin that cancels grab/release; interactions were internal rather than simulated physical clicks. The production JARs do not include the probe or the mixin. Window focus is not guaranteed by this change.

## Prior failures and limitations
- The original 1.20.2 build refused to load with the official Quilt-tagged 1.0.7 dependency; the new 1.2.1-quilt artifacts address that using a clean compile against 1.0.7. The earlier failure record is retained.
- 26.1 originally failed when the stale pre-hotfix JAR was accidentally selected. All five final 26.x results use the corrected candidate SHA-256s from the existing Fabric hotfix.
- Local logs include non-fatal offline Realms/authentication messages on some modern clients and the invalid simulation-distance setting in the first five runs; the last 17 use a valid setting. Inspect per-target JSON for error messages.
- Full coverage of exact enchantment levels, experienced-villager guard, settings reload across restarts, disabled mode, translated UI, visual review and modded profession compatibility was not tested by this probe. Core in-game QA is not exhaustive validation.
- Local logs and scripts are retained under TradeCyclingTest/quilt-runtime-b and quilt-functional-qa on marcos. No CurseForge uploads or remote CI compilation were performed.

The master issue remains open for the overall multi-loader programme.
