package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SegmentedButtonItemSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SingleChoiceSegmentedButtonRowTileTest : PlatformUiTest() {

    private fun row(
        items: List<SegmentedButtonItemSchema> = dayWeekMonth,
        selected: String? = null,
        space: Int? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = SingleChoiceSegmentedButtonRowTileSchema(
        id = TILE,
        events = dayWeekMonth.map { listener(it.id, EventTriggers.onSegmentedButtonItemClick(it.id)) }.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        items = items.toPersistentList(),
        selectedItemId = selected,
        space = space
    )

    private val segments = SegmentChecks { items, selected, space -> row(items, selected, space) }

    private fun TileScreen.selection() = dayWeekMonth.map { it.id }.filter {
        segment(it).fetchSemanticsNode().config[SemanticsProperties.Selected]
    }

    @Test
    fun aTapSelectsTheSegment() = tileScreenTest {
        given {
            show(row())
            assertEquals(emptyList(), selection())
        }

        whenever { tapSegment("day") }

        then { assertEquals(listOf("day"), selection()) }
    }

    @Test
    fun aTapOnAnotherSegmentClearsTheFirstOne() = tileScreenTest {
        given {
            show(row())
            tapSegment("day")
        }

        whenever { tapSegment("month") }

        then { assertEquals(listOf("month"), selection()) }
    }

    @Test
    fun aTapDoesNotClearTheSelectedSegment() = tileScreenTest {
        given {
            show(row())
            tapSegment("day")
            tapSegment("month")
        }

        whenever { tapSegment("month") }

        then {
            assertEquals(listOf("month"), selection(), "it cannot be cleared by a tap")
            assertEquals<List<Pair<String, Any?>>>(listOf("day" to null, "month" to null, "month" to null), harness.received)
            assertEquals("month", (harness.screen.find(TILE) as SingleChoiceSegmentedButtonRowTileSchema).selectedItemId)
        }
    }

    @Test
    fun theSelectionItExposesIsAlreadyTheNewOneWhenItsEventRuns() = tileScreenTest {
        given { show(row(selected = "day")) }

        val read = given { valuesReadBy("week") }

        whenever { tapSegment("week") }

        then { assertEquals<List<Any?>>(listOf("week"), read) }
    }

    @Test
    fun withoutASelectionItExposesNothing() = tileScreenTest {
        given { show(row()) }

        val read = given { valuesReadBy("read") }

        whenever { run(listener("read", EventTriggers.onClick())) }

        then { assertEquals(listOf(null), read) }
    }

    @Test
    fun updateTilesReplacesTheSelection() = tileScreenTest {
        given { show(row(selected = "day")) }

        whenever { update("selectedItemId" to "week") }

        then { assertEquals(listOf("week"), selection()) }
    }

    @Test
    fun eachSegmentHasTheShapeOfItsPosition() = tileScreenTest { with(segments) { eachSegmentHasTheShapeOfItsPosition() } }

    @Test
    fun theSpaceIsTheOverlapOfTheBorders() = tileScreenTest { with(segments) { theSpaceIsTheOverlapOfTheBorders() } }

    @Test
    fun eachStateHasItsOwnColors() = tileScreenTest { with(segments) { eachStateHasItsOwnColors() } }

    @Test
    fun theBorderAndThePaddingReplaceTheDefaults() = tileScreenTest { with(segments) { theBorderAndThePaddingReplaceTheDefaults() } }

    @Test
    fun theIconGivesWayToACheckMarkWhileSelected() = tileScreenTest { with(segments) { theIconGivesWayToACheckMarkWhileSelected() } }

    @Test
    fun aDisabledSegmentFiresNothing() = tileScreenTest { with(segments) { aDisabledSegmentFiresNothing() } }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { row(visibility = it) }
    }
}
