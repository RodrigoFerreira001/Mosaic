# Parity matrix

Material 3 version: `material3-1.12.0-alpha03` (`org.jetbrains.compose.material3:material3`), Compose Multiplatform `1.13.0` (material3 was kept at `1.12.0-alpha03` when Compose moved from `1.12.2`). Signatures for the Material 3 composables were read from the `material3-1.12.0-alpha03` sources jar. Composables marked **unverified** belong to foundation, foundation-layout, ui or Coil, whose sources were not read; their parameter lists come from the public API as known and must be re-checked before the owning `parity-*` change.

Status per parameter: `mapped` (reachable from the schema, field named), `missing` (serializable, not carried yet, planned change named), `not-serializable` (category from the catalog below).

Parameters shared by every composable are listed once here and not repeated: `modifier` is `mapped` through `style` for every tile, with `alpha`, `rotate`, `scale`, `translate`, `shadow`, `blur`, `aspectRatio`, `zIndex` and the hand cursor of a clickable tile carried by `StyleSchema` (`styledWith` is the one place that applies them); lambdas that report an interaction (`onClick`, `onValueChange`, ...) are `mapped` through `events` and the tile's triggers when the tile fires a trigger for them, otherwise `missing`.

## Summary

| Tile | Group | Mapped | Missing | Not serializable | Change |
|---|---|---|---|---|---|
| Button | buttons | 9 | 0 | 1 | parity-buttons |
| IconButton | buttons | 7 | 0 | 1 | parity-buttons |
| FloatingActionButton | buttons | 7 | 0 | 1 | parity-buttons |
| AssistChip | chips | 12 | 0 | 1 | parity-chips |
| FilterChip | chips | 13 | 0 | 1 | parity-chips |
| InputChip | chips | 14 | 0 | 1 | parity-chips |
| SuggestionChip | chips | 11 | 0 | 1 | parity-chips |
| Checkbox | inputs | 5 | 0 | 1 | parity-inputs |
| Switch | inputs | 6 | 0 | 1 | parity-inputs |
| RadioButton | inputs | 5 | 0 | 1 | parity-inputs |
| TextField | inputs | 22 | 0 | 1 | parity-inputs |
| DropdownList | inputs | 25 | 0 | 2 | parity-inputs |
| DatePicker | inputs | 22 | 1 | 3 | parity-inputs |
| TimePicker | inputs | 19 | 1 | 1 | parity-inputs |
| SimpleText | media-text | 17 | 0 | 1 | parity-media-text |
| RichText | media-text | 40 | 10 | 1 | parity-media-text |
| Icon | media-text | 4 | 0 | 0 | parity-media-text |
| Image | media-text | 7 | 0 | 0 | parity-media-text |
| AsyncImage | media-text | 13 | 0 | 2 | parity-media-text |
| Box | containers | 3 | 1 | 0 | parity-containers |
| Column | containers | 4 | 0 | 0 | parity-containers |
| Row | containers | 4 | 0 | 0 | parity-containers |
| FlowRow | containers | 8 | 2 | 0 | parity-containers |
| Grid | containers | 3 | 0 | 0 | parity-containers |
| FlexBox | containers | 3 | 0 | 0 | parity-containers |
| LazyColumn | containers | 7 | 0 | 3 | parity-containers |
| LazyRow | containers | 7 | 0 | 3 | parity-containers |
| LazyTiles | containers | 2 | 2 | 0 | parity-containers |
| Card | containers | 8 | 0 | 1 | parity-containers |
| Carousel | containers | 9 | 0 | 2 | parity-containers |
| Pager | containers | 9 | 0 | 6 | parity-containers |
| PullToRefresh | containers | 8 | 0 | 1 | parity-containers |
| SelectionContainer | containers | 2 | 0 | 0 | parity-containers |
| Shimmer | containers | 2 | 2 | 0 | parity-containers |
| AdaptiveVisibility | containers | 2 | 2 | 0 | parity-containers |
| TopAppBar | navigation-bars | 20 | 0 | 0 | parity-navigation-bars |
| BottomAppBar | navigation-bars | 8 | 0 | 0 | parity-navigation-bars |
| NavigationBar | navigation-bars | 14 | 0 | 1 | parity-navigation-bars |
| NavigationRail | navigation-bars | 17 | 10 | 1 | parity-navigation-bars |
| Tabs | navigation-bars | 24 | 0 | 2 | parity-navigation-bars |
| Badge | feedback | 4 | 0 | 0 | parity-feedback |
| Menu | feedback | 19 | 0 | 2 | parity-feedback |
| Popup | feedback | 5 | 0 | 0 | parity-feedback |
| Tooltip | feedback | 17 | 0 | 1 | parity-feedback |
| SearchBar | feedback | 8 | 0 | 0 | parity-feedback |
| CircularProgressIndicator | feedback | 6 | 0 | 0 | parity-feedback |
| LinearProgressIndicator | feedback | 5 | 0 | 0 | parity-feedback |
| HorizontalDivider | structure | 3 | 0 | 0 | parity-structure |
| VerticalDivider | structure | 3 | 0 | 0 | parity-structure |
| Surface | structure | 13 | 0 | 1 | parity-structure |
| ListItem | structure | 20 | 0 | 1 | parity-structure |
| SegmentedListItem | structure | 18 | 0 | 1 | parity-structure |
| Slider | inputs | 8 | 0 | 4 | parity-value-controls |
| RangeSlider | inputs | 8 | 0 | 4 | parity-value-controls |
| TriStateCheckbox | inputs | 5 | 0 | 1 | parity-value-controls |
| ExtendedFloatingActionButton | buttons | 28 | 0 | 4 | parity-front-b-rest |
| IconToggleButton | buttons | 29 | 0 | 4 | parity-front-b-rest |
| ToggleButton | buttons | 40 | 0 | 4 | parity-front-b-rest |
| ButtonGroup | buttons | 5 | 0 | 1 | parity-front-b-rest |
| SingleChoiceSegmentedButtonRow | buttons | 13 | 0 | 1 | parity-front-b-rest |
| MultiChoiceSegmentedButtonRow | buttons | 13 | 0 | 1 | parity-front-b-rest |
| SplitButton | buttons | 15 | 7 | 2 | parity-front-b-rest |
| FloatingActionButtonMenu | buttons | 18 | 1 | 0 | parity-front-b-rest |
| DateRangePicker | inputs | 10 | 3 | 1 | parity-front-b-rest |
| TimeInput | inputs | 6 | 0 | 0 | parity-front-b-rest |
| LoadingIndicator | feedback | 3 | 0 | 1 | parity-front-b-rest |
| ContainedLoadingIndicator | feedback | 5 | 0 | 1 | parity-front-b-rest |
| CircularWavyProgressIndicator | feedback | 10 | 0 | 0 | parity-front-b-rest |
| LinearWavyProgressIndicator | feedback | 11 | 0 | 0 | parity-front-b-rest |
| VerticalPager | containers | 9 | 2 | 4 | parity-front-b-rest |
| LazyVerticalGrid | containers | 8 | 0 | 3 | parity-front-b-rest |
| LazyHorizontalGrid | containers | 8 | 0 | 3 | parity-front-b-rest |
| LazyVerticalStaggeredGrid | containers | 8 | 0 | 3 | parity-front-b-rest |
| LazyHorizontalStaggeredGrid | containers | 8 | 0 | 3 | parity-front-b-rest |
| HorizontalCenteredHeroCarousel | containers | 8 | 0 | 2 | parity-front-b-rest |
| DockedSearchBar | feedback | 19 | 6 | 4 | parity-front-b-rest |
| ExpandedFullScreenSearchBar | feedback | 26 | 7 | 4 | parity-front-b-rest |
| NavigationDrawerItem | navigation-bars | 8 | 0 | 1 | parity-front-b-rest |
| ModalNavigationDrawer | navigation-bars | 12 | 1 | 0 | parity-front-b-rest |
| DismissibleNavigationDrawer | navigation-bars | 11 | 1 | 0 | parity-front-b-rest |
| PermanentNavigationDrawer | navigation-bars | 9 | 1 | 0 | parity-front-b-rest |
| ShortNavigationBar | navigation-bars | 14 | 0 | 1 | parity-front-b-rest |
| WideNavigationRail | navigation-bars | 18 | 1 | 1 | parity-front-b-rest |
| FlexibleBottomAppBar | navigation-bars | 8 | 1 | 0 | parity-front-b-rest |
| AnimatedTransform | animation | 11 | 8 | 1 | animation-tiles |
| AnimatedVisibility | animation | 5 | 0 | 1 | animation-tiles, animate-size |
| AnimatedContent | animation | 5 | 2 | 1 | animation-tiles, animate-size |
| NestedNavigationGraph | feedback | 0 | 0 | 0 | Mosaic-only |
| SystemBroadcastListener | feedback | 0 | 0 | 0 | Mosaic-only |
| Screen overlays (not a tile) | feedback | 10 | 14 | 3 | parity-feedback |
| **Total (89 tiles)** | | 965 | 72 | 108 | |

Counts for `Box`, `Column`, `Row`, `FlowRow`, `Grid`, `FlexBox`, `LazyColumn`, `LazyRow`, `HorizontalPager`, `Image`, `AsyncImage`, `SelectionContainer` and `Popup` come from parameter lists that were not read from sources (foundation, foundation-layout, ui and Coil jars were not opened), so they can only be trusted after those sources are checked. Counts for Material 3 composables come from the `material3-1.12.0-alpha03` sources. `Grid` and `FlexBox` need no opt-in since Compose Multiplatform `1.13.0`; their real signature may still differ from the listed `config` lambda, because the foundation sources were not read.

## Button

Schema `ButtonTileSchema`, serial name `Button`, package `buttons`. Fields: `text`, `icon`, `buttonType`, `shape`, `loading`, `enabled`, `iconPosition`, `colors`, `elevation`, `border`, `contentPadding`.

Content composables used: Text (see SimpleText), CircularProgressIndicator (loading).

### `Button`, `ElevatedButton`, `FilledTonalButton`, `OutlinedButton`, `TextButton`  ·  source: Button.kt:138 (and siblings)

Expressive overload (experimental): `Button` also exists with `shapes`; tracked in the Expressive section.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled, loading |
| `shape` | `Shape` | mapped | shape (`ShapeSchema`; replaces the former enum)
| `colors` | `ButtonColors` | mapped | colors
| `elevation` | `ButtonElevation?` | mapped | elevation
| `border` | `BorderStroke?` | mapped | border (`BorderStrokeSchema`)
| `contentPadding` | `PaddingValues` | mapped | contentPadding
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon, iconPosition, loading |

## IconButton

Schema `IconButtonTileSchema`, serial name `IconButton`, package `buttons`. Fields: `icon`, `buttonType`, `loading`, `enabled`, `colors`, `shape`, `border`, `badge` (a `BadgedBox` slot around the icon, see the Badge entry).

### `IconButton`, `FilledIconButton`, `FilledTonalIconButton`, `OutlinedIconButton`  ·  source: IconButton.kt:92 (and siblings)

Expressive overload (experimental): `IconButton` also exists with `shapes`; tracked in the Expressive section.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled, loading |
| `colors` | `IconButtonColors` | mapped | colors
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable () -> Unit` | mapped | icon, loading |
| `shape` | `Shape` | mapped | shape
| `border` | `BorderStroke?` | mapped | border (`BorderStrokeSchema`; outlined variant only)

## FloatingActionButton

Schema `FloatingActionButtonTileSchema`, serial name `FloatingActionButton`, package `buttons`. Fields: `icon`, `size`, `shape`, `containerColor`, `contentColor`, `elevation`.

### `FloatingActionButton`, `SmallFloatingActionButton`, `MediumFloatingActionButton`, `LargeFloatingActionButton`  ·  source: FloatingActionButton.kt:130 (and siblings)

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `shape` | `Shape` | mapped | shape
| `containerColor` | `Color` | mapped | containerColor
| `contentColor` | `Color` | mapped | contentColor
| `elevation` | `FloatingActionButtonElevation` | mapped | elevation
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable () -> Unit` | mapped | icon |

## AssistChip

Schema `AssistChipTileSchema`, serial name `AssistChip`, package `chips`. Fields: `text`, `leadingIcon`, `trailingIcon`, `enabled`, `variant`, `shape`, `colors`, `elevation`, `border`, `horizontalArrangement`, `contentPadding`.

### `AssistChip`, `ElevatedAssistChip`  ·  source: Chip.kt:134 (and siblings)

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `label` | `@Composable () -> Unit` | mapped | text |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `leadingIcon` | `@Composable (() -> Unit)?` | mapped | leadingIcon |
| `trailingIcon` | `@Composable (() -> Unit)?` | mapped | trailingIcon |
| `shape` | `Shape` | mapped | shape
| `colors` | `ChipColors` | mapped | colors
| `elevation` | `ChipElevation?` | mapped | elevation
| `border` | `BorderStroke?` | mapped | border (`BorderStrokeSchema`)
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | horizontalArrangement (`ArrangementSchema.Horizontal`)
| `contentPadding` | `PaddingValues` | mapped | contentPadding
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## FilterChip

Schema `FilterChipTileSchema`, serial name `FilterChip`, package `chips`. Fields: `text`, `selected`, `leadingIcon`, `trailingIcon`, `enabled`, `variant`, `shape`, `colors`, `elevation`, `border`, `horizontalArrangement`, `contentPadding`.

### `FilterChip`, `ElevatedFilterChip`  ·  source: Chip.kt:634 (and siblings)

Expressive overload (experimental): `FilterChip` also exists with `shapes`; tracked in the Expressive section.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selected` | `Boolean` | mapped | selected |
| `onClick` | `() -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `label` | `@Composable () -> Unit` | mapped | text |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `leadingIcon` | `@Composable (() -> Unit)?` | mapped | leadingIcon |
| `trailingIcon` | `@Composable (() -> Unit)?` | mapped | trailingIcon |
| `shape` | `Shape` | mapped | shape
| `colors` | `SelectableChipColors` | mapped | colors
| `elevation` | `SelectableChipElevation?` | mapped | elevation
| `border` | `BorderStroke?` | mapped | border (`BorderStrokeSchema`)
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | horizontalArrangement (`ArrangementSchema.Horizontal`)
| `contentPadding` | `PaddingValues` | mapped | contentPadding
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## InputChip

Schema `InputChipTileSchema`, serial name `InputChip`, package `chips`. Fields: `text`, `selected`, `leadingIcon`, `trailingIcon`, `enabled`, `shape`, `colors`, `elevation`, `border`, `horizontalArrangement`, `contentPadding`, `avatar`.

### `InputChip`  ·  source: Chip.kt:1181

Expressive overload (experimental): `InputChip` also exists with `shapes`; tracked in the Expressive section.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selected` | `Boolean` | mapped | selected |
| `onClick` | `() -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `label` | `@Composable () -> Unit` | mapped | text |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `leadingIcon` | `@Composable (() -> Unit)?` | mapped | leadingIcon |
| `avatar` | `@Composable (() -> Unit)?` | mapped | avatar (a child tile)
| `trailingIcon` | `@Composable (() -> Unit)?` | mapped | trailingIcon |
| `shape` | `Shape` | mapped | shape
| `colors` | `SelectableChipColors` | mapped | colors
| `elevation` | `SelectableChipElevation?` | mapped | elevation
| `border` | `BorderStroke?` | mapped | border (`BorderStrokeSchema`)
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | horizontalArrangement (`ArrangementSchema.Horizontal`)
| `contentPadding` | `PaddingValues` | mapped | contentPadding
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## SuggestionChip

Schema `SuggestionChipTileSchema`, serial name `SuggestionChip`, package `chips`. Fields: `text`, `icon`, `enabled`, `variant`, `shape`, `colors`, `elevation`, `border`, `horizontalArrangement`, `contentPadding`.

### `SuggestionChip`, `ElevatedSuggestionChip`  ·  source: Chip.kt:1524 (and siblings)

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `label` | `@Composable () -> Unit` | mapped | text |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `icon` | `@Composable (() -> Unit)?` | mapped | icon |
| `shape` | `Shape` | mapped | shape
| `colors` | `ChipColors` | mapped | colors
| `elevation` | `ChipElevation?` | mapped | elevation
| `border` | `BorderStroke?` | mapped | border (`BorderStrokeSchema`)
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | horizontalArrangement (`ArrangementSchema.Horizontal`)
| `contentPadding` | `PaddingValues` | mapped | contentPadding
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## Checkbox

Schema `CheckboxTileSchema`, serial name `Checkbox`, package `inputs`. Fields: `checked`, `enabled`, `colors`.

### `Checkbox`  ·  source: Checkbox.kt:91

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `((Boolean) -> Unit)?` | mapped | events (OnCheckedChange) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `colors` | `CheckboxColors` | mapped | colors |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## Switch

Schema `SwitchTileSchema`, serial name `Switch`, package `inputs`. Fields: `checked`, `enabled`, `colors`, `thumbIcon`.

### `Switch`  ·  source: Switch.kt:89

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `((Boolean) -> Unit)?` | mapped | events (OnCheckedChange) |
| `modifier` | `Modifier` | mapped | style |
| `thumbContent` | `(@Composable () -> Unit)?` | mapped | thumbIcon (`IconSchema`) |
| `enabled` | `Boolean` | mapped | enabled |
| `colors` | `SwitchColors` | mapped | colors |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## RadioButton

