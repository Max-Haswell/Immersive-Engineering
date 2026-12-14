# Haswell Nexus integration: preliminary audit, not active

Version 0.8.250 does **not** replace recipes, synchronize machine outputs, change Ore Dictionary priorities, hide NEI entries or change world generation. It only adds exact stack mapping and a read-only startup audit. Full integration requested by the user remains unfinished. No Nexus API, jar or mandatory dependency is linked.

## Exact scope

| Source | Target |
| --- | --- |
| `ImmersiveEngineering:ore` metadata 0 | `haswellnexus:ore_copper` metadata 0 |
| `ImmersiveEngineering:ore` metadata 2 | `haswellnexus:ore_lead` metadata 0 |
| `ImmersiveEngineering:metal` metadata 0 | `haswellnexus:ingot` metadata 0 |
| `ImmersiveEngineering:metal` metadata 2 | `haswellnexus:ingot` metadata 2 |

The old ingot registry name and metadata are established by `ItemIEBase` registration and the `IEContent.itemMetal` subtype array. No tin, uranium, dust, nugget, plate, block or other metadata is mapped. The mapper is not wired into recipes. It detects tagged source stacks as unresolved, rejects converting them rather than discarding NBT, and preserves count for safe candidates.

## Startup diagnostic

Only when FML reports `haswellnexus`, load-complete performs registry and Ore Dictionary checks and reads static output references from crafting, furnace, excavator mineral caches, crusher (including secondary outputs), arc furnace (including slag), metal press, coke oven, blast furnace, bottling machine, blueprints, squeezer, fermenter and registered cloche recipes. No input or output is modified. It logs the count of detected legacy output stacks, stacks unsafe to map, and unreadable crafting recipes. Those are counts of references, not proof of recipe ownership or distinct recipes. The diagnostic uses no Nexus Java classes. Missing registrations disable the diagnostic without changing registries.

This is explicitly **not** a complete audit: Forge and other mods may add or change recipes later in load-complete, recycling is generated on server start, dynamically computed/custom crafting and machine outputs need special handling, and IE worldgen and block drops are outside the static recipe lists. Mixer/refinery primarily output fluids but external add-ons and scripted handlers also need a compatibility audit. A zero diagnostic count must never be treated as permission to hide an item.

## Findings relevant to completion

- Furnace inputs include old ore metadata 0/2 and IE dust metadata 10/12. They currently output old ingots with 0.3/0.7 XP; furnace XP is associated with output stacks, so conflicting Nexus-stack experience registrations require explicit safe handling.
- `IERecipes.addTwoWayStorageRecipe` creates old ingots from both nuggets and storage blocks; packing also uses exact old ingot inputs. Adding duplicate recipes alone would leave old outputs and can affect priority.
- IE arc ore/dust recipes are generated in post-init from `arcOutputModifier`; crusher generally outputs IE dust, which is then smelted. Preserve existing energy, time, slag and secondary output chances when synchronizing.
- `PortedPressPackingRecipes` registers fixed pack/unpack recipes, while `DynamicPressPacking` derives recipes from supported crafting classes. Wrapping recipes indiscriminately can disable the fallback and affect NEI/recycling analysis.
- Excavator mineral results are cached by `IEApi` and recalculated; replacement must preserve per-mineral chances. Arc recycling recipes are profiled later at server startup and can yield variable outputs.
- Ordinary IE ore generation and existing world blocks still produce/contain source ore. Do not remove Ore Dictionary entries or hide old metadata until every relevant handler and acquisition path is verified.
- Nexus's own load-complete crafting-priority logic can change its supported global crafting recipes independently; ordering and cross-mod interactions need testing without modifying Nexus's private machine handlers.

Future implementation must include both no-Nexus and installed-Nexus integration tests, including old inputs, all relevant machine outputs and safe NEI gating. The current tests exercise mapping and the read-only diagnostic with stubs only; they do not establish runtime compatibility with a real Nexus modpack.
