---
name: mosaic-server
description: |
  Use when writing backend Kotlin DSL code with the Mosaic SDUI framework. Covers: Screen,
  tiles, events, triggers, event chaining, data flow, broadcasts, network requests,
  reusable compositions, and all builder utilities. Trigger whenever the task involves
  building screens, composing tiles, defining event flows, wiring triggers, using
  SendNetworkRequest, handling data sources, creating compositions, or any Mosaic
  server-side (mosaic-server) work.
---

# Mosaic SDUI — Backend DSL Reference

## 1. What is Mosaic

Mosaic is a Server-Driven UI (SDUI) framework for Kotlin Multiplatform. The **server** describes the UI as a tree of typed Kotlin data classes (`TileSchema`, `EventSchema`) and serializes them to JSON. The **client** (Android, iOS, Web, Desktop) deserializes the JSON and renders it via Compose — it has **zero business logic**. All logic, event wiring, and conditional behavior lives in the server DSL.

The server DSL is the only thing you write as a backend developer. Never import client-side types.

For the conceptual "why" behind the framework (module split, mechanisms that make it work), see the `mosaic` skill. For the exhaustive field-by-field reference of every tile/event — full parameter tables, DSL snippets, triggers fired, behavioral notes, for all 89 tiles and 74 events — see `references/tiles.md` and `references/events.md`, bundled alongside this file. This skill teaches the *patterns*; those two files are the *dictionary*.

---

## 2. Essential Imports

```kotlin
// Core package root
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.extensions.randomId

// Screen builder
import dev.catbit.mosaic.server.builder.screen.Screen    // top-level fun Screen(...)
import dev.catbit.mosaic.server.builder.graph.Graph       // top-level fun Graph(...)

// Color
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColor*  // all theme color helpers

// Icon
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.icon.outlinedIcon
import dev.catbit.mosaic.server.builder.icon.roundedIcon

// Placement
import dev.catbit.mosaic.server.builder.placement.align*
import dev.catbit.mosaic.server.builder.placement.arrange*

// Typography
import dev.catbit.mosaic.server.builder.typography.typography*

// Data sources and access modes
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.screenSegmentedData
import dev.catbit.mosaic.server.builder.data.screenNavigationData
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.data.segmentedDataBase
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.batchAccessMode

// Tile builders (examples; full list in references/tiles.md)
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.builders.text.RichText
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField

// Event builders (examples; full list in references/events.md)
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.TransformData
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.event.RunEvents
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.event.builders.system.BroadcastToSystem

// Scopes (used in extension functions for compositions)
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope

// HTTP — the type for composition signatures; values via httpGet(), httpPost(), ...
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.server.builder.event.builders.networking.*
```

---

## 3. Builder Utilities

> **CRITICAL RULE — Always use utility functions. Never use raw schema types or enum values directly.**
>
> ✅ `filledButton()` ✅ `color("#FF5722")` ✅ `typographyTitleMedium()` ✅ `alignHorizontallyToCenter()`
> ❌ `ButtonTileSchema.Type.FILLED` ❌ `ColorSchema.Hex("FF5722")` ❌ `TypographySchema.TITLE_MEDIUM`
>
> Every builder subpackage exposes top-level helper functions for this exact purpose. All helpers below are importable via the wildcard `import dev.catbit.mosaic.server.builder.<subpackage>.*`.

### Color (`dev.catbit.mosaic.server.builder.color`)

```kotlin
color("#FF5722")                         // hex (AARRGGBB or RRGGBB)
color(r = 1f, g = 0.3f, b = 0f)        // RGBA floats (0.0–1.0), alpha defaults to 1f
color(themeColorPrimary())              // Material3 theme token
color(themeColorOnSurface(), alpha = 0.38f)  // theme token with alpha (0.0–1.0, clamped); omitted alpha = role unchanged

// All theme color helpers:
themeColorPrimary()           themeColorOnPrimary()
themeColorPrimaryContainer()  themeColorOnPrimaryContainer()
themeColorSecondary()         themeColorOnSecondary()
themeColorSecondaryContainer() themeColorOnSecondaryContainer()
themeColorTertiary()          themeColorOnTertiary()
themeColorTertiaryContainer() themeColorOnTertiaryContainer()
themeColorError()             themeColorOnError()
themeColorErrorContainer()    themeColorOnErrorContainer()
themeColorBackground()        themeColorOnBackground()
themeColorSurface()           themeColorOnSurface()
themeColorSurfaceVariant()    themeColorOnSurfaceVariant()
themeColorOutline()           themeColorOutlineVariant()
themeColorScrim()
themeColorInverseSurface()    themeColorInverseOnSurface()    themeColorInversePrimary()
themeColorSurfaceDim()        themeColorSurfaceBright()
themeColorSurfaceContainerLowest()  themeColorSurfaceContainerLow()
themeColorSurfaceContainer()        themeColorSurfaceContainerHigh()
themeColorSurfaceContainerHighest()
themeColorSurfaceTint()
themeColorPrimaryFixed()      themeColorPrimaryFixedDim()
themeColorOnPrimaryFixed()    themeColorOnPrimaryFixedVariant()
themeColorSecondaryFixed()    themeColorSecondaryFixedDim()
themeColorOnSecondaryFixed()  themeColorOnSecondaryFixedVariant()
themeColorTertiaryFixed()     themeColorTertiaryFixedDim()
themeColorOnTertiaryFixed()   themeColorOnTertiaryFixedVariant()
```

The fixed roles keep the same value in light and dark theme. `SetTheme` can override them like any other role.

> Theme roles `surfaceTint` and the twelve fixed roles, and the `alpha` on a theme color, arrived in 2.0.0. A client older than 2.0.0 fails to decode a screen that uses one of the new roles, and silently ignores `alpha`. Gate their use on the client version (the version endpoint) while older clients are still in the field.

### Component appearance (`dev.catbit.mosaic.server.builder.style`)

Building blocks for the `colors` and `elevation` parameters of Material 3 components. Every parameter is optional: one left out keeps the Compose default of that component and variant, so only what you set changes. Colors take any `ColorSchema` (`color(...)`); elevations take an `ElevationSchema`.

```kotlin
// Border of a component (the BorderStroke parameter): color + thickness, drawn along the component's own shape
borderStroke(color = color(themeColorOutline()), thickness = 2)

// Component content padding (PaddingValues): not the padding(...) of style { }
paddingValues(horizontal = 16, vertical = 4)   paddingValues(all = 8)   paddingValues(top = 4, end = 16, bottom = 4, start = 16)

// Elevation values
elevation(2)                          // dp (negative resolves as 0)
elevation(elevationLevel1())          // Material 3 level: 0, 1, 3, 6, 8, 12 dp for levels 0..5

// One helper per Compose type (shared where Compose shares the type)
buttonColors(containerColor = color(themeColorPrimary()), disabledContentColor = color(themeColorOnSurface(), alpha = 0.38f))
iconButtonColors()    chipColors()        filterChipColors(iconColor = ...)     inputChipColors(leadingIconColor = ..., trailingIconColor = ...)
cardColors()          checkboxColors()    switchColors()                        radioButtonColors()
textFieldColors(selectionColors = textSelectionColors(handleColor = ...))      // `*IndicatorColor` paint the border of the outlined kind
datePickerColors(dateTextFieldColors = textFieldColors(...))                   timePickerColors()
menuItemColors()      navigationBarItemColors(indicatorColor = ...)             navigationRailItemColors(indicatorColor = ...)
wideNavigationRailColors()   topAppBarColors()

buttonElevation(pressedElevation = elevation(4))       // Filled, Elevated, FilledTonal; outlined and text have none by default
chipElevation(elevation = elevation(elevationLevel1()))        // assist and suggestion chips
selectableChipElevation(disabledElevation = elevation(0))      // filter and input chips
cardElevation(defaultElevation = elevation(elevationLevel2()))
floatingActionButtonElevation(hoveredElevation = elevation(10))
```

