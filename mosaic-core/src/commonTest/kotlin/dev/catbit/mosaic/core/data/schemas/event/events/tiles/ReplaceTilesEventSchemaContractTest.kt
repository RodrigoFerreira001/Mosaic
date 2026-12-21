package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ReplaceTilesEventSchemaContractTest {

    @Test
    fun replaceTilesEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ReplaceTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            groupingTileId = "groupingTileId",
            tiles = persistentListOf(Contract.tile)
        ),
        "type", "id", "trigger", "events", "groupingTileId", "tiles"
    )

    @Test
    fun replaceTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ReplaceTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            groupingTileId = "groupingTileId",
            tiles = persistentListOf(Contract.tile)
        ),
        """{"type":"ReplaceTiles","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}]}"""
    )
}
