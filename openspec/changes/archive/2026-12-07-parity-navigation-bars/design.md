# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations`, `parity-buttons`, `parity-chips`, `parity-inputs`, `parity-media-text` and `parity-containers` changes for the schemas, resolvers and conventions this change reuses.

- **The renderers pass little.** `TopAppBarTileRenderer` picks one of four composables by `barStyle` and passes `modifier`, `title`, `navigationIcon` and `actions`. `BottomAppBarTileRenderer`, `NavigationBarTileRenderer`, `NavigationRailTileRenderer` and `TabsTileRenderer` pass their slots and `modifier` only; nothing passes colors, insets, heights, `alwaysShowLabel` or an item `enabled`.
- **Schemas ready since `parity-foundations`.** `TopAppBarColorsSchema`, `NavigationBarItemColorsSchema` and `NavigationRailItemColorsSchema` exist with their resolvers' pattern (`schema.resolve(base)`); `WindowInsetsSchema`, `ElevationSchema` and `PaddingSchema` exist. The container and content colors of the bars, the rail and the tab rows are plain `ColorSchema`, as `FloatingActionButton`'s are.
- **Slots are held by the holder.** `TopAppBarTileHolder` keeps `title`, `navigationIcon` and `actions` as `TileHolder`s and lists them in `tiles`; `NavigationRailTileHolder` does the same for `header` and `footer`.
- **The rail footer defect.** `NavigationRailTileHolderBuilder` builds `footer = header?.let { buildTileHolder(it) }`, so a rail with a footer renders and returns the header's tile (and none when there is no header). The schema, the DSL and the renderer are right.
- **Scroll.** The `MEDIUM` and `LARGE` bars are composed without a `scrollBehavior`; the app has no `nestedScroll` anywhere. `ScreenTileRenderer` composes the screen's tiles in a `Box(Modifier.fillMaxSize())` inside the drawer and surface, so the bar and the scrollable content are siblings in that `Box`.
- **Collisions.** The Compose bars take `windowInsets`, and `StyleSchema.windowInsets` exists with a different effect (a modifier outside the tile versus insets inside the container). The developer chose `containerInsets` for the tile field.

## Goals / Non-Goals

**Goals**
- Carry the matrix's `missing` rows of the five tiles that have a serializable form, with the Compose default when absent.
- Make the medium and large top bars collapse, and the small ones hide or pin, from the scrolling of the screen's content.
- Fix the rail footer.

**Non-Goals**
- The wide rail (a new tile), Expressive overloads, hoisted state and `interactionSource`.
- Per-region or multi-bar scroll behaviors.
- Changing `Tabs` selection, the item click triggers or the bar item identity.

## Decisions

### D1. Fields, defaults and what a style ignores
| Tile | New fields (all `= null`) | Compose default when absent |
|---|---|---|
| `TopAppBar` | `colors: TopAppBarColorsSchema?`, `containerInsets: WindowInsetsSchema?`, `expandedHeight: Int?`, `collapsedHeight: Int?`, `contentPadding: PaddingSchema?`, `subtitle: TileSchema?`, `titleHorizontalAlignment: AlignmentSchema.Horizontal?`, `scrollBehavior: TopAppBarScrollBehaviorSchema?` | the bar style's defaults; no scroll behavior |
| `BottomAppBar` | `containerColor`, `contentColor: ColorSchema?`, `tonalElevation: ElevationSchema?`, `contentPadding: PaddingSchema?`, `containerInsets` | `BottomAppBarDefaults` |
| `NavigationBar` | `containerColor`, `contentColor`, `tonalElevation`, `containerInsets`, `colors: NavigationBarItemColorsSchema?`, `alwaysShowLabel: Boolean?`; items: `enabled: Boolean?`, `badgeText: String?`, `selectedIcon: IconSchema?` | `NavigationBarDefaults`, `true` for the label |
| `NavigationRail` | as the bar without `tonalElevation`, with `colors: NavigationRailItemColorsSchema?` | `NavigationRailDefaults` |
| `Tabs` | `containerColor`, `contentColor`, `selectedContentColor`, `unselectedContentColor`, `indicator: TabIndicatorSchema?`, `divider: TabDividerSchema?`, `iconPosition: IconPosition?`, `edgePadding: Int?`, `minTabWidth: Int?`; tabs: `enabled: Boolean?` | `TabRowDefaults` |

A parameter the chosen variant does not take is ignored: `collapsedHeight` on the small bars, `contentPadding`, `subtitle` and `titleHorizontalAlignment` on the medium and large bars (and `subtitle` and `titleHorizontalAlignment` on the center-aligned one), `edgePadding` and `minTabWidth` on fixed rows, `width` and `shape` of the indicator on a secondary row. The KDoc says so, as the style fields do for a parent that does not fit. Heights and padding are dp, as everywhere else.

`colors`, `alwaysShowLabel` and the label control are tile-level for the whole bar or rail, because Material 3 shows one behavior across the items and a per-item value would only let a backend build a mixed bar. `enabled`, `badgeText` and `selectedIcon` are per item, because they describe one destination. This is an assumption of this change.

