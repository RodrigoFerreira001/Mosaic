package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file

import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.deviceFile
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.test.support.SystemPicker
import dev.catbit.mosaic.core.data.schemas.event.events.file.FileOutputType
import dev.catbit.mosaic.core.data.schemas.event.events.file.OpenFilePickerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.file.OpenFilePickerEventSchema.FileType
import dev.catbit.mosaic.core.data.schemas.event.events.file.OpenFilePickerEventSchema.PickMode
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.readBytes
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class OpenFilePickerEventTest : PlatformUiTest() {

    private val children = (outcomes() + listener("onCancelled", EventTriggers.onCancelled())).toPersistentList()

    private fun open(outputType: FileOutputType, fileType: FileType = FileType.File(persistentListOf("txt"))) =
        OpenFilePickerEventSchema("open", EventTriggers.onClick(), children, fileType, PickMode.Single, outputType)

    @Test
    fun byDefaultThePickedFileComesAsAPlatformFile() = eventTest { harness ->
        SystemPicker { deviceFile("a.txt", "a".encodeToByteArray()) }

        harness.runToEnd(
            OpenFilePickerEventSchema("open", EventTriggers.onClick(), children, FileType.File(persistentListOf("txt")), PickMode.Single),
            data = "ignored"
        )

        assertEquals("a", assertIs<PlatformFile>(harness.dataOf("onSuccess")).readBytes().decodeToString())
        assertEquals(listOf("onSuccess"), harness.ran)
    }

    @Test
    fun theOutputTypeShapesTheContent() = eventTest { harness ->
        val content = """{"name":"Ana","age":30}""".encodeToByteArray()
        SystemPicker { deviceFile("a.json", content) }

        val shapes = listOf(FileOutputType.ArrayOfBytes, FileOutputType.FlowOfBytes, FileOutputType.MapObject, FileOutputType.Base64)
        shapes.forEach { harness.runToEnd(open(it)) }

        assertEquals(shapes.map { "onSuccess" }, harness.ran)
        val (bytes, flow, map, base64) = harness.received.map { it.second }
        assertContentEquals(content, assertIs<ByteArray>(bytes))
        assertContentEquals(content, assertIs<Flow<*>>(flow).toList().fold(ByteArray(0)) { all, chunk -> all + assertIs<ByteArray>(chunk) })
        assertEquals<Any?>(mapOf("name" to "Ana", "age" to 30), map)
        assertEquals<Any?>("eyJuYW1lIjoiQW5hIiwiYWdlIjozMH0=", base64)
    }

    @Test
    fun mapObjectOfAFileThatIsNotAJsonObjectFails() = eventTest { harness ->
        SystemPicker { deviceFile("a.json", "not json".encodeToByteArray()) }

        harness.runToEnd(open(FileOutputType.MapObject))

        assertIs<Throwable>(harness.dataOf("onFailure"))
        assertEquals(listOf("onFailure"), harness.ran)
    }

    @Test
    fun theFileTypeRestrictsWhatThePickerOffers() = eventTest { harness ->
        val picker = SystemPicker()

        listOf(FileType.Image, FileType.Video, FileType.ImageAndVideo, FileType.File(persistentListOf("pdf", "txt"))).forEach {
            harness.runToEnd(open(FileOutputType.PlatformFile, it))
        }

        val (image, video, imageAndVideo, file) = picker.launches
        assertEquals(listOf("image/*", "video/*"), listOf(image.type, video.type))
        // The photo picker shows images and videos when it is given no type.
        assertEquals(MediaStore.ACTION_PICK_IMAGES to null, imageAndVideo.action to imageAndVideo.type)
        assertEquals(setOf("application/pdf", "text/plain"), file.getStringArrayExtra(Intent.EXTRA_MIME_TYPES)?.toSet())
        assertTrue(picker.launches.none { it.getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE, false) })
    }

    @Test
    fun backingOutFiresOnlyOnCancelledWithoutData() = eventTest { harness ->
        SystemPicker()

        harness.runToEnd(open(FileOutputType.ArrayOfBytes))

        assertEquals<List<Pair<String, Any?>>>(listOf("onCancelled" to null), harness.received)
    }

    @Test
    fun aFileThatCannotBeReadFiresOnFailureWithTheError() = eventTest { harness ->
        SystemPicker { Uri.parse("file:///nowhere/a.txt") }

        listOf(FileOutputType.ArrayOfBytes, FileOutputType.Base64, FileOutputType.MapObject).forEach { harness.runToEnd(open(it)) }

        assertEquals(List(3) { "onFailure" }, harness.ran)
        harness.received.forEach { (_, failure) -> assertIs<Throwable>(failure) }
    }

    @Test
    fun cancellingTheEventWhileThePickerIsOpenFiresNothing() = eventTest { harness ->
        val picker = SystemPicker(answers = false)

        harness.cancelDuring(open(FileOutputType.PlatformFile)) { picker.awaitLaunch() }

        assertEquals(emptyList(), harness.ran)
    }
}
