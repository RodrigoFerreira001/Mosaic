package dev.catbit.mosaic.server.builder.tile.builders.progress

import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularProgressIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearProgressIndicatorTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProgressIndicatorBuildersTest {

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun untouchedIndicatorsHaveNoOptionalFields() = testCase {
        val c = given { build<CircularProgressIndicatorTileSchema> { CircularProgressIndicator() } }

        val l = whenever { build<LinearProgressIndicatorTileSchema> { LinearProgressIndicator() } }

        then { listOf(c.color, c.trackColor, c.strokeWidth, c.strokeCap, l.color, l.trackColor, l.strokeCap).forEach { assertNull(it) } }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val c = given {
            build<CircularProgressIndicatorTileSchema> {
                CircularProgressIndicator(progress = 0.5f, color = color(themeColorPrimary()), trackColor = color(themeColorSecondary()), strokeWidth = 8, strokeCap = strokeCapSquare())
            }
        }

        val l = whenever {
            build<LinearProgressIndicatorTileSchema> {
                LinearProgressIndicator(color = color(themeColorPrimary()), trackColor = color(themeColorSecondary()), strokeCap = strokeCapButt())
            }
        }

        then {
            assertEquals(8, c.strokeWidth)
            assertEquals(StrokeCapSchema.SQUARE, c.strokeCap)
            assertEquals(color(themeColorSecondary()), c.trackColor)
            assertEquals(StrokeCapSchema.BUTT, l.strokeCap)
            assertEquals(color(themeColorPrimary()), l.color)
        }
    }

    @Test
    fun theStrokeCapHelpersMapToTheirValues() = testCase {
        val results = whenever { listOf(strokeCapButt(), strokeCapRound(), strokeCapSquare()) }

        then { assertEquals(listOf(StrokeCapSchema.BUTT, StrokeCapSchema.ROUND, StrokeCapSchema.SQUARE), results) }
    }
}
