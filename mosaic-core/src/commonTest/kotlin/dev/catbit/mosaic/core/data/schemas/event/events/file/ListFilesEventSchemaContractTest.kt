package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ListFilesEventSchemaContractTest {

    @Test
    fun listFilesEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ListFilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            directory = "directory"
        ),
        "type", "id", "trigger", "events", "directory"
    )

    @Test
    fun listFilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ListFilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            directory = "directory"
        ),
        """{"type":"ListFiles","id":"id","trigger":{"type":"OnClick"},"directory":"directory"}"""
    )
}
