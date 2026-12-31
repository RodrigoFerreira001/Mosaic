package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.column.ScrollColumnTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.row.ScrollRowTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.RemoveTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

/** When `OnScrollThresholdReached` fires, in a list that shows two items at a time. */
class ScrollThresholdTest : PlatformUiTest() {

    @Test
    fun itDoesNotFireFarFromTheEnd() = eachList { list ->
        whenever { show(list(squares(20), 3)) }

        then { assertEquals(0, fired()) }
    }

    @Test
    fun itFiresWhenTheEndComesWithinTheThreshold() = eachList { list ->
        given { show(list(squares(20), 3)) }

        whenever { scrollTo(16) }

        then { assertEquals(1, fired(), "17 is the third from the end") }
    }

    @Test
    fun itDoesNotFireAgainWhileTheListDoesNotGrow() = eachList { list ->
        given {
            show(list(squares(20), 3))
            scrollTo(16)
        }

        whenever {
            scrollTo(18)
            scrollTo(0)
            scrollTo(18)
        }

        then { assertEquals(1, fired(), "the list did not grow") }
    }

    @Test
    fun pagesTooShortToFillTheListKeepAskingForMore() = eachList { list ->
        given {
            show(list(squares(4), 5))
            assertEquals(1, fired())
        }

        case("a page that still ends within the threshold") {
            whenever { load(from = 4, count = 2) }

            then { assertEquals(2, fired(), "6 items still end within 5 of the last visible one") }
        }

        case("a page that fills the list") {
            whenever { load(from = 6, count = 14) }

            then { assertEquals(2, fired(), "the end is now far away") }
        }

        case("a scroll near the end") {
            whenever { scrollTo(18) }

            then { assertEquals(3, fired()) }
        }
    }

    @Test
    fun theLoadingPlaceholderIsNotAPage() = eachList { list ->
        given { show(list(squares(4), 5)) }

        whenever {
            run(add(square("loading")))
            run(remove("loading"))
            run(add(square("loading")))
        }

        then { assertEquals(1, fired()) }
    }

    @Test
    fun withoutAPlaceholderEverySingleItemCounts() = eachList { list ->
        given { show(list(squares(4), 9)) }

        whenever {
            update("considerLoadingItemAtEndOnThresholdReached" to false)
            repeat(3) { run(add(*squares(1, from = 4 + it).toTypedArray())) }
        }

        then { assertEquals(4, fired()) }
    }

    @Test
    fun aFailingServerIsNotAskedAgainUntilTheUserComesBack() = eachList { list ->
        val failures = given {
            mapOf<String, TileScreen.() -> Unit>(
                "an error in its place" to { run(remove("loading"), add(square("error"))) },
                "an error that reuses the id" to { run(remove("loading"), add(dev.catbit.mosaic.client.test.support.column("loading"))) },
                "an error added afterwards" to { run(remove("loading")); run(add(square("error"))) },
                "nothing in its place" to { run(remove("loading")) }
            )
        }

        forEachCase(failures) { (_, breakTheRequest) ->
            case("the request fails") {
                given {
                    show(list(squares(20), 3))
                    scrollTo(18)
                    run(add(square("loading")))
                }

                whenever { breakTheRequest() }

                then { assertEquals(1, fired(), "it would repeat a failing request endlessly") }
            }

            case("the user comes back") {
                whenever {
                    scrollTo(0)
                    scrollTo(20)
                }

                then { assertEquals(2, fired()) }
            }

            case("the next page arrives") {
                whenever {
                    run(remove("error", "loading"), add(square("loading")))
                    run(remove("loading"), add(*squares(10, from = 20).toTypedArray()))
                }

                then { assertEquals(2, fired()) }
            }

            case("the user reaches the new end") {
                whenever { scrollTo(28) }

                then { assertEquals(3, fired()) }
            }
        }
    }

    @Test
    fun aRequestStillRunningIsNotRepeated() = eachList { list ->
        given { show(list(squares(20), 3)) }

        whenever {
            scrollTo(18)
            run(add(square("loading")))
            repeat(3) {
                scrollTo(0)
                scrollTo(20)
            }
        }

        then { assertEquals(1, fired()) }
    }

    @Test
    fun thePlaceholderLeavingUnderTheThresholdIsNotAReturn() = eachList { list ->
        given { show(list(squares(20), 3)) }

        whenever {
            scrollTo(18)
            run(add(square("loading")))
            scrollTo(16)
            run(remove("loading"))
        }

        then { assertEquals(1, fired(), "the page may still be on its way") }
    }

    @Test
    fun aListThatShrinksIntoTheThresholdAsksAgain() = eachList { list ->
        given {
            show(list(squares(20), 3))
            scrollTo(18)
            assertEquals(1, fired())
        }

        whenever { run(remove(*Array(16) { "i${it + 4}" })) }

        then { assertEquals(2, fired(), "4 items, all within the threshold") }
    }

    @Test
    fun aListThatGrowsAgainAsksAgainAtItsEnd() = eachList { list ->
        given {
            show(list(squares(20), 3))
            scrollTo(18)
            run(remove(*Array(16) { "i${it + 4}" }))
        }

        whenever {
            load(from = 4, count = 16)
            scrollTo(18)
        }

        then { assertEquals(3, fired()) }
    }

    @Test
    fun aNewThresholdIsObeyedAtOnce() = eachList { list ->
        given { show(list(squares(20), 2)) }

        whenever { update("scrollThreshold" to 25) }

        then { assertEquals(1, fired()) }
    }

    @Test
    fun theSameThresholdAgainDoesNotFireWhileTheListDoesNotGrow() = eachList { list ->
        given {
            show(list(squares(20), 2))
            update("scrollThreshold" to 25)
        }

        whenever {
            update("scrollThreshold" to 2)
            update("scrollThreshold" to 25)
        }

        then { assertEquals(1, fired(), "the list did not grow") }
    }

    @Test
    fun aFirstThresholdIsObeyedAtOnce() = eachList { list ->
        given { show(list(squares(20), null)) }

        whenever { update("scrollThreshold" to 25) }

        then { assertEquals(1, fired()) }
    }

    @Test
    fun anEmptyListFiresOnlyWhenItGetsItems() = eachList { list ->
        given {
            show(list(emptyList(), 5))
            assertEquals(0, fired())
        }

        whenever { load(from = 0, count = 3) }

        then { assertEquals(1, fired()) }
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

    private fun eachList(check: suspend TestCase<TileScreen>.((List<TileSchema>, Int?) -> TileSchema) -> Unit) = tileScreenTest {
        val events: List<EventSchema> = listOf(listener("more", EventTriggers.onScrollThresholdReached()))
        forEachCase(listOf("column", "row")) { list ->
            check { tiles, threshold ->
                if (list == "column") column(fixedStyle(100, 100), tiles, threshold = threshold, events = events)
                else row(fixedStyle(100, 100), tiles, threshold = threshold, events = events)
            }
        }
    }
}
