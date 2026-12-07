# Tasks

## 1. TopAppBar and BottomAppBar parameters

- [x] 1.1 In `mosaic-core` add `TopAppBarScrollBehaviorSchema` (`PINNED`, `ENTER_ALWAYS`, `EXIT_UNTIL_COLLAPSED`) and the new fields of `TopAppBarTileSchema` (`colors`, `containerInsets`, `expandedHeight`, `collapsedHeight`, `contentPadding`, `subtitle`, `titleHorizontalAlignment`, `scrollBehavior`) and `BottomAppBarTileSchema` (`containerColor`, `contentColor`, `tonalElevation`, `contentPadding`, `containerInsets`), all `= null`, with KDoc (which fields each bar style ignores, `containerInsets` versus `style.windowInsets`); verify with core tests that each tile round-trips with and without the fields, untouched tiles encode none and older payloads decode.
- [x] 1.2 Add the parameters to the two builders and DSL functions (the subtitle as a tile block like the other slots, a helper per scroll behavior value) with KDoc; verify with `mosaic-server` tests that each reaches the schema and untouched tiles have none.
- [x] 1.3 In `mosaic-client` keep the `subtitle` holder in `TopAppBarTileHolder` and its builder, and wire the parameters in `TopAppBarTileRenderer` (per bar style, ignoring what the style does not take) and `BottomAppBarTileRenderer`, resolving `colors` over the defaults of the style and `containerInsets` through the existing window insets mapping; verify the client compiles and the existing client tests pass.
- [x] 1.4 Add `jvmTest` tests: the container color of each top bar style and of the bottom bar, `expandedHeight` and `collapsedHeight` by node bounds, `contentPadding`, the subtitle drawn under the title, `titleHorizontalAlignment`, a parameter the style ignores changing nothing, `containerInsets` moving the content below a test inset while the background stays under it, and the holder keeping and returning the subtitle; verify they pass.
- [x] 1.5 Sync the docs of the two tiles: catalog entries and skill reference (parameters, the ignored-by-style table, `containerInsets`), the matrix rows flipped to `mapped`, and the showroom pages with a demo per parameter; verify every new field appears in each of them.

## 2. TopAppBar scroll behavior

- [x] 2.1 In `mosaic-client` add `LocalTopAppBarScrollBehaviorHolder`, provide it from `ScreenTileRenderer` and apply `Modifier.nestedScroll` with the held connection to the screen's content `Box`; make `TopAppBarTileRenderer` create the behavior from `scrollBehavior`, pass it to its composable and set and clear the holder in a `DisposableEffect`; verify the client compiles and the existing client tests pass.
- [x] 2.2 Add `jvmTest` tests that render a screen with a bar and a vertical list: a large bar with exit until collapsed collapses when the list is dragged up, a small bar with enter always hides and returns, a pinned bar keeps its height and takes its scrolled container color, a bar with no behavior does not move, a horizontal list does not move the bar, the last of two bars wins, and a bar leaving the screen releases the holder; verify they pass.
- [x] 2.3 Sync the docs: the `TopAppBar` catalog entry and skill reference (the field, the three values, how the screen drives the bar, the last-wins rule), the composition locals list in `architecture.md` and `skill/mosaic`, the matrix rows of `scrollBehavior`, and the `TopAppBar` showroom page with a large bar over a long list; verify the mechanism appears in each place.

## 3. NavigationBar and NavigationRail

