# Tasks

## 1. Badge colors and the badge slot

- [x] 1.1 In `mosaic-core` add `containerColor` and `contentColor` to `BadgeTileSchema` and `badge: TileSchema? = null` to `IconTileSchema` and `IconButtonTileSchema`, with KDoc (the badge is a child tile drawn at the top end of the host; the content color follows the container color); verify with core tests that each tile round-trips with and without the fields, untouched tiles encode none and older payloads decode.
- [x] 1.2 Add the parameters to the `Badge`, `Icon` and `IconButton` builders and DSL (the badge as a tile block like the other slots) with KDoc; verify with `mosaic-server` tests that each reaches the schema and untouched tiles have none.
- [x] 1.3 In `mosaic-client` pass the colors in `BadgeTileRenderer`, add a tile-slot variant to the shared `badgedWith` extension, keep the badge `TileHolder` in `IconTileHolder` and `IconButtonTileHolder` and their builders (returned by `getTileSchema()` and found by `getTileHolder`, not listed in `tiles`), and wrap the icon in `BadgedBox` in `IconTileRenderer` and `IconButtonTileRenderer`; verify the client compiles and the existing client tests pass.
- [x] 1.4 Add `jvmTest` tests: the badge container color by pixel and the content color following it, a badge drawn at the top end of an icon and of an icon button without changing the host's size, the button's click still firing, the holder keeping and returning the badge and finding it by id, and a host with no badge rendering as before; verify they pass.
- [x] 1.5 Sync the docs: catalog entries and skill reference of `Badge`, `Icon` and `IconButton`, the `badge` slot mechanism in `architecture.md` and `skill/mosaic`, the matrix rows flipped to `mapped`, and the three showroom pages with a demo per parameter; verify every new field appears in each of them.

## 2. Progress indicators

- [x] 2.1 In `mosaic-core` add `StrokeCapSchema` (`BUTT`, `ROUND`, `SQUARE`) and `color`, `trackColor` and `strokeCap` to both progress schemas and `strokeWidth` to the circular one, all `= null`, with KDoc (the defaults depend on the determinate or indeterminate form); verify with core tests that both tiles round-trip with and without the fields, untouched tiles encode none and older payloads decode.
- [x] 2.2 Add the parameters to the two builders and DSL with a helper per `StrokeCapSchema` value and KDoc; verify with `mosaic-server` tests that each reaches the schema and untouched tiles have none.
- [x] 2.3 Wire the parameters in the two renderers, determinate and indeterminate, falling back to the `ProgressIndicatorDefaults` of the form in use for a value left out; verify the client compiles and the existing client tests pass.
- [x] 2.4 Add `jvmTest` tests: the color and the track color of each indicator determinate by pixel, the color indeterminate, the circular stroke width by bounds, the stroke cap changing the ends, and an untouched indicator rendering as before in both forms; verify they pass.
- [x] 2.5 Sync the docs of the two tiles: catalog entries and skill reference, the matrix rows flipped to `mapped`, and the showroom pages with a demo per parameter; verify every new field appears in each of them.

## 3. Menu

- [x] 3.1 In `mosaic-core` add to `MenuTileSchema` `offsetX`, `offsetY`, `focusable`, `dismissOnBackPress`, `dismissOnClickOutside`, `shape`, `containerColor`, `tonalElevation`, `shadowElevation`, `border`, `colors` and `contentPadding`, and `enabled` to `MenuItem`, all `= null`, with KDoc (absent keeps the current look; a disabled item fires no trigger); verify with core tests that the tile round-trips with and without the fields, an untouched tile encodes none and an older payload decodes.
- [x] 3.2 Add the parameters to the `Menu` builder, DSL and item scope with KDoc; verify with a `mosaic-server` test that each reaches the schema and an untouched menu has none.
- [x] 3.3 Wire the parameters in `MenuTileRenderer` over the current look (the large shape and the 400dp height stay the defaults), resolving `colors` over `MenuDefaults.itemColors()`; verify the client compiles and the existing client tests pass.
- [x] 3.4 Add `jvmTest` tests: the dropdown color and shape by pixel, an offset moving the dropdown by bounds, `dismissOnClickOutside = false` keeping it open after a tap outside, a disabled item firing nothing while an enabled one fires `OnMenuItemClick`, the item colors and an untouched menu rendering as before; verify they pass.
- [x] 3.5 Sync the docs of the tile: catalog entry and skill reference, the matrix rows flipped to `mapped`, and the showroom page with a demo per parameter; verify every new field appears in each of them.

## 4. Tooltip

