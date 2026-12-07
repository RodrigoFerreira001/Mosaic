# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations` through `parity-navigation-bars` changes for the schemas, resolvers and conventions this change reuses.

- **Renderers pass little.** The progress renderers call `CircularProgressIndicator(modifier, progress)` and the same for linear, with and without `progress`; `BadgeTileRenderer` passes `modifier` and the content; `MenuTileRenderer` passes `modifier`, `expanded`, a fixed `shape = MaterialTheme.shapes.large`, a `heightIn(max = 400.dp)` and the dismiss event; `TooltipTileRenderer` passes position, caret, width, shape and colors only.
- **SearchBar is a custom composition.** `SearchBarTileRenderer` builds a `Surface` + `BasicTextField` (not the M3 `SearchBar`) with a private composable that already takes `shape`, `color` and `contentColor`, with fixed defaults, and a 56dp height.
- **Overlays are built from events.** `DisplayDialog`, `DisplayBottomSheet`, `DisplayModalBottomSheet` and `DisplaySnackbar` carry the overlay's options; the runner calls `tilesOverlaysEditor.addDialog` (and the sheet equivalents), `ScreenTileHolder` turns that into a holder-level `StackableOverlay`, `toSchema()` produces `ScreenTileSchema.StackableOverlay`, and `ScreenTileRenderer` draws it: a `BasicAlertDialog` with a hand-made `Surface` (large shape, `surface` color, 24dp padding), a custom `BottomSheet` and a `ModalBottomSheet` with `dragHandle = null`, `sheetMaxWidth = 400.dp` and a `SheetContent` that draws the drag handle when cancellable. The snackbar goes through a screen broadcast to a `SnackbarHostState` and a default `SnackbarHost`.
- **Slots are held by holders.** `TopAppBarTileHolder` and `PullToRefreshTileHolder` keep slot tiles as `TileHolder`s and `getTileSchema()` copies them back. `badgedWith` already wraps an icon or a label in a `BadgedBox` from a badge text.
- **Triggers.** Open and close pairs exist for the date, time and dropdown pickers (`OnDropdownListOpen`/`OnDropdownListClose`), registered as object triggers in `MosaicSerializer.defaultEventTriggerSerializers` with a factory in `EventTriggers` and listed in `@Triggers`.
- **Ready schemas.** `MenuItemColorsSchema`, `BorderStrokeSchema`, `ElevationSchema`, `ShapeSchema` and `ColorSchema` exist; `Popup` already names `focusable`, `dismissOnBackPress` and `dismissOnClickOutside`.

## Goals / Non-Goals

**Goals**
- Carry the serializable `missing` rows of the feedback tiles and overlays, with the current look when absent.
- A badge on an `Icon` or `IconButton`, and a docked suggestions dropdown on `SearchBar`.

**Non-Goals**
- The navigation drawer (it travels through the Screen model chain), the full-screen search bar, the sheets' window insets, the Expressive and wavy indicators.
- Changing the existing triggers or the way an overlay is displayed, stacked and dismissed.

## Decisions

