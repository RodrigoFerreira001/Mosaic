package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SegmentedButtonItemSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.update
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

    private fun segments(check: suspend SegmentChecks.() -> Unit) = tileScreenTest {
        SegmentChecks(this) { items, selected, space -> row(items, selected, space) }.check()
    }

    private fun TileScreen.selection() = dayWeekMonth.map { it.id }.filter {
        segment(it).fetchSemanticsNode().config[SemanticsProperties.Selected]
    }

    @Test
    fun aTapSelectsTheSegmentAndClearsTheOther() = tileScreenTest {
        show(row())
        assertEquals(emptyList(), selection())

        tapSegment("day")
        assertEquals(listOf("day"), selection())
        tapSegment("month")
        assertEquals(listOf("month"), selection())
        tapSegment("month")
        assertEquals(listOf("month"), selection(), "it cannot be cleared by a tap")

        assertEquals<List<Pair<String, Any?>>>(listOf("day" to null, "month" to null, "month" to null), harness.received)
        assertEquals("month", (harness.screen.find(TILE) as SingleChoiceSegmentedButtonRowTileSchema).selectedItemId)
    }

    @Test
    fun theSelectionItExposesIsAlreadyTheNewOneWhenItsEventRuns() = tileScreenTest {
        show(row(selected = "day"))
        val read = valuesReadBy("week")
        tapSegment("week")

        assertEquals<List<Any?>>(listOf("week"), read)
    }

    @Test
    fun withoutASelectionItExposesNothing() = tileScreenTest {
        show(row())
        val read = valuesReadBy("read")
        run(listener("read", EventTriggers.onClick()))

        assertEquals(listOf(null), read)
    }

    @Test
    fun updateTilesReplacesTheSelection() = tileScreenTest {
        show(row(selected = "day"))
        update("selectedItemId" to "week")

        assertEquals(listOf("week"), selection())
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
