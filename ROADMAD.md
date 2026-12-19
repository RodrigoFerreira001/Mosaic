# Roadmap

Open work only. Completed items are tracked in the git history, not here.

## Parity, observability and tests

Run through OpenSpec, one change per line, in this order. The Compose/Material 3 mapping of every tile lives in
`.agents/context/parity-matrix.md`; each `parity-*` change flips its `missing` rows to `mapped`.

### A. Compose parity of the existing tiles

- [x] **`parity-foundations`** — the parity matrix, the non-serializable parameter catalog, `ElevationSchema`, the
  per-Compose-type `*ColorsSchema` and `*ElevationSchema` types with their resolvers and DSL helpers, the
  `ShapeSchema` cut-corner, percent and theme variants, and the missing `ColorSchema.Theme` roles plus alpha. Size: L.
- [x] **`parity-buttons`** — Button, IconButton, FloatingActionButton: `colors`, `elevation`, `border`
  (`BorderStrokeSchema`, a new schema for every Compose `BorderStroke`), content padding, shape (`ShapeSchema`
  replaces the `Button.shape` enum: **breaking** (part of 2.0.0) and a 2.0.0 client reads only what a 2.0.0
  server writes), and the FAB's `containerColor`, `contentColor` and `elevation`. The toggle icon buttons and the
  Extended FAB are not here: they are components without a tile and moved to front B.
- [x] **`parity-chips`** — AssistChip, FilterChip, InputChip, SuggestionChip: `shape`, `colors`, `elevation`, `border`,
  `horizontalArrangement` and `contentPadding` on all four, and `avatar` on the input chip (a child tile in the slot
  Compose gives it, with the holder, builder and renderer handling for a child that `NavigationRail.header` already
  has). Part of 2.0.0.
- [x] **`parity-inputs`** — Checkbox, Switch, RadioButton, TextField, DropdownList, DatePicker, TimePicker: `colors` on
  the three controls and `thumbIcon` on the switch; `shape`, `colors`, `readOnly` and the text style on the text
  field (`maxLines = 1` is the single-line equivalent, the keyboard actions are the `OnKeyboard*` triggers); the
  anchor, menu and item fields of the dropdown with option icons; the anchor, dialog, picker and state fields of the
  date and time pickers (`yearRange`, `displayMode`, `is24Hour`, `pickerLayoutType`). `selectableDates`,
  `dateFormatter` and the dialog mode toggle button are not carried. Part of 2.0.0.
- [x] **`parity-media-text`** — Icon, Image, AsyncImage, Badge and the new RichText: the four existing leaf tiles fire
  `OnClick` and `OnLongPress` when an event is declared (`SimpleText` stays closed, with no interaction), `Icon` gets
  `contentDescription`, `Image` and `AsyncImage` get `colorFilter` (tint, color matrix, lighting) and `AsyncImage` also
  `filterQuality` and the `placeholder`, `error` and `fallback` painters (a drawable or a solid color). Rich text is a
  new **`RichText` tile**: a string plus `TextSpan`s (style, paragraph, URL and clickable links, inline icons), the
  builder form that computes the ranges, and the `OnTextLinkClick(tag)` trigger. Part of 2.0.0.
