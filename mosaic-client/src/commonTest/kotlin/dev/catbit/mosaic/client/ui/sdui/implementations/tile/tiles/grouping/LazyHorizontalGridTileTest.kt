package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalGridTileSchema
import kotlin.test.Test
import kotlinx.collections.immutable.toPersistentList

class LazyHorizontalGridTileTest : PlatformUiTest() {

    @Test
    fun itIsALazyGrid() = tileScreenTest {
        isALazyGrid(vertical = false, staggered = false) {
            LazyHorizontalGridTileSchema(
                id = TILE, tiles = it.base.tiles.toPersistentList(), events = it.base.events.toPersistentList(), style = it.base.style,
                searchableTerms = null, visibility = it.base.visibility, rows = it.cells, filterChildrenByTerm = it.filter,
                contentPadding = it.padding, horizontalSpacing = it.main, verticalSpacing = it.cross, reverseLayout = it.reverse, userScrollEnabled = it.userScroll
            )
        }
    }
}
