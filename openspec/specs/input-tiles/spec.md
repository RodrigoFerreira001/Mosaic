# input-tiles Specification

## Purpose
Defines what the Checkbox, Switch, RadioButton, TextField, DropdownList, DatePicker and TimePicker tiles accept to customize their Material 3 colors, shape, text style and the separate parts of the dropdown, date picker and time picker, and how an absent value resolves to the Compose default, so a backend can style an input the way a Compose developer would.

## Requirements

### Requirement: Absent appearance values keep the Compose defaults
Every appearance field of the seven input tiles SHALL be optional, and a tile that omits all of them SHALL render as it did before this capability, which is the Compose default of its composable except for the time picker's 24-hour format and vertical layout.

#### Scenario: No appearance fields
- **WHEN** an input tile sets none of the appearance fields
- **THEN** it renders with the colors, shape, text style and layout it used before

#### Scenario: One field set
- **WHEN** only one appearance field is set
- **THEN** only that aspect changes and every other aspect keeps its default

### Requirement: Selection controls accept colors
The Checkbox, the Switch and the RadioButton SHALL each accept a colors schema of their own kind, and each color set SHALL replace the matching color of the component's default colors while every color left out keeps its default.

#### Scenario: Checked box color
- **WHEN** a Checkbox sets only its checked box color
- **THEN** the box uses that color when checked and keeps the default colors in every other state

#### Scenario: Disabled colors
- **WHEN** a Switch or a RadioButton is disabled and sets disabled colors
- **THEN** it renders with those colors

### Requirement: Switch thumb icon
The Switch SHALL accept an optional icon rendered inside its thumb, and without one it SHALL render a plain thumb.

#### Scenario: Thumb icon
- **WHEN** a Switch sets a thumb icon
- **THEN** the icon is drawn inside the thumb in both the checked and the unchecked state

#### Scenario: No thumb icon
- **WHEN** a Switch sets no thumb icon
- **THEN** its thumb has no content, as before

### Requirement: TextField shape, colors, read-only and text style
The TextField SHALL accept a shape schema, a text field colors schema, a read-only flag and a text style given as a typography token plus per-property overrides with the same names and meaning as the SimpleText tile. A typography token SHALL be the base style and each override SHALL replace one property of it, and an absent text style SHALL keep the ambient style.

#### Scenario: Read-only field
- **WHEN** a TextField is read-only
- **THEN** its text cannot be edited, while it can still be focused and selected

#### Scenario: Text style override
- **WHEN** a TextField sets a typography token and a font weight
- **THEN** the typed text uses the token with that weight

#### Scenario: Colors apply to the field kind
- **WHEN** an outlined TextField sets a focused indicator color
- **THEN** that color paints the focused border of the outlined field

#### Scenario: Shape
- **WHEN** a TextField sets a shape
- **THEN** its container, and its indicator or border, follow that shape, and without one the default shape of its kind is kept

### Requirement: Single line equals one maximum line
The TextField SHALL NOT add a single-line flag; a field limited to one line is expressed with a maximum of one line, which limits the line count but does not make the field a horizontally scrolling single-line field the way Compose's `singleLine` does.

#### Scenario: One line
- **WHEN** a TextField sets its maximum lines to 1
- **THEN** it is limited to one line

### Requirement: Keyboard actions are triggers
The TextField SHALL keep expressing the keyboard action callbacks through its keyboard action triggers, and no separate keyboard actions field SHALL exist.

#### Scenario: Done pressed
- **WHEN** the IME done action is pressed in a TextField that declares an event for the keyboard done trigger
- **THEN** that event runs

### Requirement: The anchor field of the composed inputs
The DropdownList, the DatePicker and the TimePicker SHALL each accept a label, a placeholder, a shape and a text field colors schema for their anchor text field, with the same names and meaning as the TextField, and each absent value SHALL keep that field's default.

#### Scenario: Label on a picker
- **WHEN** a DatePicker sets a label
- **THEN** its anchor field shows that label

#### Scenario: Anchor colors
- **WHEN** a DropdownList sets text field colors
- **THEN** its anchor field uses them over the dropdown's own default text field colors

#### Scenario: No anchor fields
- **WHEN** none of the four is set
- **THEN** the anchor field renders as before