- [x] **`parity-containers`** — Box, Column, Row, FlowRow, LazyColumn, LazyRow, Grid, FlexBox, Card, Carousel, Pager,
  PullToRefresh (**breaking**, part of 2.0.0: the wire names of the centered `Row` and `Column` alignments become
  `center_vertically` and `center_horizontally`, so a child's `align` can be any alignment): per-child **`style.align`**
  and **`style.matchParentSize`** through a new `LocalBoxScope` (a flag, not `SizeSchema.Behavior.MatchParent`, because
  Compose's `matchParentSize` has no per-axis form); **`OnLongPress`** on `FlowRow`, `FlexBox`, `LazyColumn`,
  `LazyRow`, `Card`, `Carousel` and `Pager` (the last two fire no `OnClick`); `Card` `shape`, `colors`, `elevation`,
  `border` and `enabled`, clickable only when it declares an event; `contentPadding`, `reverseLayout` and
  `userScrollEnabled` on the lazy lists; `verticalAlignment`, `userScrollEnabled` and `reverseLayout` on `Pager`;
  `itemVerticalAlignment`, `maxLines` and `overflow` on `FlowRow`; `PullToRefresh` `enabled`, `threshold`,
  `contentAlignment` and an `indicator` tile slot. `Box.propagateMinConstraints` is not carried (every tile's `size`
  resets minimum constraints, so no tile could observe it) and the `FlowRow` expand indicators need a run-time item
  count. Part of 2.0.0.
- [x] **`parity-navigation-bars`** — TopAppBar, BottomAppBar, NavigationBar, NavigationRail, Tabs: `colors` and
  container and content colors, `containerInsets` (the bar's own window insets, not `style.windowInsets`), heights,
  `contentPadding`, a `subtitle` slot and `titleHorizontalAlignment` (Material 3 Expressive overload) on the top bar;
  **`TopAppBar` `scrollBehavior`** (`pinned`, `enterAlways`, `exitUntilCollapsed`), driven by the screen: it applies the
  bar's nested scroll connection to its content area through `LocalTopAppBarScrollBehaviorHolder`, so no scrollable
  tile needs a field and the last bar wins; bar and rail `alwaysShowLabel`, item `enabled`, `badgeText` and
  `selectedIcon`; Tabs `indicator`, `divider`, `iconPosition` (`Tab` or `LeadingIconTab`), `edgePadding`, `minTabWidth`
  and tab `enabled`. Fixes the `NavigationRail` footer, which was built from the header. The wide modal rail is left
  to its own tile in front B (`WideNavigationRail`). Part of 2.0.0.
- [x] **`parity-feedback`** — Menu, Popup, Tooltip, SearchBar, Circular and Linear progress indicators, and the screen
  overlays: colors and shape of the overlays; **progress indicator colors** (`color` and `trackColor`, mirroring
  `TooltipTileSchema`); **`SearchBar` expanded state and suggestions** (today only the input field; the workaround
  is a `LazyColumn` driven by `filterChildrenByTerm`); **`Badge` as a slot** (not a `BadgedBox`; generalise
  `TabsTileRenderer.badgedWith` so any host tile can carry a badge). Size: L. Done: the navigation drawer's scrim
  and gestures rows stay `missing` in the parity matrix and wait for front B's `NavigationDrawer` tile.
- [x] **`parity-style`** — `StyleSchema`: `alpha`, `rotate`, `scale`, `offset`, `shadow`, `aspectRatio`, `zIndex`, all
  optional; and the **hand pointer** on clickable tiles (`Modifier.handPointer()` exists in `HandPointer.kt` but
  only the SearchBar uses it; `styledWith` owns the single `combinedClickable`, so applying it there covers every
  tile). Size: S.

### B. Material 3 components without a tile

Each change starts by listing the candidates from the matrix and asking which ones to build. Every new tile ships
with the full Compose API from the first day.

- [x] `parity-structure` (done): HorizontalDivider, VerticalDivider, Surface, ListItem and SegmentedListItem. `Spacer` has no tile on purpose: an empty `Box` with `size(...)` or a weight covers it.
- [x] `parity-value-controls` (done): Slider, RangeSlider and TriStateCheckbox, with the `OnValueChanged` and `OnValueChangeFinished` triggers. `SecureTextField` is pending the developer's decision: it has the same purpose as `TextField` with a password transformation.
- [x] `parity-front-b-rest` (done): the rest of front B in one change.
  - Buttons and indicators: `ExtendedFloatingActionButton`, `IconToggleButton`, `ToggleButton`, `ButtonGroup`, `SingleChoiceSegmentedButtonRow`, `MultiChoiceSegmentedButtonRow`, `DateRangePicker`, `LoadingIndicator` and `ContainedLoadingIndicator`.
  - Navigation, collections and search: `NavigationDrawerItem` and the Modal, Dismissible and Permanent drawers, `SplitButton`, `VerticalPager`, the four lazy grids, `HorizontalCenteredHeroCarousel`, `TimeInput`, `DockedSearchBar` and `ExpandedFullScreenSearchBar`.
  - Expressive: `ShortNavigationBar`, `WideNavigationRail`, `FlexibleBottomAppBar`, `CircularWavyProgressIndicator`, `LinearWavyProgressIndicator` and `FloatingActionButtonMenu`.
  - The tile count went from 57 to 86.
- **Not built on purpose** (recorded in the parity matrix): `AlertDialog`, `ModalBottomSheet` and `BottomSheetScaffold` (the `Display*` events cover them), `Scaffold`, and `Spacer`.
- [ ] `SecureTextField`: pending the developer's decision, it has the same purpose as `TextField` with a password transformation.

### C. Observability of the logger

- [ ] **`observability-logger`** — `MosaicLogger` accepts a `Throwable` (non-fatal reporting) next to `display`, the 20
  event runners that fire an error trigger without logging, the swallowed errors in Room, the repository, payload
  decoding and HTTP non-2xx, the platform actuals, `runSafely`'s silent default, and a severity policy.

### D. Unit tests with full coverage

Runs after E, so the tests are not written twice. Details and decisions in `.agents/context/handoff.md`.

- [ ] **`test-foundation`**, **`test-core`**, **`test-server`**, **`test-client-engine`**, **`test-client-runners`**,
  **`test-client-data-network`**, **`test-client-renderers`**, **`test-sample`** — Kover with 100% on common logic and
  compose ui-test on Desktop for the renderers; a PR workflow that runs `allTests` and `koverVerify`.

### E. Test framework for server developers

Delivered by the change `mosaic-server-test` (archived 2026-12-18). How it works, its
limitations and the findings it produced are in `.agents/context/handoff.md` and `skill/mosaic-server-test/`.

- [x] **`mosaic-server-test`** — a published JVM module that runs the real client offscreen (compose ui-test on Desktop)
  against the backend in memory (`ktorServer`, `lambdaServer`), with device, network and resource profiles in virtual
  time, tiles found by id, a request log, an event timeline, saved data, lifecycle and process death, golden
  screenshots, and server-only checks (JSON round trip, duplicate ids, event chains against the trigger registry).

### F. Showroom: Testing topic

A new entry in the showroom navigation rail, at the level of Tiles, Events and Mechanisms, about testing a Mosaic
app. Complex enough to be a change of its own, after `mosaic-server-test`.

- [x] **`showroom-testing`** — pages for `mosaic-server-test` (sessions, device and network profiles, resources,
  timeline, screenshots, server-only checks) and for the test tags every tile and id-carrying item carries
  (`testTag(id)`, `itemTestTag(tileId, itemId)`, the `ButtonGroup` and `RichText` exceptions, Rule 12 of
  `AGENTS.md`), with demos where a page can show one.

## Platform

- [x] **Animation tiles** — done in `animation-tiles` and `animate-size`: `AnimatedTransform`, `AnimatedVisibility` and
  `AnimatedContent`, the `PlayAnimation`/`PauseAnimation`/`ResumeAnimation`/`StopAnimation`/`SeekAnimation` events,
  the `OnAnimation*` triggers and `animateSize`.

- [ ] **Compress traffic between client and server** — screen payloads are sent uncompressed.
  `mosaic-client/.../extensions/CompressionSchemeExtensions.kt` already exists as a starting
  point; the open work is negotiating the scheme and wiring it through the request/response path
  on both sides.

- [x] **WasmJs browser navigation** — done in `navigation-deeplinks-history-restoration`: the address bar
  carries the location, back/forward and typed or shared links work, and a reload returns to the same
  place, in two modes (`BrowserNavigationMode.Chronological` and `Hierarchical`). Built directly on
  `window.history` behind `BrowserApi`, not on `navigation3-browser`, whose binding cannot be unit tested
  and loses its sentinel entry in hierarchical mode when the address is edited.

- [ ] **Review files visibility** — Check every classes and files if its visibility is correct (
  public/private)

## Recorded decisions (won't do)

Kept here so the analysis is not repeated and these do not come back as bug reports.

- **One version for the whole roadmap** — every change in it ships as `2.0.0`. The bug fixes made after that
  (`UpdateTiles`/`UpdateEvents` reporting success for a patch that was not applied, stateful tiles triggering
  `onCheck`-style events before updating their own state) ship as `2.0.1`. `mosaic-server-test`, the showroom's
  Testing guide and the framework fixes they surfaced ship as `2.1.0`, which renames three wire names to their DSL
  names (`SimpleText`, `OnSelect`, `OnTimeTick`) and so does not read JSON written for `2.0.1` clients. The version is
  set in `gradle/libs.versions.toml`, the README and the Get Started snippets.

- **Non-lazy containers compose every child eagerly** — `Column`, `Row`, `FlowRow`, `Grid`,
  `FlexBox`, `Card`, `Shimmer`. This is inherent to Compose, not a defect; anything needing
  virtualisation should use `LazyColumn` / `LazyRow`.

- **`AssistChip` and `SuggestionChip` are stateless** — no selected state, per the Material
  spec. Use `FilterChip` or `InputChip` when selection is required.
