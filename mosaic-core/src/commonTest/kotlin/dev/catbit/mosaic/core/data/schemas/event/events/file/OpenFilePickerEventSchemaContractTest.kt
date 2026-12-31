package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class OpenFilePickerEventSchemaContractTest {

    @Test
    fun openFilePickerEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            OpenFilePickerEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                fileType = OpenFilePickerEventSchema.FileType.File(
                    types = persistentListOf("types")
                ),
                pickMode = OpenFilePickerEventSchema.PickMode.Single,
                outputType = FileOutputType.Base64
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "fileType", "pickMode", "outputType"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun openFilePickerEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"OpenFilePicker","id":"id","trigger":{"type":"OnClick"},"fileType":{"type":"File","types":["types"]},"pickMode":{"type":"Single"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                OpenFilePickerEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    fileType = OpenFilePickerEventSchema.FileType.File(
                        types = persistentListOf("types")
                    ),
                    pickMode = OpenFilePickerEventSchema.PickMode.Single,
                    outputType = FileOutputType.PlatformFile
                ),
                decoded
            )
        }
    }

    @Test
    fun fileTypeFileTravelsWithEveryField() = testCase {
        val schema = given {
            OpenFilePickerEventSchema.FileType.File(
                types = persistentListOf("types")
            )
        }

        val wire = whenever { Contract.roundTrip(OpenFilePickerEventSchema.FileType.serializer(), schema) }

        then {
            assertEquals(setOf("type", "types"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
