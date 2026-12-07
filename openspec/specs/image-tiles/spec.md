# image-tiles Specification

## Purpose
Defines the color filter, filter quality and painters the `Image` and `AsyncImage` tiles accept, and the schemas that carry them, so a backend can tint, recolor and resample an image and choose what shows while it loads or when it fails.

## Requirements

### Requirement: Color filter
`Image` and `AsyncImage` SHALL accept an optional color filter, given as one of: a tint (a color and a blend mode, `SrcIn` when the mode is absent), a color matrix (twenty numbers in the order Compose uses), or a lighting filter (a multiply color and an add color), and an absent filter SHALL draw the image unchanged.

#### Scenario: Tint
- **WHEN** an `Image` sets a tint of a red color
- **THEN** the opaque pixels of the image are drawn red and its transparent pixels stay transparent

#### Scenario: Color matrix
- **WHEN** an `Image` sets a color matrix with zero saturation
- **THEN** the image is drawn in grays

#### Scenario: Lighting
- **WHEN** an `Image` sets a lighting filter that multiplies by black and adds a blue color
- **THEN** every opaque pixel is drawn that blue

#### Scenario: Absent filter
- **WHEN** an image tile sets no color filter
- **THEN** the image is drawn as before

### Requirement: Color matrix has twenty values
A color matrix SHALL be valid only with exactly twenty values, and a payload with another count SHALL be rejected when the tile is decoded or built.

#### Scenario: Wrong size
- **WHEN** a color matrix has nineteen values
- **THEN** decoding or building it fails with an error naming the expected count

### Requirement: Blend modes
The blend mode of a tint SHALL accept every blend mode Compose defines, under the same names written in upper snake case.

#### Scenario: Multiply tint
- **WHEN** a tint uses the multiply blend mode over a white color
- **THEN** the image is drawn unchanged

### Requirement: Filter quality
`AsyncImage` SHALL accept an optional filter quality (none, low, medium or high), and an absent value SHALL keep the Coil default, low.

#### Scenario: Quality set
- **WHEN** an `AsyncImage` sets the high filter quality
- **THEN** the image is resampled with that quality

#### Scenario: Quality absent
- **WHEN** it sets none
- **THEN** it renders as before

### Requirement: Placeholder, error and fallback painters
`AsyncImage` SHALL accept an optional placeholder, error and fallback, each a drawable resource name or a solid color. The placeholder SHALL show while the image loads, the error SHALL show when loading fails, and the fallback SHALL show when the model is empty. An absent fallback SHALL use the error painter, as Coil does, and an absent placeholder or error SHALL draw nothing there, as before.

#### Scenario: Placeholder while loading
- **WHEN** an `AsyncImage` sets a solid color placeholder and the image is still loading
- **THEN** that color fills the tile's image area

#### Scenario: Error on failure
- **WHEN** the image fails to load and the tile sets an error painter
- **THEN** the error painter is drawn and the failure trigger still fires

#### Scenario: Fallback inherits the error
- **WHEN** the tile sets an error painter and no fallback and its model is empty
- **THEN** the error painter is drawn

#### Scenario: Unknown resource
- **WHEN** a resource painter names a drawable the client does not have
- **THEN** nothing is drawn for that painter and rendering does not fail

### Requirement: Older payloads decode as before
A payload written before this change for `Image` or `AsyncImage` SHALL decode and render the same as before.

#### Scenario: Pre-existing image payloads
- **WHEN** a payload that omits the new fields describes an `Image` or an `AsyncImage`
- **THEN** it decodes without error and renders identically
