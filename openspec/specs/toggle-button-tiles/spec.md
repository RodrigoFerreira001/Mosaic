# toggle-button-tiles Specification

## Purpose
Defines the `IconToggleButton`, `ToggleButton` and `ButtonGroup` tiles, the Material 3 buttons that keep an on/off state and the group that lays buttons out and overflows them into a menu, together with their schemas and the group item trigger.

## Requirements

### Requirement: IconToggleButton keeps a checked state
`IconToggleButton` SHALL draw an icon button in the `buttonType` variant (default, filled, tonal or outlined; default when left out) showing `icon`, or `checkedIcon` when it is set and the button is checked. A tap SHALL flip `checked` in the client without a server response and fire `OnCheck` or `OnUncheck`, then `OnCheckChanged`. `enabled` set to `false` SHALL make it ignore taps and fire nothing.

#### Scenario: Turning on
- **WHEN** the user taps an unchecked `IconToggleButton` that sets a `checkedIcon`
- **THEN** it becomes checked, draws the checked icon, and fires `OnCheck` then `OnCheckChanged`

### Requirement: IconToggleButton is styled by variant
`colors` SHALL set any of the container, content, disabled and checked colors, `shape` the shape and `border` the outline of the outlined variant; each left out keeps the default of the chosen variant.

#### Scenario: A filled toggle
- **WHEN** `buttonType` is filled and `checked` is `true`
- **THEN** the container takes the filled toggle button checked container color

### Requirement: ToggleButton keeps a checked state
`ToggleButton` SHALL draw a Material 3 toggle button in the `buttonType` variant (default, elevated, tonal or outlined) with `text` and an optional `icon`, in the checked or unchecked look. A tap SHALL flip `checked` in the client and fire `OnCheck` or `OnUncheck`, then `OnCheckChanged`; `enabled` set to `false` SHALL make it ignore taps and fire nothing.

#### Scenario: A labeled toggle
- **WHEN** a `ToggleButton` sets `text` and `checked`
- **THEN** it draws the label in the checked look and a tap unchecks it

### Requirement: ToggleButton can be shaped and colored
`shapes` SHALL set the shape at rest, pressed and checked, `colors` the container and content colors normal, disabled and checked, and `elevation`, `border` and `contentPadding` SHALL mean what they mean on `Button`; each left out keeps the Compose default.

#### Scenario: A checked shape
- **WHEN** `shapes` sets a checked shape and the button is checked
- **THEN** the button is drawn with that shape

### Requirement: ButtonGroup lays buttons out in a row with an overflow menu
`ButtonGroup` SHALL draw its `items`, each a clickable button or a toggleable button with a label and optional icon, in a row arranged by `arrangement` and aligned by `verticalAlignment`, sharing the free width by `expandedRatio` as Compose does. Items that do not fit SHALL move into an overflow menu opened by an overflow indicator.

#### Scenario: Items that fit
- **WHEN** the group is wide enough for every item
- **THEN** all items are drawn as buttons in a row

#### Scenario: Items that do not fit
- **WHEN** the group is too narrow for every item
- **THEN** the items that do not fit are listed in the overflow menu

### Requirement: ButtonGroup items fire triggers
A clickable item SHALL fire `OnButtonGroupItemClick` with the item's id; a toggleable item SHALL flip its checked state in the client and fire `OnCheck` or `OnUncheck`, `OnCheckChanged` and `OnButtonGroupItemClick` with its id. A disabled item SHALL fire nothing.

#### Scenario: A clickable item
- **WHEN** the user taps a clickable item
- **THEN** `OnButtonGroupItemClick` fires with the item's id
