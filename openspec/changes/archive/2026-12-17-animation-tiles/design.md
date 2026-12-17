# Design

## Context

Read from the code before drafting:
- Animation schemas exist in `mosaic-core/.../schemas/animation/` (`AnimationSpecSchema` with `Tween` and `Spring`, `EasingType`, `OffsetType`, `EnterTransitionSchema`, `ExitTransitionSchema`, `ContentTransitionSchema`). Only navigation uses them, and the conversion to Compose lives in `mosaic-client/.../extensions/AnimationSchemaExtensions.kt`.
- A tile is told to do something by an event through the screen's own broadcast channel: `ScrollColumnTileEventRunner` calls `broadcastData(ColumnTileScreenTilesBroadcastData...)` then `onTrigger(onSuccess())`, and `ColumnTileRenderer` listens with `observeScreenTileBroadcastChannel`, which filters by the tile id. Nothing waits for the tile, so an unknown id is silently ignored.
- A tile fires triggers with `triggerEvent(EventTriggers.xxx())` (`OnScrolled` is the example of a trigger that is fired from a composable effect). New triggers need a schema in `.../event/trigger/triggers/`, a factory in `EventTriggers.kt`, an entry in `defaultEventTriggerSerializers`, and `@Triggers` on the schemas that fire them; the KSP `TriggerRegistryTest` fails otherwise.
- `AdaptiveVisibilityTileSchema` is the closest precedent for a container that conditionally composes its children.
- Compose has `Animatable`, `AnimatedVisibility`, `AnimatedContent`, `Crossfade`, `Modifier.graphicsLayer`, `rememberInfiniteTransition` and `SeekableTransitionState`. `InfiniteTransition` cannot be paused or stopped, which is why a custom controller is needed. The exact signatures for the Compose version in `gradle/libs.versions.toml` are confirmed from the official documentation at implementation time, never from memory.

See proposal.md for motivation and scope.

## Goals / Non-Goals

**Goals:**
- One controller model for play, pause, resume, stop, seek, speed, direction, delay and iterations, usable by any tile that wants it.
- State-driven tiles (`AnimatedVisibility`, `AnimatedContent`) that behave like their Compose counterparts, so a Compose developer can predict them.
- No recomposition of the children on every frame.
- Every parameter, trigger and edge case documented and demoed (Rules 8 and 11).

**Non-Goals:**
- Everything listed as out of scope in the proposal.
- Persisting animation progress across process death: the tile restarts from its schema state (`autoPlay` decides whether it runs).

## Decisions

### 1. Three tiles, five events, four triggers
`AnimatedVisibility`, `AnimatedTransform` and `AnimatedContent`, because they have different state models: visibility and content are state-driven, transform is time-driven. Looping animation is `AnimatedTransform` with infinite iterations, so pause and stop work the same for a finite and an infinite run. One event per verb (`PlayAnimation`, `PauseAnimation`, `ResumeAnimation`, `StopAnimation`, `SeekAnimation`) mirrors the one-class-per-command style of the scroll events and keeps each schema flat. *Alternative:* one `ControlAnimation` event with a sealed action, as the scroll event does with `Where`; easy to switch to if preferred, and flagged below.

### 2. A progress controller, not `InfiniteTransition`
The controller wraps an `Animatable<Float>` for progress 0 to 1. A coroutine drives iterations: for each iteration it calls `animateTo` with the tween or spring, flips the target for alternate and reverse, and counts. Pause cancels the coroutine and keeps the `Animatable` value, resume starts a new coroutine from that value, stop cancels and optionally `snapTo(0)`, seek stops and `snapTo(fraction)`. A small state enum (idle, running, paused, finished) decides which command has an effect, which gives the no-op rules in the specs. The controller lives in `mosaic-client/.../foundation/animation/AnimationController.kt` and is plain Kotlin over `Animatable`, so it can be unit tested with a controlled `MonotonicFrameClock`.

### 3. Transform values are applied in a draw-phase layer
`AnimatedTransform` reads the progress inside `Modifier.graphicsLayer { ... }`, so a frame invalidates drawing only and the children are not recomposed. Properties are interpolated linearly between consecutive frames (`from`, keyframes sorted by fraction, `to`); easing and spring shape the progress itself, not each property. Translation is in dp converted with the current density, rotation in degrees, and the transform origin defaults to the center. A property absent from both sets is not touched, which keeps the layer cheap.

### 4. Schema shape (proposal, to be approved)
- `AnimationDirection`: `Normal`, `Reverse`, `Alternate`.
- `AnimationIterations`: sealed, `Finite(count)` and `Infinite`.
- `AnimatedValuesSchema`: optional `alpha`, `rotationX`, `rotationY`, `rotationZ`, `scaleX`, `scaleY`, `translationX`, `translationY` and `transformOrigin` (fractions of width and height).
- `AnimationKeyframeSchema(fraction, values)`.
- `AnimatedTransformTileSchema(from, to, keyframes, spec, iterations, direction, delayMillis, autoPlay, tiles)` plus the base tile fields.
- `AnimatedVisibilityTileSchema(visible, enter, exit, tiles)`; new variants `ScaleIn`, `ExpandIn`, `ScaleOut`, `ShrinkOut`.
- `AnimatedContentTileSchema(currentKey, contents: List<AnimatedContentEntry(key, tiles)>, transition)`.
- Control events: `PlayAnimationEventSchema(tileId, fromStart, reverse, speed)`, `PauseAnimationEventSchema(tileId)`, `ResumeAnimationEventSchema(tileId)`, `StopAnimationEventSchema(tileId, reset)`, `SeekAnimationEventSchema(tileId, fraction)`.
- Triggers: `OnAnimationStart`, `OnAnimationEnd`, `OnAnimationRepeat` (iteration number as incoming data, no property), `OnAnimationCancel`.
Every new field has a default or is required by design, and nothing existing changes, so old servers keep working. A new client reads old JSON without issue; an old client receiving a new tile or variant does not know it, so `OlderClientCompatibilityTest` is extended to state exactly that behavior.

