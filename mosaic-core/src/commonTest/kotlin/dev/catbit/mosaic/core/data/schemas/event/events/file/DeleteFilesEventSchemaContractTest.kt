package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DeleteFilesEventSchemaContractTest {

    @Test
    fun deleteFilesEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DeleteFilesEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                target = DeleteFilesEventSchema.DeleteTarget.Multiple(
                    fileNames = persistentListOf("fileNames")
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun deleteFilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DeleteFiles","id":"id","trigger":{"type":"OnClick"},"target":{"type":"Multiple","fileNames":["fileNames"]}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                DeleteFilesEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    target = DeleteFilesEventSchema.DeleteTarget.Multiple(
                        fileNames = persistentListOf("fileNames")
                    )
                ),
                decoded
            )
        }
    }

    @Test
    fun deleteTargetSingleTravelsWithEveryField() = testCase {
        val schema = given {
            DeleteFilesEventSchema.DeleteTarget.Single(
                fileName = "fileName"
            )
        }

        val wire = whenever { Contract.roundTrip(DeleteFilesEventSchema.DeleteTarget.serializer(), schema) }

        then {
            assertEquals(setOf("type", "fileName"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun deleteTargetMultipleTravelsWithEveryField() = testCase {
        val schema = given {
            DeleteFilesEventSchema.DeleteTarget.Multiple(
                fileNames = persistentListOf("fileNames")
            )
        }

        val wire = whenever { Contract.roundTrip(DeleteFilesEventSchema.DeleteTarget.serializer(), schema) }

        then {
            assertEquals(setOf("type", "fileNames"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
