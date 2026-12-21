package dev.catbit.mosaic.core.data.schemas.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class CancelEventsEventSchemaContractTest {

    @Test
    fun cancelEventsEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        CancelEventsEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            cancellableEventId = "cancellableEventId"
        ),
        "type", "id", "trigger", "events", "cancellableEventId"
    )

    @Test
    fun cancelEventsEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        CancelEventsEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            cancellableEventId = "cancellableEventId"
        ),
        """{"type":"CancelEvents","id":"id","trigger":{"type":"OnClick"},"cancellableEventId":"cancellableEventId"}"""
    )
}
