# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-*` changes for the conventions this change reuses.

- **Material 3 APIs read from the `1.12.0-alpha03` sources.** `ExtendedFloatingActionButton` has a content overload (`onClick`, `shape`, `containerColor`, `contentColor`, `elevation`, `content: RowScope`) and a `text` and `icon` overload with `expanded` (with small, medium and large siblings). `IconToggleButton`, `FilledIconToggleButton`, `FilledTonalIconToggleButton` and `OutlinedIconToggleButton` take `checked`, `onCheckedChange`, `enabled`, `colors: IconToggleButtonColors` (six colors), a `shape` (not the plain one) and, for outlined, a `border`. `ToggleButton`, `ElevatedToggleButton`, `TonalToggleButton` and `OutlinedToggleButton` (experimental) take `checked`, `onCheckedChange`, `enabled`, `shapes: ToggleButtonShapes` (`shape`, `pressedShape`, `checkedShape`), `colors: ToggleButtonColors`, `elevation`, `border`, `contentPadding` and a `RowScope` content. `ButtonGroup` (experimental) takes an `overflowIndicator`, `expandedRatio`, `horizontalArrangement`, `verticalAlignment` and a `ButtonGroupScope` builder with `clickableItem`, `toggleableItem` and `customItem`. `SegmentedButton` is a `SingleChoiceSegmentedButtonRowScope` extension (`selected`, `onClick`) or a `MultiChoiceSegmentedButtonRowScope` one (`checked`, `onCheckedChange`), both with a required `shape`, `enabled`, `colors: SegmentedButtonColors` (twelve colors), `border`, `contentPadding`, `icon` and `label`; the rows take `space`. `DateRangePicker(state, dateFormatter, colors, title, headline, showModeToggle, focusRequester)` is inline. `LoadingIndicator(progress: () -> Float, color, polygons)` and `ContainedLoadingIndicator` (experimental) have an overload without `progress`.
- **Existing patterns.** `IconButton` and `Button` pick a variant with `buttonType`; `FloatingActionButton` picks its size with `size`; toggle tiles keep state in the holder through a tile event and fire `OnCheck`, `OnUncheck` and `OnCheckChanged`; item-based tiles (`Tabs`, `NavigationBar`, `Menu`) keep items inside the schema with an item id and an item trigger; the `DatePicker` tile has the date schema, `yearRange` and `pickerColors` this picker reuses.

## Goals / Non-Goals

**Goals**
- Nine new tiles with the full serializable Compose API, documented and with showroom pages.
- Reuse the holder, tile-event, variant and item conventions so no mechanism changes.

**Non-Goals**
- `SecureTextField`, `polygons`, `interactionSource`, `DateRangePickerState` and the other groups of front B.

## Decisions

### D1. Tiles and fields (new optional fields `= null`)
| Tile | Fields |
|---|---|
| `ExtendedFloatingActionButton` | `text: String`, `icon: IconSchema?`, `expanded: Boolean?`, `size: Size` (default, small, medium, large), `shape`, `containerColor`, `contentColor`, `elevation: FloatingActionButtonElevationSchema?` |
| `IconToggleButton` | `icon: IconSchema`, `checkedIcon: IconSchema?`, `checked: Boolean`, `enabled: Boolean?`, `buttonType` (default, filled, tonal, outlined), `colors: IconToggleButtonColorsSchema?`, `shape`, `border` |
| `ToggleButton` | `text: String?`, `icon: IconSchema?`, `checked: Boolean`, `enabled`, `buttonType` (default, elevated, tonal, outlined), `shapes: ToggleButtonShapesSchema?`, `colors: ToggleButtonColorsSchema?`, `elevation: ButtonElevationSchema?`, `border`, `contentPadding` |
| `ButtonGroup` | `items: List<ButtonGroupItemSchema>`, `expandedRatio: Float?`, `arrangement: AlignmentSchema?`-style horizontal arrangement, `verticalAlignment` |
| `SingleChoiceSegmentedButtonRow` | `items: List<SegmentedButtonItemSchema>`, `selectedItemId: String?`, `space: Int?` |
| `MultiChoiceSegmentedButtonRow` | `items`, `checkedItemIds: List<String>?`, `space` |
| `DateRangePicker` | `startDate: String?`, `endDate: String?`, `displayMode`, `yearRange`, `colors: DatePickerColorsSchema?`, `title: String?`, `headline: String?`, `showModeToggle: Boolean?` |
| `LoadingIndicator` | `progress: Float?`, `color: ColorSchema?` |
| `ContainedLoadingIndicator` | `progress`, `containerColor`, `indicatorColor: ColorSchema?`, `containerShape: ShapeSchema?` |

Item schemas: `ButtonGroupItemSchema` (sealed: clickable with `id`, `label`, `icon`, `enabled`, `weight`; toggleable adding `checked`), `SegmentedButtonItemSchema` (`id`, `label`, `icon`, `enabled`, `colors: SegmentedButtonColorsSchema?`, `border`, `contentPadding`). Colors schemas hold the Compose colors as `ColorSchema?`.

### D2. State and triggers
Holders keep `checked`, the selected id and the checked ids in the tile and update them through tile events, as `Checkbox` does; a server update replaces them. Toggle tiles fire `OnCheck`, `OnUncheck` and `OnCheckChanged`; click tiles fire `OnClick`. New triggers: `OnDateRangeSelected` (data: list of start and end ISO strings, end `null` while not chosen), `OnButtonGroupItemClick(itemId)` and `OnSegmentedButtonItemClick(itemId)`, the last two item triggers like `OnTabItemClick`, declared with `ItemTrigger` in `@Triggers`. `enabled = false` fires nothing.

