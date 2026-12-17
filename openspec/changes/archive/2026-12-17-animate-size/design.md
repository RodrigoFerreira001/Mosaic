# Design

## Context

Read in code: `AnimatedVisibilityTileRenderer` wraps Compose `AnimatedVisibility(visibleState, enter, exit)` in a `Box`; `AnimationSchemaExtensions` maps `FadeIn`, `SlideIn*`, `ScaleIn` and `ExpandIn` (and the exit twins) to Compose. In Compose only `expandIn`/`shrinkOut` (and the horizontal/vertical variants) change the measured size; fade, slide and scale are draw-only, so with them the layout takes the final size on the first frame. `AnimatedContentTileRenderer` passes `using(null as SizeTransform?)`. This was also seen in the showroom: after Show the buttons below moved to their final position at once. Whether `ExpandIn` alone animates smoothly in the Wasm client is to be observed first (task 1.1), since that decides if the cause is only missing size transitions.

## Goals / Non-Goals

**Goals:**
- One opt-in field that makes the real size animate, for show/hide and for key swaps.
- No change for payloads without the field.

**Non-Goals:**
- Animating arbitrary `width`/`height` of any tile or of `AnimatedTransform` (per-frame layout; separate decision).
- Changing the existing enter/exit variants or their defaults.
- A size animation for tiles that are not `AnimatedVisibility`/`AnimatedContent`.

## Decisions

- **Field shape:** `animateSize: AnimationSpecSchema? = null` on both schemas (reuses Tween/Spring). Alternative considered: a boolean with a fixed spec; rejected because the spec is the only thing the author tunes and reuse costs nothing.
- **AnimatedVisibility:** when set, add a vertical-and-horizontal-aware `expandIn` to the enter and `shrinkOut` to the exit with the given spec anchored to the top (`Alignment.Top`) and clipped to the animated height, so the content is revealed downward instead of drawing over the tiles above. Alternative: `Modifier.animateContentSize` on the outer `Box`; rejected because the child leaves composition only after the exit ends, so the shrink would run after the exit instead of with it.
- **AnimatedContent:** replace `null` by `SizeTransform { _, _ -> spec }`. Alternative: `animateContentSize` on the wrapper; rejected because it also animates unrelated child-size changes.
- **Triggers:** untouched; the size animation rides on the same transition state.
- **Compatibility:** additive field with default `null`, so `OlderClientCompatibilityTest` gets a case; old clients keep the instant change.

## Risks / Trade-offs

- [`expandIn` anchors to a corner and can look wrong for centered content] → expose the existing `expandFrom` choice only if the observed result needs it, otherwise document the corner.
- [Wasm frame time makes the smoothness hard to judge in screenshots] → verify by sampling the neighbor's position at several instants and checking it moves monotonically.
- [Combining `animateSize` with an explicit `ExpandIn` doubles the size animation] → the renderer skips adding its own expand when the list already has one; documented on the page.

## Open Questions

- Whether `animateSize` should also accept a direction (vertical only) is left until the demo shows the need.
