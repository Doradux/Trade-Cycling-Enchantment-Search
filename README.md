# Trade Cycling: Trade Search

**Find the villager trade you want — not just enchanted books — without manually rerolling offers.**

Trade Search (formerly Enchantment Search) is an addon for [Trade Cycling](https://www.curseforge.com/minecraft/mc-mods/trade-cycling) that adds a searchable, profession-aware trade catalogue to the villager trading screen. Select a target item or an exact enchantment level, and the addon automatically cycles eligible offers until a match appears.

## Features

- **Profession-aware trade catalogue:** Browse the buying and selling offers associated with the villager's profession, from farmers and librarians to armorers, toolsmiths and more.
- **Search beyond enchanted books:** Find food, tools, equipment, materials and other tradeable items, including emerald exchanges.
- **Exact enchantment search:** Librarians still support searching by enchantment name, registry ID or mod name, with exact enchantment levels and tradeability restrictions.
- **Real item previews:** See item icons and tooltips, including enchanted book data for compatible resource packs.
- **Villager level locks:** Higher-tier trades are shown with grayscale lock indicators and tooltips until the required villager level is reached.
- **Automatic trade cycling:** Select an eligible target, track attempts and stop automatically when a matching offer appears. You can also stop manually.
- **Profession-themed interface:** The catalogue adapts its colors to the villager's profession.
- **Collapsible search panel:** Hide or reopen the panel using the −/+ control. Collapsing stops automatic cycling and restores the centered trading screen.
- **Client settings:** Disable the search GUI entirely or start with it collapsed. Settings are local to each player.
- **English and Spanish translations.**

## Installation

1. Install the mod loader for your Minecraft version.
2. Install [Trade Cycling](https://www.curseforge.com/minecraft/mc-mods/trade-cycling) and its required dependencies for the same Minecraft version and loader.
3. Download the matching Trade Search JAR from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/trade-cycling-enchantment-search) or [GitHub Releases](../../releases).
4. Place the JAR in your client’s `mods` folder. Remove any older Enchantment Search / Trade Search addon JAR first; do not install both.

## How to use

1. Open a villager's trading screen. Automatic rerolling requires a villager that Trade Cycling can cycle (normally one you have not traded with).
2. Leave the trade input slots empty.
3. Browse the profession catalogue or type the item or enchantment you want into the search field.
4. Select an available result to start cycling. For enchanted books, select the exact enchantment level.
5. The search stops when the target appears; click **Stop** to cancel at any time.

Hover over an item to see its tooltip, or over the status panel for details about the current search. The search field captures inventory shortcuts so typing **E** does not close the screen.

Locked higher-level trades are informational: the addon does not bypass villager progression or Trade Cycling's reroll restrictions. Server-only and custom modded trade catalogues may be incomplete.

## Configuration

Use the −/+ button to collapse or expand the panel. You can also disable the GUI entirely or start collapsed through the loader's config screen where available. On Fabric, the optional Mod Menu integration provides access to settings on supported builds. Alternatively, on builds using `config/trade_search_cycler.properties`, set `enabled=false` or `startCollapsed=true` while the game is closed.

## Downloads and compatibility

The profession-aware update is being rolled out across Fabric, Forge, NeoForge and Quilt. Always check the release notes for your exact Minecraft version and loader; older releases with the same internal version may still contain only the original book search.

| Loader | Profession-aware downloads and status |
| --- | --- |
| Fabric | [28-target profession catalogue](../../releases/tag/v1.2.0-profession-fabric); for 26.x use the [corrected hotfix](../../releases/tag/v1.2.0-profession-fabric-26x-hotfix) instead. |
| Forge | [Releases](../../releases) and [profession port source](../../tree/ports/profession-forge). Check individual downloads for catalogue availability. |
| NeoForge | [Releases](../../releases) and [profession port source](../../tree/ports/profession-neoforge). Check individual downloads for catalogue availability. |
| Quilt | [Compatibility release and download instructions](../../releases/tag/v1.2.1-quilt-legacy), including links to the compatible Fabric-format builds. |

**Testing status:** build/package checks and in-game testing are not interchangeable. The Fabric 26.x hotfix has passed client startup checks; Quilt's compatibility release documents core in-game checks across 22 targets, with expanded QA still pending. Consult the release-specific notes and [port tracking issue #3](../../issues/3) for remaining work. Not every build has completed full runtime testing.

## Building from Source

The following commands build the original 1.20.1 targets on the main branch (Java 17). The profession-aware ports are developed on the loader-specific branches linked above and `ports/profession-catalog`:

```bash
# Windows
.\gradlew.bat build

# Linux / macOS
./gradlew build
```

The Forge 1.20.1 JAR will be generated in `build/libs/`.

For Fabric 1.20.1, run `./gradlew -p fabric-1.20.1 build` (Windows: `gradlew.bat -p fabric-1.20.1 build`). Its remapped JAR is generated in `fabric-1.20.1/build/libs/`. Use Trade Cycling 1.20.1-1.0.18 or newer for the same loader.

Additional main-branch build commands (Java 17 for 1.20.1–1.20.4; Java 21 for 1.20.5–1.21.11; Java 25 for 26.x):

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

These commands describe the main-branch layout; profession-port branches may use different build matrices. CI regression checks do not replace in-game testing.

## Credits and license

Created by **Doradux**. Requires **Trade Cycling** by **henkelmax**.

Licensed under the [MIT License](LICENSE).
