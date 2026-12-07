# Spec Delta

## Purpose

Defines the parameters the container tiles accept beyond their layout, each with the Compose default when absent, so a backend can pad, reverse, lock, clip and style them the way a Compose developer would.

## ADDED Requirements

### Requirement: Absent parameters keep the Compose defaults
Every parameter this capability adds SHALL be optional, and a container that omits all of them SHALL render as it did before, which is the Compose default of its composable, except for the clickability of a `Card`.

#### Scenario: Nothing set
- **WHEN** a container sets none of the new parameters
- **THEN** it renders and scrolls as before

### Requirement: Lazy lists accept content padding, reverse layout and scroll lock
`LazyColumn` and `LazyRow` SHALL accept a content padding on all four sides, a reverse layout flag and a user scroll flag, with the Compose defaults (no padding, not reversed, scrolling enabled) when absent, and the padding SHALL be space inside the list around its items that scrolls with them.

#### Scenario: Padding scrolls with the items
- **WHEN** a `LazyColumn` sets a content padding of 16 at the bottom
- **THEN** the last item can be scrolled up to 16 above the end of the list

#### Scenario: Reversed list
- **WHEN** a `LazyColumn` sets the reverse layout flag
- **THEN** its first item is at the bottom

#### Scenario: Locked scroll
- **WHEN** a `LazyRow` turns the user scroll flag off
- **THEN** a drag does not scroll it, and a programmatic scroll still works

### Requirement: Pager accepts alignment, scroll lock and reverse layout
`Pager` SHALL accept a vertical alignment for its pages, a user scroll flag and a reverse layout flag, with the Compose defaults (centered vertically, scrolling enabled, not reversed) when absent.

#### Scenario: Reversed pager
- **WHEN** a `Pager` sets the reverse layout flag
- **THEN** its first page is at the end and the pages advance toward the start

#### Scenario: Locked pager
- **WHEN** a `Pager` turns the user scroll flag off
- **THEN** a drag does not change the page, and the scroll-to broadcasts still do

### Requirement: FlowRow accepts item alignment, a line limit and overflow
`FlowRow` SHALL accept a vertical alignment for its items, a maximum number of lines and an overflow of clip or visible, with the Compose defaults (top, unbounded, clip) when absent.

#### Scenario: Line limit
- **WHEN** a `FlowRow` sets a maximum of one line and holds more items than fit in one line
- **THEN** only the items that fit in the first line are shown

#### Scenario: Visible overflow
- **WHEN** a `FlowRow` sets the visible overflow and a line limit
- **THEN** the items beyond the limit are still laid out but not clipped, and without the setting they are clipped

### Requirement: Box can propagate minimum constraints
`Box` SHALL accept a flag that passes its minimum constraints to its children, `false` when absent.

#### Scenario: Propagated
- **WHEN** a `Box` of a fixed size sets the flag and holds one wrap-sized child
- **THEN** the child is at least as large as the box

### Requirement: Card accepts appearance parameters
`Card` SHALL accept a shape, a colors schema, an elevation schema, a border stroke and an enabled flag, where each color set replaces the matching color of the default colors of the kind and each absent value keeps the Compose default of the kind. The border SHALL apply to the default and outlined kinds and be ignored by the elevated kind, which has none.

#### Scenario: Container color
- **WHEN** a `Card` sets a container color
- **THEN** its surface uses that color and the other colors keep the kind's defaults

#### Scenario: Border on the elevated kind
- **WHEN** an elevated `Card` sets a border
- **THEN** no border is drawn

#### Scenario: Shape
- **WHEN** a `Card` sets a rectangle shape
- **THEN** its corners are square

### Requirement: PullToRefresh accepts enabled, threshold, alignment and an indicator
`PullToRefresh` SHALL accept an enabled flag, a pull threshold in dp, a content alignment and an indicator given as a child tile, with the Compose defaults (enabled, the default threshold, aligned to the top start, the default indicator) when absent. A given indicator SHALL replace the default one and be placed at the top center.

#### Scenario: Disabled
- **WHEN** a `PullToRefresh` is not enabled
- **THEN** pulling does not fire `OnPull`

#### Scenario: Custom indicator
- **WHEN** a `PullToRefresh` is refreshing and gives an indicator tile
- **THEN** that tile is shown at the top center instead of the default indicator

### Requirement: The carousel width parameters are carried by its type
The carousel's preferred, minimum small, maximum small and item width SHALL stay carried by `Carousel.type`, and the parity matrix SHALL record them as carried.

#### Scenario: The matrix
- **WHEN** the parity matrix is read for `Carousel`
- **THEN** the four width parameters are `mapped` to `type`

### Requirement: Older payloads decode as before
A payload written before this change for any of these containers SHALL decode, and render as before except for the clickability of a `Card`.

#### Scenario: Pre-existing payloads
- **WHEN** a payload that omits the new fields describes any of these tiles
- **THEN** it decodes without error
