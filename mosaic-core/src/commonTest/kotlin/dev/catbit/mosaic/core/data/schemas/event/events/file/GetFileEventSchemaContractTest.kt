package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class GetFileEventSchemaContractTest {

    @Test
    fun getFileEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        GetFileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            fileName = "fileName",
            outputType = FileOutputType.Base64
        ),
        "type", "id", "trigger", "events", "fileName", "outputType"
    )

    @Test
    fun getFileEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        GetFileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            fileName = "fileName",
            outputType = FileOutputType.ArrayOfBytes
        ),
        """{"type":"GetFile","id":"id","trigger":{"type":"OnClick"},"fileName":"fileName"}"""
    )
}
