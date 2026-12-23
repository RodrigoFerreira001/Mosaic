package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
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
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SliderTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SliderTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private fun slider(
        value: Float = 0.5f,
        valueRange: FloatRangeSchema? = null,
        steps: Int? = null,
        enabled: Boolean? = null,
        colors: SliderColorsSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = SliderTileSchema(
        id = TILE,
        events = valueListeners.toPersistentList(),
        style = fixedStyle(width = SLIDER_WIDTH),
        searchableTerms = null,
        visibility = visibility,
        value = value,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        colors = colors
    )

    private suspend fun TileScreen.announced(tile: TileSchema): ProgressBarRangeInfo {
        show(tile)
        return progress(node())
    }

    private suspend fun TileScreen.thumbOf(value: Float, range: FloatRangeSchema? = null): Float =
        looks(slider(value, range, colors = SliderColorsSchema(thumbColor = red))).boundsOf(redColor)!!.let { (it[0] + it[2] + 1) / 2f }

    @Test
    fun theThumbSitsAtTheValueWithinItsRange() = tileScreenTest {
        val start = thumbOf(0f)
        val end = thumbOf(1f)
        assertTrue(start < 12 && end > SLIDER_WIDTH - 12, "from $start to $end")

        assertEquals(start + (end - start) / 4, thumbOf(0.25f), 1f)
        assertEquals(start + (end - start) / 4, thumbOf(-5f, FloatRangeSchema(-10f, 10f)), 1f)
    }

    @Test
    fun itAnnouncesTheRangeAndTheStepsItIsGiven() = tileScreenTest {
        assertEquals(ProgressBarRangeInfo(0.5f, 0f..1f, 0), announced(slider()))
        assertEquals(ProgressBarRangeInfo(20f, 0f..40f, 3), announced(slider(20f, FloatRangeSchema(0f, 40f), 3)))
    }

    @Test
    fun aValueOutsideTheRangeIsBroughtIntoIt() = tileScreenTest {
        assertEquals(40f, announced(slider(90f, FloatRangeSchema(10f, 40f))).current)
        assertEquals(10f, announced(slider(-3f, FloatRangeSchema(10f, 40f))).current)
    }

    @Test
    fun anInvalidRangeIsZeroToOneAndNegativeStepsAreNone() = tileScreenTest {
        listOf(FloatRangeSchema(5f, 1f), FloatRangeSchema(3f, 3f)).forEach {
            assertEquals(0f..1f, announced(slider(valueRange = it)).range, "$it")
        }
        assertEquals(0, announced(slider(steps = -4)).steps)
    }

    @Test
    fun eachColorPaintsOnlyItsPartInItsState() = tileScreenTest(SLIDER_ZOOM) {
        val parts: TileScreen.() -> Map<SliderPart, Color> = { sliderColors(thumb = 0.5f, active = 0.375f, inactive = 0.625f, activeTick = 0.27f, inactiveTick = 0.73f) }
        show(slider(steps = 3))
        assertEquals(defaultSliderColors, parts())

        eachColorPaintsOnlyItsPart(listOf(true, false), sliderReds, parts, ticksOverTrack) { enabled, colors -> slider(steps = 3, enabled = enabled, colors = colors) }
    }

    @Test
    fun aDragTellsEachValueAndTheLastOneOnceWhenItEnds() = tileScreenTest {
        show(slider(value = 0f, valueRange = FloatRangeSchema(0f, 100f)))
        val read = valuesReadBy("change")
        val readAtTheEnd = valuesReadBy("finish")

        node().performTouchInput {
            down(Offset(4f, centerY))
            repeat(6) { moveBy(Offset(30f, 0f)) }
        }
        waitForIdle()
        assertEquals(setOf("change"), harness.ran.toSet(), "nothing has ended while the finger is down")
        node().performTouchInput { up() }
        waitForIdle()

        val told = harness.received.filter { it.first == "change" }.map { it.second as Float }
        assertTrue(told.size > 2 && told == told.sorted() && told.last() in 60f..85f, "$told")
        assertEquals<List<Any?>>(told, read, "each event already reads the value it is told")
        assertEquals(listOf<Pair<String, Any?>>("finish" to told.last()), harness.received.filter { it.first == "finish" })
        assertEquals("finish", harness.ran.last())
        assertEquals<List<Any?>>(listOf(told.last()), readAtTheEnd)
        assertEquals(told.last(), progress(node()).current, "the thumb stays where it was left")
    }

    @Test
    fun withStepsItStopsOnlyAtThem() = tileScreenTest {
        show(slider(value = 0f, valueRange = FloatRangeSchema(0f, 100f), steps = 3))

        node().performTouchInput {
            down(Offset(4f, centerY))
            repeat(28) { moveBy(Offset(10f, 0f)) }
            up()
        }
        waitForIdle()

        assertEquals<List<Any?>>(listOf(25f, 50f, 75f, 100f), harness.received.filter { it.first == "change" }.map { it.second })
        assertEquals<Any?>(100f, harness.dataOf("finish"))
    }

    @Test
    fun theServerCanMoveItBackAfterADrag() = tileScreenTest {
        show(slider())
        node().performTouchInput { swipe(center, Offset(width - 5f, centerY)) }
        waitForIdle()
        assertTrue(progress(node()).current > 0.9f)
        val before = harness.ran.count { it != "update" }

        update("value" to 0.25f)

        assertEquals(0.25f, progress(node()).current)
        assertEquals(before, harness.ran.count { it != "update" }, "a change from the server fires nothing")
    }

    @Test
    fun aDisabledSliderIgnoresTheFinger() = tileScreenTest {
        show(slider(enabled = false))
        node().assertIsNotEnabled().performTouchInput { swipe(center, Offset(width - 5f, centerY)) }
        waitForIdle()

        assertEquals(emptyList(), harness.ran)
        assertEquals(0.5f, progress(node()).current)
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEnabledContinuousSlider() = tileScreenTest {
        assertEquals(ProgressBarRangeInfo(0.5f, 0f..1f, 0), announced(plainPayload("Slider", """"value":0.5""")))
        node().assertIsEnabled()
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { slider(visibility = it) } }
}
