package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.column.ScrollColumnTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.row.ScrollRowTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.RemoveTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

/** When `OnScrollThresholdReached` fires, in a list that shows two items at a time. */
class ScrollThresholdTest : PlatformUiTest() {

    @Test
    fun itFiresOnceWhenTheEndComesWithinTheThreshold() = eachList { list ->
        show(list(squares(20), 3))
        assertEquals(0, fired())

        scrollTo(16)
        assertEquals(1, fired(), "17 is the third from the end")
        scrollTo(18)
        scrollTo(0)
        scrollTo(18)
        assertEquals(1, fired(), "the list did not grow")
    }

    @Test
    fun pagesTooShortToFillTheListKeepAskingForMore() = eachList { list ->
        show(list(squares(4), 5))
        assertEquals(1, fired())

        var total = 4
        while (total < 6) total += 2.also { load(from = total, count = it) }
        assertEquals(2, fired(), "6 items still end within 5 of the last visible one")
        load(from = 6, count = 14)
        assertEquals(2, fired(), "the end is now far away")
        scrollTo(18)
        assertEquals(3, fired())
    }

    @Test
    fun theLoadingPlaceholderIsNotAPage() = eachList { list ->
        show(list(squares(4), 5))
        run(add(square("loading")))
        run(remove("loading"))
        run(add(square("loading")))
        assertEquals(1, fired())
    }

    @Test
    fun withoutAPlaceholderEverySingleItemCounts() = eachList { list ->
        show(list(squares(4), 9))
        update("considerLoadingItemAtEndOnThresholdReached" to false)
        repeat(3) { run(add(*squares(1, from = 4 + it).toTypedArray())) }
        assertEquals(4, fired())
    }

    @Test
    fun aFailingServerIsNotAskedAgainUntilTheUserComesBack() = eachList { list ->
        val failures = listOf<TileScreen.() -> Unit>(
            { run(remove("loading"), add(square("error"))) },
            { run(remove("loading"), add(dev.catbit.mosaic.client.test.support.column("loading"))) },
            { run(remove("loading")); run(add(square("error"))) },
            { run(remove("loading")) }
        )
        failures.forEachIndexed { index, fail ->
            show(list(squares(20), 3))
            scrollTo(18)
            run(add(square("loading")))
            fail()
            assertEquals(1, fired(), "it would repeat a failing request endlessly, failure $index")

            scrollTo(0)
            scrollTo(20)
            assertEquals(2, fired(), "failure $index")
            run(remove("error", "loading"), add(square("loading")))
            run(remove("loading"), add(*squares(10, from = 20).toTypedArray()))
            assertEquals(2, fired(), "failure $index")
            scrollTo(28)
            assertEquals(3, fired(), "failure $index")
        }
    }

    @Test
    fun aRequestStillRunningIsNotRepeated() = eachList { list ->
        show(list(squares(20), 3))
        scrollTo(18)
        run(add(square("loading")))
        repeat(3) {
            scrollTo(0)
            scrollTo(20)
        }
        assertEquals(1, fired())
    }

    @Test
    fun thePlaceholderLeavingUnderTheThresholdIsNotAReturn() = eachList { list ->
        show(list(squares(20), 3))
        scrollTo(18)
        run(add(square("loading")))
        scrollTo(16)
        run(remove("loading"))
        assertEquals(1, fired(), "the page may still be on its way")
    }

    @Test
    fun aListThatStartsOverAsksAgain() = eachList { list ->
        show(list(squares(20), 3))
        scrollTo(18)
        assertEquals(1, fired())

        run(remove(*Array(16) { "i${it + 4}" }))
        assertEquals(2, fired(), "4 items, all within the threshold")
        load(from = 4, count = 16)
        scrollTo(18)
        assertEquals(3, fired())
    }

    @Test
    fun aNewThresholdIsObeyedAtOnce() = eachList { list ->
        show(list(squares(20), 2))
        update("scrollThreshold" to 25)
        assertEquals(1, fired())
        update("scrollThreshold" to 2)
        update("scrollThreshold" to 25)
        assertEquals(1, fired(), "the list did not grow")

        show(list(squares(20), null))
        update("scrollThreshold" to 25)
        assertEquals(1, fired())
    }

    @Test
    fun anEmptyListFiresOnlyWhenItGetsItems() = eachList { list ->
        show(list(emptyList(), 5))
        assertEquals(0, fired())
        load(from = 0, count = 3)
        assertEquals(1, fired())
    }

    private fun TileScreen.fired(): Int {
        waitForIdle()
        return harness.received.count { it.first == "more" }
    }

    /** What a page request does to the list: the placeholder comes in, and gives its place to the page. */
    private fun TileScreen.load(from: Int, count: Int) {
        run(add(square("loading")))
        run(remove("loading"), add(*squares(count, from).toTypedArray()))
    }

    private fun TileScreen.scrollTo(index: Int) = run(
        ScrollColumnTileEventSchema("scroll", EventTriggers.onClick(), null, TILE, ScrollColumnTileEventSchema.Where.To(index), false),
        ScrollRowTileEventSchema("scrollRow", EventTriggers.onClick(), null, TILE, ScrollRowTileEventSchema.Where.To(index), false)
    )

    private fun add(vararg tiles: TileSchema) =
        AddTilesEventSchema("add", EventTriggers.onClick(), null, TILE, tiles.toList().toPersistentList(), AddTilesEventSchema.InsertionPosition.End)

    private fun remove(vararg ids: String) =
        RemoveTilesEventSchema("remove", EventTriggers.onClick(), null, TILE, ids.toList().toPersistentList())

    private fun eachList(check: suspend TileScreen.((List<TileSchema>, Int?) -> TileSchema) -> Unit) = tileScreenTest {
        val events: List<EventSchema> = listOf(listener("more", EventTriggers.onScrollThresholdReached()))
        check { tiles, threshold -> column(fixedStyle(100, 100), tiles, threshold = threshold, events = events) }
        check { tiles, threshold -> row(fixedStyle(100, 100), tiles, threshold = threshold, events = events) }
    }
}
