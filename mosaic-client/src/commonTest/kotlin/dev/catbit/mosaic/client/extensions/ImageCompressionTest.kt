package dev.catbit.mosaic.client.extensions

import androidx.compose.ui.graphics.toPixelMap
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.testJpeg
import dev.catbit.mosaic.client.test.support.testPng
import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme.ByQuality
import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme.ByTargetSize
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class ImageCompressionTest : PlatformUiTest() {

    private val noise = testPng(120, 60)

    private fun sizeOf(image: ByteArray) = image.decodeToImageBitmap().let { it.width to it.height }

    private suspend fun resized(image: ByteArray, resize: ImageResizeOptions) = sizeOf(compressImage(image, ByQuality(80f), resize))

    @Test
    fun theResultIsWebP() = coroutineTestCase {
        val image = whenever { compressImage(noise, ByQuality(80f), ImageResizeOptions()) }

        then { assertEquals("RIFF" to "WEBP", image.decodeToString(0, 4) to image.decodeToString(8, 12)) }
    }

    @Test
    fun theLongEdgeIsCappedAndTheOtherFollowsWhicheverItIs() = coroutineTestCase {
        val results = whenever {
            listOf(
                resized(noise, ImageResizeOptions(maxLongEdgePx = 60)),
                resized(testPng(60, 120), ImageResizeOptions(maxLongEdgePx = 60)),
                resized(noise, ImageResizeOptions(maxLongEdgePx = 0))
            )
        }

        then { assertEquals(listOf(60 to 30, 30 to 60, 1 to 1), results) }
    }

    @Test
    fun withoutACapEvenALargeImageKeepsItsSizeWhileTheDefaultCapsItAt2560() = coroutineTestCase {
        val large = given { testPng(2_600, 26) }

        val (uncapped, default) = whenever { listOf(ImageResizeOptions(maxLongEdgePx = null), ImageResizeOptions()).map { resized(large, it) } }

        then {
            assertEquals(2_600 to 26, uncapped)
            assertEquals(2_560 to 26, default)
        }
    }

    @Test
    fun aSmallerImageIsOnlyEnlargedWhenDownscaleOnlyIsOff() = coroutineTestCase {
        val results = whenever {
            listOf(
                resized(noise, ImageResizeOptions(maxLongEdgePx = 240)),
                resized(noise, ImageResizeOptions(maxLongEdgePx = 240, downscaleOnly = false))
            )
        }

        then { assertEquals(listOf(120 to 60, 240 to 120), results) }
    }

    @Test
    fun withoutTheAspectRatioEachSideIsCappedOnItsOwn() = coroutineTestCase {
        val results = whenever {
            listOf(
                resized(noise, ImageResizeOptions(maxLongEdgePx = 80, maintainAspectRatio = false)),
                resized(noise, ImageResizeOptions(maxLongEdgePx = 40, maintainAspectRatio = false)),
                resized(noise, ImageResizeOptions(maxLongEdgePx = 80, downscaleOnly = false, maintainAspectRatio = false))
            )
        }

        then { assertEquals(listOf(80 to 60, 40 to 40, 80 to 80), results) }
    }

    @Test
    fun aHigherQualityGivesALargerFileAndOutOfRangeValuesAreClamped() = coroutineTestCase {
        val files = whenever { listOf(-5f, 0f, 10f, 90f, 100f, 500f).associateWith { compressImage(noise, ByQuality(it), ImageResizeOptions()) } }

        then {
            val sizes = listOf(0f, 10f, 90f, 100f).map { files.getValue(it).size }
            assertEquals(sizes.sorted(), sizes)
            assertEquals(4, sizes.toSet().size, "$sizes")
            assertContentEquals(files.getValue(0f), files.getValue(-5f))
            assertContentEquals(files.getValue(100f), files.getValue(500f))
        }
    }

    @Test
    fun aTargetSizeGivesTheBestQualityThatFits() = coroutineTestCase {
        val images = given { (0..100).map { compressImage(noise, ByQuality(it.toFloat()), ImageResizeOptions()).size } }

        val fitted = whenever { compressImage(noise, ByTargetSize(5), ImageResizeOptions()).size }

        then {
            assertTrue(fitted <= 5 * 1024, "$fitted")
            assertTrue(fitted >= images.filter { it <= 5 * 1024 }.max() * 0.95, "$fitted of ${images.filter { it <= 5 * 1024 }.max()}")
            assertEquals(images.last(), compressImage(noise, ByTargetSize(1_000), ImageResizeOptions()).size)
        }
    }

    @Test
    fun aTargetSizeNoQualityReachesGivesTheLowestQuality() = coroutineTestCase {
        val lowest = given { compressImage(noise, ByQuality(0f), ImageResizeOptions()) }

        val compressed = whenever { compressImage(noise, ByTargetSize(0), ImageResizeOptions()) }

        then { assertContentEquals(lowest, compressed) }
    }

    @Test
    fun theImageComesUprightInEveryExifOrientation() = coroutineTestCase {
        val shown = whenever {
            (1..8).map { orientation ->
                val pixels = compressImage(testJpeg(orientation), ByQuality(90f), ImageResizeOptions()).decodeToImageBitmap().toPixelMap()
                val corners = mapOf(
                    "top left" to pixels[2, 2],
                    "top right" to pixels[pixels.width - 3, 2],
                    "bottom right" to pixels[pixels.width - 3, pixels.height - 3],
                    "bottom left" to pixels[2, pixels.height - 3]
                )
                Triple(pixels.width, pixels.height, corners.filterValues { it.red > 0.7f && it.blue < 0.3f }.keys.joinToString())
            }
        }

        then {
            assertEquals(
                listOf("top left", "top right", "bottom right", "bottom left").map { Triple(32, 16, it) } +
                    listOf("top left", "top right", "bottom right", "bottom left").map { Triple(16, 32, it) },
                shown
            )
        }
    }

    @Test
    fun theCapAppliesToTheUprightImage() = coroutineTestCase {
        val result = whenever { resized(testJpeg(6), ImageResizeOptions(maxLongEdgePx = 8)) }

        then { assertEquals(4 to 8, result) }
    }

    @Test
    fun somethingThatIsNotAnImageThrows() = coroutineTestCase {
        forEachCase(listOf("not an image", "")) { content ->
            val failure = whenever { failureOf { compressImage(content.encodeToByteArray(), ByQuality(80f), ImageResizeOptions()) } }

            then { assertIs<Throwable>(failure) }
        }
    }
}
