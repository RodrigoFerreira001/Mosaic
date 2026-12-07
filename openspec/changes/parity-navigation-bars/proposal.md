# Proposal

## Why

The five navigation tiles (`TopAppBar`, `BottomAppBar`, `NavigationBar`, `NavigationRail`, `Tabs`) pass only their slots and a `modifier` to the Material 3 composables. The parity matrix (`.claude/context/parity-matrix.md`) lists their colors, insets, heights, label and badge controls and tab indicator and divider as `missing`, and two defects show in the sample: the `MEDIUM` and `LARGE` top bars never collapse because no `scrollBehavior` is passed, and a `NavigationRail` footer renders the header's tile because its holder builder builds the footer from `header`. A backend cannot theme these bars, show a badge on a bar item, use a different icon for the selected item, or make a large title bar collapse.

## What Changes

- **`TopAppBar`**: `colors` (`TopAppBarColorsSchema`), `containerInsets`, `expandedHeight`, `collapsedHeight` (medium and large only), `contentPadding` (default and center-aligned only), `subtitle` (a tile slot, default bar only), `titleHorizontalAlignment` (default bar only) and `scrollBehavior` (`PINNED`, `ENTER_ALWAYS`, `EXIT_UNTIL_COLLAPSED`). A field that does not apply to the chosen bar style is ignored.
- **`TopAppBar` scroll behavior**: the bar creates the Material 3 scroll behavior from `scrollBehavior`, and the screen applies its `nestedScrollConnection` to the content area through a composition local owned by the screen, so scrolling any vertical scrollable tile of the screen collapses or hides the bar. No scrollable tile needs a new field.
- **`BottomAppBar`**: `containerColor`, `contentColor`, `tonalElevation`, `contentPadding` and `containerInsets`.
- **`NavigationBar` and `NavigationRail`**: `containerColor`, `contentColor`, `containerInsets` (and `tonalElevation` on the bar), `colors` (`NavigationBarItemColorsSchema`, `NavigationRailItemColorsSchema`) and `alwaysShowLabel` for the whole tile, and per item `enabled`, `badgeText` (the rule `TabItem.badgeText` already has: `null` no badge, empty string a dot, other text) and `selectedIcon`.
- **`NavigationRail` bug fix**: the holder builder builds `footer` from `header`; it builds it from `footer`.
- **`Tabs`**: `containerColor`, `contentColor`, `selectedContentColor`, `unselectedContentColor`, `indicator` (`TabIndicatorSchema`: color, width, height, shape), `divider` (`TabDividerSchema`: visible, color, thickness), `iconPosition` (`TOP` or `START`, the `Tab` or `LeadingIconTab` composable), `edgePadding` and `minTabWidth` (scrollable rows), and per tab `enabled`.
- The tile catalog, skills, showroom pages and parity matrix are updated for the five tiles, with a demo per new parameter. Every new field is optional, so a payload that omits them renders as before, except for the rail footer fix.

## Capabilities

### New Capabilities

- `app-bar-tiles`: the new parameters of `TopAppBar` and `BottomAppBar` and which ones each bar style takes.
- `top-app-bar-scroll-behavior`: how a `TopAppBar` reacts to the scrolling of the screen's content.
- `navigation-tiles`: the new parameters of `NavigationBar`, `NavigationRail` and `Tabs`, the item badge and selected icon, and the rail footer fix.

### Modified Capabilities

None.

## Impact

- **Modules**: `mosaic-core` (five schemas and the new `TabIndicatorSchema`, `TabDividerSchema` and scroll behavior enum), `mosaic-server` (five builders and DSL helpers), `mosaic-client` (five renderers, the rail holder builder, a new screen composition local and the screen renderer), `sample-server` (the five detail pages).
- **Rule 8 sync targets**: the five tiles in KDoc, `tiles-catalog.md`, `skill/mosaic-server`, the showroom and the parity matrix, and `architecture.md` and `skill/mosaic` for the new screen composition local.
- **Compatibility**: additive. A client older than this change cannot decode a screen that uses the new fields. The rail footer fix changes what a rail with a footer renders, which was wrong before.
- **Dependencies**: none added.

## Out of Scope

- `ModalWideNavigationRail` and the other wide rail rows: they belong to a new tile (the Expressive wide rail) in front B, and `NavigationRail` stays as it is. The matrix rows stay `missing` with that reason.
- Hoisted state, `interactionSource` and other non-serializable parameters, already catalogued.
- The Expressive `TopAppBar` overloads and the Expressive bars, tracked in the matrix's Expressive section.
- A different scroll behavior per screen region or several bars driven independently on one screen: the last `TopAppBar` that sets a scroll behavior wins.
