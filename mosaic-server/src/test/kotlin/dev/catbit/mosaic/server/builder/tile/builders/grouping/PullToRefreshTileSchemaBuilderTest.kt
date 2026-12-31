package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PullToRefreshTileSchemaBuilderTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as PullToRefreshTileSchema

    @Test
    fun anUntouchedTileHasNoOptionalFields() = testCase {
        val tile = whenever { build { PullToRefresh(tiles = { }) } }

        then {
            assertNull(tile.enabled)
            assertNull(tile.threshold)
            assertNull(tile.contentAlignment)
            assertNull(tile.indicator)
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val tile = whenever {
            build {
                PullToRefresh(
                    tiles = { },
                    enabled = false,
                    threshold = 120,
                    contentAlignment = alignToCenter(),
                    indicator = { Icon(id = "spinner", icon = icon("refresh")) }
                )
            }
        }

        then {
            assertEquals(false, tile.enabled)
            assertEquals(120, tile.threshold)
            assertEquals(AlignmentSchema.TwoDimensional.Center, tile.contentAlignment)
            assertEquals("spinner", tile.indicator?.id)
        }
    }
}
