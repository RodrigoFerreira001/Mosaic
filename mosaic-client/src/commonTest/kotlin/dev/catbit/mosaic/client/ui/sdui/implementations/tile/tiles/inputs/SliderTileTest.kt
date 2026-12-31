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
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        val start = given { thumbOf(0f) }

        val end = whenever { thumbOf(1f) }

        then {
            assertTrue(start < 12 && end > SLIDER_WIDTH - 12, "from $start to $end")
            assertEquals(start + (end - start) / 4, thumbOf(0.25f), 1f)
            assertEquals(start + (end - start) / 4, thumbOf(-5f, FloatRangeSchema(-10f, 10f)), 1f)
        }
    }

    @Test
    fun itAnnouncesTheRangeAndTheStepsItIsGiven() = tileScreenTest {
        val results = whenever { listOf(announced(slider()), announced(slider(20f, FloatRangeSchema(0f, 40f), 3))) }

        then { assertEquals(listOf(ProgressBarRangeInfo(0.5f, 0f..1f, 0), ProgressBarRangeInfo(20f, 0f..40f, 3)), results) }
    }

    @Test
    fun aValueOutsideTheRangeIsBroughtIntoIt() = tileScreenTest {
        val results = whenever {
            listOf(announced(slider(90f, FloatRangeSchema(10f, 40f))).current, announced(slider(-3f, FloatRangeSchema(10f, 40f))).current)
        }

        then { assertEquals(listOf(40f, 10f), results) }
    }

    @Test
    fun anInvalidRangeIsZeroToOneAndNegativeStepsAreNone() = tileScreenTest {
        forEachCase(listOf(FloatRangeSchema(5f, 1f), FloatRangeSchema(3f, 3f))) { range ->
            val result = whenever { announced(slider(valueRange = range)).range }

            then { assertEquals(0f..1f, result) }
        }

        case("negative steps") {
            val steps = whenever { announced(slider(steps = -4)).steps }

            then { assertEquals(0, steps) }
        }
    }

    @Test
    fun eachColorPaintsOnlyItsPartInItsState() = tileScreenTest(SLIDER_ZOOM) {
        val parts: TileScreen.() -> Map<SliderPart, Color> = { sliderColors(thumb = 0.5f, active = 0.375f, inactive = 0.625f, activeTick = 0.27f, inactiveTick = 0.73f) }

        case("the default colors") {
            whenever { show(slider(steps = 3)) }

            then { assertEquals(defaultSliderColors, parts()) }
        }

        eachColorPaintsOnlyItsPart(listOf(true, false), sliderReds, parts, ticksOverTrack) { enabled, colors -> slider(steps = 3, enabled = enabled, colors = colors) }
    }

    @Test
    fun aDragTellsEachValueAndTheLastOneOnceWhenItEnds() = tileScreenTest {
        given { show(slider(value = 0f, valueRange = FloatRangeSchema(0f, 100f))) }

        case("while the finger is down") {
            val read = given { valuesReadBy("change") }

            whenever {
                node().performTouchInput {
                    down(Offset(4f, centerY))
                    repeat(6) { moveBy(Offset(30f, 0f)) }
                }
                waitForIdle()
            }

            then {
                assertEquals(setOf("change"), harness.ran.toSet(), "nothing has ended")
                val told = harness.received.map { it.second as Float }
                assertTrue(told.size > 2 && told == told.sorted() && told.last() in 60f..85f, "$told")
                assertEquals<List<Any?>>(told, read, "each event already reads the value it is told")
            }
        }

        case("the finger lifts") {
            val read = given { valuesReadBy("finish") }

            whenever {
                node().performTouchInput { up() }
                waitForIdle()
            }

            then {
                val last = harness.received.last { it.first == "change" }.second as Float
                assertEquals(listOf<Pair<String, Any?>>("finish" to last), harness.received.filter { it.first == "finish" })
                assertEquals("finish", harness.ran.last())
                assertEquals<List<Any?>>(listOf(last), read)
                assertEquals(last, progress(node()).current, "the thumb stays where it was left")
            }
        }
    }

    @Test
    fun withStepsItStopsOnlyAtThem() = tileScreenTest {
        given { show(slider(value = 0f, valueRange = FloatRangeSchema(0f, 100f), steps = 3)) }

        whenever {
            node().performTouchInput {
                down(Offset(4f, centerY))
                repeat(28) { moveBy(Offset(10f, 0f)) }
                up()
            }
            waitForIdle()
        }

        then {
            assertEquals<List<Any?>>(listOf(25f, 50f, 75f, 100f), harness.received.filter { it.first == "change" }.map { it.second })
            assertEquals<Any?>(100f, harness.dataOf("finish"))
        }
    }

    @Test
    fun theServerCanMoveItBackAfterADrag() = tileScreenTest {
        given {
            show(slider())
            node().performTouchInput { swipe(center, Offset(width - 5f, centerY)) }
            waitForIdle()
            assertTrue(progress(node()).current > 0.9f)
        }

        val before = given { harness.ran.count { it != "update" } }

        whenever { update("value" to 0.25f) }

        then {
            assertEquals(0.25f, progress(node()).current)
            assertEquals(before, harness.ran.count { it != "update" }, "a change from the server fires nothing")
        }
    }

    @Test
    fun aDisabledSliderIgnoresTheFinger() = tileScreenTest {
        given { show(slider(enabled = false)) }

        whenever {
            node().assertIsNotEnabled().performTouchInput { swipe(center, Offset(width - 5f, centerY)) }
            waitForIdle()
        }

        then {
            assertEquals(emptyList(), harness.ran)
            assertEquals(0.5f, progress(node()).current)
        }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEnabledContinuousSlider() = tileScreenTest {
        val range = whenever { announced(plainPayload("Slider", """"value":0.5""")) }

        then {
            assertEquals(ProgressBarRangeInfo(0.5f, 0f..1f, 0), range)
            node().assertIsEnabled()
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { slider(visibility = it) }
    }
}
