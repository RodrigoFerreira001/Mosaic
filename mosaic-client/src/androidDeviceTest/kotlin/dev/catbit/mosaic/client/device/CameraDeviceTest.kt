package dev.catbit.mosaic.client.device

import android.Manifest
import android.graphics.BitmapFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import dev.catbit.mosaic.core.data.schemas.event.events.image.TakePictureEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import org.junit.runner.RunWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.Test

@RunWith(AndroidJUnit4::class)
class CameraDeviceTest {

    private val takePicture = TakePictureEventSchema(
        id = "take",
        trigger = EventTriggers.onClick(),
        events = persistentListOf(
            saves("photo", EventTriggers.onSuccess()),
            ends("cancelled", EventTriggers.onCancelled()),
            ends("failed", EventTriggers.onFailure())
        ),
        compression = null,
        resize = null,
        outputType = TakePictureEventSchema.OutputType.ArrayOfBytes
    )

    private val camera = "com.android.camera2:id"

    @Test
    fun thePhotoOfTheSystemCameraReachesTheEvent() = deviceTest(event = { takePicture }) {
        given {
            grant(Manifest.permission.CAMERA)
            tapButton()
        }

        whenever {
            tap(By.res("$camera/shutter_button"))
            tap(By.res("$camera/done_button"))
        }

        then {
            assertEnds("saved")
            val photo = saved("photo").let { assertNotNull(BitmapFactory.decodeByteArray(it, 0, it.size)) }
            assertTrue(photo.width > 0 && photo.height > photo.width, "upright, as the device is: ${photo.width}x${photo.height}")
            assertTrue(context.cacheDir.resolve("mosaic_camera").list().orEmpty().isEmpty(), "the file of the camera is gone")
        }
    }

    @Test
    fun leavingTheSystemCameraCancelsTheEvent() = deviceTest(event = { takePicture }) {
        given {
            grant(Manifest.permission.CAMERA)
            tapButton()
            find(By.res("$camera/shutter_button"))
        }

        whenever { device.pressBack() }

        then { assertEnds("cancelled") }
    }
}
