package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalStaggeredGridTileSchema
import kotlin.test.Test
import kotlinx.collections.immutable.toPersistentList

class LazyVerticalStaggeredGridTileTest : PlatformUiTest() {

    @Test
    fun itIsALazyGrid() = tileScreenTest {
        isALazyGrid(vertical = true, staggered = true) {
            LazyVerticalStaggeredGridTileSchema(
                id = TILE, tiles = it.base.tiles.toPersistentList(), events = it.base.events.toPersistentList(), style = it.base.style,
                searchableTerms = null, visibility = it.base.visibility, columns = it.cells, filterChildrenByTerm = it.filter,
                contentPadding = it.padding, verticalSpacing = it.main, horizontalSpacing = it.cross, reverseLayout = it.reverse, userScrollEnabled = it.userScroll
            )
        }
    }
}