### 5. Broadcast delivery and the tile's local state
`PlayAnimation` and friends publish an `AnimationScreenTilesBroadcastData` (a sealed set of commands carrying the tile id) and fire `onSuccess`, like `ScrollColumnTileEventRunner`. `AnimatedTransform` owns its controller in the renderer through `remember`, listens with `observeScreenTileBroadcastChannel` and fires triggers from the controller callbacks. `AnimatedVisibility` keeps a local `visible` state seeded from the schema; a schema update replaces it, and `PlayAnimation` sets it to true (or false with `reverse`). Other control events do nothing on it. `AnimatedContent` ignores control events. The holder keeps the schema only; no extra holder state.

### 6. Edge cases fixed in the specs
Unknown tile id is silent, as in scroll. `iterations <= 0` counts as one. `speed <= 0` counts as 1 and only scales a tween. `seek` clamps to 0..1 and pauses. Removing a running tile cancels it and fires `OnAnimationCancel` from the effect's disposal. Unknown or duplicate `currentKey` is handled as the spec says, with a logged warning.

## Risks / Trade-offs

- Items the developer must approve before code (AGENTS.md Rule 6): the schema shape in decision 4, the choice of five events over one sealed event, `OnAnimationRepeat` carrying its data instead of a property, `AnimatedVisibility` reacting to `PlayAnimation`, and `autoPlay` defaulting to false.
- `translation` in dp and `rotation` in degrees are fixed units; a different unit would need a new field.
- A spring spec has no fixed duration, so `OnAnimationEnd` for a spring fires when the `Animatable` settles; `speed` does not apply to it.
- Pausing cancels the animation coroutine; if Compose changes `Animatable.stop` semantics, the controller tests catch it because they assert the exact progress after pause and resume.
- Animation state is not restored after process death, which is acceptable for decorative motion but means a paused animation restarts from its schema state.
- Showroom demos run in the Wasm canvas, where frame pacing differs from desktop; assertions on exact values belong in the desktop unit tests with a controlled clock, and the Playwright runs only confirm what is visibly happening.

## Confirmed Compose API (task 1.1)

Read from the official reference pages (developer.android.com) for the Compose line in use:
- `Animatable.animateTo(targetValue, animationSpec = spring, initialVelocity, block)` returns an `AnimationResult`; `snapTo` sets the value at once and cancels a running animation; `stop()` cancels the running animation and does not jump to the target; `value` and `isRunning` are readable. Cancelling the coroutine that runs `animateTo` leaves the value at its last frame; the pages do not state this outright, so the controller tests assert it.
- `scaleIn(animationSpec, initialScale = 0f, transformOrigin = Center)`, `scaleOut(animationSpec, targetScale = 0f, transformOrigin = Center)`, `expandIn(animationSpec, expandFrom = BottomEnd, clip = true, initialSize = { IntSize(0, 0) })`, `shrinkOut(animationSpec, shrinkTowards = BottomEnd, clip = true, targetSize = { IntSize(0, 0) })`.
- `AnimatedVisibility(visible, modifier, enter = fadeIn() + expandIn(), exit = shrinkOut() + fadeOut(), label, content)`; content is removed after every exit animation finishes. The first-composition behavior for `visible = true` is not stated on the page, so the renderer tests assert it.
- `AnimatedContent(targetState, modifier, transitionSpec, contentAlignment, label, contentKey, content)`; states with the same content key do not animate; `ContentTransform(targetContentEnter, initialContentExit, ...)` is built with `togetherWith`.
- `GraphicsLayerScope`: `alpha`, `rotationX`, `rotationY`, `rotationZ` (degrees), `scaleX`, `scaleY`, `translationX`, `translationY` (pixels, so dp values are converted with the density), `transformOrigin` (default center), `cameraDistance` (pixels).
- `tween(durationMillis, delayMillis, easing)` and `spring(dampingRatio, stiffness, visibilityThreshold)`.
Not confirmed from the pages and therefore covered by tests instead: the `Modifier.graphicsLayer {}` signature (used as in the rest of the client), first-composition behavior of `AnimatedVisibility`, and the numeric default constants.

## Implementation notes

- `transformOriginX` and `transformOriginY` are fields of the `AnimatedTransform` tile (default 0.5), not of `AnimatedValuesSchema`, because the pivot does not change over the animation.
- The controller drives a 0..1 time position with Compose `animate(...)` instead of `Animatable`; a tween runs linearly and the easing is applied to the drawn progress, so pause and resume keep the exact remaining time. Seek sets the time position and leaves the run paused.
- `AnimatedVisibility` and `AnimatedContent` observe their `MutableTransitionState` (`ObserveTransitionTriggers`) to fire start, end and cancel; retargeting mid-transition fires cancel and then start. This path is not covered by a unit test and is checked in the showroom demos.
