# Original Mod Audit — BearGrylls 2.5.0

> Status: first-pass bytecode and asset inventory  
> Source artifact: `[1.6.2]BearGrylls_2.5.jar`  
> Target: Minecraft 1.21.1 + NeoForge  
> Rule: distinguish verified JAR facts from historical descriptions and implementation assumptions.

## 1. Artifact identity

Verified from `mcmod.info`:

- Mod name: BearGrylls
- Mod ID in the legacy metadata: `Beargrylls`
- Version: `2.5.0`
- Minecraft version: `1.6.2`
- Author / credit: WiseClock
- Description: “Allows you to eat anything and sometimes even with potion effects.”
- JAR size: 75,608 bytes

The archive contains 12 class files (11 top-level classes plus one compiler-generated inner class), 10 PNG textures, `mcmod.info`, and the mod logo. This corrects the earlier rough estimate of 13 Java classes.

## 2. Verified code structure

| Legacy class | Responsibility indicated by bytecode |
|---|---|
| `Beargrylls` | Mod initialization, item/block/armor registration, key binding, event registration, localization and tile-entity registration |
| `EatKeyHandler` | Client-side Eat key handling, held-input timing, eating animation and start notification |
| `ItemProperties` | Per-item consumption properties: heal value, saturation, potion ID, potion duration, potion chance and a flame flag |
| `PacketHandler` | Server/client packet handling for eating and animation synchronization |
| `BlockCharSkull` | Player-skull block behavior and drops |
| `ItemCharSkull` | Skull item, placement and item display behavior |
| `TileEntityCharSkull` | Stores skull owner / player-name data |
| `RenderCharSkull` | Client-side skull rendering |
| `ZombieArmor` | Custom zombie armor pieces and armor texture selection |
| `CommonProxyBeargrylls` | Common-side proxy hooks |
| `ClientProxyBeargrylls` | Client rendering registration and armor model registration |
| `Beargrylls$1` | Compiler-generated crafting callback |

The original implementation is Forge 1.6.2-era code. Its numeric item IDs, old FML key handler, legacy packet API, old block/item constructors, and old tile-entity/render registration cannot be carried over directly. They need clean NeoForge equivalents.

## 3. Verified content inventory

### Custom content registered by the main class

- Consumable / material items: Zombie Ham, Zombie Leather, Spider Leg, Creeper Leg
- Player skull item and skull block
- Four zombie armor pieces: helmet, chest, legs and boots
- A combat-oriented legacy item is also present in the original archive; this first-pass migration scope does not document or recreate that component.

### Textures found in the archive

- Armor: `zombie_1.png`, `zombie_2.png`
- Items: `zombieham.png`, `zombieleather.png`, `spiderlegs.png`, `creeperleg.png`, `charskull.png`, `zombiehat.png`, `zombiecloth.png`, `zombiepants.png`, `zombieshoes.png`
- Logo: `logo/beargrylls.png`

Texture paths are preserved as source references for the reimplementation. Asset licensing/redistribution should be confirmed before publishing the original artwork in a public build.

## 4. Gameplay behavior: evidence and confidence

### Confirmed from bytecode

- The default Eat key is keyboard code 19 (the legacy R key mapping).
- The client handler tracks a held-input counter and resets its state when the selected inventory slot changes.
- The handler sends a `BeargryllsStart` packet and contains client animation/particle handling.
- The item-property model explicitly stores healing, saturation, potion effect ID, potion duration, potion probability and a flame flag.
- The packet handler contains separate handling paths for eating and animation synchronization.
- The skull tile entity persists two strings named `killedBy` and `owner`.
- A crafting callback is present and performs special handling when Zombie Leather is the crafting result.

### Historical corroboration, not bytecode proof

The original author's Minecraft Forum post describes holding the customizable R key to eat items/blocks. Its version history says that other players being able to see/hear eating was added in v2.1; the post identifies v2.5 as the 1.6.2 release. This supports preserving multiplayer-visible eating feedback as a feature requirement, but it does not reveal the exact packet fields, event timing, animation duration, or server validation rules.

The same post contains a long effects list explicitly introduced as being “as of 1.0”. It is not a verified v2.5 property table and must not be copied into the modern profile map as if it were authoritative v2.5 data.

Sources:
- [Original author's BearGrylls 2.5 forum post and changelog](https://www.minecraftforum.net/forums/mapping-and-modding-java-edition/minecraft-mods/1284864-man-vs-wild-bear-grylls-mod-2-5-now-for-1-6-2-eat)
- [MC百科 BearGrylls version history](https://www.mcmod.cn/class/version/158.html?jump=7387)

### Historical description, not yet independently reconstructed

The original Minecraft Forum post describes the mod as allowing players to eat every Minecraft item/block, with some producing positive or negative effects. It also describes a zombie armor disguise mechanic. These are useful behavioral references, but exact conditions and values must come from bytecode analysis and controlled tests, not from the forum summary alone.

## 5. Migration plan

The reimplementation will use modern registries and event-driven APIs rather than emulate the old Forge internals.

1. **Project foundation** — Minecraft 1.21.1, NeoForge, Java toolchain, mod metadata and resource layout.
2. **Consumption data model** — a typed definition for heal, saturation, effect, duration, chance and special flags.
3. **Eat interaction** — configurable key mapping, client input handling, server-authoritative validation and synchronized feedback.
4. **Custom consumables** — register the confirmed food/material items and reproduce their original values after the full table is extracted.
5. **Zombie armor** — register the four armor pieces, preserve the original textures if redistribution is permitted, and reconstruct the zombie interaction behavior.
6. **Player skull** — item, block, block entity, saved player data, placement and renderer.
7. **Compatibility and tests** — dedicated-server safety, multiplayer behavior, data persistence, and regression tests.

## 6. Open questions before claiming fidelity

- Extract every `ItemProperties` table entry and map legacy numeric IDs to the corresponding 1.21.1 item identifiers.
- Determine the exact server-side validation and item-consumption rules.
- Recover exact potion IDs, durations, probabilities and edge cases.
- Reconstruct skull placement, ownership and drop behavior.
- Confirm whether the historical zombie disguise behavior is implemented entirely by this JAR or depends on other Forge hooks.
- Confirm permission to redistribute the original textures before bundling them in public releases.

## 7. Fidelity policy

- No guessed food values or potion effects.
- No silent removal of documented behavior.
- Keep legacy behavior, modern implementation details, and newly introduced improvements clearly separated.
- Treat the original JAR as a reference artifact; write a clean implementation rather than copying legacy binaries or presenting decompiled output as original source.
