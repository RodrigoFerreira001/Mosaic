# divider-tiles Specification

## Purpose
Defines the `HorizontalDivider` and `VerticalDivider` tiles, the way the Compose Material 3 dividers draw a thin separating line, so a backend can separate content without drawing a thin box by hand.

## Requirements

### Requirement: HorizontalDivider draws a line across its width
`HorizontalDivider` SHALL draw a horizontal line as wide as the space its parent gives it and `thickness` dp tall, in `color`. A `thickness` left out SHALL be the Material 3 divider thickness (1dp) and a `color` left out SHALL be the Material 3 divider color. It SHALL fire no trigger.

#### Scenario: A default divider
- **WHEN** a `HorizontalDivider` sets no parameter
- **THEN** a 1dp line in the divider color spans its parent's width

#### Scenario: A thick colored divider
- **WHEN** a `HorizontalDivider` sets `thickness` to `4` and a `color`
- **THEN** a 4dp line in that color spans its parent's width

### Requirement: VerticalDivider draws a line down its height
`VerticalDivider` SHALL draw a vertical line as tall as the space its parent gives it and `thickness` dp wide, in `color`, with the same defaults as `HorizontalDivider`.

#### Scenario: A vertical divider in a row
- **WHEN** a `VerticalDivider` sits in a `Row` of a fixed height
- **THEN** a 1dp wide line fills that height

### Requirement: A divider accepts the standard tile fields
Both tiles SHALL accept `id`, `style`, `visibility`, `searchableTerms` and `events`, and `style` SHALL apply like on any tile, so a margin, a different size or an `alpha` works.

#### Scenario: A divider with a margin
- **WHEN** a `HorizontalDivider` sets a horizontal margin in its style
- **THEN** the line is inset by that margin on both sides
