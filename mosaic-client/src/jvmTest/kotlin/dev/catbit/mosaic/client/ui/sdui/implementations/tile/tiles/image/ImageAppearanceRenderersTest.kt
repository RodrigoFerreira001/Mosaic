package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.ic_mosaic_logo
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.blueColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.async_image.AsyncImageTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.image.ImageTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.redColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.ImageTileSchema
import kotlinx.collections.immutable.persistentListOf
import java.net.ServerSocket
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ImageAppearanceRenderersTest {

    private val logoBlue = Color(0xFF2B6CA4)
    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val white = ColorSchema.Hex("#FFFFFF")
    private val black = ColorSchema.Hex("#000000")
    private val drawables = mapOf("logo" to Res.drawable.ic_mosaic_logo)

    private val fixed = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Fixed(96),
            height = SizeSchema.Behavior.Vertical.Fixed(96)
        )
    )

    private fun image(colorFilter: ColorFilterSchema? = null) = ImageTileSchema(
        id = "image",
        events = null,
        style = fixed,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        resourceName = "logo",
        contentDescription = "logo",
        contentScale = ImageTileSchema.ContentScale.FIT,
        alpha = 1f,
        alignment = AlignmentSchema.TwoDimensional.Center,
        colorFilter = colorFilter
    )

    private fun asyncImage(
        url: String,
        events: List<EventSchema> = emptyList(),
        colorFilter: ColorFilterSchema? = null,
        filterQuality: FilterQualitySchema? = null,
        placeholder: PainterSchema? = null,
        error: PainterSchema? = null,
        fallback: PainterSchema? = null
    ) = AsyncImageTileSchema(
        id = "async_image",
        events = persistentListOf(*events.toTypedArray()),
        style = fixed,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        model = AsyncImageTileSchema.Model.Url(url),
        contentDescription = "remote",
        contentScale = AsyncImageTileSchema.ContentScale.FIT,
        alpha = 1f,
        clipToBounds = true,
        alignment = AlignmentSchema.TwoDimensional.Center,
        colorFilter = colorFilter,
        filterQuality = filterQuality,
        placeholder = placeholder,
        error = error,
        fallback = fallback
    )

    private fun imagePixels(tile: ImageTileSchema): PixelMap {
        lateinit var pixels: PixelMap
        runComposeUiTest {
            renderTile(ImageTileRenderer, tile, drawables = drawables)
            repeat(100) {
                waitForIdle()
                if (onAllNodes(hasContentDescription("logo")).fetchSemanticsNodes().isEmpty()) Thread.sleep(100)
            }
            pixels = onNode(hasContentDescription("logo")).captureToImage().toPixelMap()
        }
        return pixels
    }

    private fun PixelMap.count(predicate: (Color) -> Boolean): Int =
        (0 until height).sumOf { y -> (0 until width).count { x -> predicate(at(x, y)) } }

    private fun PixelMap.hasColor(color: Color) = count { it == color } > 0

    private fun Color.isGray() = abs(red - green) < 0.02f && abs(green - blue) < 0.02f

    @Test
    fun anImageWithoutAFilterIsDrawnInItsOwnColor() {
        val pixels = imagePixels(image())

        assertTrue(pixels.hasColor(logoBlue))
        assertTrue(!pixels.hasColor(redColor))
    }

    @Test
    fun aTintPaintsTheOpaquePixelsInTheTintColor() {
        val pixels = imagePixels(image(ColorFilterSchema.Tint(red)))

        assertTrue(pixels.hasColor(redColor))
        assertTrue(!pixels.hasColor(logoBlue))
        assertEquals(Color.White, pixels.at(0, 0))
    }

    @Test
    fun aMultiplyTintOverWhiteLeavesTheImageUnchanged() {
        val pixels = imagePixels(image(ColorFilterSchema.Tint(white, BlendModeSchema.MULTIPLY)))

        assertTrue(pixels.hasColor(logoBlue))
    }

    @Test
    fun aMultiplyTintOverBlueDarkensTheOpaquePixelsInsteadOfPaintingThemBlue() {
        val multiply = imagePixels(image(ColorFilterSchema.Tint(blue, BlendModeSchema.MULTIPLY)))
        val srcIn = imagePixels(image(ColorFilterSchema.Tint(blue)))
        val darkBlue = { c: Color -> c.red < 0.03f && c.green < 0.03f && c.blue in 0.6f..0.68f }

        assertTrue(multiply.count(darkBlue) > 0)
        assertEquals(0, srcIn.count(darkBlue))
        assertTrue(srcIn.hasColor(blueColor))
    }

    @Test
    fun aColorMatrixWithoutSaturationLeavesOnlyGrays() {
        val gray = listOf(
            0.33f, 0.33f, 0.33f, 0f, 0f,
            0.33f, 0.33f, 0.33f, 0f, 0f,
            0.33f, 0.33f, 0.33f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        val pixels = imagePixels(image(ColorFilterSchema.ColorMatrix(gray)))
        val plain = imagePixels(image())

        assertEquals(pixels.width * pixels.height, pixels.count { it.isGray() })
        assertTrue(plain.count { !it.isGray() } > 0)
    }

    @Test
    fun aLightingFilterMultipliedByBlackAndAddingRedPaintsRed() {
        val pixels = imagePixels(image(ColorFilterSchema.Lighting(multiply = black, add = red)))

        assertTrue(pixels.hasColor(redColor))
        assertTrue(!pixels.hasColor(logoBlue))
    }

    private fun refusedUrl(): String {
        val port = ServerSocket(0).use { it.localPort }
        return "http://localhost:$port/none.png"
    }

    private fun centerOf(tile: AsyncImageTileSchema, received: MutableList<UIEvent> = mutableListOf(), awaitFailure: Boolean = false): Color {
        var center = Color.Unspecified
        runComposeUiTest {
            renderTile(AsyncImageTileRenderer, tile, onEvent = { received += it }, drawables = emptyMap())
            if (awaitFailure) {
                waitUntil(timeoutMillis = 10_000) { received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().any { it.events.isNotEmpty() } }
            }
            waitForIdle()
            val pixels = onNode(hasContentDescription("remote")).captureToImage().toPixelMap()
            center = pixels.at(pixels.width / 2, pixels.height / 2)
        }
        return center
    }

    private fun onFailure() = listOf<EventSchema>(TriggerEventEventSchema("e", EventTriggers.onAsyncImageLoadFailure(), null, "target"))

    @Test
    fun aColorPlaceholderFillsTheTileWhileTheImageLoads() {
        ServerSocket(0).use { server ->
            val url = "http://localhost:${server.localPort}/slow.png"

            val center = centerOf(asyncImage(url, placeholder = PainterSchema.Color(red)))

            assertEquals(redColor, center)
        }
    }

    @Test
    fun anErrorPainterShowsWhenLoadingFailsAndTheFailureTriggerStillFires() {
        val received = mutableListOf<UIEvent>()

        val center = centerOf(
            asyncImage(refusedUrl(), events = onFailure(), placeholder = PainterSchema.Color(red), error = PainterSchema.Color(blue)),
            received,
            awaitFailure = true
        )

        assertEquals(blueColor, center)
        assertTrue(received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().any { it.events.isNotEmpty() })
    }

    @Test
    fun aFallbackShowsForAnEmptyModelAndInheritsTheErrorWhenAbsent() {
        val withFallback = centerOf(
            asyncImage("", events = onFailure(), error = PainterSchema.Color(blue), fallback = PainterSchema.Color(red)),
            awaitFailure = true
        )
        val inherited = centerOf(
            asyncImage("", events = onFailure(), error = PainterSchema.Color(blue)),
            awaitFailure = true
        )

        assertEquals(redColor, withFallback)
        assertEquals(blueColor, inherited)
    }

    @Test
    fun anUnknownResourcePainterDrawsNothingAndDoesNotFail() {
        val center = centerOf(
            asyncImage(refusedUrl(), events = onFailure(), error = PainterSchema.Resource("missing")),
            awaitFailure = true
        )

        assertEquals(Color.White, center)
    }

    @Test
    fun anAsyncImageWithoutPaintersDrawsNothingOnFailure() {
        val center = centerOf(asyncImage(refusedUrl(), events = onFailure()), awaitFailure = true)

        assertNotEquals(redColor, center)
        assertEquals(Color.White, center)
    }

    @Test
    fun aFilterQualityIsAcceptedByTheRenderer() {
        FilterQualitySchema.entries.forEach { quality ->
            val center = centerOf(
                asyncImage(refusedUrl(), events = onFailure(), error = PainterSchema.Color(blue), filterQuality = quality),
                awaitFailure = true
            )

            assertEquals(blueColor, center, quality.name)
        }
    }
}
