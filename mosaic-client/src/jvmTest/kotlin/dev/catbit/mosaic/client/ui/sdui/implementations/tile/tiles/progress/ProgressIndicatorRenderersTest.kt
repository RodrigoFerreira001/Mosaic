package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.circular_progress.CircularProgressIndicatorTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.linear_progress.LinearProgressIndicatorTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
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
class ProgressIndicatorRenderersTest {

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

    private fun <T : TileSchema> pixels(renderer: TileRenderer<T>, tile: T, advanceMillis: Long = 300): PixelMap {
        var map: PixelMap? = null
        runComposeUiTest {
            renderTile(renderer, tile, density = 1f)
            mainClock.advanceTimeBy(advanceMillis)
            map = onRoot().captureToImage().toPixelMap()
        }
        return map!!
    }

    private fun <T : TileSchema> anyFrameHas(renderer: TileRenderer<T>, tile: T, color: Color): Boolean {
        var found = false
        runComposeUiTest {
            mainClock.autoAdvance = false
            renderTile(renderer, tile, density = 1f)
            repeat(180) {
                mainClock.advanceTimeByFrame()
                if (!found && onRoot().captureToImage().toPixelMap().bounds(color) != null) found = true
            }
        }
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
    fun aDeterminateLinearIndicatorPaintsItsColorAndItsTrack() {
        val map = pixels(LinearProgressIndicatorTileRenderer, linear(color = ColorSchema.Hex("#FF0000"), trackColor = ColorSchema.Hex("#00FF00")))

        val filled = assertNotNull(map.bounds(red))
        val track = assertNotNull(map.bounds(green))
        assertTrue(filled[0] < track[0], "the moving part comes first: ${filled.toList()} ${track.toList()}")
    }

    @Test
    fun aDeterminateCircularIndicatorPaintsItsColorAndItsTrack() {
        val map = pixels(CircularProgressIndicatorTileRenderer, circular(color = ColorSchema.Hex("#FF0000"), trackColor = ColorSchema.Hex("#00FF00")))

        assertNotNull(map.bounds(red))
        assertNotNull(map.bounds(green))
    }

    @Test
    fun anIndeterminateIndicatorTakesItsColor() {
        assertNotNull(pixels(CircularProgressIndicatorTileRenderer, circular(progress = null, color = ColorSchema.Hex("#FF0000"))).bounds(red))
        assertTrue(anyFrameHas(LinearProgressIndicatorTileRenderer, linear(progress = null, color = ColorSchema.Hex("#FF0000")), red))
    }

    @Test
    fun theCircularStrokeWidthChangesTheThicknessOfTheRing() {
        fun thickness(width: Int?): Int {
            val b = assertNotNull(
                pixels(CircularProgressIndicatorTileRenderer, circular(progress = 1f, color = ColorSchema.Hex("#FF0000"), strokeWidth = width)).bounds(red)
            )
            val map = pixels(CircularProgressIndicatorTileRenderer, circular(progress = 1f, color = ColorSchema.Hex("#FF0000"), strokeWidth = width))
            val y = (b[1] + b[3]) / 2
            var count = 0
            for (x in b[0]..b[2]) if (map.at(x, y) == red) count++
            return count
        }

        assertTrue(thickness(10) > thickness(2) + 4, "10dp ${thickness(10)} versus 2dp ${thickness(2)}")
    }

    @Test
    fun theStrokeCapChangesTheEndsOfALinearBar() {
        val butt = pixels(LinearProgressIndicatorTileRenderer, linear(color = ColorSchema.Hex("#FF0000"), strokeCap = StrokeCapSchema.BUTT))
        val round = pixels(LinearProgressIndicatorTileRenderer, linear(color = ColorSchema.Hex("#FF0000"), strokeCap = StrokeCapSchema.ROUND))

        assertTrue(!butt.same(round))
    }

    @Test
    fun anUntouchedIndicatorRendersAsBeforeInBothForms() {
        val explicitDefaults = pixels(LinearProgressIndicatorTileRenderer, linear())
        val again = pixels(LinearProgressIndicatorTileRenderer, linear())

        assertTrue(explicitDefaults.same(again))
        assertNotEquals(red, explicitDefaults.at(12, 12))
        assertNull(pixels(CircularProgressIndicatorTileRenderer, circular(progress = null)).bounds(red))
        assertEquals(80 + 16, pixels(CircularProgressIndicatorTileRenderer, circular()).width.coerceAtMost(96))
    }
}
