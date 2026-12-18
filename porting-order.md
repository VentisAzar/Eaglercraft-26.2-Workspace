# Eaglercraft 26.2 Mod Porting Roadmap & Order (`porting-order.md`)

This document establishes the strategic, dependency-aware porting roadmap for all 80 mods decompiled from `Files-for-porting/`.

Eaglercraft 26.2 compiles Java to **WebAssembly Garbage Collection (WasmGC) via TeaVM**. Because standard dynamic Fabric mod loading (runtime bytecode injection/ASM/Mixins at launch) is not supported in TeaVM ahead-of-time (AOT) environments, mods must be **merged directly into the source tree (`game/` and `platform-teavm/`) or compiled as static subprojects**.

---

## Porting Strategy Overview

```mermaid
flowchart TD
    P0["Phase 0: Pure Datapacks & Asset Packs\n(Zero Java code - Immediate Drop-in)"]
    P1["Phase 1: Fabric Hooks & Essential Foundation APIs\n(Fabric API subsets, Config Libs, Color & Struct APIs)"]
    P2["Phase 2: Worldgen & Biome Generation Pipeline\n(Lithostitched, TerraBlender, GlitchCore)"]
    P3["Phase 3: High-Value Content & Worldgen Mods\n(Terralith, Tectonic, Biomes O' Plenty, Naturalist)"]
    P4["Phase 4: Gameplay & Quality-of-Life (QoL)\n(AppleSkin, Clumps, Bridges, Sit, Sound Overhauls)"]
    P5["Phase 5: High-Complexity & UI Systems\n(JEI, GeckoLib, Controller/Controlify)"]
    P6["Phase 6: Web & Browser Optimization Overhauls\n(Culling, C2ME/Threading adaptation, Sodium evaluation)"]

    P0 --> P1
    P1 --> P2
    P2 --> P3
    P1 --> P4
    P3 --> P5
    P4 --> P5
    P5 --> P6
```

---

## Phase 0: Pure Datapacks & Asset Packs (21 Mods — Immediate)
*These mods contain 0 lines of Java code. They consist entirely of vanilla JSON datapacks (worldgen features, structures, loot tables, biomes) and assets (textures, models). They can be ported immediately by copying their `data/` and `assets/` into `game/src/main/resources/`.*

| Mod / Pack Name | Type | Notes |
|---|---|---|
| **ATi Structures V1.4.7** | Structure Datapack | Worldgen structures |
| **Continents_26.2_v1.1.14** | Worldgen Datapack | Continents & noise config |
| **Explorify v1.6.6.mod** | Structure Datapack | Dungeons & overworld ruins |
| **Geophilic v3.7.mod** | Worldgen Datapack | Vanilla biome enhancement |
| **HopoBetterUnderwaterRuins-[26.2]-1.2.8** | Structure Datapack | Ocean ruin structures |
| **ImprovedPillagerOutpost-v7** | Structure Datapack | Outpost variants |
| **Incendium_26.2_v5.5.1** | Nether Datapack | Nether biomes and structures |
| **MoogsEndStructures-universal-1.21-2.1.1** | Structure Datapack | End dimension structures |
| **MoogsNetherStructures-universal-1.21-3.1.1** | Structure Datapack | Nether structures |
| **MoogsVoyagerStructures-universal-1.21-5.1.3** | Structure Datapack | Overland structures |
| **Structory_26.2_v1.3.7** | Structure Datapack | Atmospheric structures |
| **Structory_Towers_26.2_v1.0.17** | Structure Datapack | Tower structures |
| **[Fabric]CTOV-26-2-4.1.1** | Village Datapack | ChoiceTheorem's Overhauled Village |
| **dungeons-and-taverns-desert-temple-overhaul-v2.1** | Structure Datapack | Desert temple overhaul |
| **dungeons-and-taverns-pillager-outpost-overhaul-v3.3** | Structure Datapack | Pillager outpost overhaul |
| **dungeons-and-taverns-stronghold-overhaul-v2.4.0** | Structure Datapack | Stronghold revamp |
| **dungeons-and-taverns-woodland-mansion-overhaul-2.1** | Structure Datapack | Woodland mansion overhaul |
| **lithosphere-1.9** | Worldgen Datapack | Underground & stone generation |
| **subsurface-1.0.5** | Worldgen Datapack | Cave generation improvements |
| **t_and_t-fabric-neoforge-1.13.11 (Towns & Towers)** | Structure Datapack | Villages and outposts overhaul |
| **trek-B0.6.2** | Datapack & Textures | Trail & structure datapack |

