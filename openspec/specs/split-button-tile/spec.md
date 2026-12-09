# split-button-tile Specification

## Purpose
Defines the `SplitButton` tile, a Material 3 button with a primary action and a menu of related actions, so a backend can offer a default action with alternatives.

## Requirements

### Requirement: SplitButton has a leading action and a trailing menu
`SplitButton` SHALL draw a leading button with `text` and an optional `icon` and a trailing button that opens a menu of `items` (each an id, a `label`, an optional `icon` and `enabled`), in the `buttonType` variant (filled, tonal, outlined or elevated; filled when left out) and `size`. `enabled` set to `false` SHALL disable both buttons.

#### Scenario: Opening the menu
- **WHEN** the user taps the trailing button
- **THEN** the menu lists the items and the trailing button shows its expanded look

### Requirement: SplitButton fires triggers
A tap on the leading button SHALL fire `OnClick`; a tap on a menu item SHALL fire `OnSplitButtonItemClick` with the item's id and close the menu; a disabled item SHALL fire nothing.

#### Scenario: Choosing an item
- **WHEN** the user taps an enabled item
- **THEN** `OnSplitButtonItemClick` fires with its id and the menu closes
