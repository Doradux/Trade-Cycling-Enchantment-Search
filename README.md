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
* **Client settings:** In Mods → Trade Cycling: Enchantment Search → Config, disable the GUI entirely or choose to start collapsed. Settings are saved locally; no server changes needed.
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

The reobfuscated JAR will be generated in `build/libs/`.

***

**Created by Doradux.**

Requires [Trade Cycling](https://www.curseforge.com/minecraft/mc-mods/trade-cycling) by **henkelmax**.
