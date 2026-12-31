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
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        val drawn = whenever { looks(slider(0.25f, 0.75f, colors = SliderColorsSchema(thumbColor = red))) }

        then {
            assertEquals(2, drawn.runsInRow(drawn.height / 2, redColor))
            val (left, _, right, _) = assertNotNull(drawn.boundsOf(redColor))
            assertEquals(SLIDER_WIDTH / 4f, left + 2f, 4f)
            assertEquals(SLIDER_WIDTH * 3 / 4f, right - 1f, 4f)
        }
    }

    @Test
    fun theValueIsBroughtIntoTheRangeAndPutInOrder() = tileScreenTest {
        val range = given { FloatRangeSchema(10f, 40f) }

        val table = given {
            mapOf(
                slider(15f, 30f, range) to listOf(15f, 30f),
                slider(-5f, 90f, range) to listOf(10f, 40f),
                slider(30f, 15f, range) to listOf(15f, 30f),
                slider(valueRange = FloatRangeSchema(5f, 1f)) to listOf(0.25f, 0.75f)
            )
        }

        forEachCase(table) { (tile, expected) ->
            val values = whenever { valuesOf(tile) }

            then { assertEquals(expected, values, "an invalid range is 0 to 1") }
        }
    }

    @Test
    fun eachColorPaintsOnlyItsPartInItsState() = tileScreenTest(SLIDER_ZOOM) {
        val parts: TileScreen.() -> Map<SliderPart, Color> = { sliderColors(thumb = 0.27f, active = 0.44f, inactive = 0.88f, activeTick = 0.5f, inactiveTick = 0.156f) }

        case("the default colors") {
            whenever { show(slider(steps = 7)) }

            then { assertEquals(defaultSliderColors, parts()) }
        }

        eachColorPaintsOnlyItsPart(listOf(true, false), sliderReds, parts, ticksOverTrack) { enabled, colors -> slider(steps = 7, enabled = enabled, colors = colors) }
    }

    @Test
    fun draggingTheStartTellsTheWholeRange() = tileScreenTest {
        given { show(slider(20f, 80f, FloatRangeSchema(0f, 100f))) }

        val told = whenever { draggedRanges(thumb = 0, step = 30f) }

        then {
            assertTrue(told.last().first() in 30f..50f, "$told")
            assertTrue(told.all { it.size == 2 && abs(it[1] - 80f) < 0.01f }, "the end stays: $told")
        }
    }

    @Test
    fun draggingTheEndTellsTheWholeRange() = tileScreenTest {
        given { show(slider(20f, 80f, FloatRangeSchema(0f, 100f))) }

        val told = whenever { draggedRanges(thumb = 1, step = -30f) }

        then {
            assertTrue(told.last().last() in 50f..70f, "$told")
            assertTrue(told.all { it.size == 2 && abs(it[0] - 20f) < 0.01f }, "the start stays: $told")
        }
    }

    @Test
    fun aDragFinishesOnceWhenTheFingerLiftsWithTheLastRangeTold() = tileScreenTest {
        given {
            show(slider(20f, 80f, FloatRangeSchema(0f, 100f)))
            drag(thumb = 0, step = 30f)
            assertEquals(setOf("change"), harness.ran.toSet(), "nothing has ended while the finger is down")
        }

        whenever { lift() }

        then {
            val last = harness.received.last { it.first == "change" }.second
            assertEquals(listOf<Pair<String, Any?>>("finish" to last), harness.received.filter { it.first == "finish" })
            assertEquals<Any?>(last, values())
        }
    }

    @Test
    fun eachChangeAlreadyReadsTheRangeItIsTold() = tileScreenTest {
        given { show(slider(20f, 80f, FloatRangeSchema(0f, 100f))) }

        val read = given { valuesReadBy("change") }

        val told = whenever { draggedRanges(thumb = 0, step = 30f) }

        then { assertEquals<List<Any?>>(told, read) }
    }

    private fun TileScreen.drag(thumb: Int, step: Float) {
        thumbs()[thumb].performTouchInput {
            down(center)
            repeat(2) { moveBy(Offset(step, 0f)) }
        }
        waitForIdle()
    }

    private fun TileScreen.lift() {
        onRoot().performTouchInput { up() }
        waitForIdle()
    }

    /** Drags a thumb two [step]s, lets it go and answers every range told on the way. */
    private fun TileScreen.draggedRanges(thumb: Int, step: Float): List<List<Float>> {
        drag(thumb, step)
        lift()
        return harness.received.filter { it.first == "change" }.map { (_, range) -> (range as List<*>).map { it as Float } }
    }

    @Test
    fun withStepsAThumbStopsOnlyAtThem() = tileScreenTest {
        given { show(slider(0f, 100f, FloatRangeSchema(0f, 100f), steps = 3)) }

        whenever {
            thumbs()[1].performTouchInput {
                down(center)
                repeat(12) { moveBy(Offset(-10f, 0f)) }
                up()
            }
            waitForIdle()
        }

        then {
            assertEquals<List<Any?>>(listOf(listOf(0f, 75f), listOf(0f, 50f)), harness.received.filter { it.first == "change" }.map { it.second })
        }
    }

    @Test
    fun negativeStepsAreNone() = tileScreenTest {
        val results = whenever { listOf(looks(slider(steps = -2)).sameAs(looks(slider())), looks(slider(steps = 3)).sameAs(looks(slider()))) }

        then { assertEquals(listOf(true, false), results) }
    }

    @Test
    fun theServerCanMoveIt() = tileScreenTest {
        given { show(slider()) }

        whenever { update("value" to mapOf("start" to 0.5f, "end" to 1f)) }

        then {
            assertEquals(listOf(0.5f, 1f), values())
            assertEquals(emptyList(), harness.ran - "update")
        }
    }

    @Test
    fun aDisabledSliderIgnoresTheFinger() = tileScreenTest {
        given { show(slider(enabled = false)) }

        whenever {
            node().performTouchInput { swipe(Offset(width * 0.75f, centerY), center) }
            waitForIdle()
        }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEnabledContinuousSlider() = tileScreenTest {
        val result = whenever {
            looks(slider()).sameAs(looks(plainPayload("RangeSlider", """"value":{"start":0.25,"end":0.75}""").let { (it as RangeSliderTileSchema).copy(style = fixedStyle(width = SLIDER_WIDTH)) }))
        }

        then { assertTrue(result) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { slider(visibility = it) }
    }
}