Notes:
- `FilterChip` and `InputChip` share the Compose type `SelectableChipColors` but their factories differ, so they have separate helpers: `filterChipColors` takes a single `iconColor` (both icons), `inputChipColors` takes `leadingIconColor` and `trailingIconColor`.
- `borderStroke(...)` is not `border(...)` of `style { }`. `style.border` is a modifier around the whole tile box and takes its corners from its own `radius`; `borderStroke` is the component's own border, follows the component's shape and has no radius. Each component says which one it accepts.
- On flat chips and the outlined card, the pressed, focused, hovered and disabled elevations default to the resting `elevation`/`defaultElevation`, so setting only that moves all of them.
- These schemas are building blocks: no tile accepts them until its parity change wires them in. Check the tile's catalog entry for a `colors` or `elevation` parameter before using one.

### Icon (`dev.catbit.mosaic.server.builder.icon`)

```kotlin
icon("settings")                                   // material symbol name, defaults: size=24, style=OUTLINED
icon("delete", color = color(themeColorError()), size = 20, style = roundedIcon())
outlinedIcon()   roundedIcon()   sharpIcon()
```

### Placement (`dev.catbit.mosaic.server.builder.placement`)

```kotlin
// Horizontal alignment
alignHorizontallyToStart()  alignHorizontallyToCenter()  alignHorizontallyToEnd()

// Vertical alignment
alignVerticallyToTop()  alignVerticallyToCenter()  alignVerticallyToBottom()
// Wire names are unique across all alignments (so StyleSchema.align can hold any of them): the centers are
// "center_horizontally", "center_vertically" and, for Box, "center". Breaking in 2.0.0: a Row/Column that centers
// its cross axis, written by an older server, no longer decodes (it was "center" for both).

// Two-dimensional alignment (for Box, AsyncImage, Popup)
alignToTopStart()   alignToTopCenter()   alignToTopEnd()
alignToCenterStart() alignToCenter()     alignToCenterEnd()
alignToBottomStart() alignToBottomCenter() alignToBottomEnd()

// Arrangements
arrangeVerticallyToTop()     arrangeVerticallyToBottom()
arrangeVerticallySpacedBy(8) // optional: alignment = alignVerticallyToTop()
arrangeHorizontallyToStart() arrangeHorizontallyToEnd()
arrangeHorizontallySpacedBy(12)
arrangeToCenter()  arrangeSpaceEvenly()  arrangeSpaceBetween()  arrangeSpaceAround()
```

### Typography (`dev.catbit.mosaic.server.builder.typography`)

```kotlin
typographyDisplayLarge()   typographyDisplayMedium()   typographyDisplaySmall()
typographyHeadlineLarge()  typographyHeadlineMedium()  typographyHeadlineSmall()
typographyTitleLarge()     typographyTitleMedium()     typographyTitleSmall()
typographyBodyLarge()      typographyBodyMedium()      typographyBodySmall()
typographyLabelLarge()     typographyLabelMedium()     typographyLabelSmall()
```

### Style — inside `style { }` block

```kotlin
style = {
    // Size
    size(
        width = fillHorizontally(),        // fill available width (optional max: fillHorizontally(200))
        height = wrapVertically()          // wrap content height
    )
    // Also: wrapHorizontally(), fixedHorizontally(80), weightHorizontally(1f), spanHorizontally(2)
    //       fillVertically(), fixedVertically(48), weightVertically(1f), fillRowHeight(1f)
    // weight*/span* only take effect if the tile ends up inside the matching parent
    // (Row/Column for weight, Grid for span) — see the `mosaic` skill's implicit mechanisms section.

    // Spacing — order matters: margin is applied outside background, padding inside border
    padding(horizontal = 16, vertical = 8)
    padding(top = 8, end = 16, bottom = 8, start = 16)
    margin(horizontal = 16, top = 4, bottom = 4)

    // Background
    background(color(themeColorSurface()))

    // Border
    border(color = color(themeColorOutline()), thickness = 1, radius = radius(all = 12))

    // Clip / Shape
    clip(circleShape())
    clip(roundedCornerShape(all = 16))
    clip(roundedCornerShape(topStart = 16, topEnd = 16, bottomStart = 0, bottomEnd = 0))
    clip(rectangleShape())
    clip(cutCornerShape(all = 8))                    // cut corners, sizes in dp
    clip(roundedCornerPercentShape(all = 50))        // pill: percent of the shorter side
    clip(cutCornerPercentShape(topStart = 25, topEnd = 25, bottomStart = 0, bottomEnd = 0))
    clip(themeShape(themeShapeMedium()))             // MaterialTheme.shapes token

    // Window insets — only one kind per style block
    windowInsets(windowInsetsSystemBars())  // or: windowInsetsStatusBar(), windowInsetsNavigationBar(), windowInsetsIme()

    // Position in the parent — depends on the direct parent, like weight/span
    align(alignToTopEnd())                  // inside a Box (any alignTo…()); a badge in the corner
    align(alignHorizontallyToEnd())         // inside a Column (alignHorizontallyTo…())
    align(alignVerticallyToBottom())        // inside a Row (alignVerticallyTo…())
    matchParentSize()                       // inside a Box: takes the box's size without enlarging it (a scrim); size() is not applied
    // An alignment of the kind the parent does not take, or outside its parent, is ignored silently.

    // Effects, around the tile's center, none changing the space the tile takes in its parent
    alpha(0.5f)                             // the whole tile and its children; multiplies a background's own alpha
    rotate(45f)                             // clockwise degrees
    scale(x = 1.2f)                         // y defaults to x; scale(x = 2f, y = 0.5f)
    translate(x = 20, y = 10)               // dp; moves what is drawn, a click lands where it is drawn
    shadow(elevation(8), roundedCornerShape(all = 12), clip = false)  // clip defaults to Compose's (cuts when elevation > 0)
    blur(8)                                 // surface blur of the tile's own content (Modifier.blur); needs Android 12+, drawn sharp below
    blur(radius = verticalBlurGradient(startRadius = 0, endRadius = 16), edgeTreatment = unboundedBlurEdge())  // progressive; Android 13+
    aspectRatio(ratio = 16f / 9f)           // after size(); ignored for ratio <= 0, with matchParentSize or two fixed sizes
    zIndex(1f)                              // drawn over lower values among the same parent's children
}
```

### Data Sources & Access Modes (`dev.catbit.mosaic.server.builder.data`)

```kotlin
// DataSource helpers
screenPlainData()                          // in-memory, screen-scoped, flat key-value
screenSegmentedData("form")               // in-memory, screen-scoped, segmented
screenNavigationData()                    // read-only data passed via Navigate
applicationPlainData()                     // in-memory, app-wide, flat key-value
applicationSegmentedData("segment")        // in-memory, app-wide, segmented
plainDataBase()                            // persistent flat key-value (local database)
segmentedDataBase("auth")                  // persistent segmented (local database)
tile(tileId = "my_textfield", dataKey = "text")  // read value a tile currently produces

// AccessMode helpers
fullAccessMode()                           // returns all data as map
singleAccessMode("email")                  // one value by key
batchAccessMode(listOf("email", "name"))   // multiple values; allowMissingData=false, unwrapValuesToList=false
batchAccessMode(listOf("sessionCookie"), allowMissingData = true)
```

### Animation Transitions (`dev.catbit.mosaic.server.builder.animation`)

```kotlin
slideInFromRightTransition()   slideInFromLeftTransition()
slideInFromBottomTransition()  slideInFromTopTransition()
slideOutToRightTransition()    slideOutToLeftTransition()
slideOutToBottomTransition()   slideOutToTopTransition()
slideHorizontalTransition()    slideVerticalTransition()
slideHorizontalReverseTransition()   // pair with slideHorizontalTransition() as popTransition — mirrors push direction
fadeTransition()               fadeAndSlideHorizontalTransition()
slideOverTransition()          // new screen slides over previous (previous stays; exit uses KeepUntilTransitionsFinished)
// Each accepts optional: animationSpec = AnimationSpecSchema.Tween() or AnimationSpecSchema.Spring()
```

