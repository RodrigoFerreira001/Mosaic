# Proposal

## Why

Front B adds the Material 3 components that have no tile. The structural and value-control groups are done; this change is the rest of front B in one go: the buttons, range picker and loading indicator (B.3), the drawers, split button, vertical pager, lazy grids, hero carousel, time input and native search bars (B.4), and the expressive navigation and progress components (B.5). Today a backend cannot ask for a floating action button with a label, a button or icon button that keeps an on/off state, a group of mutually exclusive or multi-select segments, a button row that overflows into a menu, a date range picker or the expressive loading indicator, because none has a tile and none can be assembled from the existing ones (`IconButton` and `Button` have no checked state, and `FloatingActionButton` is icon-only).

## What Changes

- **`ExtendedFloatingActionButton`** tile (icon, text, expanded, size, shape, colors, elevation), covering the four Compose extended FAB sizes.
- **`IconToggleButton`** tile with the default, filled, tonal and outlined variants, `checked`, `enabled`, `colors`, `shape`, `border`, and an optional icon for the checked state.
- **`ToggleButton`** tile with the default, elevated, tonal and outlined variants, `checked`, `enabled`, label and icon, `shapes`, `colors`, `elevation`, `border` and `contentPadding`.
- **`ButtonGroup`** tile with its buttons as `items` of the tile (clickable and toggleable), the overflow menu Compose draws when they do not fit, `expandedRatio`, arrangement and alignment.
- **`SingleChoiceSegmentedButtonRow`** and **`MultiChoiceSegmentedButtonRow`** tiles, with the segments as `items` of the row (the row gives each segment its shape from its position), `space`, and one item schema for `SegmentedButton`.
- **`DateRangePicker`** tile (inline picker) with `startDate`, `endDate`, `displayMode`, `yearRange`, `colors`, `title`, `headline`, `showModeToggle` and a new `OnDateRangeSelected` trigger.
- **`LoadingIndicator`** and **`ContainedLoadingIndicator`** tiles, indeterminate by default and determinate when `progress` is set, with `color` (and `containerColor`, `containerShape` for the contained one).
- **New schemas**: `IconToggleButtonColorsSchema`, `ToggleButtonColorsSchema`, `ToggleButtonShapesSchema`, `SegmentedButtonColorsSchema`, the item schemas of the button group and the segmented rows, with DSL helpers.
- **New triggers**: `OnDateRangeSelected`, `OnButtonGroupItemClick` and `OnSegmentedButtonItemClick`, with their factories in `EventTriggers`.
- Each new tile is registered in `MosaicSerializer`, `MosaicModules` and `@Triggers`, with a Definition, Renderer, Holder and HolderBuilder, a catalog entry, a skill entry, a parity matrix entry and a showroom detail page with a card in the tile catalog.
- **B.4 tiles**: `NavigationDrawerItem`, `ModalNavigationDrawer`, `DismissibleNavigationDrawer`, `PermanentNavigationDrawer`, `SplitButton`, `VerticalPager`, `LazyVerticalGrid`, `LazyHorizontalGrid`, `LazyVerticalStaggeredGrid`, `LazyHorizontalStaggeredGrid`, `HorizontalCenteredHeroCarousel`, `TimeInput`, `DockedSearchBar` and `ExpandedFullScreenSearchBar`, with `GridCellsSchema`, `NavigationDrawerItemColorsSchema`, the split button item schema and the triggers `OnDrawerOpen`, `OnDrawerClose` and `OnSplitButtonItemClick`.
- **B.5 tiles**: `ShortNavigationBar`, `WideNavigationRail`, `FlexibleBottomAppBar`, `CircularWavyProgressIndicator`, `LinearWavyProgressIndicator` and `FloatingActionButtonMenu`, with `NavigationItemColorsSchema`, the item schemas and the trigger `OnFabMenuItemClick`.
- **Not built, recorded in the parity matrix** (decided with the developer): `AlertDialog`, `ModalBottomSheet` and `BottomSheetScaffold` (the `Display*` events cover them), `Scaffold`, and `SecureTextField` (pending).
- The tile count (`57` to `86`) is updated where it is stated.

## Capabilities

### New Capabilities

- `extended-fab-tile`: the `ExtendedFloatingActionButton` tile.
- `navigation-drawer-tiles`: the three drawers and `NavigationDrawerItem`.
- `split-button-tile`: the `SplitButton` tile.
- `collection-layout-tiles`: `VerticalPager`, the four lazy grids and the hero carousel.
- `time-input-and-search-bar-tiles`: `TimeInput`, `DockedSearchBar` and `ExpandedFullScreenSearchBar`.
- `expressive-navigation-tiles`: `ShortNavigationBar`, `WideNavigationRail`, `FlexibleBottomAppBar` and `FloatingActionButtonMenu`.
- `wavy-progress-tiles`: the two wavy progress indicators.
- `toggle-button-tiles`: `IconToggleButton`, `ToggleButton` and `ButtonGroup` and their schemas.
- `segmented-button-tiles`: the two segmented rows and their segment items.
- `date-range-picker-tile`: the `DateRangePicker` tile and its trigger.
- `loading-indicator-tiles`: `LoadingIndicator` and `ContainedLoadingIndicator`.

### Modified Capabilities

None.

## Impact

- **Modules**: `mosaic-core` (about thirty new tile schemas, the supporting schemas, nine triggers, `EventTriggers`, `MosaicSerializer`), `mosaic-server` (a builder and DSL function per tile, helpers), `mosaic-client` (a Definition, Renderer, Holder and HolderBuilder sets, tile events, `MosaicModules`), `sample-server` (a detail page and card per tile).
- **Rule 8/10 sync targets**: KDoc, `tiles-catalog.md`, the skills that list tiles or triggers, the showroom, `parity-matrix.md`, the tile counts in `AGENTS.md`, `README.md` and the skills, and `ROADMAD.md`.
- **Compatibility**: additive. A client older than this change cannot decode the new tiles or trigger.
- **Dependencies**: none added. `ToggleButton`, `ButtonGroup`, `LoadingIndicator`, the wavy indicators, `ShortNavigationBar`, `WideNavigationRail`, `FlexibleBottomAppBar`, `SplitButton`, the hero carousel and `FloatingActionButtonMenu` are `ExperimentalMaterial3ExpressiveApi` in `1.12.0-alpha03` and are marked experimental in their KDoc.

## Out of Scope

- `SecureTextField`, pending the developer's decision.
- The `RoundedPolygon` list of the loading indicators (`polygons`): not serializable, recorded in the matrix.
- `interactionSource`, `Modifier`, `focusRequester`, `DateRangePickerState` and other non-serializable parameters.
- `DateRangeInput` as a separate tile: the picker's `displayMode` already switches to input.
- Dialogs and sheets as tiles, `Scaffold` and `SecureTextField`, as above.
- The `RoundedPolygon`, `Stroke` and lambda parameters of the Compose components (`amplitude` is carried as a number), `interactionSource`, `Modifier`, `WindowInsets` beyond the existing `WindowInsetsSchema`, scroll behaviors and states that are hoisted objects.