Schema `RadioButtonTileSchema`, serial name `RadioButton`, package `inputs`. Fields: `selected`, `enabled`, `groupId`, `colors`.

### `RadioButton`  ·  source: RadioButton.kt:74

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selected` | `Boolean` | mapped | selected |
| `onClick` | `(() -> Unit)?` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `colors` | `RadioButtonColors` | mapped | colors |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## TextField

Schema `TextFieldTileSchema`, serial name `TextField`, package `inputs`. Fields: `value`, `enabled`, `leadingIcon`, `clickableLeadingIcon`, `trailingIcon`, `clickableTrailingIcon`, `prefixText`, `suffixText`, `placeholder`, `label`, `supportingText`, `minLines`, `maxLines`, `kind`, `state`, `keyboardOptions`, `visualTransformation`, `shape`, `colors`, `readOnly`, `color`, `typography`, `fontSize`, `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing`, `textDecoration`, `textAlign`, `lineHeight`.

### `TextField`, `OutlinedTextField`  ·  source: TextField.kt:362 (and siblings)

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `value` | `String` | mapped | value |
| `onValueChange` | `(String) -> Unit` | mapped | events (OnValueChange) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `readOnly` | `Boolean` | mapped | readOnly |
| `textStyle` | `TextStyle` | mapped | typography, color, fontSize, fontStyle, fontWeight, fontFamily, letterSpacing, textDecoration, textAlign, lineHeight |
| `label` | `@Composable (() -> Unit)?` | mapped | label |
| `placeholder` | `@Composable (() -> Unit)?` | mapped | placeholder |
| `leadingIcon` | `@Composable (() -> Unit)?` | mapped | leadingIcon |
| `trailingIcon` | `@Composable (() -> Unit)?` | mapped | trailingIcon |
| `prefix` | `@Composable (() -> Unit)?` | mapped | prefixText |
| `suffix` | `@Composable (() -> Unit)?` | mapped | suffixText |
| `supportingText` | `@Composable (() -> Unit)?` | mapped | supportingText |
| `isError` | `Boolean` | mapped | state |
| `visualTransformation` | `VisualTransformation` | mapped | visualTransformation |
| `keyboardOptions` | `KeyboardOptions` | mapped | keyboardOptions |
| `keyboardActions` | `KeyboardActions` | mapped | events (OnKeyboardDone, OnKeyboardGo, OnKeyboardNext, OnKeyboardPrevious, OnKeyboardSearch, OnKeyboardSend) |
| `singleLine` | `Boolean` | mapped | maxLines (`maxLines = 1`; the field limits the lines but does not scroll horizontally) |
| `maxLines` | `Int` | mapped | maxLines |
| `minLines` | `Int` | mapped | minLines |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `shape` | `Shape` | mapped | shape |
| `colors` | `TextFieldColors` | mapped | colors |

## DropdownList

Schema `DropdownListTileSchema`, serial name `DropdownList`, package `inputs`. Fields: `expanded`, `options`, `selectedOptionId`, `enabled`, `kind`, `supportingText`, `state`, `label`, `placeholder`, `shape`, `colors`, `menuShape`, `menuContainerColor`, `menuTonalElevation`, `menuShadowElevation`, `menuBorder`, `menuMatchAnchorWidth`, `itemColors`, `itemContentPadding`.

The anchor is a TextField or OutlinedTextField chosen by `kind`; it carries `label`, `placeholder`, `shape` and `colors` with the TextField names, and the rest of its parameters are tracked in the TextField entry. The menu is `ExposedDropdownMenu`; its fields take the `menu` prefix and the items' fields the `item` prefix.

### Anchor field (`TextField` / `OutlinedTextField`)

The four anchor parameters the tile exposes; the rest of the field is tracked in the TextField entry.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `label` | `@Composable (() -> Unit)?` | mapped | label |
| `placeholder` | `@Composable (() -> Unit)?` | mapped | placeholder |
| `shape` | `Shape` | mapped | shape |
| `colors` | `TextFieldColors` | mapped | colors |

### `ExposedDropdownMenuBox`  ·  source: ExposedDropdownMenu.kt:135

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `expanded` | `Boolean` | mapped | expanded |
| `onExpandedChange` | `(Boolean) -> Unit` | mapped | events |
| `modifier` | `Modifier` | mapped | style |
| `content` | `@Composable ExposedDropdownMenuBoxScope.() -> Unit` | mapped | options |

### `DropdownMenuItem`  ·  source: Menu.kt:370

Expressive overload (experimental): `DropdownMenuItem` also exists with `checked`, `checkedLeadingIcon`, `horizontalArrangement`, `onCheckedChange`, `selected`, `selectedLeadingIcon`, `shapes`, `supportingText`; tracked in the Expressive section.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `text` | `@Composable () -> Unit` | mapped | options[].label |
| `onClick` | `() -> Unit` | mapped | events |
| `modifier` | `Modifier` | mapped | style |
| `leadingIcon` | `@Composable (() -> Unit)?` | mapped | options[].leadingIcon |
| `trailingIcon` | `@Composable (() -> Unit)?` | mapped | options[].trailingIcon |
| `enabled` | `Boolean` | mapped | enabled |
| `colors` | `MenuItemColors` | mapped | itemColors |
| `contentPadding` | `PaddingValues` | mapped | itemContentPadding |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

### `ExposedDropdownMenu`  ·  source: ExposedDropdownMenu.kt:308

Member of `ExposedDropdownMenuBoxScope`; the overload with `matchAnchorWidth`. The older overload with `matchTextFieldWidth` and `focusable` is not what the tile calls.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `expanded` | `Boolean` | mapped | expanded |
| `onDismissRequest` | `() -> Unit` | mapped | events (OnDropdownListDismissRequest, OnDropdownListClose) |
| `scrollState` | `ScrollState` | not-serializable | hoisted state |
| `matchAnchorWidth` | `Boolean` | mapped | menuMatchAnchorWidth |
| `shape` | `Shape` | mapped | menuShape |
| `containerColor` | `Color` | mapped | menuContainerColor |
| `tonalElevation` | `Dp` | mapped | menuTonalElevation |
| `shadowElevation` | `Dp` | mapped | menuShadowElevation |
| `border` | `BorderStroke?` | mapped | menuBorder |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | options |

## DatePicker

Schema `DatePickerTileSchema`, serial name `DatePicker`, package `inputs`. Fields: `expanded`, `selectedDate`, `enabled`, `kind`, `confirmLabel`, `cancelLabel`, `supportingText`, `state`, `iconStyle`, `label`, `placeholder`, `shape`, `colors`, `dialogShape`, `dialogTonalElevation`, `dialogDismissOnBackPress`, `dialogDismissOnClickOutside`, `pickerColors`, `pickerTitle`, `pickerHeadline`, `pickerShowModeToggle`, `yearRange`, `displayMode`.

The trigger field is a TextField or OutlinedTextField chosen by `kind`; it carries `label`, `placeholder`, `shape` and `colors` with the TextField names, and the rest of its parameters are tracked in the TextField entry. The dialog fields take the `dialog` prefix and the picker fields the `picker` prefix.

### Anchor field (`TextField` / `OutlinedTextField`)

The four anchor parameters the tile exposes; the rest of the field is tracked in the TextField entry.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `label` | `@Composable (() -> Unit)?` | mapped | label |
| `placeholder` | `@Composable (() -> Unit)?` | mapped | placeholder |
| `shape` | `Shape` | mapped | shape |
| `colors` | `TextFieldColors` | mapped | colors |

### `DatePickerDialog`  ·  source: DatePickerDialog.kt:51

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onDismissRequest` | `() -> Unit` | mapped | events |
| `confirmButton` | `@Composable () -> Unit` | mapped | confirmLabel |
| `modifier` | `Modifier` | mapped | style |
| `dismissButton` | `@Composable (() -> Unit)?` | mapped | cancelLabel |
| `shape` | `Shape` | mapped | dialogShape |
| `tonalElevation` | `Dp` | mapped | dialogTonalElevation |
| `colors` | `DatePickerColors` | mapped | pickerColors |
| `properties` | `DialogProperties` | mapped | dialogDismissOnBackPress, dialogDismissOnClickOutside (the other fields are not carried; `usePlatformDefaultWidth` is fixed to `false`) |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | the date picker |

### `DatePicker`  ·  source: DatePicker.kt:184

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `DatePickerState` | not-serializable | hoisted state |
| `modifier` | `Modifier` | mapped | style |
| `dateFormatter` | `DatePickerFormatter` | missing | front B (locale date formatting) |
| `colors` | `DatePickerColors` | mapped | pickerColors |
| `title` | `(@Composable () -> Unit)?` | mapped | pickerTitle |
| `headline` | `(@Composable () -> Unit)?` | mapped | pickerHeadline |
| `showModeToggle` | `Boolean` | mapped | pickerShowModeToggle |
| `focusRequester` | `FocusRequester?` | not-serializable | runtime object |

### `rememberDatePickerState`  ·  source: DatePicker.kt:385