---

## Phase 1: Core Foundation & Configuration Libraries
*Before any Java-based content or feature mods can run, their base dependencies (event busses, registry helpers, and config systems) must exist in the game classpath.*

### 1.1 Fabric API Subsets (`decompiled_mods/fabric-api-0.161.0+26.2`)
*Do not port the entirety of Fabric API at once. Only port the specific API modules requested by target mods:*
- `fabric-resource-loader-v0 / v1`: Essential for loading mod assets and datapacks.
- `fabric-lifecycle-events-v1`: Server/client tick and initialization callbacks.
- `fabric-events-interaction-v0`: Block/entity use and attack hooks.
- `fabric-item-api-v1` / `fabric-object-builder-api-v1`: Custom items and blocks.
- `fabric-biome-api-v1`: Biome injection and modification.
- `fabric-networking-api-v1`: Custom packet channels (bridge to Eaglercraft net channels).

### 1.2 Configuration Libraries
*Many content and client mods depend on these to initialize without throwing `ClassNotFoundException`.*
1. **MidnightLib** (`midnightlib-fabric-1.10.0+26.2`):
   - Smallest config lib (14 Java files).
   - Prerequisite for `cullleaves` and `Terrain Slabs`.
2. **Cloth Config** (`cloth-config-26.2.155`):
   - Pure UI/config screen system (324 Java files, 0 mixins).
   - Prerequisite for `moreculling`, `cinderscapes`.
3. **ForgeConfigAPIPort** (`ForgeConfigAPIPort-v26.2.1-mc26.2.x-Fabric`):
   - 48 Java files.
   - Prerequisite for `sit`, `snowundertrees`.
4. **mezz_config** (`mezz_config-26.2-fabric-0.7.1`):
   - 159 Java files.
   - Strict prerequisite for `jei`.
5. **YetAnotherConfigLib (YACL)** (`yet_another_config_lib_v3-3.9.7+26.2-fabric`):
   - 239 Java files + Kotlin shim. Prerequisite for `sounds`, `zoomify`, `controlify`.

### 1.3 Utility & Helper Libraries
1. **Prism** (`Prism-26.2-fabric-1.1.2`): Color calculation utilities (17 files). Required by `legendarytooltips`.
2. **Iceberg** (`Iceberg-26.2-fabric-1.4.2.2`): Render and event helper library (150 files). Required by `legendarytooltips`.
3. **MRU** (`mru-1.0.45+26.2-fabric`): Math & sound utilities (49 files). Required by `sounds`.
4. **CristelLib** (`cristellib-fabric-26.2-3.1.13`): Runtime structure config & datapack helper (78 files).

---

## Phase 2: World Generation Engines
*World generation logic in Eaglercraft runs in both the singleplayer server worker and client. These libraries modify how biomes and chunk generation stitch together.*

1. **Lithostitched** (`lithostitched-1.8.0-fabric-26.2`):
   - 326 Java files.
   - Core foundation for `Terralith`, `Tectonic`, and `Abridged`.
   - Modifies vanilla chunk generator and biome surface rules.
2. **TerraBlender** (`TerraBlender-fabric-26.2-26.2.0.0.2`):
   - 61 Java files.
   - Prerequisite for `Biomes O' Plenty` and `Nyctophobia`.
   - Handles multi-noise region injection for overworld & nether.
3. **GlitchCore** (`GlitchCore-fabric-26.2-26.2.0.0.0`):
   - 52 Java files.
   - Cross-loader abstraction required by `Biomes O' Plenty`.
4. **MoogsStructureLib** (`MoogsStructureLib-fabric-26.2-3.4.2`):
   - 118 Java files.
   - Code companion for Moog's structure generation.

---

## Phase 3: Major Content & Biome Mods
*With Phase 1 & 2 in place, massive worldgen and biome content can be ported.*

1. **Terralith** (`Terralith_26.2_v2.6.4`):
   - 9 Java files (mostly datapack with a light code hook into Lithostitched).
   - High visual impact, standard vanilla blocks.
