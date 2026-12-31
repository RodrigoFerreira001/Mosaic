package dev.catbit.mosaic.server.builder.tile.builders.tooltip

import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip.TooltipTileSchema
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TooltipTileSchemaBuilderTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as TooltipTileSchema

    @Test
    fun anUntouchedTooltipHasNoOptionalFields() = testCase {
        val t = whenever { build { Tooltip(text = "Hint") { } } }

        then { listOf(t.tonalElevation, t.shadowElevation, t.focusable, t.enableUserInput, t.hasAction).forEach { assertNull(it) } }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val t = whenever {
            build {
                Tooltip(
                    text = "Hint", tonalElevation = elevation(2), shadowElevation = elevation(4),
                    focusable = true, enableUserInput = false, hasAction = true
                ) { }
            }
        }

        then {
            assertEquals(ElevationSchema.Dp(2), t.tonalElevation)
            assertEquals(ElevationSchema.Dp(4), t.shadowElevation)
            assertEquals(true, t.focusable)
            assertEquals(false, t.enableUserInput)
            assertEquals(true, t.hasAction)
        }
    }
}