- [x] 3.1 In `mosaic-core` add the tile fields (`containerColor`, `contentColor`, `tonalElevation` on the bar, `containerInsets`, `colors`, `alwaysShowLabel`) and the item fields (`enabled`, `badgeText`, `selectedIcon`) to `NavigationBarTileSchema` and `NavigationRailTileSchema` and their item classes, all `= null`, with KDoc (the badge rule, the selected icon rule, a disabled item fires no trigger); verify with core tests that both tiles round-trip with and without the fields, untouched tiles encode none and older payloads decode.
- [x] 3.2 Add the parameters to the two builders, the DSL functions and the item scopes' `addItem` with KDoc; verify with `mosaic-server` tests that each reaches the schema and untouched tiles have none.
- [x] 3.3 In `mosaic-client` move the tab renderer's `badgedWith` to a shared extension and wire the fields in `NavigationBarTileRenderer` and `NavigationRailTileRenderer` (colors resolved over the defaults, `alwaysShowLabel`, item `enabled`, the badge around the icon, the selected icon) and fix `NavigationRailTileHolderBuilder` to build `footer` from `footer`; verify the client compiles and the existing client tests pass.
- [x] 3.4 Add `jvmTest` tests: container and content colors by pixel, the selected indicator color, `alwaysShowLabel` showing the label of an unselected item, the dot and text badges, the selected icon replacing the icon only when selected, a disabled item firing nothing and not changing the selection, and for the rail a holder and renderer test that header and footer are distinct tiles, a footer without a header renders and the schema read back keeps both; verify they pass.
- [x] 3.5 Sync the docs of the two tiles: catalog entries and skill reference (parameters, the badge and selected icon rules, the footer fix), the matrix rows flipped to `mapped` with the wide rail rows kept `missing` and the reason, and the showroom pages with a demo per parameter; verify every new field appears in each of them.

## 4. Tabs

- [x] 4.1 In `mosaic-core` add `TabIndicatorSchema`, `TabDividerSchema` and the `TabsTileSchema.IconPosition` enum, the tile fields (`containerColor`, `contentColor`, `selectedContentColor`, `unselectedContentColor`, `indicator`, `divider`, `iconPosition`, `edgePadding`, `minTabWidth`) and `TabItem.enabled`, all `= null`, with KDoc (what a secondary row and a fixed row ignore); verify with core tests that the tile round-trips with and without the fields, an untouched tile encodes none and an older payload decodes.
- [x] 4.2 Add the parameters to the builder and DSL, helpers for the indicator and divider schemas and the icon positions, and the tab scope's `addTab` with KDoc; verify with a `mosaic-server` test that each reaches the schema and an untouched tile has none.
- [x] 4.3 Wire the fields in `TabsTileRenderer`: the container and content colors, a `Tab` or `LeadingIconTab` by `iconPosition`, the content colors, the indicator and divider built from their schemas for the primary and secondary rows, `edgePadding` and `minTabWidth` on the scrollable rows and the tab `enabled`; verify the client compiles and the existing client tests pass.
- [x] 4.4 Add `jvmTest` tests: container color by pixel, the indicator color and height under the selected tab, a hidden divider, the divider color, a `START` icon position putting the icon and the label on one line while `TOP` stacks them, the selected and unselected content colors, a disabled tab firing nothing, and `edgePadding` moving the first tab of a scrollable row; verify they pass.
- [x] 4.5 Sync the docs of the tile: catalog entry and skill reference, the matrix rows flipped to `mapped`, and the showroom page with a demo per parameter; verify every new field appears in each of them.

## 5. Integration

- [ ] 5.1 Build and test: run the `mosaic-core`, `mosaic-server`, `mosaic-client` and `sample-server` builds and tests on every target; verify all pass and report any failure with its output (the iOS simulator test tasks and the `sample-client` Android manifest and Wasm configuration tasks fail before this change too and are reported as such).
- [ ] 5.2 Compare the screens of the sample server before and after this change with random ids normalized; verify the only differences are the new fields and demo sections on the five detail pages and none elsewhere.
- [ ] 5.3 Confirm the Rule 8 sync for the five tiles with a script (KDoc, catalog, skill, showroom, matrix), confirm `gradle/libs.versions.toml` still reads `2.0.0`, and update `ROADMAD.md` (mark `parity-navigation-bars` done and add the wide rail to front B's list); verify the script reports no missing entry.

## Workflow follow-up

- Archive the change after the developer checks the bars, rail and tabs in the sample client.
- The next change in the roadmap is `parity-feedback`.