### Animation tiles and helpers (`dev.catbit.mosaic.server.builder.animation`)

Three tiles animate content, five events control them (addressed by `tileId`, broadcast on the screen like `ScrollColumnTile`):

```kotlin
AnimatedTransform(id = "badge", autoPlay = true,
    from = animatedValues(scaleX = 1f, scaleY = 1f), to = animatedValues(scaleX = 1.3f, scaleY = 1.3f),
    iterations = infiniteIterations(), direction = alternateDirection()) { /* children */ }
AnimatedTransform(preset = spin()) { /* children */ }          // also pulse(), shake()
AnimatedVisibility(id = "box", visible = false, enter = listOf(fadeIn(), scaleIn()), exit = listOf(fadeOut(), shrinkOut()), animateSize = AnimationSpecSchema.Tween(300, 0, EasingType.LINEAR)) { }   // animateSize: layout grows/shrinks with it
AnimatedContent(currentKey = "a", transition = fadeThrough(), animateSize = AnimationSpecSchema.Tween(300, 0, EasingType.LINEAR)) { content("a") { }; content("b") { } }

PlayAnimation(trigger = EventTriggers.onClick(), tileId = "badge", fromStart = true, reverse = false, speed = 1f)
PauseAnimation(...)  ResumeAnimation(...)  StopAnimation(..., reset = true)  SeekAnimation(..., fraction = 0.5f)
// triggers fired by the tiles: onAnimationStart() / onAnimationRepeat() (iteration number as incoming data) / onAnimationEnd() / onAnimationCancel()
```
Details of every parameter and edge case: `references/tiles.md` (Animation) and `references/events.md` (Animation).

### Visibility (`dev.catbit.mosaic.server.builder.tile`)

```kotlin
visible()     // TileSchema.Visibility.VISIBLE   — shown and takes space
invisible()   // TileSchema.Visibility.INVISIBLE — hidden but still takes space
gone()        // TileSchema.Visibility.GONE      — removed from layout entirely
```

### Button helpers (`dev.catbit.mosaic.server.builder.tile.builders.buttons`)

```kotlin
// Button type
filledButton()       elevatedButton()       filledTonalButton()
outlinedButton()     textButton()

// Button shape: any ShapeSchema (roundedButton()/squareButton() were removed in 2.0.0)
//   old SQUARE -> shape = themeShape(themeShapeMedium());  old ROUNDED -> omit shape (or circleShape())

// Icon position
iconAtStart()        iconAtEnd()

// IconButton type
filledIconButton()   filledTonalIconButton()   outlinedIconButton()   defaultIconButton()

// FloatingActionButton size
smallFloatingActionButton()   standardFloatingActionButton()   expressiveMediumFloatingActionButton()   largeFloatingActionButton()
// (defaultFloatingActionButon(), mediumFloatingActionButon() and largeFloatingActionButon() are the original misspelled
// names, deprecated but still working; "medium" there is 56dp, which Material 3 calls standard)
```

### Chip helpers (`dev.catbit.mosaic.server.builder.tile.builders.chips`)

```kotlin
// AssistChip / SuggestionChip variant
defaultAssistChip()    elevatedAssistChip()
defaultSuggestionChip() elevatedSuggestionChip()

// FilterChip variant (InputChip has no variant — always flat)
defaultFilterChip()    elevatedFilterChip()
```

### Input helpers (`dev.catbit.mosaic.server.builder.tile.builders.inputs`)

```kotlin
// TextField/DropdownList/DatePicker/TimePicker kind
filledTextField()      outlinedTextField()
outlinedDropdownList()                          // DropdownList has no filled variant helper name difference — see references/tiles.md
outlinedDatePicker()   outlinedTimePicker()

// Keyboard options (TextField only)
keyboardOptions(
    autoCorrectEnabled = true,
    showKeyboardOnFocus = true,
    keyboardType = keyboardTypeEmail(),    // keyboardTypeText/Number/Phone/Password/…
    imeAction = keyboardImeActionDone(),   // keyboardImeActionGo/Search/Send/Next/…
    capitalization = keyboardCapitalizationSentences() // None/Words/Characters/Unspecified
)

// Visual transformation
keyboardVisualTransformationNone()
keyboardVisualTransformationPassword()
keyboardVisualTransformationCustom(mask = "###-###")
```

### Pager / Carousel helpers (`dev.catbit.mosaic.server.builder.tile.builders.grouping`)

```kotlin
pageFill()               // page fills viewport
pageFixed(200)           // page has fixed dp width

multiBrowse(preferredItemWidth = 240, minSmallItemWidth = 40, maxSmallItemWidth = 80)
uncontained(itemWidth = 200)
```

### Grid helpers (`dev.catbit.mosaic.server.builder.tile.builders.grouping`)

```kotlin
// Column/row track definitions
gridColumnFixed(120)        gridColumnFlexible(1f)    gridColumnFraction(0.5f)
gridColumnAuto()            gridColumnMinContent()    gridColumnMaxContent()
gridRowFixed(48)            gridRowFlexible(1f)       /* same variants */

// Grid flow
flowGridThroughRows()       flowGridThroughColumns()

// note: Grid's `rows` parameter has NO default in the DSL (unlike the schema, which defaults to
// empty) — pass `rows = emptyList()` explicitly if you want implicitly-derived row tracks.
```

### FlexBox helpers (`dev.catbit.mosaic.server.builder.tile.builders.grouping`)

```kotlin
flexDirectionRow()          flexDirectionColumn()
flexDirectionRowReverse()   flexDirectionColumnReverse()
flexJustifyStart()          flexJustifyCenter()         flexJustifyEnd()
flexJustifySpaceBetween()   flexJustifySpaceAround()    flexJustifySpaceEvenly()
flexAlignItemsStart()       flexAlignItemsCenter()      flexAlignItemsEnd()
flexAlignItemsStretch()     flexAlignItemsBaseline()
flexAlignContentStart()     flexAlignContentCenter()    flexAlignContentEnd()
flexAlignContentStretch()   flexAlignContentSpaceBetween() flexAlignContentSpaceAround()
flexWrap()                  flexNoWrap()                flexWrapReverse()
```

### AdaptiveVisibility helpers (`dev.catbit.mosaic.server.builder.tile.builders.grouping`)

```kotlin
widthVisibleFromCompact()   widthVisibleFromMedium()   widthVisibleFromExpanded()
widthVisibleFromLarge()     widthVisibleFromExtraLarge()
widthVisibleUntilCompact()  widthVisibleUntilMedium()  widthVisibleUntilExpanded()
widthVisibleUntilLarge()    widthVisibleUntilExtraLarge()

heightVisibleFromCompact()  heightVisibleFromMedium()  heightVisibleFromExpanded()
heightVisibleUntilCompact() heightVisibleUntilMedium() heightVisibleUntilExpanded()
// note: height only has 3 levels (Compact/Medium/Expanded) — width has 5. Real asymmetry.
```

### AsyncImage / Image helpers (`dev.catbit.mosaic.server.builder.tile.builders.image`)

```kotlin
// AsyncImage
cropContentScale()        fitContentScale()         fillWidthContentScale()
fillHeightContentScale()  fillBoundsContentScale()  insideContentScale()
urlImageModel(url)        arrayOfBytesImageModel(bytes)   base64ImageModel(base64)

// Image — separate, "image"-prefixed helpers, not shared with AsyncImage despite identical shape
imageCropContentScale()   imageFitContentScale()    imageFillWidthContentScale()
imageFillHeightContentScale()  imageFillBoundsContentScale()  imageInsideContentScale()

// Color filter (Image, AsyncImage) and painters / quality (AsyncImage) — dev.catbit.mosaic.server.builder.style
tintColorFilter(color, blendMode?)   colorMatrixFilter(20 floats)   lightingColorFilter(multiply, add)
blendModeMultiply()  blendModeSrcIn()  ...                    // one helper per BlendMode (29)
filterQualityNone()  filterQualityLow()  filterQualityMedium()  filterQualityHigh()
resourcePainter("drawable_name")   colorPainter(color(...))    // placeholder / error / fallback; fallback absent = error
```

