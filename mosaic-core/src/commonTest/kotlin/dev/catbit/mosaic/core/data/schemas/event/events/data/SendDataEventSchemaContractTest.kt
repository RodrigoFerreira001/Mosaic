package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class SendDataEventSchemaContractTest {

    @Test
    fun sendDataEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        SendDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            dataKey = "dataKey",
            data = "any-data"
        ),
        "type", "id", "trigger", "events", "dataKey", "data"
    )

    @Test
    fun sendDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        SendDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            dataKey = "dataKey",
            data = null
        ),
        """{"type":"SendData","id":"id","trigger":{"type":"OnClick"},"dataKey":"dataKey"}"""
    )
}
