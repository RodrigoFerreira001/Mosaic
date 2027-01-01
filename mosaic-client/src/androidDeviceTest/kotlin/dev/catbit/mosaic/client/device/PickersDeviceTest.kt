package dev.catbit.mosaic.client.device

import android.graphics.Bitmap
import android.graphics.Color
import android.provider.MediaStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import dev.catbit.mosaic.core.data.schemas.event.events.file.FileOutputType
import dev.catbit.mosaic.core.data.schemas.event.events.file.OpenFilePickerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.image.GetImageFromGalleryEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.Test

@RunWith(AndroidJUnit4::class)
class PickersDeviceTest {

    private val openFile = OpenFilePickerEventSchema(
        id = "open",
        trigger = EventTriggers.onClick(),
        events = persistentListOf(saves("picked", EventTriggers.onSuccess()), ends("cancelled", EventTriggers.onCancelled())),
        fileType = OpenFilePickerEventSchema.FileType.File(persistentListOf("txt")),
        pickMode = OpenFilePickerEventSchema.PickMode.Single,
        outputType = FileOutputType.ArrayOfBytes
    )

    private val openGallery = GetImageFromGalleryEventSchema(
        id = "gallery",
        trigger = EventTriggers.onClick(),
        events = persistentListOf(saves("image", EventTriggers.onSuccess()), ends("cancelled", EventTriggers.onCancelled())),
        compression = null,
        resize = null,
        outputType = GetImageFromGalleryEventSchema.OutputType.ArrayOfBytes
    )

    @Test
    fun theFileChosenInTheSystemPickerReachesTheEvent() = deviceTest(event = { openFile }) {
        whenever {
            withSharedFile(MediaStore.Downloads.EXTERNAL_CONTENT_URI, "mosaic-note.txt", "text/plain", "hello".encodeToByteArray()) {
                tapButton()
                tap(By.text("mosaic-note.txt"))
                assertEnds("saved")
            }
        }

        then { assertEquals("hello", saved("picked").decodeToString()) }
    }

    @Test
    fun leavingTheSystemPickerCancelsTheEvent() = deviceTest(event = { openFile }) {
        given {
            tapButton()
            find(By.pkg("com.google.android.documentsui"))
        }

        whenever { device.pressBack() }

        then { assertEnds("cancelled") }
    }

    @Test
    fun theImageChosenInTheGalleryReachesTheEventWithoutAnyPermission() = deviceTest(event = { openGallery }) {
        val image = given {
            val picture = Bitmap.createBitmap(64, 32, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
            ByteArrayOutputStream().also { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        }

        whenever {
            withSharedFile(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "mosaic.png", "image/png", image) {
                tapButton()
                tap(By.descStartsWith("Photo taken on"))
                tap(By.text("Done"))
                assertEnds("saved")
            }
        }

        then { assertContentEquals(image, saved("image")) }
    }
}
