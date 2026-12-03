# Trade Cycling: Trade Search

**Find the villager trade you want — not just enchanted books — without manually rerolling offers.**

Trade Search (formerly Enchantment Search) is an addon for [Trade Cycling](https://www.curseforge.com/minecraft/mc-mods/trade-cycling) that adds a searchable, profession-aware trade catalogue to the villager trading screen. Select a target item or an exact enchantment level, and the addon automatically cycles eligible offers until a match appears.

[**Download on CurseForge**](https://www.curseforge.com/minecraft/mc-mods/trade-cycling-trade-search)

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
3. Download the matching Trade Search JAR from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/trade-cycling-trade-search).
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

All public downloads are available through [Trade Cycling: Trade Search on CurseForge](https://www.curseforge.com/minecraft/mc-mods/trade-cycling-trade-search).

See the [Files page](https://www.curseforge.com/minecraft/mc-mods/trade-cycling-trade-search/files) for available Minecraft versions, supported mod loaders and release notes. Choose the file matching your Minecraft version and loader.

## Credits and license

Created by **Doradux**. Requires **Trade Cycling** by **henkelmax**.

Licensed under the [MIT License](LICENSE).
