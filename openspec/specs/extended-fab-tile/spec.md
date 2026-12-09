# extended-fab-tile Specification

## Purpose
Defines the `ExtendedFloatingActionButton` tile, the Material 3 floating action button with a text label, so a backend can offer a prominent labeled action without a client release.

## Requirements

### Requirement: ExtendedFloatingActionButton shows a label and an optional icon
`ExtendedFloatingActionButton` SHALL draw a floating action button with `text` and, when `icon` is set, the icon before it. When `expanded` is `false` it SHALL collapse to the icon only. A parameter left out SHALL keep the Compose default: expanded, the default size, the extended FAB shape, container and content colors and elevation.

#### Scenario: A labeled FAB
- **WHEN** an `ExtendedFloatingActionButton` sets `text` to "Compose" and an `icon`
- **THEN** it draws the icon followed by the text in a floating action button

#### Scenario: Collapsed
- **WHEN** `expanded` is `false`
- **THEN** only the icon is drawn

### Requirement: ExtendedFloatingActionButton has four sizes
`size` SHALL pick between the default, small, medium and large extended FAB; left out it SHALL be the default one.

#### Scenario: A large extended FAB
- **WHEN** `size` is large
- **THEN** the button is drawn with the large extended FAB size, shape and typography

### Requirement: ExtendedFloatingActionButton is styled like the FloatingActionButton
`shape`, `containerColor`, `contentColor` and `elevation` SHALL mean what they mean on `FloatingActionButton`; each left out keeps the Compose default.

#### Scenario: A colored FAB
- **WHEN** `containerColor` and `contentColor` are set
- **THEN** the button and its content take those colors

### Requirement: ExtendedFloatingActionButton fires OnClick
A tap SHALL fire `OnClick`; the tile declares `OnClick` among its triggers.

#### Scenario: A tap
- **WHEN** the user taps the button
- **THEN** the events declared for `OnClick` run