2. **Tectonic** (`tectonic-3.0.28-fabric-26.2`):
   - 37 Java files.
   - Underground rivers, mountain shaping, terrain density modifications.
3. **Abridged** (`abridged-2.0.2-fabric-26.2`):
   - 11 Java files.
   - River bridge structure generation.
4. **Biomes O' Plenty** (`BiomesOPlenty-fabric-26.2-26.1.2.0.40`):
   - 252 Java files + massive block/item/biome registry.
   - Depends on `TerraBlender` and `GlitchCore`.
5. **Cinderscapes** (`cinderscapes-6.1.0-beta.1`):
   - 94 Java files.
   - Nether biome expansion. Requires `Cloth Config`.
6. **Nyctophobia** (`nyctophobia-fabric-mc26.2-2.0.0`):
   - 67 Java files.
   - Spooky/dark forest biomes and monsters. Depends on `TerraBlender`.
7. **Naturalist** (`naturalist-2.0.7-fabric-26.2`):
   - 428 Java files.
   - Overworld wildlife (bears, deer, birds, reptiles) with custom AI and animations.

---

## Phase 4: Gameplay Tweaks & Quality-of-Life (QoL)
*Self-contained additions that hook into specific game mechanics without massive library sprawl.*

1. **AppleSkin** (`appleskin-fabric-mc26.2-3.0.10`):
   - 68 Java files.
   - Food value tooltips, saturation/exhaustion HUD overlay.
2. **Clumps** (`Clumps-fabric-26.2-26.2.1`):
   - 16 Java files.
   - Clumps XP orbs to eliminate entity lag (crucial for web performance).
3. **Macaw's Bridges** (`mcw-bridges-3.1.2-mc26.2fabric`):
   - 17 Java files.
   - Wooden and stone bridge blocks.
4. **Sit** (`sit-fabric-26.1.1-1.5.1`):
   - 10 Java files.
   - Right-click stairs and slabs to sit. Depends on `ForgeConfigAPIPort`.
5. **Snow Under Trees** (`snowundertrees-fabric-26.1.2-1.6.1`):
   - 14 Java files.
   - Natural snow placement in forests during worldgen.
6. **Legendary Tooltips** (`LegendaryTooltips-26.2-fabric-1.6.2.1`):
   - 15 Java files.
   - Fancy tooltip borders and colors. Depends on `Iceberg` + `Prism`.
7. **AmbientSounds 6** (`AmbientSounds_FABRIC_v6.3.6_mc26.2`):
   - 38 Java files + sound assets.
   - Needs `CreativeCore` (502 files) for sound calculation/area checks.
8. **Sounds** (`sounds-2.5.1+edge+26.2-fabric`):
   - 78 Java files. Alternative sound physics/reverb. Depends on `YACL` and `MRU`.
9. **Let Me Despawn** (`letmedespawn-fabric-26.2-1.26.11.1`):
   - 17 Java files. Clean despawning for persistent monsters.

---

## Phase 5: Complex Systems & Advanced Tooling
*Large-scale frameworks requiring animation pipelines, recipe indexing, or gamepads.*

1. **GeckoLib** (`geckolib-fabric-26.2-5.5.8`):
   - 289 Java files.
   - Skeletal keyframe animation engine for models and armor.
   - Required if custom animated entities from modern mods are imported.
2. **JEI (Just Enough Items)** (`jei-26.2-fabric-30.42.0.236`):
   - 961 Java files.
   - Recipe and item viewing browser. High dependency on `mezz_config`.
   - Greatly enhances client usability, but requires careful UI scaling in browser canvas.
3. **Controlify** (`controlify-3.5.3+mc26.2-universal`):
   - 549 Java files.
   - Gamepad controller framework. Can map to the Web Gamepad API already supported in Eaglercraft platform.

---

## Phase 6: Performance, Culling & Engine Mods
*Mods that rewrite internals, rendering loops, or threading. These require careful adaptation because Eaglercraft already has custom WebGL and Web Worker implementations.*

### 6.1 Safe Client Optimizations
1. **BadOptimizations** (`BadOptimizations-2.4.1-26.2-fabric`):
   - 32 Java files. Micro-optimizations to ticking, entity tracking, and math.
2. **Cull Leaves** (`cullleaves-fabric-4.1.2+26.2`):
   - 9 Java files. Smart leaf face culling to drastically increase FPS in dense forests.
