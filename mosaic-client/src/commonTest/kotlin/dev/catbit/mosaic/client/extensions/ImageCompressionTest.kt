package dev.catbit.mosaic.client.extensions

import androidx.compose.ui.graphics.toPixelMap
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.testJpeg
import dev.catbit.mosaic.client.test.support.testPng
import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme.ByQuality
import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme.ByTargetSize
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue
import kotlin.test.Test

class ImageCompressionTest : PlatformUiTest() {

    private val noise = testPng(120, 60)

    private fun sizeOf(image: ByteArray) = image.decodeToImageBitmap().let { it.width to it.height }

    private suspend fun resized(image: ByteArray, resize: ImageResizeOptions) = sizeOf(compressImage(image, ByQuality(80f), resize))

    @Test
    fun theResultIsWebP() = runTest {
        val image = compressImage(noise, ByQuality(80f), ImageResizeOptions())

        assertEquals("RIFF" to "WEBP", image.decodeToString(0, 4) to image.decodeToString(8, 12))
    }

    @Test
    fun theLongEdgeIsCappedAndTheOtherFollowsWhicheverItIs() = runTest {
        assertEquals(60 to 30, resized(noise, ImageResizeOptions(maxLongEdgePx = 60)))
        assertEquals(30 to 60, resized(testPng(60, 120), ImageResizeOptions(maxLongEdgePx = 60)))
        assertEquals(1 to 1, resized(noise, ImageResizeOptions(maxLongEdgePx = 0)))
    }

    @Test
    fun withoutACapEvenALargeImageKeepsItsSizeWhileTheDefaultCapsItAt2560() = runTest {
        val large = testPng(2_600, 26)

        assertEquals(2_600 to 26, resized(large, ImageResizeOptions(maxLongEdgePx = null)))
        assertEquals(2_560 to 26, resized(large, ImageResizeOptions()))
    }

    @Test
    fun aSmallerImageIsOnlyEnlargedWhenDownscaleOnlyIsOff() = runTest {
        assertEquals(120 to 60, resized(noise, ImageResizeOptions(maxLongEdgePx = 240)))
        assertEquals(240 to 120, resized(noise, ImageResizeOptions(maxLongEdgePx = 240, downscaleOnly = false)))
    }

    @Test
    fun withoutTheAspectRatioEachSideIsCappedOnItsOwn() = runTest {
        assertEquals(80 to 60, resized(noise, ImageResizeOptions(maxLongEdgePx = 80, maintainAspectRatio = false)))
        assertEquals(40 to 40, resized(noise, ImageResizeOptions(maxLongEdgePx = 40, maintainAspectRatio = false)))
        assertEquals(80 to 80, resized(noise, ImageResizeOptions(maxLongEdgePx = 80, downscaleOnly = false, maintainAspectRatio = false)))
    }

    @Test
    fun aHigherQualityGivesALargerFileAndOutOfRangeValuesAreClamped() = runTest {
        val (none, low, high, full) = listOf(0f, 10f, 90f, 100f).map { compressImage(noise, ByQuality(it), ImageResizeOptions()) }

        assertTrue(none.size < low.size && low.size < high.size && high.size < full.size, "${listOf(none, low, high, full).map { it.size }}")
        assertContentEquals(none, compressImage(noise, ByQuality(-5f), ImageResizeOptions()))
        assertContentEquals(full, compressImage(noise, ByQuality(500f), ImageResizeOptions()))
    }

    @Test
    fun aTargetSizeGivesTheBestQualityThatFits() = runTest {
        val images = (0..100).map { compressImage(noise, ByQuality(it.toFloat()), ImageResizeOptions()).size }

        val fitted = compressImage(noise, ByTargetSize(5), ImageResizeOptions()).size

        assertTrue(fitted <= 5 * 1024, "$fitted")
        assertTrue(fitted >= images.filter { it <= 5 * 1024 }.max() * 0.95, "$fitted of ${images.filter { it <= 5 * 1024 }.max()}")
        assertEquals(images.last(), compressImage(noise, ByTargetSize(1_000), ImageResizeOptions()).size)
    }

    @Test
    fun aTargetSizeNoQualityReachesGivesTheLowestQuality() = runTest {
        assertContentEquals(compressImage(noise, ByQuality(0f), ImageResizeOptions()), compressImage(noise, ByTargetSize(0), ImageResizeOptions()))
    }

    @Test
    fun theImageComesUprightInEveryExifOrientation() = runTest {
        val shown = (1..8).map { orientation ->
            val pixels = compressImage(testJpeg(orientation), ByQuality(90f), ImageResizeOptions()).decodeToImageBitmap().toPixelMap()
            val corners = mapOf(
                "top left" to pixels[2, 2],
                "top right" to pixels[pixels.width - 3, 2],
                "bottom right" to pixels[pixels.width - 3, pixels.height - 3],
                "bottom left" to pixels[2, pixels.height - 3]
            )
            Triple(pixels.width, pixels.height, corners.filterValues { it.red > 0.7f && it.blue < 0.3f }.keys.joinToString())
        }

        assertEquals(
            listOf("top left", "top right", "bottom right", "bottom left").map { Triple(32, 16, it) } +
                listOf("top left", "top right", "bottom right", "bottom left").map { Triple(16, 32, it) },
            shown
        )
    }

    @Test
    fun theCapAppliesToTheUprightImage() = runTest {
        assertEquals(4 to 8, resized(testJpeg(6), ImageResizeOptions(maxLongEdgePx = 8)))
    }

    @Test
    fun somethingThatIsNotAnImageThrows() = runTest {
        assertFails { compressImage("not an image".encodeToByteArray(), ByQuality(80f), ImageResizeOptions()) }
        assertFails { compressImage(ByteArray(0), ByQuality(80f), ImageResizeOptions()) }
    }
}
