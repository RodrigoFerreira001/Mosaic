package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RemoveDataEventSchemaContractTest {

    @Test
    fun removeDataEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RemoveDataEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                deletions = persistentListOf(RemoveDataEventSchema.Deletion(
                    dataSource = DataSourceSchema.ApplicationPlainData,
                    accessMode = AccessModeSchema.Batch(
                        dataIds = persistentListOf("dataIds"),
                        allowMissingData = true,
                        unwrapValuesToList = true
                    )
                ))
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "deletions"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun removeDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"RemoveData","id":"id","trigger":{"type":"OnClick"},"deletions":[{"dataSource":{"type":"ApplicationPlainData"},"accessMode":{"type":"Batch","dataIds":["dataIds"],"allowMissingData":true,"unwrapValuesToList":true}}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                RemoveDataEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    deletions = persistentListOf(RemoveDataEventSchema.Deletion(
                        dataSource = DataSourceSchema.ApplicationPlainData,
                        accessMode = AccessModeSchema.Batch(
                            dataIds = persistentListOf("dataIds"),
                            allowMissingData = true,
                            unwrapValuesToList = true
                        )
                    ))
                ),
                decoded
            )
        }
    }

    @Test
    fun deletionTravelsWithEveryField() = testCase {
        val schema = given {
            RemoveDataEventSchema.Deletion(
                dataSource = DataSourceSchema.ApplicationPlainData,
                accessMode = AccessModeSchema.Batch(
                    dataIds = persistentListOf("dataIds"),
                    allowMissingData = true,
                    unwrapValuesToList = true
                )
            )
        }

        val wire = whenever { Contract.roundTrip(RemoveDataEventSchema.Deletion.serializer(), schema) }

        then {
            assertEquals(setOf("dataSource", "accessMode"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
