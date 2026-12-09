# loading-indicator-tiles Specification

## Purpose
Defines the `LoadingIndicator` and `ContainedLoadingIndicator` tiles, the expressive Material 3 loading indicators, so a backend can show indeterminate or determinate loading.

## Requirements

### Requirement: LoadingIndicator is indeterminate unless it has a progress
`LoadingIndicator` SHALL draw the animated indicator; when `progress` is set (0 to 1) it SHALL draw the determinate indicator at that progress, and without it the indeterminate one. `color` SHALL set the indicator color, left out keeping the default.

#### Scenario: Indeterminate
- **WHEN** `progress` is left out
- **THEN** the indicator animates continuously

#### Scenario: Determinate
- **WHEN** `progress` is `0.5`
- **THEN** the indicator draws at half progress

### Requirement: ContainedLoadingIndicator draws the indicator on a container
`ContainedLoadingIndicator` SHALL draw the same indicator on a container whose color is `containerColor` and shape is `containerShape`, the indicator color being `indicatorColor`; each left out keeps the Compose default.

#### Scenario: A contained indicator
- **WHEN** `containerColor` is set
- **THEN** the indicator is drawn on a container of that color
