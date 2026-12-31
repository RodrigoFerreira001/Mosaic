package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema.Style
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.MultiChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class ButtonsTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun buttonGroupPutsEveryParameterInItsField() = testCase {
        val expandedRatioValue = given { 165.5f }
        val arrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val verticalAlignmentValue = given { AlignmentSchema.Vertical.Bottom }
        val items: ButtonGroupItemSchemaBuilderScope.() -> Unit = given { { clickableItem(id = "grpA", label = "Grp A") } }

        val result = whenever {
            single {
                    ButtonGroup(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        expandedRatio = expandedRatioValue,
                        arrangement = arrangementValue,
                        verticalAlignment = verticalAlignmentValue,
                        items = items
                    )
                }
        }

        then {
            assertEquals(ButtonGroupTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    items = ButtonGroupItemSchemaBuilderScope().apply(items).build(),
                    expandedRatio = expandedRatioValue,
                    arrangement = arrangementValue,
                    verticalAlignment = verticalAlignmentValue
                ), result)
        }
    }

    @Test
    fun buttonGroupWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val items: ButtonGroupItemSchemaBuilderScope.() -> Unit = given { { clickableItem(id = "grpA", label = "Grp A") } }

        val result = whenever { single { ButtonGroup(id = "t", items = items) } }

        then {
            assertEquals(ButtonGroupTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    items = ButtonGroupItemSchemaBuilderScope().apply(items).build(),
                    expandedRatio = null,
                    arrangement = null,
                    verticalAlignment = null
                ), result)
        }
    }

    @Test
    fun buttonPutsEveryParameterInItsField() = testCase {
        val textValue = given { "text" }
        val iconValue = given { IconSchema(name = "icon", color = null, size = 175, style = IconSchema.Style.SHARP) }
        val buttonTypeValue = given { ButtonTileSchema.Type.TEXT }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(177, 177, 177, 177)) }
        val loadingValue = given { true }
        val enabledValue = given { false }
        val iconPositionValue = given { ButtonTileSchema.IconPosition.END }
        val colorsValue = given { ButtonColorsSchema(containerColor = ColorSchema.Hex("#0000B5")) }
        val elevationValue = given { ButtonElevationSchema(defaultElevation = ElevationSchema.Dp(182)) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#0000B7"), thickness = 183) }
        val contentPaddingValue = given { PaddingSchema(top = 184, end = 1184, bottom = 2184, start = 3184) }

        val result = whenever {
            single {
                    Button(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        text = textValue,
                        icon = iconValue,
                        buttonType = buttonTypeValue,
                        shape = shapeValue,
                        loading = loadingValue,
                        enabled = enabledValue,
                        iconPosition = iconPositionValue,
                        colors = colorsValue,
                        elevation = elevationValue,
                        border = borderValue,
                        contentPadding = contentPaddingValue
                    )
                }
        }

        then {
            assertEquals(ButtonTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    text = textValue,
                    icon = iconValue,
                    buttonType = buttonTypeValue,
                    shape = shapeValue,
                    loading = loadingValue,
                    enabled = enabledValue,
                    iconPosition = iconPositionValue,
                    colors = colorsValue,
                    elevation = elevationValue,
                    border = borderValue,
                    contentPadding = contentPaddingValue
                ), result)
        }
    }

    @Test
    fun buttonWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val textValue = given { "text" }

        val result = whenever { single { Button(id = "t", text = textValue) } }

        then {
            assertEquals(ButtonTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    text = textValue,
                    icon = null,
                    buttonType = filledButton(),
                    shape = null,
                    loading = false,
                    enabled = true,
                    iconPosition = iconAtStart(),
                    colors = null,
                    elevation = null,
                    border = null,
                    contentPadding = null
                ), result)
        }
    }

    @Test
    fun extendedFloatingActionButtonPutsEveryParameterInItsField() = testCase {
        val textValue = given { "text" }
        val iconValue = given { IconSchema(name = "icon", color = null, size = 191, style = IconSchema.Style.SHARP) }
        val expandedValue = given { true }
        val sizeValue = given { ExtendedFloatingActionButtonTileSchema.Size.LARGE }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(194, 194, 194, 194)) }
        val containerColorValue = given { ColorSchema.Hex("#0000C3") }
        val contentColorValue = given { ColorSchema.Hex("#0000C4") }
        val elevationValue = given { FloatingActionButtonElevationSchema(defaultElevation = ElevationSchema.Dp(197)) }

        val result = whenever {
            single {
                    ExtendedFloatingActionButton(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        text = textValue,
                        icon = iconValue,
                        expanded = expandedValue,
                        size = sizeValue,
                        shape = shapeValue,
                        containerColor = containerColorValue,
                        contentColor = contentColorValue,
                        elevation = elevationValue
                    )
                }
        }

        then {
            assertEquals(ExtendedFloatingActionButtonTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    text = textValue,
                    icon = iconValue,
                    expanded = expandedValue,
                    size = sizeValue,
                    shape = shapeValue,
                    containerColor = containerColorValue,
                    contentColor = contentColorValue,
                    elevation = elevationValue
                ), result)
        }
    }

    @Test
    fun extendedFloatingActionButtonWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val textValue = given { "text" }

        val result = whenever { single { ExtendedFloatingActionButton(id = "t", text = textValue) } }

        then {
            assertEquals(ExtendedFloatingActionButtonTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    text = textValue,
                    icon = null,
                    expanded = null,
                    size = defaultExtendedFloatingActionButton(),
                    shape = null,
                    containerColor = null,
                    contentColor = null,
                    elevation = null
                ), result)
        }
    }

    @Test
    fun floatingActionButtonMenuPutsEveryParameterInItsField() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 203, style = IconSchema.Style.SHARP) }
        val checkedIconValue = given { IconSchema(name = "checkedIcon", color = null, size = 204, style = IconSchema.Style.SHARP) }
        val expandedValue = given { false }
        val itemsAlignmentValue = given { AlignmentSchema.Horizontal.End }
        val buttonContainerColorValue = given { ColorSchema.Hex("#0000CF") }
        val buttonCheckedContainerColorValue = given { ColorSchema.Hex("#0000D0") }
        val sizeValue = given { FloatingActionButtonMenuTileSchema.Size.LARGE }
        val items: FabMenuItemSchemaBuilderScope.() -> Unit = given { { item(id = "fabA", label = "Fab A", icon = icon("fab")) } }

        val result = whenever {
            single {
                    FloatingActionButtonMenu(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        icon = iconValue,
                        checkedIcon = checkedIconValue,
                        expanded = expandedValue,
                        itemsAlignment = itemsAlignmentValue,
                        buttonContainerColor = buttonContainerColorValue,
                        buttonCheckedContainerColor = buttonCheckedContainerColorValue,
                        size = sizeValue,
                        items = items
                    )
                }
        }

        then {
            assertEquals(FloatingActionButtonMenuTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    icon = iconValue,
                    items = FabMenuItemSchemaBuilderScope().apply(items).build(),
                    checkedIcon = checkedIconValue,
                    expanded = expandedValue,
                    itemsAlignment = itemsAlignmentValue,
                    buttonContainerColor = buttonContainerColorValue,
                    buttonCheckedContainerColor = buttonCheckedContainerColorValue,
                    size = sizeValue
                ), result)
        }
    }

    @Test
    fun floatingActionButtonMenuWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 203, style = IconSchema.Style.SHARP) }
        val itemsAlignmentValue = given { AlignmentSchema.Horizontal.End }
        val items: FabMenuItemSchemaBuilderScope.() -> Unit = given { { item(id = "fabA", label = "Fab A", icon = icon("fab")) } }

        val result = whenever { single { FloatingActionButtonMenu(id = "t", icon = iconValue, items = items) } }

        then {
            assertEquals(FloatingActionButtonMenuTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    icon = iconValue,
                    items = FabMenuItemSchemaBuilderScope().apply(items).build(),
                    checkedIcon = null,
                    expanded = null,
                    itemsAlignment = null,
                    buttonContainerColor = null,
                    buttonCheckedContainerColor = null,
                    size = null
                ), result)
        }
    }

    @Test
    fun floatingActionButtonPutsEveryParameterInItsField() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 216, style = IconSchema.Style.SHARP) }
        val sizeValue = given { FloatingActionButtonTileSchema.Size.EXPRESSIVE_MEDIUM }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(218, 218, 218, 218)) }
        val containerColorValue = given { ColorSchema.Hex("#0000DB") }
        val contentColorValue = given { ColorSchema.Hex("#0000DC") }
        val elevationValue = given { FloatingActionButtonElevationSchema(defaultElevation = ElevationSchema.Dp(221)) }

        val result = whenever {
            single {
                    FloatingActionButton(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        icon = iconValue,
                        size = sizeValue,
                        shape = shapeValue,
                        containerColor = containerColorValue,
                        contentColor = contentColorValue,
                        elevation = elevationValue
                    )
                }
        }

        then {
            assertEquals(FloatingActionButtonTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    icon = iconValue.copy(size = 28),
                    size = sizeValue,
                    shape = shapeValue,
                    containerColor = containerColorValue,
                    contentColor = contentColorValue,
                    elevation = elevationValue
                ), result)
        }
    }

    @Test
    fun floatingActionButtonWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 216, style = IconSchema.Style.SHARP) }

        val result = whenever { single { FloatingActionButton(id = "t", icon = iconValue) } }

        then {
            assertEquals(FloatingActionButtonTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    icon = iconValue.copy(size = 24),
                    size = FloatingActionButtonTileSchema.Size.DEFAULT,
                    shape = null,
                    containerColor = null,
                    contentColor = null,
                    elevation = null
                ), result)
        }
    }

    @Test
    fun iconButtonPutsEveryParameterInItsField() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 227, style = IconSchema.Style.SHARP) }
        val buttonTypeValue = given { IconButtonTileSchema.Type.OUTLINED }
        val loadingValue = given { true }
        val enabledValue = given { false }
        val colorsValue = given { IconButtonColorsSchema(containerColor = ColorSchema.Hex("#0000E7")) }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(232, 232, 232, 232)) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#0000E9"), thickness = 233) }
        val badge: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "badge", text = "badge") } }

        val result = whenever {
            single {
                    IconButton(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        icon = iconValue,
                        buttonType = buttonTypeValue,
                        loading = loadingValue,
                        enabled = enabledValue,
                        colors = colorsValue,
                        shape = shapeValue,
                        border = borderValue,
                        badge = badge
                    )
                }
        }

        then {
            assertEquals(IconButtonTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    icon = iconValue,
                    buttonType = buttonTypeValue,
                    loading = loadingValue,
                    enabled = enabledValue,
                    colors = colorsValue,
                    shape = shapeValue,
                    border = borderValue,
                    badge = TileSchemaBuilderScope().apply(badge).build().single()
                ), result)
        }
    }

    @Test
    fun iconButtonWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 227, style = IconSchema.Style.SHARP) }

        val result = whenever { single { IconButton(id = "t", icon = iconValue) } }

        then {
            assertEquals(IconButtonTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    icon = iconValue,
                    buttonType = defaultIconButton(),
                    loading = false,
                    enabled = true,
                    colors = null,
                    shape = null,
                    border = null,
                    badge = null
                ), result)
        }
    }

    @Test
    fun iconToggleButtonPutsEveryParameterInItsField() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 240, style = IconSchema.Style.SHARP) }
        val checkedValue = given { true }
        val checkedIconValue = given { IconSchema(name = "checkedIcon", color = null, size = 242, style = IconSchema.Style.SHARP) }
        val enabledValue = given { false }
        val buttonTypeValue = given { IconToggleButtonTileSchema.Type.OUTLINED }
        val colorsValue = given { IconToggleButtonColorsSchema(containerColor = ColorSchema.Hex("#0000F5")) }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(246, 246, 246, 246)) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#0000F7"), thickness = 247) }

        val result = whenever {
            single {
                    IconToggleButton(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        icon = iconValue,
                        checked = checkedValue,
                        checkedIcon = checkedIconValue,
                        enabled = enabledValue,
                        buttonType = buttonTypeValue,
                        colors = colorsValue,
                        shape = shapeValue,
                        border = borderValue
                    )
                }
        }

        then {
            assertEquals(IconToggleButtonTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    icon = iconValue,
                    checked = checkedValue,
                    checkedIcon = checkedIconValue,
                    enabled = enabledValue,
                    buttonType = buttonTypeValue,
                    colors = colorsValue,
                    shape = shapeValue,
                    border = borderValue
                ), result)
        }
    }

    @Test
    fun iconToggleButtonWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 240, style = IconSchema.Style.SHARP) }
        val checkedValue = given { true }
        val checkedIconValue = given { IconSchema(name = "checkedIcon", color = null, size = 242, style = IconSchema.Style.SHARP) }

        val result = whenever { single { IconToggleButton(id = "t", icon = iconValue, checked = checkedValue) } }

        then {
            assertEquals(IconToggleButtonTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    icon = iconValue,
                    checked = checkedValue,
                    checkedIcon = null,
                    enabled = null,
                    buttonType = defaultIconToggleButton(),
                    colors = null,
                    shape = null,
                    border = null
                ), result)
        }
    }

    @Test
    fun multiChoiceSegmentedButtonRowPutsEveryParameterInItsField() = testCase {
        val checkedItemIdsValue = given { persistentListOf("checkedItemIds1", "checkedItemIds2") }
        val spaceValue = given { 254 }
        val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit = given { { item(id = "segA", label = "Seg A") } }

        val result = whenever {
            single {
                    MultiChoiceSegmentedButtonRow(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        checkedItemIds = checkedItemIdsValue,
                        space = spaceValue,
                        items = items
                    )
                }
        }

        then {
            assertEquals(MultiChoiceSegmentedButtonRowTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
                    checkedItemIds = checkedItemIdsValue,
                    space = spaceValue
                ), result)
        }
    }

    @Test
    fun multiChoiceSegmentedButtonRowWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit = given { { item(id = "segA", label = "Seg A") } }

        val result = whenever { single { MultiChoiceSegmentedButtonRow(id = "t", items = items) } }

        then {
            assertEquals(MultiChoiceSegmentedButtonRowTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
                    checkedItemIds = null,
                    space = null
                ), result)
        }
    }

    @Test
    fun singleChoiceSegmentedButtonRowPutsEveryParameterInItsField() = testCase {
        val selectedItemIdValue = given { "selectedItemId" }
        val spaceValue = given { 262 }
        val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit = given { { item(id = "segA", label = "Seg A") } }

        val result = whenever {
            single {
                    SingleChoiceSegmentedButtonRow(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        selectedItemId = selectedItemIdValue,
                        space = spaceValue,
                        items = items
                    )
                }
        }

        then {
            assertEquals(SingleChoiceSegmentedButtonRowTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = selectedItemIdValue,
                    space = spaceValue
                ), result)
        }
    }

    @Test
    fun singleChoiceSegmentedButtonRowWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit = given { { item(id = "segA", label = "Seg A") } }

        val result = whenever { single { SingleChoiceSegmentedButtonRow(id = "t", items = items) } }

        then {
            assertEquals(SingleChoiceSegmentedButtonRowTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = null,
                    space = null
                ), result)
        }
    }

    @Test
    fun splitButtonPutsEveryParameterInItsField() = testCase {
        val textValue = given { "text" }
        val iconValue = given { IconSchema(name = "icon", color = null, size = 270, style = IconSchema.Style.SHARP) }
        val buttonTypeValue = given { SplitButtonTileSchema.Type.OUTLINED }
        val sizeValue = given { SplitButtonTileSchema.Size.EXTRA_LARGE }
        val enabledValue = given { true }
        val items: SplitButtonItemSchemaBuilderScope.() -> Unit = given { { item(id = "splA", label = "Spl A") } }

        val result = whenever {
            single {
                    SplitButton(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        text = textValue,
                        icon = iconValue,
                        buttonType = buttonTypeValue,
                        size = sizeValue,
                        enabled = enabledValue,
                        items = items
                    )
                }
        }

        then {
            assertEquals(SplitButtonTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    text = textValue,
                    items = SplitButtonItemSchemaBuilderScope().apply(items).build(),
                    icon = iconValue,
                    buttonType = buttonTypeValue,
                    size = sizeValue,
                    enabled = enabledValue
                ), result)
        }
    }

    @Test
    fun splitButtonWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val textValue = given { "text" }
        val items: SplitButtonItemSchemaBuilderScope.() -> Unit = given { { item(id = "splA", label = "Spl A") } }

        val result = whenever { single { SplitButton(id = "t", text = textValue, items = items) } }

        then {
            assertEquals(SplitButtonTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    text = textValue,
                    items = SplitButtonItemSchemaBuilderScope().apply(items).build(),
                    icon = null,
                    buttonType = filledSplitButton(),
                    size = smallSplitButton(),
                    enabled = null
                ), result)
        }
    }

    @Test
    fun toggleButtonPutsEveryParameterInItsField() = testCase {
        val checkedValue = given { false }
        val textValue = given { "text" }
        val iconValue = given { IconSchema(name = "icon", color = null, size = 282, style = IconSchema.Style.SHARP) }
        val enabledValue = given { true }
        val buttonTypeValue = given { ToggleButtonTileSchema.Type.OUTLINED }
        val shapesValue = given { ToggleButtonShapesSchema(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(285, 285, 285, 285))) }
        val colorsValue = given { ToggleButtonColorsSchema(containerColor = ColorSchema.Hex("#00011E")) }
        val elevationValue = given { ButtonElevationSchema(defaultElevation = ElevationSchema.Dp(287)) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#000120"), thickness = 288) }
        val contentPaddingValue = given { PaddingSchema(top = 289, end = 1289, bottom = 2289, start = 3289) }

        val result = whenever {
            single {
                    ToggleButton(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        checked = checkedValue,
                        text = textValue,
                        icon = iconValue,
                        enabled = enabledValue,
                        buttonType = buttonTypeValue,
                        shapes = shapesValue,
                        colors = colorsValue,
                        elevation = elevationValue,
                        border = borderValue,
                        contentPadding = contentPaddingValue
                    )
                }
        }

        then {
            assertEquals(ToggleButtonTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    checked = checkedValue,
                    text = textValue,
                    icon = iconValue,
                    enabled = enabledValue,
                    buttonType = buttonTypeValue,
                    shapes = shapesValue,
                    colors = colorsValue,
                    elevation = elevationValue,
                    border = borderValue,
                    contentPadding = contentPaddingValue
                ), result)
        }
    }

    @Test
    fun toggleButtonWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val checkedValue = given { false }

        val result = whenever { single { ToggleButton(id = "t", checked = checkedValue) } }

        then {
            assertEquals(ToggleButtonTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    checked = checkedValue,
                    text = null,
                    icon = null,
                    enabled = null,
                    buttonType = defaultToggleButton(),
                    shapes = null,
                    colors = null,
                    elevation = null,
                    border = null,
                    contentPadding = null
                ), result)
        }
    }
}
