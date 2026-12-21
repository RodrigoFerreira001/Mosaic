package dev.catbit.mosaic.core.data.schemas.event.events.system

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class CheckIfHasInternetConnectionEventSchemaContractTest {

    @Test
    fun checkIfHasInternetConnectionEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        CheckIfHasInternetConnectionEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event)
        ),
        "type", "id", "trigger", "events"
    )

    @Test
    fun checkIfHasInternetConnectionEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        CheckIfHasInternetConnectionEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null
        ),
        """{"type":"CheckIfHasInternetConnection","id":"id","trigger":{"type":"OnClick"}}"""
    )
}
