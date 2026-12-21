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
    fun buttonGroupPutsEveryParameterInItsField() {
        val expandedRatioValue = 165.5f
        val arrangementValue = ArrangementSchema.HorizontalOrVertical.SpaceAround
        val verticalAlignmentValue = AlignmentSchema.Vertical.Bottom
        val items: ButtonGroupItemSchemaBuilderScope.() -> Unit = { clickableItem(id = "grpA", label = "Grp A") }
        assertEquals(
            ButtonGroupTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                items = ButtonGroupItemSchemaBuilderScope().apply(items).build(),
                expandedRatio = expandedRatioValue,
                arrangement = arrangementValue,
                verticalAlignment = verticalAlignmentValue
            ),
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
        )
    }

    @Test
    fun buttonGroupWithOnlyTheRequiredParametersTakesItsDefaults() {
        val items: ButtonGroupItemSchemaBuilderScope.() -> Unit = { clickableItem(id = "grpA", label = "Grp A") }
        assertEquals(
            ButtonGroupTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                items = ButtonGroupItemSchemaBuilderScope().apply(items).build(),
                expandedRatio = null,
                arrangement = null,
                verticalAlignment = null
            ),
            single { ButtonGroup(id = "t", items = items) }
        )
    }

    @Test
    fun buttonPutsEveryParameterInItsField() {
        val textValue = "text"
        val iconValue = IconSchema(name = "icon", color = null, size = 175, style = IconSchema.Style.SHARP)
        val buttonTypeValue = ButtonTileSchema.Type.TEXT
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(177, 177, 177, 177))
        val loadingValue = true
        val enabledValue = false
        val iconPositionValue = ButtonTileSchema.IconPosition.END
        val colorsValue = ButtonColorsSchema(containerColor = ColorSchema.Hex("#0000B5"))
        val elevationValue = ButtonElevationSchema(defaultElevation = ElevationSchema.Dp(182))
        val borderValue = BorderStrokeSchema(color = ColorSchema.Hex("#0000B7"), thickness = 183)
        val contentPaddingValue = PaddingSchema(top = 184, end = 1184, bottom = 2184, start = 3184)
        assertEquals(
            ButtonTileSchema(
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
            ),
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
        )
    }

    @Test
    fun buttonWithOnlyTheRequiredParametersTakesItsDefaults() {
        val textValue = "text"
        assertEquals(
            ButtonTileSchema(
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
            ),
            single { Button(id = "t", text = textValue) }
        )
    }

    @Test
    fun extendedFloatingActionButtonPutsEveryParameterInItsField() {
        val textValue = "text"
        val iconValue = IconSchema(name = "icon", color = null, size = 191, style = IconSchema.Style.SHARP)
        val expandedValue = true
        val sizeValue = ExtendedFloatingActionButtonTileSchema.Size.LARGE
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(194, 194, 194, 194))
        val containerColorValue = ColorSchema.Hex("#0000C3")
        val contentColorValue = ColorSchema.Hex("#0000C4")
        val elevationValue = FloatingActionButtonElevationSchema(defaultElevation = ElevationSchema.Dp(197))
        assertEquals(
            ExtendedFloatingActionButtonTileSchema(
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
            ),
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
        )
    }

    @Test
    fun extendedFloatingActionButtonWithOnlyTheRequiredParametersTakesItsDefaults() {
        val textValue = "text"
        assertEquals(
            ExtendedFloatingActionButtonTileSchema(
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
            ),
            single { ExtendedFloatingActionButton(id = "t", text = textValue) }
        )
    }

    @Test
    fun floatingActionButtonMenuPutsEveryParameterInItsField() {
        val iconValue = IconSchema(name = "icon", color = null, size = 203, style = IconSchema.Style.SHARP)
        val checkedIconValue = IconSchema(name = "checkedIcon", color = null, size = 204, style = IconSchema.Style.SHARP)
        val expandedValue = false
        val itemsAlignmentValue = AlignmentSchema.Horizontal.End
        val buttonContainerColorValue = ColorSchema.Hex("#0000CF")
        val buttonCheckedContainerColorValue = ColorSchema.Hex("#0000D0")
        val sizeValue = FloatingActionButtonMenuTileSchema.Size.LARGE
        val items: FabMenuItemSchemaBuilderScope.() -> Unit = { item(id = "fabA", label = "Fab A", icon = icon("fab")) }
        assertEquals(
            FloatingActionButtonMenuTileSchema(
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
            ),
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
        )
    }

    @Test
    fun floatingActionButtonMenuWithOnlyTheRequiredParametersTakesItsDefaults() {
        val iconValue = IconSchema(name = "icon", color = null, size = 203, style = IconSchema.Style.SHARP)
        val itemsAlignmentValue = AlignmentSchema.Horizontal.End
        val items: FabMenuItemSchemaBuilderScope.() -> Unit = { item(id = "fabA", label = "Fab A", icon = icon("fab")) }
        assertEquals(
            FloatingActionButtonMenuTileSchema(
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
            ),
            single { FloatingActionButtonMenu(id = "t", icon = iconValue, items = items) }
        )
    }

    @Test
    fun floatingActionButtonPutsEveryParameterInItsField() {
        val iconValue = IconSchema(name = "icon", color = null, size = 216, style = IconSchema.Style.SHARP)
        val sizeValue = FloatingActionButtonTileSchema.Size.EXPRESSIVE_MEDIUM
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(218, 218, 218, 218))
        val containerColorValue = ColorSchema.Hex("#0000DB")
        val contentColorValue = ColorSchema.Hex("#0000DC")
        val elevationValue = FloatingActionButtonElevationSchema(defaultElevation = ElevationSchema.Dp(221))
        assertEquals(
            FloatingActionButtonTileSchema(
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
            ),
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
        )
    }

    @Test
    fun floatingActionButtonWithOnlyTheRequiredParametersTakesItsDefaults() {
        val iconValue = IconSchema(name = "icon", color = null, size = 216, style = IconSchema.Style.SHARP)
        assertEquals(
            FloatingActionButtonTileSchema(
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
            ),
            single { FloatingActionButton(id = "t", icon = iconValue) }
        )
    }

    @Test
    fun iconButtonPutsEveryParameterInItsField() {
        val iconValue = IconSchema(name = "icon", color = null, size = 227, style = IconSchema.Style.SHARP)
        val buttonTypeValue = IconButtonTileSchema.Type.OUTLINED
        val loadingValue = true
        val enabledValue = false
        val colorsValue = IconButtonColorsSchema(containerColor = ColorSchema.Hex("#0000E7"))
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(232, 232, 232, 232))
        val borderValue = BorderStrokeSchema(color = ColorSchema.Hex("#0000E9"), thickness = 233)
        val badge: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "badge", text = "badge") }
        assertEquals(
            IconButtonTileSchema(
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
            ),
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
        )
    }

    @Test
    fun iconButtonWithOnlyTheRequiredParametersTakesItsDefaults() {
        val iconValue = IconSchema(name = "icon", color = null, size = 227, style = IconSchema.Style.SHARP)
        assertEquals(
            IconButtonTileSchema(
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
            ),
            single { IconButton(id = "t", icon = iconValue) }
        )
    }

    @Test
    fun iconToggleButtonPutsEveryParameterInItsField() {
        val iconValue = IconSchema(name = "icon", color = null, size = 240, style = IconSchema.Style.SHARP)
        val checkedValue = true
        val checkedIconValue = IconSchema(name = "checkedIcon", color = null, size = 242, style = IconSchema.Style.SHARP)
        val enabledValue = false
        val buttonTypeValue = IconToggleButtonTileSchema.Type.OUTLINED
        val colorsValue = IconToggleButtonColorsSchema(containerColor = ColorSchema.Hex("#0000F5"))
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(246, 246, 246, 246))
        val borderValue = BorderStrokeSchema(color = ColorSchema.Hex("#0000F7"), thickness = 247)
        assertEquals(
            IconToggleButtonTileSchema(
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
            ),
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
        )
    }

    @Test
    fun iconToggleButtonWithOnlyTheRequiredParametersTakesItsDefaults() {
        val iconValue = IconSchema(name = "icon", color = null, size = 240, style = IconSchema.Style.SHARP)
        val checkedValue = true
        val checkedIconValue = IconSchema(name = "checkedIcon", color = null, size = 242, style = IconSchema.Style.SHARP)
        assertEquals(
            IconToggleButtonTileSchema(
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
            ),
            single { IconToggleButton(id = "t", icon = iconValue, checked = checkedValue) }
        )
    }

    @Test
    fun multiChoiceSegmentedButtonRowPutsEveryParameterInItsField() {
        val checkedItemIdsValue = persistentListOf("checkedItemIds1", "checkedItemIds2")
        val spaceValue = 254
        val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit = { item(id = "segA", label = "Seg A") }
        assertEquals(
            MultiChoiceSegmentedButtonRowTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
                checkedItemIds = checkedItemIdsValue,
                space = spaceValue
            ),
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
        )
    }

    @Test
    fun multiChoiceSegmentedButtonRowWithOnlyTheRequiredParametersTakesItsDefaults() {
        val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit = { item(id = "segA", label = "Seg A") }
        assertEquals(
            MultiChoiceSegmentedButtonRowTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
                checkedItemIds = null,
                space = null
            ),
            single { MultiChoiceSegmentedButtonRow(id = "t", items = items) }
        )
    }

    @Test
    fun singleChoiceSegmentedButtonRowPutsEveryParameterInItsField() {
        val selectedItemIdValue = "selectedItemId"
        val spaceValue = 262
        val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit = { item(id = "segA", label = "Seg A") }
        assertEquals(
            SingleChoiceSegmentedButtonRowTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
                selectedItemId = selectedItemIdValue,
                space = spaceValue
            ),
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
        )
    }

    @Test
    fun singleChoiceSegmentedButtonRowWithOnlyTheRequiredParametersTakesItsDefaults() {
        val items: SegmentedButtonItemSchemaBuilderScope.() -> Unit = { item(id = "segA", label = "Seg A") }
        assertEquals(
            SingleChoiceSegmentedButtonRowTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                items = SegmentedButtonItemSchemaBuilderScope().apply(items).build(),
                selectedItemId = null,
                space = null
            ),
            single { SingleChoiceSegmentedButtonRow(id = "t", items = items) }
        )
    }

    @Test
    fun splitButtonPutsEveryParameterInItsField() {
        val textValue = "text"
        val iconValue = IconSchema(name = "icon", color = null, size = 270, style = IconSchema.Style.SHARP)
        val buttonTypeValue = SplitButtonTileSchema.Type.OUTLINED
        val sizeValue = SplitButtonTileSchema.Size.EXTRA_LARGE
        val enabledValue = true
        val items: SplitButtonItemSchemaBuilderScope.() -> Unit = { item(id = "splA", label = "Spl A") }
        assertEquals(
            SplitButtonTileSchema(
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
            ),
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
        )
    }

    @Test
    fun splitButtonWithOnlyTheRequiredParametersTakesItsDefaults() {
        val textValue = "text"
        val items: SplitButtonItemSchemaBuilderScope.() -> Unit = { item(id = "splA", label = "Spl A") }
        assertEquals(
            SplitButtonTileSchema(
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
            ),
            single { SplitButton(id = "t", text = textValue, items = items) }
        )
    }

    @Test
    fun toggleButtonPutsEveryParameterInItsField() {
        val checkedValue = false
        val textValue = "text"
        val iconValue = IconSchema(name = "icon", color = null, size = 282, style = IconSchema.Style.SHARP)
        val enabledValue = true
        val buttonTypeValue = ToggleButtonTileSchema.Type.OUTLINED
        val shapesValue = ToggleButtonShapesSchema(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(285, 285, 285, 285)))
        val colorsValue = ToggleButtonColorsSchema(containerColor = ColorSchema.Hex("#00011E"))
        val elevationValue = ButtonElevationSchema(defaultElevation = ElevationSchema.Dp(287))
        val borderValue = BorderStrokeSchema(color = ColorSchema.Hex("#000120"), thickness = 288)
        val contentPaddingValue = PaddingSchema(top = 289, end = 1289, bottom = 2289, start = 3289)
        assertEquals(
            ToggleButtonTileSchema(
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
            ),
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
        )
    }

    @Test
    fun toggleButtonWithOnlyTheRequiredParametersTakesItsDefaults() {
        val checkedValue = false
        assertEquals(
            ToggleButtonTileSchema(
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
            ),
            single { ToggleButton(id = "t", checked = checkedValue) }
        )
    }
}
