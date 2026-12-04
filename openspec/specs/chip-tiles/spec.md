# chip-tiles Specification

## Purpose
Defines what the AssistChip, FilterChip, InputChip and SuggestionChip tiles accept to customize their Material 3 shape, colors, elevation, border, arrangement and content padding, how an absent value resolves to the Compose default of the selected chip and variant, and how the input chip's avatar slot behaves, so a backend can style a chip the way a Compose developer would.

## Requirements

### Requirement: Absent appearance values keep the Compose defaults
Every appearance field of the four chips SHALL be optional, and a chip that omits all of them SHALL render with the Compose defaults of its chip kind and variant.

#### Scenario: No appearance fields
- **WHEN** a chip sets none of the appearance fields
- **THEN** it renders with the shape, colors, elevation, border, arrangement and content padding its Compose composable uses by default

#### Scenario: One field set
- **WHEN** only one appearance field is set
- **THEN** only that aspect changes and every other aspect keeps its default

### Requirement: Chip shape
Each chip SHALL accept a shape schema for its container, and an absent shape SHALL resolve to the default shape of the chip kind.

#### Scenario: Custom shape
- **WHEN** a chip sets a shape such as a cut corner, a percent corner or a theme token
- **THEN** its container is drawn with that shape and its border, if any, follows it

#### Scenario: Default shape
- **WHEN** a chip sets no shape
- **THEN** its container keeps the default shape of that chip kind

### Requirement: Chip colors apply over the variant's defaults
Each chip SHALL accept a colors schema of its own kind, and each color set SHALL replace the matching color of the selected chip and variant's default colors while every color left out keeps that default. Assist and suggestion chips SHALL share one colors schema, while the filter chip and the input chip each have their own.

#### Scenario: Override the label color of an elevated chip
- **WHEN** an elevated chip sets only the label color
- **THEN** the label uses the given color and every other color keeps the elevated chip's default

#### Scenario: Selected state colors
- **WHEN** a filter chip or an input chip sets a selected container color
- **THEN** the chip uses it while selected and keeps the default container color while unselected

#### Scenario: Filter chip icon color
- **WHEN** a filter chip sets its single icon color
- **THEN** both its leading and its trailing icon use that color

#### Scenario: Input chip icon colors
- **WHEN** an input chip sets a leading icon color and a trailing icon color
- **THEN** each icon uses its own color

### Requirement: Chip elevation follows the chip and variant
Each chip SHALL accept an elevation schema whose states each replace the matching state of the default elevation of the selected chip and variant, and a state left out SHALL keep the default Compose derives for it, including the states that default to the resting elevation.

#### Scenario: Override one state
- **WHEN** a flat assist chip sets only the dragged elevation
- **THEN** the dragged state uses the given elevation and the other states keep their defaults

#### Scenario: Resting elevation drives the derived states
- **WHEN** a flat assist, suggestion or input chip sets only its resting elevation
- **THEN** its pressed, focused, hovered and disabled states take that elevation, as in Compose

#### Scenario: Flat filter chip states
- **WHEN** a flat filter chip sets only its resting elevation
- **THEN** its pressed, focused and hovered states keep their own defaults and only its disabled state follows the resting elevation

#### Scenario: Elevated variants
- **WHEN** an elevated chip sets no elevation
- **THEN** it keeps the elevated variant's own default elevation

### Requirement: Chip border
Each chip SHALL accept a border stroke schema, drawn with the stroke's color and thickness along the chip's own shape. An absent border SHALL resolve to the default of the chip kind and variant, which is an outline for the flat chips, depends on the enabled and selected states for the filter and input chips, and is none for the elevated chips.

#### Scenario: Border on an elevated chip
- **WHEN** an elevated chip sets a border
- **THEN** that border is drawn along the chip's shape

#### Scenario: Replacing the default outline
- **WHEN** a flat chip sets a border
- **THEN** the given border replaces the default outline

#### Scenario: Default border of a selectable chip
- **WHEN** a flat filter chip or an input chip sets no border
- **THEN** it keeps the default border for its current enabled and selected state

#### Scenario: Elevated chip without a border
- **WHEN** an elevated chip sets no border
- **THEN** it has no border

### Requirement: Chip horizontal arrangement and content padding
Each chip SHALL accept a horizontal arrangement for the layout of its icons and label, and a content padding schema that replaces the chip's own inner padding and not the tile's outer padding. Absent values SHALL resolve to the chip kind's defaults.

#### Scenario: Arrangement
- **WHEN** a chip sets a horizontal arrangement
- **THEN** its leading icon, label and trailing icon are laid out with it

#### Scenario: Content padding
- **WHEN** a chip sets content padding
- **THEN** the space between the container edge and the content is the given padding, and the tile's style padding is unaffected

#### Scenario: Input chip default padding
- **WHEN** an input chip sets no content padding
- **THEN** its padding is the Compose default for whether it has an avatar, a leading icon and a trailing icon

### Requirement: Input chip avatar
The input chip SHALL accept an optional child tile as its avatar, rendered at the start of the chip. The avatar SHALL be a full tile, with its own events and style, and SHALL be reachable by its id like any other tile.

#### Scenario: Photo avatar
- **WHEN** an input chip sets an image tile as its avatar
- **THEN** the image is shown at the start of the chip

#### Scenario: No avatar
- **WHEN** an input chip sets no avatar
- **THEN** it renders as before, with the leading icon if one is set

#### Scenario: Avatar updates
- **WHEN** an event updates the avatar tile by its id
- **THEN** the avatar re-renders with the update

#### Scenario: Avatar in the schema round trip
- **WHEN** a screen containing an input chip with an avatar is read back from its holders
- **THEN** the avatar tile is part of the chip's schema

### Requirement: Selection and triggers are unchanged
The new fields SHALL NOT change which triggers the chips fire or how a selectable chip toggles, and a chip SHALL keep dispatching its triggers whatever its appearance.

#### Scenario: Tap on a styled filter chip
- **WHEN** a filter chip with custom colors and shape is tapped
- **THEN** it fires the check or uncheck trigger and then the check-changed trigger, as before

### Requirement: Older payloads without the new fields render as before
A payload that omits the new fields SHALL deserialize and render the same as before this change.

#### Scenario: Pre-existing chip payloads
- **WHEN** a payload written before this change describes any of the four chips
- **THEN** it deserializes without error and renders identically
