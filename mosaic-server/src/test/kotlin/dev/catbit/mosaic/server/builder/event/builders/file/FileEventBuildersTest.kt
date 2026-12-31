package dev.catbit.mosaic.server.builder.event.builders.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.file.DeleteFilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.file.DeleteFilesEventSchema.DeleteTarget
import dev.catbit.mosaic.core.data.schemas.event.events.file.FileOutputType
import dev.catbit.mosaic.core.data.schemas.event.events.file.GetFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.file.ListFilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.file.OpenFilePickerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.file.OpenFilePickerEventSchema.FileType
import dev.catbit.mosaic.core.data.schemas.event.events.file.OpenFilePickerEventSchema.PickMode
import dev.catbit.mosaic.core.data.schemas.event.events.file.SaveFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FileEventBuildersTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build()

    private val child = TriggerEventEventSchema(id = "next", trigger = EventTriggers.onSuccess(), events = persistentListOf(), eventId = "save")

    private val children: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
    }

    @Test
    fun theFileEventsCarryEveryParameter() = testCase {
        val result = whenever {
            build {
                    DeleteFiles(id = "delete", trigger = EventTriggers.onClick(), target = singleFile("a.txt"), events = children)
                    GetFile(id = "get", trigger = EventTriggers.onClick(), events = children, fileName = "b.txt", outputType = base64())
                    ListFiles(id = "list", trigger = EventTriggers.onClick(), directory = "docs", events = children)
                    OpenFilePicker(id = "pick", trigger = EventTriggers.onClick(), fileType = videoFileType(), pickMode = singlePickMode(), events = children, outputType = mapObject())
                    SaveFile(id = "save", trigger = EventTriggers.onClick(), events = children, fileName = "c.txt", overrideIfExists = true)
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    DeleteFilesEventSchema(id = "delete", trigger = EventTriggers.onClick(), events = persistentListOf(child), target = DeleteTarget.Single("a.txt")),
                    GetFileEventSchema(id = "get", trigger = EventTriggers.onClick(), events = persistentListOf(child), fileName = "b.txt", outputType = FileOutputType.Base64),
                    ListFilesEventSchema(id = "list", trigger = EventTriggers.onClick(), events = persistentListOf(child), directory = "docs"),
                    OpenFilePickerEventSchema(
                        id = "pick",
                        trigger = EventTriggers.onClick(),
                        events = persistentListOf(child),
                        fileType = FileType.Video,
                        pickMode = PickMode.Single,
                        outputType = FileOutputType.MapObject
                    ),
                    SaveFileEventSchema(id = "save", trigger = EventTriggers.onClick(), events = persistentListOf(child), fileName = "c.txt", overrideIfExists = true)
                ), result)
        }
    }

    @Test
    fun getFileReadsBytesAndThePickerPicksOnePlatformFileByDefault() = testCase {
        val (get, pick) = whenever {
            build {
                GetFile(trigger = EventTriggers.onClick(), fileName = "a.txt")
                OpenFilePicker(trigger = EventTriggers.onClick(), fileType = imageFileType())
            }
        }

        then {
            assertEquals(FileOutputType.ArrayOfBytes, (get as GetFileEventSchema).outputType)
            assertEquals(PickMode.Single, (pick as OpenFilePickerEventSchema).pickMode)
            assertEquals(FileOutputType.PlatformFile, pick.outputType)
        }
    }

    @Test
    fun everyFileHelperBuildsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any?, Any?>>(
                multipleFiles(listOf("a.txt", "b.txt")) to DeleteTarget.Multiple(persistentListOf("a.txt", "b.txt")),
                singleFile("a.txt") to DeleteTarget.Single("a.txt"),
                arrayOfBytes() to FileOutputType.ArrayOfBytes,
                flowOfBytes() to FileOutputType.FlowOfBytes,
                platformFile() to FileOutputType.PlatformFile,
                mapObject() to FileOutputType.MapObject,
                base64() to FileOutputType.Base64,
                imageFileType() to FileType.Image,
                videoFileType() to FileType.Video,
                imageAndVideoFileType() to FileType.ImageAndVideo,
                fileFileType("pdf", "txt") to FileType.File(persistentListOf("pdf", "txt")),
                fileFileType() to FileType.File(persistentListOf()),
                singlePickMode() to PickMode.Single
            )
        }

        then { values.forEach { (built, expected) -> assertEquals(expected, built) } }
    }

    @Test
    fun withOnlyTheRequiredParametersEachEventGetsARandomIdAndNoChildren() = testCase {
        val events = whenever {
            build {
                DeleteFiles(trigger = EventTriggers.onClick(), target = singleFile("a"))
                GetFile(trigger = EventTriggers.onClick(), fileName = "a")
                ListFiles(trigger = EventTriggers.onClick(), directory = "a")
                OpenFilePicker(trigger = EventTriggers.onClick(), fileType = imageFileType())
                SaveFile(trigger = EventTriggers.onClick(), fileName = "a", overrideIfExists = false)
            }
        }

        then {
            assertTrue(events.all { it.id.isNotBlank() && it.events == emptyList<EventSchema>() }, events.toString())
            assertEquals(events.size, events.map { it.id }.toSet().size)
        }
    }
}
