package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.column.ScrollColumnTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager.ScrollPagerTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.row.ScrollRowTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.RemoveTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger.Direction
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CarouselTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.HorizontalCenteredHeroCarouselTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.RowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

/** Scroll commands act on the children the tile has when they run, including the ones added just before. */
class ScrollCommandsTest : PlatformUiTest() {

    @Test
    fun scrollingToTheEndShowsWhatWasJustAdded() = eachScrollingTile { list, scrollToEnd ->
        listOf(false, true).forEach { smoothly ->
            show(list(squares(4)))
            run(add(from = 4, count = 20, then = scrollToEnd(smoothly, EventTriggers.onSuccess())))
            assertEquals(listOf(22, 23), visibleSquares(24), "in the chain that added them, smoothly: $smoothly")

            show(list(squares(4)))
            run(add(from = 4, count = 20))
            run(scrollToEnd(smoothly, EventTriggers.onClick()))
            assertEquals(listOf(22, 23), visibleSquares(24), "later, smoothly: $smoothly")
        }
    }

    @Test
    fun scrollingToTheEndAfterARemovalStopsAtTheNewEnd() = eachScrollingTile { list, scrollToEnd ->
        show(list(squares(10)))
        run(RemoveTilesEventSchema("remove", EventTriggers.onClick(), persistentListOf(scrollToEnd(false, EventTriggers.onSuccess())), TILE, persistentListOf("i8", "i9")))
        assertEquals(listOf(6, 7), visibleSquares(10))
    }

    @Test
    fun aConversationThatKeepsGrowingStaysAtItsEnd() = eachScrollingTile { list, scrollToEnd ->
        show(list(squares(4)))
        repeat(12) { burst ->
            run(add(from = 4 + burst * 3, count = 3, then = scrollToEnd(burst % 2 == 0, EventTriggers.onSuccess())))
            val total = 7 + burst * 3
            assertEquals(listOf(total - 2, total - 1), visibleSquares(total), "burst $burst")
        }
    }

    @Test
    fun theEndOfALastItemLongerThanTheListIsReached() = tileScreenTest {
        val padding = PaddingSchema(10, 10, 10, 10)
        listOf(false, true).forEach { smoothly ->
            show(column(fixedStyle(100, 100), listOf(square("a"), square("i0", side = 400)), contentPadding = padding))
            run(toBottom(smoothly))
            assertEquals("10,-310 400x400", place("i0").replace(Regex(" .*"), " 400x400"))

            show(row(fixedStyle(100, 100), listOf(square("a"), square("i0", side = 400)), contentPadding = padding))
            run(toEnd(smoothly))
            assertEquals("-310,10", place("i0").substringBefore(" "))
        }
    }

    @Test
    fun scrollingAnEmptyOrAGoneTileDoesNothing() = eachScrollingTile { list, scrollToEnd ->
        show(list(emptyList()))
        run(scrollToEnd(false, EventTriggers.onClick()), scrollToEnd(true, EventTriggers.onClick()))
        assertEquals(emptyList(), visibleSquares(1))

        show(list(squares(4)))
        update("visibility" to "GONE")
        run(scrollToEnd(false, EventTriggers.onClick()))
        update("visibility" to "VISIBLE")
        assertEquals(listOf(0, 1), visibleSquares(4))
    }

    @Test
    fun aLazyListScrollsToAnIndexThatWasJustAdded() = tileScreenTest {
        show(column(fixedStyle(100, 100), squares(4)))
        run(add(from = 4, count = 20, then = ScrollColumnTileEventSchema("scroll", EventTriggers.onSuccess(), null, TILE, ScrollColumnTileEventSchema.Where.To(12), false)))
        assertEquals(listOf(12, 13), visibleSquares(24))

        show(row(fixedStyle(100, 100), squares(4)))
        run(add(from = 4, count = 20, then = ScrollRowTileEventSchema("scroll", EventTriggers.onSuccess(), null, TILE, ScrollRowTileEventSchema.Where.To(12), false)))
        assertEquals(listOf(12, 13), visibleSquares(24))
    }

    @Test
    fun aPagedTileGoesToThePagesThatWereJustAdded() = eachPagedTile { pages ->
        listOf(false, true).forEach { smoothly ->
            show(pages(squares(3), emptyList()))
            run(add(from = 3, count = 3, then = toPage(ScrollPagerTileEventSchema.Where.End, smoothly, EventTriggers.onSuccess())))
            assertEquals(5, page(), "smoothly: $smoothly")
        }

        show(pages(squares(1), emptyList()))
        run(add(from = 1, count = 1, then = toPage(ScrollPagerTileEventSchema.Where.NextPage, false, EventTriggers.onSuccess())))
        assertEquals(1, page())
    }

    @Test
    fun commandsOfTheSameChainAreAllObeyed() = eachPagedTile { pages ->
        show(pages(squares(6), emptyList()))
        run(*Array(3) { toPage(ScrollPagerTileEventSchema.Where.NextPage, false) })
        assertEquals(3, page())
    }

