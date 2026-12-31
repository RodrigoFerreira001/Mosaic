package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.MultiChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SegmentedButtonItemSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MultiChoiceSegmentedButtonRowTileTest : PlatformUiTest() {

    private fun row(
        items: List<SegmentedButtonItemSchema> = dayWeekMonth,
        checked: List<String>? = null,
        space: Int? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = MultiChoiceSegmentedButtonRowTileSchema(
        id = TILE,
        events = (dayWeekMonth.map { listener(it.id, EventTriggers.onSegmentedButtonItemClick(it.id)) } + checkListeners).toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        items = items.toPersistentList(),
        checkedItemIds = checked?.toPersistentList(),
        space = space
    )

    private val segments = SegmentChecks { items, selected, space -> row(items, selected?.let { listOf(it) }, space) }

    private fun TileScreen.selection() = dayWeekMonth.map { it.id }.filter {
        segment(it).fetchSemanticsNode().config[SemanticsProperties.ToggleableState] == ToggleableState.On
    }

    @Test
    fun aTapTellsTheIdOfTheSegment() = tileScreenTest {
        given {
            show(row())
            assertEquals(emptyList(), selection())
        }

        whenever { tapSegment("month") }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("month" to null, "check" to "month", "changed" to "month"), harness.received) }
    }

    @Test
    fun aTapOnAnotherSegmentKeepsTheFirstOne() = tileScreenTest {
        given {
            show(row())
            tapSegment("month")
        }

        whenever { tapSegment("day") }

        then {
            assertEquals(listOf("day", "month"), selection())
            assertEquals<List<String>?>(listOf("month", "day"), (harness.screen.find(TILE) as MultiChoiceSegmentedButtonRowTileSchema).checkedItemIds)
        }
    }

    @Test
    fun aTapOnASelectedSegmentClearsOnlyThatOne() = tileScreenTest {
        given {
            show(row())
            tapSegment("month")
            tapSegment("day")
        }

        whenever { tapSegment("month") }

        then {
            assertEquals(listOf("day"), selection())
            assertEquals<List<Pair<String, Any?>>>(listOf("month" to null, "uncheck" to "month", "changed" to "month"), harness.received.drop(6))
        }
    }

    @Test
    fun theSelectionItExposesIsAlreadyTheNewOneWhenItsEventsRun() = tileScreenTest {
        given { show(row(checked = listOf("day"))) }

        val reads = given { listOf("week", "check", "changed").associateWith { valuesReadBy(it) } }

        whenever { tapSegment("week") }

        then { reads.forEach { (id, read) -> assertEquals<List<Any?>>(listOf(listOf("day", "week")), read, id) } }
    }

    @Test
    fun withoutASelectionItExposesAnEmptyList() = tileScreenTest {
        given { show(row()) }

        val read = given { valuesReadBy("read") }

        whenever { run(listener("read", EventTriggers.onClick())) }

        then { assertEquals<List<Any?>>(listOf(emptyList<String>()), read) }
    }

    @Test
    fun updateTilesReplacesTheSelection() = tileScreenTest {
        given { show(row(checked = listOf("day"))) }

        whenever { update("checkedItemIds" to listOf("week", "month")) }

        then { assertEquals(listOf("week", "month"), selection()) }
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