3. **Noisium** (`noisium-fabric-2.8.5+mc26.2-pre-2`):
   - 16 Java files. Fast modern noise calculations for worldgen.
4. **Ksyxis** (`Ksyxis-1.4.6`):
   - 13 Java files. Skips waiting for chunks when saving/loading worlds.

### 6.2 Complex & Highly Sensitive Optimizations
1. **Lithium** (`lithium-fabric-0.25.3+mc26.2`):
   - 612 Java files. Server-side performance overhaul.
   - Excellent candidate for singleplayer server worker, but must be introduced in isolated chunks to avoid TeaVM reflection pitfalls.
2. **MoreCulling / EntityCulling**:
   - Raytracing / occlusion bounding-box culling. Eaglercraft's OpenGL/WebGL pipeline must be checked for depth-buffer read compatibility.
3. **Sodium** (`sodium-fabric-0.9.2+mc26.2`) & **ImmediatelyFast**:
   - 629 Java files.
   - *Caution:* Eaglercraft already has an overhauled WebGL chunk mesh compiler (`target_teavm_wasm_gc_mesh`). Standard Sodium desktop shader/OpenGL pipeline will conflict with Eaglercraft's WebGL shaders unless thoroughly re-architected. Porting specific data structures is recommended over the full render engine.
4. **C2ME** (`c2me-fabric-mc26.2-0.4.1-beta.1.0`):
   - 2,510 Java files.
   - Uses extensive Java `ForkJoinPool`, `Unsafe`, and multi-threading primitives. Browsers run in separate Web Workers without shared-memory threads unless using `SharedArrayBuffer` / Atomics. Adapt with extreme care.
5. **Distant Horizons** (`DistantHorizons-3.4.1-26.2-fabric-neoforge`):
   - 1,236 Java files + heavy native LOD storage. Impractical for browser memory limits (8–10 GB+ RAM requirement) in standard web deployments.

---

## Step-by-Step Execution Plan

```markdown
1. [x] Port Phase 0 Datapacks:
       Copy assets & data directories of the 21 structure/worldgen packs directly into game/src/main/resources/.
2. [x] Port Phase 1.1 Foundation API Hooks & Initial Utility/Config Libraries:
       Set up game/src/mods/java, Fabric Loader/ModInitializer shims, EaglerModLoader, Fabric API base/tick/command hooks, and integrated MidnightLib + Prism.
3. [ ] Port Phase 2 Worldgen Foundations:
       Integrate Lithostitched and TerraBlender to unlock custom biomes.
4. [ ] Port Phase 3 Content:
       Merge Terralith and Biomes O' Plenty into the active block/worldgen registries.
5. [ ] Port Phase 4 QoL:
       Incorporate AppleSkin and Clumps into client render and entity tick loops.
6. [ ] Port Phase 5/6:
       Add JEI and lightweight performance patches (BadOptimizations, CullLeaves).
```

---

## Porting Progress Log

### Completed
- **Phase 0 (Pure Datapacks & Asset Packs):**
  - Merged `data/` and `assets/` from all 21 Phase 0 packs (plus 26.2 overlays for `lithosphere-1.9` and `Geophilic v3.7.mod`) into `game/src/main/resources/`.
  - Copied **15,323** resource/data files, merged **517** tag JSONs (`values` arrays deduplicated), and merged **5** language JSONs (`assets/minecraft/lang/*.json`) without overwriting vanilla entries.
  - Note: `[Fabric]CTOV-26-2-4.1.1` also contains 12 Java files (config/compat) that will be handled with Phase 1/2 Java integration.
- **Gradle Mod Source Set:**
  - Added `game/src/mods/java` to `game/build.gradle.kts` (`sourceSets.main.java.srcDir("src/mods/java")`).
- **Fabric Loader & Mod Runtime Shims (`game/src/mods/java`):**
  - Created `net.fabricmc.api.*` (`ModInitializer`, `ClientModInitializer`, `DedicatedServerModInitializer`, `EnvType`, `Environment`, `EnvironmentInterface`).
  - Created `net.fabricmc.loader.api.*` (`FabricLoader`, `ModContainer`, `Version`, `SemanticVersion`, `MappingResolver`, `ModMetadata`, `EntrypointContainer`).
  - Created `net.lax1dude.eaglercraft.mods.EaglerModLoader` to register ported mod IDs, config/game directories, and common/client entrypoints.
