# search-bar-tile Specification

## Purpose
Defines the appearance of the `SearchBar` tile and its docked suggestions dropdown with an expanded state, the way a Compose `DockedSearchBar` shows suggestions under its field, so a backend can offer suggestions without a hand-built list.

## Requirements

### Requirement: Absent parameters keep the current look
Every parameter this capability adds SHALL be optional, and a search bar that omits all of them SHALL render and behave as before.

#### Scenario: Nothing set
- **WHEN** a `SearchBar` sets none of the new parameters
- **THEN** it renders and behaves as before

### Requirement: SearchBar accepts surface appearance
`SearchBar` SHALL accept `shape`, `containerColor`, `contentColor`, `tonalElevation`, `shadowElevation` and `border`, and a value left out SHALL keep the current look.

#### Scenario: A colored search bar
- **WHEN** a search bar sets `containerColor`
- **THEN** its field takes that color

### Requirement: SearchBar accepts suggestions shown in a dropdown
`SearchBar` SHALL accept `suggestions`, a block of tiles, and `expanded`. While `expanded` is `true` and `suggestions` is not empty, the search bar SHALL draw the suggestions in a dropdown surface directly under the field, with the same shape, container color, elevation and border as the field. A search bar with no suggestions SHALL never draw the dropdown.

#### Scenario: A dropdown of suggestions
- **WHEN** a search bar with suggestions is expanded
- **THEN** the suggestion tiles are drawn under the field

#### Scenario: No suggestions
- **WHEN** a search bar with no suggestions is focused
- **THEN** no dropdown is drawn

### Requirement: The field opens and closes the dropdown
Focusing the field of a search bar that has suggestions SHALL expand it, and running a search, tapping outside it or pressing Back SHALL collapse it. The server SHALL be able to set `expanded` with an update of the tile.

#### Scenario: Focus opens
- **WHEN** the user focuses the field of a search bar with suggestions
- **THEN** the search bar expands

#### Scenario: Search closes
- **WHEN** the user submits a search from an expanded search bar
- **THEN** the search bar collapses and `OnSearch` fires

#### Scenario: Opened by the server
- **WHEN** an update sets `expanded` to `true`
- **THEN** the dropdown is drawn

### Requirement: Expanding and collapsing fire triggers
`SearchBar` SHALL fire `OnSearchBarExpand` when it expands and `OnSearchBarCollapse` when it collapses, each only when an event for it is declared.

#### Scenario: Expand fires
- **WHEN** a search bar with an `OnSearchBarExpand` event expands
- **THEN** that event fires once

### Requirement: Suggestions are child tiles of the search bar
The suggestion tiles SHALL be children of the search bar that can be found by their ids and updated with `UpdateTiles`, and reading the schema back SHALL return them and the current `expanded` value.

#### Scenario: Updating a suggestion
- **WHEN** an event updates a suggestion tile by its id
- **THEN** the dropdown shows the new tile

### Requirement: Older payloads decode as before
A payload written before this change SHALL decode and render the same as before.

#### Scenario: An old search bar
- **WHEN** a `SearchBar` payload written before this change is decoded
- **THEN** it decodes, with every new field absent
