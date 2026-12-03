# Performance and Regression Policy

> Scope: BearGrylls Reforged for Minecraft 1.21.1 / NeoForge.
> Goal: remove avoidable overhead without changing verified gameplay, probability, timing, multiplayer behavior, or saved data.
> Status: engineering policy and review checklist; no claim that the legacy mod has a measured performance defect.

## 1. Evidence before optimization

Do not label a behavior a performance bug based only on source appearance or intuition.

For each suspected issue, record:

1. The affected code path and when it executes (per tick, per entity, per item use, per packet, per render frame, or only during initialization).
2. The measured symptom and environment.
3. A baseline capture before changing the implementation.
4. The smallest proposed change.
5. Functional regression tests and a comparable after-change capture.

Prefer profiling representative workloads over isolated microbenchmarks. Separate client frame-time/rendering cost from integrated-server and dedicated-server tick cost. Do not compare measurements from different worlds, view distances, entity counts, mod sets, renderers, or hardware as if they were controlled results.

A suspected issue without a reproducible measurement remains a hypothesis, not a confirmed defect.

## 2. Current implementation review

### Client Eat input sampler

The current `EatInputHandler`:

- Runs once per client tick.
- Reads the current local player and the registered configurable `KeyMapping`.
- Updates a small fixed-size state object.
- Does not scan registries or inventories.
- Does not allocate collections, create particles, log each tick, or send network payloads.

This is already a bounded O(1) path. There is no evidence-based reason to complicate or micro-optimize it now. Keep the player-rebindable mapping as the only input source.

### Consumption profile lookup

The profile table is currently empty and immutable. When verified entries are added:

- Build the lookup once during initialization/registration, not on every tick or use.
- Use direct item-key lookup rather than scanning every profile.
- Keep the authoritative table immutable after setup unless a verified reload feature requires otherwise.
- Do not cache derived values across reload boundaries without an invalidation strategy.
- Do not introduce reflection or repeated registry-name parsing into the hot path.

No profile values or lookup behavior may be guessed to make an optimization easier.

## 3. Hot-path design requirements

### Consumption and effect resolution

- Evaluate the profile only when an actual Eat attempt reaches the appropriate server-side validation stage; do not evaluate all candidate items continuously.
- Resolve the player's actual item/stack once per request and reuse that local result within the operation.
- Keep random effect rolls at the same semantic point and with the same probability as the verified legacy behavior. Never reroll because of retries, duplicate packets, or a refactoring.
- Avoid constructing temporary lists/maps/streams for a single item lookup or effect application.
- Do not replace exact legacy probability or rounding behavior with an approximation for speed.

### Networking

- Send state-change/event packets, not one packet per client tick.
- Do not broadcast animation updates when no animation state changed.
- Avoid duplicate requests while a single hold action is already pending, but only after the legacy trigger/repeat semantics are established.
- Validate requests on the server and derive item/effect outcomes from authoritative server state.
- Keep payloads small and encode only the information clients actually need.
- Preserve the original multiplayer-visible behavior; reducing packet count must not suppress or delay visible events.

### Particles, sound and animation

- Spawn effects only at the verified event points.
- Bound particle creation to the intended action and recipients.
- Avoid per-frame object creation or repeated resource lookup in render callbacks.
- Do not silently lower particle count, shorten animations, or suppress sound as a supposed optimization if that changes observable behavior.
- If an optional visual-quality setting is later considered, it must be explicit, default to fidelity-preserving behavior, and never affect gameplay or network authority.

### Registries, persistence and data

- Register content once using the normal NeoForge registration lifecycle.
- Do not enumerate all registered items/blocks every tick.
- Persist only the data required by verified legacy behavior.
- Avoid rewriting unchanged block-entity data every tick.
- Do not add global caches without clear ownership, bounded lifetime, and reload/disconnect cleanup.

### Client/server separation

- Keep rendering and key handling client-only.
- Keep gameplay decisions server-authoritative.
- Do not make dedicated-server code load client classes to save a small amount of indirection.
- Avoid work on both logical sides when only one side owns the operation.

## 4. Correctness gates

An optimization is not accepted unless it preserves the applicable invariants:

- Same eligible items and same consumption result.
- Same healing, saturation, effect, duration, probability and special-case behavior.
- Same trigger threshold, hold/release/repeat semantics.
- Same selected-slot reset semantics.
- Same multiplayer event visibility and ordering where observable.
- Same skull ownership/persistence semantics.
- Same configurable key behavior and Minecraft Controls integration.
- No client-only class loading on a dedicated server.

For probability-sensitive code, test boundary cases and use deterministic/random-source injection in tests where practical. Do not make probabilistic tests depend on flaky real-time sampling.

For packet code, test duplicate, stale, malformed, too-early, disconnected-player and invalid-state requests once the protocol is known.

## 5. Measurement plan

### Baseline scenarios

Capture at least these scenarios before any performance claim:

1. Idle world with no Eat input.
2. Holding the Eat key without a valid target item.
3. One valid Eat action, including its effects and visual feedback.
4. Repeated actions at the verified legal rate.
5. Multiplayer with one actor and multiple observers.
6. Dedicated server with the feature idle and during repeated legal actions.
7. Skull placement, persistence and rendering once those features exist.

Record Minecraft/NeoForge version, Java version, hardware, renderer, mod list, world/entity count, view distance, simulation distance, and relevant settings.

### Metrics

- Client: frame-time distribution (especially p95/p99), not average FPS alone.
- Server: MSPT distribution and tick-time breakdown; TPS alone can hide spikes below the 20 TPS ceiling.
- Allocation: allocation rate and GC pause/time under the same workload.
- Network: packets per action and per second, payload size, and observer-side event correctness.
- Rendering: CPU time and GPU time where the tooling exposes them.

Use a profiler appropriate to the target environment (for example, Spark for Minecraft server profiling or Java Flight Recorder for JVM-level allocation/CPU analysis). A profiler result must be interpreted in the context of its capture workload.

## 6. Change policy

- One conceptual optimization per commit where practical.
- Keep a before/after record and the reason for the change.
- Run the full automated build and unit tests after each code change.
- Add a regression test for every corrected correctness issue.
- Do not merge an optimization that only improves a synthetic microbenchmark while worsening representative in-game behavior.
- If the measured gain is within run-to-run noise, retain the simpler implementation.
- Do not change gameplay to meet a performance target without an explicit user-approved design decision.

## 7. Current conclusion

No concrete legacy performance defect has been established yet. The modern input sampler is already a small constant-time operation. The highest-risk future areas are repeated profile scans, per-tick network traffic, unbounded particle creation, render-time allocation, and repeated persistence writes. These are review targets, not claims that the original JAR necessarily contains those defects.

The next valid step is to recover the original behavior, implement the equivalent modern feature, establish a reproducible baseline, and optimize only measured hotspots while running fidelity regression tests.