### D2. `containerInsets`
The tile field maps to the composable's own `windowInsets` parameter through `WindowInsetsSchema.toComposeWindowInsets()` (the helper `styledWith` already uses). Absent keeps each bar's default insets. It is documented next to `style.windowInsets` in the catalog and the skill, with the difference: the style field pads outside the tile, the container field inside it.

### D3. TopAppBar scroll behavior through the screen
`TopAppBarScrollBehaviorSchema` is an enum: `PINNED`, `ENTER_ALWAYS`, `EXIT_UNTIL_COLLAPSED`, mapping to `TopAppBarDefaults.pinnedScrollBehavior()`, `enterAlwaysScrollBehavior()` and `exitUntilCollapsedScrollBehavior()`. The bar `remember`s the behavior, passes it to its composable and publishes it to the screen:

- `ScreenTileRenderer` provides a small holder (a `LocalTopAppBarScrollBehaviorHolder` composition local carrying a `MutableState<TopAppBarScrollBehavior?>`) around its content.
- `TopAppBarTileRenderer` sets the holder's value in a `DisposableEffect` keyed by the behavior and clears it on disposal, so the last bar composed wins and a bar leaving the screen releases it.
- The screen's content `Box` applies `Modifier.nestedScroll(behavior.nestedScrollConnection)` when the holder has a value.

Nested scroll dispatches from any scrollable descendant to its ancestors, so no scrollable tile needs a field, and a connection that only consumes vertical scroll leaves a `LazyRow` alone. `EXIT_UNTIL_COLLAPSED` is meant for the medium and large bars and `ENTER_ALWAYS` and `PINNED` for the small ones; the schema does not forbid other pairs, and Material 3 behaves as it documents for them. The screen's own overlays (bottom sheet, dialog) are outside the `Box` and unaffected.

### D4. Tabs indicator, divider and icon position
`TabIndicatorSchema(color: ColorSchema?, width: Int?, height: Int?, shape: ShapeSchema?)` maps to `TabRowDefaults.PrimaryIndicator` or `SecondaryIndicator` by the row's emphasis (the secondary indicator takes color and height only). `TabDividerSchema(visible: Boolean?, color: ColorSchema?, thickness: Int?)` maps to `HorizontalDivider`; `visible = false` renders an empty divider slot. The indicator is drawn with `TabIndicatorScope.tabIndicatorOffset` for the selected tab, as the default is. `iconPosition` chooses `Tab` (`TOP`) or `LeadingIconTab` (`START`) per tab that has both an icon and a label; a tab with only one of them is a plain `Tab` either way. The enum gets `TOP` and `START` of its own, in `TabsTileSchema`, and does not reuse the Button's `IconPosition`.

### D5. Item badge and selected icon
`badgeText` follows `TabItem.badgeText` exactly (`null`, empty dot, text) and wraps the icon in a `BadgedBox` as the tab renderer's `badgedWith` does; that helper moves to a shared extension used by the three tiles. `selectedIcon`, when set, is drawn when the item is selected, replacing the icon; when absent the existing rule stands (the same icon, filled).

### D6. Rail footer fix
`NavigationRailTileHolderBuilder` builds the footer from `footer`. A holder test asserts that header and footer are distinct children found by id and that the schema read back keeps both.

### D7. Matrix
The rows of the five tiles flip to `mapped` with the carrying field. `ModalWideNavigationRail` stays `missing` with the reason that the wide rail is a new tile (front B) and `NavigationRail` stays as is. The Expressive overloads stay in the Expressive section. `NavigationBarItem`, `NavigationRailItem` and `Tab` `interactionSource` stay `not-serializable`.

### D8. Test strategy
Each schema gets a core serialization test (round trip, untouched encodes no new key, an old payload decodes) and each builder a server test. The renderers get `jvmTest` pixel and semantics tests as in the earlier families: colors by sampled pixels, heights by node bounds, `containerInsets` by bounds under a test inset, badges and the selected icon by semantics or pixels, disabled items by a click that fires nothing, and the scroll behavior by dispatching a drag on a scrollable tile in a rendered screen and reading the bar's height or offset. The rail footer fix has a holder test.

### D9. Version
The roadmap ships as 2.0.0; this change does not touch `gradle/libs.versions.toml`.

## Risks / Trade-offs

- **Screen-level `nestedScroll`** also receives scroll from scrollables the developer did not intend to drive the bar (a nested list inside a card). That matches Compose's `Scaffold`; a screen that needs otherwise sets no `scrollBehavior`.
- **Material 3 alpha.** `subtitle` and `titleHorizontalAlignment` are alpha03 parameters; the KDoc marks them as following the Material 3 version in use and the matrix is rechecked if it changes.
- **Tile-level item colors** cannot style one item differently, a deliberate simplification recorded in D1.
- **A bar that sets a scroll behavior in a nested screen** drives only its own screen, because each screen provides its own holder.

## Migration Plan

Additive. Deployed screens keep rendering; a screen that uses a new field needs a client of this version. The rail footer renders its own tile after the fix. No data migration.

## Open Questions

None.
