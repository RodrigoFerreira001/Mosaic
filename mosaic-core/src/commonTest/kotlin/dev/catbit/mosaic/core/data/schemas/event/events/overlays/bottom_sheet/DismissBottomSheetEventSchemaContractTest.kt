package dev.catbit.mosaic.core.data.schemas.event.events.overlays.bottom_sheet

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DismissBottomSheetEventSchemaContractTest {

    @Test
    fun dismissBottomSheetEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        DismissBottomSheetEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            bottomSheetId = "bottomSheetId"
        ),
        "type", "id", "trigger", "events", "bottomSheetId"
    )

    @Test
    fun dismissBottomSheetEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        DismissBottomSheetEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            bottomSheetId = "bottomSheetId"
        ),
        """{"type":"DismissBottomSheet","id":"id","trigger":{"type":"OnClick"},"bottomSheetId":"bottomSheetId"}"""
    )
}
