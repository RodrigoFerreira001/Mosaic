package dev.catbit.mosaic.server.builder.tile.builders.divider

import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.VerticalDividerTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DividerTileSchemaBuildersTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun anUntouchedDividerHasNoThicknessAndNoColor() = testCase {
        val h = given { build { HorizontalDivider() } as HorizontalDividerTileSchema }

        val v = whenever { build { VerticalDivider() } as VerticalDividerTileSchema }

        then { listOf(h.thickness, h.color, v.thickness, v.color).forEach { assertNull(it) } }
    }

    @Test
    fun everyParameterReachesTheSchema() = testCase {
        val h = given { build { HorizontalDivider(id = "h", thickness = 3, color = color(themeColorPrimary())) } as HorizontalDividerTileSchema }

        val v = whenever { build { VerticalDivider(id = "v", thickness = 5, color = color(themeColorPrimary())) } as VerticalDividerTileSchema }

        then {
            assertEquals("h", h.id)
            assertEquals(3, h.thickness)
            assertEquals(color(themeColorPrimary()), h.color)
            assertEquals(5, v.thickness)
            assertEquals(color(themeColorPrimary()), v.color)
        }
    }
}
