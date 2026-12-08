# Tasks

## 1. Checkpoint (Rule 6)

- [x] 1.1 Present to the developer the two new triggers (`OnValueChanged`, `OnValueChangeFinished`) with the shape of their incoming data, the local tap rule of `TriStateCheckbox` (off or indeterminate to on, on to off) and the DSL helper names (`sliderColors`, `floatRange`, `toggleableOn`, `toggleableOff`, `toggleableIndeterminate`), and wait for approval before writing any code; record the approval in this file. Approved as proposed: `OnValueChanged` and `OnValueChangeFinished` with a number (`Slider`) or a `[start, end]` list (`RangeSlider`) as data; the `TriStateCheckbox` tap rule (off or indeterminate to on, on to off, firing `OnCheck` or `OnUncheck` and then `OnCheckChanged`); and the helpers `sliderColors`, `floatRange`, `toggleableOn`, `toggleableOff` and `toggleableIndeterminate`.

## 2. Core schemas and triggers

- [x] 2.1 In `mosaic-core` add `FloatRangeSchema`, `SliderColorsSchema` and `ToggleableStateSchema` with KDoc; verify with core tests that each round-trips and that an empty `SliderColorsSchema` round-trips.
- [x] 2.2 Add `OnValueChangedEventTrigger` and `OnValueChangeFinishedEventTrigger`, the factories `onValueChanged()` and `onValueChangeFinished()` in `EventTriggers`, and their entries in `defaultEventTriggerSerializers`; verify with core tests that both serialize by their wire names and are found by the serializer.
- [x] 2.3 Add `SliderTileSchema`, `RangeSliderTileSchema` and `TriStateCheckboxTileSchema` (`@Serializable`, `@SerialName`, `@Triggers`, KDoc) with the fields of D1 and register them in `MosaicSerializer`; verify with core tests the round-trip with and without the optional fields, that an untouched tile encodes none and `TriggerRegistryTest` passes.

## 3. Server DSL

- [x] 3.1 Add the three builders and DSL functions in `mosaic-server` with KDoc, and the helpers `sliderColors`, `floatRange`, `toggleableOn`, `toggleableOff` and `toggleableIndeterminate`; verify with `mosaic-server` tests that each parameter reaches the schema and an untouched tile has no optional field.

## 4. Client

- [x] 4.1 In `mosaic-client` add the `SliderColorsSchema` resolver and the Definition, Renderer, Holder (with the tile event that stores the value and the value production of D2) and HolderBuilder of `Slider` and `RangeSlider`, fire the two triggers with the data of D3, apply the range fallback of D5 and register both in `MosaicModules`; verify the client compiles and the existing client tests pass.
- [x] 4.2 Add the Definition, Renderer, Holder (with the tile event and the value production) and HolderBuilder of `TriStateCheckbox`, apply the tap rule of D4 and register it in `MosaicModules`; verify the client compiles and the existing client tests pass.

## 5. Tests

- [x] 5.1 Add `jvmTest` tests for the sliders: the thumb at the value by pixel, a stepped slider with its ticks, `colors` by pixel including a disabled color, a value outside the range coerced, a bad range falling back, a drag firing `OnValueChanged` and then `OnValueChangeFinished` with the data of D3, the holder keeping the value after a drag and replacing it on a server update, `enabled = false` firing nothing, the `RangeSlider` two thumbs and the value production of both; verify they pass.
- [x] 5.2 Add `jvmTest` tests for `TriStateCheckbox`: the three states by pixel, the tap rule from each state, `OnCheck`, `OnUncheck` and `OnCheckChanged` with their data, `enabled = false` firing nothing, `colors`, a server update replacing the state and the value production; verify they pass.

## 6. Documentation and showroom

- [x] 6.1 Sync the docs for `Slider` and `RangeSlider`: catalog entries, the trigger entries in the events catalog and the skills where triggers are listed, the skill entries, the matrix entries (with `VerticalSlider` and the `thumb` and `track` slots recorded), and the two showroom detail pages with their catalog cards and a demo per parameter; verify every field appears in each.
- [x] 6.2 Sync the docs for `TriStateCheckbox`: catalog entry, skill entry, matrix entry, and the showroom detail page with its catalog card and a demo per parameter, including a parent checkbox over children driven by `OnCheckChanged`; verify every field appears in each.

## 7. Integration

- [x] 7.1 Raise the tile count from `54` to `57` and the trigger counts wherever they are stated (`AGENTS.md`, the catalogs, `parity-matrix.md`, `README.md`, the skills, `architecture.md`), then grep the old numbers and verify none is left.
- [x] 7.2 Run the full build in one limited JVM and release every process started, then compare the screens served by the old and the new `sample-server`; verify only the tile catalog page and the three new detail pages differ.
- [x] 7.3 Confirm the Rule 8 and Rule 10 sync for the three tiles and two triggers with a script (KDoc, catalog, skill, showroom, matrix, `MosaicSerializer`, `MosaicModules`), confirm `gradle/libs.versions.toml` still reads `2.0.0`, and update `ROADMAD.md` (mark Slider, RangeSlider and TriStateCheckbox done, note `SecureTextField` pending the developer's decision); verify the script reports no missing entry.
