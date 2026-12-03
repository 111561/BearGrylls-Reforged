# Implementation Architecture Plan

> Target: Minecraft 1.21.1 + NeoForge  
> Status: design proposal; legacy behavior remains subject to bytecode verification.

## 1. Design constraints

- Preserve observable original behavior where it can be established from the 1.6.2 JAR.
- Keep gameplay decisions on the logical server.
- Keep client-only input, animation, particles, and rendering out of common initialization paths.
- Use modern registry and resource systems; do not emulate numeric legacy IDs or old FML internals.
- Do not assign unverified food values, potion effects, probabilities, or timing.

## 2. Proposed module boundaries

| Module | Responsibility |
|---|---|
| `BearGrylls` | Mod entry point and registration wiring |
| `registry/ModItems` | Custom item registration |
| `registry/ModBlocks` | Skull block registration |
| `registry/ModBlockEntities` | Skull block-entity type registration |
| `item/ConsumptionProfile` | Immutable representation of the original per-item properties |
| `item/ConsumptionProfiles` | Lookup of the profile associated with a vanilla or modded item |
| `event/ConsumptionEvents` | Server-side validation and execution of consumption |
| `network/ModPayloads` | Client request and server-to-client visual synchronization |
| `client/ModKeyMappings` | Eat key registration and client input |
| `client/ClientEvents` | Animation and particle presentation |
| `block/CharSkullBlock` | Skull block behavior |
| `block/entity/CharSkullBlockEntity` | Persistent skull owner and attribution data |
| `client/renderer/CharSkullRenderer` | Client-only skull rendering |
| `item/ZombieArmorItem` | Armor definitions and texture selection |

Names are proposed package boundaries, not claims about the original source layout.

## 3. Consumption profile model

The first-pass bytecode inspection confirms these legacy fields:

- healing value
- saturation value
- potion effect ID
- potion duration
- potion chance
- flame flag
- display/name string

The modern model should use typed values rather than legacy integer IDs wherever possible. In particular, potion effects should resolve through the 1.21.1 built-in effect registry and be represented by registry keys/holders.

A profile should not be considered complete until its legacy values and target-item mapping have been extracted and checked. Missing or unknown values must remain explicitly unresolved rather than silently defaulting to guessed gameplay.

### Data storage direction

Start with a typed Java model and a single authoritative mapping layer. If the final data set benefits from datapack overrides, NeoForge Data Maps are a strong candidate: they attach reloadable data to registry entries and support data-driven behavior. This choice should be confirmed against the complete legacy table before implementation.

## 4. Eat input and authority

Proposed flow:

1. The client registers the legacy Eat action as a modern key mapping.
2. Client input sends a small intent payload; it does not tell the server what effect to apply.
3. The server checks the player's current held stack, the corresponding profile, applicable vanilla restrictions, and any original timing/cooldown rules recovered from the JAR.
4. The server applies the actual consumption result and updates the inventory.
5. The server sends only the visual state needed by clients; animation and particles remain presentation-only.

This prevents clients from authoritatively granting themselves effects and keeps multiplayer outcomes consistent.

## 5. Skull persistence

The original tile entity stores two strings, exposed as owner and killed-by attribution. The modern block entity should preserve the semantic distinction and persist both values through the supported block-entity save/load lifecycle.

The exact meaning, defaults, placement rules, and display behavior must be verified from the original implementation before deciding how those fields are populated or shown.

## 6. Client/server separation

- Common registration and gameplay code must load on both physical sides.
- Key mappings and renderers belong in client-only setup.
- Network handlers must validate direction and sender context.
- Dedicated-server startup must be part of the test matrix.

## 7. Milestones

### M0 — Source verification
- Complete the legacy profile table.
- Map each legacy numeric item/block ID and metadata value to a 1.21.1 registry identifier.
- Verify the held-input timing and server consumption rules.
- Verify skull placement and attribution behavior.

### M1 — Buildable project
- Gradle/NeoForge 1.21.1 project.
- Mod metadata and resource layout.
- Minimal mod entry point.
- CI or local build verification.

### M2 — Core interaction
- Profile model and lookup.
- Eat key mapping and network intent.
- Server-side validation and consumption.
- Multiplayer and dedicated-server tests.

### M3 — Original content
- Custom consumable items.
- Zombie armor.
- Skull block, item, block entity, and renderer.

### M4 — Fidelity pass
- Compare every profile and behavior against the source audit.
- Verify localization, textures, persistence, and edge cases.
- Publish only after asset redistribution permissions are clear.

## 8. Reference documentation

- [NeoForge 1.21.1 Registries](https://docs.neoforged.net/docs/1.21.1/concepts/registries/)
- [NeoForge Data Maps](https://docs.neoforged.net/docs/1.21.1/resources/server/datamaps/)
- [NeoForge Data Attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments/)

These references inform the modern implementation approach; they do not establish any legacy gameplay behavior.
