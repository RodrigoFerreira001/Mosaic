package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.test.isDialog
import kotlinx.coroutines.test.TestResult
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
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.time_picker.TimePickerTileRenderer
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimePickerTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TimePickerTileRendererTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val editable = SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)

    private fun timePicker(
        expanded: Boolean = true,
        selectedTime: String? = "09:30",
        events: List<EventSchema>? = null,
        label: String? = null,
        colors: TextFieldColorsSchema? = null,
        shape: ShapeSchema? = null,
        dialogShape: ShapeSchema? = null,
        dialogContainerColor: ColorSchema? = null,
        dialogTitle: String? = null,
        pickerColors: TimePickerColorsSchema? = null,
        pickerLayoutType: TimePickerTileSchema.LayoutType? = null,
        is24Hour: Boolean? = null
    ) = TimePickerTileSchema(
        id = "time_picker",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        expanded = expanded,
        selectedTime = selectedTime,
        enabled = true,
        kind = TimePickerTileSchema.Kind.OUTLINED,
        confirmLabel = "OK",
        cancelLabel = "Cancel",
        supportingText = null,
        state = TimePickerTileSchema.State.NORMAL,
        iconStyle = TimePickerTileSchema.Style.OUTLINED,
        label = label,
        shape = shape,
        colors = colors,
        dialogShape = dialogShape,
        dialogContainerColor = dialogContainerColor,
        dialogTitle = dialogTitle,
        pickerColors = pickerColors,
        pickerLayoutType = pickerLayoutType,
        is24Hour = is24Hour
    )

    private fun PixelMap.matching(color: Color): List<Pair<Int, Int>> =
        (0 until height).flatMap { y -> (0 until width).filter { x -> at(x, y) == color }.map { x -> x to y } }

    private suspend fun TileSwitcher<TimePickerTileSchema>.anchorPixels(tile: TimePickerTileSchema) = withTile(tile) { onNode(editable).captureToImage().toPixelMap() }

    private suspend fun TileSwitcher<TimePickerTileSchema>.dialogPixels(tile: TimePickerTileSchema) = withTile(tile) {
        onNode(isDialog()).captureToImage().toPixelMap()
    }

    private fun PixelMap.boundsOf(color: Color): Pair<Int, Int> {
        val found = matching(color)
        return (found.maxOf { it.first } - found.minOf { it.first }) to (found.maxOf { it.second } - found.minOf { it.second })
    }

    @Test
    fun theAnchorShowsItsLabel() = tileTest(TimePickerTileRenderer) {
        withTile(timePicker(expanded = false, label = "Alarm")) {
            onAllNodes(hasText("Alarm"))[0].assertExists()
        }
    }

    @Test
    fun theAnchorContainerColorFromColorsPaintsTheField() = tileTest(TimePickerTileRenderer) {
        val pixels = anchorPixels(timePicker(expanded = false, colors = TextFieldColorsSchema(unfocusedContainerColor = red)))

        assertEquals(redColor, pixels.at(pixels.width - 6, pixels.height / 2))
    }

    @Test
    fun anAnchorShapeReachesTheCorner() = tileTest(TimePickerTileRenderer) {
        val colors = TextFieldColorsSchema(unfocusedContainerColor = red)
        val rectangle = anchorPixels(timePicker(expanded = false, colors = colors, shape = ShapeSchema.Rectangle))
        val default = anchorPixels(timePicker(expanded = false, colors = colors))

        assertEquals(redColor, rectangle.at(1, 1))
        assertNotEquals(redColor, default.at(1, 1))
    }

    @Test
    fun theDialogContainerColorPaintsTheDialog() = tileTest(TimePickerTileRenderer) {
        assertTrue(dialogPixels(timePicker(dialogContainerColor = red)).matching(redColor).isNotEmpty())
        assertTrue(dialogPixels(timePicker()).matching(redColor).isEmpty())
    }

    @Test
    fun theDialogShapeReachesTheDialogCorner() = tileTest(TimePickerTileRenderer) {
        suspend fun corner(shape: ShapeSchema): Pair<List<Pair<Int, Int>>, Pair<Int, Int>> {
            val found = dialogPixels(timePicker(dialogContainerColor = red, dialogShape = shape)).matching(redColor)
            return found to (found.minOf { it.first } to found.minOf { it.second })
        }

        val (rectangle, rectangleCorner) = corner(ShapeSchema.Rectangle)
        val (rounded, roundedCorner) = corner(ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE))

        assertTrue(rectangle.contains(rectangleCorner))
        assertFalse(rounded.contains(roundedCorner))
    }

    @Test
    fun aDialogTitleIsShownOnlyWhenSet() = tileTest(TimePickerTileRenderer) {
        val custom = withTile(timePicker(dialogTitle = "Set the alarm")) { onAllNodes(hasText("Set the alarm")).fetchSemanticsNodes().size }
        val default = withTile(timePicker()) { onAllNodes(hasText("Set the alarm")).fetchSemanticsNodes().size }

        assertEquals(1, custom)
        assertEquals(0, default)
    }

    @Test
    fun thePickerColorsReachThePicker() = tileTest(TimePickerTileRenderer) {
        val colored = dialogPixels(timePicker(pickerColors = TimePickerColorsSchema(clockDialColor = red)))
        val default = dialogPixels(timePicker())

        assertTrue(colored.matching(redColor).isNotEmpty())
        assertTrue(default.matching(redColor).isEmpty())
    }

    @Test
    fun theTwelveHourFormatShowsAnAmAndPmChoice() = tileTest(TimePickerTileRenderer) {
        val twelve = withTile(timePicker(is24Hour = false)) { onAllNodes(hasText("AM")).fetchSemanticsNodes().size }
        val explicitTwentyFour = withTile(timePicker(is24Hour = true)) { onAllNodes(hasText("AM")).fetchSemanticsNodes().size }
        val default = withTile(timePicker()) { onAllNodes(hasText("AM")).fetchSemanticsNodes().size }

        assertTrue(twelve > 0)
        assertEquals(0, explicitTwentyFour)
        assertEquals(0, default)
    }

    @Test
    fun theHorizontalLayoutIsWiderThanTheVerticalOneAndTheDefaultIsVertical() = tileTest(TimePickerTileRenderer) {
        val vertical = dialogPixels(timePicker(dialogContainerColor = red, pickerLayoutType = TimePickerTileSchema.LayoutType.VERTICAL)).boundsOf(redColor)
        val horizontal = dialogPixels(timePicker(dialogContainerColor = red, pickerLayoutType = TimePickerTileSchema.LayoutType.HORIZONTAL)).boundsOf(redColor)
        val default = dialogPixels(timePicker(dialogContainerColor = red)).boundsOf(redColor)

        assertTrue(horizontal.first > vertical.first, "$horizontal > $vertical")
        assertEquals(vertical, default)
    }

    @Test
    fun confirmingKeepsTheIsoTimeInBothFormats(): TestResult {
        val received = mutableListOf<UIEvent>()
        val onSelected = TriggerEventEventSchema("e", EventTriggers.onTimeSelected(), null, "target")

        return tileTest(TimePickerTileRenderer, onEvent = { received += it }) {
            listOf(null, false).forEach { is24Hour ->
                received.clear()
                show(timePicker(events = listOf(onSelected), is24Hour = is24Hour, pickerColors = TimePickerColorsSchema(clockDialColor = red)))
                onNode(hasText("OK")).performClick()
                waitForIdle()

                val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().single { it.events.isNotEmpty() }
                assertEquals(listOf<EventSchema>(onSelected), fired.events)
                assertEquals("09:30", fired.data, "is24Hour=$is24Hour")
            }
        }
    }
}
