# Proposal

## Why

Mosaic can already animate navigation transitions and a few built-in state changes, but a backend cannot describe an animation on a tile: rotate a loading icon forever, pulse a badge, fade a banner in, or swap one block of content for another with a crossfade. The backend can only change a field and hope the client snaps to it. Compose offers all the pieces (`Animatable`, `AnimatedVisibility`, `AnimatedContent`, `graphicsLayer`), but not one object that can be played, paused, resumed, stopped and sought, which is what a server-driven flow needs when an event, not a composable, decides when an animation runs.

## What Changes

- Three new tiles, each documented, serialized, built by a server DSL builder and rendered by the client:
  - `AnimatedVisibility`: shows or hides its children with enter and exit transitions, driven by a `visible` flag.
  - `AnimatedTransform`: animates alpha, rotation, scale and translation of its children between a `from` and a `to` (optionally through keyframes), with a timing spec, iterations (finite or infinite), direction, delay and an optional `autoPlay`. It also covers the looping cases (spin, pulse, shake) with `iterations = infinite`.
  - `AnimatedContent`: swaps its content when `currentKey` changes, with the existing content transition schema (crossfade included).
- Five new events that control an animation by tile id, in the fire-and-forget broadcast style of `ScrollColumnTile`: `PlayAnimation`, `PauseAnimation`, `ResumeAnimation`, `StopAnimation`, `SeekAnimation`.
- Four new triggers fired by the animated tiles: `OnAnimationStart`, `OnAnimationEnd`, `OnAnimationRepeat`, `OnAnimationCancel`.
- Additive variants for the existing enter and exit transition schemas (scale and expand/shrink), so `AnimatedVisibility` can use them; navigation keeps working unchanged.
- A custom animation controller in the client, built on `Animatable<Float>` progress from 0 to 1, because Compose has no pausable infinite transition.
- Server DSL helpers for the common looks (`pulse()`, `spin()`, `shake()`, `fadeThrough()`).
- Tile count goes from 86 to 89 and event count from 69 to 74 everywhere they are stated.

Out of scope:
- Shared-element and hero transitions, gesture-driven animation, and animating arbitrary style fields other than the listed transform properties.
- Animating layout size or position inside a parent (no `animateContentSize`, no `animateItem`).
- A lottie or frame-by-frame player.
- The test framework and coverage work, which are separate changes.
- Any version bump (the framework stays at 2.0.1) and any archive of this change.

## Capabilities

### New Capabilities
- `animation-tiles`: the `AnimatedVisibility`, `AnimatedTransform` and `AnimatedContent` tiles, their parameters, state machine, triggers and edge cases.
- `animation-control-events`: the five control events, their targeting by tile id, the four animation triggers and the edge cases of controlling an animation that is absent, idle, running or finished.

### Modified Capabilities

None. The new enter and exit variants are additive to schemas that have no spec of their own, and the trigger registry requirement ("the registry matches the serializers") already covers the four new triggers without changing it.

## Impact

- `mosaic-core`: new tile schemas (`.../tile/tiles/animation/`), event schemas (`.../event/events/animation/`), trigger schemas, new animation types in `schemas/animation/`, `MosaicSerializer` registration (tiles, events, triggers), `EventTriggers` factories, `@Triggers` annotations feeding `BuiltInTriggerRegistry`, serialization and `OlderClientCompatibilityTest` coverage.
- `mosaic-server`: builders and DSL functions for the 3 tiles and 5 events, helper presets, builder tests.
- `mosaic-client`: Definition, Renderer, Holder and HolderBuilder for each tile and event, the shared animation controller, schema-to-Compose conversions, registration in `MosaicModules.kt`, renderer and runner tests.
- `sample-server` and `sample-client`: a detail page per tile and per event, cards in the catalogs, concept cards for the internal types, demos tested in the Wasm client with Playwright.
- Rule 8, Rule 10 and Rule 11 sync targets: schema KDoc, `.claude/context/tiles-catalog.md` and `events-catalog.md`, `parity-matrix.md` (three new tile entries), skills `mosaic-server`, `mosaic-client` and `mosaic`, the showroom, and every place that states 86 tiles or 69 events (`AGENTS.md`, `README.md`, catalog headers, skills).
