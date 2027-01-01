@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.camera

import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.jetbrains.skia.Image
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.Test

@JsFun("""(failure) => {
    const canvas = document.createElement('canvas');
    canvas.width = 64;
    canvas.height = 48;
    const context = canvas.getContext('2d');
    const draw = () => { context.fillStyle = '#ff0000'; context.fillRect(0, 0, 64, 48); };
    draw();
    const stream = canvas.captureStream(30);
    const camera = window.__mosaicCamera = { stream, timer: setInterval(draw, 16) };
    Object.defineProperty(navigator, 'mediaDevices', { configurable: true, value: failure === 'missing' ? undefined : {
        getUserMedia: () => failure ? Promise.reject(new DOMException('no', failure)) : Promise.resolve(stream)
    } });
}""")
private external fun replaceTheCamera(failure: String?)

@JsFun("() => { clearInterval(window.__mosaicCamera.timer); delete navigator.mediaDevices; }")
private external fun restoreTheCamera()

@JsFun("() => { const video = document.querySelector('body > div > video'); return !!video && video.videoWidth === 64 && video.currentTime > 0; }")
private external fun isShowing(): Boolean

@JsFun("() => !!document.querySelector('body > div > video')")
private external fun isOpen(): Boolean

@JsFun("(index) => { document.querySelectorAll('body > div > div > button')[index].click(); }")
private external fun press(index: Int)

@JsFun("() => window.__mosaicCamera.stream.getTracks().every((track) => track.readyState === 'ended')")
private external fun isOff(): Boolean

class WasmJsCameraManagerTest {

    @AfterTest
    fun restore() = restoreTheCamera()

    /** Opens the camera, presses the button at [index] once it shows, and gives what comes out. */
    private suspend fun takePicturePressing(index: Int): ByteArray? = withContext(Dispatchers.Default) {
        withTimeout(10_000) {
            val picture = async(start = CoroutineStart.UNDISPATCHED) { WasmJsCameraManager().takePicture() }
            while (!isShowing()) delay(16)
            press(index)
            picture.await()
        }
    }

    @Test
    fun thePictureIsWhatTheCameraShowsAndTheCameraIsTurnedOff() = coroutineTestCase {
        given { replaceTheCamera(failure = null) }

        val picture = whenever { takePicturePressing(0) }

        then {
            val image = Image.makeFromEncoded(assertNotNull(picture))
            assertEquals(64 to 48, image.width to image.height)
            assertEquals(false to true, isOpen() to isOff())
        }
    }

    @Test
    fun cancellingGivesNoPictureAndTurnsTheCameraOff() = coroutineTestCase {
        given { replaceTheCamera(failure = null) }

        val picture = whenever { takePicturePressing(1) }

        then {
            assertNull(picture)
            assertEquals(false to true, isOpen() to isOff())
        }
    }

    @Test
    fun aCameraThatCannotBeUsedFailsWithItsReasonAndLeavesNothingOpen() = coroutineTestCase {
        val reasons = given { mapOf("NotAllowedError" to "NotAllowedError: no", "missing" to "Camera is not available in this browser") }

        forEachCase(reasons) { (failure, reason) ->
            given { replaceTheCamera(failure) }

            val thrown = whenever { failureOf { WasmJsCameraManager().takePicture() } }

            then {
                assertEquals(true, thrown?.message?.contains(reason), "$thrown")
                assertEquals(false, isOpen())
            }
        }
    }

    @Test
    fun anEventCancelledWhileTheCameraIsOpenClosesIt() = coroutineTestCase {
        given { replaceTheCamera(failure = null) }

        whenever {
            withContext(Dispatchers.Default) {
                withTimeout(10_000) {
                    val picture = async(start = CoroutineStart.UNDISPATCHED) { WasmJsCameraManager().takePicture() }
                    while (!isShowing()) delay(16)
                    picture.cancelAndJoin()
                }
            }
        }

        then { assertEquals(false to true, isOpen() to isOff()) }
    }
}
