package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.image

import android.content.Intent
import android.graphics.BitmapFactory
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.deviceFile
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.test.support.SystemPicker
import dev.catbit.mosaic.client.test.support.testPng
import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme
import dev.catbit.mosaic.core.data.schemas.event.events.image.GetImageFromGalleryEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.image.GetImageFromGalleryEventSchema.OutputType
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.io.encoding.Base64
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class GetImageFromGalleryEventTest : PlatformUiTest() {

    private val image = testPng(120, 60)

    private fun pick(
        outputType: OutputType = OutputType.ArrayOfBytes,
        compression: CompressionScheme? = null,
        resize: ImageResizeOptions? = null
    ) = GetImageFromGalleryEventSchema(
        "pick", EventTriggers.onClick(), (outcomes() + listener("onCancelled", EventTriggers.onCancelled())).toPersistentList(),
        compression, resize, outputType
    )

    private suspend fun EventHarness.imageOf(event: GetImageFromGalleryEventSchema): ByteArray {
        received.clear()
        runToEnd(event, data = "ignored")
        return assertIs<ByteArray>(dataOf("onSuccess"))
    }

    private fun sizeOf(image: ByteArray) = BitmapFactory.decodeByteArray(image, 0, image.size).let { it.width to it.height }

    @Test
    fun withoutCompressionThePickedBytesComeUntouchedWhateverTheyAre() = eventTest { harness ->
        var picked = image

        val picker = given { SystemPicker { deviceFile("picked", picked) } }

        val table = given { listOf(image to pick(resize = ImageResizeOptions(maxLongEdgePx = 30)), "not an image".encodeToByteArray() to pick()) }

        forEachCase(table) { (bytes, event) ->
            given { picked = bytes }

            val result = whenever { harness.imageOf(event) }

            then { assertContentEquals(bytes, result) }
        }

        then {
            assertEquals(List(2) { "image/*" }, picker.launches.map { it.type })
            assertTrue(picker.launches.none { it.getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE, false) })
        }
    }

    @Test
    fun base64EncodesTheImage() = eventTest { harness ->
        given { SystemPicker { deviceFile("a.png", image) } }

        whenever { harness.runToEnd(pick(OutputType.Base64)) }

        then { assertContentEquals(image, Base64.decode(assertIs<String>(harness.dataOf("onSuccess")))) }
    }

    @Test
    fun compressionReencodesTheImageAndResizeAppliesInTheSamePass() = eventTest { harness ->
        given { SystemPicker { deviceFile("a.png", image) } }

        val high = given { harness.imageOf(pick(compression = CompressionScheme.ByQuality(90f))) }
        val low = given { harness.imageOf(pick(compression = CompressionScheme.ByQuality(10f))) }

        val small = whenever { harness.imageOf(pick(compression = CompressionScheme.ByTargetSize(5), resize = ImageResizeOptions(maxLongEdgePx = 60))) }

        then {
            assertTrue(low.size < high.size && high.size < image.size, "${low.size} < ${high.size} < ${image.size}")
            assertEquals(listOf(120 to 60, 120 to 60, 60 to 30), listOf(high, low, small).map(::sizeOf))
        }
    }

    @Test
    fun compressingAFileThatIsNotAnImageFails() = eventTest { harness ->
        given { SystemPicker { deviceFile("a.txt", "not an image".encodeToByteArray()) } }

        whenever { harness.runToEnd(pick(compression = CompressionScheme.ByQuality(80f))) }

        then {
            assertIs<Throwable>(harness.dataOf("onFailure"))
            assertEquals(listOf("onFailure"), harness.ran)
        }
    }

    @Test
    fun backingOutFiresOnlyOnCancelledWithoutData() = eventTest { harness ->
        given { SystemPicker() }

        whenever { harness.runToEnd(pick()) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onCancelled" to null), harness.received) }
    }

    @Test
    fun cancellingTheEventWhileThePickerIsOpenFiresNothing() = eventTest { harness ->
        val picker = given { SystemPicker(answers = false) }

        whenever { harness.cancelDuring(pick()) { picker.awaitLaunch() } }

        then { assertEquals(emptyList(), harness.ran) }
    }
}
