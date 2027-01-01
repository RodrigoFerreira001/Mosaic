package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.style

import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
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

    private fun blurTest(block: suspend TestCase<TileSwitcher<BoxTileSchema>>.() -> Unit) =
        tileTest(BoxTileRenderer, childRenderers = children, density = 1f, block = block)

    private fun PixelMap.countOf(color: Color): Int {
        var n = 0
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) n++
        return n
    }

    private fun stops(start: Int, end: Int) = listOf(BlurStopSchema(0f, start), BlurStopSchema(1f, end))

    @Test
    fun withoutBlurTheChildKeepsItsPureColor() = blurTest {
        val result = whenever { shot(null).countOf(blue) }

        then { assertEquals(50 * 50, result) }
    }

    @Test
    fun aUniformBlurSoftensTheEdgesOfTheChild() = blurTest {
        val result = whenever { shot(BlurSchema(BlurRadiusSchema.Uniform(12))).countOf(blue) < 50 * 50 / 2 }

        then { assertTrue(result) }
    }

    @Test
    fun aDirectionalBlurSoftensTheEdgesOfTheChild() = blurTest {
        val result = whenever { shot(BlurSchema(BlurRadiusSchema.Uniform(12, 2))).countOf(blue) < 50 * 50 }

        then { assertTrue(result) }
    }

    @Test
    fun aZeroRadiusLeavesTheTileSharp() = blurTest {
        val result = whenever { shot(BlurSchema(BlurRadiusSchema.Uniform(0))).countOf(blue) }

        then { assertEquals(50 * 50, result) }
    }

    @Test
    fun everyGradientDrawsTheTileWithoutFailing() = blurTest {
        forEachCase(listOf(
            BlurRadiusSchema.VerticalGradient(stops(16, 16)),
            BlurRadiusSchema.HorizontalGradient(stops(16, 16)),
            BlurRadiusSchema.LinearGradient(stops(16, 16)),
            BlurRadiusSchema.RadialGradient(stops(16, 16))
        )) { radius ->
            val blue = whenever { shot(BlurSchema(radius)).countOf(blue) }

            then { assertTrue(blue in 1..50 * 50, radius.toString()) }
        }
    }

    @Test
    fun theEdgeTreatmentDecidesHowTheBlurMeetsTheEdgeOfTheTile() = blurTest {
        fun blur(edge: BlurEdgeTreatmentSchema?) = BlurSchema(BlurRadiusSchema.Uniform(8), edge)

        val (none, rectangle, unbounded, circle) = whenever {
            listOf(null, BlurEdgeTreatmentSchema.Rectangle, BlurEdgeTreatmentSchema.Unbounded, BlurEdgeTreatmentSchema.Shape(ShapeSchema.Circle))
                .map { edge -> shot(blur(edge)).let { it.at(99, 99) to it.at(99, 50) } }
        }

        then {
            val red = Color(0xFFFF0000)
            assertEquals(red to red, rectangle)
            assertEquals(rectangle, none)
            assertNotEquals(red, unbounded.second, "the edge fades out")
            assertNotEquals(red, circle.first, "the corner is out of the circle")
        }
    }

    @Test
    fun aGradientWithTooFewOrTooManyStopsLeavesTheTileSharp() = blurTest {
        forEachCase(listOf(listOf(BlurStopSchema(0f, 16)), List(17) { BlurStopSchema(it / 16f, 16) })) { stops ->
            val shot = whenever { shot(BlurSchema(BlurRadiusSchema.VerticalGradient(stops))) }

            then { assertEquals(50 * 50, shot.countOf(blue)) }
        }
    }

    @Test
    fun aNegativeStopRadiusIsReadAsZero() = blurTest {
        val result = whenever { shot(BlurSchema(BlurRadiusSchema.VerticalGradient(stops(-5, -5)))).countOf(blue) }

        then { assertEquals(50 * 50, result) }
    }
}
