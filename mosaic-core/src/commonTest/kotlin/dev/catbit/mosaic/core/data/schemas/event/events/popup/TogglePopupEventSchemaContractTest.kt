package dev.catbit.mosaic.core.data.schemas.event.events.popup

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class TogglePopupEventSchemaContractTest {

    @Test
    fun togglePopupEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        TogglePopupEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            popupId = "popupId"
        ),
        "type", "id", "trigger", "events", "popupId"
    )

    @Test
    fun togglePopupEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        TogglePopupEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            popupId = "popupId"
        ),
        """{"type":"TogglePopup","id":"id","trigger":{"type":"OnClick"},"popupId":"popupId"}"""
    )
}
