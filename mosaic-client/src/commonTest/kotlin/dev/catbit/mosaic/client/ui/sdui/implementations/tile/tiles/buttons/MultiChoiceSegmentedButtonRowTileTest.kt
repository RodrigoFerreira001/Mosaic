package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.checkListeners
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

    private fun segments(check: suspend SegmentChecks.() -> Unit) = tileScreenTest {
        SegmentChecks(this) { items, selected, space -> row(items, selected?.let { listOf(it) }, space) }.check()
    }

    private fun TileScreen.selection() = dayWeekMonth.map { it.id }.filter {
        segment(it).fetchSemanticsNode().config[SemanticsProperties.ToggleableState] == ToggleableState.On
    }

    @Test
    fun aTapFlipsOnlyTheTappedSegmentAndTellsItsId() = tileScreenTest {
        show(row())
        assertEquals(emptyList(), selection())

        tapSegment("month")
        assertEquals<List<Pair<String, Any?>>>(listOf("month" to null, "check" to "month", "changed" to "month"), harness.received)
        tapSegment("day")
        assertEquals(listOf("day", "month"), selection())
        assertEquals<List<String>?>(listOf("month", "day"), (harness.screen.find(TILE) as MultiChoiceSegmentedButtonRowTileSchema).checkedItemIds)

        tapSegment("month")
        assertEquals(listOf("day"), selection())
        assertEquals<List<Pair<String, Any?>>>(listOf("month" to null, "uncheck" to "month", "changed" to "month"), harness.received.drop(6))
    }

    @Test
    fun theSelectionItExposesIsAlreadyTheNewOneWhenItsEventsRun() = tileScreenTest {
        show(row(checked = listOf("day")))
        val reads = listOf("week", "check", "changed").associateWith { valuesReadBy(it) }
        tapSegment("week")

        reads.forEach { (id, read) -> assertEquals<List<Any?>>(listOf(listOf("day", "week")), read, id) }
    }

    @Test
    fun withoutASelectionItExposesAnEmptyList() = tileScreenTest {
        show(row())
        val read = valuesReadBy("read")
        run(listener("read", EventTriggers.onClick()))

        assertEquals<List<Any?>>(listOf(emptyList<String>()), read)
    }

    @Test
    fun updateTilesReplacesTheSelection() = tileScreenTest {
        show(row(checked = listOf("day")))
        update("checkedItemIds" to listOf("week", "month"))

        assertEquals(listOf("week", "month"), selection())
    }

    @Test
    fun eachSegmentHasTheShapeOfItsPosition() = segments { eachSegmentHasTheShapeOfItsPosition() }

    @Test
    fun theSpaceIsTheOverlapOfTheBorders() = segments { theSpaceIsTheOverlapOfTheBorders() }

    @Test
    fun eachStateHasItsOwnColors() = segments { eachStateHasItsOwnColors() }

    @Test
    fun theBorderAndThePaddingReplaceTheDefaults() = segments { theBorderAndThePaddingReplaceTheDefaults() }

    @Test
    fun theIconGivesWayToACheckMarkWhileSelected() = segments { theIconGivesWayToACheckMarkWhileSelected() }

    @Test
    fun aDisabledSegmentFiresNothing() = segments { aDisabledSegmentFiresNothing() }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { row(visibility = it) } }
}
