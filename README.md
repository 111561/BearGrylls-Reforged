# BearGrylls-Reforged

Bringing the original BearGrylls experience back to life with modern Minecraft technology. Rebuilt for Minecraft 1.21.1 NeoForge.

**A faithful revival with modern foundations.**

## Project status

The project is in the source-audit and initial implementation stage. The first-pass inventory of the original BearGrylls 2.5.0 (Minecraft 1.6.2) JAR is documented in [docs/ORIGINAL_MOD_AUDIT.md](docs/ORIGINAL_MOD_AUDIT.md). The modern implementation boundaries and unresolved decisions are tracked in [docs/IMPLEMENTATION_ARCHITECTURE.md](docs/IMPLEMENTATION_ARCHITECTURE.md) and [docs/ENGINEERING_DECISIONS.md](docs/ENGINEERING_DECISIONS.md). Performance and regression requirements are tracked in [docs/PERFORMANCE_POLICY.md](docs/PERFORMANCE_POLICY.md). The initial custom-item scaffold is described in [docs/INITIAL_CONTENT_REGISTRATION.md](docs/INITIAL_CONTENT_REGISTRATION.md).

## Principles

- Preserve original gameplay and balance where the original behavior can be verified.
- Reimplement using modern NeoForge architecture; do not carry forward obsolete Forge internals.
- Separate verified legacy behavior from assumptions and new improvements.
- Keep the original asset provenance and redistribution permissions clear.
- Treat player-rebindable controls as a required feature, not an optional convenience.
- Optimize measured hot paths without changing verified gameplay or multiplayer behavior.

## Target

- Minecraft: 1.21.1
- Mod loader: NeoForge
- Mod ID: `beargrylls`
- Project name: BearGrylls Reforged
- Java: 21

## Development status

- The initial NeoForge project scaffold is in place, including the mod entry point, four placeholder item registrations, a creative tab, English/Simplified Chinese names, and the typed consumption-profile model.
- The Eat action is registered as a standard Minecraft key mapping in the BearGrylls Controls category. R is only its default binding; players must be able to rebind it through Options → Controls.
- The client-tick input sampler reads the registered mapping's current down-state rather than polling the R key directly. Rebinding therefore changes the input source used by the sampler.
- The sampler tracks held ticks and resets transient state when the local player changes or the selected hotbar slot changes.
- JUnit 5 tests cover consecutive held ticks, hotbar-slot changes, key release, and explicit state reset.
- GitHub Actions CI completed successfully for commit `75eef403d0a150375ea91a1e39626ffa29965bae` using Java 21 and Gradle 9.2.1. The build task completed successfully.
- The current input lifecycle is still provisional: the original trigger threshold, exact release semantics, packet timing, and server-side behavior have not yet been fully verified.
- The original consumption-property table remains incomplete. No unverified values have been filled in.
- Original textures have not yet been migrated. Their pixel data must remain unchanged when migration begins.
- The project has not yet been launch-tested in a Minecraft client or dedicated server. No playable release is available.

## Performance status

No concrete performance defect in the legacy mod has been confirmed. The current client input sampler is a bounded constant-time operation and is not an evidence-based optimization target. Future hot paths will be measured and optimized only with correctness/regression checks; see [docs/PERFORMANCE_POLICY.md](docs/PERFORMANCE_POLICY.md).

## Validation

The automated CI build checks Java compilation and runs the JUnit test task. A successful CI run does not establish in-game compatibility or prove behavioral parity with the original 1.6.2 mod.

The configurable-key requirement still needs a manual client test: confirm that Eat appears under BearGrylls in Controls, rebind it away from R, verify that the new binding drives the sampler, and confirm the binding persists after restarting the game.
