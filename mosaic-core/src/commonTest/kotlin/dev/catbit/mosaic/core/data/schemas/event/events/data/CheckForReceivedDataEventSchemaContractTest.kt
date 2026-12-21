package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class CheckForReceivedDataEventSchemaContractTest {

    @Test
    fun checkForReceivedDataEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        CheckForReceivedDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            dataKey = "dataKey"
        ),
        "type", "id", "trigger", "events", "dataKey"
    )

    @Test
    fun checkForReceivedDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        CheckForReceivedDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            dataKey = "dataKey"
        ),
        """{"type":"CheckForReceivedData","id":"id","trigger":{"type":"OnClick"},"dataKey":"dataKey"}"""
    )
}
