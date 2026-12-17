# Proposal

## Why

Showing, hiding or swapping a tile does not make the layout grow or shrink smoothly. In the showroom, `AnimatedVisibility` with `FadeIn` plus `SlideInVertically` or `ScaleIn` takes its final size on the first frame: the tiles below jump to their final position and the container stretches at once, and only then does the visual effect run. The cause, read in `AnimatedVisibilityTileRenderer` and `AnimationSchemaExtensions`, is that only `ExpandIn`/`ShrinkOut` animate the measured size; fade, slide and scale are draw-only. `AnimatedContent` disables size animation explicitly (`using(null as SizeTransform?)`), so a swap between keys of different height also jumps.

## What Changes

- New optional `animateSize` parameter (an `AnimationSpecSchema`, default `null` = today's behavior) on `AnimatedVisibility` and `AnimatedContent`. When set, the tile's real measured size grows or shrinks along that spec: neighbors are pushed and the parent container stretches progressively.
- `AnimatedVisibility`: the size follows the enter and exit in parallel (the size is animated while fade/slide/scale run), in both directions.
- `AnimatedContent`: the size of the tile animates between the sizes of the outgoing and incoming keys.
- Server DSL, KDoc, catalogs, skills, parity matrix and showroom pages updated for both tiles (AGENTS.md rules 8, 10 and 11). The showroom gains a demo of a card that expands pushing the tiles below, plus the empty, repeat and reset cases.
- Additive and backward compatible: old clients ignore the new field and keep the instant size change.

## Capabilities

### New Capabilities
- `animation-size`: animating the real measured size of `AnimatedVisibility` and `AnimatedContent` through `animateSize`.

### Modified Capabilities

## Impact

- `mosaic-core`: `AnimatedVisibilityTileSchema`, `AnimatedContentTileSchema` (new field, KDoc, `OlderClientCompatibilityTest`).
- `mosaic-server`: both tile builders and DSL functions.
- `mosaic-client`: both renderers.
- Docs: `tiles-catalog.md`, `parity-matrix.md`, the three skills, showroom pages of both tiles.
- No version bump (stays 2.0.1) and no new module.
