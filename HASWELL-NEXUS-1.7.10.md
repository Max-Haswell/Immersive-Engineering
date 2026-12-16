# Update: multi-count arc inputs in 0.8.272

After successful per-metal furnace preflight, exact untagged legacy copper and lead main inputs and additives in standard arc recipes may be replaced by local old/Nexus alternatives even when the original count is greater than one. A separate required count is retained for each alternative; main inputs must still fit in one input slot, while additive allocations may mix old and Nexus stacks. Time, RF/t, output and ordering remain unchanged. NEI sees alternatives with the original quantities. Tagged, oversized, custom and unsupported entries are skipped; no global Ore Dictionary is modified. The integration remains incomplete and old items remain visible in NEI. Tests use stubs, not an actual game.

---

# Update: arc furnace overlapping additives in 0.8.271

Arc recipes now allocate overlapping additive choices completely rather than greedily; the furnace recomputes and consumes the per-slot plan used by the same allocation policy. This helps local old/Nexus ingredient alternatives coexist with exact requirements without losing recipe cost. Exact multi-count arc additives still are not broadened to Nexus alternatives, and synchronization and NEI hiding remain incomplete. Tests use stubs and do not establish safety of arbitrary mod callbacks.

---

# Update: mixer inputs in 0.8.270

After the corresponding per-metal furnace preflight succeeds, registered mixer recipes with exact untagged legacy copper or lead ore/ingot stacks accept the matching Nexus stack as an additional local alternative. The recipe object and order, ingredient quantities (including mixed original/Nexus inputs), fluids and energy remain unchanged. Ore dictionary ingredients, tagged inputs and other metals are untouched. NEI receives detached alternative stacks with the original ingredient count. This is still a partial startup synchronization: late/custom recipes and other acquisition paths remain unaudited, old items stay visible in NEI, and the tests use stubs rather than an actual modpack.

---

# Update: multi-count blueprint and Forge ingredient alternatives in 0.8.269

After successful per-metal preflight, exact untagged direct blueprint ingredients of up to 64 units can be expanded into repeated one-unit old/Nexus alternatives, bounded to 64 total input entries. Mixed original and Nexus stacks retain the exact recipe cost; repeated alternatives are grouped for the formatted blueprint display. Larger or unsafe inputs are left unchanged. Explicit local alternative lists in exact Forge shaped and shapeless ore recipes are also extended, while live OreDictionary lists, tagged or unsafe entries and unknown subclasses remain untouched. These changes do not establish full synchronization: old items remain visible in NEI, and tests use stubs rather than an actual game.

---

# Update: additional crafting handlers in 0.8.255

Exact vanilla shaped recipes are adapted only when their NBT-copy flag can be inspected and is false. Shaped recipes that copy ingredient NBT, recipes where reflection is unavailable and unknown subclasses remain unchanged. The exact IE `RecipeShapedArrayList` class is also synchronized in place without changing its priority or class. Old exact ingredients remain alternatives, and dynamic press support for the known recipe classes is retained. These adapters still depend on per-metal furnace preflight; testing uses stubs, not an actual Nexus pack. Other dynamic/custom/late recipes and NEI gating remain incomplete.

---

# Update: IE arc recycling in 0.8.254

After successful per-metal furnace preflight, the dynamically calculated full-ingot outputs of IE's own `ArcRecyclingRecipe` are mapped to the corresponding Nexus copper or lead ingot. The original count and fractional nugget calculation are retained; tagged, oversized and other metadata are left unchanged. Without Nexus or for a metal that failed preflight the original stack is returned. This does not alter custom recycling subclasses or Nexus's recipe managers and does not prove all dynamic or late recipes are synchronized; legacy items stay visible in NEI. Tests use stubs, not a real modpack.

---

# Update: additional synchronization in 0.8.252

When Nexus is detected and the per-metal furnace preflight succeeds, standard crusher, coke oven, blast furnace, bottling, squeezer and fermenter recipes are adapted in their existing order. Secondary outputs, chances, energy, time and fluids are retained. Standard blueprint outputs and single-unit direct ingredients, exact cloche outputs, and exact vanilla shapeless recipes are also adapted. Direct ingredient stacks larger than one are not broadened where lists consume one. Tagged conversions, unsupported mappings and custom subclasses are skipped. Vanilla shaped recipes are skipped because they can copy input NBT into the output, unlike ordinary Forge ore recipes.

