# color-schema Specification

## Purpose
Defines the color values a Mosaic schema can express (hex, RGBA, Material 3 theme roles and theme roles with alpha) and how each resolves to a Compose color, so every schema that takes a color accepts the same set of values.

## Requirements

### Requirement: Existing color values keep their meaning
The color schema SHALL continue to express hex, RGBA and theme-role colors, and payloads using them SHALL deserialize and resolve to the same colors as before.

#### Scenario: Payload from an earlier version
- **WHEN** a payload contains a hex, RGBA or theme color without an alpha
- **THEN** it resolves to the same Compose color as before

#### Scenario: Invalid hex
- **WHEN** a hex color string cannot be parsed
- **THEN** it resolves to an unspecified color without throwing, as before

### Requirement: Complete Material 3 theme roles
The theme color SHALL be able to reference every color role of the Material 3 color scheme in use, including the fixed roles (`primaryFixed`, `primaryFixedDim`, `onPrimaryFixed`, `onPrimaryFixedVariant` and the same four for secondary and tertiary) and `surfaceTint`.

#### Scenario: Fixed role
- **WHEN** a theme color references `primaryFixedDim`
- **THEN** it resolves to `MaterialTheme.colorScheme.primaryFixedDim`

#### Scenario: Surface tint
- **WHEN** a theme color references `surfaceTint`
- **THEN** it resolves to `MaterialTheme.colorScheme.surfaceTint`

#### Scenario: Adapts to the host theme
- **WHEN** the host switches between light and dark color schemes
- **THEN** a theme color resolves against the active scheme

### Requirement: Theme role with alpha
A theme color SHALL accept an optional alpha between 0 and 1 that is applied to the resolved role, and omitting it SHALL leave the role fully opaque.

#### Scenario: Alpha applied
- **WHEN** a theme color references `onSurface` with alpha 0.38
- **THEN** it resolves to the active `onSurface` with its alpha set to 0.38

#### Scenario: Alpha omitted
- **WHEN** a theme color has no alpha
- **THEN** it resolves to the role unchanged, and its JSON form is the same as in earlier versions

#### Scenario: Alpha out of range
- **WHEN** the alpha is below 0 or above 1
- **THEN** it resolves as 0 or 1 respectively

### Requirement: An absent color means the Compose default
In any schema field typed as an optional color, an absent value SHALL make the renderer pass Compose's own default for that parameter, not a Mosaic-chosen color.

#### Scenario: Absent color
- **WHEN** an optional color field is not provided
- **THEN** the composable renders with the color its own defaults pick for that component and variant

#### Scenario: Explicit transparent
- **WHEN** a field is given an RGBA color with alpha 0
- **THEN** it renders fully transparent and is not replaced by a default
