# segmented-button-tiles Specification

## Purpose
Defines the `SingleChoiceSegmentedButtonRow` and `MultiChoiceSegmentedButtonRow` tiles and the segment items they hold, the Material 3 segmented buttons for a mutually exclusive choice or a set of toggles.

## Requirements

### Requirement: A segmented row draws its segments joined
Each row SHALL draw its `items` as `SegmentedButton`s side by side, spaced by `space`, giving each segment the shape that fits its position in the row (a rounded start, a rounded end and square middles) as `SegmentedButtonDefaults.itemShape` does. Each item has an id, a `label` and an optional `icon`, and its own `enabled`, `colors`, `border` and `contentPadding`.

#### Scenario: Three segments
- **WHEN** a row has three items
- **THEN** the first has rounded start corners, the last rounded end corners and the middle one square corners

### Requirement: A single-choice row selects one segment
`SingleChoiceSegmentedButtonRow` SHALL show the item whose id is `selectedItemId` as selected, with the selected icon, and a tap on a segment SHALL select it in the client without a server response and fire `OnSegmentedButtonItemClick` with the item's id.

#### Scenario: Choosing a segment
- **WHEN** the user taps an unselected segment
- **THEN** it becomes the selected one, the previous one is cleared and the trigger fires with its id

### Requirement: A multi-choice row toggles segments
`MultiChoiceSegmentedButtonRow` SHALL show every item whose id is in `checkedItemIds` as checked, and a tap SHALL flip that segment in the client and fire `OnSegmentedButtonItemClick` with its id and then `OnCheck` or `OnUncheck` and `OnCheckChanged`.

#### Scenario: Toggling a segment
- **WHEN** the user taps a checked segment
- **THEN** it becomes unchecked and `OnUncheck` fires after the item trigger

### Requirement: Segments can be disabled and recolored
A segment with `enabled` set to `false` SHALL ignore taps and fire nothing. `colors` SHALL set the active, inactive and disabled container, content and border colors, each left out keeping the Compose default.

#### Scenario: A disabled segment
- **WHEN** an item sets `enabled` to `false`
- **THEN** it is drawn with the disabled colors and a tap does nothing
