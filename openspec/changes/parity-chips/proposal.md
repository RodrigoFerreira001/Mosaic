# Proposal

## Why

`AssistChip`, `FilterChip`, `InputChip` and `SuggestionChip` render Material 3 chips but pass them only the label, the icons, `enabled` and, for the selectable ones, `selected`. The parity matrix (`.claude/context/parity-matrix.md`) lists their shape, colors, elevation, border, horizontal arrangement and content padding as `missing`, and the `InputChip` also lacks its `avatar` slot, so a backend cannot style a chip the way a Compose developer does. The schemas that carry most of these values already exist (`parity-foundations`, `parity-buttons`); this change wires them into the four chips.

## What Changes

- **`AssistChip`**, **`SuggestionChip`** (flat and elevated): add `shape` (`ShapeSchema`), `colors` (`ChipColorsSchema`), `elevation` (`ChipElevationSchema`), `border` (`BorderStrokeSchema`), `horizontalArrangement` (`ArrangementSchema.Horizontal`) and `contentPadding` (`PaddingSchema`).
- **`FilterChip`** (flat and elevated): the same six fields, with `colors` as `FilterChipColorsSchema` and `elevation` as `SelectableChipElevationSchema`.
- **`InputChip`**: the same six fields, with `colors` as `InputChipColorsSchema` and `elevation` as `SelectableChipElevationSchema`, plus `avatar`, a child tile rendered at the start of the chip in place of the leading icon. This gives the `InputChip` a child tile, so its holder, holder builder, renderer and DSL builder gain the same single-slot handling `NavigationRail.header` already has.
- Every new field is optional. An absent value keeps the Compose default of the selected chip and variant, including the defaults Compose derives from other parameters (the default border of an unselected filter chip depends on `enabled` and `selected`; the default content padding of an input chip depends on whether it has an avatar and icons).
- The tile catalog, skills, showroom pages and the parity matrix rows are updated for the four tiles, with a demo variation for each new parameter.
- Additive only: the framework version goes to `2.1.0`.

## Capabilities

### New Capabilities

- `chip-tiles`: what the four chip tiles accept to customize shape, colors, elevation, border, arrangement, content padding and the input chip's avatar, how an absent value resolves to the Compose default of each chip and variant, and how the avatar slot behaves.

### Modified Capabilities

None. `component-appearance-schemas`, `shape-schema` and `color-schema` already describe the types the chips now accept.

## Impact

- **Modules**: `mosaic-core` (four tile schemas and their KDoc), `mosaic-server` (four builders and DSL functions), `mosaic-client` (four renderers, plus the `InputChip` holder and holder builder for the avatar), `sample-server` (four tile detail pages), `sample-client` (unchanged).
- **Rule 8 sync targets** (KDoc, `tiles-catalog.md`, `skill/mosaic-server`, showroom, parity matrix rows): all four tiles are impacted.
- **Compatibility**: additive. Chips that set none of the new fields serialize and render exactly as before.
- **Dependencies**: none added.

## Out of Scope

- Expressive overloads (`ChipShapes`, press-morphing shapes), the selected-state leading check icon some designs show on filter chips (Compose has no parameter for it), and a trailing-icon dismiss trigger on the input chip.
- The deprecated `ChipBorder` overloads of the chip composables, kept in Compose only for binary compatibility.
- `interactionSource`, which is a runtime object and stays not serializable.
- Changing `variant`, `selected`, `enabled` or the label, and the triggers the chips fire.
