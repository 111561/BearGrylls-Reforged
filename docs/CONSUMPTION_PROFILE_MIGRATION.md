# Consumption Profile Migration Worksheet

> Status: schema established; the main-class custom-item rows and their default configurable IDs have been transcribed. The complete vanilla table still needs systematic extraction and mapping.
> Source of truth: the `ItemProperties` static initialization in the original BearGrylls 2.5.0 JAR.
> Do not treat forum-era effect lists or guessed Minecraft item IDs as source data.

## 1. Legacy fields

The first-pass bytecode audit identified these fields in the legacy `ItemProperties` model:

| Legacy field | Modern model field | Migration notes |
|---|---|---|
| `healValue` | `ConsumptionProfile.healValue` | Preserve exact integer value and establish how the original applies it before implementing behavior |
| `satValue` | `ConsumptionProfile.saturationValue` | Preserve exact float value; do not round or clamp without evidence |
| `potionID` | `EffectProfile.effect` | Map the legacy effect ID to a 1.21.1 registry-backed `Holder<MobEffect>`; record unresolved/removed effects explicitly |
| `potionDur` | `EffectProfile.durationTicks` | Confirmed: the getter returns the stored value multiplied by 20; migrate the resulting tick count, not the raw seconds-like argument |
| `potionChance` | `EffectProfile.chance` | Preserve the exact float and the confirmed inclusive `random.nextFloat() <= chance` comparison; do not rewrite it as `<` |
| `flame` | `ConsumptionProfile.flame` | Data field is represented; its gameplay meaning and timing still need bytecode confirmation |
| `name` | `ConsumptionProfile.name` | Determine whether this is a localization key, display label, or internal name before migration |

## 2. Confirmed custom-item records\n\nThe main-class source confirms default configurable IDs 5021–5030 for custom items (5025 is the out-of-scope knife) and 3500 for the skull block. The `ItemProperties` custom rows are recorded in `docs/ORIGINAL_MOD_AUDIT.md`. These defaults are not stable identifiers: configuration can change them. The original item constructors subtract 256 for the legacy item constructor, while `ItemProperties.iList` uses the configured ID directly.\n\nZombie Ham has two distinct parameter sets in the original source: its ordinary food-item constructor uses saturation 0.5, effect duration argument 30 and chance 0.8; its `ItemProperties` row uses saturation 0.1, duration argument 25 and chance 0.9. Do not merge these until the input and packet classes establish which path consumes which values.\n\n## 3. Required extraction record

For every static table entry, record:

- Original table field / symbol.
- Legacy item or block numeric ID and metadata/damage value, if applicable.
- Legacy registry/name identity if present.
- Exact heal value.
- Exact saturation float (retain enough precision to reproduce the class constant).
- Potion/effect numeric ID, or explicit absence.
- Exact duration and confirmed unit.
- Exact chance float and confirmed comparison semantics.
- Flame flag.
- Legacy display/name string.
- Bytecode/source location supporting the record.
- 1.21.1 registry identifier selected for the mapping.
- Mapping confidence: exact, mechanically mapped, ambiguous, or unavailable.
- Notes for removed, renamed, metadata-dependent, or non-item legacy entries.

No entry is ready for production until its source value and target item mapping are both supported.

## 4. Mapping rules

1. Do not equate a 1.6.2 numeric item ID with a 1.21.1 registry ID.
2. Resolve legacy numeric IDs against the exact 1.6.2 item/block registry context, including metadata variants where relevant.
3. Map to the modern registry identifier only after the legacy identity is established.
4. If one legacy entry maps to multiple modern variants, document the selection rule; do not silently duplicate the profile.
5. If an old item/block no longer exists, preserve the unresolved record and document the compatibility decision rather than assigning a superficially similar item.
6. Do not infer missing values from the original forum post's “as of 1.0” effect list.
7. Do not infer whether an omitted effect means guaranteed absence, a zero chance, or a special-case behavior until the original constructor and use path are understood.

## 5. Verified effect probability semantics\n\n`PacketHandler.getPot` compares the generated random float using `rand <= potionChance`. The modern `EffectProfile.shouldApply(float)` helper preserves that inclusive comparison. Boundary tests cover rolls equal to the chance, immediately above/below it, and chances of zero and one. Because `Random.nextFloat()` can return exactly `0.0F`, a zero chance is not mathematically guaranteed to reject every roll under the original comparison; this edge case is intentionally preserved rather than silently normalized.\n\n## 6. Modern model constraints

The current Java record is intentionally a data container. It does not enforce unverified numeric ranges or decide gameplay semantics.

- Keep registry references typed and registry-backed.
- Preserve floating-point values without rounding.
- Keep unknown legacy semantics outside the data model until verified.
- Keep the authoritative lookup immutable after construction.
- Build the lookup once; do not scan all entries in the per-tick or per-use hot path.
- Add a test for every conversion rule and edge case once the source behavior is known.

The current JUnit model tests cover basic scalar-field preservation and required non-null references. They do not prove any original v2.5.0 data values.

## 7. Implementation gate

The profile table must remain empty until the original static table is extracted and cross-checked. A partial table may be introduced only if each included row is independently verified and the incomplete coverage is clearly documented; unknown items must not silently receive guessed defaults.

After the table is populated:

1. Add a data-driven test for every migrated row.
2. Verify each target item identifier exists in the 1.21.1 registry.
3. Verify effect identifiers resolve to the intended effect holders.
4. Verify duration conversion and chance semantics against the original bytecode.
5. Test missing/ambiguous mappings explicitly.
6. Only then connect profiles to server-side consumption behavior.
