# style-layout-modifiers Specification

## Purpose
Defines the `aspectRatio` and `zIndex` fields of a tile's style, mirroring the Compose modifiers of the same names, so a backend can keep a tile in a fixed proportion and order overlapping siblings.

## Requirements

### Requirement: Style accepts an aspect ratio
`style.aspectRatio` SHALL give the tile the proportion `ratio` (width divided by height) as `Modifier.aspectRatio` does, resolved after `size`; `matchHeightConstraintsFirst`, when `true`, SHALL try to match the height constraints before the width ones, and left out SHALL be `false`. A `ratio` of zero or less SHALL be ignored, so the tile renders without the modifier. When `size` makes both dimensions fixed, `size` SHALL decide and the ratio SHALL have no visible effect.

#### Scenario: A square from the width
- **WHEN** a tile fills the width of its parent and sets `style.aspectRatio` with `ratio` `1`
- **THEN** its height equals its width

#### Scenario: A wide proportion
- **WHEN** a tile fills the width of its parent and sets `style.aspectRatio` with `ratio` `2`
- **THEN** its height is half its width

#### Scenario: An invalid ratio
- **WHEN** a tile sets `style.aspectRatio` with `ratio` `0`
- **THEN** it renders as if the field was left out

#### Scenario: Matching the whole parent
- **WHEN** a tile in a `Box` sets `matchParentSize` and an aspect ratio
- **THEN** the size of the `Box` decides and the ratio is not applied

### Requirement: Style accepts a z-index
`style.zIndex` SHALL set the order in which the tile is drawn among the children of its parent, as `Modifier.zIndex` does: a higher value is drawn over a lower one, an unset value counts as `0`, and equal values keep their order in the parent. It SHALL change drawing and hit testing order only, not layout.

#### Scenario: A later child under an earlier one
- **WHEN** two overlapping children of a `Box` are listed in order and the first sets `style.zIndex` to `1`
- **THEN** the first is drawn over the second

#### Scenario: Layout is untouched
- **WHEN** a child sets `style.zIndex`
- **THEN** its size and position in the parent do not change
