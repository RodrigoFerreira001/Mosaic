# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations` through `parity-structure` changes for the schemas, resolvers and conventions this change reuses.

- **Material 3 APIs read from the `1.12.0-alpha03` sources.** `Slider(value: Float, onValueChange, modifier, enabled = true, valueRange = 0f..1f, steps = 0, onValueChangeFinished = null, colors = SliderDefaults.colors(), interactionSource)` and `RangeSlider(value: ClosedFloatingPointRange<Float>, onValueChange, modifier, enabled, valueRange, steps, onValueChangeFinished, colors)`. A second `Slider` overload takes `thumb` and `track` composables and a third a `SliderState`. `SliderColors` has ten colors (`thumbColor`, `activeTrackColor`, `activeTickColor`, `inactiveTrackColor`, `inactiveTickColor`, and `disabledThumbColor`, `disabledActiveTrackColor`, `disabledActiveTickColor`, `disabledInactiveTrackColor`, `disabledInactiveTickColor`), built by `SliderDefaults.colors(...)` where an `Unspecified` color keeps the default, and copied with `SliderColors.copy`. `VerticalSlider` is `@ExperimentalMaterial3ExpressiveApi`. `TriStateCheckbox(state: ToggleableState, onClick: (() -> Unit)?, modifier, enabled = true, colors = CheckboxDefaults.colors(), interactionSource)`; a `null` `onClick` makes it non-interactive, and the new state is the caller's decision.
- **Existing patterns.** A value tile keeps its value in the holder and updates it through a tile event (`SwitchTileEvents.OnCheckChanged`), re-applies a server update by replacing the schema, and exposes the value through `produceValueWithKey` (`Switch` a boolean, `TextField` a string). `Checkbox` colors are `CheckboxColorsSchema`. Triggers are objects with a factory in `EventTriggers` and an entry in `defaultEventTriggerSerializers`; `OnTextChanged` carries the new text as incoming data.
- **No value trigger exists.** `OnCheckChanged` carries a boolean and `OnTextChanged` a string, so a slider needs two new triggers.

## Goals / Non-Goals

**Goals**
- Three new tiles with the full serializable Compose API, each with its documentation and showroom page.
- Reuse the existing holder, tile-event and value-production conventions, so no mechanism changes.

**Non-Goals**
- `SecureTextField` (same purpose as `TextField` with a password transformation; the developer decides), `VerticalSlider`, the `thumb` and `track` slots, `interactionSource`, and the other front-B groups.

## Decisions

### D1. Tiles and fields (all optional fields `= null`)
| Tile | Fields |
|---|---|
| `Slider` | `value: Float` (required), `valueRange: FloatRangeSchema?`, `steps: Int?`, `enabled: Boolean?`, `colors: SliderColorsSchema?` |
| `RangeSlider` | `value: FloatRangeSchema` (required), `valueRange`, `steps`, `enabled`, `colors` as on `Slider` |
| `TriStateCheckbox` | `state: ToggleableStateSchema` (required), `enabled: Boolean?`, `colors: CheckboxColorsSchema?` |
| `FloatRangeSchema` | `start: Float`, `end: Float` |
| `SliderColorsSchema` | the ten colors, each `ColorSchema?` |
| `ToggleableStateSchema` | enum with wire names `on`, `off`, `indeterminate`, like `StrokeCapSchema` |

`valueRange` and the `RangeSlider` value share `FloatRangeSchema` because Compose uses `ClosedFloatingPointRange<Float>` for both. `value` is required, like `checked` on `Switch` and `Checkbox`. `steps` is the Compose `steps`: the number of stops between the ends, so `steps = 4` gives five positions with the ends.

### D2. Local state and value production
Each holder keeps the current value and applies it through a tile event fired by `onValueChange`, so the thumb follows the finger without a round trip; a server update replaces the schema and with it the value. `produceValueWithKey` returns the value as a number for `Slider`, as a list of two numbers `[start, end]` for `RangeSlider` and as the state wire name (`"on"`, `"off"`, `"indeterminate"`) for `TriStateCheckbox`.

