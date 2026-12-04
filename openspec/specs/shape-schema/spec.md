# shape-schema Specification

## Purpose
Defines the shapes a Mosaic schema can express (for clipping, borders and component containers) and how each one resolves to a Compose shape, so a backend can reach the shapes a Compose developer reaches without a client release.

## Requirements

### Requirement: Existing shapes keep their meaning
The shape schema SHALL continue to express a circle, a rectangle and a rounded-corner rectangle with per-corner dp radii, and payloads using them SHALL deserialize and render exactly as before.

#### Scenario: Payload from an earlier version
- **WHEN** a payload contains a circle, a rectangle or a rounded-corner rectangle shape
- **THEN** it deserializes and resolves to `CircleShape`, `RectangleShape` or `RoundedCornerShape` with the same radii as before

### Requirement: Cut-corner shape
The shape schema SHALL express a cut-corner rectangle whose four corners are given independently, and it SHALL resolve to a Compose `CutCornerShape`.

#### Scenario: Uniform cut
- **WHEN** a cut-corner shape has the same size on all four corners
- **THEN** the shape renders with all four corners cut by that size

#### Scenario: Mixed corners
- **WHEN** a cut-corner shape gives different sizes to different corners
- **THEN** each corner is cut by its own size, and start and end corners follow the layout direction

### Requirement: Percent-sized corners
A rounded or cut rectangle SHALL be able to size each corner as a percentage of the shape's shorter side instead of dp, and a percentage SHALL resolve like Compose's percent corner size.

#### Scenario: Fully rounded ends
- **WHEN** a rounded rectangle gives every corner 50 percent
- **THEN** the shape renders as a pill whose ends are semicircles at any size

#### Scenario: Corner given in dp
- **WHEN** a corner size is given in dp
- **THEN** it resolves to that fixed size regardless of the tile size

### Requirement: Material 3 shape tokens
The shape schema SHALL express a reference to a Material 3 shape token, and the shape SHALL resolve against the current `MaterialTheme.shapes`, so a host that customizes its theme shapes changes every tile that references the token.

#### Scenario: Token follows the theme
- **WHEN** a shape references the `medium` token and the host theme redefines `medium`
- **THEN** the tile renders with the host's `medium` shape

#### Scenario: Available tokens
- **WHEN** a payload references a token
- **THEN** the token is one of `extraSmall`, `small`, `medium`, `large`, `extraLarge`, or an Expressive token (`largeIncreased`, `extraLargeIncreased`, `extraExtraLarge`) that the documentation marks experimental

### Requirement: Invalid shape values do not crash
A shape with an out-of-range value SHALL resolve to the nearest valid value instead of failing rendering.

#### Scenario: Negative size
- **WHEN** a corner size is negative
- **THEN** it resolves as zero

#### Scenario: Percent above range
- **WHEN** a corner percentage is above 100
- **THEN** it resolves as 100
