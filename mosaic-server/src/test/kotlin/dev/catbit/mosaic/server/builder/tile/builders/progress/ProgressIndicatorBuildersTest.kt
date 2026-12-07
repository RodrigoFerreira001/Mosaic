package dev.catbit.mosaic.server.builder.tile.builders.progress

import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularProgressIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearProgressIndicatorTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProgressIndicatorBuildersTest {

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun untouchedIndicatorsHaveNoneOfTheNewFields() {
        val c = build<CircularProgressIndicatorTileSchema> { CircularProgressIndicator() }
        val l = build<LinearProgressIndicatorTileSchema> { LinearProgressIndicator() }

        listOf(c.color, c.trackColor, c.strokeWidth, c.strokeCap, l.color, l.trackColor, l.strokeCap).forEach { assertNull(it) }
    }

    @Test
    fun everyNewParameterReachesTheSchema() {
        val c = build<CircularProgressIndicatorTileSchema> {
            CircularProgressIndicator(progress = 0.5f, color = color(themeColorPrimary()), trackColor = color(themeColorSecondary()), strokeWidth = 8, strokeCap = strokeCapSquare())
        }
        val l = build<LinearProgressIndicatorTileSchema> {
            LinearProgressIndicator(color = color(themeColorPrimary()), trackColor = color(themeColorSecondary()), strokeCap = strokeCapButt())
        }

        assertEquals(8, c.strokeWidth)
        assertEquals(StrokeCapSchema.SQUARE, c.strokeCap)
        assertEquals(color(themeColorSecondary()), c.trackColor)
        assertEquals(StrokeCapSchema.BUTT, l.strokeCap)
        assertEquals(color(themeColorPrimary()), l.color)
    }

    @Test
    fun theStrokeCapHelpersMapToTheirValues() {
        assertEquals(StrokeCapSchema.BUTT, strokeCapButt())
        assertEquals(StrokeCapSchema.ROUND, strokeCapRound())
        assertEquals(StrokeCapSchema.SQUARE, strokeCapSquare())
    }
}
