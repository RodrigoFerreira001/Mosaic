# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations`, `parity-buttons` and `parity-chips` changes for the schemas, resolvers and conventions this one reuses. Facts from the code and from the `material3-1.12.0-alpha03` sources:

- The simple tiles (`Checkbox`, `Switch`, `RadioButton`) call one composable each and pass only `modifier`, the value, `enabled` and the click handler. The defaults left behind are `CheckboxDefaults.colors()`, `SwitchDefaults.colors()` (with `thumbContent = null`) and `RadioButtonDefaults.colors()`.
- `TextField` calls `TextField` or `OutlinedTextField` by `kind` with the value-based overload. Left behind: `shape` (`TextFieldDefaults.shape` / `OutlinedTextFieldDefaults.shape`), `colors` (`TextFieldDefaults.colors()` / `OutlinedTextFieldDefaults.colors()`), `readOnly = false`, `textStyle = LocalTextStyle.current`. Its keyboard action callbacks already exist as the `OnKeyboardDone/Go/Next/Previous/Search/Send` triggers, and its schema has required (no-default) fields filled by the DSL.
- `SimpleText` already converts the ten text style fields (`color`, `typography`, `fontSize`, `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing`, `textDecoration`, `textAlign`, `lineHeight`) to a Compose style; the typography token is the base and each other field overrides one property.
- The three composed tiles are Mosaic compositions, not one Compose composable. `DropdownList` calls `ExposedDropdownMenuBox`, an anchor `TextField`/`OutlinedTextField` with `ExposedDropdownMenuDefaults.textFieldColors()`/`outlinedTextFieldColors()`, `ExposedDropdownMenu` (defaults: `matchAnchorWidth = true`, `shape = MenuDefaults.shape`, `containerColor = MenuDefaults.containerColor`, `tonalElevation = MenuDefaults.TonalElevation`, `shadowElevation = MenuDefaults.ShadowElevation`, `border = null`) and one `DropdownMenuItem` per option (defaults `MenuDefaults.itemColors()` and its content padding). The parity matrix omitted `ExposedDropdownMenu`.
- `DatePicker` and `TimePicker` each render a read-only anchor text field and, when `expanded`, a dialog: `DatePickerDialog` (defaults `shape = DatePickerDefaults.shape`, `tonalElevation = DatePickerDefaults.TonalElevation`, `colors = DatePickerDefaults.colors()`, `properties = DialogProperties(usePlatformDefaultWidth = false)`) with a `DatePicker` (defaults `colors`, a default title and headline, `showModeToggle = true`); and `TimePickerDialog` (defaults `shape`/`containerColor` from `TimePickerDialogDefaults`, the same `properties`, a required `title`, `modeToggleButton = null`) with a `TimePicker` (default `colors = TimePickerDefaults.colors()`).
- The time picker today is built with `is24Hour = true` and `TimePickerLayoutType.Vertical` and an empty title, which differ from the Compose defaults (the locale's format and an adaptive layout). The date picker state is built from the selected date only, so Compose's default `yearRange` and calendar mode apply.
- The parameters of `rememberDatePickerState` (`yearRange`, `initialDisplayMode`, `selectableDates`) and `rememberTimePickerState` (`is24Hour`) are creation parameters of hoisted state, and the matrix omitted them.
- Resolvers for `CheckboxColorsSchema`, `SwitchColorsSchema`, `RadioButtonColorsSchema`, `TextFieldColorsSchema`, `MenuItemColorsSchema`, `DatePickerColorsSchema`, `TimePickerColorsSchema`, `toComposeShape()`, `toComposeColor()`, `toBorderStroke()`, `toDp()` on `ElevationSchema` and `toPaddingValues()` already exist.
- `Popup` already exposes `dismissOnBackPress` and `dismissOnClickOutside` as flat fields.

## Goals / Non-Goals

**Goals:**
- Every parameter of the Compose composables behind the seven tiles that can cross the wire is reachable, with the Compose default when absent.
- A tile that sets none of the new fields renders and behaves exactly as today.
- The parity matrix lists what these tiles really call, including what it omitted.

**Non-Goals:**
- New tiles, locale formatting, and runtime objects.

## Decisions

### D1. Field names, types and the naming rule for composed tiles
All new fields are nullable with a `null` default, so with `explicitNulls = false` they are absent from the JSON until set. For the simple tiles the names follow the Compose parameters. For the tiles that join several composables (decided by the developer): the visible anchor text field keeps the plain TextField names (`label`, `placeholder`, `shape`, `colors`) and every other part gets a role prefix: `menu…`, `item…`, `dialog…`, `picker…`.

| Tile | New fields |
|---|---|
| `Checkbox` | `colors: CheckboxColorsSchema?` |
| `RadioButton` | `colors: RadioButtonColorsSchema?` |
| `Switch` | `colors: SwitchColorsSchema?`, `thumbIcon: IconSchema?` |
| `TextField` | `shape: ShapeSchema?`, `colors: TextFieldColorsSchema?`, `readOnly: Boolean?`, and `color: ColorSchema?`, `typography: TypographySchema?`, `fontSize: Float?`, `fontStyle: FontStyleSchema?`, `fontWeight: FontWeightSchema?`, `fontFamily: FontFamilySchema?`, `letterSpacing: Float?`, `textDecoration: TextDecorationSchema?`, `textAlign: TextAlignSchema?`, `lineHeight: Float?` |
| `DropdownList` | anchor: `label: String?`, `placeholder: String?`, `shape`, `colors: TextFieldColorsSchema?`; menu: `menuShape`, `menuContainerColor: ColorSchema?`, `menuTonalElevation: ElevationSchema?`, `menuShadowElevation: ElevationSchema?`, `menuBorder: BorderStrokeSchema?`, `menuMatchAnchorWidth: Boolean?`; items: `itemColors: MenuItemColorsSchema?`, `itemContentPadding: PaddingSchema?`; `SelectOption`: `leadingIcon: IconSchema?`, `trailingIcon: IconSchema?` |
| `DatePicker` | anchor: `label`, `placeholder`, `shape`, `colors`; dialog: `dialogShape`, `dialogTonalElevation`, `dialogDismissOnBackPress: Boolean?`, `dialogDismissOnClickOutside: Boolean?`; picker: `pickerColors: DatePickerColorsSchema?`, `pickerTitle: String?`, `pickerHeadline: String?`, `pickerShowModeToggle: Boolean?`; state: `yearRange: YearRange?`, `displayMode: DisplayMode?` |
| `TimePicker` | anchor: `label`, `placeholder`, `shape`, `colors`; dialog: `dialogShape`, `dialogContainerColor`, `dialogTitle: String?`, `dialogDismissOnBackPress`, `dialogDismissOnClickOutside`; picker: `pickerColors: TimePickerColorsSchema?`, `pickerLayoutType: LayoutType?`; state: `is24Hour: Boolean?` |

`DatePickerTileSchema.YearRange(start: Int, end: Int)`, `DatePickerTileSchema.DisplayMode` (`PICKER`, `INPUT`) and `TimePickerTileSchema.LayoutType` (`VERTICAL`, `HORIZONTAL`) are nested like the existing `Kind`, `State` and `Style` enums. `DatePickerColorsSchema` applies to both `DatePickerDialog` and `DatePicker`, which take the same Compose type. Two name notes: the switch slot is `thumbIcon` and not `thumbContent`, because it holds an icon and not arbitrary content, the same way the text field's icon slots are `leadingIcon` and `trailingIcon`; and the text style is ten flat fields, decided by the developer, so the `TextField` mirrors `SimpleText` instead of introducing a text style type.

### D2. Renderers pass the Compose default explicitly when a field is absent
Each renderer resolves its own values, so an absent field gives, by construction, what Compose would use:

| Part | Resolution |
|---|---|
| Colors of the selection controls | `schema.colors.resolve(<Kind>Defaults.colors())` |
| TextField and anchor `shape` | `shape?.toComposeShape() ?: <TextFieldDefaults or OutlinedTextFieldDefaults>.shape` |
| TextField `colors` | `colors.resolve(TextFieldDefaults.colors())` (outlined: `OutlinedTextFieldDefaults.colors()`) |
| Dropdown anchor `colors` | `colors.resolve(ExposedDropdownMenuDefaults.textFieldColors())` (outlined: `outlinedTextFieldColors()`), the base the tile already uses |
| TextField `textStyle` | the typography token (or `LocalTextStyle.current`) merged with the overrides, using the conversions `SimpleText` already has |
| Menu | `menuShape?.toComposeShape() ?: MenuDefaults.shape`, `menuContainerColor?.toComposeColor() ?: MenuDefaults.containerColor`, `menuTonalElevation?.toDp() ?: MenuDefaults.TonalElevation`, `menuShadowElevation?.toDp() ?: MenuDefaults.ShadowElevation`, `menuBorder?.toBorderStroke()`, `menuMatchAnchorWidth ?: true` |
| Items | `itemColors.resolve(MenuDefaults.itemColors())`, `itemContentPadding?.toPaddingValues() ?: MenuDefaults.DropdownMenuItemContentPadding` |
| Dialog `properties` | `DialogProperties(dismissOnBackPress = dialogDismissOnBackPress ?: true, dismissOnClickOutside = dialogDismissOnClickOutside ?: true, usePlatformDefaultWidth = false)`, keeping the default width behavior both dialogs already have |
| Pickers | `pickerColors.resolve(DatePickerDefaults.colors())` / `resolve(TimePickerDefaults.colors())`; `pickerTitle`/`pickerHeadline`/`dialogTitle` as `Text` when set, otherwise the Compose default (`{}` for the time dialog, as today) |
| State | `rememberDatePickerState(initialSelectedDateMillis, yearRange = yearRange?.toIntRange() ?: DatePickerDefaults.YearRange, initialDisplayMode = displayMode.toCompose() ?: DisplayMode.Picker)`; `rememberTimePickerState(initialHour, initialMinute, is24Hour = is24Hour ?: true)` |
| Layout type | `pickerLayoutType.toCompose() ?: TimePickerLayoutType.Vertical` |

Two absent values keep what the tile already did and not the Compose default: `is24Hour` and `pickerLayoutType` on the time picker (24-hour and vertical today, against the locale's format and an adaptive layout in Compose), because a change that is additive must not alter an existing screen. The KDoc says so. A picker title or headline cannot be hidden, since Compose offers no way to say "none" through a text field.

### D3. Single line, keyboard actions and the omitted parts
`singleLine` gets no field: `maxLines = 1` is its equivalent, with the difference that Compose's flag also makes the field scroll horizontally instead of wrapping (decided by the developer). `keyboardActions` is already the six keyboard triggers. Both rows are set to `mapped` in the matrix with a note. The matrix is extended with a table for `ExposedDropdownMenu` under `DropdownList` and a table for the state creation parameters under `DatePicker` and `TimePicker`; `selectableDates` and `focusRequester` are added to the non-serializable catalog (a predicate and a runtime object).

### D4. Rendering test strategy
Resolver behavior is already covered. The renderer tests in `mosaic-client/src/jvmTest` use the existing harness: container, indicator and thumb colors by pixel sampling for the selection controls and the text field (the colors of the field are checked on a focused and an unfocused field), the shape at the corner pixel, the read-only field refusing input, the text style through the semantics text layout where it can be read, the switch thumb icon being drawn, the menu opened with a custom shape and container color, an option icon being drawn, the dialogs opened (`expanded = true`) with custom colors and a custom title, the dismiss flags with a click outside, the year range limiting the selectable years, and the time picker switching to 12-hour and to the horizontal layout. Dialog content is found through the semantics tree of the dialog window; where a part cannot be sampled reliably the test asserts the resolved Compose values through the resolver instead and says so.

### D5. Additive release
No field changes meaning and no type changes. The version stays at `2.0.0`: every change of the parity roadmap ships as part of 2.0.0.

## Risks / Trade-offs

- **[Dialogs live in a separate window]** Sampling pixels of a `Dialog` may not work in the desktop test harness. → Use the semantics tree and the compose test's dialog support first; fall back to asserting resolved values, and record which assertions use the fallback.
- **[Seven tiles in one change]** It is the largest change so far. → The work is grouped (selection controls, text field, dropdown, date picker, time picker), each group lands with its tests and docs, and the change can stop between groups without leaving a broken tile.
- **[Two defaults differ from Compose]** `is24Hour` and `pickerLayoutType` keep the old behavior. → Documented in the KDoc, the catalog and the matrix notes.
- **[Naming rule for composed tiles]** The prefixes are a convention across three tiles. → Decided by the developer and written down here, so later tiles follow it.

## Migration Plan

Additive, ships as part of `2.0.0`. No migration. Rollback is reverting the release; servers that do not use the new fields are unaffected either way.
