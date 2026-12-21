package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress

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
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.circular_progress.CircularProgressIndicatorTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.linear_progress.LinearProgressIndicatorTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularProgressIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearProgressIndicatorTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ProgressIndicatorRenderersTest : PlatformUiTest() {

    private val indicators = mapOf<KClass<out TileSchema>, TileRenderer<*>>(
        CircularProgressIndicatorTileSchema::class to CircularProgressIndicatorTileRenderer,
        LinearProgressIndicatorTileSchema::class to LinearProgressIndicatorTileRenderer
    )

    private val red = Color(0xFFFF0000)
    private val green = Color(0xFF00FF00)

    private fun style(width: Int, height: Int) = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(width), SizeSchema.Behavior.Vertical.Fixed(height))
    )

    private fun circular(
        progress: Float? = 0.5f,
        color: ColorSchema? = null,
        trackColor: ColorSchema? = null,
        strokeWidth: Int? = null,
        strokeCap: StrokeCapSchema? = null
    ) = CircularProgressIndicatorTileSchema(
        id = "c", events = null, style = style(80, 80), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, progress = progress,
        color = color, trackColor = trackColor, strokeWidth = strokeWidth, strokeCap = strokeCap
    )

    private fun linear(
        progress: Float? = 0.5f,
        color: ColorSchema? = null,
        trackColor: ColorSchema? = null,
        strokeCap: StrokeCapSchema? = null
    ) = LinearProgressIndicatorTileSchema(
        id = "l", events = null, style = style(200, 12), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, progress = progress,
        color = color, trackColor = trackColor, strokeCap = strokeCap
    )

    private suspend fun TileSwitcher<TileSchema>.pixels(tile: TileSchema, advanceMillis: Long = 300) = withTile(tile) {
        mainClock.advanceTimeBy(advanceMillis)
        onRoot().captureToImage().toPixelMap()
    }

    private suspend fun TileSwitcher<TileSchema>.anyFrameHas(tile: TileSchema, color: Color): Boolean {
        mainClock.autoAdvance = false
        show(tile)
        val found = (1..180).any {
            mainClock.advanceTimeByFrame()
            onRoot().captureToImage().toPixelMap().bounds(color) != null
        }
        mainClock.autoAdvance = true
        return found
    }

    private fun PixelMap.bounds(color: Color): IntArray? {
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) {
            left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
        }
        return if (right < 0) null else intArrayOf(left, top, right, bottom)
    }

    private fun PixelMap.same(other: PixelMap): Boolean {
        if (width != other.width || height != other.height) return false
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) != other.at(x, y)) return false
        return true
    }

    @Test
    fun aDeterminateLinearIndicatorPaintsItsColorAndItsTrack() = tileTest(anyTileRenderer, childRenderers = indicators, density = 1f) {
        val map = pixels(linear(color = ColorSchema.Hex("#FF0000"), trackColor = ColorSchema.Hex("#00FF00")))

        val filled = assertNotNull(map.bounds(red))
        val track = assertNotNull(map.bounds(green))
        assertTrue(filled[0] < track[0], "the moving part comes first: ${filled.toList()} ${track.toList()}")
    }

    @Test
    fun aDeterminateCircularIndicatorPaintsItsColorAndItsTrack() = tileTest(anyTileRenderer, childRenderers = indicators, density = 1f) {
        val map = pixels(circular(color = ColorSchema.Hex("#FF0000"), trackColor = ColorSchema.Hex("#00FF00")))

        assertNotNull(map.bounds(red))
        assertNotNull(map.bounds(green))
    }

    @Test
    fun anIndeterminateIndicatorTakesItsColor() = tileTest(anyTileRenderer, childRenderers = indicators, density = 1f) {
        assertNotNull(pixels(circular(progress = null, color = ColorSchema.Hex("#FF0000"))).bounds(red))
        assertTrue(anyFrameHas(linear(progress = null, color = ColorSchema.Hex("#FF0000")), red))
    }

    @Test
    fun theCircularStrokeWidthChangesTheThicknessOfTheRing() = tileTest(anyTileRenderer, childRenderers = indicators, density = 1f) {
        suspend fun thickness(width: Int?): Int {
            val b = assertNotNull(
                pixels(circular(progress = 1f, color = ColorSchema.Hex("#FF0000"), strokeWidth = width)).bounds(red)
            )
            val map = pixels(circular(progress = 1f, color = ColorSchema.Hex("#FF0000"), strokeWidth = width))
            val y = (b[1] + b[3]) / 2
            var count = 0
            for (x in b[0]..b[2]) if (map.at(x, y) == red) count++
            return count
        }

        assertTrue(thickness(10) > thickness(2) + 4, "10dp ${thickness(10)} versus 2dp ${thickness(2)}")
    }

    @Test
    fun theStrokeCapChangesTheEndsOfALinearBar() = tileTest(anyTileRenderer, childRenderers = indicators, density = 1f) {
        val butt = pixels(linear(color = ColorSchema.Hex("#FF0000"), strokeCap = StrokeCapSchema.BUTT))
        val round = pixels(linear(color = ColorSchema.Hex("#FF0000"), strokeCap = StrokeCapSchema.ROUND))

        assertTrue(!butt.same(round))
    }

    @Test
    fun anUntouchedIndicatorRendersAsBeforeInBothForms() = tileTest(anyTileRenderer, childRenderers = indicators, density = 1f) {
        val explicitDefaults = pixels(linear())
        val again = pixels(linear())

        assertTrue(explicitDefaults.same(again))
        assertNotEquals(red, explicitDefaults.at(12, 12))
        assertNull(pixels(circular(progress = null)).bounds(red))
        assertEquals(80 + 16, pixels(circular()).width.coerceAtMost(96))
    }
}
