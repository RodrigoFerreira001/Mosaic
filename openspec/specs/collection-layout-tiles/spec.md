# collection-layout-tiles Specification

## Purpose
Defines the `VerticalPager`, the four lazy grid tiles and the `HorizontalCenteredHeroCarousel` tile, the scrolling collection layouts that complete the horizontal pager, lazy list and carousel tiles.

## Requirements

### Requirement: VerticalPager pages vertically
`VerticalPager` SHALL show its `tiles` one per page scrolling vertically, with the same parameters `Pager` has (`pageSize`, `pageSpacing`, `contentPadding`, `beyondViewportPageCount`, `userScrollEnabled`, `reverseLayout`), `horizontalAlignment` in place of `verticalAlignment`, and fire `OnPageChanged` when the page changes.

#### Scenario: Swiping up
- **WHEN** the user swipes up on a `VerticalPager`
- **THEN** the next page is shown and `OnPageChanged` fires

### Requirement: Lazy grids lay children out in cells
`LazyVerticalGrid`, `LazyHorizontalGrid`, `LazyVerticalStaggeredGrid` and `LazyHorizontalStaggeredGrid` SHALL compose only the visible `tiles` in `cells` (fixed count, adaptive minimum size or fixed size), with `contentPadding`, spacing on both axes, `reverseLayout` and `userScrollEnabled`, and SHALL support the same scroll triggers and `filterChildrenByTerm` as `LazyColumn`.

#### Scenario: A two-column grid
- **WHEN** a `LazyVerticalGrid` sets `cells` to a fixed count of two
- **THEN** its children are laid out in two columns

### Requirement: HorizontalCenteredHeroCarousel centers a hero item
`HorizontalCenteredHeroCarousel` SHALL show its `tiles` as a carousel whose focal item is centered between two smaller ones, with `itemSpacing`, `contentPadding` and `userScrollEnabled`, and fire `OnPageChanged` like the other carousel tiles.

#### Scenario: A hero carousel
- **WHEN** a hero carousel has five items
- **THEN** the focused item is centered and larger than its neighbours
