package dev.catbit.mosaic.core.data.schemas.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class UpdateEventsEventSchemaContractTest {

    @Test
    fun updateEventsEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        UpdateEventsEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            updates = persistentListOf(UpdateEventsEventSchema.Update(
                eventId = "eventId",
                data = persistentMapOf("key" to "any-value")
            ))
        ),
        "type", "id", "trigger", "events", "updates"
    )

    @Test
    fun updateEventsEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        UpdateEventsEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            updates = persistentListOf(UpdateEventsEventSchema.Update(
                eventId = "eventId",
                data = persistentMapOf("key" to "any-value")
            ))
        ),
        """{"type":"UpdateEvents","id":"id","trigger":{"type":"OnClick"},"updates":[{"eventId":"eventId","data":{"key":"any-value"}}]}"""
    )

    @Test
    fun updateTravelsWithEveryField() = Contract.assertRoundTrip(
        UpdateEventsEventSchema.Update.serializer(),
        UpdateEventsEventSchema.Update(
            eventId = "eventId",
            data = persistentMapOf("key" to "any-value")
        ),
        "eventId", "data"
    )
}