- **Phase 1.1 Foundation API Hooks:**
  - Fixed decompiler generic-cast issues in `fabric-api-base` (`EventFactoryImpl.java`, `ArrayBackedEvent.java`, `EventFactory.java`).
  - Integrated Fabric lifecycle tick hooks (`ServerTickEvents`, `ClientTickEvents`) directly into game loop points in `Bootstrap.java`, `Minecraft.java`, `MinecraftServer.java`, `ServerLevel.java`, and `ClientLevel.java`.
  - Verified `./gradlew :game:compileJava` builds cleanly with `fabric-api-base` and lifecycle event hooks intact.

- **Phase 1.1 & Initial Phase 1.2 Configuration / Utility Libraries:**
  - Integrated `fabric-command-api-v2` / `CommandRegistrationCallback` in `game/src/mods/java/net/fabricmc/fabric/api/command/v2/CommandRegistrationCallback.java` and hooked command registration into `net.minecraft.commands.Commands`.
  - Added Fabric networking and lifecycle API stubs (`ServerConfigurationNetworking`, `ServerPlayNetworking`, `ClientConfigurationNetworking`, `ClientPlayNetworking`, `ServerConfigurationConnectionEvents`, `ClientConfigurationConnectionEvents`, `ClientPlayConnectionEvents`, `ServerLifecycleEvents`).
  - Added client command registration hooks (`ClientCommandRegistrationCallback`, `FabricClientCommandSource`).
  - Integrated `ModMenuApi` stubs in `com.terraformersmc.modmenu.api`.
  - Ported **MidnightLib** (`midnightlib-fabric-1.10.0+26.2`):
    - Adapted Mixin options button directly into `OptionsScreen.java`.
    - Resolved lambda closure finality & generic parameter inferencing in `MidnightConfigScreen.java` and `MidnightConfig.java`.
    - Registered client entrypoints and assets into `game/src/main/resources/assets/midnightlib`.
  - Ported **Prism** (`Prism-26.2-fabric-1.1.2`):
    - Adapted `TextColorMixin` into native `net.minecraft.network.chat.TextColor` by implementing `IColor` directly and widening constructors/methods.
    - Integrated `RenderTickEvent.START` directly into `Minecraft.java` rendering loop.
    - Registered mod assets into `game/src/main/resources/assets/highlighter`.
  - Ported **ForgeConfigAPIPort** (`ForgeConfigAPIPort-v26.2.1-mc26.2.x-Fabric`):
    - Integrated bundled `core-3.8.4.jar` and `toml-3.8.4.jar` NightConfig libraries into `game/libs/` dependency tree.
    - Ported configuration specifications, NeoForge/Forge compatibility layers (`net.neoforged.*`, `net.minecraftforge.*`), and `fuzs.forgeconfigapiport.*`.
    - Fixed decompiler synthetic `SwitchBootstraps.typeSwitch` bytecode constructs in `ConfigurationScreen.java` to standard Java pattern matches.
    - Widened accessibility of `Button.onPress`, `KeyMapping.key`, `OptionInstance` fields/accessors, and `ServerConfigurationPacketListenerImpl` task hooks (`addTask`, `finishCurrentTask`).
    - Resolved Brigadier generic argument mismatch in `ClientConfigCommand`.
    - Registered `forgeconfigapiport` entrypoints in `EaglerModLoader` and copied assets to `game/src/main/resources/assets/`.
  - Ported **Cloth Config** (`cloth-config-26.2.155`):
    - Added bundled `basic-math-0.6.1.jar` into `game/libs/` and copied `cloth-config2` assets to `game/src/main/resources/assets/`.
    - Imported 323 Java source files from `cloth-config-26.2.155` into `game/src/mods/java`.
    - Replaced Architectury `@ExpectPlatform` / `@Transformed` annotations in `Utils.java` with direct implementations calling `UtilsImpl.getConfigFolder()`.
    - Fixed decompilation artifacts in `EasingMethod.java`, `RecordValueAnimatorArgs.java`, `QueuedTooltip.java`, `SearchFieldEntry.java`, and generic array conversions in `DefaultGuiProviders.java`.
    - Resolved type constraints across `ClothConfigScreen`, `GlobalizedClothConfigScreen`, `MultiElementListEntry`, and `SubCategoryListEntry`.
    - Registered `cloth-config` / `cloth-config2` containers in `EaglerModLoader`.
  - Ported **MRU** (`mru-1.0.45+26.2-fabric`):
    - Imported core MRU sources (`cc.cassian.mru` and `dev.imb11.mru`) into `game/src/mods/java`.
    - Replaced Mixin interfaces (`Identifiable`, `ItemMixin`, `BlockMixin`, `FluidMixin`, `TagKeyMixin`, `HolderMixin`, `HolderDirectMixin`, `ResourceKeyMixin`) by implementing `Identifiable` directly on core game classes (`Item`, `Block`, `Fluid`, `TagKey`, `ResourceKey`, `Holder.Reference`, `Holder.Direct`).
    - Added Fabric API registry and helper shims (`CompostableRegistry`, `StrippableBlockRegistry`, `OxidizableBlocksRegistry`, `KeyMappingHelper`, `HudElementRegistry`, `FabricBlockEntityTypeBuilder`).
    - Widened `AxeItem.STRIPPABLES` map accessibility.
    - Cleaned up unneeded/unsupported third-party integrations (Curios, Satchels, TravelersBackpack, Ohmega, Accessories, Trinkets, SophisticatedBackpacks, Datagen).
    - Registered `mru` entrypoints in `EaglerModLoader`.
  - Ported **CristelLib** (`cristellib-fabric-26.2-3.1.13`):
    - Integrated bundled `jankson-1.2.3.jar` into `game/libs/` dependency tree and copied `cristellib` assets to `game/src/main/resources/assets/`.
    - Imported `de.cristelknight.cristellib` sources into `game/src/mods/java`.
    - Direct-injected `CristelLib.preInit()` into `Bootstrap.java` and pack selection filtering logic directly into `PackSelectionModel.java`.
    - Added Fabric API stubs (`ClientCommands`, `PackActivationType`, `ModNioPackResources`, `VersionParsingException`, `Version.parse`).
    - Fixed generic inference issues in `StructureConfig`, `ICondition`, `JanksonOps`, and `ModMenuIntegration`.
    - Registered `cristellib` entrypoints in `EaglerModLoader`.
  - Ported **Iceberg** (`Iceberg-26.2-fabric-1.4.2.2`):
    - Imported `com.anthonyhilyard.iceberg` sources into `game/src/mods/java`.
    - Added required Fabric API event & resource stubs (`ItemTooltipCallback`, `ClientTooltipComponentCallback`, `IdentifiableResourceReloadListener`, `ResourceManagerHelper`, `PreLaunchEntrypoint`, `VersionPredicate`).
    - Widened access on `ClientTextTooltip.text` and `UseOnContext` constructor.
    - Fixed generic array creation in `Event.java` and `ToggleableEvent.java`.
    - Resolved `ConfigTracker` exception handling and `Tooltips` / `UnsafeUtil` / `CustomItemRenderer` / `FabricIcebergConfigSpec` generic compilation errors.
    - Registered `iceberg` entrypoints in `EaglerModLoader`.

### In Progress
- **Phase 2 World Generation Engines:**
  - Ported **GlitchCore** (`GlitchCore-fabric-26.2-26.2.0.0.0`):
    - Added bundled `typetools-0.6.3.jar` into `game/libs/` dependency tree and imported `glitchcore` sources into `game/src/mods/java`.
    - Added Fabric API stubs & helpers (`CommonLifecycleEvents`, `FabricRegistry`, `UseBlockCallback`, `BlockColorRegistry`, `ParticleProviderRegistry`).
    - Widened map accessibilities in `BuiltInRegistries.LOADERS`, `ShovelItem.FLATTENABLES`, `AxeItem.STRIPPABLES`, `BlockEntityType.validBlocks`, and `FireBlock.setFlammable`.
    - Resolved generic bounds in `EventManager` and nightconfig `CommentedConfig.Entry` return types in `Config.java`.
    - Registered `glitchcore` entrypoints in `EaglerModLoader`.

### In Progress
- **Phase 2 World Generation Engines:**
  - `TerraBlender` (`TerraBlender-fabric-26.2-26.2.0.0.2`), `Lithostitched` (`lithostitched-1.8.0-fabric-26.2`), `MoogsStructureLib`.