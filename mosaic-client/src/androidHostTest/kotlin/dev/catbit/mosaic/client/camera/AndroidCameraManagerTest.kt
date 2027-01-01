package dev.catbit.mosaic.client.camera

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.core.content.IntentCompat
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.hostActivity
import dev.catbit.mosaic.client.test.support.idleMainLooper
import dev.catbit.mosaic.client.test.support.testJpeg
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.test.TestScope
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.robolectric.Shadows.shadowOf
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test

class AndroidCameraManagerTest : PlatformUiTest() {

    private val activity: ComponentActivity by lazy { hostActivity() }

    private val photos get() = File(activity.cacheDir, "mosaic_camera").listFiles().orEmpty().toList()

    private lateinit var launched: Intent

    /** Opens the camera, which saves [photo] where it is told to and comes back with [resultCode]. */
    private suspend fun TestScope.takePicture(photo: ByteArray?, resultCode: Int = Activity.RESULT_OK): ByteArray? {
        val picture = async(start = CoroutineStart.UNDISPATCHED) { runCatching { AndroidCameraManager { activity }.takePicture() } }
        launched = shadowOf(activity).nextStartedActivityForResult.intent
        val target = assertNotNull(IntentCompat.getParcelableExtra(launched, MediaStore.EXTRA_OUTPUT, Uri::class.java))
        photo?.let { content -> assertNotNull(activity.contentResolver.openOutputStream(target)).use { it.write(content) } }
        shadowOf(activity).receiveResult(launched, resultCode, null)
        idleMainLooper()
        return picture.await().getOrThrow()
    }

    private fun PixelMap.redCorner() = mapOf(
        "top left" to this[2, 2],
        "top right" to this[width - 3, 2],
        "bottom right" to this[width - 3, height - 3],
        "bottom left" to this[2, height - 3]
    ).filterValues { it.red > 0.7f && it.blue < 0.3f }.keys.single()

    @Test
    fun thePhotoComesAsAPngAndTheCamerasFileIsDeleted() = coroutineTestCase {
        val picture = whenever { takePicture(testJpeg(orientation = 1)) }

        then {
            assertEquals(MediaStore.ACTION_IMAGE_CAPTURE, launched.action)
            assertEquals("PNG", assertNotNull(picture).decodeToString(1, 4))
            assertEquals(emptyList(), photos)
        }
    }

    @Test
    fun aPhotoTurnedOrMirroredByTheCameraComesUpright() = coroutineTestCase {
        forEachCase(
            mapOf(
                1 to Triple(32, 16, "top left"),
                2 to Triple(32, 16, "top right"),
                3 to Triple(32, 16, "bottom right"),
                4 to Triple(32, 16, "bottom left"),
                5 to Triple(16, 32, "top left"),
                6 to Triple(16, 32, "top right"),
                7 to Triple(16, 32, "bottom right"),
                8 to Triple(16, 32, "bottom left")
            )
        ) { (orientation, expected) ->
            val pixels = whenever { assertNotNull(takePicture(testJpeg(orientation))).decodeToImageBitmap().toPixelMap() }

            then { assertEquals(expected, Triple(pixels.width, pixels.height, pixels.redCorner())) }
        }
    }

    @Test
    fun leavingTheCameraWithoutAPhotoGivesNothingAndLeavesNoFile() = coroutineTestCase {
        val picture = whenever { takePicture(photo = ByteArray(0), resultCode = Activity.RESULT_CANCELED) }

        then {
            assertNull(picture)
            assertEquals(emptyList(), photos)
        }
    }

    @Test
    fun aDeviceWithoutACameraAppFails() = coroutineTestCase {
        given { shadowOf(activity.application).checkActivities(true) }

        val failure = whenever { failureOf { AndroidCameraManager { activity }.takePicture() } }

        then {
            assertIs<ActivityNotFoundException>(failure)
            assertEquals(emptyList(), photos)
        }
    }

    @Test
    fun aPhotoThatCannotBeReadFailsInsteadOfCountingAsCancelled() = coroutineTestCase {
        val failure = whenever { failureOf { takePicture("broken".encodeToByteArray()) } }

        then {
            assertEquals("The photo the camera returned cannot be read", failure?.message)
            assertEquals(emptyList(), photos)
        }
    }

    @Test
    fun aPhotoThatArrivesAfterTheEventWasCancelledIsDeleted() = coroutineTestCase {
        whenever {
            val picture = async(start = CoroutineStart.UNDISPATCHED) { AndroidCameraManager { activity }.takePicture() }
            val request = shadowOf(activity).nextStartedActivityForResult.intent
            val target = assertNotNull(IntentCompat.getParcelableExtra(request, MediaStore.EXTRA_OUTPUT, Uri::class.java))
            picture.cancelAndJoin()
            assertNotNull(activity.contentResolver.openOutputStream(target)).use { it.write(testJpeg(orientation = 1)) }
            shadowOf(activity).receiveResult(request, Activity.RESULT_OK, null)
            idleMainLooper()
        }

        then { assertEquals(emptyList(), photos) }
    }

    @Test
    fun eachPhotoHasAFileOfItsOwn() = coroutineTestCase {
        val targets = whenever {
            List(2) {
                takePicture(testJpeg(orientation = 1))
                IntentCompat.getParcelableExtra(launched, MediaStore.EXTRA_OUTPUT, Uri::class.java)
            }
        }

        then { assertTrue(targets[0] != targets[1], "$targets") }
    }
}
