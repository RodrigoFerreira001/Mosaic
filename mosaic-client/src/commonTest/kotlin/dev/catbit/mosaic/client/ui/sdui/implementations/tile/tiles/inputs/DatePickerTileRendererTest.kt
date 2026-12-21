package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.test.isDialog
import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.extensions.dialogProperties
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.date_picker.DatePickerTileRenderer
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DatePickerTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DatePickerTileRendererTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val editable = SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)

    private fun datePicker(
        expanded: Boolean = true,
        selectedDate: String? = "2024-05-17",
        events: List<EventSchema>? = null,
        label: String? = null,
        colors: TextFieldColorsSchema? = null,
        shape: ShapeSchema? = null,
        dialogShape: ShapeSchema? = null,
        pickerColors: DatePickerColorsSchema? = null,
        pickerTitle: String? = null,
        pickerHeadline: String? = null,
        pickerShowModeToggle: Boolean? = null,
        yearRange: DatePickerTileSchema.YearRange? = null,
        displayMode: DatePickerTileSchema.DisplayMode? = null
    ) = DatePickerTileSchema(
        id = "date_picker",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        expanded = expanded,
        selectedDate = selectedDate,
        enabled = true,
        kind = DatePickerTileSchema.Kind.OUTLINED,
        confirmLabel = "OK",
        cancelLabel = "Cancel",
        supportingText = null,
        state = DatePickerTileSchema.State.NORMAL,
        iconStyle = DatePickerTileSchema.Style.OUTLINED,
        label = label,
        shape = shape,
        colors = colors,
        dialogShape = dialogShape,
        pickerColors = pickerColors,
        pickerTitle = pickerTitle,
        pickerHeadline = pickerHeadline,
        pickerShowModeToggle = pickerShowModeToggle,
        yearRange = yearRange,
        displayMode = displayMode
    )

    private val selectedDay = hasText("Friday", substring = true) and hasText("17", substring = true)

    private fun PixelMap.matching(color: Color): List<Pair<Int, Int>> =
        (0 until height).flatMap { y -> (0 until width).filter { x -> at(x, y) == color }.map { x -> x to y } }

    private suspend fun TileSwitcher<DatePickerTileSchema>.anchorPixels(tile: DatePickerTileSchema) = withTile(tile) { onNode(editable).captureToImage().toPixelMap() }

    @Test
    fun theAnchorShowsItsLabel() = tileTest(DatePickerTileRenderer) {
        withTile(datePicker(expanded = false, label = "Birthday")) {
            onAllNodes(hasText("Birthday"))[0].assertExists()
        }
    }

    @Test
    fun theAnchorContainerColorFromColorsPaintsTheField() = tileTest(DatePickerTileRenderer) {
        val pixels = anchorPixels(datePicker(expanded = false, colors = TextFieldColorsSchema(unfocusedContainerColor = red)))

        assertEquals(redColor, pixels.at(pixels.width - 6, pixels.height / 2))
    }

    @Test
    fun anAnchorShapeReachesTheCorner() = tileTest(DatePickerTileRenderer) {
        val colors = TextFieldColorsSchema(unfocusedContainerColor = red)
        val rectangle = anchorPixels(datePicker(expanded = false, colors = colors, shape = ShapeSchema.Rectangle))
        val default = anchorPixels(datePicker(expanded = false, colors = colors))

        assertEquals(redColor, rectangle.at(1, 1))
        assertNotEquals(redColor, default.at(1, 1))
    }

    @Test
    fun aCustomPickerTitleReplacesTheDefaultOne() = tileTest(DatePickerTileRenderer) {
        val custom = withTile(datePicker(pickerTitle = "Choose a day")) {
            onAllNodes(hasText("Choose a day")).fetchSemanticsNodes().size
        }
        val default = withTile(datePicker()) { onAllNodes(hasText("Choose a day")).fetchSemanticsNodes().size }

        assertEquals(1, custom)
        assertEquals(0, default)
    }

    @Test
    fun aCustomPickerHeadlineReplacesTheSelectedDate() = tileTest(DatePickerTileRenderer) {
        val custom = withTile(datePicker(pickerHeadline = "Your birthday")) {
            onAllNodes(hasText("Your birthday")).fetchSemanticsNodes().size
        }

        assertEquals(1, custom)
    }

    @Test
    fun theSelectedDayContainerColorPaintsTheSelectedDay() = tileTest(DatePickerTileRenderer) {
        val colored = withTile(datePicker(pickerColors = DatePickerColorsSchema(selectedDayContainerColor = red))) {
            onNode(selectedDay).captureToImage().toPixelMap()
        }
        val default = withTile(datePicker()) { onNode(selectedDay).captureToImage().toPixelMap() }

        assertTrue(colored.matching(redColor).isNotEmpty())
        assertTrue(default.matching(redColor).isEmpty())
    }

    @Test
    fun theDialogShapeReachesTheDialogCorner() = tileTest(DatePickerTileRenderer) {
        val colors = DatePickerColorsSchema(containerColor = red)
        suspend fun dialogCorner(shape: ShapeSchema?) = withTile(datePicker(pickerColors = colors, dialogShape = shape)) {
            val pixels = onNode(isDialog()).captureToImage().toPixelMap()
            val red = pixels.matching(redColor)
            red to (red.minOf { it.first } to red.minOf { it.second })
        }

        val (rectangle, rectangleCorner) = dialogCorner(ShapeSchema.Rectangle)
        val (rounded, roundedCorner) = dialogCorner(ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE))

        assertTrue(rectangle.contains(rectangleCorner))
        assertFalse(rounded.contains(roundedCorner))
    }

    @Test
    fun theYearRangeLimitsTheSelectableYears() = tileTest(DatePickerTileRenderer) {
        val range = DatePickerTileSchema.YearRange(2020, 2022)
        val (inRange, outOfRange) = withTile(datePicker(selectedDate = "2021-05-17", yearRange = range)) {
            onNode(hasContentDescription("Switch to selecting a year", substring = true)).performClick()
            onAllNodes(hasText("Navigate to year 2022")).fetchSemanticsNodes().size to onAllNodes(hasText("Navigate to year 2023")).fetchSemanticsNodes().size
        }

        assertTrue(inRange > 0)
        assertEquals(0, outOfRange)
    }

    @Test
    fun withoutAYearRangeTheDefaultRangeAppliesToYears() = tileTest(DatePickerTileRenderer) {
        val outOfCustomRange = withTile(datePicker(selectedDate = "2021-05-17")) {
            onNode(hasContentDescription("Switch to selecting a year", substring = true)).performClick()
            onAllNodes(hasText("Navigate to year 2023")).fetchSemanticsNodes().size
        }

        assertTrue(outOfCustomRange > 0)
    }

    @Test
    fun theInputDisplayModeStartsTheOpenedPickerAsAnInput() = tileTest(DatePickerTileRenderer) {
        val picker = withTile(datePicker()) { onAllNodes(editable).fetchSemanticsNodes().size }
        val input = withTile(datePicker(displayMode = DatePickerTileSchema.DisplayMode.INPUT)) {
            onAllNodes(editable).fetchSemanticsNodes().size
        }

        assertEquals(input, picker + 1)
    }

    @Test
    fun hidingTheModeToggleRemovesOneClickTarget() = tileTest(DatePickerTileRenderer) {
        val shown = withTile(datePicker()) { onAllNodes(hasClickAction()).fetchSemanticsNodes().size }
        val hidden = withTile(datePicker(pickerShowModeToggle = false)) { onAllNodes(hasClickAction()).fetchSemanticsNodes().size }

        assertEquals(shown - 1, hidden)
    }

    @Test
    fun confirmingAStyledPickerStillFiresTheDateSelectedTrigger() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onSelected = TriggerEventEventSchema("e", EventTriggers.onDateSelected(), null, "target")

        renderTile(
            DatePickerTileRenderer,
            datePicker(events = listOf(onSelected), pickerColors = DatePickerColorsSchema(selectedDayContainerColor = red)),
            onEvent = { received += it }
        )
        onNode(hasText("OK")).performClick()
        waitForIdle()

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().single { it.events.isNotEmpty() }
        assertEquals(listOf<EventSchema>(onSelected), fired.events)
        assertEquals("2024-05-17", fired.data)
    }

    @Test
    fun anAbsentDismissFlagIsTrueAndAGivenOneIsKept() {
        val default = dialogProperties(null, null)
        val closedOutside = dialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
        val closedBack = dialogProperties(dismissOnBackPress = false, dismissOnClickOutside = true)

        assertTrue(default.dismissOnBackPress && default.dismissOnClickOutside)
        assertFalse(default.usePlatformDefaultWidth)
        assertFalse(closedOutside.dismissOnClickOutside)
        assertTrue(closedOutside.dismissOnBackPress)
        assertFalse(closedBack.dismissOnBackPress)
        assertTrue(closedBack.dismissOnClickOutside)
    }
}
