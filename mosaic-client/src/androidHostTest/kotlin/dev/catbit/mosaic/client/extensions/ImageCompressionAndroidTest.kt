package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.colorPng
import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme.ByQuality
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions
import dev.catbit.mosaic.test.coroutineTestCase
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

class ImageCompressionAndroidTest : PlatformUiTest() {

    // Small enough to be decoded at a fraction of its size, which must not move or crop what it shows.
    @Test
    fun anImageMadeMuchSmallerKeepsItsPicture() = coroutineTestCase {
        val image = given { colorPng(640, 320) { x, _ -> if (x < 320) Color.Red else Color.Blue } }

        val small = whenever { compressImage(image, ByQuality(100f), ImageResizeOptions(maxLongEdgePx = 40)).decodeToImageBitmap().toPixelMap() }

        then {
            assertEquals(40 to 20, small.width to small.height)
            assertTrue(small[10, 10].let { it.red > 0.9f && it.blue < 0.1f }, "${small[10, 10]}")
            assertTrue(small[30, 10].let { it.blue > 0.9f && it.red < 0.1f }, "${small[30, 10]}")
        }
    }

    @Test
    @Config(sdk = [28])
    fun aSystemFromBeforeTheLossyFormatAlsoWritesWebP() = coroutineTestCase {
        val image = given { colorPng(20, 10) { _, _ -> Color.Red } }

        val compressed = whenever { compressImage(image, ByQuality(80f), ImageResizeOptions()) }

        then { assertEquals("RIFF" to "WEBP", compressed.decodeToString(0, 4) to compressed.decodeToString(8, 12)) }
    }
}
