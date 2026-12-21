package dev.catbit.mosaic.core.data.schemas.event.events.system

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class BroadcastToSystemEventSchemaContractTest {

    @Test
    fun broadcastToSystemEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        BroadcastToSystemEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            broadcastId = "broadcastId",
            data = BroadcastToSystemEventSchema.BroadcastData.Incoming
        ),
        "type", "id", "trigger", "events", "broadcastId", "data"
    )

    @Test
    fun broadcastToSystemEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        BroadcastToSystemEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            broadcastId = "broadcastId",
            data = BroadcastToSystemEventSchema.BroadcastData.Incoming
        ),
        """{"type":"BroadcastToSystem","id":"id","trigger":{"type":"OnClick"},"broadcastId":"broadcastId","data":{"type":"Incoming"}}"""
    )

    @Test
    fun broadcastDataInlineTravelsWithEveryField() = Contract.assertRoundTrip(
        BroadcastToSystemEventSchema.BroadcastData.serializer(),
        BroadcastToSystemEventSchema.BroadcastData.Inline(
            data = "any-data"
        ),
        "type", "data"
    )
}
