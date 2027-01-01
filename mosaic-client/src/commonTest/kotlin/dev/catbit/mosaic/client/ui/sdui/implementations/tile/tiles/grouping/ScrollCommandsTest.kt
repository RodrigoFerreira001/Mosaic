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
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

/** Scroll commands act on the children the tile has when they run, including the ones added just before. */
class ScrollCommandsTest : PlatformUiTest() {

    @Test
    fun scrollingToTheEndShowsWhatWasJustAdded() = eachScrollingTile { list, scrollToEnd ->
        forEachCase(listOf(false, true)) { smoothly ->
            given {
                show(list(squares(4)))
                run(add(from = 4, count = 20, then = scrollToEnd(smoothly, EventTriggers.onSuccess())))
                assertEquals(listOf(22, 23), visibleSquares(24), "in the chain that added them, smoothly: $smoothly")
                show(list(squares(4)))
            }

            whenever {
                run(add(from = 4, count = 20))
                run(scrollToEnd(smoothly, EventTriggers.onClick()))
            }

            then { assertEquals(listOf(22, 23), visibleSquares(24), "later, smoothly: $smoothly") }
        }
    }

    @Test
    fun scrollingToTheEndAfterARemovalStopsAtTheNewEnd() = eachScrollingTile { list, scrollToEnd ->
        given { show(list(squares(10))) }

        whenever {
            run(RemoveTilesEventSchema("remove", EventTriggers.onClick(), persistentListOf(scrollToEnd(false, EventTriggers.onSuccess())), TILE, persistentListOf("i8", "i9")))
        }

        then { assertEquals(listOf(6, 7), visibleSquares(10)) }
    }

    @Test
    fun aConversationThatKeepsGrowingStaysAtItsEnd() = eachScrollingTile { list, scrollToEnd ->
        given { show(list(squares(4))) }

        forEachCase(List(12) { it }) { burst ->
            whenever { run(add(from = 4 + burst * 3, count = 3, then = scrollToEnd(burst % 2 == 0, EventTriggers.onSuccess()))) }

            then {
                val total = 7 + burst * 3
                assertEquals(listOf(total - 2, total - 1), visibleSquares(total))
            }
        }
    }

    @Test
    fun theEndOfALastItemLongerThanTheListIsReached() = tileScreenTest {
        val padding = given { PaddingSchema(10, 10, 10, 10) }

        forEachCase(listOf(false, true)) { smoothly ->
            given {
                show(column(fixedStyle(100, 100), listOf(square("a"), square("i0", side = 400)), contentPadding = padding))
                run(toBottom(smoothly))
                assertEquals("10,-310 400x400", place("i0").replace(Regex(" .*"), " 400x400"), "$smoothly")
                show(row(fixedStyle(100, 100), listOf(square("a"), square("i0", side = 400)), contentPadding = padding))
            }

            whenever { run(toEnd(smoothly)) }

            then { assertEquals("-310,10", place("i0").substringBefore(" "), "$smoothly") }
        }
    }

    @Test
    fun scrollingAnEmptyOrAGoneTileDoesNothing() = eachScrollingTile { list, scrollToEnd ->
        given {
            show(list(emptyList()))
            run(scrollToEnd(false, EventTriggers.onClick()), scrollToEnd(true, EventTriggers.onClick()))
            assertEquals(emptyList(), visibleSquares(1))
            show(list(squares(4)))
        }

        whenever {
            update("visibility" to "GONE")
            run(scrollToEnd(false, EventTriggers.onClick()))
            update("visibility" to "VISIBLE")
        }

        then { assertEquals(listOf(0, 1), visibleSquares(4)) }
    }

    @Test
    fun aLazyListScrollsToAnIndexThatWasJustAdded() = tileScreenTest {
        given {
            show(column(fixedStyle(100, 100), squares(4)))
            run(add(from = 4, count = 20, then = ScrollColumnTileEventSchema("scroll", EventTriggers.onSuccess(), null, TILE, ScrollColumnTileEventSchema.Where.To(12), false)))
            assertEquals(listOf(12, 13), visibleSquares(24))
            show(row(fixedStyle(100, 100), squares(4)))
        }

        whenever {
            run(add(from = 4, count = 20, then = ScrollRowTileEventSchema("scroll", EventTriggers.onSuccess(), null, TILE, ScrollRowTileEventSchema.Where.To(12), false)))
        }

        then { assertEquals(listOf(12, 13), visibleSquares(24)) }
    }

    @Test
    fun aPagedTileGoesToThePagesThatWereJustAdded() = eachPagedTile { pages ->
        forEachCase(listOf(false, true)) { smoothly ->
            given { show(pages(squares(3), emptyList())) }

            whenever { run(add(from = 3, count = 3, then = toPage(ScrollPagerTileEventSchema.Where.End, smoothly, EventTriggers.onSuccess()))) }

            then { assertEquals(5, page(), "smoothly: $smoothly") }
        }

        case("the next page is the one added") {
            given { show(pages(squares(1), emptyList())) }

            whenever { run(add(from = 1, count = 1, then = toPage(ScrollPagerTileEventSchema.Where.NextPage, false, EventTriggers.onSuccess()))) }

            then { assertEquals(1, page()) }
        }
    }

    @Test
    fun commandsOfTheSameChainAreAllObeyed() = eachPagedTile { pages ->
        forEachCase(listOf(false, true)) { smoothly ->
            given { show(pages(squares(8), emptyList())) }

            case("forwards") {
                whenever { run(*Array(4) { toPage(ScrollPagerTileEventSchema.Where.NextPage, smoothly) }) }

                then { assertEquals(4, page(), "smoothly: $smoothly") }
            }

            case("and back") {
                whenever { run(*Array(3) { toPage(ScrollPagerTileEventSchema.Where.PreviousPage, smoothly) }) }

                then { assertEquals(1, page(), "smoothly: $smoothly") }
            }
        }
    }