    @Test
    fun theEndOfAPagedTileIsTheLastPageItHasNow() = eachPagedTile { pages ->
        val events = listOf(
            listener("end", EventTriggers.onPageChanged(Direction.End)),
            listener("start", EventTriggers.onPageChanged(Direction.Start))
        )
        show(pages(squares(3), events))
        run(add(from = 3, count = 1))
        run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
        run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
        assertEquals(emptyList(), edges(), "page 2 is no longer the last one")
        run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
        assertEquals<List<Pair<String, Any?>>>(listOf("end" to 3), edges())

        run(RemoveTilesEventSchema("remove", EventTriggers.onClick(), null, TILE, persistentListOf("i2", "i3")))
        assertEquals(1, page())
        assertEquals<List<Pair<String, Any?>>>(listOf("end" to 3, "end" to 1), edges())
    }

    @Test
    fun aCarouselFollowsItsContentPaddingAndKeepsItsItem() = tileScreenTest {
        listOf<(Int) -> TileSchema>(
            { padding -> uncontained(squares(6), emptyList()).copy(type = CarouselTileSchema.CarouselTypeSchema.Uncontained(40), contentPadding = padding) },
            { padding -> uncontained(squares(6), emptyList()).copy(type = CarouselTileSchema.CarouselTypeSchema.MultiBrowse(60), contentPadding = padding) },
            { padding -> hero(squares(6), emptyList()).copy(contentPadding = padding) }
        ).forEach { carousel ->
            show(carousel(20))
            val declared = place("i0")
            show(carousel(0))
            update("contentPadding" to 20)
            assertEquals(declared, place("i0"))

            run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
            val item = place("i1")
            update("contentPadding" to 0)
            update("contentPadding" to 20)
            assertEquals(item, place("i1"))
        }
    }

    private fun add(from: Int, count: Int, then: EventSchema? = null) = AddTilesEventSchema(
        "add", EventTriggers.onClick(), listOfNotNull(then).toPersistentList(), TILE,
        squares(count, from).toPersistentList(), AddTilesEventSchema.InsertionPosition.End
    )

    private fun toBottom(smoothly: Boolean, trigger: EventTrigger = EventTriggers.onClick()) =
        ScrollColumnTileEventSchema("scroll", trigger, null, TILE, ScrollColumnTileEventSchema.Where.Bottom, smoothly)

    private fun toEnd(smoothly: Boolean, trigger: EventTrigger = EventTriggers.onClick()) =
        ScrollRowTileEventSchema("scroll", trigger, null, TILE, ScrollRowTileEventSchema.Where.End, smoothly)

    private fun toPage(where: ScrollPagerTileEventSchema.Where, smoothly: Boolean, trigger: EventTrigger = EventTriggers.onClick()) =
        ScrollPagerTileEventSchema("page", trigger, null, TILE, where, smoothly)

    private fun eachScrollingTile(check: suspend TileScreen.((List<TileSchema>) -> TileSchema, (Boolean, EventTrigger) -> EventSchema) -> Unit) = tileScreenTest {
        val size = fixedStyle(100, 100)
        check({ (inColumn(*it.toTypedArray()) as ColumnTileSchema).copy(id = TILE, style = size, scrollable = true) }, ::toBottom)
        check({ (inRow(*it.toTypedArray()) as RowTileSchema).copy(id = TILE, style = size, scrollable = true) }, ::toEnd)
        check({ column(size, it) }, ::toBottom)
        check({ row(size, it) }, ::toEnd)
    }

    /** The page the tile is on, as its last `OnPageChanged` told. */
    private fun TileScreen.page() = harness.received.lastOrNull { it.first == "page" }?.second ?: 0

    private fun TileScreen.edges() = harness.received.filter { it.first != "page" }

    private fun eachPagedTile(test: suspend TileScreen.((List<TileSchema>, List<EventSchema>) -> TileSchema) -> Unit) = tileScreenTest {
        val page = listener("page", EventTriggers.onPageChanged(Direction.Any))
        suspend fun check(pages: (List<TileSchema>, List<EventSchema>) -> TileSchema) = test { tiles, events -> pages(tiles, events + page) }

        check { tiles, events -> PagerTileSchema(TILE, tiles.toPersistentList(), events.toPersistentList(), fixedStyle(50, 50), null, TileSchema.Visibility.VISIBLE) }
        check { tiles, events -> VerticalPagerTileSchema(TILE, tiles.toPersistentList(), events.toPersistentList(), fixedStyle(50, 50), null, TileSchema.Visibility.VISIBLE) }
        check(::uncontained)
        check(::hero)
    }

    private fun uncontained(tiles: List<TileSchema>, events: List<EventSchema>) = CarouselTileSchema(
        TILE, tiles.toPersistentList(), events.toPersistentList(), fixedStyle(100, 50), null, TileSchema.Visibility.VISIBLE,
        CarouselTileSchema.CarouselTypeSchema.Uncontained(100)
    )

    private fun hero(tiles: List<TileSchema>, events: List<EventSchema>) = HorizontalCenteredHeroCarouselTileSchema(
        TILE, tiles.toPersistentList(), events.toPersistentList(), fixedStyle(100, 50), null, TileSchema.Visibility.VISIBLE
    )
}
