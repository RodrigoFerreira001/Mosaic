# time-input-and-search-bar-tiles Specification

## Purpose
Defines the `TimeInput`, `DockedSearchBar` and `ExpandedFullScreenSearchBar` tiles, the inline time entry and the two native Material 3 search bars.

## Requirements

### Requirement: TimeInput collects a time with text fields
`TimeInput` SHALL draw the time input with hour and minute fields at `time` (HH:mm, optional), in 24-hour form when `is24Hour` is `true`, with `colors` as `TimePicker` does, and fire `OnTimeSelected` with the time when it changes, keeping it in the client.

#### Scenario: Typing a time
- **WHEN** the user enters a new time
- **THEN** `OnTimeSelected` fires with it

### Requirement: DockedSearchBar expands in place
`DockedSearchBar` SHALL draw a search input with the parameters of the existing `SearchBar` tile and, when `expanded`, its `suggestions` in a panel docked under the input, firing `OnQueryChanged`, `OnSearch`, `OnQueryCleared` and the expand and collapse triggers `SearchBar` fires.

#### Scenario: Expanding
- **WHEN** the user taps the input
- **THEN** the docked panel shows the suggestions

### Requirement: ExpandedFullScreenSearchBar takes over the screen
`ExpandedFullScreenSearchBar` SHALL draw the same input and, when `expanded`, show its `suggestions` in a full-screen surface, with the same triggers and `dismissOnBackPress` and `dismissOnClickOutside` for the surface.

#### Scenario: Expanding
- **WHEN** the search bar expands
- **THEN** the suggestions fill the screen
