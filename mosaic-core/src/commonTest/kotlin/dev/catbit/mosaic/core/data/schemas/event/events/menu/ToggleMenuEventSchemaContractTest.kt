package dev.catbit.mosaic.core.data.schemas.event.events.menu

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ToggleMenuEventSchemaContractTest {

    @Test
    fun toggleMenuEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ToggleMenuEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            menuId = "menuId"
        ),
        "type", "id", "trigger", "events", "menuId"
    )

    @Test
    fun toggleMenuEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ToggleMenuEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            menuId = "menuId"
        ),
        """{"type":"ToggleMenu","id":"id","trigger":{"type":"OnClick"},"menuId":"menuId"}"""
    )
}
