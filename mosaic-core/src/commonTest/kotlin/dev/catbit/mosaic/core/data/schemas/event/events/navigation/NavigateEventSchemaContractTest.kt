package dev.catbit.mosaic.core.data.schemas.event.events.navigation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class NavigateEventSchemaContractTest {

    @Test
    fun navigateEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        NavigateEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            destination = "destination",
            navigatorId = "navigatorId",
            popUpTo = NavigateEventSchema.PopUpTo(
                destination = "destination",
                inclusive = true
            ),
            launchSingleTop = false,
            data = persistentMapOf("key" to "any-value")
        ),
        "type", "id", "trigger", "events", "destination", "navigatorId", "popUpTo", "launchSingleTop", "data"
    )

    @Test
    fun navigateEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        NavigateEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            destination = "destination",
            navigatorId = "navigatorId",
            popUpTo = null,
            launchSingleTop = true,
            data = null
        ),
        """{"type":"Navigate","id":"id","trigger":{"type":"OnClick"},"destination":"destination","navigatorId":"navigatorId"}"""
    )

    @Test
    fun popUpToTravelsWithEveryField() = Contract.assertRoundTrip(
        NavigateEventSchema.PopUpTo.serializer(),
        NavigateEventSchema.PopUpTo(
            destination = "destination",
            inclusive = true
        ),
        "destination", "inclusive"
    )
}