### RichText helpers (`dev.catbit.mosaic.server.builder.tile.builders.text`)

```kotlin
// Builder form — ranges are computed; blocks nest
RichText { append("Read the "); bold("terms"); append(" first"); clickableLink("link", tag = "t"); icon(icon("star", size = 16), alternateText = "star") }
// Schema helpers
spanStyle(typography, color, background, fontSize, fontStyle, fontWeight, fontFamily, letterSpacing, textDecoration, baselineShift)
paragraphStyle(textAlign = centerTextAlign(), lineHeight, textIndent = textIndent(8f, 4f))
textLinkStyles(style, focusedStyle, hoveredStyle, pressedStyle)
superscriptBaselineShift()  subscriptBaselineShift()  customBaselineShift(0.4f)
aboveBaselineInlineIconAlign()  centerInlineIconAlign()  textCenterInlineIconAlign()  // + top / bottom / textTop / textBottom
```

### Event helpers (`dev.catbit.mosaic.server.builder.event`)

```kotlin
// Tile insertion position (AddTiles)
insertAtStart()             insertAtEnd()
insertAtIndex(3)            insertAfterTile("tile_id")   insertBeforeTile("tile_id")

// Scroll targets
scrollColumnToTop()         scrollColumnToBottom()        scrollColumnTo(index = 5)   // pixel offset on Column, item index on LazyColumn
scrollRowToStart()          scrollRowToEnd()              scrollRowTo(index = 2)      // same pixel/index split, horizontal axis
scrollPageToBegin()         scrollPageToEnd()
scrollPageToNextPage()      scrollPageToPreviousPage()     // no scrollPageTo(index) — only relative moves; clamped, no-op past the ends

// Tile update payloads (for UpdateTiles)
incomingTileUpdateData()                    // uses incomingData as-is (must be a map)
inlineTileUpdateData("field" to value)      // literal Map<String, Any?>
inlineTileUpdateData(mapOf("k" to v))
mappedIncomingTileUpdateData("field" to "<|path|>")   // one template per field, resolved against incomingData

// Data update payloads (for UpdateData — different helpers, don't mix the two families)
incomingUpdateData()                        // spreads incomingData's map keys as separate dataIds
inlineUpdateData("key" to value)
explicitUpdateData(dataId, value)           // writes value as-is under one exact dataId (required if value is itself a map/record)
explicitIncomingUpdateData(dataId)          // writes incomingData as-is under one exact dataId
explicitNullUpdateData(dataId)              // writes null under one exact dataId

// Broadcast data
inlineBroadcastData(data)                  // literal payload for BroadcastToSystem
incomingBroadcastData()                    // forwards incomingData as the broadcast payload

// Screen state
initialState()    successState(data = null)    failureState()

// Navigate options
poppingUpTo(destination = "home", inclusive = false)

// HTTP methods (dev.catbit.mosaic.server.builder.event.builders.networking)
httpGet()   httpPost()   httpPut()   httpDelete()   httpPatch()
httpHead()  httpOptions()  httpTrace()  httpQuery()

// Per-request timeouts for SendNetworkRequest, GetScreen, RefreshScreen, the 3 downloads and UploadFile (same package) — null keeps the client default
timeout(requestTimeoutMillis = 60_000, connectTimeoutMillis = null, socketTimeoutMillis = 60_000)

// Image compression/resize for TakePicture / GetImageFromGallery (dev.catbit.mosaic.server.builder.event.builders.image)
byQuality(qualityPercent = 80f)   byTargetSize(targetSizeKb = 200)
imageResizeOptions(maxLongEdgePx = 1024, downscaleOnly = true, maintainAspectRatio = true)

// EvaluateData (logical expression helpers)
incomingData()                              // entry point: read incomingData
dataSourceData(source, accessMode)          // entry point: read from a data source
not(expression)
expr1 and expr2       expr1 or expr2        // infix, compose freely
// then a comparison on the Data: .isEqualsTo(x), .isBiggerThan(x), .matchesRegex(r), .containsKey(k),
// .valueAtKey(k) (chainable into a MapOperation), .isWeekend(), etc. — full list in references/events.md's EvaluateData entry.
```

---

## 4. Screen Structure

```kotlin
fun myScreen() = Screen(
    id = "my_screen",                        // used by Navigate(destination = "my_screen")
    events = {                               // screen-level events (run on display etc.)
        GetData(
            trigger = EventTriggers.onDisplay(),
            // ...
        )
    },
    navigationDrawerTiles = {               // optional — tiles rendered inside a ModalNavigationDrawer
        Column { /* nav items */ }
    },
    ttl = LocalDateTime(2026, 12, 31, 0, 0), // optional — UTC; until then the client shows its cached copy without asking
    tiles = {                                // tile tree (trailing lambda)
        Column(id = "root") {
            SimpleText(id = "title", text = "Hello")
        }
    }
)
```

For navigation graphs (multiple screens with back-stack):

```kotlin
fun myGraph() = Graph(
    startEntryId = "login",
    ttl = LocalDateTime(2026, 12, 31, 0, 0), // optional — UTC; until then the client starts from its cached graph
    defaultTransition = slideOverTransition(),          // optional
    defaultPopTransition = slideOverTransition(),       // optional — back-stack pop
    defaultPredictivePopTransition = slideOverTransition(), // optional — predictive back gesture
    entries = {
        entry(
            screenId = "login",
            initialTiles = { /* TileSchemaBuilderScope — shown while loading */ },
            initialEvents = {
                // default already wired: GetScreen(onDisplay) → ChangeScreenState(onSuccess)
                // override only when you need custom loading behavior
            },
            failureTiles = { SimpleText(id = "err", text = "Error") }, // shown on Failure state
            failureEvents = { /* EventSchemaBuilderScope — e.g. retry button events */ },
            transition = slideOverTransition(),         // optional — overrides defaultTransition for this entry
            popTransition = slideOverTransition(),      // optional
            predictivePopTransition = slideOverTransition(), // optional
            deepLinks = {                                // optional — URLs that open this entry
                deepLink("tiles/{event}") {              // route: parents first, target last
                    step("home")
                    step("tiles", navigatorId = "home")  // a step for a nested navigator
                    step("login")                        // target — receives every captured argument
                }
                deepLink("login")                        // no block: opens this entry alone
            },
        )
        entry(screenId = "home") // initialEvents default: GetScreen(onDisplay) → ChangeScreenState(onSuccess)
    }
)
```

> **Deep links:** `deepLinks` on a root `Graph` entry declares the URLs that open the app on that screen. A pattern is path segments plus optional query keys: a literal, `{name}` (a string argument) or `{name:int|long|double|boolean}` (typed; a value that does not parse does not match); query keys match in any order and extra keys are ignored; scheme and host are ignored. The most literal segments win, then the most captures, then declaration order. A route's last step receives every captured argument and any step can add `arguments = mapOf("k" to "literal", "id" to "{id}")`. A step with a `navigatorId` other than `root` is held until the `NestedNavigationGraph`/`AdaptiveNavigation` with that id appears, then is its initial stack. Declare them on root graph entries only (nested entries are not known at startup). A link received by a running app replaces the whole navigator tree. Screens read what a link captured as navigation arguments, and their `GetScreen` sends those as query parameters.

> **`entry` default `initialEvents`:** automatically wired as `GetScreen(trigger = EventTriggers.onDisplay()) { ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState()) }`, with fixed ids `"<screenId>::getScreen"` and `"<screenId>::changeScreenState"`, so the graph is the same on every build and a test can name them. Override only when custom loading logic is needed. The same default applies to `NestedNavigationGraph`'s own `entry {}` (a tile that hosts its own mini graph — see `references/tiles.md`).

