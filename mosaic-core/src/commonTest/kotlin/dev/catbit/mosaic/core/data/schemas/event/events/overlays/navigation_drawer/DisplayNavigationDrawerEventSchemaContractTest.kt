package dev.catbit.mosaic.core.data.schemas.event.events.overlays.navigation_drawer

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DisplayNavigationDrawerEventSchemaContractTest {

    @Test
    fun displayNavigationDrawerEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        DisplayNavigationDrawerEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event)
        ),
        "type", "id", "trigger", "events"
    )

    @Test
    fun displayNavigationDrawerEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        DisplayNavigationDrawerEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null
        ),
        """{"type":"DisplayNavigationDrawer","id":"id","trigger":{"type":"OnClick"}}"""
    )
}
