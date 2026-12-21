package dev.catbit.mosaic.core.data.schemas.tile

import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals

class TileSchemaVisibilityTest {

    private fun tile(visibility: TileSchema.Visibility) = HorizontalDividerTileSchema(
        id = "t", events = null, style = StyleSchema.default(), searchableTerms = null, visibility = visibility
    )

    @Test
    fun onlyVisibleIsVisibleAndOnlyGoneIsGone() {
        assertEquals(listOf(true, false, false), TileSchema.Visibility.entries.map { tile(it).isVisible() })
        assertEquals(listOf(false, false, true), TileSchema.Visibility.entries.map { tile(it).isGone() })
    }
}
