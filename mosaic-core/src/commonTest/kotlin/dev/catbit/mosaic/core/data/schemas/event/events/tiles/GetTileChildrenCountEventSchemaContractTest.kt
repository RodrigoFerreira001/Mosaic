package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class GetTileChildrenCountEventSchemaContractTest {

    @Test
    fun getTileChildrenCountEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        GetTileChildrenCountEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            groupingTileId = "groupingTileId"
        ),
        "type", "id", "trigger", "events", "groupingTileId"
    )

    @Test
    fun getTileChildrenCountEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        GetTileChildrenCountEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            groupingTileId = "groupingTileId"
        ),
        """{"type":"GetTileChildrenCount","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId"}"""
    )
}
