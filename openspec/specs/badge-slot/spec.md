# badge-slot Specification

## Purpose
Defines the colors of the `Badge` tile and the `badge` slot that lets an `Icon` or an `IconButton` carry a badge, the way a Compose `BadgedBox` hosts one, so a backend can show a notification count on an icon without wrapper tiles.

## Requirements

### Requirement: Badge accepts container and content colors
`Badge` SHALL accept `containerColor` and `contentColor`, and a color left out SHALL keep the Compose default, the content color following the container color.

#### Scenario: A colored badge
- **WHEN** a `Badge` sets only `containerColor`
- **THEN** it is drawn with that color and its content color follows it

#### Scenario: Nothing set
- **WHEN** a `Badge` sets neither color
- **THEN** it renders as before

### Requirement: Icon and IconButton accept a badge tile
`Icon` and `IconButton` SHALL accept an optional `badge` tile, and the host SHALL draw it at the top end of the icon, as a `BadgedBox` does, so that the badge overlaps the icon without enlarging the host.

#### Scenario: A badge on an icon
- **WHEN** an `Icon` sets a `Badge` with the text `3` as its `badge`
- **THEN** the badge is drawn at the top end of the icon and the icon keeps its size

#### Scenario: A badge on an icon button
- **WHEN** an `IconButton` sets a `Badge` as its `badge`
- **THEN** the badge is drawn at the top end of the button's icon and tapping the button still fires its events

#### Scenario: No badge
- **WHEN** an `Icon` or `IconButton` sets no `badge`
- **THEN** it renders as before

### Requirement: The badge is a child tile of its host
The `badge` tile SHALL be a child of its host tile that can be found by its id and updated with `UpdateTiles`, and reading the host's schema back SHALL return the badge.

#### Scenario: Updating the badge
- **WHEN** an event updates the `content` of the badge tile of an `Icon` by its id
- **THEN** the icon shows the new badge text

### Requirement: Older payloads decode as before
A payload written before this change SHALL decode and render the same as before.

#### Scenario: An old icon
- **WHEN** an `Icon`, `IconButton` or `Badge` payload written before this change is decoded
- **THEN** it decodes, with every new field absent
