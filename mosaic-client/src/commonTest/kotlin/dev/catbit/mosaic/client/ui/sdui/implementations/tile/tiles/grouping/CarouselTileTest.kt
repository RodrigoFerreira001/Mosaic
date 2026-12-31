package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CarouselTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CarouselTileSchema.CarouselTypeSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalTestApi::class)
class CarouselTileTest : PlatformUiTest() {

    private val uncontained = CarouselTypeSchema.Uncontained(80)

    private fun carousel(base: Base, type: CarouselTypeSchema = uncontained) = CarouselTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility, type = type
    )

    @Test
    fun itIsAContainerThatIgnoresTaps() = tileScreenTest {
        forEachCase(listOf(uncontained, CarouselTypeSchema.MultiBrowse(80))) { type ->
            isAContainer(Gestures.ONLY_LONG_PRESS) { carousel(it, type) }
        }
    }

    @Test
    fun itTellsEachItemItIsOn() = tileScreenTest {
        forEachCase(listOf(CarouselTypeSchema.Uncontained(100), CarouselTypeSchema.MultiBrowse(100))) { type ->
            tellsEachPageItIsOn({ node().performTouchInput { swipeLeft(startX = 90f, endX = 10f, durationMillis = 2000) } }, { (it as CarouselTileSchema).copy(userScrollEnabled = false) }) { carousel(it, type) }
        }
    }

    @Test
    fun anUncontainedCarouselGivesEveryItemTheSameWidth() = tileScreenTest {
        val result = whenever { shares(carousel(colored(300))) }

        then { assertEquals(listOf(0..79, 80..159, 160..239, 240..299, null), result) }
    }

    /** The edges are antialiased, so a width or a position may be read one pixel off. */
    @Test
    fun aMultiBrowseCarouselShrinksItsLastItemsWithinTheirBounds() = tileScreenTest {
        suspend fun TileScreen.widths(type: CarouselTypeSchema) = shares(carousel(colored(300), type)).filterNotNull().map { it.last - it.first + 1 }

        val default = whenever { widths(CarouselTypeSchema.MultiBrowse(150)) }

        then {
            assertEquals(default.sortedDescending(), default)
            assertTrue(default.first() in 149..151, "the preferred width: $default")
            assertTrue(default.last() in 39..57, "the default bounds: $default")
            assertTrue(widths(CarouselTypeSchema.MultiBrowse(100)).first() in 95..105)
            assertTrue(widths(CarouselTypeSchema.MultiBrowse(150, minSmallItemWidth = 10, maxSmallItemWidth = 12)).last() in 9..13)
            assertTrue(widths(CarouselTypeSchema.MultiBrowse(150, minSmallItemWidth = 70, maxSmallItemWidth = 80)).last() in 69..81)
            assertTrue(widths(CarouselTypeSchema.MultiBrowse(150, maxSmallItemWidth = 45)).last() in 39..46)
        }
    }

    @Test
    fun theSpacingSeparatesTheItemsAndThePaddingComesBeforeTheFirst() = tileScreenTest {
        forEachCase(listOf(uncontained, CarouselTypeSchema.MultiBrowse(150))) { type ->
            val (first, second) = whenever { shares(carousel(colored(300), type).copy(itemSpacing = 10)).filterNotNull() }

            then {
                assertEquals(0, first.first, "$type")
                assertTrue(second.first - first.last - 1 in 9..11, "$type: spacing")
                assertTrue(shares(carousel(colored(300), type).copy(contentPadding = 15)).filterNotNull().first().first in 14..16, "$type: padding")
            }
        }
    }
}
