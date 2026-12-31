package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class UpdateTilesEventSchemaContractTest {

    @Test
    fun updateTilesEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateTilesEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                updates = persistentListOf(UpdateTilesEventSchema.Update(
                    tileId = "tileId",
                    updateData = UpdateTilesEventSchema.Update.UpdateData.Incoming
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
    fun updateTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"UpdateTiles","id":"id","trigger":{"type":"OnClick"},"updates":[{"tileId":"tileId","updateData":{"type":"Incoming"}}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                UpdateTilesEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    updates = persistentListOf(UpdateTilesEventSchema.Update(
                        tileId = "tileId",
                        updateData = UpdateTilesEventSchema.Update.UpdateData.Incoming
                    ))
                ),
                decoded
            )
        }
    }

    @Test
    fun updateTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateTilesEventSchema.Update(
                tileId = "tileId",
                updateData = UpdateTilesEventSchema.Update.UpdateData.Incoming
            )
        }

        val wire = whenever { Contract.roundTrip(UpdateTilesEventSchema.Update.serializer(), schema) }

        then {
            assertEquals(setOf("tileId", "updateData"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun updateUpdateDataInlineTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateTilesEventSchema.Update.UpdateData.Inline(
                data = persistentMapOf("key" to "any-value")
            )
        }

        val wire = whenever { Contract.roundTrip(UpdateTilesEventSchema.Update.UpdateData.serializer(), schema) }

        then {
            assertEquals(setOf("type", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun updateUpdateDataMappedTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateTilesEventSchema.Update.UpdateData.Mapped(
                patterns = persistentMapOf("key" to "value")
            )
        }

        val wire = whenever { Contract.roundTrip(UpdateTilesEventSchema.Update.UpdateData.serializer(), schema) }

        then {
            assertEquals(setOf("type", "patterns"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