### D3. Rendering
- `ExtendedFloatingActionButton` picks the composable by `size` and uses the `text` and `icon` overload with `expanded`.
- Toggle buttons pick the composable by `buttonType`, resolve `colors`, `shapes` and `elevation` over the variant defaults with `copy`-style resolvers, and use the Compose default for any left out.
- `ButtonGroup` renders `clickableItem` and `toggleableItem` for the items, with an overflow indicator (a `MoreVert` icon button that shows the group menu through `ButtonGroupMenuState`); toggleable items keep their checked state in the holder.
- Segmented rows compute each shape with `SegmentedButtonDefaults.itemShape(index, count)` and render a `SegmentedButton` per item with the scope of the row type.
- `DateRangePicker` builds its `DateRangePickerState` from the schema and reports changes with `snapshotFlow`; `LoadingIndicator` uses the determinate overload when `progress` is set.

### D4. Packages and registration
Toggle buttons and the FAB go in the existing `buttons` package of the three modules, the segmented rows and `ButtonGroup` in `buttons`, `DateRangePicker` in `inputs`, the loading indicators in `progress`. Each tile is registered in `MosaicSerializer`, `MosaicModules` and `@Triggers`; each new trigger in `defaultEventTriggerSerializers` and `EventTriggers`.

### D5. Rule 6 checkpoint
`ButtonGroup`, the two segmented rows and `DateRangePicker` have nested items, a mode or a state that is not obvious. Before writing code the apply workflow presents: the item schemas and the choice of `items` inside the tile (as `Tabs` does) instead of child tiles; the overflow behavior of `ButtonGroup`; the three new triggers with their data; the helper names; and waits for approval.

### D6. B.4 and B.5 tiles (decided with the developer; items live inside the tile)
| Tile | Fields |
|---|---|
| `NavigationDrawerItem` | `label: String`, `selected: Boolean`, `icon`, `badge: TileSchema?`, `shape`, `colors: NavigationDrawerItemColorsSchema?` |
| `ModalNavigationDrawer`, `DismissibleNavigationDrawer`, `PermanentNavigationDrawer` | `drawerContent`, `content` (tile lists), `opened: Boolean?` (not on permanent), `gesturesEnabled` (not on permanent), `scrimColor` (modal), `drawerShape`, `drawerContainerColor`, `drawerContentColor`, `drawerTonalElevation` |
| `SplitButton` | `text`, `icon`, `items: List<SplitButtonItemSchema>`, `buttonType`, `size`, `enabled` |
| `VerticalPager` | as `Pager` with `horizontalAlignment` |
| `LazyVerticalGrid`, `LazyHorizontalGrid`, `LazyVerticalStaggeredGrid`, `LazyHorizontalStaggeredGrid` | `tiles`, `filterChildrenByTerm`, `cells: GridCellsSchema` (fixed count, adaptive min size, fixed size), `contentPadding`, `verticalSpacing`, `horizontalSpacing`, `reverseLayout`, `userScrollEnabled`, the scroll threshold fields of `LazyColumn` |
| `HorizontalCenteredHeroCarousel` | `tiles`, `itemSpacing`, `contentPadding`, `userScrollEnabled` |
| `TimeInput` | `time`, `is24Hour`, `colors: TimePickerColorsSchema?` |
| `DockedSearchBar`, `ExpandedFullScreenSearchBar` | the fields of `SearchBar`, plus `dismissOnBackPress`, `dismissOnClickOutside` on the full-screen one |
| `ShortNavigationBar` | `items: List<ShortNavigationBarItemSchema>`, `selectedItemId`, `arrangement`, `containerColor`, `contentColor`, `containerInsets`, `colors: NavigationItemColorsSchema?` |
| `WideNavigationRail` | `items`, `selectedItemId`, `expanded`, `header: TileSchema?`, `shape`, `colors: WideNavigationRailColorsSchema?`, `arrangement`, `contentPadding` |
| `FlexibleBottomAppBar` | `actions`, `containerColor`, `contentColor`, `contentPadding`, `arrangement`, `expandedHeight`, `containerInsets` |
| `CircularWavyProgressIndicator`, `LinearWavyProgressIndicator` | `progress`, `color`, `trackColor`, `strokeWidth`, `trackStrokeWidth`, `gapSize`, `amplitude`, `wavelength`, `waveSpeed`, `stopSize` (linear) |
| `FloatingActionButtonMenu` | `expanded`, `items: List<FabMenuItemSchema>`, `icon`, `checkedIcon`, `horizontalAlignment`, `containerColor`, `contentColor` |

New triggers: `OnDrawerOpen`, `OnDrawerClose`, `OnSplitButtonItemClick`, `OnFabMenuItemClick`, besides the three of D2. Drawer selection is server-driven through `NavigationDrawerItem.selected`. `Scaffold`, dialogs, sheets and `SecureTextField` are not built (see the proposal); every doubt met during the work is decided by the recommended option and logged in `decisions.md`.

## Risks / Trade-offs

- **Experimental APIs** (`ToggleButton`, `ButtonGroup`, `LoadingIndicator`) may change in a later Material 3 release; their KDoc marks them and the use is isolated in the renderers.
- **Items instead of child tiles** limits what a segment or group item can hold to a label and an icon, which is all Compose's `clickableItem`, `toggleableItem` and the segmented `label` and `icon` accept in a simple form.
- **`DateRangePickerState` is hoisted**: the client builds it from the schema, so a server update of the dates rebuilds it.
- **Old clients** cannot decode the new tiles or triggers.
