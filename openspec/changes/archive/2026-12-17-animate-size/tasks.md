# Tasks

## 1. Investigation

- [ ] 1.1 Observe in the Wasm showroom whether `ExpandIn`/`ShrinkOut` alone grows the layout smoothly, and record the neighbor positions over time for Fade+Slide, Fade+Scale and Expand
- [x] 1.2 Check in Compose 1.13 sources (version in `gradle/libs.versions.toml`) the exact `expandIn`/`shrinkOut` and `SizeTransform` signatures used

## 2. Core

- [x] 2.1 Add `animateSize: AnimationSpecSchema? = null` to `AnimatedVisibilityTileSchema` and `AnimatedContentTileSchema` with KDoc (behavior, default, interaction with `ExpandIn`)
- [x] 2.2 Serialization test and an `OlderClientCompatibilityTest` case for the new field

## 3. Server

- [x] 3.1 Add `animateSize` to both builders and DSL functions, with builder tests

## 4. Client

- [x] 4.1 `AnimatedVisibilityTileRenderer`: add the size transition to enter and exit when the field is set, without duplicating an explicit expand/shrink
- [x] 4.2 `AnimatedContentTileRenderer`: use a `SizeTransform` with the spec when set, keep `null` otherwise
- [x] 4.3 Renderer tests: size changes progressively with the clock paused, jumps without the field, reverses on interruption, triggers unchanged

## 5. Documentation (AGENTS.md rules 8 and 10)

- [x] 5.1 `tiles-catalog.md` entries for both tiles (parameter row, DSL snippet, notes)
- [x] 5.2 `parity-matrix.md` rows for the new parameter on both tiles
- [x] 5.3 `skill/mosaic-server/references/tiles.md` and `SKILL.md`, plus `skill/mosaic-client` and `skill/mosaic` if the animation mechanism text changes
- [x] 5.4 `grep` for stale statements that say fade/slide/scale change the layout or that the content swap never animates size

## 6. Showroom (rule 11)

- [x] 6.1 `AnimatedVisibility` page: demo of a card that expands pushing the tiles below, a `propertyGuide` entry for `animateSize` with demos for tween, spring, off, repeat and reset
- [x] 6.2 `AnimatedContent` page: demo with keys of different height, `propertyGuide` entry for `animateSize`
- [x] 6.3 Fix any existing text that describes the jump

## 7. Verification

- [x] 7.1 Run `:mosaic-core:jvmTest`, `:mosaic-server:test`, `:mosaic-client:jvmTest`, `:sample-server:test` and the Wasm/Android/iOS klib compile checks
- [ ] 7.2 Playwright on the Wasm client at 1440x900 and 390x844: neighbors move progressively on show and hide, interruption, empty, repeat, reset; report only what was seen
- [x] 7.3 Stop the dev servers and free Gradle/Java/Chrome processes started here
