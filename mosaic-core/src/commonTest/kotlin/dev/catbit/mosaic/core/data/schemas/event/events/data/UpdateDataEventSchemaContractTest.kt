package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class UpdateDataEventSchemaContractTest {

    @Test
    fun updateDataEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateDataEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                updates = persistentListOf(UpdateDataEventSchema.Update(
                    dataSource = DataSourceSchema.ApplicationPlainData,
                    updateData = UpdateDataEventSchema.Update.UpdateDate.Explicit(
                        dataId = "dataId",
                        value = UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Incoming
                    )
                ))
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "updates"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun updateDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"UpdateData","id":"id","trigger":{"type":"OnClick"},"updates":[{"dataSource":{"type":"ApplicationPlainData"},"updateData":{"type":"Explicit","dataId":"dataId","value":{"type":"Incoming"}}}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                UpdateDataEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    updates = persistentListOf(UpdateDataEventSchema.Update(
                        dataSource = DataSourceSchema.ApplicationPlainData,
                        updateData = UpdateDataEventSchema.Update.UpdateDate.Explicit(
                            dataId = "dataId",
                            value = UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Incoming
                        )
                    ))
                ),
                decoded
            )
        }
    }

    @Test
    fun updateTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateDataEventSchema.Update(
                dataSource = DataSourceSchema.ApplicationPlainData,
                updateData = UpdateDataEventSchema.Update.UpdateDate.Explicit(
                    dataId = "dataId",
                    value = UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Incoming
                )
            )
        }

        val wire = whenever { Contract.roundTrip(UpdateDataEventSchema.Update.serializer(), schema) }

        then {
            assertEquals(setOf("dataSource", "updateData"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun updateUpdateDateInlineTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateDataEventSchema.Update.UpdateDate.Inline(
                data = persistentMapOf("key" to "any-value")
            )
        }

        val wire = whenever { Contract.roundTrip(UpdateDataEventSchema.Update.UpdateDate.serializer(), schema) }

        then {
            assertEquals(setOf("type", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun updateUpdateDateExplicitTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateDataEventSchema.Update.UpdateDate.Explicit(
                dataId = "dataId",
                value = UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Incoming
            )
        }

        val wire = whenever { Contract.roundTrip(UpdateDataEventSchema.Update.UpdateDate.serializer(), schema) }

        then {
            assertEquals(setOf("type", "dataId", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun updateUpdateDateExplicitExplicitValueInlineTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Inline(
                value = "any-value"
            )
        }

        val wire = whenever { Contract.roundTrip(UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun updateUpdateDateExplicitExplicitValueInlineFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Inline"}""" }

        val decoded = whenever { Contract.decode(UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.serializer(), payload) }

        then {
            assertEquals(
                UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Inline(
                    value = null
                ),
                decoded
            )
        }
    }
}
