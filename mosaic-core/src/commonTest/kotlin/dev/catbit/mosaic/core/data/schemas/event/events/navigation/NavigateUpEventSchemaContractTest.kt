package dev.catbit.mosaic.core.data.schemas.event.events.navigation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class NavigateUpEventSchemaContractTest {

    @Test
    fun navigateUpEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        NavigateUpEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            navigatorId = "navigatorId"
        ),
        "type", "id", "trigger", "events", "navigatorId"
    )

    @Test
    fun navigateUpEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        NavigateUpEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            navigatorId = "navigatorId"
        ),
        """{"type":"NavigateUp","id":"id","trigger":{"type":"OnClick"},"navigatorId":"navigatorId"}"""
    )
}
