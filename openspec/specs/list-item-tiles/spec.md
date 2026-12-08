# list-item-tiles Specification

## Purpose
Defines the `ListItem` and `SegmentedListItem` tiles, the Material 3 list rows with overline, headline, supporting, leading and trailing parts, so a backend can build lists and settings screens with the Material 3 sizing, colors, states and shapes.

## Requirements

### Requirement: ListItem lays out its five slots
`ListItem` SHALL take a required `headline` tile and the optional `overline`, `supporting`, `leading` and `trailing` tiles, and SHALL lay them out like the Compose `ListItem`: the leading tile at the start, the trailing tile at the end, and the overline, headline and supporting tiles stacked in that order between them. Text in a slot that sets no style of its own SHALL take the Material 3 text style and color of that slot. A slot left out SHALL take no space.

#### Scenario: Headline only
- **WHEN** a `ListItem` sets only `headline`
- **THEN** a single-line row shows the headline

#### Scenario: Every slot
- **WHEN** a `ListItem` sets all five slots
- **THEN** the overline, headline and supporting tiles are stacked between the leading and the trailing tile

### Requirement: ListItem accepts colors, elevation and shape
`colors` SHALL accept the container, content, leading, trailing, overline and supporting colors, each in its normal, disabled, selected and dragged state, and a color left out SHALL keep the Material 3 default of the form in use.

#### Scenario: A colored row
- **WHEN** a `ListItem` sets `colors` with a container color
- **THEN** the row's background takes that color

#### Scenario: A color left out
- **WHEN** a `ListItem` sets `colors` with only a content color
- **THEN** every other color keeps its Material 3 default

### Requirement: ListItem accepts elevation and shape
`tonalElevation` and `shadowElevation` SHALL set the elevation of the stable form. `elevation` (`elevation` and `draggedElevation`) and `shapes` (`shape`, `selectedShape`, `pressedShape`, `focusedShape`, `hoveredShape`, `draggedShape`) SHALL set them for the interactive forms.

#### Scenario: A rounded interactive row
- **WHEN** a clickable `ListItem` sets `shapes` with a rounded `shape`
- **THEN** the row's container is drawn with that shape

### Requirement: ListItem takes its form from what it declares
A `ListItem` SHALL be the stable form when it declares no `OnClick` or `OnLongPress` event and sets neither `selected` nor `checked`. It SHALL be clickable when it declares one of those events, selectable when `selected` is set and toggleable when `checked` is set, and `checked` SHALL win over `selected`.

#### Scenario: Both states set
- **WHEN** a `ListItem` sets `selected` and `checked`
- **THEN** it behaves as a toggleable row

### Requirement: Each ListItem form ignores the parameters it does not have
The interactive forms SHALL accept `enabled`, `verticalAlignment`, `contentPadding` and `onLongClickLabel` and SHALL ignore `tonalElevation` and `shadowElevation`; the stable form SHALL ignore the four parameters above and `shapes` and `elevation`.

#### Scenario: A static row
- **WHEN** a `ListItem` has no event and no state
- **THEN** it is not clickable and shows no ripple

#### Scenario: A clickable row
- **WHEN** a `ListItem` has an `OnClick` event and is tapped
- **THEN** the event fires once

#### Scenario: A long press
- **WHEN** a `ListItem` has an `OnLongPress` event and is long-pressed
- **THEN** the event fires

#### Scenario: A toggleable row
- **WHEN** a `ListItem` with `checked` `false` is tapped
- **THEN** it becomes checked and fires `OnCheck` and `OnCheckChanged` with `true`

#### Scenario: A disabled row
- **WHEN** a clickable `ListItem` sets `enabled` to `false` and is tapped
- **THEN** no event fires

### Requirement: ListItem keeps its slot tiles as children
The five slot tiles SHALL be child tiles of the `ListItem`: findable by id, updatable with the tile-editing events and returned when the tile is read back, without being listed as a child of any container.

#### Scenario: Updating a slot
- **WHEN** an event updates a tile placed in the `supporting` slot by id
- **THEN** the row shows the updated tile

### Requirement: SegmentedListItem is a list item with shapes
`SegmentedListItem` SHALL take the same slots and parameters as an interactive `ListItem`, a required `shapes` and, left out, the segmented Material 3 colors instead of the standard ones. It SHALL be selectable when `selected` is set, toggleable when `checked` is set and clickable otherwise, firing the same triggers as `ListItem`.

#### Scenario: A segmented row
- **WHEN** a `SegmentedListItem` sets `shapes` with a rounded `shape`
- **THEN** the row's container is drawn with that shape

#### Scenario: A selected segmented row
- **WHEN** a `SegmentedListItem` sets `selected` to `true` and a `selectedShape` in `shapes`
- **THEN** the row is drawn with the selected shape and the selected colors

### Requirement: The supporting schemas keep the Material 3 defaults
A `colors`, `shapes` or `elevation` value that omits a field SHALL keep the Material 3 default for it, and the schemas SHALL have no required field other than the `shapes` of a `SegmentedListItem`.

#### Scenario: An empty colors value
- **WHEN** a `ListItem` sets `colors` with no color
- **THEN** it renders as a `ListItem` with no `colors`
