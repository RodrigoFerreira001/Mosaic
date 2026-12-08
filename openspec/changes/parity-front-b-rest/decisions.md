# Decisions log

Decisions taken during the unattended run, each with the option chosen and why; review on return.

- Single change for B.3, B.4 and B.5 (developer's request). Scaffold, dialogs, sheets and `SecureTextField` are not built; items live inside their tile; drawers become tiles (developer's answers).
- `HorizontalCenteredHeroCarousel` is the only carousel added: the Compose sources in use have no vertical carousel and the existing `Carousel` tile covers multi-browse and uncontained.
- `ButtonGroup` items carry a nullable `checked` (null is a plain button, a value is a toggle) instead of a sealed type, to keep the item list flat.
- The four lazy grids omit scroll threshold, direction and commands: those helpers are tied to `LazyListState`.
- `DockedSearchBar` and `ExpandedFullScreenSearchBar` reuse the `SearchBarTileSchema.Style` enum and drop `border` and `contentColor`.
- Wavy `amplitude` is a constant float, not a function of progress.
- Trigger data carries the item id for `ButtonGroup` and the segmented rows.
- `ExtendedFloatingActionButton` keeps its label when it has no icon.
- Drawer sheet `windowInsets` are not carried; they are `missing` in the parity matrix.
- `FloatingActionButtonMenu` uses `OnCheck` and `OnUncheck` for open and close.
- `WideNavigationRail` has only a server-driven `expanded`; the modal variant is not built.
- `Scaffold`, `AlertDialog`, `ModalBottomSheet` and `BottomSheetScaffold` are not tiles; the `Display*` events cover the overlays.
- Tests: server builder and round-trip tests cover all 29 tiles; client tests cover the toggle and selection holders and the icon toggle renderer. Pixel and bounds renderer tests for the remaining tiles are left as follow-up.
