# BearGrylls-Reforged

Bringing the original BearGrylls experience back to life with modern Minecraft technology. Rebuilt for Minecraft 1.21.1 NeoForge.

**A faithful revival with modern foundations.**

## Project status

The project is in the source-audit and initial implementation-scaffold stage. The first-pass inventory of the original BearGrylls 2.5.0 (Minecraft 1.6.2) JAR is documented in [docs/ORIGINAL_MOD_AUDIT.md](docs/ORIGINAL_MOD_AUDIT.md). The modern implementation boundaries and unresolved decisions are tracked in [docs/IMPLEMENTATION_ARCHITECTURE.md](docs/IMPLEMENTATION_ARCHITECTURE.md) and [docs/ENGINEERING_DECISIONS.md](docs/ENGINEERING_DECISIONS.md). The initial custom-item scaffold is described in [docs/INITIAL_CONTENT_REGISTRATION.md](docs/INITIAL_CONTENT_REGISTRATION.md).

## Principles

- Preserve original gameplay and balance where the original behavior can be verified.
- Reimplement using modern NeoForge architecture; do not carry forward obsolete Forge internals.
- Separate verified legacy behavior from assumptions and new improvements.
- Keep the original asset provenance and redistribution permissions clear.

## Target

- Minecraft: 1.21.1
- Mod loader: NeoForge
- Mod ID: `beargrylls`
- Project name: BearGrylls Reforged

## Development status

- Initial NeoForge 1.21.1 project files have been committed, including a minimal mod entry point, four placeholder item registrations, a creative tab, English/Simplified Chinese names, and the typed consumption-profile model.
- The project has **not** been compiled or launch-tested yet. The Gradle wrapper files are not included yet.
- No playable build is available.
- The original consumption-property table and interaction rules remain incomplete and must be extracted from the legacy JAR before gameplay implementation.
