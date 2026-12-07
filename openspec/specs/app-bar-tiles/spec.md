# app-bar-tiles Specification

## Purpose
Defines the parameters `TopAppBar` and `BottomAppBar` accept beyond their slots, each with the Compose default when absent, so a backend can color, size, inset and pad the bars the way a Compose developer would.

## Requirements

### Requirement: Absent parameters keep the Compose defaults
Every parameter this capability adds SHALL be optional, and a bar that omits all of them SHALL render as it did before, which is the Compose default of its composable.

#### Scenario: Nothing set
- **WHEN** a `TopAppBar` or a `BottomAppBar` sets none of the new parameters
- **THEN** it renders as before

### Requirement: TopAppBar accepts colors, insets, heights and padding
`TopAppBar` SHALL accept `colors` (container, scrolled container, navigation icon, title, action icon and subtitle colors), `containerInsets`, `expandedHeight` in dp, and `collapsedHeight` in dp, `contentPadding`, `subtitle` and `titleHorizontalAlignment` where the bar style takes them. A parameter the chosen bar style does not take SHALL be ignored.

#### Scenario: Colors
- **WHEN** a bar sets only the container color of `colors`
- **THEN** its container takes that color and every other color keeps the Compose default

#### Scenario: Expanded height
- **WHEN** a bar sets `expandedHeight`
- **THEN** the bar is that tall when expanded

#### Scenario: A parameter the style does not take
- **WHEN** a center-aligned bar sets `subtitle` or `titleHorizontalAlignment`
- **THEN** they are ignored and the bar renders as without them

### Requirement: TopAppBar subtitle is a tile slot
`TopAppBar` SHALL accept an optional `subtitle` tile, rendered in the subtitle slot of the default bar style.

#### Scenario: A subtitle
- **WHEN** a default bar sets a `subtitle` tile
- **THEN** that tile is drawn under the title

### Requirement: BottomAppBar accepts colors, elevation, padding and insets
`BottomAppBar` SHALL accept `containerColor`, `contentColor`, `tonalElevation`, `contentPadding` and `containerInsets`.

#### Scenario: Container color
- **WHEN** a bottom bar sets `containerColor`
- **THEN** its container takes that color

### Requirement: Container insets pad inside the container
`containerInsets` SHALL be applied as the bar's own window insets, so the bar's background extends under the system area, and SHALL be independent of `style.windowInsets`, which pads outside the tile.

#### Scenario: A status bar inset
- **WHEN** a top bar sets the status bar as `containerInsets`
- **THEN** its container is drawn under the status bar and its content sits below it

### Requirement: Older payloads decode as before
A payload written before this change SHALL decode and render the same as before.

#### Scenario: An old bar
- **WHEN** a payload of a `TopAppBar` or a `BottomAppBar` written before this change is decoded
- **THEN** it decodes, with every new field absent
