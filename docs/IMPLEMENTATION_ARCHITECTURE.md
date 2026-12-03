# Implementation Architecture Plan

> Target: Minecraft 1.21.1 + NeoForge  
> Status: buildable implementation scaffold; legacy behavior remains subject to bytecode verification.

## 1. Design constraints

- Preserve observable original behavior where it can be established from the 1.6.2 JAR.
- Keep gameplay decisions on the logical server.
- Keep client-only input, animation, particles, and rendering out of common initialization paths.
- Use modern registry and resource systems; do not emulate numeric legacy IDs or old FML internals.
- Do not assign unverified food values, potion effects, probabilities, or timing.
- Reuse the original mod's texture files unchanged; only resource paths and modern model references may change.

## 2. Proposed module boundaries

| Module | Responsibility |
|---|---|
| `BearGrylls` | Mod entry point and registration wiring |
| `registry/ModItems` | Custom item registration |
| `registry/ModBlocks` | Skull block registration |
| `registry/ModBlockEntities` | Skull block-entity type registration |
| `item/ConsumptionProfile` | Immutable representation of the original per-item properties |
| `item/ConsumptionProfiles` | Authoritative lookup of verified profiles for vanilla or modded items |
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

The modern model uses typed values rather than legacy integer IDs. Potion effects are represented by registry-backed holders.

The project now has:
- `ConsumptionProfile`: immutable typed profile model.
- `ConsumptionProfiles`: authoritative item-to-profile lookup abstraction.

The lookup table is deliberately empty. It must remain empty until the complete legacy table and target-item mappings are extracted and verified. This is preferable to inventing values or attaching behavior to the wrong item.

### Data storage direction

Start with a typed Java model and a single authoritative mapping layer. If the final data set benefits from datapack overrides, NeoForge Data Maps are a strong candidate: they attach reloadable data to registry entries and support data-driven behavior. This choice should be confirmed against the complete legacy table before implementation.

## 4. Eat input and authority

The intended gameplay boundary is:

1. The client registers the legacy Eat action as a modern key mapping.
2. Client input will send a small intent payload only after the original trigger conditions are verified; it must not tell the server what effect to apply.
3. The server checks the player's current held stack, the corresponding profile, applicable vanilla restrictions, and original timing/cooldown rules recovered from the JAR.
4. The server applies the actual consumption result and updates the inventory.
5. The server sends only the visual state needed by clients; animation and particles remain presentation-only.

This prevents clients from authoritatively granting themselves effects and keeps multiplayer outcomes consistent. The client now sends only Eat-key state transitions (`keyDown` / `keyUp`). The server receives these through the registered play-phase payload and maintains one `ConsumptionSessionController` per player UUID. `PlayerTickEvent.Post` validates the server-observed selected slot, stack object identity, stack count, and basic eligibility on each logical-server tick. The controller supports another 65-tick cycle while the key remains held, and release/logout clears the held state. The current integration only times and cancels sessions; it deliberately does not apply healing, effects, damage, item consumption, or visual feedback.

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
- [x] Gradle/NeoForge 1.21.1 project.
- [x] Mod metadata and resource layout.
- [x] Minimal mod entry point.
- [x] CI build verification.
- [ ] Minecraft client and dedicated-server launch smoke tests.

### M2 — Core interaction
- [x] Profile model and empty authoritative lookup abstraction.
- [x] Eat key mapping and client-side held-input sampling.
- [ ] Verify original input trigger/release semantics.
- [x] Register the serverbound Eat input payload.
- [x] Pure server-side consumption-session state machine and transition tests.
- [x] Send client key-state transitions and route them to server session lifecycle.
- [x] Validate per-player sessions on logical-server player ticks.
- [x] Test held-key repeat cycles, release cancellation, and slot-change restart in the pure controller.
- [ ] Add automated tests for the Minecraft event/network integration and run client/server smoke tests.
- [ ] Server-side profile execution and inventory consumption.
- [ ] Multiplayer and dedicated-server tests.

### M3 — Original content
- Custom consumable items.
- Zombie armor.
- Skull block, item, block entity, and renderer.
- Original texture migration, byte-for-byte unchanged.

### M4 — Fidelity pass
- Compare every profile and behavior against the source audit.
- Verify localization, original textures, persistence, and edge cases.
- Publish only after asset redistribution permissions are clear.

## 8. Automated tests and current validation

The current JUnit suite covers the client input-state helper:
- consecutive held-tick counting;
- resetting the counter when the selected hotbar slot changes;
- provisional reset behavior when the key is released;
- explicit transient-state reset.

GitHub Actions has repeatedly completed the build and JUnit test tasks successfully for earlier commits. The current client-to-server session integration is awaiting its own CI result.

These tests validate the pure input/session helpers and controller only. They do not prove parity with the original input handler, nor do they replace an in-game client/server test.

## 9. Reference documentation

- [NeoForge 1.21.1 Registries](https://docs.neoforged.net/docs/1.21.1/concepts/registries/)
- [NeoForge Data Maps](https://docs.neoforged.net/docs/1.21.1/resources/server/datamaps/)
- [NeoForge Data Attachments](https://docs.neoforged.net/docs/1.21.1/datastorage/attachments/)

These references inform the modern implementation approach; they do not establish any legacy gameplay behavior.
