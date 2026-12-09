# tri-state-checkbox-tile Specification

## Purpose
Defines the `TriStateCheckbox` tile, the Material 3 checkbox that can be on, off or indeterminate, so a backend can build a parent checkbox that summarizes a group of children.

## Requirements

### Requirement: TriStateCheckbox draws three states
`TriStateCheckbox` SHALL draw a Material 3 checkbox in the state `state` names: on (a check mark), off (an empty box) or indeterminate (a dash). It SHALL be enabled unless `enabled` is `false` and SHALL draw only the box, with no label.

#### Scenario: Each state
- **WHEN** a `TriStateCheckbox` sets `state` to on, off and indeterminate
- **THEN** it draws the check mark, the empty box and the dash respectively

### Requirement: TriStateCheckbox advances on a tap
A tap SHALL move the checkbox on to a new state in the client, without a server response: an off or an indeterminate checkbox becomes on, and an on checkbox becomes off. A later server update of the tile SHALL replace that state.

#### Scenario: Tapping the indeterminate checkbox
- **WHEN** the user taps a `TriStateCheckbox` whose state is indeterminate
- **THEN** it becomes on

### Requirement: TriStateCheckbox fires check triggers
On every tap `TriStateCheckbox` SHALL fire `OnCheck` when the new state is on, `OnUncheck` when it is off, and `OnCheckChanged` always, right after one of the two, carrying the new state. When `enabled` is `false` it SHALL not react and SHALL fire nothing.

#### Scenario: Turning on
- **WHEN** the user taps an off `TriStateCheckbox`
- **THEN** `OnCheck` fires, then `OnCheckChanged`

### Requirement: TriStateCheckbox exposes its state
`TriStateCheckbox` SHALL expose its current state under the key a data read asks for, as the name of the state.

#### Scenario: Reading the state
- **WHEN** a `GetData` reads a `TriStateCheckbox` that is indeterminate
- **THEN** the value read names the indeterminate state

### Requirement: TriStateCheckbox uses the checkbox colors
`colors` SHALL be the same `CheckboxColorsSchema` that `Checkbox` uses; each color left out SHALL keep the Material 3 default.

#### Scenario: A recolored box
- **WHEN** a `TriStateCheckbox` sets only the checked box color
- **THEN** the on and indeterminate boxes take that color and every other color keeps its default
