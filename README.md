# Trade Cycling: Enchantment Search

Find the enchanted book you want without manually rerolling trades over and over.

An addon for **Trade Cycling** that lets you search for an enchantment, select its exact level, and automatically cycle villager offers until a matching book appears.

## Features

* **Searchable book catalogue:** Search by enchantment name, registry ID, or mod name.
* **Vanilla and modded enchantments:** Lists enchantments that allow villager trading, respecting restrictions exposed through their tradeability checks.
* **Real item previews:** Displays enchanted book items with their enchantment data, allowing compatible resource packs and book texture mods to customize their appearance.
* **Left-side search panel:** Matches the height of the villager trading interface, with pagination and mouse-wheel navigation.
* **Automatic stopping:** Stops when the selected enchantment and level appear. You can also stop the search manually.
* **Collapsible search panel:** Use the −/+ button at any GUI scale; collapsing stops automatic cycling and restores centered trading. Narrow screens start collapsed.
* **Client settings:** Disable the GUI or choose to start collapsed. On Forge, open Mods → Trade Cycling: Enchantment Search → Config. On Fabric, use the optional Mod Menu config screen, or set `enabled=false` / `startCollapsed=true` in `config/trade_search_cycler.properties` while the game is closed. Settings are local.
* **English and Spanish translations.**

## How to Use

1. Open a villager that supports Trade Cycling and has not been traded with.
2. Leave the trade input slots empty.
3. Search for an enchanted book.
4. Click a result to search for that exact enchantment level.
5. Wait for a matching offer, or click **Stop** to end the search.

Hover over a book to view its tooltip. Hover over the status panel to see the selected target and details about the current search state.

Typing in the search field captures inventory shortcuts, so pressing **E** will not close the trading screen.

## Building from Source

Requires Java 17:

```bash
# Windows
.\gradlew.bat build

# Linux / macOS
./gradlew build
```

The Forge 1.20.1 JAR will be generated in `build/libs/`.

For Fabric 1.20.1, run `./gradlew -p fabric-1.20.1 build` (Windows: `gradlew.bat -p fabric-1.20.1 build`). Its remapped JAR is generated in `fabric-1.20.1/build/libs/`. Use Trade Cycling 1.20.1-1.0.18 or newer for the same loader. Quilt is a potential compatibility target, not runtime-tested.

## Profession-aware catalogue (migration branch)

The new catalogue is being ported from the manually tested Fabric 1.20.1 prototype. It lists local profession-specific trades, identifies the earliest known unlock tier, locks higher or unknown tiers and villagers with experience, and keeps exact enchantment search for librarians. The palette is sampled at runtime from the profession's job-site textures; missing data falls back to a neutral palette. Server-only or dynamic mod trades may not be fully discoverable on the client.

- Fabric: 28/28 upstream targets compiled, packaged and startup-tested. Fabric 1.20.1 was additionally tested manually by the user. For the 26.x builds use the corrected [Fabric hotfix prerelease](https://github.com/Doradux/Trade-Cycling-Enchantment-Search/releases/tag/v1.2.0-profession-fabric-26x-hotfix).
- Forge: 27/27 upstream targets compiled and passed functional integrated-world QA with the exact production JARs. See [the runtime audit](docs/forge-runtime-audit.json) and [pinned upstream dependencies](docs/forge-targets.json). Forge 1.20.6 requires loader 50.0.8 because of upstream Trade Cycling network API incompatibility with later loaders. Other Forge loader builds were not exhaustively tested.
- NeoForge and Quilt: profession-catalogue migration pending. Quilt support must be verified separately even when the dependency lists both Fabric and Quilt.

Forge QA covers startup, farmer and librarian catalogues, higher-tier locks, exact offer matching, upstream cycling, collapse/expand, workstation palettes and clean shutdown. The isolated test world generator now uses superflat for faster execution. Tests do not establish exhaustive compatibility with every modded trade factory, resource pack or multiplayer server. Forge candidate JARs are validated locally; a separate release has not yet been published.

Download the Fabric profession-catalogue candidates from [the separate Fabric prerelease](https://github.com/Doradux/Trade-Cycling-Enchantment-Search/releases/tag/v1.2.0-profession-fabric). The JAR metadata remains 1.2.0; do not install it alongside an older JAR of this addon. See issue #3 for the complete migration matrix.

## Previously published releases

- Forge: 1.20.1, 1.21.1, 1.21.11
- Fabric: 1.20.1, 1.20.2, 1.20.4, 1.20.5, 1.20.6, 1.21, 1.21.1, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3
- NeoForge: 1.21.1, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3

The previously published releases listed here predate the profession-catalogue migration. See the migration status above for the newer runtime-tested candidates. Use the exact JAR for your Minecraft version and loader from [GitHub Releases](https://github.com/Doradux/Trade-Cycling-Enchantment-Search/releases). Other targets are tracked in [issue #3](https://github.com/Doradux/Trade-Cycling-Enchantment-Search/issues/3).

Build commands (Java 17 for 1.20.1–1.20.4; Java 21 for 1.20.5–1.21.11; Java 25 for 26.x):

```bash
bash gradlew -p fabric-legacy -Pmc=1.20.2 clean build
bash gradlew -p fabric-legacy -Pmc=1.20.4 clean build
bash gradlew -p fabric-components -Pmc=1.20.5 clean build
bash gradlew -p fabric-components -Pmc=1.20.6 clean build
# Requires Gradle 9.5.1 for Loom 1.17.21:
gradle -p fabric-1.21.1 -Pmc=1.21 clean build
gradle -p fabric-1.21.1 -Pmc=1.21.1 clean build
gradle -p fabric-1.21.11 clean build
bash gradlew -p neoforge-1.21.1 clean build
bash gradlew -p forge-1.21.1 clean build
# Java 21, Gradle 9.2.1:
gradle -p neoforge-1.21.11 clean build
# Gradle 9.5.1 for Forge 1.21.11:
gradle -p forge-1.21.11 clean build
# Java 25, Gradle 9.5.1 (each target built separately):
for mc in 26.1 26.1.1 26.1.2 26.2 26.3; do
  gradle -p fabric-26x -Pmc="$mc" clean build
  gradle -p neoforge-26x -Pmc="$mc" clean build
done
```

GitHub Actions builds each supported target and runs the regression checks without launching Minecraft.

***

**Created by Doradux.**

Requires [Trade Cycling](https://www.curseforge.com/minecraft/mc-mods/trade-cycling) by **henkelmax**.
