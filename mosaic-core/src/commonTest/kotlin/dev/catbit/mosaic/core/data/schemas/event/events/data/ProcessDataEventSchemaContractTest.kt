package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ProcessDataEventSchemaContractTest {

    @Test
    fun processDataEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ProcessDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            processWith = "processWith"
        ),
        "type", "id", "trigger", "events", "processWith"
    )

    @Test
    fun processDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ProcessDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            processWith = "processWith"
        ),
        """{"type":"ProcessData","id":"id","trigger":{"type":"OnClick"},"processWith":"processWith"}"""
    )
}
