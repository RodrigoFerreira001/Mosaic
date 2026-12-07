# Proposal

## Why

The feedback tiles (`Badge`, `Menu`, `Popup`, `Tooltip`, `SearchBar`, `CircularProgressIndicator`, `LinearProgressIndicator`) and the screen overlays (dialog, bottom sheet, modal bottom sheet, snackbar) pass little to their Material 3 composables. The parity matrix (`.claude/context/parity-matrix.md`) lists their colors, shapes, elevations, borders, offsets and popup properties as `missing`. Three gaps are felt in practice: a badge can only be a standalone tile or sit on a tab or bar item, so an icon or an icon button cannot carry a notification count; a `SearchBar` is only an input field, so suggestions need a hand-built `LazyColumn` driven by `filterChildrenByTerm`; and the overlays cannot be themed, so a bottom sheet, a dialog and a snackbar always look the same.

## What Changes

- **`Badge`**: `containerColor` and `contentColor`. **Badge slot**: `Icon` and `IconButton` gain an optional `badge` tile, drawn at the top end of the host like `BadgedBox`, generalizing the `badgedWith` helper that already serves the bar items and tabs.
- **`CircularProgressIndicator` and `LinearProgressIndicator`**: `color` and `trackColor`; `strokeWidth` (circular only) and `strokeCap` (`BUTT`, `ROUND`, `SQUARE`).
- **`Menu`**: `offsetX` and `offsetY`, the popup properties (`focusable`, `dismissOnBackPress`, `dismissOnClickOutside`, as `Popup` already names them), `shape`, `containerColor`, `tonalElevation`, `shadowElevation`, `border`, and for the items `colors` (`MenuItemColorsSchema`), `contentPadding` and a per-item `enabled`.
- **`Tooltip`**: `tonalElevation`, `shadowElevation`, `focusable`, `enableUserInput`, `hasAction` and an `OnTooltipDismiss` trigger for the dismiss request. The caret shape stays tied to `showCaret`.
- **`SearchBar`**: `shape`, `containerColor`, `contentColor`, `tonalElevation`, `shadowElevation` and `border`; and a docked **suggestions** dropdown: `suggestions` (a tile block) and `expanded`, with `OnSearchBarExpand` and `OnSearchBarCollapse` triggers. The field opens the dropdown when focused, and search, a tap outside or Back closes it; the server can also set `expanded` with `UpdateTiles`.
- **Screen overlays**: an `appearance` on `DisplayDialog` (shape, container and content color, tonal elevation), on `DisplayBottomSheet` and `DisplayModalBottomSheet` (shape, container and content color, tonal elevation, `scrimColor` for the modal one, `maxWidth`, `dragHandle`), and on `DisplaySnackbar` (container, content, action content and dismiss action content colors, shape). The values travel through the event, the runner, the overlay editor and the screen holder to the renderer.
- **Matrix**: the `Popup` rows are already all `mapped` and the tile does not change. The `ModalNavigationDrawer` rows stay `missing` with a reason (see Out of Scope).
- The tile catalog, the events catalog, skills, showroom pages and parity matrix are updated for every tile and event touched, with a demo per new parameter. Every new field is optional, so a payload that omits them renders as before.

## Capabilities

### New Capabilities

- `badge-slot`: the `Badge` colors and the `badge` slot of `Icon` and `IconButton`.
- `progress-indicator-tiles`: colors, stroke width and stroke cap of the two progress indicators.
- `menu-and-tooltip-tiles`: the new parameters of `Menu` and `Tooltip`, and the `OnTooltipDismiss` trigger.
- `search-bar-tile`: the appearance of `SearchBar`, its suggestions dropdown, the expanded state and its triggers.
- `screen-overlay-appearance`: the appearance of the dialog, the two sheets and the snackbar.

### Modified Capabilities

None.

## Impact

- **Modules**: `mosaic-core` (the tile schemas, three overlay appearance schemas, `StrokeCapSchema`, three triggers and the four `Display*` event schemas), `mosaic-server` (the builders, the DSL and the event builders), `mosaic-client` (the renderers, the `Icon`, `IconButton` and `SearchBar` holders, the overlay editor, the screen holder and renderer, the snackbar broadcast), `sample-server` (the detail pages of the seven tiles and four events).
- **Rule 8 sync targets**: the seven tiles, `Icon`, `IconButton` and the four events in KDoc, `tiles-catalog.md`, `events-catalog.md`, `skill/mosaic-server`, the showroom and the parity matrix; `architecture.md` and `skill/mosaic` for the overlay appearance path and the badge slot.
- **Compatibility**: additive. A client older than this change cannot decode a screen that uses the new fields or triggers.
- **Dependencies**: none added.

## Out of Scope

- `ModalNavigationDrawer` `scrimColor` and `gesturesEnabled`: the drawer is configured by the Screen and its content travels through `ScreenResponse`, `ScreenModel` and `ChangeScreenState`. Carrying two fields there changes that model chain, so they wait for the `NavigationDrawer` tile of front B, and the two matrix rows stay `missing` with that reason.
- The full-screen expanded search bar (`ExpandedFullScreenSearchBar`) and the `contentWindowInsets` of the sheets.
- `Badge` as a slot on other hosts (`Image`, `AsyncImage`, `Button`, `FloatingActionButton`) and the wavy and Expressive progress indicators.
- Hoisted state, `interactionSource` and other non-serializable parameters, already catalogued.
