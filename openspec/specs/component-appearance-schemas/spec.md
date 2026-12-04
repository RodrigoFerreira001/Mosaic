# component-appearance-schemas Specification

## Purpose
Defines how tile schemas describe the appearance a Material 3 component takes through its `colors` and `elevation` parameters, so that appearance is customizable per tile, shared exactly where Compose shares it, and falls back to Compose's own defaults when absent.

## Requirements

### Requirement: Appearance types are shared where Compose shares them
An appearance schema SHALL be one type for all the tiles whose Compose composables take the same Compose type, and SHALL be a separate type where Compose uses separate types.

#### Scenario: One type for all button variants
- **WHEN** a filled, elevated, filled tonal, outlined or text button is configured with colors
- **THEN** the same colors type is used for all five

#### Scenario: Separate types where Compose separates them
- **WHEN** an icon button, an assist or suggestion chip, and a filter or input chip are configured with colors
- **THEN** each uses its own colors type, matching `IconButtonColors`, `ChipColors` and `SelectableChipColors`

### Requirement: Colors are Mosaic color schemas
Every color in an appearance schema SHALL be a color schema value, so hex, RGBA, theme roles and theme roles with alpha are accepted everywhere a component color is.

#### Scenario: Theme role as container color
- **WHEN** a button colors value sets the container color to a theme role
- **THEN** the button's container resolves to that role in the active theme

#### Scenario: Hex as content color
- **WHEN** a content color is given as a hex string
- **THEN** the content resolves to that color

### Requirement: Each appearance value is independently optional
Each field of an appearance schema SHALL be optional, and an absent field SHALL resolve to the Compose default for that component and variant, so that partially specifying an appearance changes only what was specified.

#### Scenario: Override one color
- **WHEN** only the container color of an outlined button's colors is set
- **THEN** the container uses the given color and the content, disabled container and disabled content colors keep the outlined button defaults

#### Scenario: Variant-specific default
- **WHEN** the same colors value with an absent container color is applied to a filled button and to a text button
- **THEN** each renders with its own variant's default container color

#### Scenario: Entire appearance absent
- **WHEN** a tile provides no appearance schema
- **THEN** it renders exactly as it did before this capability existed

### Requirement: Elevation values are elevation schemas and optional
An elevation schema SHALL carry the elevations Compose's elevation type takes (default, pressed, focused, hovered, disabled where the component has them), each as a shared elevation value (a dp amount or a Material 3 elevation level) and each optional with the Compose default when absent.

#### Scenario: Elevation level
- **WHEN** an elevation is given as a Material 3 level
- **THEN** it resolves to that level's dp amount from the Material 3 specification

#### Scenario: Override pressed elevation
- **WHEN** only the pressed elevation is set
- **THEN** the other states keep their defaults and the pressed state uses the given value

#### Scenario: Component without elevation by default
- **WHEN** a component whose Compose default is no elevation (for example an outlined button) receives an elevation schema
- **THEN** the elevation is applied

#### Scenario: Negative elevation
- **WHEN** an elevation value is negative
- **THEN** it resolves as zero

### Requirement: Border and padding reuse existing schemas
A component border SHALL be a border stroke schema made of a color and a thickness and nothing else, mirroring the Compose `BorderStroke`, with the border following the component's own shape; every component parameter that Compose types as a border stroke SHALL use this one schema. Component content padding SHALL use the existing padding schema and SHALL NOT introduce a parallel type.

#### Scenario: Outlined border override
- **WHEN** a tile sets a component border with a color and thickness
- **THEN** it renders that border in place of the component's default border

#### Scenario: Border follows the component shape
- **WHEN** a tile sets a component border and a shape
- **THEN** the border is drawn along that shape and the border schema carries no shape or radius of its own

#### Scenario: One border type for every component
- **WHEN** different components, such as a button, a chip or a card, take a border
- **THEN** each takes the same border stroke schema

#### Scenario: Content padding override
- **WHEN** a tile sets content padding
- **THEN** the component's own content padding (not the tile's outer padding) is replaced

### Requirement: Older payloads are unaffected
Adding appearance fields to a tile SHALL NOT change how a payload that omits them deserializes or renders.

#### Scenario: Pre-existing JSON
- **WHEN** a payload written before the appearance fields existed is loaded
- **THEN** it deserializes without error and renders identically to before
