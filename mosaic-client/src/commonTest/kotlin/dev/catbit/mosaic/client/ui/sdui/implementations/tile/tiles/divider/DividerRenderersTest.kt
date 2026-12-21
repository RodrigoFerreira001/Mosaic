package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider

import kotlin.reflect.KClass
import dev.catbit.mosaic.client.test.support.anyTileRenderer
import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider.horizontal_divider.HorizontalDividerTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider.vertical_divider.VerticalDividerTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.VerticalDividerTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DividerRenderersTest : PlatformUiTest() {

    private val dividers = mapOf<KClass<out TileSchema>, TileRenderer<*>>(
        HorizontalDividerTileSchema::class to HorizontalDividerTileRenderer,
        VerticalDividerTileSchema::class to VerticalDividerTileRenderer
    )

    private val red = Color(0xFFFF0000)

    private fun wide(width: Int) = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(width), SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun tall(height: Int) = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Fixed(height))
    )

    private fun horizontal(thickness: Int? = null, color: ColorSchema? = null, style: StyleSchema = wide(100)) =
        HorizontalDividerTileSchema("h", null, style, null, TileSchema.Visibility.VISIBLE, thickness, color)

    private fun vertical(thickness: Int? = null, color: ColorSchema? = null, style: StyleSchema = tall(60)) =
        VerticalDividerTileSchema("v", null, style, null, TileSchema.Visibility.VISIBLE, thickness, color)

    private suspend fun TileSwitcher<TileSchema>.pixels(tile: TileSchema) = withTile(tile) { onRoot().captureToImage().toPixelMap() }

    private fun PixelMap.bounds(color: Color): IntArray? {
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) {
            left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
        }
        return if (right < 0) null else intArrayOf(left, top, right, bottom)
    }

    @Test
    fun aDefaultHorizontalDividerIsOneDpInTheDividerColorAcrossItsWidth() = tileTest(anyTileRenderer, childRenderers = dividers, density = 1f) {
        val map = pixels(horizontal())
        val expected = themeColor { outlineVariant }

        assertEquals(100 + 16, map.width)
        assertEquals(1 + 16, map.height)
        assertEquals(expected, map.at(8, 8))
        assertEquals(expected, map.at(107, 8))
    }

    @Test
    fun aThickColoredHorizontalDividerPaintsThatBand() = tileTest(anyTileRenderer, childRenderers = dividers, density = 1f) {
        val map = pixels(horizontal(thickness = 4, color = ColorSchema.Hex("#FF0000")))

        assertEquals(listOf(8, 8, 107, 11), map.bounds(red)?.toList())
    }

    @Test
    fun aHorizontalDividerHonorsAMarginFromTheStyle() = tileTest(anyTileRenderer, childRenderers = dividers, density = 1f) {
        val style = wide(100).copy(margin = MarginSchema(top = 0, end = 10, bottom = 0, start = 10))
        val map = pixels(horizontal(thickness = 2, color = ColorSchema.Hex("#FF0000"), style = style))

        assertEquals(8 + 10, map.bounds(red)?.get(0))
        assertEquals(8 + 10 + 99, map.bounds(red)?.get(2))
    }

    @Test
    fun aVerticalDividerFillsItsHeightInRowOfFixedHeight() = tileTest(anyTileRenderer, childRenderers = dividers, density = 1f) {
        val map = pixels(vertical(thickness = 3, color = ColorSchema.Hex("#FF0000")))

        assertEquals(listOf(8, 8, 10, 67), map.bounds(red)?.toList())
    }

    @Test
    fun aDefaultVerticalDividerIsOneDpWideInTheDividerColor() = tileTest(anyTileRenderer, childRenderers = dividers, density = 1f) {
        val map = pixels(vertical())

        assertEquals(1 + 16, map.width)
        assertEquals(themeColor { outlineVariant }, map.at(8, 30))
    }
}
