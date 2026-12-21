package dev.catbit.mosaic.core.data.schemas.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class TriggerEventEventSchemaContractTest {

    @Test
    fun triggerEventEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        TriggerEventEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            eventId = "eventId"
        ),
        "type", "id", "trigger", "events", "eventId"
    )

    @Test
    fun triggerEventEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        TriggerEventEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            eventId = "eventId"
        ),
        """{"type":"TriggerEvent","id":"id","trigger":{"type":"OnClick"},"eventId":"eventId"}"""
    )
}
