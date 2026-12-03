# Engineering Decisions — Minecraft 1.21.1 / NeoForge

> Status: implementation guidance, not a playable implementation.
> Scope: decisions that can be made without inventing behavior from the legacy JAR.

## 1. Target toolchain

- Minecraft: `1.21.1`
- Mod loader: NeoForge for Minecraft 1.21.1
- Java toolchain: Java 21
- Mod ID: `beargrylls`
- Base package: `dev.beargrylls.reforged`

The project pins the target NeoForge build in `gradle.properties`. Keep the toolchain aligned with the selected 1.21.1 MDK.

## 2. Registration

Use NeoForge's modern registration flow for ordinary content:

- Items: a dedicated item registration class.
- Blocks: a dedicated block registration class.
- Block entities: a dedicated block-entity type registration class.
- Register through the mod event bus and the supported deferred-registration APIs.

Do not recreate legacy numeric IDs or old FML registration mechanisms. Registry names and legacy numeric IDs are not interchangeable; the legacy-to-modern mapping must be documented separately.

## 3. Client input

Register the Eat key through `RegisterKeyMappingsEvent`.

Verified legacy facts:
- The default key is R.
- The legacy handler tracks held-input timing.
- Its state resets when the selected inventory slot changes.
- It sends a `BeargryllsStart` packet.

Modern API boundaries:
- `RegisterKeyMappingsEvent` is a mod-bus event fired on the logical client.
- Held input is sampled once per client tick using the mapping's down-state, not `consumeClick()`, which represents discrete presses.
- `ClientTickEvent.Post` runs once per client tick after the client's work for that tick.
- Client tick handling belongs on the game event bus and must remain in client-only code.
- Common mod initialization must not eagerly reference client-only classes.

Current implementation:
- `ModKeyMappings` registers the configurable R mapping.
- `EatInputState` provides a held-tick counter and selected-slot reset.
- `EatInputHandler` samples the mapping during `ClientTickEvent.Post` and resets transient state when no local player is present or the local player instance changes.
- The helper currently resets the counter when the key is released. This is provisional and must be checked against the legacy bytecode.
- The tick handler does not send packets or trigger gameplay.
- The exact trigger threshold, packet timing, repeat behavior, and key-release semantics remain unresolved. Do not send packets or trigger gameplay until those details are verified.

## 4. Network payload boundaries

Register custom payloads through `RegisterPayloadHandlersEvent`.

Proposed payload direction:

| Payload intent | Direction | Authority |
|---|---|---|
| Request to attempt eating | Client → Server | Server validates all gameplay conditions |
| Eating animation / visual state | Server → Client | Server decides when the event occurred |

The client request must not contain a client-selected healing amount, potion effect, probability result, or item-consumption result. The server derives the relevant item from the player's actual inventory/held stack and performs the authoritative operation.

Payload handlers should use the appropriate game-thread execution context before accessing or mutating game state. Any server handler must validate sender, player state, item state, and request rate/validity. Exact checks depend on the behavior recovered from the legacy implementation.

## 5. Consumption data model

Create a typed immutable model corresponding to the legacy concepts already identified:

- healing value
- saturation value
- potion effect reference
- potion duration
- potion probability
- special flame flag
- display/name metadata, if required by verified behavior

Do not encode modern effects using legacy numeric potion IDs. Resolve modern effects using the target version's registry-backed identifiers/holders.

Do not fill in defaults for unknown legacy values. Keep unresolved mappings explicit until the complete legacy table and item mapping are extracted.

### Data Maps decision

Data Maps are a candidate, not yet a final decision. First build the typed model and authoritative lookup abstraction. Decide whether Data Maps add real value only after the complete legacy table, override requirements, and reload behavior are known.

## 6. Skull data

Use a modern block entity for the skull's persistent data. Preserve the semantic distinction between the two legacy strings (`owner` and `killedBy`) in the data model.

Do not decide placement rules, default values, display behavior, or attribution semantics until those are verified from the legacy implementation.

## 7. Dedicated-server safety

- Common registration and gameplay classes must be safe to load on a dedicated server.
- Client renderers, key mappings, and visual effects must remain in client-only setup.
- Test both an integrated client and a dedicated server before calling the project functional.

## 8. Implementation order

1. Pin the exact NeoForge 1.21.1 build and create the Gradle project from a matching MDK.
2. Add mod metadata and the minimal mod entry point.
3. Add registration classes for content confirmed by the audit.
4. Add the typed consumption model without fabricated entries.
5. Verify the complete legacy held-input state machine.
6. Add payload registration and server-side request validation.
7. Add client key handling and visual synchronization.
8. Implement custom content, skull persistence, and rendering after the relevant legacy behavior is verified.
9. Add automated build checks and a dedicated-server smoke test.

## 9. Evidence and references

The following version-specific references inform the modern API choices:

- [NeoForge 1.21.1 key mappings](https://docs.neoforged.net/docs/1.21.1/misc/keymappings/)
- [NeoForge 1.21.1 ClientTickEvent](https://lexxie.dev/neoforge/1.21.1/net/neoforged/neoforge/client/event/ClientTickEvent.html)
- [NeoForge 1.21.1 event bus documentation](https://docs.neoforged.net/docs/1.21.1/concepts/events/)
- [NeoForge 1.21.1 networking: registering payloads](https://docs.neoforged.net/docs/1.21.1/networking/payload/)
- [NeoForge 1.21.1 API: RegisterPayloadHandlersEvent](https://lexxie.dev/neoforge/1.21.1/net/neoforged/neoforge/network/event/RegisterPayloadHandlersEvent.html)
- [NeoForge 1.21.1 API: RegisterKeyMappingsEvent](https://lexxie.dev/neoforge/1.21.1/net/neoforged/neoforge/client/event/RegisterKeyMappingsEvent.html)
- [NeoForge 1.21.1 MDK build configuration](https://github.com/NeoForgeMDKs/MDK-1.21.1-NeoGradle/blob/main/build.gradle)

These references support the modern API choices only. They do not establish the original mod's gameplay rules or values.
