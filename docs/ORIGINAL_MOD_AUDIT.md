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

## 4. Additional facts recovered from decompiled source

### Main-class registration and configuration

The decompiled `Beargrylls.java` confirms these default legacy configuration IDs:

| Content | Config key | Default ID |
|---|---|---:|
| Zombie Ham | `ZombieHam` | 5021 |
| Zombie Leather | `ZombieLeather` | 5022 |
| Spider Leg | `SpiderLeg` | 5023 |
| Creeper Leg | `CreeperLeg` | 5024 |
| Knife (out of migration scope) | `Knife` | 5025 |
| Zombie Helm | `ZombieHelm` | 5026 |
| Zombie Chest | `ZombieChest` | 5027 |
| Zombie Pants | `ZombiePants` | 5028 |
| Zombie Shoes | `ZombieShoes` | 5029 |
| Character Skull | `CharSkull` | 5030 |
| Skull block | `BlockSkull` | 3500 |

These are configurable legacy IDs, not modern registry identifiers. The old item constructors receive the configured item ID minus 256; the property table is indexed using the configured ID itself. The modern port must use stable registry identifiers and must not reproduce this numeric-ID scheme.

### Confirmed custom consumption-table rows

The `ItemProperties` source ties the following entries to the configurable IDs above. The legacy potion symbols remain obfuscated and are deliberately not translated here.

| Entry | Default legacy ID | Heal | Saturation | Legacy effect symbol | Duration argument | Chance | Flame |
|---|---:|---:|---:|---|---:|---:|---|
| Zombie Ham | 5021 | 5 | 0.1 | `nh.s.H` | 25 | 0.9 | false |
| Zombie Leather | 5022 | 1 | 0.1 | `nh.s.H` | 30 | 0.7 | false |
| Spider Leg | 5023 | -1 | 0.0 | `nh.j.H` | 10 | 0.5 | false |
| Creeper Leg / Creeper Foot | 5024 | 1 | 0.1 | `nh.g.H` | 40 | 1.0 | true |
| Zombie Helm | 5026 | 1 | 0.0 | `nh.s.H` | 10 | 0.9 | false |
| Zombie Chest | 5027 | 3 | 0.0 | `nh.s.H` | 10 | 0.9 | false |
| Zombie Pants | 5028 | 2 | 0.0 | `nh.s.H` | 10 | 0.9 | false |
| Zombie Shoes | 5029 | 1 | 0.0 | `nh.s.H` | 10 | 0.9 | false |
| Character Skull | 5030 | 4 | 4.0 | `nh.g.H` | 60 | 1.0 | false |

The duration getter multiplies the stored duration argument by 20, so the resulting duration is in ticks. The original source also shows that `flame` is set by a fluent `setFlame()` call on the applicable entries.

### Important unresolved discrepancy: Zombie Ham

The main-class constructor creates Zombie Ham with vanilla food parameters `heal=5` and `saturation=0.5F`, then configures a vanilla food effect using the obfuscated effect symbol `nh.s.H`, duration argument 30, amplifier 0 and chance 0.8. Separately, the `ItemProperties` table entry for Zombie Ham is heal 5, saturation 0.1F, effect symbol `nh.s.H`, duration argument 25 and chance 0.9.

These are two distinct source-level parameter sets. Do not collapse them into one profile or choose one as authoritative for all consumption paths until `EatKeyHandler` and `PacketHandler` establish how the custom-key consumption path uses the table versus the item's ordinary food behavior.

### Full `ItemProperties.java` transcription received

The complete decompiled `ItemProperties.java` static field list has now been supplied in the conversation. This closes the earlier source-availability gap for the property table. It contains a broad set of vanilla block/item entries plus the mod's custom entries. The source text itself remains the primary evidence; a modern profile table must not be populated by copying the legacy numeric IDs directly.

Additional verified implementation details from this source:

- `iList` is a static array with 409,600 slots, indexed by the legacy numeric ID.
- Each ordinary constructor writes the newly created profile into `iList[id]`; assignment is wrapped in a broad `catch (Exception)` that silently ignores failures.
- `getById(id)` returns the indexed profile when present; otherwise it constructs and returns a zero-valued profile with chance 0.0. That fallback constructor also attempts to write itself into slot 0.
- `getPotDur()` returns `potionDur * 20`.
- `setFlame()` only sets the boolean flag and returns the same profile instance.
- The decompiled class exposes no non-empty assignments to the `name` field in the supplied static table; the default remains an empty string in these records.
- At least one row uses a constructor argument arrangement that is not self-evident from the decompiled call site (the TNT entry). Preserve the literal argument expression and verify its resolved field type before assigning semantic meaning to that value.

The table includes effect symbols such as `nh.t.H`, `nh.d.H`, `nh.l.H`, `nh.m.H`, `nh.f.H`, `nh.k.H`, `nh.e.H`, `nh.o.H`, `nh.g.H`, `nh.j.H`, `nh.c.H`, `nh.r.H`, `nh.i.H`, `nh.q.H`, `nh.u.H`, `nh.n.H`, and `nh.s.H`. Their identities are still unresolved. Do not map these aliases to modern effects based on intuition or forum lists.

## 5. Gameplay behavior: evidence and confidence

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


### Legacy 1.6.2 mapping-source discovery

A public MCP source archive was located. Its index lists two separate MCP packages for Minecraft 1.6.2, **MCP 8.04** and **MCP 8.05**, alongside adjacent-version packages. This is useful provenance, but the archive index alone does not establish which package matches the exact Forge/MCP environment used to compile BearGrylls 2.5.0.

Reference:
- [MCP source archive index](https://github.com/WonderlandCentral/mcp-sources)
- [MCP 8.04 package entry](https://github.com/WonderlandCentral/mcp-sources/blob/main/mcp804-1.6.2.zip)
- [MCP 8.05 package entry](https://github.com/WonderlandCentral/mcp-sources/blob/main/mcp805-1.6.2.zip)

Mapping procedure (not yet completed):

1. Establish the exact 1.6.2 MCP package compatible with the original Forge build context; do not choose 8.04 or 8.05 merely because both target 1.6.2.
2. Resolve the obfuscated class nh to its MCP class name using the package's class map.
3. Resolve every referenced static field (s, j, g, t, d, l, m, f, k, e, o, c, r, i, q, u, n) against that same package's field map.
4. Confirm the member type and the instance field H from the corresponding deobfuscated class definition.
5. Record each mapping with the MCP package version and evidence location before changing any modern effect identifier.

The mapping archive's existence does not itself prove any particular potion/effect identity. The effect table therefore remains intentionally unresolved; no ConsumptionProfiles entries have been populated from guesses.
