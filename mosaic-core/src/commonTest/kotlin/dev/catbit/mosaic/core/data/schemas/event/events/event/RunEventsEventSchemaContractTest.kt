package dev.catbit.mosaic.core.data.schemas.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RunEventsEventSchemaContractTest {

    @Test
    fun runEventsEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        RunEventsEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event)
        ),
        "type", "id", "trigger", "events"
    )

    @Test
    fun runEventsEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        RunEventsEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null
        ),
        """{"type":"RunEvents","id":"id","trigger":{"type":"OnClick"}}"""
    )
}
