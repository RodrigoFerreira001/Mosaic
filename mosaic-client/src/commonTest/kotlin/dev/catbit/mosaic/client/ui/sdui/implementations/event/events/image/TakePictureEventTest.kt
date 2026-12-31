package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.image

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.test.support.testPng
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions
import dev.catbit.mosaic.core.data.schemas.event.events.image.TakePictureEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.image.TakePictureEventSchema.OutputType
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.CompletableDeferred
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.koin.dsl.module
import kotlin.io.encoding.Base64
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test
import kotlinx.coroutines.test.TestScope

class TakePictureEventTest : PlatformUiTest() {

    private val photo = testPng(120, 60)
    private val cameraOpened = CompletableDeferred<Unit>()

    private fun take(
        outputType: OutputType = OutputType.ArrayOfBytes,
        compression: CompressionScheme? = null,
        resize: ImageResizeOptions? = null
    ) = TakePictureEventSchema(
        "take", EventTriggers.onClick(), (outcomes() + listener("onCancelled", EventTriggers.onCancelled())).toPersistentList(),
        compression, resize, outputType
    )

    private fun withCamera(shoot: suspend () -> ByteArray?, block: suspend TestCase<TestScope>.(EventHarness) -> Unit) = eventTest(
        additionalModule = module {
            single<CameraManager> {
                object : CameraManager {
                    override suspend fun takePicture() = shoot()
                }
            }
        }
    ) { block(it) }

    private suspend fun EventHarness.pictureOf(event: TakePictureEventSchema): ByteArray {
        received.clear()
        runToEnd(event, data = "ignored")
        assertEquals(listOf("onSuccess"), ran, "${received.map { it.second }}")
        return assertIs<ByteArray>(dataOf("onSuccess"))
    }

    private fun sizeOf(picture: ByteArray) = picture.decodeToImageBitmap().let { it.width to it.height }

    @Test
    fun withoutCompressionTheOriginalBytesComeUntouchedAndResizeHasNoEffect() = withCamera({ photo }) { harness ->
        forEachCase(listOf(take(), take(resize = ImageResizeOptions(maxLongEdgePx = 30)))) { event ->
            val picture = whenever { harness.pictureOf(event) }

            then {
                assertContentEquals(photo, picture)
                assertEquals(listOf("onSuccess"), harness.ran)
            }
        }
    }

    @Test
    fun base64EncodesThePicture() = withCamera({ photo }) { harness ->
        whenever { harness.runToEnd(take(OutputType.Base64)) }

        then { assertContentEquals(photo, Base64.decode(assertIs<String>(harness.dataOf("onSuccess")))) }
    }

    @Test
    fun aLowerQualityGivesASmallerPictureOfTheSameSize() = withCamera({ photo }) { harness ->
        val high = given { harness.pictureOf(take(compression = CompressionScheme.ByQuality(90f))) }

        val low = whenever { harness.pictureOf(take(compression = CompressionScheme.ByQuality(10f))) }

        then {
            assertTrue(low.size < high.size && high.size < photo.size, "${low.size} < ${high.size} < ${photo.size}")
            assertEquals(listOf(120 to 60, 120 to 60), listOf(sizeOf(high), sizeOf(low)))
        }
    }

    @Test
    fun aTargetSizeGivesAPictureThatFitsInIt() = withCamera({ photo }) { harness ->
        val picture = whenever { harness.pictureOf(take(compression = CompressionScheme.ByTargetSize(5))) }

        then { assertTrue(picture.size in 1..5 * 1024, "${picture.size}") }
    }

    @Test
    fun resizeIsAppliedWithTheCompression() = withCamera({ photo }) { harness ->
        val capped = given { harness.pictureOf(take(compression = CompressionScheme.ByQuality(80f), resize = ImageResizeOptions(maxLongEdgePx = 60))) }

        val enlarged = whenever {
            harness.pictureOf(
                take(compression = CompressionScheme.ByQuality(80f), resize = ImageResizeOptions(maxLongEdgePx = 240, downscaleOnly = false))
            )
        }

        then { assertEquals(listOf(60 to 30, 240 to 120), listOf(sizeOf(capped), sizeOf(enlarged))) }
    }

    @Test
    fun noPictureFiresOnlyOnCancelledWithoutData() = withCamera({ null }) { harness ->
        whenever { harness.runToEnd(take(compression = CompressionScheme.ByQuality(80f))) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onCancelled" to null), harness.received) }
    }

    @Test
    fun aCameraThatThrowsFiresOnlyOnFailureWithTheError() = withCamera({ error("no camera") }) { harness ->
        whenever { harness.runToEnd(take()) }

        then {
            assertEquals("no camera", assertIs<IllegalStateException>(harness.dataOf("onFailure")).message)
            assertEquals(listOf("onFailure"), harness.ran)
        }
    }

    @Test
    fun compressingSomethingThatIsNotAnImageFails() = withCamera({ "not an image".encodeToByteArray() }) { harness ->
        whenever { harness.runToEnd(take(compression = CompressionScheme.ByQuality(80f))) }

        then {
            assertIs<Throwable>(harness.dataOf("onFailure"))
            assertEquals(listOf("onFailure"), harness.ran)
        }
    }

    @Test
    fun cancellingTheEventWhileTheCameraIsOpenFiresNothing() = withCamera({ cameraOpened.complete(Unit); awaitCancellation() }) { harness ->
        whenever { harness.cancelDuring(take()) { cameraOpened.await() } }

        then { assertEquals(emptyList(), harness.ran) }
    }
}