Creation parameters of the hoisted `DatePickerState` the tile remembers.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `initialSelectedDateMillis` | `Long?` | mapped | selectedDate (ISO date) |
| `initialDisplayedMonthMillis` | `Long?` | mapped | selectedDate (the month shown defaults to the selected date's) |
| `yearRange` | `IntRange` | mapped | yearRange |
| `initialDisplayMode` | `DisplayMode` | mapped | displayMode |
| `selectableDates` | `SelectableDates` | not-serializable | predicate object |


## TimePicker

Schema `TimePickerTileSchema`, serial name `TimePicker`, package `inputs`. Fields: `expanded`, `selectedTime`, `enabled`, `kind`, `confirmLabel`, `cancelLabel`, `supportingText`, `state`, `iconStyle`, `label`, `placeholder`, `shape`, `colors`, `dialogShape`, `dialogContainerColor`, `dialogTitle`, `dialogDismissOnBackPress`, `dialogDismissOnClickOutside`, `pickerColors`, `pickerLayoutType`, `is24Hour`.

The trigger field is a TextField or OutlinedTextField chosen by `kind`; it carries `label`, `placeholder`, `shape` and `colors` with the TextField names, and the rest of its parameters are tracked in the TextField entry. The dialog fields take the `dialog` prefix and the picker fields the `picker` prefix.

### Anchor field (`TextField` / `OutlinedTextField`)

The four anchor parameters the tile exposes; the rest of the field is tracked in the TextField entry.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `label` | `@Composable (() -> Unit)?` | mapped | label |
| `placeholder` | `@Composable (() -> Unit)?` | mapped | placeholder |
| `shape` | `Shape` | mapped | shape |
| `colors` | `TextFieldColors` | mapped | colors |

### `TimePickerDialog`  ·  source: TimePickerDialog.kt:67

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onDismissRequest` | `() -> Unit` | mapped | events |
| `confirmButton` | `@Composable () -> Unit` | mapped | confirmLabel |
| `title` | `@Composable () -> Unit` | mapped | dialogTitle |
| `modifier` | `Modifier` | mapped | style |
| `properties` | `DialogProperties` | mapped | dialogDismissOnBackPress, dialogDismissOnClickOutside (the other fields are not carried; `usePlatformDefaultWidth` is fixed to `false`) |
| `modeToggleButton` | `@Composable (() -> Unit)?` | missing | front B (with `TimeInput`) |
| `dismissButton` | `@Composable (() -> Unit)?` | mapped | cancelLabel |
| `shape` | `Shape` | mapped | dialogShape |
| `containerColor` | `Color` | mapped | dialogContainerColor |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | the time picker |

### `TimePicker`  ·  source: TimePicker.kt:245

Expressive overload (experimental): `TimePicker` also exists with `shapes`; tracked in the Expressive section.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `TimePickerState` | not-serializable | hoisted state |
| `modifier` | `Modifier` | mapped | style |
| `colors` | `TimePickerColors` | mapped | pickerColors |
| `layoutType` | `TimePickerLayoutType` | mapped | pickerLayoutType (absent keeps vertical, not the adaptive Compose default) |

### `rememberTimePickerState`  ·  source: TimePicker.kt:846

Creation parameters of the hoisted `TimePickerState` the tile remembers.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `initialHour` | `Int` | mapped | selectedTime (ISO time) |
| `initialMinute` | `Int` | mapped | selectedTime (ISO time) |
| `is24Hour` | `Boolean` | mapped | is24Hour (absent keeps 24-hour, not the locale default) |

## SimpleText

Schema `SimpleTextTileSchema`, serial name `SimpleText`, package `text`. Fields: `text`, `color`, `typography`, `autoSize`, `fontSize`, `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing`, `textDecoration`, `textAlign`, `lineHeight`, `overflow`, `softWrap`, `maxLines`, `minLines`.

SimpleText is the single tile behind every `Text` the renderers use for labels.

### `Text`  ·  source: Text.kt:102

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `text` | `String` | mapped | text |
| `modifier` | `Modifier` | mapped | style |
| `color` | `Color` | mapped | color |
| `autoSize` | `TextAutoSize?` | mapped | autoSize |
| `fontSize` | `TextUnit` | mapped | fontSize |
| `fontStyle` | `FontStyle?` | mapped | fontStyle |
| `fontWeight` | `FontWeight?` | mapped | fontWeight |
| `fontFamily` | `FontFamily?` | mapped | fontFamily |
| `letterSpacing` | `TextUnit` | mapped | letterSpacing |
| `textDecoration` | `TextDecoration?` | mapped | textDecoration |
| `textAlign` | `TextAlign?` | mapped | textAlign |
| `lineHeight` | `TextUnit` | mapped | lineHeight |
| `overflow` | `TextOverflow` | mapped | overflow |
| `softWrap` | `Boolean` | mapped | softWrap |
| `maxLines` | `Int` | mapped | maxLines |
| `minLines` | `Int` | mapped | minLines |
| `onTextLayout` | `((TextLayoutResult) -> Unit)?` | not-serializable | lambda with non-serializable argument |
| `style` | `TextStyle` | mapped | typography (base text style; the per-property fields override it) |

## RichText

Schema `RichTextTileSchema`, serial name `RichText`, package `text`. Fields: `text`, `spans`, `color`, `typography`, `autoSize`, `fontSize`, `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing`, `textDecoration`, `textAlign`, `lineHeight`, `overflow`, `softWrap`, `maxLines`, `minLines`.

Interaction: the tile fires `OnClick` and `OnLongPress` through `Modifier.styledWith`, each only when the tile declares an event for it, and `OnTextLinkClick(tag)` from a clickable link; the composable has no click parameter of its own, so this is not a row of the table.

The `ui-text` sources (`SpanStyle`, `ParagraphStyle`, `TextLinkStyles`, `LinkAnnotation`, `Placeholder`) were not read: their parameter lists come from the public API as known and must be re-checked before a change adds the `missing` rows.

### `Text` (the `AnnotatedString` overload)  ·  source: Text.kt:307

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `text` | `AnnotatedString` | mapped | text + spans |
| `modifier` | `Modifier` | mapped | style |
| `color` | `Color` | mapped | color |
| `autoSize` | `TextAutoSize?` | mapped | autoSize |
| `fontSize` | `TextUnit` | mapped | fontSize |
| `fontStyle` | `FontStyle?` | mapped | fontStyle |
| `fontWeight` | `FontWeight?` | mapped | fontWeight |
| `fontFamily` | `FontFamily?` | mapped | fontFamily |
| `letterSpacing` | `TextUnit` | mapped | letterSpacing |
| `textDecoration` | `TextDecoration?` | mapped | textDecoration |
| `textAlign` | `TextAlign?` | mapped | textAlign |
| `lineHeight` | `TextUnit` | mapped | lineHeight |
| `overflow` | `TextOverflow` | mapped | overflow |
| `softWrap` | `Boolean` | mapped | softWrap |
| `maxLines` | `Int` | mapped | maxLines |
| `minLines` | `Int` | mapped | minLines |
| `inlineContent` | `Map<String, InlineTextContent>` | mapped | spans (`InlineIcon`) |
| `onTextLayout` | `(TextLayoutResult) -> Unit` | not-serializable | lambda with non-serializable argument |
| `style` | `TextStyle` | mapped | typography (base text style; the per-property fields override it) |

### `SpanStyle`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `color` | `Color` | mapped | spans[Style].style.color |
| `fontSize` | `TextUnit` | mapped | spans[Style].style.fontSize |
| `fontWeight` | `FontWeight?` | mapped | spans[Style].style.fontWeight |
| `fontStyle` | `FontStyle?` | mapped | spans[Style].style.fontStyle |
| `fontFamily` | `FontFamily?` | mapped | spans[Style].style.fontFamily |
| `letterSpacing` | `TextUnit` | mapped | spans[Style].style.letterSpacing |
| `baselineShift` | `BaselineShift?` | mapped | spans[Style].style.baselineShift |
| `background` | `Color` | mapped | spans[Style].style.background |
| `textDecoration` | `TextDecoration?` | mapped | spans[Style].style.textDecoration |
| `fontSynthesis` | `FontSynthesis?` | missing | later change (rich text extras) |
| `fontFeatureSettings` | `String?` | missing | later change (rich text extras) |
| `textGeometricTransform` | `TextGeometricTransform?` | missing | later change (rich text extras) |
| `localeList` | `LocaleList?` | missing | later change (rich text extras) |
| `shadow` | `Shadow?` | missing | later change (rich text extras) |
| `brush` | `Brush?` | missing | later change (rich text extras) |
| `drawStyle` | `DrawStyle?` | missing | later change (rich text extras) |

### `ParagraphStyle`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `textAlign` | `TextAlign` | mapped | spans[Paragraph].style.textAlign |
| `lineHeight` | `TextUnit` | mapped | spans[Paragraph].style.lineHeight |
| `textIndent` | `TextIndent?` | mapped | spans[Paragraph].style.textIndent |
| `textDirection` | `TextDirection` | missing | later change (rich text extras) |
| `lineBreak` | `LineBreak` | missing | later change (rich text extras) |
| `hyphens` | `Hyphens` | missing | later change (rich text extras) |

### `TextLinkStyles`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `style` | `SpanStyle?` | mapped | styles.style |
| `focusedStyle` | `SpanStyle?` | mapped | styles.focusedStyle |
| `hoveredStyle` | `SpanStyle?` | mapped | styles.hoveredStyle |
| `pressedStyle` | `SpanStyle?` | mapped | styles.pressedStyle |

### `LinkAnnotation`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `url` (`LinkAnnotation.Url`) | `String` | mapped | spans[Url].url |
| `tag` (`LinkAnnotation.Clickable`) | `String` | mapped | spans[Clickable].tag |
| `styles` | `TextLinkStyles?` | mapped | styles |
| `linkInteractionListener` | `LinkInteractionListener?` | mapped | events (OnTextLinkClick for a clickable link; a URL link keeps the platform default) |

### `Placeholder` and `InlineTextContent`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `width` | `TextUnit` | mapped | spans[InlineIcon].icon.size (the slot is a square of the icon's size) |
| `height` | `TextUnit` | mapped | spans[InlineIcon].icon.size (the slot is a square of the icon's size) |
| `placeholderVerticalAlign` | `PlaceholderVerticalAlign` | mapped | spans[InlineIcon].verticalAlign |
| `children` | `@Composable (String) -> Unit` | mapped | spans[InlineIcon].icon (a tagged icon is clickable through `tag`) |

## Icon

Schema `IconTileSchema`, serial name `Icon`, package `image`. Fields: `icon`, `contentDescription`, `badge` (a `BadgedBox` slot, see the Badge entry).

Interaction: the tile fires `OnClick` and `OnLongPress` through `Modifier.styledWith`, each only when the tile declares an event for it; the composable has no click parameter of its own, so this is not a row of the table.

The renderer calls Mosaic's own icon composable (`ui/composables/icon`, material-symbols), not the M3 `Icon`; the M3 overloads are listed as the reference for parity.

### `Icon`  ·  source: Icon.kt:64

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `imageVector` | `ImageVector` | mapped | icon (name, style) |
| `contentDescription` | `String?` | mapped | contentDescription |
| `modifier` | `Modifier` | mapped | style |
| `tint` | `Color` | mapped | icon.color |

## Image

Schema `ImageTileSchema`, serial name `Image`, package `image`. Fields: `resourceName`, `contentDescription`, `contentScale`, `alpha`, `alignment`, `colorFilter`.

Interaction: the tile fires `OnClick` and `OnLongPress` through `Modifier.styledWith`, each only when the tile declares an event for it; the composable has no click parameter of its own, so this is not a row of the table.

### `Image`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `painter` | `Painter` | mapped | resourceName |
| `contentDescription` | `String?` | mapped | contentDescription |
| `modifier` | `Modifier` | mapped | style |
| `alignment` | `Alignment` | mapped | alignment |
| `contentScale` | `ContentScale` | mapped | contentScale |
| `alpha` | `Float` | mapped | alpha |
| `colorFilter` | `ColorFilter?` | mapped | colorFilter |

## AsyncImage

Schema `AsyncImageTileSchema`, serial name `AsyncImage`, package `image`. Fields: `model`, `contentDescription`, `contentScale`, `alpha`, `clipToBounds`, `alignment`, `colorFilter`, `filterQuality`, `placeholder`, `error`, `fallback`.

Interaction: the tile fires `OnClick` and `OnLongPress` through `Modifier.styledWith`, each only when the tile declares an event for it; the composable has no click parameter of its own, so this is not a row of the table.

### `AsyncImage`  ·  source: Coil 3 `AsyncImage`, the overload with painters and load callbacks (confirmed by the renderer compiling against it; the Coil sources were not read)

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `model` | `Any?` | mapped | model |
| `contentDescription` | `String?` | mapped | contentDescription |
| `imageLoader` | `ImageLoader` | not-serializable | runtime object |
| `modifier` | `Modifier` | mapped | style |
| `transform` | `(State) -> State` | not-serializable | lambda with non-serializable argument |
| `onState` | `((State) -> Unit)?` | mapped | events (OnAsyncImageLoadStart, OnAsyncImageLoadSuccess, OnAsyncImageLoadFailure) |
| `alignment` | `Alignment` | mapped | alignment |
| `contentScale` | `ContentScale` | mapped | contentScale |
| `alpha` | `Float` | mapped | alpha |
| `colorFilter` | `ColorFilter?` | mapped | colorFilter |
| `filterQuality` | `FilterQuality` | mapped | filterQuality (absent keeps `FilterQuality.Low`, the Coil default) |
| `placeholder` | `Painter?` | mapped | placeholder (`PainterSchema`) |
| `error` | `Painter?` | mapped | error (`PainterSchema`) |
| `fallback` | `Painter?` | mapped | fallback (`PainterSchema`; absent uses `error`, as Coil does) |
| `clipToBounds` | `Boolean` | mapped | clipToBounds |

## Box

Schema `BoxTileSchema`, serial name `Box`, package `grouping`. Fields: `tiles`, `alignment`.

### `Box`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `contentAlignment` | `Alignment` | mapped | alignment |
| `propagateMinConstraints` | `Boolean` | missing | not carried: every tile's `size` resets the minimum constraints (`Wrap` is `wrapContent`), so a child could never observe it |
| `content` | `@Composable BoxScope.() -> Unit` | mapped | tiles |

## Column

Schema `ColumnTileSchema`, serial name `Column`, package `grouping`. Fields: `tiles`, `filterChildrenByTerm`, `arrangement`, `alignment`, `scrollable`.

Scrolling is `verticalScroll(rememberScrollState())` applied when `scrollable`.

### `Column`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `verticalArrangement` | `Arrangement.Vertical` | mapped | arrangement |
| `horizontalAlignment` | `Alignment.Horizontal` | mapped | alignment |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | tiles |

## Row

Schema `RowTileSchema`, serial name `Row`, package `grouping`. Fields: `tiles`, `filterChildrenByTerm`, `arrangement`, `alignment`, `scrollable`.

Scrolling is `horizontalScroll(rememberScrollState())` applied when `scrollable`.

### `Row`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | arrangement |
| `verticalAlignment` | `Alignment.Vertical` | mapped | alignment |
| `content` | `@Composable RowScope.() -> Unit` | mapped | tiles |

## FlowRow

Schema `FlowRowTileSchema`, serial name `FlowRow`, package `grouping`. Fields: `tiles`, `filterChildrenByTerm`, `horizontalArrangement`, `verticalArrangement`, `maxItemsInEachRow`, `itemVerticalAlignment`, `maxLines`, `overflow`. Interaction: `OnLongPress` through `Modifier.combinedClickable(onLongClick)` on the tile's `modifier`, only when an event is declared; `OnClick` through the same modifier.

### `FlowRow`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | horizontalArrangement |
| `verticalArrangement` | `Arrangement.Vertical` | mapped | verticalArrangement |
| `itemVerticalAlignment` | `Alignment.Vertical` | mapped | itemVerticalAlignment |
| `maxItemsInEachRow` | `Int` | mapped | maxItemsInEachRow |
| `maxLines` | `Int` | mapped | maxLines |
| `overflow` | `FlowRowOverflow` | mapped | overflow (`FlowOverflowSchema`: `Clip`, `Visible`) |
| `content` | `@Composable FlowRowScope.() -> Unit` | mapped | tiles |

`FlowRowOverflow.expandIndicator` and `expandOrCollapseIndicator` take lambdas that receive an item count only known at run time, so they are not carried:

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `FlowRowOverflow.expandIndicator` | `@Composable FlowRowOverflowScope.() -> Unit` | missing | needs the run-time hidden item count; no serializable form yet |
| `FlowRowOverflow.expandOrCollapseIndicator` | `(expand, collapse) indicator lambdas` | missing | same reason |

## Grid

Schema `GridTileSchema`, serial name `Grid`, package `grouping`. Fields: `tiles`, `filterChildrenByTerm`, `columns`, `rows`, `columnGap`, `rowGap`, `flow`.

### `Grid`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `config` | `GridConfigurationScope.() -> Unit` | mapped | columns, rows, columnGap, rowGap, flow |
| `content` | `@Composable GridScope.() -> Unit` | mapped | tiles |

## FlexBox

Schema `FlexBoxTileSchema`, serial name `FlexBox`, package `grouping`. Fields: `tiles`, `filterChildrenByTerm`, `direction`, `justifyContent`, `alignItems`, `alignContent`, `wrap`, `columnGap`, `rowGap`. Interaction: `OnLongPress` through `Modifier.combinedClickable(onLongClick)` on the tile's `modifier`, only when an event is declared; `OnClick` through the same modifier.

### `FlexBox`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `config` | `FlexBoxConfigurationScope.() -> Unit` | mapped | direction, justifyContent, alignItems, alignContent, wrap, columnGap, rowGap |
| `content` | `@Composable FlexBoxScope.() -> Unit` | mapped | tiles |

## LazyColumn

Schema `LazyColumnTileSchema`, serial name `LazyColumn`, package `grouping`. Fields: `tiles`, `filterChildrenByTerm`, `arrangement`, `alignment`, `scrollThreshold`, `considerLoadingItemAtEndOnThresholdReached`, `displayScrollbar`, `contentPadding`, `reverseLayout`, `userScrollEnabled`. Interaction: `OnLongPress` through `Modifier.combinedClickable(onLongClick)` on the tile's `modifier`, only when an event is declared; `OnClick` through the same modifier.

### `LazyColumn`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `state` | `LazyListState` | not-serializable | hoisted state |
| `contentPadding` | `PaddingValues` | mapped | contentPadding (`PaddingSchema`, four sides) |
| `reverseLayout` | `Boolean` | mapped | reverseLayout |
| `verticalArrangement` | `Arrangement.Vertical` | mapped | arrangement |
| `horizontalAlignment` | `Alignment.Horizontal` | mapped | alignment |
| `flingBehavior` | `FlingBehavior` | not-serializable | custom behavior object |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `overscrollEffect` | `OverscrollEffect?` | not-serializable | custom behavior object |
| `content` | `LazyListScope.() -> Unit` | mapped | tiles |

## LazyRow

Schema `LazyRowTileSchema`, serial name `LazyRow`, package `grouping`. Fields: `tiles`, `filterChildrenByTerm`, `arrangement`, `alignment`, `scrollThreshold`, `considerLoadingItemAtEndOnThresholdReached`, `displayScrollbar`, `contentPadding`, `reverseLayout`, `userScrollEnabled`. Interaction: `OnLongPress` through `Modifier.combinedClickable(onLongClick)` on the tile's `modifier`, only when an event is declared; `OnClick` through the same modifier.

### `LazyRow`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `state` | `LazyListState` | not-serializable | hoisted state |
| `contentPadding` | `PaddingValues` | mapped | contentPadding (`PaddingSchema`, four sides) |
| `reverseLayout` | `Boolean` | mapped | reverseLayout |
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | arrangement |
| `verticalAlignment` | `Alignment.Vertical` | mapped | alignment |
| `flingBehavior` | `FlingBehavior` | not-serializable | custom behavior object |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `overscrollEffect` | `OverscrollEffect?` | not-serializable | custom behavior object |
| `content` | `LazyListScope.() -> Unit` | mapped | tiles |

## LazyTiles

Schema `LazyTilesTileSchema`, serial name `LazyTiles`, package `grouping`. Fields: `tiles`, `placeholderTiles`, `failureTiles`, `isFailureState`, `url`, `method`, `body`, `headers`.

Mosaic tile: fetches its children from `url`; `Column` is only the layout.

### `Column`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `verticalArrangement` | `Arrangement.Vertical` | missing | parity-containers |
| `horizontalAlignment` | `Alignment.Horizontal` | missing | parity-containers |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | tiles, placeholderTiles, failureTiles |

## Card

Schema `CardTileSchema`, serial name `Card`, package `grouping`. Fields: `tiles`, `kind`, `shape`, `colors`, `elevation`, `border`, `enabled`.

The renderer picks the composable by the events the card declares: none, the non-clickable overload; `OnClick` only, the overload with `onClick`; `OnLongPress`, the non-clickable overload with `combinedClickable` on the modifier. `colors`, `elevation` and `border` resolve over the defaults of the kind.

### `Card`, `ElevatedCard`, `OutlinedCard`  ·  source: Card.kt:135 (and siblings)

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shape` | `Shape` | mapped | shape |
| `colors` | `CardColors` | mapped | colors |
| `elevation` | `CardElevation` | mapped | elevation |
| `border` | `BorderStroke?` | mapped | border (ignored by ElevatedCard) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | tiles |

## Carousel

Schema `CarouselTileSchema`, serial name `Carousel`, package `grouping`. Fields: `tiles`, `type`, `itemSpacing`, `contentPadding`, `userScrollEnabled`. Interaction: `OnLongPress` through `Modifier.combinedClickable(onLongClick)` on the tile's `modifier`, only when an event is declared; no `OnClick`.

### `HorizontalMultiBrowseCarousel`, `HorizontalUncontainedCarousel`  ·  source: Carousel.kt:108 (and siblings)

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `CarouselState` | not-serializable | hoisted state |
| `preferredItemWidth` | `Dp` | mapped | type (`multiBrowse.preferredItemWidth`; not on HorizontalUncontainedCarousel) |
| `modifier` | `Modifier` | mapped | style |
| `itemSpacing` | `Dp` | mapped | itemSpacing |
| `flingBehavior` | `TargetedFlingBehavior` | not-serializable | custom behavior object |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `minSmallItemWidth` | `Dp` | mapped | type (`multiBrowse.minSmallItemWidth`; not on HorizontalUncontainedCarousel) |
| `maxSmallItemWidth` | `Dp` | mapped | type (`multiBrowse.maxSmallItemWidth`; not on HorizontalUncontainedCarousel) |
| `contentPadding` | `PaddingValues` | mapped | contentPadding (`Int`, horizontal only) |
| `content` | `@Composable CarouselItemScope.(itemIndex: Int) -> Unit` | mapped | tiles |
| `itemWidth` | `Dp` | mapped | type (`uncontained.itemWidth`; not on HorizontalMultiBrowseCarousel) |

## Pager

Schema `PagerTileSchema`, serial name `Pager`, package `grouping`. Fields: `tiles`, `pageSize`, `pageSpacing`, `contentPadding`, `beyondViewportPageCount`, `verticalAlignment`, `userScrollEnabled`, `reverseLayout`. Interaction: `OnLongPress` through `Modifier.combinedClickable(onLongClick)` on the tile's `modifier`, only when an event is declared; no `OnClick`.

### `HorizontalPager`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `PagerState` | not-serializable | hoisted state |
| `modifier` | `Modifier` | mapped | style |
| `contentPadding` | `PaddingValues` | mapped | contentPadding (`Int`, horizontal only) |
| `pageSize` | `PageSize` | mapped | pageSize |
| `beyondViewportPageCount` | `Int` | mapped | beyondViewportPageCount |
| `pageSpacing` | `Dp` | mapped | pageSpacing |
| `verticalAlignment` | `Alignment.Vertical` | mapped | verticalAlignment |
| `flingBehavior` | `TargetedFlingBehavior` | not-serializable | custom behavior object |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `reverseLayout` | `Boolean` | mapped | reverseLayout |
| `key` | `((Int) -> Any)?` | not-serializable | key lambda |
| `pageNestedScrollConnection` | `NestedScrollConnection` | not-serializable | custom behavior object |
| `snapPosition` | `SnapPosition` | not-serializable | custom behavior object |
| `overscrollEffect` | `OverscrollEffect?` | not-serializable | custom behavior object |
| `pageContent` | `@Composable PagerScope.(Int) -> Unit` | mapped | tiles |

## PullToRefresh

Schema `PullToRefreshTileSchema`, serial name `PullToRefresh`, package `grouping`. Fields: `tiles`, `isRefreshing`, `enabled`, `threshold`, `contentAlignment`, `indicator`.

### `PullToRefreshBox`  ·  source: PullToRefresh.kt:134

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `isRefreshing` | `Boolean` | mapped | isRefreshing |
| `onRefresh` | `() -> Unit` | mapped | events |
| `modifier` | `Modifier` | mapped | style |
| `state` | `PullToRefreshState` | not-serializable | hoisted state |
| `contentAlignment` | `Alignment` | mapped | contentAlignment |
| `indicator` | `@Composable BoxScope.() -> Unit` | mapped | indicator |
| `enabled` | `Boolean` | mapped | enabled |
| `threshold` | `Dp` | mapped | threshold |
| `content` | `@Composable BoxScope.() -> Unit` | mapped | tiles |

## SelectionContainer

Schema `SelectionContainerTileSchema`, serial name `SelectionContainer`, package `grouping`. Fields: `tiles`.

### `SelectionContainer`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `content` | `@Composable () -> Unit` | mapped | tiles |

## Shimmer

Schema `ShimmerTileSchema`, serial name `Shimmer`, package `grouping`. Fields: `tiles`.

Uses `Box` plus the third-party `shimmer` modifier; the shimmer parameters are not part of M3.

### `Box`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `contentAlignment` | `Alignment` | missing | parity-containers |
| `propagateMinConstraints` | `Boolean` | missing | not carried: every tile's `size` resets the minimum constraints (`Wrap` is `wrapContent`), so a child could never observe it |
| `content` | `@Composable BoxScope.() -> Unit` | mapped | tiles |

## AdaptiveVisibility

Schema `AdaptiveVisibilityTileSchema`, serial name `AdaptiveVisibility`, package `grouping`. Fields: `tiles`, `widthVisibility`, `heightVisibility`.

Uses `Box`, plus `currentWindowAdaptiveInfo` from material3-adaptive to read the window size.

### `Box`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `contentAlignment` | `Alignment` | missing | parity-containers |
| `propagateMinConstraints` | `Boolean` | missing | not carried: every tile's `size` resets the minimum constraints (`Wrap` is `wrapContent`), so a child could never observe it |
| `content` | `@Composable BoxScope.() -> Unit` | mapped | tiles |

## TopAppBar

Schema `TopAppBarTileSchema`, serial name `TopAppBar`, package `app_bars`. Fields: `title`, `navigationIcon`, `actions`, `barStyle`, `colors`, `containerInsets`, `expandedHeight`, `collapsedHeight`, `contentPadding`, `subtitle`, `titleHorizontalAlignment`, `scrollBehavior`.

### `TopAppBar`, `CenterAlignedTopAppBar`  ·  source: AppBar.kt:431 (and siblings)

Expressive overload (experimental): `TopAppBar` also exists with other parameters; tracked in the Expressive section.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `title` | `@Composable () -> Unit` | mapped | title |
| `subtitle` | `@Composable () -> Unit` | mapped | subtitle (Expressive overload) |
| `modifier` | `Modifier` | mapped | style |
| `navigationIcon` | `@Composable () -> Unit` | mapped | navigationIcon |
| `actions` | `@Composable RowScope.() -> Unit` | mapped | actions |
| `titleHorizontalAlignment` | `Alignment.Horizontal` | mapped | titleHorizontalAlignment (Expressive overload) |
| `expandedHeight` | `Dp` | mapped | expandedHeight |
| `windowInsets` | `WindowInsets` | mapped | containerInsets |
| `colors` | `TopAppBarColors` | mapped | colors |
| `scrollBehavior` | `TopAppBarScrollBehavior?` | mapped | scrollBehavior (applied to the screen content through `LocalTopAppBarScrollBehaviorHolder`) |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |

### `MediumTopAppBar`, `LargeTopAppBar`  ·  source: AppBar.kt:508 (and siblings)

Expressive overload (experimental): `MediumTopAppBar` also exists with other parameters; tracked in the Expressive section.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `title` | `@Composable () -> Unit` | mapped | title |
| `modifier` | `Modifier` | mapped | style |
| `navigationIcon` | `@Composable () -> Unit` | mapped | navigationIcon |
| `actions` | `@Composable RowScope.() -> Unit` | mapped | actions |
| `collapsedHeight` | `Dp` | mapped | collapsedHeight |
| `expandedHeight` | `Dp` | mapped | expandedHeight |
| `windowInsets` | `WindowInsets` | mapped | containerInsets |
| `colors` | `TopAppBarColors` | mapped | colors |
| `scrollBehavior` | `TopAppBarScrollBehavior?` | mapped | scrollBehavior (applied to the screen content through `LocalTopAppBarScrollBehaviorHolder`) |

## BottomAppBar

Schema `BottomAppBarTileSchema`, serial name `BottomAppBar`, package `app_bars`. Fields: `actions`, `floatingActionButton`, `containerColor`, `contentColor`, `tonalElevation`, `contentPadding`, `containerInsets`.

### `BottomAppBar`  ·  source: AppBar.kt:987

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `actions` | `@Composable RowScope.() -> Unit` | mapped | actions |
| `modifier` | `Modifier` | mapped | style |
| `floatingActionButton` | `@Composable (() -> Unit)?` | mapped | floatingActionButton |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `tonalElevation` | `Dp` | mapped | tonalElevation |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `windowInsets` | `WindowInsets` | mapped | containerInsets |

## NavigationBar

Schema `NavigationBarTileSchema`, serial name `NavigationBar`, package `navigation`. Fields: `items` (`id`, `icon`, `label`, `enabled`, `badgeText`, `selectedIcon`, `screenId`, `navigatorId`), `selectedItemId`, `containerColor`, `contentColor`, `tonalElevation`, `containerInsets`, `colors`, `alwaysShowLabel`. Item `screenId` and `navigatorId` are Mosaic navigation bindings that choose the highlighted item from the navigator's top screen; Compose has no counterpart, so no row changes.

Item `badgeText` wraps the icon in a `BadgedBox` (see the Badge entry); `selectedIcon` replaces the icon while selected.

### `NavigationBar`  ·  source: NavigationBar.kt:112

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `tonalElevation` | `Dp` | mapped | tonalElevation |
| `windowInsets` | `WindowInsets` | mapped | containerInsets |
| `content` | `@Composable RowScope.() -> Unit` | mapped | items |

### `NavigationBarItem`  ·  source: NavigationBar.kt:198

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selected` | `Boolean` | mapped | selectedItemId |
| `onClick` | `() -> Unit` | mapped | events (OnNavigationItemClick) |
| `icon` | `@Composable () -> Unit` | mapped | items[].icon |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | items[].enabled |
| `label` | `@Composable (() -> Unit)?` | mapped | items[].label |
| `alwaysShowLabel` | `Boolean` | mapped | alwaysShowLabel |
| `colors` | `NavigationBarItemColors` | mapped | colors |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## NavigationRail

Schema `NavigationRailTileSchema`, serial name `NavigationRail`, package `navigation`. Fields: `items` (`id`, `icon`, `label`, `enabled`, `badgeText`, `selectedIcon`, `screenId`, `navigatorId`), `selectedItemId`, `header`, `footer`, `containerColor`, `contentColor`, `containerInsets`, `colors`, `alwaysShowLabel`. Item `screenId` and `navigatorId` are Mosaic navigation bindings that choose the highlighted item from the navigator's top screen; Compose has no counterpart, so no row changes.

Item `badgeText` wraps the icon in a `BadgedBox` (see the Badge entry); `selectedIcon` replaces the icon while selected. The `ModalWideNavigationRail` rows stay `missing`: the wide rail is a new component (front B) and `NavigationRail` is not changed to carry it.

### `NavigationRail`  ·  source: NavigationRail.kt:120

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `header` | `@Composable (ColumnScope.() -> Unit)?` | mapped | header |
| `windowInsets` | `WindowInsets` | mapped | containerInsets |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | items |

### `NavigationRailItem`  ·  source: NavigationRail.kt:202

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selected` | `Boolean` | mapped | selectedItemId |
| `onClick` | `() -> Unit` | mapped | events (OnNavigationItemClick) |
| `icon` | `@Composable () -> Unit` | mapped | items[].icon |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | items[].enabled |
| `label` | `@Composable (() -> Unit)?` | mapped | items[].label |
| `alwaysShowLabel` | `Boolean` | mapped | alwaysShowLabel |
| `colors` | `NavigationRailItemColors` | mapped | colors |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

### `ModalWideNavigationRail`  ·  source: WideNavigationRail.kt:537

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `state` | `WideNavigationRailState` | missing | wide rail, new tile (front B) |
| `hideOnCollapse` | `Boolean` | missing | wide rail, new tile (front B) |
| `collapsedShape` | `Shape` | missing | wide rail, new tile (front B) |
| `expandedShape` | `Shape` | missing | wide rail, new tile (front B) |
| `colors` | `WideNavigationRailColors` | missing | wide rail, new tile (front B) |
| `header` | `@Composable (() -> Unit)?` | mapped | header |
| `expandedHeaderTopPadding` | `Dp` | missing | wide rail, new tile (front B) |
| `windowInsets` | `WindowInsets` | missing | wide rail, new tile (front B) |
| `arrangement` | `Arrangement.Vertical` | missing | wide rail, new tile (front B) |
| `expandedProperties` | `ModalWideNavigationRailProperties` | missing | wide rail, new tile (front B) |
| `contentPadding` | `PaddingValues` | missing | wide rail, new tile (front B) |
| `content` | `@Composable () -> Unit` | mapped | items |

## Tabs

Schema `TabsTileSchema`, serial name `Tabs`, package `navigation`. Fields: `selectedTabId`, `tabItems` (`id`, `label`, `icon`, `badgeText`, `enabled`, `screenId`, `navigatorId`), `tabType`, `scrollable`, `containerColor`, `contentColor`, `selectedContentColor`, `unselectedContentColor`, `indicator`, `divider`, `iconPosition`, `edgePadding`, `minTabWidth`. Item `screenId` and `navigatorId` are Mosaic navigation bindings that choose the highlighted item from the navigator's top screen; Compose has no counterpart, so no row changes.

Tab badges use `BadgedBox`; see the Badge entry. `iconPosition` `START` renders the tabs that have an icon and a label as `LeadingIconTab` (same parameters as `Tab`).

### `PrimaryTabRow`, `SecondaryTabRow`  ·  source: TabRow.kt:149 (and siblings)

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selectedTabIndex` | `Int` | mapped | selectedTabId |
| `modifier` | `Modifier` | mapped | style |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `indicator` | `@Composable TabIndicatorScope.() -> Unit` | mapped | indicator (`TabIndicatorSchema`) |
| `divider` | `@Composable () -> Unit` | mapped | divider (`TabDividerSchema`) |
| `tabs` | `@Composable () -> Unit` | mapped | tabItems |

### `PrimaryScrollableTabRow`, `SecondaryScrollableTabRow`  ·  source: TabRow.kt:252 (and siblings)

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selectedTabIndex` | `Int` | mapped | selectedTabId |
| `modifier` | `Modifier` | mapped | style |
| `scrollState` | `ScrollState` | not-serializable | hoisted state |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `edgePadding` | `Dp` | mapped | edgePadding |
| `indicator` | `@Composable TabIndicatorScope.() -> Unit` | mapped | indicator (`TabIndicatorSchema`) |
| `divider` | `@Composable () -> Unit` | mapped | divider (`TabDividerSchema`) |
| `minTabWidth` | `Dp` | mapped | minTabWidth |
| `tabs` | `@Composable () -> Unit` | mapped | tabItems |

### `Tab`  ·  source: Tab.kt:90

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selected` | `Boolean` | mapped | selectedTabId |
| `onClick` | `() -> Unit` | mapped | events |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | tabItems[].enabled |
| `text` | `@Composable (() -> Unit)?` | mapped | tabItems[].label |
| `icon` | `@Composable (() -> Unit)?` | mapped | tabItems[].icon |
| `selectedContentColor` | `Color` | mapped | selectedContentColor |
| `unselectedContentColor` | `Color` | mapped | unselectedContentColor |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## Badge

Schema `BadgeTileSchema`, serial name `Badge`, package `badges`. Fields: `content`, `containerColor`, `contentColor`.

Interaction: the tile fires `OnClick` and `OnLongPress` through `Modifier.styledWith`, each only when the tile declares an event for it; the composable has no click parameter of its own, so this is not a row of the table.

`BadgedBox` (parameters `badge`, `modifier`, `content`) is used by `Tabs` and the navigation bar and rail items, from a badge text, and by `Icon` and `IconButton`, from a `badge` tile slot (both through the shared `badgedWith` and `badgedWithTile` extensions).

### `Badge`  ·  source: Badge.kt:150

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `content` | `@Composable (RowScope.() -> Unit)?` | mapped | content |

## Menu

Schema `MenuTileSchema`, serial name `Menu`, package `menu`. Fields: `tiles`, `items` (`id`, `label`, `leadingIcon`, `trailingIcon`, `enabled`), `expanded`, `offsetX`, `offsetY`, `focusable`, `dismissOnBackPress`, `dismissOnClickOutside`, `shape`, `containerColor`, `tonalElevation`, `shadowElevation`, `border`, `colors`, `contentPadding`.

### `DropdownMenu`  ·  source: Menu.kt:162

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `expanded` | `Boolean` | mapped | expanded |
| `onDismissRequest` | `() -> Unit` | mapped | events |
| `modifier` | `Modifier` | mapped | style |
| `offset` | `DpOffset` | mapped | offsetX, offsetY |
| `scrollState` | `ScrollState` | not-serializable | hoisted state |
| `properties` | `PopupProperties` | mapped | focusable, dismissOnBackPress, dismissOnClickOutside |
| `shape` | `Shape` | mapped | shape |
| `containerColor` | `Color` | mapped | containerColor |
| `tonalElevation` | `Dp` | mapped | tonalElevation |
| `shadowElevation` | `Dp` | mapped | shadowElevation |
| `border` | `BorderStroke?` | mapped | border |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | items, tiles |

### `DropdownMenuItem`  ·  source: Menu.kt:370

Expressive overload (experimental): `DropdownMenuItem` also exists with `checked`, `checkedLeadingIcon`, `horizontalArrangement`, `onCheckedChange`, `selected`, `selectedLeadingIcon`, `shapes`, `supportingText`; tracked in the Expressive section.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `text` | `@Composable () -> Unit` | mapped | items[].label |
| `onClick` | `() -> Unit` | mapped | events (OnMenuItemClick) |
| `modifier` | `Modifier` | mapped | style |
| `leadingIcon` | `@Composable (() -> Unit)?` | mapped | items[].leadingIcon |
| `trailingIcon` | `@Composable (() -> Unit)?` | mapped | items[].trailingIcon |
| `enabled` | `Boolean` | mapped | items[].enabled |
| `colors` | `MenuItemColors` | mapped | colors |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## Popup

Schema `PopupTileSchema`, serial name `Popup`, package `popup`. Fields: `tiles`, `popupTiles`, `expanded`, `alignment`, `offsetX`, `offsetY`, `focusable`, `dismissOnBackPress`, `dismissOnClickOutside`.

Renders a `Box` for the anchor `tiles`; `Popup` positions the `popupTiles`.

### `Popup`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `alignment` | `Alignment` | mapped | alignment |
| `offset` | `IntOffset` | mapped | offsetX, offsetY |
| `onDismissRequest` | `(() -> Unit)?` | mapped | events |
| `properties` | `PopupProperties` | mapped | focusable, dismissOnBackPress, dismissOnClickOutside |
| `content` | `@Composable () -> Unit` | mapped | popupTiles |

## Tooltip

Schema `TooltipTileSchema`, serial name `Tooltip`, package `tooltip`. Fields: `tiles`, `text`, `position`, `spacing`, `showCaret`, `maxWidth`, `shape`, `contentColor`, `containerColor`, `tonalElevation`, `shadowElevation`, `focusable`, `enableUserInput`, `hasAction`.

### `TooltipBox`  ·  source: Tooltip.kt:165

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `positionProvider` | `PopupPositionProvider` | mapped | position, spacing |
| `tooltip` | `@Composable TooltipScope.() -> Unit` | mapped | text |
| `state` | `TooltipState` | not-serializable | hoisted state |
| `modifier` | `Modifier` | mapped | style |
| `onDismissRequest` | `(() -> Unit)?` | mapped | events (OnTooltipDismiss; passing it replaces Material's own dismissal, so the renderer dismisses the state too) |
| `focusable` | `Boolean` | mapped | focusable |
| `enableUserInput` | `Boolean` | mapped | enableUserInput |
| `hasAction` | `Boolean` | mapped | hasAction |
| `content` | `@Composable () -> Unit` | mapped | tiles |

### `PlainTooltip`  ·  source: Tooltip.kt:340

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `caretShape` | `(Shape)?` | mapped | showCaret (the default caret shape; a custom one is not serializable) |
| `maxWidth` | `Dp` | mapped | maxWidth |
| `shape` | `Shape` | mapped | shape |
| `contentColor` | `Color` | mapped | contentColor |
| `containerColor` | `Color` | mapped | containerColor |
| `tonalElevation` | `Dp` | mapped | tonalElevation |
| `shadowElevation` | `Dp` | mapped | shadowElevation |
| `content` | `@Composable () -> Unit` | mapped | tiles |

## SearchBar

Schema `SearchBarTileSchema`, serial name `SearchBar`, package `search`. Fields: `query`, `placeholder`, `leadingIcon`, `trailingIcon`, `clearIconStyle`, `shape`, `containerColor`, `contentColor`, `tonalElevation`, `shadowElevation`, `border`, `suggestions`, `expanded`.

The docked dropdown (`suggestions`, `expanded`, `OnSearchBarExpand`, `OnSearchBarCollapse`) follows `DockedSearchBar`; the full-screen `ExpandedFullScreenSearchBar` is not carried.

Custom composition: `Surface` + `BasicTextField` + `IconButton` + `SearchBarDefaults`/`TextFieldDefaults`; it does not call M3 `SearchBar`. Parity is measured against `SearchBar`/`DockedSearchBar`, listed separately.

### `Surface`  ·  source: Surface.kt:97

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `shape` | `Shape` | mapped | shape |
| `color` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `tonalElevation` | `Dp` | mapped | tonalElevation |
| `shadowElevation` | `Dp` | mapped | shadowElevation |
| `border` | `BorderStroke?` | mapped | border |
| `content` | `@Composable () -> Unit` | mapped | query, placeholder, leadingIcon, trailingIcon, clearIconStyle |

## CircularProgressIndicator

Schema `CircularProgressIndicatorTileSchema`, serial name `CircularProgressIndicator`, package `progress`. Fields: `progress`, `color`, `trackColor`, `strokeWidth`, `strokeCap`.

Only the determinate and indeterminate overloads without `gapSize` are carried; the track gap, the stop indicator and the wavy Expressive forms are not.

### `CircularProgressIndicator`  ·  source: ProgressIndicator.kt:475

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `progress` | `() -> Float` | mapped | progress |
| `modifier` | `Modifier` | mapped | style |
| `color` | `Color` | mapped | color |
| `strokeWidth` | `Dp` | mapped | strokeWidth |
| `trackColor` | `Color` | mapped | trackColor |
| `strokeCap` | `StrokeCap` | mapped | strokeCap (`StrokeCapSchema`) |

## LinearProgressIndicator

Schema `LinearProgressIndicatorTileSchema`, serial name `LinearProgressIndicator`, package `progress`. Fields: `progress`, `color`, `trackColor`, `strokeCap`.

Only the determinate and indeterminate overloads without `gapSize` are carried; the track gap, the stop indicator and the wavy Expressive forms are not.

### `LinearProgressIndicator`  ·  source: ProgressIndicator.kt:94

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `progress` | `() -> Float` | mapped | progress |
| `modifier` | `Modifier` | mapped | style |
| `color` | `Color` | mapped | color |
| `trackColor` | `Color` | mapped | trackColor |
| `strokeCap` | `StrokeCap` | mapped | strokeCap (`StrokeCapSchema`) |

## HorizontalDivider

Schema `HorizontalDividerTileSchema`, serial name `HorizontalDivider`, package `divider`. Fields: `thickness`, `color`.

### `HorizontalDivider`  ·  source: Divider.kt:48

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `thickness` | `Dp` | mapped | thickness (dp) |
| `color` | `Color` | mapped | color |

## VerticalDivider

Schema `VerticalDividerTileSchema`, serial name `VerticalDivider`, package `divider`. Fields: `thickness`, `color`.

### `VerticalDivider`  ·  source: Divider.kt:76

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `thickness` | `Dp` | mapped | thickness (dp) |
| `color` | `Color` | mapped | color |

## Surface

Schema `SurfaceTileSchema`, serial name `Surface`, package `grouping`. Fields: `tiles`, `shape`, `color`, `contentColor`, `tonalElevation`, `shadowElevation`, `border`, `enabled`, `selected`, `checked`.

The renderer picks the overload by what the tile declares: `checked` set, the `checked` overload; else `selected` set, the `selected` overload; else an `OnClick` event, the `onClick` overload; else the plain one. The children are placed in a `Box` that does not propagate the minimum constraints, so they keep their own size.

### `Surface`  ·  source: Surface.kt:99, 201, 334, 469

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `shape` | `Shape` | mapped | shape |
| `color` | `Color` | mapped | color |
| `contentColor` | `Color` | mapped | contentColor |
| `tonalElevation` | `Dp` | mapped | tonalElevation |
| `shadowElevation` | `Dp` | mapped | shadowElevation |
| `border` | `BorderStroke?` | mapped | border |
| `content` | `@Composable () -> Unit` | mapped | tiles |
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `enabled` | `Boolean` | mapped | enabled |
| `selected` | `Boolean` | mapped | selected |
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## Slider

Schema `SliderTileSchema`, serial name `Slider`, package `inputs`. Fields: `value`, `valueRange`, `steps`, `enabled`, `colors`.

### `Slider`  ·  source: Slider.kt:188, 286, 376

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `value` | `Float` | mapped | value |
| `onValueChange` | `(Float) -> Unit` | mapped | events (OnValueChanged) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `valueRange` | `ClosedFloatingPointRange<Float>` | mapped | valueRange (`FloatRangeSchema`) |
| `steps` | `Int` | mapped | steps |
| `onValueChangeFinished` | `(() -> Unit)?` | mapped | events (OnValueChangeFinished) |
| `colors` | `SliderColors` | mapped | colors (`SliderColorsSchema`) |
| `interactionSource` | `MutableInteractionSource` | not-serializable | interaction source |
| `thumb` | `@Composable (SliderState) -> Unit` | not-serializable | composable slot (overload at Slider.kt:286) |
| `track` | `@Composable (SliderState) -> Unit` | not-serializable | composable slot (overload at Slider.kt:286) |
| `state` | `SliderState` | not-serializable | hoisted state (overload at Slider.kt:376) |

`VerticalSlider` (`@ExperimentalMaterial3ExpressiveApi`, with `reverseDirection`) has no tile; it is listed in the table of components without a tile.

## RangeSlider

Schema `RangeSliderTileSchema`, serial name `RangeSlider`, package `inputs`. Fields: `value`, `valueRange`, `steps`, `enabled`, `colors`.

### `RangeSlider`  ·  source: Slider.kt:516, 618, 723

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `value` | `ClosedFloatingPointRange<Float>` | mapped | value (`FloatRangeSchema`) |
| `onValueChange` | `(ClosedFloatingPointRange<Float>) -> Unit` | mapped | events (OnValueChanged, the range as a list of two numbers) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `valueRange` | `ClosedFloatingPointRange<Float>` | mapped | valueRange (`FloatRangeSchema`) |
| `steps` | `Int` | mapped | steps |
| `onValueChangeFinished` | `(() -> Unit)?` | mapped | events (OnValueChangeFinished) |
| `colors` | `SliderColors` | mapped | colors (`SliderColorsSchema`) |
| `startThumb` | `@Composable (RangeSliderState) -> Unit` | not-serializable | composable slot (overload at Slider.kt:618) |
| `endThumb` | `@Composable (RangeSliderState) -> Unit` | not-serializable | composable slot (overload at Slider.kt:618) |
| `track` | `@Composable (RangeSliderState) -> Unit` | not-serializable | composable slot (overload at Slider.kt:618) |
| `state` | `RangeSliderState` | not-serializable | hoisted state (overload at Slider.kt:723) |

## TriStateCheckbox

Schema `TriStateCheckboxTileSchema`, serial name `TriStateCheckbox`, package `inputs`. Fields: `state`, `enabled`, `colors`.

### `TriStateCheckbox`  ·  source: Checkbox.kt:209

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `ToggleableState` | mapped | state (`ToggleableStateSchema`) |
| `onClick` | `(() -> Unit)?` | mapped | events (OnCheck, OnUncheck, OnCheckChanged); the tile advances its own state on a tap |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `colors` | `CheckboxColors` | mapped | colors (`CheckboxColorsSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## ListItem

Schema `ListItemTileSchema`, serial name `ListItem`, package `list`. Fields: `headline`, `overline`, `supporting`, `leading`, `trailing`, `colors`, `tonalElevation`, `shadowElevation`, `elevation`, `shapes`, `enabled`, `selected`, `checked`, `verticalAlignment`, `contentPadding`, `onLongClickLabel`.

The renderer picks the overload by what the tile declares: `checked` set, the `checked` overload; else `selected` set, the `selected` overload; else an `OnClick` or `OnLongPress` event, the `onClick` overload; else the stable overload. The three interactive overloads are `ExperimentalMaterial3ExpressiveApi` in this version.

### `ListItem`  ·  source: ListItem.kt:131, 265, 344, 429

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `headlineContent` | `@Composable () -> Unit` | mapped | headline |
| `modifier` | `Modifier` | mapped | style |
| `overlineContent` | `@Composable (() -> Unit)?` | mapped | overline |
| `supportingContent` | `@Composable (() -> Unit)?` | mapped | supporting |
| `leadingContent` | `@Composable (() -> Unit)?` | mapped | leading |
| `trailingContent` | `@Composable (() -> Unit)?` | mapped | trailing |
| `colors` | `ListItemColors` | mapped | colors (`ListItemColorsSchema`) |
| `tonalElevation` | `Dp` | mapped | tonalElevation (stable form) |
| `shadowElevation` | `Dp` | mapped | shadowElevation (stable form) |
| `onClick` | `() -> Unit` | mapped | events (OnClick), interactive forms |
| `selected` | `Boolean` | mapped | selected, interactive form (experimental) |
| `checked` | `Boolean` | mapped | checked, interactive form (experimental) |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `enabled` | `Boolean` | mapped | enabled, interactive forms |
| `verticalAlignment` | `Alignment.Vertical` | mapped | verticalAlignment, interactive forms |
| `onLongClick` | `(() -> Unit)?` | mapped | events (OnLongPress), interactive forms |
| `onLongClickLabel` | `String?` | mapped | onLongClickLabel, interactive forms |
| `shapes` | `ListItemShapes` | mapped | shapes (`ListItemShapesSchema`), interactive forms |
| `elevation` | `ListItemElevation` | mapped | elevation (`ListItemElevationSchema`), interactive forms |
| `contentPadding` | `PaddingValues` | mapped | contentPadding, interactive forms |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## SegmentedListItem

Schema `SegmentedListItemTileSchema`, serial name `SegmentedListItem`, package `list`. Fields: `headline`, `overline`, `supporting`, `leading`, `trailing`, `shapes`, `colors`, `elevation`, `enabled`, `selected`, `checked`, `verticalAlignment`, `contentPadding`, `onLongClickLabel`.

The renderer picks the overload by `checked`, then `selected`, then the click one, which every row without either uses, with an empty click when no event is declared. All three are `ExperimentalMaterial3ExpressiveApi` in this version.

### `SegmentedListItem`  ·  source: ListItem.kt:513, 594, 679

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `content` | `@Composable () -> Unit` | mapped | headline |
| `modifier` | `Modifier` | mapped | style |
| `shapes` | `ListItemShapes` | mapped | shapes (required) |
| `colors` | `ListItemColors` | mapped | colors (default `segmentedColors()`) |
| `elevation` | `ListItemElevation` | mapped | elevation |
| `leadingContent` | `@Composable (() -> Unit)?` | mapped | leading |
| `trailingContent` | `@Composable (() -> Unit)?` | mapped | trailing |
| `overlineContent` | `@Composable (() -> Unit)?` | mapped | overline |
| `supportingContent` | `@Composable (() -> Unit)?` | mapped | supporting |
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `selected` | `Boolean` | mapped | selected |
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `enabled` | `Boolean` | mapped | enabled |
| `verticalAlignment` | `Alignment.Vertical` | mapped | verticalAlignment |
| `onLongClick` | `(() -> Unit)?` | mapped | events (OnLongPress) |
| `onLongClickLabel` | `String?` | mapped | onLongClickLabel |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## ExtendedFloatingActionButton

Schema `ExtendedFloatingActionButtonTileSchema`, serial name `ExtendedFloatingActionButton`, package `buttons`. Fields: `text`, `icon`, `expanded`, `size`, `shape`, `containerColor`, `contentColor`, `elevation`.

### `ExtendedFloatingActionButton`  ·  source: FloatingActionButton.kt:593

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `shape` | `Shape` | mapped | shape |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `elevation` | `FloatingActionButtonElevation` | mapped | elevation (`FloatingActionButtonElevationSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon, expanded |

### `SmallExtendedFloatingActionButton`  ·  source: FloatingActionButton.kt:396

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `shape` | `Shape` | mapped | shape |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `elevation` | `FloatingActionButtonElevation` | mapped | elevation (`FloatingActionButtonElevationSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon, expanded |

### `MediumExtendedFloatingActionButton`  ·  source: FloatingActionButton.kt:461

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `shape` | `Shape` | mapped | shape |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `elevation` | `FloatingActionButtonElevation` | mapped | elevation (`FloatingActionButtonElevationSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon, expanded |

### `LargeExtendedFloatingActionButton`  ·  source: FloatingActionButton.kt:526

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `shape` | `Shape` | mapped | shape |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `elevation` | `FloatingActionButtonElevation` | mapped | elevation (`FloatingActionButtonElevationSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon, expanded |

## IconToggleButton

Schema `IconToggleButtonTileSchema`, serial name `IconToggleButton`, package `buttons`. Fields: `icon`, `checked`, `checkedIcon`, `enabled`, `buttonType`, `colors`, `shape`, `border`.

### `IconToggleButton`  ·  source: IconButton.kt:357

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `colors` | `IconToggleButtonColors` | mapped | colors (`IconToggleButtonColorsSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `shape` | `Shape` | mapped | shape |
| `content` | `@Composable () -> Unit` | mapped | icon, checkedIcon |

### `FilledIconToggleButton`  ·  source: IconButton.kt:606

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shape` | `Shape` | mapped | shape |
| `colors` | `IconToggleButtonColors` | mapped | colors (`IconToggleButtonColorsSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable () -> Unit` | mapped | icon, checkedIcon |

### `FilledTonalIconToggleButton`  ·  source: IconButton.kt:837

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shape` | `Shape` | mapped | shape |
| `colors` | `IconToggleButtonColors` | mapped | colors (`IconToggleButtonColorsSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable () -> Unit` | mapped | icon, checkedIcon |

### `OutlinedIconToggleButton`  ·  source: IconButton.kt:1088

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shape` | `Shape` | mapped | shape |
| `colors` | `IconToggleButtonColors` | mapped | colors (`IconToggleButtonColorsSchema`) |
| `border` | `BorderStroke?` | mapped | border |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable () -> Unit` | mapped | icon, checkedIcon |

## ToggleButton

Schema `ToggleButtonTileSchema`, serial name `ToggleButton`, package `buttons`. Fields: `checked`, `text`, `icon`, `enabled`, `buttonType`, `shapes`, `colors`, `elevation`, `border`, `contentPadding`.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `ToggleButton`  ·  source: ToggleButton.kt:113

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shapes` | `ToggleButtonShapes` | mapped | shapes (`ToggleButtonShapesSchema`) |
| `colors` | `ToggleButtonColors` | mapped | colors (`ToggleButtonColorsSchema`) |
| `elevation` | `ButtonElevation?` | mapped | elevation (`ButtonElevationSchema`) |
| `border` | `BorderStroke?` | mapped | border |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon |

### `ElevatedToggleButton`  ·  source: ToggleButton.kt:206

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shapes` | `ToggleButtonShapes` | mapped | shapes (`ToggleButtonShapesSchema`) |
| `colors` | `ToggleButtonColors` | mapped | colors (`ToggleButtonColorsSchema`) |
| `elevation` | `ButtonElevation?` | mapped | elevation (`ButtonElevationSchema`) |
| `border` | `BorderStroke?` | mapped | border |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon |

### `TonalToggleButton`  ·  source: ToggleButton.kt:279

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shapes` | `ToggleButtonShapes` | mapped | shapes (`ToggleButtonShapesSchema`) |
| `colors` | `ToggleButtonColors` | mapped | colors (`ToggleButtonColorsSchema`) |
| `elevation` | `ButtonElevation?` | mapped | elevation (`ButtonElevationSchema`) |
| `border` | `BorderStroke?` | mapped | border |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon |

### `OutlinedToggleButton`  ·  source: ToggleButton.kt:350

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checked |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck, OnCheckChanged) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shapes` | `ToggleButtonShapes` | mapped | shapes (`ToggleButtonShapesSchema`) |
| `colors` | `ToggleButtonColors` | mapped | colors (`ToggleButtonColorsSchema`) |
| `elevation` | `ButtonElevation?` | mapped | elevation (`ButtonElevationSchema`) |
| `border` | `BorderStroke?` | mapped | border |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon |

## ButtonGroup

Schema `ButtonGroupTileSchema`, serial name `ButtonGroup`, package `buttons`. Fields: `items`, `expandedRatio`, `arrangement`, `verticalAlignment`.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `ButtonGroup`  ·  source: ButtonGroup.kt:126

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `overflowIndicator` | `@Composable (ButtonGroupMenuState) -> Unit` | not-serializable | composable slot (the default overflow menu is used) |
| `modifier` | `Modifier` | mapped | style |
| `expandedRatio` | `Float` | mapped | expandedRatio |
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | arrangement |
| `verticalAlignment` | `Alignment.Vertical` | mapped | verticalAlignment |
| `content` | `ButtonGroupScope.() -> Unit` | mapped | items (clickableItem, toggleableItem) |

## SingleChoiceSegmentedButtonRow

Schema `SingleChoiceSegmentedButtonRowTileSchema`, serial name `SingleChoiceSegmentedButtonRow`, package `buttons`. Fields: `items`, `selectedItemId`, `space`.

### `SingleChoiceSegmentedButtonRow`  ·  source: SegmentedButton.kt:328

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `space` | `Dp` | mapped | space |
| `content` | `@Composable SingleChoiceSegmentedButtonRowScope.() -> Unit` | mapped | items |

### `SegmentedButton`  ·  source: SegmentedButton.kt:130

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | selectedItemId |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnSegmentedButtonItemClick) |
| `shape` | `Shape` | mapped | derived from the item position |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | item enabled |
| `colors` | `SegmentedButtonColors` | mapped | item colors (`SegmentedButtonColorsSchema`) |
| `border` | `BorderStroke` | mapped | item border |
| `contentPadding` | `PaddingValues` | mapped | item contentPadding |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `icon` | `@Composable () -> Unit` | mapped | item icon |
| `label` | `@Composable () -> Unit` | mapped | item label |

## MultiChoiceSegmentedButtonRow

Schema `MultiChoiceSegmentedButtonRowTileSchema`, serial name `MultiChoiceSegmentedButtonRow`, package `buttons`. Fields: `items`, `checkedItemIds`, `space`.

### `MultiChoiceSegmentedButtonRow`  ·  source: SegmentedButton.kt:364

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `space` | `Dp` | mapped | space |
| `content` | `@Composable MultiChoiceSegmentedButtonRowScope.() -> Unit` | mapped | items |

### `SegmentedButton`  ·  source: SegmentedButton.kt:130

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | checkedItemIds |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnSegmentedButtonItemClick, OnCheck, OnUncheck, OnCheckChanged) |
| `shape` | `Shape` | mapped | derived from the item position |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | item enabled |
| `colors` | `SegmentedButtonColors` | mapped | item colors (`SegmentedButtonColorsSchema`) |
| `border` | `BorderStroke` | mapped | item border |
| `contentPadding` | `PaddingValues` | mapped | item contentPadding |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `icon` | `@Composable () -> Unit` | mapped | item icon |
| `label` | `@Composable () -> Unit` | mapped | item label |

## SplitButton

Schema `SplitButtonTileSchema`, serial name `SplitButton`, package `buttons`. Fields: `text`, `items`, `icon`, `buttonType`, `size`, `enabled`.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `SplitButtonLayout`  ·  source: SplitButton.kt:119

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `leadingButton` | `@Composable () -> Unit` | mapped | text, icon |
| `trailingButton` | `@Composable () -> Unit` | mapped | items |
| `modifier` | `Modifier` | mapped | style |
| `spacing` | `Dp` | missing | later change |

### `LeadingButton`  ·  source: SplitButton.kt:653

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shapes` | `SplitButtonShapes` | mapped | size |
| `colors` | `ButtonColors` | missing | later change (the variant is carried by buttonType) |
| `elevation` | `ButtonElevation?` | missing | later change |
| `border` | `BorderStroke?` | missing | later change |
| `contentPadding` | `PaddingValues` | mapped | size |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon |

### `TrailingButton`  ·  source: SplitButton.kt:733

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `shapes` | `SplitButtonShapes` | mapped | size |
| `colors` | `ButtonColors` | missing | later change (the variant is carried by buttonType) |
| `elevation` | `ButtonElevation?` | missing | later change |
| `border` | `BorderStroke?` | missing | later change |
| `contentPadding` | `PaddingValues` | mapped | size |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `content` | `@Composable RowScope.() -> Unit` | mapped | text, icon |

## FloatingActionButtonMenu

Schema `FloatingActionButtonMenuTileSchema`, serial name `FloatingActionButtonMenu`, package `buttons`. Fields: `icon`, `items`, `checkedIcon`, `expanded`, `itemsAlignment`, `buttonContainerColor`, `buttonCheckedContainerColor`, `size`.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `FloatingActionButtonMenu`  ·  source: FloatingActionButtonMenu.kt:114

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `expanded` | `Boolean` | mapped | expanded |
| `button` | `@Composable () -> Unit` | mapped | icon, checkedIcon |
| `modifier` | `Modifier` | mapped | style |
| `horizontalAlignment` | `Alignment.Horizontal` | mapped | itemsAlignment |
| `content` | `@Composable FloatingActionButtonMenuScope.() -> Unit` | mapped | items |

### `ToggleFloatingActionButton`  ·  source: FloatingActionButtonMenu.kt:441

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `checked` | `Boolean` | mapped | expanded |
| `onCheckedChange` | `(Boolean) -> Unit` | mapped | events (OnCheck, OnUncheck) |
| `modifier` | `Modifier` | mapped | style |
| `containerColor` | `(Float) -> Color` | mapped | buttonContainerColor, buttonCheckedContainerColor (toggle) / item containerColor |
| `contentAlignment` | `Alignment` | missing | later change |
| `containerSize` | `(Float) -> Dp` | mapped | size |
| `containerCornerRadius` | `(Float) -> Dp` | mapped | size |
| `content` | `@Composable ToggleFloatingActionButtonScope.() -> Unit` | mapped | items |

### `FloatingActionButtonMenuItem`  ·  source: FloatingActionButtonMenu.kt:329

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onClick` | `() -> Unit` | mapped | events (OnFabMenuItemClick) |
| `text` | `@Composable () -> Unit` | mapped | item label |
| `icon` | `@Composable () -> Unit` | mapped | item icon |
| `modifier` | `Modifier` | mapped | style |
| `containerColor` | `Color` | mapped | buttonContainerColor, buttonCheckedContainerColor (toggle) / item containerColor |
| `contentColor` | `Color` | mapped | item contentColor |

## DateRangePicker

Schema `DateRangePickerTileSchema`, serial name `DateRangePicker`, package `inputs`. Fields: `startDate`, `endDate`, `displayMode`, `yearRange`, `colors`, `title`, `headline`, `showModeToggle`.

### `DateRangePicker`  ·  source: DateRangePicker.kt:105

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `DateRangePickerState` | mapped | startDate, endDate, displayMode |
| `modifier` | `Modifier` | mapped | style |
| `dateFormatter` | `DatePickerFormatter` | missing | later change |
| `colors` | `DatePickerColors` | mapped | colors |
| `title` | `(@Composable () -> Unit)?` | mapped | title |
| `headline` | `(@Composable () -> Unit)?` | mapped | headline |
| `showModeToggle` | `Boolean` | mapped | showModeToggle |
| `focusRequester` | `FocusRequester?` | not-serializable | focus requester |

### `rememberDateRangePickerState`  ·  source: DateRangePicker.kt:288

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `initialSelectedStartDateMillis` | `Long?` | mapped | startDate |
| `initialSelectedEndDateMillis` | `Long?` | mapped | endDate |
| `initialDisplayedMonthMillis` | `Long?` | missing | later change |
| `yearRange` | `IntRange` | mapped | yearRange |
| `initialDisplayMode` | `DisplayMode` | mapped | displayMode |
| `selectableDates` | `SelectableDates` | missing | later change |

## TimeInput

Schema `TimeInputTileSchema`, serial name `TimeInput`, package `inputs`. Fields: `time`, `is24Hour`, `colors`.

### `TimeInput`  ·  source: TimePicker.kt:298

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `TimePickerState` | mapped | time, is24Hour |
| `modifier` | `Modifier` | mapped | style |
| `colors` | `TimePickerColors` | mapped | colors |

### `rememberTimePickerState`  ·  source: TimePicker.kt:846

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `initialHour` | `Int` | mapped | time |
| `initialMinute` | `Int` | mapped | time |
| `is24Hour` | `Boolean` | mapped | is24Hour |

## LoadingIndicator

Schema `LoadingIndicatorTileSchema`, serial name `LoadingIndicator`, package `progress`. Fields: `progress`, `color`.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `LoadingIndicator`  ·  source: LoadingIndicator.kt:96

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `progress` | `() -> Float` | mapped | progress |
| `modifier` | `Modifier` | mapped | style |
| `color` | `Color` | mapped | color |
| `polygons` | `List<RoundedPolygon>` | not-serializable | polygon list (`RoundedPolygon`) |

## ContainedLoadingIndicator

Schema `ContainedLoadingIndicatorTileSchema`, serial name `ContainedLoadingIndicator`, package `progress`. Fields: `progress`, `containerColor`, `indicatorColor`, `containerShape`.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `ContainedLoadingIndicator`  ·  source: LoadingIndicator.kt:178

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `progress` | `() -> Float` | mapped | progress |
| `modifier` | `Modifier` | mapped | style |
| `containerColor` | `Color` | mapped | containerColor |
| `indicatorColor` | `Color` | mapped | indicatorColor |
| `containerShape` | `Shape` | mapped | containerShape |
| `polygons` | `List<RoundedPolygon>` | not-serializable | polygon list (`RoundedPolygon`) |

## CircularWavyProgressIndicator

Schema `CircularWavyProgressIndicatorTileSchema`, serial name `CircularWavyProgressIndicator`, package `progress`. Fields: `progress`, `color`, `trackColor`, `strokeWidth`, `trackStrokeWidth`, `gapSize`, `amplitude`, `wavelength`, `waveSpeed`.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `CircularWavyProgressIndicator`  ·  source: WavyProgressIndicator.kt:278

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `progress` | `() -> Float` | mapped | progress |
| `modifier` | `Modifier` | mapped | style |
| `color` | `Color` | mapped | color |
| `trackColor` | `Color` | mapped | trackColor |
| `stroke` | `Stroke` | mapped | strokeWidth (the cap keeps the Compose default) |
| `trackStroke` | `Stroke` | mapped | trackStrokeWidth (the cap keeps the Compose default) |
| `gapSize` | `Dp` | mapped | gapSize |
| `amplitude` | `(progress: Float) -> Float` | mapped | amplitude |
| `wavelength` | `Dp` | mapped | wavelength |
| `waveSpeed` | `Dp` | mapped | waveSpeed |

## LinearWavyProgressIndicator

Schema `LinearWavyProgressIndicatorTileSchema`, serial name `LinearWavyProgressIndicator`, package `progress`. Fields: `progress`, `color`, `trackColor`, `strokeWidth`, `trackStrokeWidth`, `gapSize`, `amplitude`, `wavelength`, `waveSpeed`, `stopSize`.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `LinearWavyProgressIndicator`  ·  source: WavyProgressIndicator.kt:97

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `progress` | `() -> Float` | mapped | progress |
| `modifier` | `Modifier` | mapped | style |
| `color` | `Color` | mapped | color |
| `trackColor` | `Color` | mapped | trackColor |
| `stroke` | `Stroke` | mapped | strokeWidth (the cap keeps the Compose default) |
| `trackStroke` | `Stroke` | mapped | trackStrokeWidth (the cap keeps the Compose default) |
| `gapSize` | `Dp` | mapped | gapSize |
| `stopSize` | `Dp` | mapped | stopSize |
| `amplitude` | `(progress: Float) -> Float` | mapped | amplitude |
| `wavelength` | `Dp` | mapped | wavelength |
| `waveSpeed` | `Dp` | mapped | waveSpeed |

## VerticalPager

Schema `VerticalPagerTileSchema`, serial name `VerticalPager`, package `grouping`. Fields: `tiles`, `pageSize`, `pageSpacing`, `contentPadding`, `beyondViewportPageCount`, `horizontalAlignment`, `userScrollEnabled`, `reverseLayout`.

### `VerticalPager`  ·  source: Pager (foundation) · unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `PagerState` | not-serializable | hoisted state |
| `modifier` | `Modifier` | mapped | style |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `pageSize` | `PageSize` | mapped | pageSize |
| `beyondViewportPageCount` | `Int` | mapped | beyondViewportPageCount |
| `pageSpacing` | `Dp` | mapped | pageSpacing |
| `horizontalAlignment` | `Alignment.Horizontal` | mapped | horizontalAlignment |
| `flingBehavior` | `TargetedFlingBehavior` | not-serializable | fling behavior |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `reverseLayout` | `Boolean` | mapped | reverseLayout |
| `key` | `((index: Int) -> Any)?` | missing | later change |
| `pageNestedScrollConnection` | `NestedScrollConnection` | not-serializable | nested scroll connection |
| `snapPosition` | `SnapPosition` | missing | later change |
| `overscrollEffect` | `OverscrollEffect?` | not-serializable | overscroll effect |
| `pageContent` | `@Composable PagerScope.(page: Int) -> Unit` | mapped | tiles |

## LazyVerticalGrid

Schema `LazyVerticalGridTileSchema`, serial name `LazyVerticalGrid`, package `grouping`. Fields: `tiles`, `columns`, `filterChildrenByTerm`, `contentPadding`, `verticalSpacing`, `horizontalSpacing`, `reverseLayout`, `userScrollEnabled`.

### `LazyVerticalGrid`  ·  source: Grid (foundation) · unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `columns` | `GridCells` | mapped | columns |
| `modifier` | `Modifier` | mapped | style |
| `state` | `LazyGridState` | not-serializable | hoisted state |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `reverseLayout` | `Boolean` | mapped | reverseLayout |
| `verticalArrangement` | `Arrangement.Vertical` | mapped | verticalSpacing |
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | horizontalSpacing |
| `flingBehavior` | `FlingBehavior` | not-serializable | fling behavior |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `overscrollEffect` | `OverscrollEffect?` | not-serializable | overscroll effect |
| `content` | `LazyGridScope.() -> Unit` | mapped | tiles |

## LazyHorizontalGrid

Schema `LazyHorizontalGridTileSchema`, serial name `LazyHorizontalGrid`, package `grouping`. Fields: `tiles`, `rows`, `filterChildrenByTerm`, `contentPadding`, `verticalSpacing`, `horizontalSpacing`, `reverseLayout`, `userScrollEnabled`.

### `LazyHorizontalGrid`  ·  source: Grid (foundation) · unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `rows` | `GridCells` | mapped | rows |
| `modifier` | `Modifier` | mapped | style |
| `state` | `LazyGridState` | not-serializable | hoisted state |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `reverseLayout` | `Boolean` | mapped | reverseLayout |
| `verticalArrangement` | `Arrangement.Vertical` | mapped | verticalSpacing |
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | horizontalSpacing |
| `flingBehavior` | `FlingBehavior` | not-serializable | fling behavior |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `overscrollEffect` | `OverscrollEffect?` | not-serializable | overscroll effect |
| `content` | `LazyGridScope.() -> Unit` | mapped | tiles |

## LazyVerticalStaggeredGrid

Schema `LazyVerticalStaggeredGridTileSchema`, serial name `LazyVerticalStaggeredGrid`, package `grouping`. Fields: `tiles`, `columns`, `filterChildrenByTerm`, `contentPadding`, `verticalSpacing`, `horizontalSpacing`, `reverseLayout`, `userScrollEnabled`.

### `LazyVerticalStaggeredGrid`  ·  source: StaggeredGrid (foundation) · unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `columns` | `StaggeredGridCells` | mapped | columns |
| `modifier` | `Modifier` | mapped | style |
| `state` | `LazyGridState` | not-serializable | hoisted state |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `reverseLayout` | `Boolean` | mapped | reverseLayout |
| `verticalItemSpacing` | `Dp` | mapped | verticalSpacing |
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | horizontalSpacing |
| `flingBehavior` | `FlingBehavior` | not-serializable | fling behavior |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `overscrollEffect` | `OverscrollEffect?` | not-serializable | overscroll effect |
| `content` | `LazyGridScope.() -> Unit` | mapped | tiles |

## LazyHorizontalStaggeredGrid

Schema `LazyHorizontalStaggeredGridTileSchema`, serial name `LazyHorizontalStaggeredGrid`, package `grouping`. Fields: `tiles`, `rows`, `filterChildrenByTerm`, `contentPadding`, `verticalSpacing`, `horizontalSpacing`, `reverseLayout`, `userScrollEnabled`.

### `LazyHorizontalStaggeredGrid`  ·  source: StaggeredGrid (foundation) · unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `rows` | `StaggeredGridCells` | mapped | rows |
| `modifier` | `Modifier` | mapped | style |
| `state` | `LazyGridState` | not-serializable | hoisted state |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `reverseLayout` | `Boolean` | mapped | reverseLayout |
| `verticalArrangement` | `Arrangement.Vertical` | mapped | verticalSpacing |
| `horizontalItemSpacing` | `Dp` | mapped | horizontalSpacing |
| `flingBehavior` | `FlingBehavior` | not-serializable | fling behavior |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `overscrollEffect` | `OverscrollEffect?` | not-serializable | overscroll effect |
| `content` | `LazyGridScope.() -> Unit` | mapped | tiles |

## HorizontalCenteredHeroCarousel

Schema `HorizontalCenteredHeroCarouselTileSchema`, serial name `HorizontalCenteredHeroCarousel`, package `grouping`. Fields: `tiles`, `maxItemWidth`, `itemSpacing`, `contentPadding`, `userScrollEnabled`, `minSmallItemWidth`, `maxSmallItemWidth`.

### `HorizontalCenteredHeroCarousel`  ·  source: Carousel.kt:242

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `CarouselState` | not-serializable | hoisted state |
| `modifier` | `Modifier` | mapped | style |
| `maxItemWidth` | `Dp` | mapped | maxItemWidth |
| `itemSpacing` | `Dp` | mapped | itemSpacing |
| `flingBehavior` | `TargetedFlingBehavior` | not-serializable | fling behavior |
| `userScrollEnabled` | `Boolean` | mapped | userScrollEnabled |
| `minSmallItemWidth` | `Dp` | mapped | minSmallItemWidth |
| `maxSmallItemWidth` | `Dp` | mapped | maxSmallItemWidth |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `content` | `@Composable CarouselItemScope.(itemIndex: Int) -> Unit` | mapped | tiles |

## DockedSearchBar

Schema `DockedSearchBarTileSchema`, serial name `DockedSearchBar`, package `search`. Fields: `query`, `placeholder`, `leadingIcon`, `trailingIcon`, `clearIconStyle`, `containerColor`, `dividerColor`, `tonalElevation`, `shadowElevation`, `suggestions`, `expanded`, `enabled`, `shape`.

### `DockedSearchBar`  ·  source: SearchBar.kt:1043

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `inputField` | `@Composable () -> Unit` | mapped | query, placeholder, leadingIcon, trailingIcon, clearIconStyle, enabled |
| `expanded` | `Boolean` | mapped | expanded |
| `onExpandedChange` | `(Boolean) -> Unit` | mapped | events (OnSearchBarExpand, OnSearchBarCollapse) |
| `modifier` | `Modifier` | mapped | style |
| `shape` | `Shape` | mapped | shape |
| `colors` | `SearchBarColors` | mapped | containerColor, dividerColor |
| `tonalElevation` | `Dp` | mapped | tonalElevation |
| `shadowElevation` | `Dp` | mapped | shadowElevation |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | suggestions |

### `InputField`  ·  source: SearchBar.kt:2087

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `textFieldState` | `TextFieldState` | mapped | query |
| `searchBarState` | `SearchBarState` | mapped | expanded |
| `onSearch` | `(String) -> Unit` | mapped | events (OnSearch) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `readOnly` | `Boolean` | missing | later change |
| `textStyle` | `TextStyle` | missing | later change |
| `placeholder` | `@Composable (() -> Unit)?` | mapped | placeholder |
| `leadingIcon` | `@Composable (() -> Unit)?` | mapped | leadingIcon |
| `trailingIcon` | `@Composable (() -> Unit)?` | mapped | trailingIcon |
| `prefix` | `@Composable (() -> Unit)?` | missing | later change |
| `suffix` | `@Composable (() -> Unit)?` | missing | later change |
| `inputTransformation` | `InputTransformation?` | not-serializable | input transformation |
| `outputTransformation` | `OutputTransformation?` | not-serializable | output transformation |
| `scrollState` | `ScrollState` | not-serializable | scroll state |
| `shape` | `Shape` | mapped | shape |
| `colors` | `TextFieldColors` | mapped | containerColor, dividerColor |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `keyboardOptions` | `KeyboardOptions` | missing | later change |
| `lineLimits` | `TextFieldLineLimits` | missing | later change |

## ExpandedFullScreenSearchBar

Schema `ExpandedFullScreenSearchBarTileSchema`, serial name `ExpandedFullScreenSearchBar`, package `search`. Fields: `query`, `placeholder`, `leadingIcon`, `trailingIcon`, `clearIconStyle`, `containerColor`, `dividerColor`, `tonalElevation`, `shadowElevation`, `suggestions`, `expanded`, `enabled`, `collapsedShape`, `dismissOnBackPress`, `dismissOnClickOutside`.

### `ExpandedFullScreenSearchBar`  ·  source: SearchBar.kt:613

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `SearchBarState` | mapped | expanded |
| `inputField` | `@Composable () -> Unit` | mapped | query, placeholder, leadingIcon, trailingIcon, clearIconStyle, enabled |
| `modifier` | `Modifier` | mapped | style |
| `collapsedShape` | `Shape` | mapped | collapsedShape |
| `colors` | `SearchBarColors` | mapped | containerColor, dividerColor |
| `tonalElevation` | `Dp` | mapped | tonalElevation |
| `shadowElevation` | `Dp` | mapped | shadowElevation |
| `windowInsets` | `@Composable () -> WindowInsets` | missing | later change |
| `properties` | `DialogProperties` | mapped | dismissOnBackPress, dismissOnClickOutside |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | suggestions |

### `SearchBar`  ·  source: SearchBar.kt:259

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `state` | `SearchBarState` | mapped | expanded |
| `inputField` | `@Composable () -> Unit` | mapped | query, placeholder, leadingIcon, trailingIcon, clearIconStyle, enabled |
| `modifier` | `Modifier` | mapped | style |
| `shape` | `Shape` | mapped | collapsedShape |
| `colors` | `SearchBarColors` | mapped | containerColor, dividerColor |
| `tonalElevation` | `Dp` | mapped | tonalElevation |
| `shadowElevation` | `Dp` | mapped | shadowElevation |

### `InputField`  ·  source: SearchBar.kt:2087

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `textFieldState` | `TextFieldState` | mapped | query |
| `searchBarState` | `SearchBarState` | mapped | expanded |
| `onSearch` | `(String) -> Unit` | mapped | events (OnSearch) |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | enabled |
| `readOnly` | `Boolean` | missing | later change |
| `textStyle` | `TextStyle` | missing | later change |
| `placeholder` | `@Composable (() -> Unit)?` | mapped | placeholder |
| `leadingIcon` | `@Composable (() -> Unit)?` | mapped | leadingIcon |
| `trailingIcon` | `@Composable (() -> Unit)?` | mapped | trailingIcon |
| `prefix` | `@Composable (() -> Unit)?` | missing | later change |
| `suffix` | `@Composable (() -> Unit)?` | missing | later change |
| `inputTransformation` | `InputTransformation?` | not-serializable | input transformation |
| `outputTransformation` | `OutputTransformation?` | not-serializable | output transformation |
| `scrollState` | `ScrollState` | not-serializable | scroll state |
| `shape` | `Shape` | mapped | collapsedShape |
| `colors` | `TextFieldColors` | mapped | containerColor, dividerColor |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `keyboardOptions` | `KeyboardOptions` | missing | later change |
| `lineLimits` | `TextFieldLineLimits` | missing | later change |

## NavigationDrawerItem

Schema `NavigationDrawerItemTileSchema`, serial name `NavigationDrawerItem`, package `navigation`. Fields: `label`, `selected`, `icon`, `badge`, `shape`, `colors`. `screenId` and `navigatorId` are Mosaic navigation bindings that choose `selected` from the navigator's top screen; Compose has no counterpart, so no row changes.

### `NavigationDrawerItem`  ·  source: NavigationDrawer.kt:1122

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `label` | `@Composable () -> Unit` | mapped | label |
| `selected` | `Boolean` | mapped | selected |
| `onClick` | `() -> Unit` | mapped | events (OnClick) |
| `modifier` | `Modifier` | mapped | style |
| `icon` | `(@Composable () -> Unit)?` | mapped | icon |
| `badge` | `(@Composable () -> Unit)?` | mapped | badge |
| `shape` | `Shape` | mapped | shape |
| `colors` | `NavigationDrawerItemColors` | mapped | colors |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## ModalNavigationDrawer

Schema `ModalNavigationDrawerTileSchema`, serial name `ModalNavigationDrawer`, package `navigation`. Fields: `drawerContent`, `content`, `opened`, `gesturesEnabled`, `scrimColor`, `drawerShape`, `drawerContainerColor`, `drawerContentColor`, `drawerTonalElevation`.

### `ModalNavigationDrawer`  ·  source: NavigationDrawer.kt:334

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `drawerContent` | `@Composable () -> Unit` | mapped | drawerContent |
| `modifier` | `Modifier` | mapped | style |
| `drawerState` | `DrawerState` | mapped | opened |
| `gesturesEnabled` | `Boolean` | mapped | gesturesEnabled |
| `scrimColor` | `Color` | mapped | scrimColor |
| `content` | `@Composable () -> Unit` | mapped | content |

### `ModalDrawerSheet`  ·  source: NavigationDrawer.kt:644

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `drawerShape` | `Shape` | mapped | drawerShape |
| `drawerContainerColor` | `Color` | mapped | drawerContainerColor |
| `drawerContentColor` | `Color` | mapped | drawerContentColor |
| `drawerTonalElevation` | `Dp` | mapped | drawerTonalElevation |
| `windowInsets` | `WindowInsets` | missing | later change |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | content |

## DismissibleNavigationDrawer

Schema `DismissibleNavigationDrawerTileSchema`, serial name `DismissibleNavigationDrawer`, package `navigation`. Fields: `drawerContent`, `content`, `opened`, `gesturesEnabled`, `drawerShape`, `drawerContainerColor`, `drawerContentColor`, `drawerTonalElevation`.

### `DismissibleNavigationDrawer`  ·  source: NavigationDrawer.kt:488

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `drawerContent` | `@Composable () -> Unit` | mapped | drawerContent |
| `modifier` | `Modifier` | mapped | style |
| `drawerState` | `DrawerState` | mapped | opened |
| `gesturesEnabled` | `Boolean` | mapped | gesturesEnabled |
| `content` | `@Composable () -> Unit` | mapped | content |

### `DismissibleDrawerSheet`  ·  source: NavigationDrawer.kt:733

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `drawerShape` | `Shape` | mapped | drawerShape |
| `drawerContainerColor` | `Color` | mapped | drawerContainerColor |
| `drawerContentColor` | `Color` | mapped | drawerContentColor |
| `drawerTonalElevation` | `Dp` | mapped | drawerTonalElevation |
| `windowInsets` | `WindowInsets` | missing | later change |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | content |

## PermanentNavigationDrawer

Schema `PermanentNavigationDrawerTileSchema`, serial name `PermanentNavigationDrawer`, package `navigation`. Fields: `drawerContent`, `content`, `drawerShape`, `drawerContainerColor`, `drawerContentColor`, `drawerTonalElevation`.

### `PermanentNavigationDrawer`  ·  source: NavigationDrawer.kt:612

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `drawerContent` | `@Composable () -> Unit` | mapped | drawerContent |
| `modifier` | `Modifier` | mapped | style |
| `content` | `@Composable () -> Unit` | mapped | content |

### `PermanentDrawerSheet`  ·  source: NavigationDrawer.kt:818

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `drawerShape` | `Shape` | mapped | drawerShape |
| `drawerContainerColor` | `Color` | mapped | drawerContainerColor |
| `drawerContentColor` | `Color` | mapped | drawerContentColor |
| `drawerTonalElevation` | `Dp` | mapped | drawerTonalElevation |
| `windowInsets` | `WindowInsets` | missing | later change |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | content |

## ShortNavigationBar

Schema `ShortNavigationBarTileSchema`, serial name `ShortNavigationBar`, package `navigation`. Fields: `items`, `selectedItemId`, `containerColor`, `contentColor`, `containerInsets`, `arrangement`, `iconPosition`, `itemColors`. Item `screenId` and `navigatorId` are Mosaic navigation bindings that choose the highlighted item from the navigator's top screen; Compose has no counterpart, so no row changes.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `ShortNavigationBar`  ·  source: ShortNavigationBar.kt:96

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `windowInsets` | `WindowInsets` | mapped | containerInsets |
| `arrangement` | `ShortNavigationBarArrangement` | mapped | arrangement |
| `content` | `@Composable () -> Unit` | mapped | items |

### `ShortNavigationBarItem`  ·  source: ShortNavigationBar.kt:212

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selected` | `Boolean` | mapped | selectedItemId |
| `onClick` | `() -> Unit` | mapped | events (OnNavigationBarItemClick) |
| `icon` | `@Composable () -> Unit` | mapped | item icon, selectedIcon, badgeText |
| `label` | `@Composable (() -> Unit)?` | mapped | item label |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | item enabled |
| `iconPosition` | `NavigationItemIconPosition` | mapped | iconPosition |
| `colors` | `NavigationItemColors` | mapped | itemColors (`NavigationItemColorsSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |

## WideNavigationRail

Schema `WideNavigationRailTileSchema`, serial name `WideNavigationRail`, package `navigation`. Fields: `items`, `selectedItemId`, `expanded`, `header`, `shape`, `colors`, `itemColors`, `containerInsets`, `arrangement`, `contentPadding`, `iconPosition`. Item `screenId` and `navigatorId` are Mosaic navigation bindings that choose the highlighted item from the navigator's top screen; Compose has no counterpart, so no row changes.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `WideNavigationRail`  ·  source: WideNavigationRail.kt:163

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `state` | `WideNavigationRailState` | mapped | expanded |
| `shape` | `Shape` | mapped | shape |
| `colors` | `WideNavigationRailColors` | mapped | colors (`WideNavigationRailColorsSchema`) / itemColors (`NavigationItemColorsSchema`) |
| `header` | `@Composable (() -> Unit)?` | mapped | header |
| `windowInsets` | `WindowInsets` | mapped | containerInsets |
| `arrangement` | `Arrangement.Vertical` | mapped | arrangement |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `content` | `@Composable () -> Unit` | mapped | items |

### `WideNavigationRailItem`  ·  source: WideNavigationRail.kt:842

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `selected` | `Boolean` | mapped | selectedItemId |
| `onClick` | `() -> Unit` | mapped | events (OnNavigationRailItemClick) |
| `icon` | `@Composable () -> Unit` | mapped | item icon, selectedIcon, badgeText |
| `label` | `@Composable (() -> Unit)?` | mapped | item label |
| `railExpanded` | `Boolean` | mapped | expanded |
| `modifier` | `Modifier` | mapped | style |
| `enabled` | `Boolean` | mapped | item enabled |
| `iconPosition` | `NavigationItemIconPosition` | mapped | iconPosition |
| `colors` | `NavigationItemColors` | mapped | colors (`WideNavigationRailColorsSchema`) / itemColors (`NavigationItemColorsSchema`) |
| `interactionSource` | `MutableInteractionSource?` | not-serializable | interaction source |
| `indicatorPadding` | `PaddingValues` | missing | later change |

## FlexibleBottomAppBar

Schema `FlexibleBottomAppBarTileSchema`, serial name `FlexibleBottomAppBar`, package `app_bars`. Fields: `content`, `containerColor`, `contentColor`, `contentPadding`, `horizontalArrangement`, `expandedHeight`, `containerInsets`.

Experimental: `@ExperimentalMaterial3ExpressiveApi`; the API can change with the Material 3 version.

### `FlexibleBottomAppBar`  ·  source: AppBar.kt:1248

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style |
| `containerColor` | `Color` | mapped | containerColor |
| `contentColor` | `Color` | mapped | contentColor |
| `contentPadding` | `PaddingValues` | mapped | contentPadding |
| `horizontalArrangement` | `Arrangement.Horizontal` | mapped | horizontalArrangement |
| `expandedHeight` | `Dp` | mapped | expandedHeight |
| `windowInsets` | `WindowInsets` | mapped | containerInsets |
| `scrollBehavior` | `BottomAppBarScrollBehavior?` | missing | later change |
| `content` | `@Composable RowScope.() -> Unit` | mapped | content |

## AnimatedTransform

Schema `AnimatedTransformTileSchema`, serial name `AnimatedTransform`, package `animation`. Fields: `from`, `to`, `keyframes`, `spec`, `iterations`, `direction`, `delayMillis`, `autoPlay`, `transformOriginX`, `transformOriginY`, `tiles`.

The progress is driven by the client's own `AnimationController` (Compose's `animate`, one iteration from 0 to 1, with pause, resume, seek, iterations and direction); the drawn values come from `resolveTransform`, which interpolates the `from`, `keyframes` and `to` sets, and are applied in the draw phase of `Modifier.graphicsLayer`. Translation is multiplied by the density, so the schema value is dp.

### `Box`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `modifier` | `Modifier` | mapped | style (after the graphics layer) |
| `contentAlignment` | `Alignment` | missing | not carried: the children sit at the top start, as in a `Box` with no alignment |
| `content` | `@Composable BoxScope.() -> Unit` | mapped | tiles (`LocalBoxScope` is published) |

### `Modifier.graphicsLayer`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `alpha` | `Float` | mapped | from, to, keyframes (`alpha`, clamped to 0..1) |
| `rotationX` | `Float` | mapped | `rotationX` |
| `rotationY` | `Float` | mapped | `rotationY` |
| `rotationZ` | `Float` | mapped | `rotationZ` |
| `scaleX` | `Float` | mapped | `scaleX` |
| `scaleY` | `Float` | mapped | `scaleY` |
| `translationX` | `Float` | mapped | `translationX` (dp, multiplied by the density) |
| `translationY` | `Float` | mapped | `translationY` (dp, multiplied by the density) |
| `transformOrigin` | `TransformOrigin` | mapped | transformOriginX, transformOriginY |
| `cameraDistance` | `Float` | missing | not carried: rotation on X and Y uses the default camera distance |
| `shadowElevation` | `Float` | missing | not carried: the style's `shadow` applies to the whole tile, not to the animated layer |
| `shape` | `Shape` | missing | not carried: the style's `clip` applies to the whole tile |
| `clip` | `Boolean` | missing | not carried, same as `shape` |
| `ambientShadowColor` | `Color` | missing | not carried, same as `shadowElevation` |
| `spotShadowColor` | `Color` | missing | not carried, same as `shadowElevation` |
| `compositingStrategy` | `CompositingStrategy` | missing | not carried: the default strategy is used |
| `renderEffect` | `RenderEffect?` | not-serializable | platform object; the style's `blur` covers the blur case |

## AnimatedVisibility

Schema `AnimatedVisibilityTileSchema`, serial name `AnimatedVisibility`, package `animation`. Fields: `visible`, `enter`, `exit`, `animateSize`, `tiles`.

The tile renders its own `Box` carrying `style`, `visibility` and `events`, with the Compose `AnimatedVisibility` inside it driven by a `MutableTransitionState` (so a tile first composed visible does not run `enter`). `animateSize` adds `expandVertically` to `enter` and `shrinkVertically` to `exit` with the given spec anchored to the top, clipping the content to the animated height, unless the list already holds an `ExpandIn`/`ShrinkOut`.

### `AnimatedVisibility`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `visibleState` | `MutableTransitionState<Boolean>` | mapped | visible (seeded from the schema; `PlayAnimation` and `reverse` change it) |
| `modifier` | `Modifier` | mapped | style, on the surrounding `Box` |
| `enter` | `EnterTransition` | mapped | enter (the list combined with `+`, plus `expandVertically` when `animateSize` is set) |
| `exit` | `ExitTransition` | mapped | exit (the list combined with `+`, plus `shrinkVertically` when `animateSize` is set) |
| `label` | `String` | not-serializable | tooling label, no visible effect |
| `content` | `@Composable AnimatedVisibilityScope.() -> Unit` | mapped | tiles (the scope is not exposed to children) |

## AnimatedContent

Schema `AnimatedContentTileSchema`, serial name `AnimatedContent`, package `animation`. Fields: `currentKey`, `contents`, `transition`, `animateSize`.

The tile renders its own `Box` carrying `style`, `visibility` and `events`, and inside it `Transition<String>.AnimatedContent` over a `MutableTransitionState` of `currentKey`. The content size animation is off (`using(null)`) unless `animateSize` is set, which passes a `SizeTransform` with that spec (clipped to the animated size).

### `Transition.AnimatedContent`  ·  source: unverified

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `targetState` (the `Transition` receiver) | `Transition<S>` | mapped | currentKey |
| `modifier` | `Modifier` | mapped | style, on the surrounding `Box` |
| `transitionSpec` | `AnimatedContentTransitionScope<S>.() -> ContentTransform` | mapped | transition (`enter` + `exit` through `togetherWith`) |
| `contentAlignment` | `Alignment` | missing | not carried: the default alignment is used |
| `label` | `String` | not-serializable | tooling label, no visible effect |
| `contentKey` | `(S) -> Any?` | missing | not carried: the key string itself is the identity |
| `content` | `@Composable AnimatedContentScope.(S) -> Unit` | mapped | contents (the entry whose key equals the state) |
| `ContentTransform.sizeTransform` | `SizeTransform?` | mapped | animateSize (a `SizeTransform` with that spec, clipped to the animated size; `null` when the field is absent) |

## NestedNavigationGraph

Schema `NestedNavigationGraphTileSchema`, serial name `NestedNavigationGraph`, package `navigation`. Fields: `navigatorId`, `entries`, `startEntryId`, `defaultTransition`, `defaultPopTransition`, `defaultPredictivePopTransition`.

Mosaic-only: nested Navigation 3 graph.

## SystemBroadcastListener

Schema `SystemBroadcastListenerTileSchema`, serial name `SystemBroadcastListener`, package `system`. Fields: `tiles`.

Mosaic-only: listens to system broadcasts; renders a `Box` for its `tiles`.

## Screen overlays

Renderer `ScreenTileRenderer` (internal).

Not tiles: `ScreenTileRenderer` composes these overlays and the Display*/Dismiss* events drive them. Counts below are not part of the 89 tiles.

### `BasicAlertDialog`  ·  source: AlertDialog.kt:139

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onDismissRequest` | `() -> Unit` | mapped | events (Dismiss* events) |
| `modifier` | `Modifier` | mapped | style |
| `properties` | `DialogProperties` | mapped | isCancellable, usePlatformDefaultWidth (the secure-surface policy flags are not carried) |
| `content` | `@Composable () -> Unit` | mapped | tiles carried by the Display* event |

### `ModalBottomSheet`  ·  source: ModalBottomSheet.kt:96

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `onDismissRequest` | `() -> Unit` | mapped | events (Dismiss* events) |
| `modifier` | `Modifier` | mapped | style |
| `sheetState` | `SheetState` | not-serializable | hoisted state |
| `sheetMaxWidth` | `Dp` | mapped | appearance.maxWidth |
| `sheetGesturesEnabled` | `Boolean` | mapped | isCancellable |
| `shape` | `Shape` | mapped | appearance.shape |
| `containerColor` | `Color` | mapped | appearance.containerColor |
| `contentColor` | `Color` | mapped | appearance.contentColor |
| `tonalElevation` | `Dp` | mapped | appearance.tonalElevation |
| `scrimColor` | `Color` | mapped | appearance.scrimColor |
| `dragHandle` | `@Composable (() -> Unit)?` | mapped | appearance.dragHandle |
| `contentWindowInsets` | `@Composable () -> WindowInsets` | missing | not carried: left for a later change |
| `properties` | `ModalBottomSheetProperties` | mapped | isCancellable (dismiss on back and on a tap outside) |
| `content` | `@Composable ColumnScope.() -> Unit` | mapped | tiles carried by the Display* event |

### `ModalNavigationDrawer`  ·  source: NavigationDrawer.kt:333

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `drawerContent` | `@Composable () -> Unit` | mapped | tiles carried by the DisplayNavigationDrawer event |
| `modifier` | `Modifier` | mapped | style |
| `drawerState` | `DrawerState` | not-serializable | hoisted state |
| `gesturesEnabled` | `Boolean` | missing | not carried: the drawer travels through the Screen model chain and waits for the `NavigationDrawer` tile (front B) |
| `scrimColor` | `Color` | missing | not carried: same reason as `gesturesEnabled` |
| `content` | `@Composable () -> Unit` | mapped | tiles carried by the Display* event |

### `SnackbarHost`  ·  source: SnackbarHost.kt:216

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `hostState` | `SnackbarHostState` | not-serializable | hoisted state |
| `modifier` | `Modifier` | mapped | style |
| `snackbar` | `@Composable (SnackbarData) -> Unit` | mapped | DisplaySnackbar.appearance (the per-snackbar Snackbar parameters: colors and shape) |

## Child modifiers

Modifiers a tile's `style` applies to itself that exist only in the scope of its direct parent. They are resolved in `Modifier.position()` from the scope the parent provides (`LocalBoxScope`, `LocalColumnScope`, `LocalRowScope`), and ignored silently when the parent does not provide it.

| Parameter | Type | Status | Carried by / planned change |
|---|---|---|---|
| `Modifier.align` (`BoxScope`) | `Alignment` | mapped | `style.align` with `AlignmentSchema.TwoDimensional` |
| `Modifier.align` (`ColumnScope`) | `Alignment.Horizontal` | mapped | `style.align` with `AlignmentSchema.Horizontal` |
| `Modifier.align` (`RowScope`) | `Alignment.Vertical` | mapped | `style.align` with `AlignmentSchema.Vertical` |
| `Modifier.matchParentSize` (`BoxScope`) | none | mapped | `style.matchParentSize` (a flag: both axes at once, replaces `size`) |

## Non-serializable parameter catalog

| Category | Decision |
|---|---|
| interaction source | Not mapped. `interactionSource` is a runtime stream of press, hover and focus interactions owned by the renderer; Material derives the visual states from it. A server cannot own it. |
| hoisted state | Not mapped. `*State` objects (`LazyListState`, `PagerState`, `CarouselState`, `DatePickerState`, `TimePickerState`, `DrawerState`, `SheetState`, `TooltipState`, `ScrollState`) are created and remembered by the renderer or holder. Where a screen needs a value from one (a selected date, a refreshing flag), the tile exposes it through a schema field, a trigger or a data event. |
| custom behavior object | Not mapped. `FlingBehavior`, `OverscrollEffect`, `NestedScrollConnection` and `SnapPosition` are behavior objects, not data. Where Compose offers a finite set (for example snap positions), the owning `parity-*` change may add an enum, decided per tile. |
| lambda with non-serializable argument | Not mapped. Callbacks such as `onTextLayout` receive objects that cannot be encoded (`TextLayoutResult`). |
| runtime object | Not mapped. `FocusRequester` is a handle to a focus target and `ImageLoader` is the image loading engine, both created and owned by the client; a server cannot hold them. |
| predicate object | Not mapped. `SelectableDates` (`isSelectableDate`, `isSelectableYear`) is a pair of functions, not data. A serializable restriction such as `yearRange` is carried instead; a minimum and maximum date is not. |
| key lambda | Not mapped. `key` and `contentType` lambdas are replaced by the tile `id` Mosaic already requires on every child. |

Parameters that are not in this catalog and not `mapped` are `missing`. Their treatment follows these standing rules:

- `modifier` maps to `style` (`StyleSchema`) on every tile.
- Interaction callbacks (`onClick`, `onValueChange`, `onDismissRequest`, ...) map to Mosaic triggers fired through `events`. A callback is `mapped` when the tile fires a trigger for it and `missing` when that trigger does not exist yet.
- Composable slots (`content`, `label`, `icon`, `actions`, ...) map to child tiles (`tiles`), text and icon schemas, or named tile fields.
- `Painter`, `ImageVector` and `ImageBitmap` map to `IconSchema`, `resourceName` or `model`.
- `Color`, `Shape`, `Dp`, `PaddingValues`, `BorderStroke`, `WindowInsets` and the `*Colors`/`*Elevation` types are serializable and are `missing` until the owning change adds them with `ColorSchema`, `ShapeSchema`, `ElevationSchema`, `PaddingSchema`, `BorderSchema` and `WindowInsetsSchema`.

## Expressive and experimental surface

Overloads of composables the tiles already use that take Expressive types (marked `ExperimentalMaterial3ExpressiveApi`). All of them are `missing` and are scheduled with their tile; none is built in this change.

| Composable | Extra parameters on the Expressive overload |
|---|---|
| `Button` | `shapes` |
| `ElevatedButton` | `shapes` |
| `FilledTonalButton` | `shapes` |
| `OutlinedButton` | `shapes` |
| `TextButton` | `shapes` |
| `IconButton` | `shapes` |
| `FilledIconButton` | `shapes` |
| `FilledTonalIconButton` | `shapes` |
| `OutlinedIconButton` | `shapes` |
| `FilterChip` | `shapes` |
| `ElevatedFilterChip` | `shapes` |
| `InputChip` | `shapes` |
| `TimePicker` | `shapes` |
| `DropdownMenuItem` | `checked`, `checkedLeadingIcon`, `horizontalArrangement`, `onCheckedChange`, `selected`, `selectedLeadingIcon`, `shapes`, `supportingText` |

Expressive components with no tile (see the next section): `HorizontalFloatingToolbar`, `VerticalFloatingToolbar`. The other expressive components now have a tile; their sections above mark the experimental API.

## Material 3 components without a tile

What is left of front B after `parity-front-b-rest`. The list is a fact sheet, not a decision. `Params` is the parameter count of the first non-deprecated overload. `AlertDialog`, `ModalBottomSheet` and `BottomSheetScaffold` are not tiles on purpose: the `Display*` events open the dialog and the sheets (see the screen overlays section). `Scaffold` is not built: the screen already composes the app bars, the content and the overlays. `SecureTextField` stays pending, and `SearchBar` is the tile that already exists.

| Composable | Source | Params | Experimental |
|---|---|---|---|
| `VerticalSlider` | Slider.kt:442 | 8 | yes |
| `SecureTextField` | SecureTextField.kt:126 | 23 | yes |
| `AlertDialog` | AlertDialog.kt:95 | 14 | no |
| `ModalBottomSheet` | ModalBottomSheet.kt:96 | 14 | no |
| `BottomSheetScaffold` | BottomSheetScaffold.kt:116 | 17 | no |
| `Scaffold` | Scaffold.kt:86 | 10 | no |
| `SearchBar` | SearchBar.kt:258 | 7 | no |
| `HorizontalFloatingToolbar` | FloatingToolbar.kt:172 | 11 | no |
| `VerticalFloatingToolbar` | FloatingToolbar.kt:403 | 11 | no |
| `RichTooltip` | Tooltip.kt:423 | 10 | no |
| `SwipeToDismissBox` | SwipeToDismissBox.kt:304 | 8 | no |
| `LeadingIconTab` | Tab.kt:154 | 9 | no |
| `DropdownMenuGroup` | Menu.kt:305 | 9 | no |
| `Snackbar` | Snackbar.kt:99 | 10 | yes |
| `AppBarRow` | AppBarRow.kt:50 | 4 | no |
| `AppBarColumn` | AppBarColumn.kt:48 | 4 | no |

Not in this Material 3 version: `ConnectedButtonGroup`, `NavigationSuiteScaffold`, and the vertical carousels (`VerticalMultiBrowseCarousel`, `VerticalUncontainedCarousel`, `VerticalCenteredHeroCarousel`).

`Spacer` has no tile on purpose: an empty `Box` with `size(...)` or a weight is already a spacer in Mosaic.

Foundation composables with no tile (sources not read): `Canvas`, `BoxWithConstraints`, `ConstraintLayout`, `AnimatedVisibility`, `Crossfade`, `AnimatedContent`, `ContextualFlowRow`, `BasicTextField`.

## `MaterialTheme` concepts Mosaic does not have yet

`MaterialTheme(colorScheme, shapes, typography, motionScheme)` in this version. What the schemas can express today against it:

| Theme part | Mosaic today | Gap | Planned |
|---|---|---|---|
| `colorScheme` | `ColorSchema.Theme` with 35 roles | the 12 fixed roles and `surfaceTint` | this change (`color-schema`) |
| `shapes` | `ShapeSchema` circle, rectangle, rounded corners in dp | cut corners, percent corners, theme tokens (`extraSmall` to `extraExtraLarge`) | this change (`shape-schema`) |
| elevation levels | none; tonal and shadow elevation are loose dp or absent | Material levels 0 to 5 (0, 1, 3, 6, 8, 12 dp, from `ElevationTokens`) | this change (`ElevationSchema`) |
| `typography` | `TypographySchema` with the 15 standard styles | the 15 Expressive `*Emphasized` styles | candidate, not scheduled |
| `motionScheme` | none | spatial and effects specs (default, fast, slow) used by Expressive components | candidate, not scheduled; relates to the `AnimatedTile` roadmap item |
| `MaterialExpressiveTheme` | none | the Expressive theme entry point | candidate, not scheduled |

## Schemas ready to be wired into tiles

Created by `parity-foundations`; a `parity-*` change adds the field to the tile and flips its matrix rows to `mapped`. Colors resolve with `schema.resolve(base)` over the variant's default; elevations with the per-variant `resolve*()` functions (client, `extensions`). Plain `Color`, `Dp` and `Shape` parameters use `ColorSchema`, `ElevationSchema` and `ShapeSchema` directly.

| Compose type | Schema | Used by (planned) | Notes |
|---|---|---|---|
| `ButtonColors` | `ButtonColorsSchema` | Button | one schema for the five variants |
| `IconButtonColors` | `IconButtonColorsSchema` | IconButton | toggle colors are a separate Compose type, not created |
| `ChipColors` | `ChipColorsSchema` | AssistChip, SuggestionChip | |
| `SelectableChipColors` | `FilterChipColorsSchema` | FilterChip | `iconColor` paints both icons, as `filterChipColors` does |
| `SelectableChipColors` | `InputChipColorsSchema` | InputChip | leading and trailing icon colors separate |
| `CardColors` | `CardColorsSchema` | Card | |
| `CheckboxColors` | `CheckboxColorsSchema` | Checkbox | |
| `SwitchColors` | `SwitchColorsSchema` | Switch | |
| `SliderColors` | `SliderColorsSchema` | Slider, RangeSlider | |
| `RadioButtonColors` | `RadioButtonColorsSchema` | RadioButton | |
| `TextFieldColors` | `TextFieldColorsSchema` | TextField, anchor of DropdownList, DatePicker, TimePicker | `*IndicatorColor` paint the border on the outlined kind; nested `TextSelectionColorsSchema` |
| `DatePickerColors` | `DatePickerColorsSchema` | DatePicker | nested `TextFieldColorsSchema` for the date field |
| `TimePickerColors` | `TimePickerColorsSchema` | TimePicker | |
| `MenuItemColors` | `MenuItemColorsSchema` | Menu, DropdownList | public factory takes six colors; the selected-state colors are not parameters of `itemColors` |
| `NavigationBarItemColors` | `NavigationBarItemColorsSchema` | NavigationBar | `indicatorColor` is the type's `selectedIndicatorColor` |
| `NavigationRailItemColors` | `NavigationRailItemColorsSchema` | NavigationRail | same |
| `WideNavigationRailColors` | `WideNavigationRailColorsSchema` | NavigationRail (modal wide rail) | experimental |
| `TopAppBarColors` | `TopAppBarColorsSchema` | TopAppBar | |
| `ListItemColors` | `ListItemColorsSchema` | ListItem, SegmentedListItem | 24 colors in four states; experimental form; the segmented default comes from `segmentedColors()` |
| `ListItemShapes` | `ListItemShapesSchema` | ListItem (interactive forms), SegmentedListItem | experimental |
| `ListItemElevation` | `ListItemElevationSchema` | ListItem (interactive forms), SegmentedListItem | experimental |
| `BorderStroke` | `BorderStrokeSchema` | every component `border` parameter (Button, OutlinedIconButton, chips, cards, menus, ...) | color and thickness only; the shape is the component's; not `BorderSchema` (`style.border`) |
| `ButtonElevation` | `ButtonElevationSchema` | Button | `resolveFilled`, `resolveElevated`, `resolveFilledTonal`, `resolveFlat` |
| `ChipElevation` | `ChipElevationSchema` | AssistChip, SuggestionChip | four recipes |
| `SelectableChipElevation` | `SelectableChipElevationSchema` | FilterChip, InputChip | `resolveFilter`, `resolveElevatedFilter`, `resolveInput` |
| `CardElevation` | `CardElevationSchema` | Card | `resolveFilled`, `resolveElevated`, `resolveOutlined` |
| `FloatingActionButtonElevation` | `FloatingActionButtonElevationSchema` | FloatingActionButton | |

Also available: `ShapeSchema` cut-corner, percent and theme variants, and `ColorSchema.Theme` with the fixed roles, `surfaceTint` and `alpha`.

