package dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DismissModalBottomSheetEventSchemaContractTest {

    @Test
    fun dismissModalBottomSheetEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        DismissModalBottomSheetEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            modalBottomSheetId = "modalBottomSheetId"
        ),
        "type", "id", "trigger", "events", "modalBottomSheetId"
    )

    @Test
    fun dismissModalBottomSheetEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        DismissModalBottomSheetEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            modalBottomSheetId = "modalBottomSheetId"
        ),
        """{"type":"DismissModalBottomSheet","id":"id","trigger":{"type":"OnClick"},"modalBottomSheetId":"modalBottomSheetId"}"""
    )
}
