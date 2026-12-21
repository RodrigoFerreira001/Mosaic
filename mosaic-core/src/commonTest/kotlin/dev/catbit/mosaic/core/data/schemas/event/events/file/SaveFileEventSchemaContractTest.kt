package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class SaveFileEventSchemaContractTest {

    @Test
    fun saveFileEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        SaveFileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            fileName = "fileName",
            overrideIfExists = true
        ),
        "type", "id", "trigger", "events", "fileName", "overrideIfExists"
    )

    @Test
    fun saveFileEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        SaveFileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            fileName = "fileName",
            overrideIfExists = true
        ),
        """{"type":"SaveFile","id":"id","trigger":{"type":"OnClick"},"fileName":"fileName","overrideIfExists":true}"""
    )
}
