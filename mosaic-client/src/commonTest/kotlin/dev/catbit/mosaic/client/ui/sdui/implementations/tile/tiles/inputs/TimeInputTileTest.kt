package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimeInputTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TimeInputTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private fun input(time: String? = "10:20", visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE) = TimeInputTileSchema(
        id = TILE,
        events = persistentListOf(listener("time", EventTriggers.onTimeSelected())),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        time = time
    )

    private fun TileScreen.time() = (harness.screen.find(TILE) as TimeInputTileSchema).time

    private fun TileScreen.told() = harness.received.map { it.second }

    /** The hour and the minute the fields show. */
    private fun TileScreen.shown(): List<String> =
        onAllNodes(isField).fetchSemanticsNodes().map { it.config[SemanticsProperties.EditableText].text }

    private fun TileScreen.focused(): List<Boolean> =
        onAllNodes(isField).fetchSemanticsNodes().map { it.config[SemanticsProperties.Focused] }

    private fun TileScreen.type(field: Int, text: String) {
        onAllNodes(isField)[field].performTextReplacement(text)
        waitForIdle()
    }

    @Test
    fun typingAnHourOrAMinuteKeepsTheTimeAndTellsIt() = tileScreenTest {
        given { show(input()) }

        val read = given { valuesReadBy("time") }

        whenever {
            type(0, "11")
            type(1, "45")
        }

        then {
            assertEquals("11:45", time())
            assertEquals<Any?>("11:45", told().last())
            assertEquals(told(), read, "its events already read the new time")
            assertTrue("11:20" in told())
        }
    }

    @Test
    fun itTakesTheFocusOnlyWhenTapped() = tileScreenTest {
        given { show(input()) }

        val onShow = given { focused() }

        whenever {
            onAllNodes(isField)[0].performClick()
            waitForIdle()
        }

        then { assertEquals(listOf(listOf(false, false), listOf(true, false)), listOf(onShow, focused())) }
    }

    @Test
    fun comingBackToTheFirstTimeIsTold() = tileScreenTest {
        given { show(input()) }

        whenever {
            type(0, "11")
            type(0, "10")
        }

        then {
            assertEquals("10:20", time())
            assertEquals<Any?>("10:20", told().last())
        }
    }

    @Test
    fun aTimeFromTheServerReplacesTheTypedOneAndFiresNothing() = tileScreenTest {
        given {
            show(input())
            type(0, "11")
        }

        val before = given { told() }

        whenever { update("time" to "14:50") }

        then {
            assertEquals(listOf("14", "50"), shown())
            assertEquals("14:50", time())
            assertEquals(before, told())
        }
    }

    @Test
    fun withoutATimeOrWithOneThatDoesNotParseItIsMidnightAndFiresNothing() = tileScreenTest {
        forEachCase(listOf(null, "noon", "9", "a:b", "25:70", "-1:00")) { text ->
            whenever { show(input(text)) }

            then {
                assertEquals(listOf("00", "00"), shown(), "$text")
                assertEquals(emptyList(), harness.ran, "$text")
            }
        }
    }

    @Test
    fun aTimeFromTheServerThatDoesNotParseIsMidnightAndFiresNothing() = tileScreenTest {
        given {
            show(input())
            update("time" to "25:70")
            assertEquals(listOf("00", "00"), shown())
            assertEquals(emptyList(), harness.ran - "update")
        }

        whenever { type(0, "11") }

        then { assertEquals("11:00", time()) }
    }

    @Test
    fun withoutATimeThereIsNothingToRead() = tileScreenTest {
        given { show(input(null)) }

        val found = given { mutableListOf<Any?>() }

        whenever {
            harness.scripts["ask"] = { found += tilesValueProducer.getValueWithKey(TILE, "value") }
            run(listener("ask", EventTriggers.onClick()))
        }

        then { assertNull(found.single()) }
    }

    @Test
    fun theTwelveHourFormHasAnAmAndPmChoiceAndKeepsTheIsoTime() = tileScreenTest {
        forEachCase(listOf(null, true)) { is24Hour ->
            whenever { show(input("21:05").copy(is24Hour = is24Hour)) }

            then { onAllNodes(hasText("PM")).assertCountEquals(0) }
        }

        case("the twelve hour form") {
            given {
                show(input("21:05").copy(is24Hour = false))
                assertEquals("09", shown().first())
            }

            whenever {
                onNode(hasText("AM")).performClick()
                waitForIdle()
            }

            then {
                assertEquals("09:05", time())
                assertEquals<List<Any?>>(listOf("09:05"), told())
            }
        }
    }

    @Test
    fun theColorsReachTheFields() = tileScreenTest {
        given { assertNull(looks(input()).boundsOf(redColor)) }

        forEachCase(listOf(TimePickerColorsSchema(timeSelectorSelectedContainerColor = red), TimePickerColorsSchema(timeSelectorUnselectedContainerColor = red))) { colors ->
            val drawn = whenever { looks(input().copy(colors = colors)) }

            then { assertNotNull(drawn.boundsOf(redColor)) }
        }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsMidnightOnA24HourClock() = tileScreenTest {
        whenever {
            show(
                MosaicSerializer().decodeFromString(
                    PolymorphicSerializer(TileSchema::class),
                    """{"type":"TimeInput","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"}"""
                )
            )
        }

        then {
            assertEquals(listOf("00", "00"), shown())
            onAllNodes(hasText("PM")).assertCountEquals(0)
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { input(visibility = it) }
    }
}