### D1. Fields, defaults and what each ignores
| Tile or event | New fields (all `= null`) | When absent |
|---|---|---|
| `Badge` | `containerColor`, `contentColor: ColorSchema?` | `BadgeDefaults.containerColor`, content color follows the container |
| `Icon`, `IconButton` | `badge: TileSchema?` | no badge |
| `CircularProgressIndicator` | `color`, `trackColor: ColorSchema?`, `strokeWidth: Int?`, `strokeCap: StrokeCapSchema?` | the defaults of the determinate or indeterminate form |
| `LinearProgressIndicator` | `color`, `trackColor`, `strokeCap` | the defaults of the determinate or indeterminate form |
| `Menu` | `offsetX`, `offsetY: Int?`, `focusable`, `dismissOnBackPress`, `dismissOnClickOutside: Boolean?`, `shape: ShapeSchema?`, `containerColor: ColorSchema?`, `tonalElevation`, `shadowElevation: ElevationSchema?`, `border: BorderStrokeSchema?`, `colors: MenuItemColorsSchema?`, `contentPadding: PaddingSchema?`; items: `enabled: Boolean?` | the current look (large shape, 400dp max height), `PopupProperties` defaults |
| `Tooltip` | `tonalElevation`, `shadowElevation: ElevationSchema?`, `focusable`, `enableUserInput`, `hasAction: Boolean?` | `0.dp`, `false`, `true`, `false` |
| `SearchBar` | `shape`, `containerColor`, `contentColor`, `tonalElevation`, `shadowElevation`, `border`, `suggestions: SerializableImmutableList<TileSchema>?`, `expanded: Boolean?` | the current look; no suggestions; collapsed |
| `DisplayDialog` | `appearance: DialogAppearanceSchema?` (`shape`, `containerColor`, `contentColor`, `tonalElevation`) | large shape, `surface` color |
| `DisplayBottomSheet`, `DisplayModalBottomSheet` | `appearance: SheetAppearanceSchema?` (`shape`, `containerColor`, `contentColor`, `tonalElevation`, `scrimColor`, `maxWidth`, `dragHandle`) | the current look; `scrimColor` only on the modal sheet, ignored by the other |
| `DisplaySnackbar` | `appearance: SnackbarAppearanceSchema?` (`containerColor`, `contentColor`, `actionContentColor`, `dismissActionContentColor`, `shape`) | `SnackbarDefaults` |