---

## 5. DSL Hierarchy

```
Screen / Graph.Entry
  ├── tiles { TileSchemaBuilderScope }
  │     └── Column { ... }
  │           ├── events { EventSchemaBuilderScope }   ← events on THIS tile
  │           │     └── SendNetworkRequest(
  │           │             trigger = EventTriggers.onClick(),
  │           │             events = {               ← child events (chained after parent)
  │           │                 UpdateTiles(trigger = EventTriggers.onSuccess(), ...)
  │           │             }
  │           │         )
  │           └── Button(id = "btn") { ... }           ← child tiles (for container tiles)
  └── events { EventSchemaBuilderScope }               ← screen-level events
```

- **`events { }` inside a tile**: events owned by that tile, triggered by user interaction with it.
- **`events = { }` parameter inside an event**: child events, executed after the parent event fires a matching trigger.
- **`trigger = EventTriggers.onClick()`**: this event fires when the parent tile/context fires `onClick`.
- Child events execute **sequentially** and all run in the ViewModel coroutine scope.

---

## 6. Event Chaining — Most Important Pattern

Events chain by nesting `events = { }` inside each other — a parent event fires a trigger value when it finishes, and only the children whose own `trigger` matches exactly get to run. `incomingData` flows from parent to matching child.

```kotlin
// Pattern: GetData → EvaluateData → SendNetworkRequest → UpdateTiles
Button(id = "btn_login", text = "Login") {
    events = {
        GetData(
            trigger = EventTriggers.onClick(),
            readings = {
                reading(
                    dataSource = tile("tf_email", "text"),
                    accessMode = singleAccessMode("email")
                )
                reading(
                    dataSource = tile("tf_password", "text"),
                    accessMode = singleAccessMode("password")
                )
            },
            events = {
                EvaluateData(
                    trigger = EventTriggers.onSuccess(),
                    expression = incomingData().valueAtKey("email").matchesRegex(".+@.+"),
                    events = {
                        // onSuccess: validation passed
                        SendNetworkRequest(
                            trigger = EventTriggers.onSuccess(),
                            url = "/api/auth/login",
                            method = httpPost(),
                            events = {
                                Navigate(
                                    trigger = EventTriggers.onSuccess(),
                                    destination = "home",
                                    navigatorId = "main"
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onFailure(),
                                    updates = {
                                        update(
                                            tileId = "btn_login",
                                            updateData = inlineTileUpdateData("loading" to false)
                                        )
                                    }
                                )
                            }
                        )
                        // onFailure: validation failed
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = {
                                update(
                                    tileId = "tf_email",
                                    updateData = inlineTileUpdateData(
                                        "state" to "ERROR",
                                        "supportingText" to "Email inválido"
                                    )
                                )
                            }
                        )
                    }
                )
            }
        )
    }
}
```

Note that `SendNetworkRequest.body` here is left at its default (`null`) — the request just needs the email/password to have reached the server some other way (e.g. cookies), or you'd pass a literal `body = mapOf(...)` built from the earlier `incomingData` via `TransformData` first. There is no `incomingDataBody()` helper — `body` always takes a literal `AnySerializable?` value (or is left to `SetIncomingDataToNetworkParamsHolderBody` staging it from `incomingData` beforehand, see §9).

### Key chaining building blocks

| Concept | What it does |
|---|---|
| `EventTriggers.onSuccess()` / `EventTriggers.onFailure()` | Standard async result triggers — used as the `trigger` of a child event. |
| `EventTriggers.onStart()` | Trigger for a child that should fire before the async operation begins. |
| `EventTriggers.onNetworkResponse(200)` | Fires **instead of** `onSuccess` for that exact HTTP status, but only if some child is wired to it. |
| `EventTriggers.onNetworkFailure(401)` | Fires **instead of** `onFailure` for that exact HTTP status, same condition. |
| `TriggerEvent(trigger, eventId)` | Jump to another event already declared elsewhere in the same screen's tree, by id. |
| `RunEvents(trigger) { }` | Runs its own `events` list unconditionally, in order — a fan-out primitive, not a trigger-filtered chain. |
| `inlineTileUpdateData("key" to value, ...)` | Static update data for `UpdateTiles`. |
| `incomingTileUpdateData()` | Uses `incomingData` as the update map (must be `Map<String, Any?>`). |
| `inlineBroadcastData(data)` | Static payload for `BroadcastToSystem`. |
| `incomingBroadcastData()` | Uses `incomingData` as the broadcast payload. |

### `incomingData` — what it is

`incomingData` is the data passed from a parent event to its matching children via `onTrigger(trigger, data)`. Each event declares what it passes:
- `GetData` → `onSuccess`: the assembled read result (shape depends on access modes — see `references/events.md`)
- `SendNetworkRequest` → `onSuccess`/`onFailure`: the parsed response body
- `TransformData` → `onSuccess`: the resolved template output
- `EvaluateData` → `onSuccess`/`onFailure`: the same `incomingData` it received, forwarded unchanged

`TransformData` is used to reshape `incomingData` before passing it downstream:

```kotlin
TransformData(
    trigger = EventTriggers.onSuccess(),
    template = mapOf(
        "email" to "<|email|>",       // dot-path into incomingData map
        "raw" to "<||>",              // <||> = entire incomingData as-is (any type)
        "asText" to "<//>"            // <//> = entire incomingData coerced to String
    ),
    events = {
        // incomingData is now the resolved template
    }
)
```

Placeholder rules — two delimiters, same path syntax:
- `<|path.to.key|>` — pipe delimiter, dot-notation path into incomingData
- `<|items[0].name|>` — array index access
- `<||>` — entire incomingData, native type preserved (Int, Boolean, List, etc.)
- `</path.to.key/>` — slash delimiter, same path syntax, but **always** coerces to `String`, even as the whole template string
- `<//>` — entire incomingData coerced to `String`. Use this instead of `<||>` when the destination expects a `String` (e.g. a tile's `text` field via `UpdateTiles`' `mappedIncomingTileUpdateData`) but the source value isn't naturally one — `<||>` there would throw a decoding exception when the tile field decodes.
- Single-placeholder template with `<|...|>` → native type preserved; with `</.../>` → always String; placeholder mixed with surrounding text (either delimiter) → coerced to String
- A placeholder that resolves to a missing key, wrong-typed navigation, or out-of-range index throws — and a placeholder resolving to `null` **inside mixed text** also throws (only a bare `</value/>` on its own renders the literal string `"null"`).

**Per-item mapping (`applyPerItem = true`):** when `incomingData` is a list, the template is applied to **each item** (placeholders resolve against the item — `<||>` is the item, `<|name|>` a field of it) and `incomingData` becomes the list of results; a non-list `incomingData` ignores the flag. Combined with `ProcessData(processWith = "EVENT_RUNNER")` it turns a runtime list into a batch of events — e.g. clearing the files `ListFiles` returned:

```kotlin
ListFiles(trigger = EventTriggers.onClick(), directory = "models", events = {
    TransformData(
        trigger = EventTriggers.onSuccess(),
        applyPerItem = true,
        eventTemplate = { DeleteFiles(trigger = EventTriggers.inline(), target = singleFile("<||>")) },
        events = { ProcessData(trigger = EventTriggers.onSuccess(), processWith = "EVENT_RUNNER") }
    )
})
```

---

## 7. Data Flow

### Reading data

```kotlin
GetData(
    trigger = EventTriggers.onClick(),
    readings = {
        // Read from a TextField tile
        reading(
            dataSource = tile("tf_search", "text"),
            accessMode = singleAccessMode("query")
        )
        // Read from screen-scoped memory
        reading(
            dataSource = screenSegmentedData("form"),
            accessMode = batchAccessMode(listOf("email", "name"))
        )
        // Read from persistent local database
        reading(
            dataSource = segmentedDataBase("auth"),
            accessMode = batchAccessMode(listOf("sessionCookie"))
        )
    },
    events = {
        // incomingData here is the assembled result of all 3 readings
    }
)
```

