package dev.catbit.mosaic.core.data.schemas.event.events.navigation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class NavigateClearingStackEventSchemaContractTest {

    @Test
    fun navigateClearingStackEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        NavigateClearingStackEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            destination = "destination",
            navigatorId = "navigatorId",
            launchSingleTop = false,
            data = persistentMapOf("key" to "any-value")
        ),
        "type", "id", "trigger", "events", "destination", "navigatorId", "launchSingleTop", "data"
    )

    @Test
    fun navigateClearingStackEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        NavigateClearingStackEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            destination = "destination",
            navigatorId = "navigatorId",
            launchSingleTop = true,
            data = null
        ),
        """{"type":"NavigateClearingStack","id":"id","trigger":{"type":"OnClick"},"destination":"destination","navigatorId":"navigatorId"}"""
    )
}
