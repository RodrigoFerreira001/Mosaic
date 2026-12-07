# child-alignment Specification

## Purpose
Defines how a child tile aligns itself inside its parent `Box`, `Column` or `Row` and how it fills a `Box` without enlarging it, the way a Compose child uses `Modifier.align` and `Modifier.matchParentSize`, so a backend can place a badge in a corner or a button at the end of a column without extra wrapper tiles.

## Requirements

### Requirement: Child alignment is a style field resolved by the parent
A tile's style SHALL accept an optional alignment, and a tile SHALL apply it according to its direct parent: a two-dimensional alignment inside a `Box`, a horizontal alignment inside a `Column`, a vertical alignment inside a `Row`. An alignment of a kind that does not fit the parent, an alignment in any other parent, and an absent alignment SHALL leave the child placed as before.

#### Scenario: A badge in the corner of a box
- **WHEN** a child of a `Box` sets a two-dimensional alignment of the top end
- **THEN** that child is drawn at the top end of the box, and a sibling with no alignment keeps the box's own content alignment

#### Scenario: A button at the end of a column
- **WHEN** a child of a `Column` sets a horizontal alignment of the end
- **THEN** that child is placed at the end of the column and the others keep the column's alignment

#### Scenario: A mismatched alignment
- **WHEN** a child of a `Row` sets a horizontal alignment
- **THEN** it is ignored and the child is placed as the row places it

### Requirement: Match parent size
A tile's style SHALL accept an optional flag that makes the child fill the `Box` it is in, and the flag SHALL size the child to the box after the other children are measured, so the child does not enlarge the box. In any parent other than a `Box`, and when the flag is absent, the child's size SHALL be what its size schema says.

#### Scenario: A scrim over a card
- **WHEN** a `Box` holds an image and a second child that sets the flag
- **THEN** the second child has the size of the box, and the box is as large as the image

#### Scenario: Outside a box
- **WHEN** a child of a `Column` sets the flag
- **THEN** it has the size its size schema gives it

### Requirement: The scope is that of the direct parent
Every container whose children are composed directly inside a `Box` SHALL make that box's scope available to its children, and every container that composes its children in another way SHALL withdraw it, so a child only ever resolves its alignment against its direct parent.

#### Scenario: A column inside a box
- **WHEN** a `Column` sits in a `Box` and a child of the column sets a two-dimensional alignment
- **THEN** the alignment is ignored, because the child's parent is the column

#### Scenario: A box-backed container
- **WHEN** a child of a `PullToRefresh` sets a two-dimensional alignment
- **THEN** it is placed inside the container's box accordingly

### Requirement: Alignment wire names are unique
Every alignment value SHALL have a wire name unique across all alignment kinds, so that an alignment of any kind can be carried by one field and its kind told from the name alone, and the centers SHALL be `center_vertically` (a row's alignment), `center_horizontally` (a column's alignment) and `center` (a box's alignment).

#### Scenario: Every value round-trips as the root type
- **WHEN** each alignment value is encoded and decoded as an alignment of unknown kind
- **THEN** the same value comes back

#### Scenario: A centered row
- **WHEN** a `Row` centers its cross axis
- **THEN** its payload carries `center_vertically`, and a payload that carries `center` for that field does not decode

### Requirement: Payloads without the new fields render as before
A payload written before this change that does not center a `Row`, `Column`, `LazyRow` or `LazyColumn` SHALL decode and render the same as before.

#### Scenario: A style without the new fields
- **WHEN** a payload sets neither the alignment nor the flag on any tile
- **THEN** every tile is sized and placed as before