### Requirement: Dropdown menu and items
The DropdownList SHALL accept, for its menu, a shape, a container color, a tonal elevation, a shadow elevation, a border stroke and a flag for matching the anchor's width, and, for its items, a menu item colors schema and a content padding. Each option SHALL accept an optional leading icon and trailing icon, and each absent value SHALL keep the Compose default of the menu or the item.

#### Scenario: Menu shape and container color
- **WHEN** a DropdownList sets a menu shape and a menu container color
- **THEN** the opened menu uses them

#### Scenario: Option icons
- **WHEN** an option sets a leading icon
- **THEN** the item for that option shows the icon before its label, and other options are unaffected

#### Scenario: Item colors
- **WHEN** a DropdownList sets item colors with only the text color
- **THEN** every item uses that text color and keeps the other default item colors

#### Scenario: Menu width
- **WHEN** the match-anchor-width flag is false
- **THEN** the menu is sized by its content instead of the anchor's width

### Requirement: Date picker dialog and picker
The DatePicker SHALL accept, for its dialog, a shape, a tonal elevation and flags for dismissing on back press and on a click outside, and, for the picker, a date picker colors schema applied to both the dialog and the picker, a title, a headline and a flag for showing the mode toggle. Each absent value SHALL keep the Compose default.

#### Scenario: Picker title
- **WHEN** a DatePicker sets a picker title
- **THEN** the opened picker shows that title in place of the default one

#### Scenario: Picker colors
- **WHEN** a DatePicker sets a selected day container color
- **THEN** the selected day in the opened picker uses it

#### Scenario: Dismiss flags
- **WHEN** the dismiss on a click outside flag is false
- **THEN** a click outside the dialog does not close it

#### Scenario: Mode toggle
- **WHEN** the show mode toggle flag is false
- **THEN** the picker offers no switch to the text input mode

### Requirement: Date picker state
The DatePicker SHALL accept a year range and an initial display mode, and an absent value SHALL keep the Compose default, which is the default year range and the calendar mode.

#### Scenario: Year range
- **WHEN** a DatePicker sets a year range of 2020 to 2030
- **THEN** only years in that range can be chosen in the opened picker

#### Scenario: Initial display mode
- **WHEN** a DatePicker sets the input display mode
- **THEN** the opened picker starts in the text input mode

### Requirement: Time picker dialog and picker
The TimePicker SHALL accept, for its dialog, a shape, a container color, a title and flags for dismissing on back press and on a click outside, and, for the picker, a time picker colors schema and a layout type. An absent shape or container color SHALL keep the Compose default, and an absent layout type SHALL keep the vertical layout the tile already used.

#### Scenario: Dialog container color
- **WHEN** a TimePicker sets a dialog container color
- **THEN** the opened dialog uses it

#### Scenario: Horizontal layout
- **WHEN** a TimePicker sets the horizontal layout type
- **THEN** the picker lays out its clock and its selectors side by side

#### Scenario: Default layout
- **WHEN** a TimePicker sets no layout type
- **THEN** the picker uses the vertical layout, as before

### Requirement: Time picker format
The TimePicker SHALL accept a 24-hour flag, and an absent flag SHALL keep the 24-hour format the tile already used.

#### Scenario: Twelve-hour format
- **WHEN** a TimePicker sets the 24-hour flag to false
- **THEN** the opened picker shows a 12-hour clock with an AM and PM choice

#### Scenario: Default format
- **WHEN** a TimePicker sets no 24-hour flag
- **THEN** the picker is 24-hour, as before

### Requirement: Selection, typing and triggers are unchanged
The new fields SHALL NOT change which triggers the inputs fire or how they select, open, close or accept typing, and a styled input SHALL behave as an unstyled one.

#### Scenario: Styled checkbox tapped
- **WHEN** a Checkbox with custom colors is tapped
- **THEN** it toggles and fires its triggers as before

#### Scenario: Styled picker confirmed
- **WHEN** a DatePicker with custom colors and a year range is confirmed
- **THEN** it fires the date selected trigger with the ISO date, as before

### Requirement: Older payloads without the new fields render as before
A payload that omits the new fields SHALL deserialize and render the same as before this change.

#### Scenario: Pre-existing input payloads
- **WHEN** a payload written before this change describes any of the seven tiles
- **THEN** it deserializes without error and renders identically