### Writing data

`update(dataSource, updateData)` — `updateData` is `incomingUpdateData()`/`inlineUpdateData(...)` (spreads a map's keys into separate dataIds) or `explicitIncomingUpdateData(dataId)`/`explicitUpdateData(dataId, value)` (writes the value as-is under one exact dataId — required whenever the value is itself a record/map, e.g. a segmented-data row).

```kotlin
UpdateData(
    trigger = EventTriggers.onSuccess(),
    updates = {
        // Explicit: writes the whole incomingData map intact under one dataId
        update(
            dataSource = segmentedDataBase("action_planning_$planId"),
            updateData = explicitIncomingUpdateData(dataId = "step_01")
        )
    }
)
```

### Storage layers

| Layer | DataSource helper | Scope | Persistent |
|---|---|---|---|
| Application plain memory | `applicationPlainData()` | Whole app session | No |
| Application segmented memory | `applicationSegmentedData("segment")` | Whole app session | No |
| Screen plain memory | `screenPlainData()` | Current screen | No |
| Screen segmented memory | `screenSegmentedData("segment")` | Current screen | No |
| Navigation data | `screenNavigationData()` | Current screen | **Read-only** |
| Tile value | `tile("id", "key")` | Current screen | **Read-only** |
| Persistent flat | `plainDataBase()` | All screens | Yes (local database) |
| Persistent segmented | `segmentedDataBase("segment")` | All screens | Yes (local database) |
| Cross-screen one-shot | `DataMailer` via `SendData`/`CheckForReceivedData` | App-global, consume-once | No |

**Rule:** always use the same segment key when writing and reading segmented data — `screenSegmentedData("form")` and `segmentedDataBase("auth")` are independent namespaces from each other too, not interchangeable.

`UpdateData`/`RemoveData` targeting navigation data, a tile, or an inline source are silently ignored — those three are not writable through this mechanism.

---

## 8. Broadcasts

### Screen-scoped broadcast (control tiles within a screen)

Used to send commands to tiles (e.g., scroll a Column):

```kotlin
ScrollColumnTile(
    trigger = EventTriggers.onSuccess(),
    tileId = "my_list",
    where = scrollColumnToTop(),
    smoothly = true
)
```

### System broadcast (app-wide, cross-screen)

Used to trigger events in **other screens** by a named `broadcastId`. Only a `SystemBroadcastListener` tile and a screen's own events receive it, and the channel does not replay:

```kotlin
// Emit (from any screen)
BroadcastToSystem(
    trigger = EventTriggers.onSuccess(),
    broadcastId = "ENVIRONMENT_CHANGE",
    data = incomingBroadcastData()   // or: inlineBroadcastData(mapOf("key" to "value"))
)

// Receive (inside a SystemBroadcastListener, or in a screen's own events)
SystemBroadcastListener(
    events = {
        UpdateTiles(
            trigger = EventTriggers.onSystemBroadcast("ENVIRONMENT_CHANGE"),
            updates = { /* ... */ }
        )
    },
    tiles = { /* children */ }
)
```

`onSystemBroadcast` fires only when `broadcastId` matches exactly (structural equality — see the `mosaic` skill's event-chaining mechanism section).

---

## 9. Network Requests

### Basic request

```kotlin
SendNetworkRequest(
    trigger = EventTriggers.onClick(),
    url = "/api/environments",
    method = httpGet(),
    headers = mapOf("Accept" to "application/json"),
    events = {
        UpdateTiles(
            trigger = EventTriggers.onSuccess(),
            updates = { /* incomingData = response body */ }
        )
        DisplaySnackbar(
            trigger = EventTriggers.onFailure(),
            message = "Erro de conexão"
        )
        // Handle specific HTTP codes:
        Navigate(
            trigger = EventTriggers.onNetworkFailure(401),
            destination = "login",
            navigatorId = "main"
        )
    }
)
```

### Headers every request arrives with

The client stamps **every** outgoing request — `SendNetworkRequest`, `UploadFile`, all 3 download events, `GetScreen`/`RefreshScreen`, the initial-graph fetch, the cache-version check, with no exceptions and no way for the DSL author to opt out — with 9 `x-mosaic-*` headers describing the device/platform (plus an optional tenth, the app version), via a Ktor client plugin installed once on the single `HttpClient` every one of those operations shares:

| Header | Content |
|---|---|
| `x-mosaic-platform-name` | Platform name, e.g. `"Android"`, `"iOS"`, `"JVM"`, `"WasmJS"`. |
| `x-mosaic-device` | Device model identifier, platform-specific format. |
| `x-mosaic-os-version` | Operating system version string. |
| `x-mosaic-extra-info` | Extra platform-specific key-value pairs, flattened to a comma-separated `key=value` list — not JSON; parse by splitting the string. |
| `x-mosaic-screen-size` | `"WIDTHxHEIGHT"`, e.g. `"1920x1080"`. `"unknown"` from a JVM client without a display (`java.awt.headless=true`). |
| `x-mosaic-screen-density` | Screen density as a decimal string, e.g. `"1.0"`. `"unknown"` from a JVM client without a display. |
| `x-mosaic-locale` | Current locale, e.g. `"pt-BR"`. |
| `x-mosaic-timezone` | `"offset\|timezoneId"`, e.g. `"GMT+09:30\|Australia/Darwin"`. |
| `x-mosaic-dark-mode` | `"true"`/`"false"` string. |
| `x-mosaic-app-version` | The `appVersion` the host app passed to `MosaicApplication`, e.g. `"1.4.2"`. Unlike the 9 above, it is **optional**: absent from the request when the app did not supply one, so read it as nullable. |

Because these arrive on literally every request — including the very first one, the initial-graph fetch, before any DSL-authored logic runs — a backend can branch on device/platform/locale/theme (serve a different `Screen` payload per locale, adapt copy for dark mode, gate a feature by OS version, etc.) without the DSL author ever declaring that intent explicitly. There's no DSL-level representation of these headers on the server side (no `EventTrigger`/data source reads them) — they're a pure backend-side concern, read directly off the HTTP request the same way any other header would be.

### Authenticated request pattern

This pattern injects a session cookie from the persistent database as a header before the request fires, as a reusable event composition:

```kotlin
fun EventSchemaBuilderScope.SendAuthenticatedNetworkRequest(
    trigger: EventTrigger,
    url: String,
    method: HttpMethod,
    events: EventSchemaBuilderScope.() -> Unit = {}
) {
    SendNetworkRequest(
        trigger = trigger,
        url = url,
        method = method,
        events = {
            events()
            // Before the request fires: read session cookie, inject as header
            GetData(
                trigger = EventTriggers.onStart(),
                readings = {
                    reading(
                        dataSource = segmentedDataBase("auth"),
                        accessMode = batchAccessMode(listOf("sessionCookie"))
                    )
                },
                events = {
                    SetIncomingDataToNetworkParamsHolderHeaders(
                        trigger = EventTriggers.onSuccess()
                    )
                }
            )
            // On 401: trigger token refresh
            TriggerEvent(
                trigger = EventTriggers.onNetworkFailure(401),
                eventId = "refresh_token_event_id"
            )
        }
    )
}
```

Key events for pre-populating requests (all fire on `EventTriggers.onSuccess()` after the value was staged, `onFailure()` if the incoming value didn't validate):
- `SetIncomingDataToNetworkParamsHolderHeaders(trigger)` — stages `incomingData` (must be a map with at least one `String` value) as headers for the **next** network event.
- `SetIncomingDataToNetworkParamsHolderBody(trigger)` — stages `incomingData` (any non-null value) as the body.
- `SetIncomingDataToNetworkParamsHolderUrl(trigger)` — stages `incomingData` (must be a `String`) as the URL, used by the next network event whose own `url` is `null` (`SendNetworkRequest`, `DownloadFile`, `DownloadFileToDisk`, `DownloadFileToMemory`, `UploadFile`); an event with its own `url` ignores it, and with neither the event fails with `MissingRequestUrlException`. No data is forwarded after staging, so a `PlatformFile` must be read again (for example with `GetFile`) before an `UploadFile`.
- `SetIncomingDataToNetworkParamsHolderQueryParameters(trigger)` — stages `incomingData` (must be a map) as query parameters.

**Important:** the staged value is consumed by **whichever** network event runs next — `SendNetworkRequest`, `UploadFile`, any of the 3 download events, or even `GetScreen`/`RefreshScreen`/`Navigate` (screen loads also consume it). Stage immediately before the one event it's meant for, never earlier in a longer chain. **Do not stage values for a screen you are about to open:** pass them with `Navigate(data = ...)`/`NavigateClearingStack(data = ...)` — the destination's `GetScreen`/`RefreshScreen` sends the screen's navigation arguments as query parameters by default (`sendNavigationData`, `navigationDataKeys`), and unlike a staged value they survive a deep link, a reload and process death.

**Dispatch rules (`SendNetworkRequest`, and `UploadFile` for its own outcome triggers):**
- `onSuccess` fires for 2xx responses **without** a matching `onNetworkResponse(code)` child.
- `onNetworkResponse(200)` fires instead, only if some child is wired to it.
- `onFailure` fires for non-2xx and network exceptions, **without** a matching `onNetworkFailure(code)` child (network exceptions always fall through to `onFailure`, never to a status-specific trigger — there was no HTTP response to have a status).
- `onNetworkFailure(401)` fires instead, only if some child is wired to it.

### Pagination / infinite scroll

There's no dedicated pagination event — it's `LazyColumn`/`LazyRow`'s `scrollThreshold` plus `SendNetworkRequest` plus `UpdateEvents`, wired together by convention:

```kotlin
// Pattern: LazyColumn(scrollThreshold) → SendNetworkRequest(onScrollThresholdReached) → AddTiles/RemoveTiles (loading + result) → UpdateEvents (advance the page)
LazyColumn(
    id = "results_list",
    scrollThreshold = 5,                             // fires once the user is within 5 items of the end
    events = {
        SendNetworkRequest(
            id = "fetch_next_page",                  // stable id — UpdateEvents targets it by this
            trigger = EventTriggers.onScrollThresholdReached(),
            url = "/api/results?page=1",              // page 1 only — every later page comes from UpdateEvents below
            method = httpGet(),
            events = {
                AddTiles(trigger = EventTriggers.onStart(), groupingTileId = "results_list") {
                    Row(id = "loading") { CircularProgressIndicator() }
                }
                RemoveTiles(trigger = EventTriggers.onFailure(), groupingTileId = "results_list", tileIds = listOf("loading"))
                AddTiles(trigger = EventTriggers.onFailure(), groupingTileId = "results_list") {
                    Row(id = "loading") { SimpleText("Failed to load more") }   // same id as the spinner — see gotcha below
                }
                // The response body IS an EventList (RemoveTiles + AddTiles + UpdateEvents),
                // decoded and run inline — see below for what the backend actually returns.
                ProcessData(trigger = EventTriggers.onSuccess(), processWith = "EVENT_RUNNER")
            }
        )
    }
) {
    // page 1's own items go here, embedded directly at screen-build time
}
```

The backend endpoint for `/api/results?page=N` responds with `EventList { ... }` (`mosaic-server`'s `EventList` builder, not a `Screen`) instead of a bare data payload — the exact same tile/event DSL, just returned as a standalone list of events for `ProcessData(processWith = "EVENT_RUNNER")` to run:

```kotlin
// Ktor route backing the SendNetworkRequest above
get("results") {
    val page = call.request.queryParameters.getOrFail<Int>("page")
    call.respond(
        EventList {
            RemoveTiles(trigger = EventTriggers.inline(), groupingTileId = "results_list", tileIds = listOf("loading"))
            AddTiles(trigger = EventTriggers.inline(), groupingTileId = "results_list") {
                // this page's real items
            }
            // Advances the SAME SendNetworkRequest to the next page — nothing else does this.
            // Skip it and every future scroll re-fetches page N forever.
            UpdateEvents(
                trigger = EventTriggers.inline(),
                updates = { update(eventId = "fetch_next_page", data = mapOf("url" to "/api/results?page=${page + 1}")) }
            )
        }
    )
}
```

**Gotchas:**
- **The page number only advances on success.** A failure response doesn't (can't, generically) know what "the next page" should be, so it leaves the `SendNetworkRequest`'s `url` untouched. A retry (manual `TriggerEvent(eventId = "fetch_next_page")` off a "Try again" button, or the list scrolling again) re-requests the *same* page. If a backend's failure logic is "this exact page always fails," page 3+ becomes unreachable — a demo/test endpoint simulating a one-time failure needs to track that it already failed once (e.g. an in-memory attempt counter keyed by page) so a retry of that same page can succeed.
- **Layout**: the lazy tile needs a bounded height (width for a `LazyRow`) to scroll: a fixed one, `fillVertically()`, or `weightVertically(1f)` directly on it inside a `Column`. With a wrapped height inside a scrollable parent every item is laid out at once, the end is always in view and the list asks for page after page.
- **Short pages and failures**: a page that does not push the end out of the threshold makes the list ask for the next one by itself. A failed page is not repeated: the trigger fires again when the user scrolls away from the end and back (or when your error tile's button re-fires the request).
- `considerLoadingItemAtEndOnThresholdReached` (default `true`) requires the item count to grow by *more* than the loading placeholder alone before re-firing — this is what stops the spinner itself from being mistaken for "the list grew." See `architecture.md` §4/§5 (`ThresholdReachedEffect`) for the full guard mechanics, including how it recovers after a failed page.

---

## 10. Reusable Compositions

### Tile composition

Extension function on `TileSchemaBuilderScope`. This is how you create reusable tile components:

```kotlin
fun TileSchemaBuilderScope.EnvironmentCard(
    id: String,
    name: String,
    onEditClick: EventSchemaBuilderScope.() -> Unit,
    onDeleteClick: EventSchemaBuilderScope.() -> Unit
) {
    Column(
        id = id,
        searchableTerms = listOf(name)  // enables an ancestor's filterChildrenByTerm to find this
    ) {
        Row(
            style = {
                size(width = fillHorizontally(), height = wrapVertically())
                padding(horizontal = 16, vertical = 8)
                background(color(themeColorSurface()))
                clip(roundedCornerShape(16))
            },
            arrangement = arrangeHorizontallySpacedBy(8),
            alignment = alignVerticallyToCenter()
        ) {
            val menuId = "menu_$id"
            SimpleText(text = name, style = { size(width = weightHorizontally(1f), height = wrapVertically()) })
            Menu(
                id = menuId,
                items = {
                    addMenuItem(id = "${menuId}_edit", label = "Edit", leadingIcon = icon("edit"))
                    addMenuItem(id = "${menuId}_delete", label = "Delete", leadingIcon = icon("delete"))
                },
                events = {
                    RunEvents(
                        trigger = EventTriggers.onMenuItemClick("${menuId}_edit"),
                        events = {
                            ToggleMenu(trigger = EventTriggers.inline(), menuId = menuId)
                            onEditClick()   // caller-injected events
                        }
                    )
                    RunEvents(
                        trigger = EventTriggers.onMenuItemClick("${menuId}_delete"),
                        events = {
                            ToggleMenu(trigger = EventTriggers.inline(), menuId = menuId)
                            onDeleteClick()
                        }
                    )
                }
            ) {
                IconButton(icon = icon("more_vert"), events = {
                    ToggleMenu(trigger = EventTriggers.onClick(), menuId = menuId)
                })
            }
        }
    }
}

// Usage
tiles = {
    LazyColumn(id = "env_list") {
        environments.forEach { env ->
            EnvironmentCard(
                id = "env_${env.id}",
                name = env.name,
                onEditClick = { Navigate(trigger = EventTriggers.inline(), destination = "edit_env", navigatorId = "main") },
                onDeleteClick = { SendNetworkRequest(trigger = EventTriggers.inline(), url = "/api/env/${env.id}", method = httpDelete()) }
            )
        }
    }
}
```

### Event composition

Extension function on `EventSchemaBuilderScope`, useful to bundle a recurring event pattern (auth headers, standard error handling) under one call:

```kotlin
fun EventSchemaBuilderScope.GetJson(
    trigger: EventTrigger,
    url: String,
    events: EventSchemaBuilderScope.() -> Unit = {}
) {
    SendNetworkRequest(
        trigger = trigger,
        url = url,
        method = httpGet(),
        headers = mapOf("Accept" to "application/json"),
        events = events
    )
}
```

---

## 11. Style Utilities (Quick Reference)

```kotlin
// Inside style = { } block:

// Sizes
fillHorizontally(max = 400)    // fill up to max dp
wrapHorizontally()
fixedHorizontally(120)
weightHorizontally(1f)         // flex weight (only inside Row/FlowRow children)
fillVertically()
wrapVertically()
fixedVertically(48)
weightVertically(1f)           // flex weight (only inside Column children)

// Radius shorthand
radius(all = 12)
radius(topStart = 16, topEnd = 16, bottomStart = 0, bottomEnd = 0)

// Shapes
circleShape()
rectangleShape()
roundedCornerShape(all = 8)
roundedCornerShape(topStart = 12, topEnd = 12, bottomStart = 0, bottomEnd = 0)
cutCornerShape(all = 8)
cutCornerShape(topStart = 12, topEnd = 12, bottomStart = 0, bottomEnd = 0)
roundedCornerPercentShape(all = 50)                  // percent 0..100 of the shorter side, clamped
roundedCornerPercentShape(cornerPercent(topStart = 25, topEnd = 25))
cutCornerPercentShape(all = 25)
themeShape(themeShapeMedium())                       // follows MaterialTheme.shapes

// Theme shape tokens
themeShapeExtraSmall()   themeShapeSmall()   themeShapeMedium()   themeShapeLarge()   themeShapeExtraLarge()
themeShapeLargeIncreased()  themeShapeExtraLargeIncreased()  themeShapeExtraExtraLarge()   // Material 3 Expressive, experimental

// Window insets
windowInsets(windowInsetsSystemBars())
windowInsets(windowInsetsIme())
windowInsets(windowInsetsNavigationBar())

// Position in the parent (Box / Column / Row — the alignment kind says which)
align(alignToTopEnd())
align(alignHorizontallyToEnd())
align(alignVerticallyToBottom())
matchParentSize()

// Effects
alpha(0.5f); rotate(45f); scale(x = 1.2f); translate(x = 20, y = 10)
shadow(elevation(8)); blur(8); aspectRatio(ratio = 1f); zIndex(1f)
```

> The cut-corner, percent and theme shape variants arrived in 2.0.0. A client older than 2.0.0 fails to decode a screen that uses one. Negative dp sizes resolve as `0` and percents are clamped to `0..100` on the client, so a wrong value never crashes rendering.

---

## 12. Critical Rules

1. **Always use utility functions — never raw enum/schema values.** Use `filledButton()` not `ButtonTileSchema.Type.FILLED`. Use `color("#hex")` not `ColorSchema.Hex(...)`. Use `typographyTitleMedium()` not `TypographySchema.TITLE_MEDIUM`. Use `alignHorizontallyToCenter()` not `AlignmentSchema.Horizontal.Center`. All helpers are listed in **Section 3** above, grouped by package.

2. **Never import builder classes — only import extension functions and top-level helpers.** The `ButtonTileSchemaBuilder` class is `internal`. The correct import is `import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button` (the extension fun), or use a wildcard `import dev.catbit.mosaic.server.builder.tile.builders.buttons.*`.

3. **Never use `snapshotLocals()` inside lambdas.** Call it BEFORE passing the lambda to `addBuilder()`. Doing it inside reads locals after the `CompositionLocalProvider` (which backs the server-side `BuildContext` mechanism) has already cleaned up.

4. **Always use `randomId()` for programmatically generated event IDs** — especially in reusable compositions where multiple instances may appear in the same tree.

5. **Segmented data: use the same segment key in both read and write.** `screenSegmentedData("form")` and `segmentedDataBase("auth")` are independent namespaces from each other.

6. **`filterChildrenByTerm` filtering on Column/Row/LazyColumn/LazyRow/Grid/FlexBox/FlowRow:** children with `searchableTerms = null` are excluded whenever a filter term is active. Only children with a non-null `searchableTerms` list are ever shown while filtering (case-insensitive substring match).

7. **`TriggerEvent`/`UpdateEvents` look up the target by id across the whole screen's tile tree** — but a `TilesManager` never searches into a child `NestedNavigationGraph`'s own screens, only upward toward its own parent screen. Targeting an event that lives inside a nested graph from outside it will not resolve.

8. **`EventRunner`s are suspend functions on the client** — this is client implementation detail, but it explains why chained events "just work" without you writing thread-hopping code in the DSL. Nothing on the server side needs to account for this.

9. **`UpdateTiles` with `incomingTileUpdateData()`**: the `incomingData` must be `Map<String, Any?>`. If the value might be a scalar, either use `TransformData` first to wrap it (`mapOf("field" to "<||>")`), or use `mappedIncomingTileUpdateData("field" to "<||>")` directly on the `update(...)` — no separate `TransformData` step needed. Either way, if the target tile field is `String` (e.g. `text`) but the resolved value isn't (e.g. an `Int` tick from `StartCountdownTimer`), use the `</.../>` delimiter instead of `<|...|>` (e.g. `"text" to "<//>"`) — otherwise the tile patch fails to decode.

10. **`EvaluateData` is complex** — it's a recursive sealed-expression tree. Study a couple of real examples in `references/events.md`'s `EvaluateData` entry before generating expressions with it.

11. **Every `EventTriggers.onXxx()` call is a plain value comparison, not a subscription.** A child only runs if its `trigger` is *structurally equal* to what the parent fired — a typo in a trigger name, or the wrong parameter on a parameterized trigger (`onNetworkResponse(200)` vs `onNetworkResponse(201)`), compiles fine and silently never fires. There's no compile-time or runtime check tying a parent's declared outcomes to what a child listens for.

---

## 13. See Also

For exhaustive field lists, DSL snippets and full trigger tables — the source of truth this skill's examples are drawn from:

- **`references/tiles.md`** (bundled with this skill) — every one of the 89 tile schemas: parameters, defaults, DSL snippet, triggers fired, behavioral notes.
- **`references/events.md`** (bundled with this skill) — every one of the 74 event schemas: parameters, defaults, DSL snippet, triggers fired, behavioral notes.
- **`mosaic` skill** — the mechanics behind everything in this skill (trigger matching, the data/cache layer, explicit/implicit mechanisms) — read this when you need to know *why*, not just *how*.
- **`mosaic-client` skill** — the client side of the framework: custom `TileRenderer`/`EventRunner`, and which of the mechanisms referenced above are actually reachable from third-party client code.
- **`mosaic-server-test` skill** — testing the screens this skill builds: run the real client offscreen against your Ktor module (`mosaicTest(ktorServer { module() }) { tile("save").click() ... }`), simulate devices, slow or offline networks and full disks, compare screenshots, and validate a `Screen` without a client (`assertValid()`: JSON round trip, duplicate ids, events waiting for triggers their parent never fires).

**Keeping this skill in sync:** any change to a Tile/Event's schema, builder, or behavior must update this file's affected example/table **and** the matching entry in `references/tiles.md` or `references/events.md` **and** the schema's own KDoc, in the same change — never just one of the three.