This remains **partial**: dynamic recycling, custom and late-registered recipes, several multi-count inputs, world generation and other acquisition paths are not fully synchronized. NEI items remain visible. Tests use stubs, not a real Forge/Nexus game. The next section describes the previous release.

---

# Update: partial synchronization in 0.8.251

With `haswellnexus` detected and the required Nexus copper/lead ore and ingot Ore Dictionary entries validated, the existing load-complete audit now attempts actual synchronization. This is a **partial integration**, not completion of the original task:

- The vanilla furnace is migrated per metal only after preflight. Old IE ore and dust inputs keep their existing counts and XP; a Nexus ore input is added with the same result/count/XP when no conflicting recipe exists. Existing Nexus smelting results or XP conflicts, tagged target outputs and unsupported metadata cause that metal's migration to be skipped. Other Nexus or third-party machine recipe managers are not edited.
- Only for a metal whose furnace migration succeeds, exact `ShapedOreRecipe` and `ShapelessOreRecipe` instances have target outputs replaced in place; direct IE ore/ingot inputs gain exact Nexus alternatives while retaining old inputs. Forge ore recipe class/priority is preserved. Vanilla, custom and subclassed recipes remain unchanged.
- Standard `ArcFurnaceRecipe` outputs and slag are mapped, and direct single-item source inputs/additives accept Nexus alternatives. Counts, energy, time, special type and other inputs are retained. Custom subclasses, multi-count direct inputs and dynamic recycling are not fully migrated.
- Fixed `MetalPressRecipe` outputs and exact source inputs are adapted without changing mold keys, priority, energy or input size. Dynamic press fallback still depends on the underlying crafting registry and is not exhaustively synchronized.
- IE's cached preference for the four mapped Ore Dictionary keys is redirected only if the previous preference is an exact legacy IE stack; other mod preferences are not overridden. Excavator mineral chances are recalculated. No global Ore Dictionary registration is removed.
- Old items remain visible in NEI: there is no proof that every vanilla/custom/dynamic crafting or machine handler has been synchronized. The original requirement that no legacy recipe outputs remain is therefore **not yet met**.

Tests cover optional detection and these adapters with stubs, including conflicting furnace XP, preserved counts, energy/slag, exact metadata and unmodified non-target items. Real Forge/Nexus interaction, recipes registered after IE's load-complete callback and actual gameplay are unverified. Back up worlds. Startup audit counts are captured before synchronization, so they are not a post-sync completeness check.

---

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

### Динамическая добыча и явные списки рецептов (0.8.258)
Экскаватор дополнительно переводит вычисленный выход жилы в Nexus только для
безопасных точных вариантов меди и свинца, после успешной проверки печи для
соответствующего металла. Шансы, истощение, другие металлы и добываемые на
пути обычные блоки не меняются. Списки рецептов `RecipeShapedArrayList` с
явными локальными вариантами дополнены Nexus-эквивалентами; живые списки
OreDictionary не копируются и не изменяются. Неизвестные рецепты и небезопасные
стаки пропускаются. Без Nexus поведение прежнее. NEI не скрывает старые
варианты, полная синхронизация по-прежнему не подтверждена; проверено на
заглушках, не в игре.

### Локальные списки входов (0.8.263)
Адаптеры стандартных машин, дуговой печи, пресса и чертежей теперь добавляют
Nexus-варианты в копии ограниченных локальных списков ингредиентов. Исходный
список и список Ore Dictionary не изменяются; ссылки на живые списки Ore
Dictionary сохраняются. Копия локального списка не отслеживает поздние правки
исходного списка сторонним кодом. Классы-наследники рецептов, нестандартные
списки и небезопасные варианты пропускаются; полная синхронизация не доказана,
поэтому старые варианты в NEI не скрываются. Без Nexus адаптеры не запускаются.
