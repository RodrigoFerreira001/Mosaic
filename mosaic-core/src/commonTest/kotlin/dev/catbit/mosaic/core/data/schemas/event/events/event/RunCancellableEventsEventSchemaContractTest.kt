package dev.catbit.mosaic.core.data.schemas.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RunCancellableEventsEventSchemaContractTest {

    @Test
    fun runCancellableEventsEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        RunCancellableEventsEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            cancellableEventId = "cancellableEventId",
            tieToScreenLifecycle = true
        ),
        "type", "id", "trigger", "events", "cancellableEventId", "tieToScreenLifecycle"
    )

    @Test
    fun runCancellableEventsEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        RunCancellableEventsEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            cancellableEventId = "cancellableEventId",
            tieToScreenLifecycle = false
        ),
        """{"type":"RunCancellableEvents","id":"id","trigger":{"type":"OnClick"},"cancellableEventId":"cancellableEventId"}"""
    )
}
