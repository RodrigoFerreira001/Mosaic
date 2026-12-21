package dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DismissDialogEventSchemaContractTest {

    @Test
    fun dismissDialogEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        DismissDialogEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            dialogId = "dialogId"
        ),
        "type", "id", "trigger", "events", "dialogId"
    )

    @Test
    fun dismissDialogEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        DismissDialogEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            dialogId = "dialogId"
        ),
        """{"type":"DismissDialog","id":"id","trigger":{"type":"OnClick"},"dialogId":"dialogId"}"""
    )
}
