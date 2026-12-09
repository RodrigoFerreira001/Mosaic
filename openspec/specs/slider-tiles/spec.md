# slider-tiles Specification

## Purpose
Defines the `Slider` and `RangeSlider` tiles, the Material 3 controls that let the user pick a number or a range from an interval, together with the schemas they use and the two triggers they fire, so a backend can collect numeric input and react to it without a client release.

## Requirements

### Requirement: Slider picks a value from a range
`Slider` SHALL draw a Material 3 slider at `value`, over `valueRange`, with `steps` equally spaced discrete stops between the ends, enabled unless `enabled` is `false`. A parameter left out SHALL keep the Compose default: `value` and `valueRange` default to `0f..1f` and `steps` to `0` (continuous). A `value` outside `valueRange` SHALL be coerced into it.

#### Scenario: A default slider
- **WHEN** a `Slider` sets only a `value` of `0.25`
- **THEN** it draws a continuous slider over `0` to `1` with the thumb a quarter of the way along

#### Scenario: A stepped slider
- **WHEN** a `Slider` sets `valueRange` to `0` to `10` and `steps` to `4`
- **THEN** the slider draws tick marks at five positions, including the two ends, and the thumb rests on them

### Requirement: Slider moves without a round trip
Dragging the thumb SHALL update the slider's own `value` in the client, so it follows the finger without a server response. A later server update of the tile SHALL replace that value.

#### Scenario: Dragging the thumb
- **WHEN** the user drags the thumb to the middle of the track
- **THEN** the slider shows the new value and keeps it until the server updates the tile

### Requirement: Slider fires value triggers
`Slider` SHALL fire `OnValueChanged` on every change of its value, carrying the new value as a number, and `OnValueChangeFinished` when the user lets go of the thumb, carrying the final value. It SHALL fire neither when `enabled` is `false`.

#### Scenario: A drag
- **WHEN** the user drags the thumb and lets go
- **THEN** `OnValueChanged` fires for each new value and `OnValueChangeFinished` fires once, after the last one, with the final value

#### Scenario: Disabled
- **WHEN** a `Slider` sets `enabled` to `false`
- **THEN** it does not react to touch and fires no trigger

### Requirement: Slider exposes its value
`Slider` SHALL expose its current value under the key a data read asks for, so `GetData` and `EvaluateData` can read it by the tile's id.

#### Scenario: Reading the value
- **WHEN** a `GetData` reads a slider by its id after the user moved it
- **THEN** the number read is the slider's current value

### Requirement: RangeSlider picks a start and an end
`RangeSlider` SHALL draw a Material 3 range slider with two thumbs at `value`'s start and end, over `valueRange`, with `steps`, `enabled` and `colors` as on `Slider`. A start or end outside `valueRange` SHALL be coerced into it.

#### Scenario: A range
- **WHEN** a `RangeSlider` sets `value` to `0.2` to `0.8`
- **THEN** it draws two thumbs, the active track between them and the inactive track outside them

### Requirement: RangeSlider moves, fires and exposes like Slider
Dragging either thumb SHALL update the range kept in the client. `RangeSlider` SHALL fire `OnValueChanged` on every change and `OnValueChangeFinished` when the user lets go, both carrying the range as a list of two numbers, start first, and SHALL expose the same list as its value.

#### Scenario: Moving the end thumb
- **WHEN** the user drags the end thumb
- **THEN** `OnValueChanged` fires with the start unchanged and the new end, and a data read of the tile returns the list of the two numbers

### Requirement: SliderColors recolors the slider
`colors` SHALL set any of the ten slider colors (thumb, active track, active tick, inactive track, inactive tick and their four disabled counterparts); each one left out SHALL keep the Material 3 default, so setting one color changes only that color. `colors` SHALL apply to `Slider` and `RangeSlider`.

#### Scenario: One color
- **WHEN** a `Slider` sets only `activeTrackColor`
- **THEN** the active part of the track takes that color and every other part keeps its default

### Requirement: Value triggers are registered
`OnValueChanged` and `OnValueChangeFinished` SHALL be triggers that a backend can match on any event of a slider, and SHALL be listed in the triggers each slider tile declares.

#### Scenario: Matching a trigger
- **WHEN** an event is declared with the `OnValueChanged` trigger on a `Slider`
- **THEN** it runs every time the slider's value changes