- [x] 4.1 Confirm in the Material 3 `1.12.0-alpha03` sources that `TooltipBox.onDismissRequest` reports a user dismissal, then in `mosaic-core` add `OnTooltipDismissEventTrigger` (registered in `MosaicSerializer` and `EventTriggers`, listed in the tile's `@Triggers`) and `tonalElevation`, `shadowElevation`, `focusable`, `enableUserInput` and `hasAction` to `TooltipTileSchema`, all `= null`, with KDoc; verify with core tests (including `TriggerRegistryTest`) that the tile round-trips with and without the fields, an untouched tile encodes none, an older payload decodes and the trigger is registered; pause and ask if the dismissal cannot be reported.
- [x] 4.2 Add the parameters to the `Tooltip` builder and DSL with KDoc; verify with a `mosaic-server` test that each reaches the schema and an untouched tooltip has none.
- [x] 4.3 Wire the parameters in `TooltipTileRenderer` and fire `OnTooltipDismiss` from `onDismissRequest` only when an event for it is declared; verify the client compiles and the existing client tests pass.
- [x] 4.4 Add `jvmTest` tests: `enableUserInput = false` not showing the tooltip on a hover or long press, the dismiss trigger firing when the tooltip is dismissed and not firing without a declared event, the elevations being accepted and an untouched tooltip rendering as before; verify they pass.
- [x] 4.5 Sync the docs of the tile and the trigger: catalog entry and skill reference, the matrix rows flipped to `mapped` (the caret row through `showCaret`), and the showroom page with a demo per parameter; verify every new field and the trigger appear in each of them.

## 5. SearchBar

- [x] 5.1 In `mosaic-core` add `OnSearchBarExpandEventTrigger` and `OnSearchBarCollapseEventTrigger` (registered in `MosaicSerializer` and `EventTriggers`, listed in `@Triggers`) and `shape`, `containerColor`, `contentColor`, `tonalElevation`, `shadowElevation`, `border`, `suggestions` and `expanded` to `SearchBarTileSchema`, all `= null`, with KDoc (the docked dropdown, what opens and closes it, the triggers); verify with core tests (including `TriggerRegistryTest`) that the tile round-trips with and without the fields, an untouched tile encodes none, an older payload decodes and the triggers are registered.
- [x] 5.2 Add the parameters to the `SearchBar` builder and DSL (the suggestions as a tile block) with KDoc; verify with a `mosaic-server` test that each reaches the schema and an untouched search bar has none.
- [x] 5.3 In `mosaic-client` keep the suggestion holders in `SearchBarTileHolder` (listed in `tiles`) with an `OnExpandedChanged` tile event that updates `expanded`, apply the surface parameters to the field, and draw the dropdown as a `Popup` under the field in `SearchBarTileRenderer`, expanding on focus when there are suggestions, collapsing on search, outside tap and Back, and firing the two triggers once per change only when declared; verify the client compiles and the existing client tests pass.
- [x] 5.4 Add `jvmTest` tests: the field color and shape by pixel, the dropdown drawn under the field only while expanded and with suggestions, focus expanding it and a search collapsing it, the server setting `expanded` through an update, each trigger firing once, a search bar with no suggestions never drawing it, the holder returning the suggestions and the expanded value, and an untouched search bar behaving as before; verify they pass.
- [ ] 5.5 Sync the docs of the tile and the triggers: catalog entry and skill reference, the matrix rows flipped to `mapped`, and the showroom page with a demo per parameter and a suggestions demo; verify every new field and trigger appear in each of them.

## 6. Screen overlay appearance

- [ ] 6.1 In `mosaic-core` add `DialogAppearanceSchema`, `SheetAppearanceSchema` and `SnackbarAppearanceSchema` and an `appearance: ... = null` to `DisplayDialogEventSchema`, `DisplayBottomSheetEventSchema`, `DisplayModalBottomSheetEventSchema` and `DisplaySnackbarEventSchema`, and the same field to the three `ScreenTileSchema.StackableOverlay` classes that carry one, with KDoc (what absent keeps, `dragHandle` and `scrimColor` rules); verify with core tests that each event and overlay round-trips with and without the appearance, untouched ones encode none and older payloads decode.
- [ ] 6.2 Add the `appearance` parameter and helpers to the four event builders and DSL functions with KDoc; verify with `mosaic-server` tests that each reaches the schema and untouched events have none.
- [ ] 6.3 In `mosaic-client` carry the appearance through the four runners, `TilesOverlaysEditor` and its implementation, the holder-level `StackableOverlay` and `toSchema()`, and the screen broadcast and a `SnackbarVisuals` for the snackbar, and apply it in `ScreenTileRenderer` over the current look: the dialog `Surface`, both sheets (`shape`, colors, elevation, `maxWidth`, `dragHandle`, `scrimColor` on the modal one) and the snackbar host; verify the client compiles and the existing client tests pass.
- [ ] 6.4 Add `jvmTest` tests that render a screen with each overlay: the dialog surface color and shape, a modal sheet's shape, color and scrim, a sheet's maximum width and the three `dragHandle` values, a styled snackbar's color with `OnSnackbarAction` still firing, and an overlay with no appearance rendering as before; verify they pass.
- [ ] 6.5 Sync the docs of the four events: `events-catalog.md` entries, the skill reference, the `ModalNavigationDrawer` matrix rows kept `missing` with their reason and the overlay rows flipped to `mapped`, the overlay appearance path in `architecture.md`, and the four showroom pages with a demo per parameter; verify every new field appears in each of them.

## 7. Integration

- [ ] 7.1 Build and test: run the `mosaic-core`, `mosaic-server`, `mosaic-client` and `sample-server` builds and tests on every target in one limited JVM and release every process afterwards; verify all pass and report any failure with its output (the iOS simulator test tasks and the `sample-client` Android manifest and Wasm configuration tasks fail before this change too and are reported as such).
- [ ] 7.2 Compare the screens of the sample server before and after this change with random ids normalized, fetching every listed URL; verify the only differences are the new fields and demo sections on the detail pages of the seven tiles, `Icon`, `IconButton` and the four events, and none elsewhere.
- [ ] 7.3 Confirm the Rule 8 sync for every tile and event touched with a script (KDoc, catalog, skill, showroom, matrix), confirm `gradle/libs.versions.toml` still reads `2.0.0`, and update `ROADMAD.md` (mark `parity-feedback` done and note the drawer rows left for front B's `NavigationDrawer`); verify the script reports no missing entry.

## Workflow follow-up

- Archive the change after the developer checks the feedback tiles and overlays in the sample client.
- The next change in the roadmap is `parity-style`.
