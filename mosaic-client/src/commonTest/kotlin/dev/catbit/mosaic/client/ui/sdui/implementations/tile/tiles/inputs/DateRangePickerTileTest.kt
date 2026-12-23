package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DateRangePickerTileTest : PlatformUiTest() {

    private fun picker(
        start: String? = "2026-03-05",
        end: String? = "2026-03-08",
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = DateRangePickerTileSchema(
        id = TILE,
        events = persistentListOf(listener("range", EventTriggers.onDateRangeSelected())),
        style = fixedStyle(width = 400, height = 500),
        searchableTerms = null,
        visibility = visibility,
        startDate = start,
        endDate = end
    )

    private fun TileScreen.range(): Pair<String?, String?> = (harness.screen.find(TILE) as DateRangePickerTileSchema).let { it.startDate to it.endDate }

    private fun TileScreen.told() = harness.received.map { it.second }

    @Test
    fun pickingAStartAndAnEndTellsEachStep() = tileScreenTest {
        show(picker())
        val read = valuesReadBy("range")

        tapMarch(10)
        tapMarch(12)

        val steps = listOf(listOf("2026-03-10", null), listOf("2026-03-10", "2026-03-12"))
        assertEquals<List<Any?>>(steps, told())
        assertEquals<List<Any?>>(steps, read, "its events already read the new range")
        assertEquals("2026-03-10" to "2026-03-12", range())
    }

    @Test
    fun comingBackToTheFirstRangeIsTold() = tileScreenTest {
        show(picker(end = null))
        tapMarch(8)
        tapMarch(5)

        assertEquals<List<Any?>>(listOf(listOf("2026-03-05", "2026-03-08"), listOf("2026-03-05", null)), told())
        assertEquals("2026-03-05" to null, range())
    }

    @Test
    fun aRangeFromTheServerReplacesThePickedOneAndFiresNothing() = tileScreenTest {
        show(picker())
        tapMarch(10)
        val before = told()

        update("startDate" to "2026-03-17", "endDate" to "2026-03-19")

        march(17).assertIsSelected()
        march(10).assertIsNotSelected()
        assertEquals(before, told())
    }

    @Test
    fun aRangeThatCannotBeShownIsIgnoredWithoutTellingAnything() = tileScreenTest {
        listOf("not a date" to null, null to "2026-03-05", "2026-03-08" to "2026-03-05").forEach { (start, end) ->
            show(picker(start, end))
            assertEquals(emptyList(), harness.ran, "$start to $end")
        }
        show(picker().copy(yearRange = DateRangePickerTileSchema.YearRange(2020, 2022)))
        assertEquals(emptyList(), harness.ran, "outside of the years")
    }

    @Test
    fun aRangeFromTheServerThatCannotBeShownClearsTheCalendarAndFiresNothing() = tileScreenTest {
        show(picker())
        update("startDate" to "2026-03-20")

        march(20).assertIsNotSelected()
        assertEquals(emptyList(), harness.ran - "update")
        tapMarch(10)
        assertEquals("2026-03-10" to null, range())
    }

    @Test
    fun withoutAStartThereIsNothingToRead() = tileScreenTest {
        show(picker(null, null))
        val found = mutableListOf<Any?>()
        harness.scripts["ask"] = { found += tilesValueProducer.getValueWithKey(TILE, "value") }
        run(listener("ask", EventTriggers.onClick()))

        assertNull(found.single())
    }

    @Test
    fun theTitleAndTheHeadlineAreMaterialsUnlessSet() = tileScreenTest {
        show(picker())
        assertTrue(shows("Select dates"))

        show(picker().copy(title = "Your stay", headline = "Three nights"))
        assertTrue(shows("Your stay") && shows("Three nights"))
        assertFalse(shows("Select dates"))
    }

    @Test
    fun theColorsReachTheCalendar() = tileScreenTest(density = 2f) {
        theColorsReachTheCalendar { show(picker().copy(title = "HTH", headline = "HDH", colors = it)) }
    }

    @Test
    fun theDisplayModeIsTheOneItStartsInAndTheToggleCanBeHidden() = tileScreenTest {
        listOf(null, DateRangePickerTileSchema.DisplayMode.PICKER).forEach {
            show(picker().copy(displayMode = it))
            onAllNodes(isField).assertCountEquals(0)
            assertTrue(hasModeToggle())
        }

        show(picker().copy(displayMode = DateRangePickerTileSchema.DisplayMode.INPUT, showModeToggle = false))
        onAllNodes(isField).assertCountEquals(2)
        assertFalse(hasModeToggle())
    }

    @Test
    fun theYearRangeLimitsTheMonths() = tileScreenTest {
        suspend fun months(years: DateRangePickerTileSchema.YearRange?): Int {
            show(picker().copy(yearRange = years))
            return onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNode()
                .config[SemanticsProperties.CollectionInfo].rowCount
        }

        assertEquals(12, months(DateRangePickerTileSchema.YearRange(2026, 2026)))
        assertEquals(24, months(DateRangePickerTileSchema.YearRange(2026, 2027)))
        assertTrue(months(null) > 24)
    }

    @Test
    fun aYearRangeThatEndsBeforeItStartsIsIgnored() = tileScreenTest {
        show(picker().copy(yearRange = DateRangePickerTileSchema.YearRange(2027, 2025)))

        march(5).assertIsSelected()
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEmptyCalendar() = tileScreenTest {
        val decoded = MosaicSerializer().decodeFromString(
            PolymorphicSerializer(TileSchema::class),
            """{"type":"DateRangePicker","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"}"""
        ) as DateRangePickerTileSchema

        assertEquals(picker(null, null).copy(events = null), decoded.copy(style = fixedStyle(width = 400, height = 500)))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { picker(visibility = it) } }
}
