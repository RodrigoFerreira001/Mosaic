package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager.ScrollPagerTileEventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.HorizontalCenteredHeroCarouselTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalTestApi::class)
class HorizontalCenteredHeroCarouselTileTest : PlatformUiTest() {

    private fun hero(base: Base) = HorizontalCenteredHeroCarouselTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility
    )

    @Test
    fun itIsAContainerThatIgnoresTaps() = tileScreenTest {
        isAContainer(Gestures.ONLY_LONG_PRESS) { hero(it) }
    }

    @Test
    fun itTellsEachItemItIsOn() = tileScreenTest {
        tellsEachPageItIsOn({ node().performTouchInput { swipeLeft(startX = 90f, endX = 10f, durationMillis = 2000) } }, { (it as HorizontalCenteredHeroCarouselTileSchema).copy(userScrollEnabled = false) }) { hero(it) }
    }

    /** How wide the [colored] items around the second one are drawn, once it is the current one. */
    private suspend fun TileScreen.aroundTheSecond(tile: TileSchema): List<IntRange> {
        show(tile)
        run(toPage(ScrollPagerTileEventSchema.Where.NextPage))
        return shares().filterNotNull()
    }

    private fun IntRange.width() = last - first + 1

    @Test
    fun theCurrentItemIsLargeAndCenteredBetweenTwoSmallOnes() = tileScreenTest {
        val (before, current, after) = whenever { aroundTheSecond(hero(colored(300))) }

        then {
            assertEquals(before.width(), after.width())
            assertTrue(before.width() in 40..56, "the default bounds: ${before.width()}")
            assertEquals(300 - 2 * before.width(), current.width())
            assertEquals(0, shares(hero(colored(300))).first()?.first, "the first item has none before it")
        }
    }

    @Test
    fun theSmallItemsStayWithinTheirBounds() = tileScreenTest {
        val narrow = given { aroundTheSecond(hero(colored(300)).copy(minSmallItemWidth = 10, maxSmallItemWidth = 12)) }

        given { assertTrue(narrow.first().width() in 10..12 && narrow.last().width() in 10..12, "$narrow") }

        val wide = whenever { aroundTheSecond(hero(colored(300)).copy(minSmallItemWidth = 70, maxSmallItemWidth = 80)) }

        then { assertTrue(wide.first().width() in 70..80 && wide.last().width() in 70..80, "$wide") }
    }

    @Test
    fun aMaximumWidthMakesRoomForMoreLargeItems() = tileScreenTest {
        val items = whenever { aroundTheSecond(hero(colored(300)).copy(maxItemWidth = 120)) }

        then {
            assertEquals(4, items.size)
            assertTrue(items.all { it.width() <= 120 }, "$items")
        }
    }

    @Test
    fun theSpacingSeparatesTheItemsAndThePaddingComesBeforeTheFirst() = tileScreenTest {
        val (before, current, after) = whenever { aroundTheSecond(hero(colored(300)).copy(itemSpacing = 10)) }

        then {
            assertEquals(listOf(10, 10), listOf(current.first - before.last - 1, after.first - current.last - 1))
            assertTrue(assertNotNull(shares(hero(colored(300)).copy(contentPadding = 15)).first()).first in 14..16, "an antialiased edge may be read one pixel off")
        }
    }
}
