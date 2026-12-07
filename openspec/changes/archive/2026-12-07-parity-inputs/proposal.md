# Proposal

## Why

`Checkbox`, `Switch`, `RadioButton`, `TextField`, `DropdownList`, `DatePicker` and `TimePicker` render Material 3 input composables, but the parity matrix (`.claude/context/parity-matrix.md`) lists their colors, shape, text style, read-only state, the switch thumb icon and almost everything about the dropdown menu, the date dialog and the time dialog as `missing`. The three composed tiles (`DropdownList`, `DatePicker`, `TimePicker`) also hide the text field they use as their anchor, so a picker cannot even have a label. The schemas that carry the colors already exist (`parity-foundations`); this change wires them into the seven tiles and adds the remaining parameters.

## What Changes

- **`Checkbox`**, **`RadioButton`**: add `colors` (`CheckboxColorsSchema`, `RadioButtonColorsSchema`).
- **`Switch`**: add `colors` (`SwitchColorsSchema`) and `thumbIcon` (`IconSchema`), the icon shown inside the thumb (Compose's `thumbContent` slot).
- **`TextField`**: add `shape` (`ShapeSchema`), `colors` (`TextFieldColorsSchema`), `readOnly`, and the text style as ten flat fields with the same names and types as `SimpleText` (`color`, `typography`, `fontSize`, `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing`, `textDecoration`, `textAlign`, `lineHeight`). `singleLine` is not added: `maxLines = 1` is its equivalent. `keyboardActions` is already covered by the `OnKeyboard*` triggers.
- **`DropdownList`**: the anchor field gets `label`, `placeholder`, `shape` and `colors` (`TextFieldColorsSchema`); the menu gets `menuShape`, `menuContainerColor`, `menuTonalElevation`, `menuShadowElevation`, `menuBorder` and `menuMatchAnchorWidth`; the items get `itemColors` (`MenuItemColorsSchema`) and `itemContentPadding`, and each `SelectOption` gets `leadingIcon` and `trailingIcon`.
- **`DatePicker`**: the anchor gets `label`, `placeholder`, `shape` and `colors`; the dialog gets `dialogShape`, `dialogTonalElevation`, `dialogDismissOnBackPress` and `dialogDismissOnClickOutside`; the picker gets `pickerColors` (`DatePickerColorsSchema`, applied to the dialog and the picker), `pickerTitle`, `pickerHeadline` and `pickerShowModeToggle`; the state gets `yearRange` and `displayMode`.
- **`TimePicker`**: the anchor gets `label`, `placeholder`, `shape` and `colors`; the dialog gets `dialogShape`, `dialogContainerColor`, `dialogTitle`, `dialogDismissOnBackPress` and `dialogDismissOnClickOutside`; the picker gets `pickerColors` (`TimePickerColorsSchema`) and `pickerLayoutType`; the state gets `is24Hour`.
- **The parity matrix is corrected**: it gains the `ExposedDropdownMenu` composable the dropdown calls and the state creation parameters of the two pickers, which it omitted, and marks `keyboardActions` and `singleLine` as mapped with a note.
- Every new field is optional. An absent value keeps the Compose default, with two exceptions that keep what the tile already does: the time picker stays 24-hour and vertical when `is24Hour` and `pickerLayoutType` are absent.
- The tile catalog, skills, showroom pages and parity matrix rows are updated for the seven tiles, with a demo variation per new parameter. Additive only; the framework version stays at `2.0.0`, which the whole parity roadmap ships as.

## Capabilities

### New Capabilities

- `input-tiles`: what the seven input tiles accept to customize colors, shape, text style, read-only state and the pieces of the dropdown, date picker and time picker, how an absent value resolves, and which parameters apply to which part.

### Modified Capabilities

None. `component-appearance-schemas`, `shape-schema` and `color-schema` already describe the types these tiles accept; the parity-matrix capability gains rows, not requirements.

## Impact

- **Modules**: `mosaic-core` (seven tile schemas and their KDoc), `mosaic-server` (seven builders and DSL functions), `mosaic-client` (seven renderers), `sample-server` (seven tile detail pages), `sample-client` (unchanged).
- **Rule 8 sync targets** (KDoc, `tiles-catalog.md`, `skill/mosaic-server`, showroom, parity matrix rows): all seven tiles are impacted.
- **Compatibility**: additive. A tile that sets none of the new fields serializes and renders exactly as before.
- **Dependencies**: none added.

## Out of Scope

- The date picker `dateFormatter`, `TimeInput`, `DateRangePicker`, the picker mode toggle button of the time dialog, `TriStateCheckbox` and `SecureTextField`: components or locale formatting that belong to front B, or need a new tile.
- `selectableDates` (a predicate, not serializable), `focusRequester` and `interactionSource` (runtime objects), and the `DialogProperties` fields other than the two dismiss flags.
- `contentPadding` and `colors` of the text field `prefix`/`suffix`, and Expressive overloads.
- Changing selection, open/close or typing behavior, and the triggers the inputs fire.
