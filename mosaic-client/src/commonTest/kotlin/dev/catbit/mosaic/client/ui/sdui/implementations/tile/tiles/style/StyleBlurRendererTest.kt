package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.style

import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class StyleBlurRendererTest : PlatformUiTest() {

    private val blue = Color(0xFF0000FF)
    private val children: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private fun fixed(w: Int, h: Int, color: String, blur: BlurSchema? = null) = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(w), SizeSchema.Behavior.Vertical.Fixed(h)),
        background = BackgroundSchema.SolidColor(ColorSchema.Hex(color)),
        blur = blur
    )

    private fun box(id: String, style: StyleSchema, kids: List<TileSchema> = emptyList()) = BoxTileSchema(
        id = id, tiles = persistentListOf(*kids.toTypedArray()), events = null, style = style,
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.TopStart
    )

    private fun tile(blur: BlurSchema?) = box(
        "p", fixed(100, 100, "#FF0000", blur), listOf(box("c", fixed(50, 50, "#0000FF")))
    )

    private suspend fun TileSwitcher<BoxTileSchema>.shot(blur: BlurSchema?) =
        withTile(tile(blur)) { onRoot().captureToImage().toPixelMap() }

    private fun blurTest(block: suspend TileSwitcher<BoxTileSchema>.() -> Unit) =
        tileTest(BoxTileRenderer, childRenderers = children, density = 1f, block = block)

    private fun PixelMap.countOf(color: Color): Int {
        var n = 0
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) n++
        return n
    }

    private fun stops(start: Int, end: Int) = listOf(BlurStopSchema(0f, start), BlurStopSchema(1f, end))

    @Test
    fun withoutBlurTheChildKeepsItsPureColor() = blurTest {
        assertEquals(50 * 50, shot(null).countOf(blue))
    }

    @Test
    fun aUniformBlurSoftensTheEdgesOfTheChild() = blurTest {
        assertTrue(shot(BlurSchema(BlurRadiusSchema.Uniform(12))).countOf(blue) < 50 * 50 / 2)
    }

    @Test
    fun aDirectionalBlurSoftensTheEdgesOfTheChild() = blurTest {
        assertTrue(shot(BlurSchema(BlurRadiusSchema.Uniform(12, 2))).countOf(blue) < 50 * 50)
    }

    @Test
    fun aZeroRadiusLeavesTheTileSharp() = blurTest {
        assertEquals(50 * 50, shot(BlurSchema(BlurRadiusSchema.Uniform(0))).countOf(blue))
    }

    @Test
    fun everyGradientDrawsTheTileWithoutFailing() = blurTest {
        listOf(
            BlurRadiusSchema.VerticalGradient(stops(16, 16)),
            BlurRadiusSchema.HorizontalGradient(stops(16, 16)),
            BlurRadiusSchema.LinearGradient(stops(16, 16)),
            BlurRadiusSchema.RadialGradient(stops(16, 16))
        ).forEach { radius ->
            val blue = shot(BlurSchema(radius)).countOf(blue)

            assertTrue(blue in 1..50 * 50, radius.toString())
        }
    }

    @Test
    fun aGradientWithTooFewOrTooManyStopsLeavesTheTileSharp() = blurTest {
        val one = BlurSchema(BlurRadiusSchema.VerticalGradient(listOf(BlurStopSchema(0f, 16))))
        val many = BlurSchema(BlurRadiusSchema.VerticalGradient(List(17) { BlurStopSchema(it / 16f, 16) }))

        assertEquals(50 * 50, shot(one).countOf(blue))
        assertEquals(50 * 50, shot(many).countOf(blue))
    }

    @Test
    fun aNegativeStopRadiusIsReadAsZero() = blurTest {
        assertEquals(50 * 50, shot(BlurSchema(BlurRadiusSchema.VerticalGradient(stops(-5, -5)))).countOf(blue))
    }
}
