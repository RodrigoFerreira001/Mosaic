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

class GetDataEventSchemaContractTest {

    @Test
    fun getDataEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            GetDataEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                readings = persistentListOf(GetDataEventSchema.Reading(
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
            assertEquals(setOf("type", "id", "trigger", "events", "readings"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun getDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"GetData","id":"id","trigger":{"type":"OnClick"},"readings":[{"dataSource":{"type":"ApplicationPlainData"},"accessMode":{"type":"Batch","dataIds":["dataIds"],"allowMissingData":true,"unwrapValuesToList":true}}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                GetDataEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    readings = persistentListOf(GetDataEventSchema.Reading(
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
    fun readingTravelsWithEveryField() = testCase {
        val schema = given {
            GetDataEventSchema.Reading(
                dataSource = DataSourceSchema.ApplicationPlainData,
                accessMode = AccessModeSchema.Batch(
                    dataIds = persistentListOf("dataIds"),
                    allowMissingData = true,
                    unwrapValuesToList = true
                )
            )
        }

        val wire = whenever { Contract.roundTrip(GetDataEventSchema.Reading.serializer(), schema) }

        then {
            assertEquals(setOf("dataSource", "accessMode"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
