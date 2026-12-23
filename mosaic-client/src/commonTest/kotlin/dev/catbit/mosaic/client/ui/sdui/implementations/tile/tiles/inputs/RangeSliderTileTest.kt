package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.runsInRow
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RangeSliderTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RangeSliderTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private fun slider(
        start: Float = 0.25f,
        end: Float = 0.75f,
        valueRange: FloatRangeSchema? = null,
        steps: Int? = null,
        enabled: Boolean? = null,
        colors: SliderColorsSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = RangeSliderTileSchema(
        id = TILE,
        events = valueListeners.toPersistentList(),
        style = fixedStyle(width = SLIDER_WIDTH),
        searchableTerms = null,
        visibility = visibility,
        value = FloatRangeSchema(start, end),
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        colors = colors
    )

    /** The nodes of the two thumbs, the start one first. */
    private fun TileScreen.thumbs() =
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress), useUnmergedTree = true).also { it.assertCountEquals(2) }

    private fun TileScreen.values() = listOf(progress(thumbs()[0]).current, progress(thumbs()[1]).current)

    private suspend fun TileScreen.valuesOf(tile: TileSchema): List<Float> {
        show(tile)
        return values()
    }

    @Test
    fun aThumbSitsAtEachEndOfTheValue() = tileScreenTest {
        val drawn = looks(slider(0.25f, 0.75f, colors = SliderColorsSchema(thumbColor = red)))

        val middle = drawn.height / 2
        assertEquals(2, drawn.runsInRow(middle, redColor))
        val (left, _, right, _) = assertNotNull(drawn.boundsOf(redColor))
        assertEquals(SLIDER_WIDTH / 4f, left + 2f, 4f)
        assertEquals(SLIDER_WIDTH * 3 / 4f, right - 1f, 4f)
    }

    @Test
    fun theValueIsBroughtIntoTheRangeAndPutInOrder() = tileScreenTest {
        val range = FloatRangeSchema(10f, 40f)
        assertEquals(listOf(15f, 30f), valuesOf(slider(15f, 30f, range)))
        assertEquals(listOf(10f, 40f), valuesOf(slider(-5f, 90f, range)))
        assertEquals(listOf(15f, 30f), valuesOf(slider(30f, 15f, range)))
        assertEquals(listOf(0.25f, 0.75f), valuesOf(slider(valueRange = FloatRangeSchema(5f, 1f))), "an invalid range is 0 to 1")
    }

    @Test
    fun eachColorPaintsOnlyItsPartInItsState() = tileScreenTest(SLIDER_ZOOM) {
        val parts: TileScreen.() -> Map<SliderPart, Color> = { sliderColors(thumb = 0.27f, active = 0.44f, inactive = 0.88f, activeTick = 0.5f, inactiveTick = 0.156f) }
        show(slider(steps = 7))
        assertEquals(defaultSliderColors, parts())

        eachColorPaintsOnlyItsPart(listOf(true, false), sliderReds, parts, ticksOverTrack) { enabled, colors -> slider(steps = 7, enabled = enabled, colors = colors) }
    }

    @Test
    fun draggingEachThumbTellsTheWholeRange() = tileScreenTest {
        listOf(0 to 30f, 1 to -30f).forEach { (thumb, step) ->
            show(slider(20f, 80f, FloatRangeSchema(0f, 100f)))
            val read = valuesReadBy("change")

            thumbs()[thumb].performTouchInput {
                down(center)
                repeat(2) { moveBy(Offset(step, 0f)) }
            }
            waitForIdle()
            assertEquals(setOf("change"), harness.ran.toSet(), "nothing has ended while the finger is down")
            onRoot().performTouchInput { up() }
            waitForIdle()

            val told = harness.received.filter { it.first == "change" }.map { it.second as List<*> }
            val moved = told.map { it[thumb] as Float }
            assertTrue(told.all { it.size == 2 && abs(it[1 - thumb] as Float - (if (thumb == 0) 80f else 20f)) < 0.01f }, "the other thumb stays: $told")
            assertTrue(if (thumb == 0) moved.last() in 30f..50f else moved.last() in 50f..70f, "$moved")
            assertEquals<List<Any?>>(told, read, "each event already reads the range it is told")
            assertEquals(listOf<Pair<String, Any?>>("finish" to told.last()), harness.received.filter { it.first == "finish" })
            assertEquals<List<Any?>>(told.last(), values())
        }
    }

    @Test
    fun withStepsAThumbStopsOnlyAtThem() = tileScreenTest {
        show(slider(0f, 100f, FloatRangeSchema(0f, 100f), steps = 3))

        thumbs()[1].performTouchInput {
            down(center)
            repeat(12) { moveBy(Offset(-10f, 0f)) }
            up()
        }
        waitForIdle()

        assertEquals<List<Any?>>(listOf(listOf(0f, 75f), listOf(0f, 50f)), harness.received.filter { it.first == "change" }.map { it.second })
    }

    @Test
    fun negativeStepsAreNone() = tileScreenTest {
        assertTrue(looks(slider(steps = -2)).sameAs(looks(slider())))
        assertFalse(looks(slider(steps = 3)).sameAs(looks(slider())))
    }

    @Test
    fun theServerCanMoveIt() = tileScreenTest {
        show(slider())

        update("value" to mapOf("start" to 0.5f, "end" to 1f))

        assertEquals(listOf(0.5f, 1f), values())
        assertEquals(emptyList(), harness.ran - "update")
    }

    @Test
    fun aDisabledSliderIgnoresTheFinger() = tileScreenTest {
        show(slider(enabled = false))
        node().performTouchInput { swipe(Offset(width * 0.75f, centerY), center) }
        waitForIdle()

        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEnabledContinuousSlider() = tileScreenTest {
        assertTrue(looks(slider()).sameAs(looks(plainPayload("RangeSlider", """"value":{"start":0.25,"end":0.75}""").let { (it as RangeSliderTileSchema).copy(style = fixedStyle(width = SLIDER_WIDTH)) })))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { slider(visibility = it) } }
}