### D3. New triggers
- `OnValueChangedEventTrigger` (`@SerialName("OnValueChanged")`): fires on every change of the value, carrying the new value as incoming data (a `Float` for `Slider`, a list of two floats for `RangeSlider`).
- `OnValueChangeFinishedEventTrigger` (`@SerialName("OnValueChangeFinished")`): fires once when the user lets go, carrying the final value in the same shape.
- Names follow `OnTextChanged` and `OnCheckChanged`. Both get factories `onValueChanged()` and `onValueChangeFinished()` in `EventTriggers`, an entry in `defaultEventTriggerSerializers` (alphabetical), and are listed in the `@Triggers` of both slider tiles.
- `enabled = false` makes the slider ignore input, so neither fires.

### D4. TriStateCheckbox behavior
Compose leaves the next state to the caller. To avoid a server round trip like `Checkbox`, a tap advances the state in the client: off or indeterminate becomes on, on becomes off (the usual parent-checkbox rule: tapping an indeterminate parent selects the group). The tile fires `OnCheck` when the new state is on, `OnUncheck` when it is off and then `OnCheckChanged` with the state name as data. A backend that wants another rule sets the state itself with `UpdateTiles` from `OnCheckChanged`. The tile is always interactive unless `enabled = false`, like `Checkbox`; it never passes a `null` `onClick`.

### D5. Rendering
- `Slider` and `RangeSlider` convert `valueRange` to a `ClosedFloatingPointRange`, coerce the value into it, pass `steps` coerced to at least `0`, resolve `colors` over `SliderDefaults.colors()` with `SliderColors.copy` (as the other colors resolvers do), and call `onValueChange` to dispatch the tile event and fire `OnValueChanged`, and `onValueChangeFinished` to fire `OnValueChangeFinished` with the current value.
- A `valueRange` whose start is not below its end falls back to `0f..1f`, so a bad payload cannot crash the client.
- `TriStateCheckbox` maps `ToggleableStateSchema` to `ToggleableState` and resolves `colors` over `CheckboxDefaults.colors()` with the existing `CheckboxColorsSchema` resolver.

### D6. Packages and registration
New tile schemas go in the existing `inputs` package of `mosaic-core`, `mosaic-server` and `mosaic-client` (`slider`, `range_slider`, `tri_state_checkbox` folders in the client), the three supporting schemas in `tile/style` (`FloatRangeSchema`, `SliderColorsSchema`) and `ToggleableStateSchema` next to them. Each tile is registered in `MosaicSerializer`, `MosaicModules` and `@Triggers`; the triggers in `defaultEventTriggerSerializers`.

### D7. DSL helpers
`sliderColors(...)` and `floatRange(start, end)` as builder helpers, and `toggleableOn()`, `toggleableOff()` and `toggleableIndeterminate()` for the state, like the existing helper functions in `AppearanceHelper.kt`.

### D8. Rule 6 checkpoint
Two choices are non-obvious: the new triggers with their incoming-data shapes (D3) and the local tap rule of `TriStateCheckbox` (D4), plus the helper names (D7). Before writing code, the apply workflow presents them and waits for approval.

## Risks / Trade-offs

- **New triggers.** An older client cannot match them, so a screen that uses sliders needs a client updated to this release (already so for the new tiles).
- **Tap rule.** A parent checkbox that should go from indeterminate to off needs the backend to override it; documented in the KDoc and the showroom.
- **Event volume.** `OnValueChanged` fires on every drag step; the backend should use `OnValueChangeFinished` for anything costly; documented.
- **Bad range.** A `valueRange` with start not below end falls back to `0f..1f` instead of failing; documented.
- **SecureTextField.** Not built; recorded in the proposal and left to the developer.
