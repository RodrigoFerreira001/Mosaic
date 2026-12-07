# menu-and-tooltip-tiles Specification

## Purpose
Defines the parameters `Menu` and `Tooltip` accept beyond their content, each with the default look when absent, and the trigger a tooltip fires when dismissed, so a backend can place, shape, color and elevate a menu and control how a tooltip behaves.

## Requirements

### Requirement: Absent parameters keep the current look
Every parameter this capability adds SHALL be optional, and a menu or tooltip that omits all of them SHALL render as it did before.

#### Scenario: Nothing set
- **WHEN** a `Menu` or a `Tooltip` sets none of the new parameters
- **THEN** it renders as before

### Requirement: Menu accepts position and popup behavior
`Menu` SHALL accept `offsetX` and `offsetY` in dp, which move the dropdown from its anchor, and the popup properties `focusable`, `dismissOnBackPress` and `dismissOnClickOutside`, which `Popup` already names the same way.

#### Scenario: An offset
- **WHEN** a menu sets `offsetY` to 16
- **THEN** its dropdown opens 16dp lower than without it

#### Scenario: Not dismissed by a tap outside
- **WHEN** a menu sets `dismissOnClickOutside` to `false` and the user taps outside it
- **THEN** the menu stays open

### Requirement: Menu accepts container appearance
`Menu` SHALL accept `shape`, `containerColor`, `tonalElevation`, `shadowElevation` and `border`, and a value left out SHALL keep the current look of the menu.

#### Scenario: A colored menu
- **WHEN** a menu sets `containerColor`
- **THEN** its dropdown takes that color

### Requirement: Menu accepts item colors, padding and a disabled state
`Menu` SHALL accept `colors` for every item and `contentPadding` for every item, and each item SHALL accept `enabled`. A disabled item SHALL fire no `OnMenuItemClick` and take the disabled colors.

#### Scenario: A disabled item
- **WHEN** a menu item sets `enabled` to `false` and is tapped
- **THEN** no `OnMenuItemClick` fires for it

#### Scenario: Item colors
- **WHEN** a menu sets the text color of `colors`
- **THEN** every item's text takes that color

### Requirement: Tooltip accepts elevation, input behavior and a dismiss trigger
`Tooltip` SHALL accept `tonalElevation` and `shadowElevation`, `focusable`, `enableUserInput` (whether touch and hover show it) and `hasAction`, and SHALL fire `OnTooltipDismiss` when the user dismisses it, only when an event for it is declared.

#### Scenario: Input disabled
- **WHEN** a tooltip sets `enableUserInput` to `false`
- **THEN** a long press or a hover on its content does not show it

#### Scenario: Dismissed
- **WHEN** a tooltip with an `OnTooltipDismiss` event is dismissed by the user
- **THEN** that event fires

### Requirement: Older payloads decode as before
A payload written before this change SHALL decode and render the same as before.

#### Scenario: An old menu
- **WHEN** a `Menu` or a `Tooltip` payload written before this change is decoded
- **THEN** it decodes, with every new field absent
