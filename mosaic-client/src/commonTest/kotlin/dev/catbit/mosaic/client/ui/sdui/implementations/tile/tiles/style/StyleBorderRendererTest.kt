package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.style

import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class StyleBorderRendererTest : PlatformUiTest() {

    /** Whether the corner, the third and the fourth pixels of the middle row, and the center are red. */
    private suspend fun TileScreen.redsWith(radius: RadiusSchema?): List<Boolean> {
        val tile = column(TILE).copy(style = fixedStyle(40, 40).copy(border = BorderSchema(ColorSchema.Hex("#FF0000"), 3, radius)))
        val shown = looks(tile)
        return listOf(0 to 0, 2 to 20, 3 to 20, 20 to 20).map { (x, y) -> shown[x, y] == redColor }
    }

    @Test
    fun aBorderIsDrawnInsideTheTileWithItsThicknessAndColor() = tileScreenTest {
        val reds = whenever { redsWith(radius = null) }

        then { assertEquals(listOf(true, true, false, false), reds) }
    }

    @Test
    fun aRadiusRoundsTheCornersOfTheBorder() = tileScreenTest {
        val reds = whenever { redsWith(RadiusSchema(12, 12, 12, 12)) }

        then { assertEquals(listOf(false, true, false, false), reds) }
    }
}
