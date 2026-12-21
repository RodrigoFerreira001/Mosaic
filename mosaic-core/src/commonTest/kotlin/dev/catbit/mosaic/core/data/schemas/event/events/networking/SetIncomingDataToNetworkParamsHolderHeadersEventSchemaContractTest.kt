package dev.catbit.mosaic.core.data.schemas.event.events.networking

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class SetIncomingDataToNetworkParamsHolderHeadersEventSchemaContractTest {

    @Test
    fun setIncomingDataToNetworkParamsHolderHeadersEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        SetIncomingDataToNetworkParamsHolderHeadersEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event)
        ),
        "type", "id", "trigger", "events"
    )

    @Test
    fun setIncomingDataToNetworkParamsHolderHeadersEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        SetIncomingDataToNetworkParamsHolderHeadersEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null
        ),
        """{"type":"SetIncomingDataToNetworkParamsHolderHeaders","id":"id","trigger":{"type":"OnClick"}}"""
    )
}
