# screen-overlay-appearance Specification

## Purpose
Defines the appearance a backend can give to the overlays a screen displays (dialog, bottom sheet, modal bottom sheet and snackbar), carried by the event that displays each one, so an overlay can match the product's look instead of always using the defaults.

## Requirements

### Requirement: Overlays keep their current look unless an appearance is given
Every `appearance` this capability adds SHALL be optional, and an overlay displayed without one SHALL look and behave as before.

#### Scenario: No appearance
- **WHEN** an overlay is displayed by an event with no `appearance`
- **THEN** it looks as it did before this change

### Requirement: A dialog accepts shape, colors and elevation
The event that displays a dialog SHALL accept an `appearance` with `shape`, `containerColor`, `contentColor` and `tonalElevation`, and the dialog's surface SHALL use them, each falling back to the current look when left out.

#### Scenario: A colored dialog
- **WHEN** a dialog is displayed with a `containerColor`
- **THEN** its surface takes that color

### Requirement: Sheets accept shape, colors, elevation, width and drag handle
The events that display a bottom sheet and a modal bottom sheet SHALL accept an `appearance` with `shape`, `containerColor`, `contentColor`, `tonalElevation`, `maxWidth` in dp and `dragHandle`, and the modal one also `scrimColor`. A value left out SHALL keep the current look. `dragHandle` `true` SHALL draw the drag handle, `false` SHALL draw no handle and no spacer in its place, and absent SHALL keep the current rule: the handle when the sheet is cancellable and a spacer otherwise.

#### Scenario: A rounded modal sheet with a scrim
- **WHEN** a modal bottom sheet is displayed with a `shape` and a `scrimColor`
- **THEN** the sheet takes that shape and the area behind it takes that scrim color

#### Scenario: No drag handle
- **WHEN** a cancellable sheet sets `dragHandle` to `false`
- **THEN** no drag handle is drawn

#### Scenario: A narrower sheet
- **WHEN** a sheet sets `maxWidth`
- **THEN** it is at most that wide

### Requirement: A snackbar accepts colors and shape
The event that displays a snackbar SHALL accept an `appearance` with `containerColor`, `contentColor`, `actionContentColor`, `dismissActionContentColor` and `shape`, and the snackbar SHALL use them, each falling back to the Material 3 default when left out. The `OnSnackbarAction` and `OnSnackbarDismissed` triggers SHALL fire as before.

#### Scenario: A colored snackbar
- **WHEN** a snackbar is displayed with a `containerColor`
- **THEN** it takes that color

#### Scenario: The action still fires
- **WHEN** the action of a styled snackbar is tapped
- **THEN** `OnSnackbarAction` fires

### Requirement: The drawer keeps its current look
The navigation drawer's scrim color and gestures SHALL not change in this capability.

#### Scenario: A drawer
- **WHEN** a screen displays its navigation drawer
- **THEN** the drawer looks and behaves as before

### Requirement: Older payloads decode as before
A payload written before this change SHALL decode and render the same as before.

#### Scenario: An old display event
- **WHEN** a `DisplayDialog`, `DisplayBottomSheet`, `DisplayModalBottomSheet` or `DisplaySnackbar` payload written before this change is decoded
- **THEN** it decodes, with `appearance` absent
