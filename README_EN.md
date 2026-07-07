# CommandHelper

A Fabric client-side mod for Minecraft 1.21.4 that provides intelligent autocomplete suggestions for NBT and Data Component structures within command braces `{}`.

## Features

**The Problem**
In vanilla Minecraft, when using commands like `/give`, `/summon`, `/setblock`:
- ✅ Parameters inside square brackets `[]` have autocomplete
- ❌ NBT/Data Components inside curly braces `{}` have **no autocomplete at all**

**What This Mod Provides**
- ✨ **Smart Key Suggestions**: Automatically shows available keys inside `{}` (e.g., `custom_name:`, `enchantments:`)
- 🔄 **Value Type Hints**: After selecting a key, suggests the appropriate value type symbol (`"`, `{`, `[`)
- 📚 **Recursive Nesting Support**: Works with multi-level nested structures (e.g., `{enchantments:{levels:{...}}}`)
- 🎯 **Dynamic Data Sources**:
  - `/give` command: Reads all Data Component types from game registry
  - `/summon` command: Dynamically creates entities and analyzes their NBT structure
  - `/setblock` command: Analyzes block entity NBT structure

## Usage Examples

### `/give` Command (Data Components)
```
/give @p diamond{
                 ^ Press Tab: minecraft:custom_name:, minecraft:enchantments:, ...

/give @p diamond{minecraft:custom_name:
                                       ^ Press Tab: " (string type)

/give @p stick{minecraft:enchantments:{levels:{
                                               ^ Press Tab: minecraft:sharpness:, minecraft:protection:, ...
```

### `/summon` Command (NBT)
```
/summon zombie ~ ~ ~ {
                     ^ Press Tab: CustomName:, NoAI:, Health:, Passengers:, ...

/summon zombie ~ ~ ~ {Passengers:[{
                                   ^ Press Tab: nested entity NBT keys
```

### `/setblock` Command (Block Entity NBT)
```
/setblock ~ ~ ~ chest{
                     ^ Press Tab: Items:, Lock:, CustomName:, ...
```

## Compatibility

- **Minecraft Version**: 1.21.4
- **Mod Loader**: Fabric Loader 0.16.9+
- **Environment**: Client-side only (server installation not required)
- **Java Version**: Java 21

## Installation

1. Ensure [Fabric Loader](https://fabricmc.net/use/) is installed
2. Download the mod `.jar` file
3. Place it in your `.minecraft/mods` folder
4. Launch the game

## Technical Implementation

### Data Format Accuracy
- `/give` command uses 1.20.5+ **Data Component system** (e.g., `minecraft:custom_name`)
- `/summon` and `/setblock` use traditional **NBT format** (e.g., `CustomName`)
- All key names are dynamically fetched from game registries, no hardcoding

### Performance Optimization
- Caches entity/block entity NBT structures after first query
- Uses LRU strategy to manage cache (max 100 entries)
- Asynchronous loading, doesn't block game main thread

### Implementation Approach
Intercepts `CommandSuggestions.updateCommandInfo()` method via Mixin, detects if cursor is inside braces, and dynamically generates suggestion list.

## Acknowledgments

Special thanks to **beizi** for providing valuable inspiration for this mod.

## License

This project is open source under the MIT License.

## Author

- **bentianjia** ([GitHub: bentianjia-0721](https://github.com/bentianjia-0721))

## Feedback & Contributions

If you encounter issues or have feature suggestions, feel free to submit an Issue on GitHub.