Where the current renderer is not the Compose default (the menu's large shape, the dialog's `surface` color and large shape, the sheets' 400dp width), absent keeps the current look, not the Compose default, so no deployed screen changes. Elevations are `ElevationSchema` (dp or level), widths and offsets dp `Int`.

`colors`, `contentPadding` and the popup properties of `Menu` are tile-level for every item, like the bar items' `colors`; `enabled` is per item.

### D2. Badge colors and the badge slot
`Badge` passes the two colors to `Badge(containerColor, contentColor)`; an absent `contentColor` follows the container color through `contentColorFor`, as Compose does. The slot is `badge: TileSchema?` on `Icon` and `IconButton`. The renderer wraps the icon (inside the button for `IconButton`) in `BadgedBox(badge = { RenderChild(badge) }) { icon }`, so the badge overlaps the icon and does not change the host's size, and the host's click events keep working because the `BadgedBox` is inside the clickable. The shared `badgedWith` helper in `extensions` gains a tile-slot variant; the text-based one stays for the bar items and tabs. The host holders keep the badge as a `TileHolder` and return it from `getTileSchema()`, and expose it to `getTileHolder` the way `PullToRefresh` exposes its indicator (not in `tiles`, so the lists that `AddTiles` mutates are untouched).

### D3. Progress indicators
`StrokeCapSchema` is `BUTT`, `ROUND`, `SQUARE`, mapping to `StrokeCap`. The renderers call the determinate overload when `progress` is set and the indeterminate one when not, passing only the values that are set: because the Compose defaults differ by form (`LinearStrokeCap`, `CircularDeterminateStrokeCap`, `CircularIndeterminateStrokeCap`, track colors), absent values use the `ProgressIndicatorDefaults` of the form in use. `gapSize`, the stop indicator and the wavy forms are not carried.

### D4. Menu
`offsetX` and `offsetY` build the `DpOffset`; the three popup booleans build `PopupProperties` over its defaults; `shape` defaults to the current `MaterialTheme.shapes.large`. `colors` resolves with `MenuItemColorsSchema.resolve(MenuDefaults.itemColors())`, applied to every `DropdownMenuItem` with its `enabled` and `contentPadding`. A disabled item fires no `OnMenuItemClick` because Compose does not invoke `onClick` for a disabled item.

### D5. Tooltip
`tonalElevation`, `shadowElevation`, `focusable`, `enableUserInput` and `hasAction` go to `PlainTooltip` and `TooltipBox` as the sources of Material 3 `1.12.0-alpha03` define them. `OnTooltipDismiss` is a new object trigger, fired from `TooltipBox`'s `onDismissRequest` only when an event for it is declared (otherwise the parameter stays `null`, as now). The caret shape stays tied to `showCaret`, so the `caretShape` row is `mapped` through `showCaret`.

### D6. SearchBar suggestions and expanded state
The tile keeps its custom field. `suggestions` are child tiles held by the holder in `tiles` (a list the holder owns, so `AddTiles` and `UpdateTiles` work), and `expanded` is part of the schema the holder updates through a `SearchBarTileEvents.OnExpandedChanged(expanded)` event, like `selected` in the bar tiles. The renderer draws the dropdown as a `Popup` anchored under the field, as wide as the field, containing a `Surface` with the field's shape, color, elevation and border and a `Column` of the suggestions, only while `expanded` and `suggestions` is not empty.

Opening: the field's `interactionSource` focus state expands the tile when it has suggestions. Closing: submitting a search, the popup's outside tap and Back dispatch the collapse. Expanding and collapsing fire the object triggers `OnSearchBarExpand` and `OnSearchBarCollapse` (the pair convention of the dropdown and picker tiles) once per change, and only when an event for them is declared. The server sets `expanded` with `UpdateTiles`, like `Menu` and `Popup`. `ExpandedFullScreenSearchBar` is not carried.

### D7. Overlay appearance path
Each appearance is a small `@Serializable` data class in the style package with every field nullable. The chain adds one optional parameter at each hop: the event schema and its builder; the runner; `TilesOverlaysEditor.addDialog`, `addBottomSheet`, `addModalBottomSheet` (a defaulted parameter, so other callers are untouched); the holder-level `StackableOverlay` and its `toSchema()`; `ScreenTileSchema.StackableOverlay`; and `ScreenTileRenderer`, which applies each field over the current look. The dialog `Surface` takes `shape`, `containerColor`, `contentColor` and `tonalElevation`; the modal sheet passes them to `ModalBottomSheet` (with `scrimColor` and `sheetMaxWidth`); the non-modal sheet takes the same except the scrim. `dragHandle`: `true` always draws the handle, `false` draws neither handle nor spacer, `null` keeps the rule (handle when cancellable, a 44dp spacer otherwise).

### D8. Snackbar
The screen's snackbar broadcast carries the appearance, and the snackbar is shown through a `SnackbarVisuals` implementation that holds it. The screen's `SnackbarHost` renders each snackbar with `Snackbar(snackbarData, ...)` using the visuals' appearance for the colors and shape, so a snackbar without an appearance renders as the default host renders it. The action and dismissal callbacks and triggers are unchanged.

### D9. Matrix
The feedback rows flip to `mapped` with their field. `ModalNavigationDrawer`'s `gesturesEnabled` and `scrimColor` stay `missing`, with the reason that the drawer travels through the Screen model chain and waits for the `NavigationDrawer` tile (front B); `contentWindowInsets` of the sheets stays `missing` with the reason that it is left for a later change. `BasicAlertDialog.properties` becomes `mapped` through `isCancellable` and `usePlatformDefaultWidth`, and the sheets' `sheetGesturesEnabled` and `properties` through `isCancellable`, with a note that the secure policy and similar flags are not carried. The `Popup` rows are unchanged.

### D10. Test strategy
Core serialization tests per schema and event (round trip, untouched encodes no new key, old payload decodes); server builder tests; client `jvmTest` pixel and semantics tests as in earlier families: colors by sampled pixels, stroke width and cap by bounds, offsets by bounds, badge position relative to its host, disabled menu item firing nothing, tooltip trigger, suggestions drawn under the field and the expand and collapse triggers, and overlay appearance by rendering a screen with the overlay in it. Test runs use one limited JVM and release it afterwards.

### D11. Version
The roadmap ships as 2.0.0; this change does not touch `gradle/libs.versions.toml`.

## Risks / Trade-offs

- **The overlay chain has several hops**, each with a defaulted parameter; a missed hop would drop the appearance silently, so the tests render a whole screen for each overlay kind.
- **SearchBar popup behavior** (focus, outside tap, Back) differs across platforms; the tests cover the desktop and the KDoc states the rule, and the docked dropdown is the only variant.
- **Alpha API.** `OnTooltipDismiss` depends on `TooltipBox.onDismissRequest`; if the signature in use cannot report a dismissal, the task pauses for a decision instead of dropping the trigger.
- **Tile-level menu colors** cannot style one item differently, the same simplification as the bar items.

## Migration Plan

Additive. Deployed screens keep rendering; a screen that uses a new field, appearance or trigger needs a client of this version. No data migration.

## Open Questions

None.
