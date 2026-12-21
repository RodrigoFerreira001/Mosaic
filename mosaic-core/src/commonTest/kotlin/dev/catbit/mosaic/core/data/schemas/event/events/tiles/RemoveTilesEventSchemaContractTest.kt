package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RemoveTilesEventSchemaContractTest {

    @Test
    fun removeTilesEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        RemoveTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            groupingTileId = "groupingTileId",
            tileIds = persistentListOf("tileIds")
        ),
        "type", "id", "trigger", "events", "groupingTileId", "tileIds"
    )

    @Test
    fun removeTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        RemoveTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            groupingTileId = "groupingTileId",
            tileIds = persistentListOf("tileIds")
        ),
        """{"type":"RemoveTiles","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId","tileIds":["tileIds"]}"""
    )
}
