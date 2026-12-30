# Changelog

## 1.1.1 (Minecraft 1.21.1, Fabric)

### Added
- **Cobblemon support** (optional): wild Pokémon can drop hearts, configured in `config/bhc/cobblemon_drops.json`.
  - Drop rules per type, with all 18 types listed (chance 0 by default).
  - Extra rules for legendary, mythical, paradox and Alpha Pokémon (100% by default: legendary yellow, mythical blue, paradox green, Alpha red). They roll in addition to the type rules.
  - A player must be the attacker or be within 128 blocks.
  - Changes apply without restarting.
- **Vigor Bow**, backported from Baubley Heart Canisters 1.9.0 (NeoForge). Stored hearts add damage and speed up the draw. Sneak + right click opens its inventory.
- **Heartpulse Belts** (red, yellow, green, blue), backported from 1.9.0. Worn in the Trinkets belt slot, they boost movement speed, jump strength and step height.
- Recipes, textures, enchantment tags and English/French names for the new items.
- `config/bhc/blade.json`: Vitality Blade durability (default 0 = unbreakable) and damage per heart (default 1.0).
- `config/bhc/bow.json`: Vigor Bow durability (default 0 = unbreakable) and damage per heart (default 0.5).

### Changed
- `config/bhc/drops.json` (vanilla mobs) is now reloaded when edited, without restarting.
- Pokémon are excluded from the vanilla mob drop rules.

### Fixed
- Removing a heart colour from `drops.json` no longer causes a crash.
- The Vitality Blade now accepts all sword enchantments (it is part of the `minecraft:swords` tag).
- The Vigor Bow can be enchanted at the enchanting table even when unbreakable.
