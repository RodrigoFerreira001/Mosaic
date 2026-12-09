# Proposal

## Why

Front B of the roadmap adds the Material 3 components that have no tile. The structural group is done; the controls that hold a value come next. Today a backend that wants the user to pick a number, a range, or a parent checkbox over a set of children has no tile for it: a `Slider` cannot be assembled from other tiles, and a `Checkbox` cannot express the third (indeterminate) state. These controls also need a value-change trigger that no tile fires yet, because `OnCheckChanged` and `OnTextChanged` carry a boolean and a string.

## What Changes

- **`Slider`** tile: `value`, `valueRange`, `steps`, `enabled`, `colors`, firing a new `OnValueChanged` trigger on every change and a new `OnValueChangeFinished` trigger when the user lets go.
- **`RangeSlider`** tile: the same with a start and end `value`, firing the same two triggers with the range as data.
- **`TriStateCheckbox`** tile: `state` (on, off or indeterminate), `enabled`, `colors` (the existing `CheckboxColorsSchema`), firing `OnCheck`, `OnUncheck` and `OnCheckChanged`.
- **New schemas**: `FloatRangeSchema` (a start and an end, used for `valueRange` and for the `RangeSlider` value), `SliderColorsSchema` (the ten colors of `SliderColors`) and `ToggleableStateSchema` (on, off, indeterminate).
- **New triggers**: `OnValueChanged` and `OnValueChangeFinished`, registered in `MosaicSerializer`, with factory functions in `EventTriggers`.
- **DSL helpers** for the new schemas (`sliderColors(...)`, `floatRange(...)` and the three state values), so the DSL stays complete.
- Each new tile is registered in `MosaicSerializer`, `MosaicModules` and `@Triggers`, with a Definition, Renderer, Holder and HolderBuilder, a catalog entry, a skill entry, a parity matrix entry and a showroom detail page with a card in the tile catalog.
- Each slider keeps its value in its holder, so it moves without a round trip, and exposes it through value production under the key a `GetData` or `EvaluateData` asks for.
- The tile count (`54` to `57`) and the trigger counts are updated where they are stated.

## Capabilities

### New Capabilities

- `slider-tiles`: the `Slider` and `RangeSlider` tiles, `FloatRangeSchema`, `SliderColorsSchema` and the two value triggers.
- `tri-state-checkbox-tile`: the `TriStateCheckbox` tile and `ToggleableStateSchema`.

### Modified Capabilities

None.

## Impact

- **Modules**: `mosaic-core` (three tile schemas, three supporting schemas, two trigger objects, `EventTriggers`, `MosaicSerializer`), `mosaic-server` (three builders and DSL functions, helpers), `mosaic-client` (three Definition, Renderer, Holder and HolderBuilder sets, tile events, `MosaicModules`), `sample-server` (three detail pages and three catalog cards). `sample-client` is not touched.
- **Rule 8/10 sync targets**: KDoc, `tiles-catalog.md`, `events-catalog.md` where it lists triggers, `skill/mosaic-server`, `skill/mosaic` and `skill/mosaic-client` where they list tiles or triggers, the showroom, `parity-matrix.md` (three new entries), the tile and trigger counts in `AGENTS.md`, `README.md`, `architecture.md`, and `ROADMAD.md`.
- **Compatibility**: additive. A client older than this change cannot decode a screen that uses the new tiles or triggers.
- **Dependencies**: none added.

## Out of Scope

- **`SecureTextField`**: it is a password text field, the same purpose as `TextField` with `visualTransformation = Password`. Left out until the developer decides whether it becomes a tile or stays covered by `TextField`.
- **`VerticalSlider`** (experimental, with `reverseDirection`) and the `Slider` overloads that take `thumb` and `track` composables: the slots are composables and are recorded as not serializable in the parity matrix, with `VerticalSlider` left `missing` for a later change.
- `interactionSource`, `Modifier` and other non-serializable parameters, already catalogued.
- Buttons, pickers and indicators of the other front-B groups.
