package dev.catbit.mosaic.core.data.schemas.tile

import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TileSchemaVisibilityTest {

    private fun tile(visibility: TileSchema.Visibility) = HorizontalDividerTileSchema(
        id = "t", events = null, style = StyleSchema.default(), searchableTerms = null, visibility = visibility
    )

    @Test
    fun onlyVisibleIsVisibleAndOnlyGoneIsGone() = testCase {
        val results = whenever {
            listOf(TileSchema.Visibility.entries.map { tile(it).isVisible() }, TileSchema.Visibility.entries.map { tile(it).isGone() })
        }

        then { assertEquals(listOf(listOf(true, false, false), listOf(false, false, true)), results) }
    }
}