    @Test
    fun aPageThatIsNoLongerTheLastOneIsNotTheEnd() = eachPagedTile { pages ->
        val events = given {
            listOf(
                listener("end", EventTriggers.onPageChanged(Direction.End)),
                listener("start", EventTriggers.onPageChanged(Direction.Start))
            )
        }

        given { show(pages(squares(3), events)) }

        whenever {
            run(add(from = 3, count = 1))
            run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
            run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
        }

        then { assertEquals(emptyList(), edges(), "page 2 is no longer the last one") }
    }

    @Test
    fun theLastPageThatWasAddedIsTheEnd() = eachPagedTile { pages ->
        val events = given {
            listOf(
                listener("end", EventTriggers.onPageChanged(Direction.End)),
                listener("start", EventTriggers.onPageChanged(Direction.Start))
            )
        }

        given {
            show(pages(squares(3), events))
            run(add(from = 3, count = 1))
            run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
            run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
        }

        whenever { run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false)) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("end" to 3), edges()) }
    }

    @Test
    fun aRemovalOfTheLastPagesMakesAnotherOneTheEnd() = eachPagedTile { pages ->
        val events = given {
            listOf(
                listener("end", EventTriggers.onPageChanged(Direction.End)),
                listener("start", EventTriggers.onPageChanged(Direction.Start))
            )
        }

        given {
            show(pages(squares(3), events))
            run(add(from = 3, count = 1))
            run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
            run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
            run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
        }

        whenever { run(RemoveTilesEventSchema("remove", EventTriggers.onClick(), null, TILE, persistentListOf("i2", "i3"))) }

        then {
            assertEquals(1, page())
            assertEquals<List<Pair<String, Any?>>>(listOf("end" to 3, "end" to 1), edges())
        }
    }

    @Test
    fun aCarouselFollowsItsContentPaddingAndKeepsItsItem() = tileScreenTest {
        forEachCase(mapOf<String, (Int) -> TileSchema>(
            "uncontained" to { padding -> uncontained(squares(6), emptyList()).copy(type = CarouselTileSchema.CarouselTypeSchema.Uncontained(40), contentPadding = padding) },
            "multi browse" to { padding -> uncontained(squares(6), emptyList()).copy(type = CarouselTileSchema.CarouselTypeSchema.MultiBrowse(60), contentPadding = padding) },
            "hero" to { padding -> hero(squares(6), emptyList()).copy(contentPadding = padding) }
        )) { (name, carousel) ->
            given { show(carousel(20)) }

            val declared = given { place("i0") }

            given {
                show(carousel(0))
                update("contentPadding" to 20)
                assertEquals(declared, place("i0"), name)
                run(toPage(ScrollPagerTileEventSchema.Where.NextPage, false))
            }

            val item = given { place("i1") }

            whenever {
                update("contentPadding" to 0)
                update("contentPadding" to 20)
            }

            then { assertEquals(item, place("i1"), name) }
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

    private fun eachScrollingTile(
        check: suspend TestCase<TileScreen>.((List<TileSchema>) -> TileSchema, (Boolean, EventTrigger) -> EventSchema) -> Unit
    ) = tileScreenTest {
        val size = given { fixedStyle(100, 100) }

        case("column") { check({ (inColumn(*it.toTypedArray()) as ColumnTileSchema).copy(id = TILE, style = size, scrollable = true) }, ::toBottom) }
        case("row") { check({ (inRow(*it.toTypedArray()) as RowTileSchema).copy(id = TILE, style = size, scrollable = true) }, ::toEnd) }
        case("lazy column") { check({ column(size, it) }, ::toBottom) }
        case("lazy row") { check({ row(size, it) }, ::toEnd) }
    }

    /** The page the tile is on, as its last `OnPageChanged` told. */
    private fun TileScreen.page() = harness.received.lastOrNull { it.first == "page" }?.second ?: 0

    private fun TileScreen.edges() = harness.received.filter { it.first != "page" }

    private fun eachPagedTile(check: suspend TestCase<TileScreen>.((List<TileSchema>, List<EventSchema>) -> TileSchema) -> Unit) = tileScreenTest {
        val page = given { listener("page", EventTriggers.onPageChanged(Direction.Any)) }
        val kinds = given {
            mapOf<String, (List<TileSchema>, List<EventSchema>) -> TileSchema>(
                "pager" to { tiles, events -> PagerTileSchema(TILE, tiles.toPersistentList(), events.toPersistentList(), fixedStyle(50, 50), null, TileSchema.Visibility.VISIBLE) },
                "vertical pager" to { tiles, events -> VerticalPagerTileSchema(TILE, tiles.toPersistentList(), events.toPersistentList(), fixedStyle(50, 50), null, TileSchema.Visibility.VISIBLE) },
                "carousel" to ::uncontained,
                "hero carousel" to ::hero
            )
        }

        kinds.forEach { (name, pages) -> case(name) { check { tiles, events -> pages(tiles, events + page) } } }
    }

    private fun uncontained(tiles: List<TileSchema>, events: List<EventSchema>) = CarouselTileSchema(
        TILE, tiles.toPersistentList(), events.toPersistentList(), fixedStyle(100, 50), null, TileSchema.Visibility.VISIBLE,
        CarouselTileSchema.CarouselTypeSchema.Uncontained(100)
    )

    private fun hero(tiles: List<TileSchema>, events: List<EventSchema>) = HorizontalCenteredHeroCarouselTileSchema(
        TILE, tiles.toPersistentList(), events.toPersistentList(), fixedStyle(100, 50), null, TileSchema.Visibility.VISIBLE
    )
}
