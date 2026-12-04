# button-tiles Specification

## Purpose
Defines what the Button, IconButton and FloatingActionButton tiles accept to customize their Material 3 colors, elevation, border, content padding and shape, and how an absent value resolves to the Compose default of the selected variant, so a backend can style a button the way a Compose developer would.

## Requirements

### Requirement: Absent appearance values keep the Compose defaults
Every appearance field of the three tiles SHALL be optional, and a tile that omits all of them SHALL render with the Compose defaults of its selected variant or size.

#### Scenario: No appearance fields
- **WHEN** a Button, IconButton or FloatingActionButton sets none of the appearance fields
- **THEN** it renders with the colors, elevation, border, content padding and shape its Compose composable uses by default

#### Scenario: One field set
- **WHEN** only one appearance field is set
- **THEN** only that aspect changes and every other aspect keeps its default

### Requirement: Button shape accepts any shape schema
The Button SHALL accept a shape schema for its container, replacing the former two-value corner style, and an absent shape SHALL resolve to the default shape of the selected variant, which is fully rounded.

#### Scenario: Default shape
- **WHEN** a Button sets no shape
- **THEN** its container is fully rounded, as the Compose button default

#### Scenario: Theme token shape
- **WHEN** a Button sets a theme shape token such as the medium token
- **THEN** its container uses that token from the active Material theme

#### Scenario: Cut or percent corners
- **WHEN** a Button sets a cut-corner shape or a percent-corner shape
- **THEN** its container is drawn with that shape and its border, if any, follows it

#### Scenario: Former corner styles are gone
- **WHEN** a payload carries the former `SQUARE` or `ROUNDED` shape value
- **THEN** the client does not accept it, because the shape is now a shape schema

### Requirement: Button colors apply over the variant's defaults
The Button SHALL accept a button colors schema, and each color set SHALL replace the matching color of the selected variant's default colors while every color left out keeps that variant's default.

#### Scenario: Override the container of an outlined button
- **WHEN** an outlined Button sets only the container color
- **THEN** the container uses the given color and the content, disabled container and disabled content colors keep the outlined defaults

#### Scenario: Same colors, different variants
- **WHEN** the same colors value with an absent container color is used on a filled Button and on a text Button
- **THEN** each keeps its own variant's default container color

#### Scenario: Disabled colors
- **WHEN** a Button is disabled, or is loading, and sets disabled colors
- **THEN** it renders with those disabled colors

### Requirement: Button elevation follows the variant
The Button SHALL accept an elevation schema whose states each replace the matching state of the variant's default elevation, and for the outlined and text variants, which have no elevation by default, an elevation schema SHALL apply starting from none.

#### Scenario: Override the pressed elevation
- **WHEN** a filled Button sets only the pressed elevation
- **THEN** the pressed state uses the given elevation and the other states keep the filled defaults

#### Scenario: Elevation on an outlined button
- **WHEN** an outlined or text Button sets an elevation schema
- **THEN** the unset states are zero and the set states use the given elevation

#### Scenario: Elevated variant defaults
- **WHEN** an elevated Button sets no elevation
- **THEN** it keeps the elevated variant's own default elevation

### Requirement: Button border and content padding
The Button SHALL accept a border stroke schema and a content padding schema. The border SHALL be drawn with the stroke's color and thickness along the button's own shape, and the content padding SHALL replace the button's own inner padding and not the tile's outer padding.

#### Scenario: Border on a filled button
- **WHEN** a filled Button sets a border with a color and a thickness
- **THEN** that border is drawn along the button's shape

#### Scenario: Outlined button without a border
- **WHEN** an outlined Button sets no border
- **THEN** it keeps the outlined variant's default border

#### Scenario: Outlined button with a border
- **WHEN** an outlined Button sets a border
- **THEN** the given border replaces the default border

#### Scenario: Content padding
- **WHEN** a Button sets content padding
- **THEN** the space between its container edge and its content is the given padding, and the tile's style padding is unaffected

#### Scenario: Text button default padding
- **WHEN** a text Button sets no content padding
- **THEN** it keeps the text variant's own default content padding

### Requirement: IconButton colors, shape and border
The IconButton SHALL accept an icon button colors schema and a shape schema for all four variants, and a border stroke schema that applies only to the outlined variant. Each absent value SHALL resolve to the Compose default of the selected variant.

#### Scenario: Colors over the variant default
- **WHEN** a filled tonal IconButton sets only the content color
- **THEN** the container, disabled container and disabled content colors keep the filled tonal defaults

#### Scenario: Shape on every variant
- **WHEN** an IconButton of any variant sets a shape
- **THEN** its container uses that shape, and with no shape it keeps the variant's default shape

#### Scenario: Border on the outlined variant
- **WHEN** an outlined IconButton sets a border
- **THEN** the given border replaces the default outlined border

#### Scenario: Border on other variants
- **WHEN** a default, filled or filled tonal IconButton sets a border
- **THEN** it has no effect, because those Compose composables take no border

### Requirement: FloatingActionButton shape, colors and elevation
The FloatingActionButton SHALL accept a shape schema, a container color, a content color and an elevation schema for all three sizes. An absent container color or shape SHALL resolve to the Compose default of the selected size, and an absent content color SHALL resolve to the color Compose picks for contrast against the container color in use.

#### Scenario: Container color only
- **WHEN** a FloatingActionButton sets only the container color
- **THEN** its content color is the one Compose picks to contrast with that container

#### Scenario: Explicit content color
- **WHEN** a FloatingActionButton sets both colors
- **THEN** it uses exactly those colors

#### Scenario: Elevation state
- **WHEN** a FloatingActionButton sets only the hovered elevation
- **THEN** the other states keep the Compose default elevation of the floating action button

#### Scenario: Size keeps its own default shape
- **WHEN** a small, medium or large FloatingActionButton sets no shape
- **THEN** each keeps the default shape of its own size

### Requirement: Loading state keeps working with the new appearance
A loading Button or IconButton SHALL still show its spinner in the content color in use and SHALL stay disabled, with the colors, elevation, border, padding and shape schemas applied as for any other state.

#### Scenario: Loading with a custom content color
- **WHEN** a loading Button sets a content color
- **THEN** the spinner uses that content color and the button is disabled

### Requirement: Older payloads without the new fields render as before
A payload that omits the new fields SHALL deserialize and render the same as before this change, except for the former Button shape value.

#### Scenario: Pre-existing IconButton and FloatingActionButton payloads
- **WHEN** a payload written before this change describes an IconButton or a FloatingActionButton
- **THEN** it deserializes without error and renders identically
