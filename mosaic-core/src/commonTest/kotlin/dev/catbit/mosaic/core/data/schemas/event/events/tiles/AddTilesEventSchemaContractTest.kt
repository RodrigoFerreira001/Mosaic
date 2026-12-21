package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class AddTilesEventSchemaContractTest {

    @Test
    fun addTilesEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        AddTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            groupingTileId = "groupingTileId",
            tiles = persistentListOf(Contract.tile),
            position = AddTilesEventSchema.InsertionPosition.AfterTile(
                tileId = "tileId"
            )
        ),
        "type", "id", "trigger", "events", "groupingTileId", "tiles", "position"
    )

    @Test
    fun addTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        AddTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            groupingTileId = "groupingTileId",
            tiles = persistentListOf(Contract.tile),
            position = AddTilesEventSchema.InsertionPosition.AfterTile(
                tileId = "tileId"
            )
        ),
        """{"type":"AddTiles","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"position":{"type":"AfterTile","tileId":"tileId"}}"""
    )

    @Test
    fun insertionPositionBeforeTileTravelsWithEveryField() = Contract.assertRoundTrip(
        AddTilesEventSchema.InsertionPosition.serializer(),
        AddTilesEventSchema.InsertionPosition.BeforeTile(
            tileId = "tileId"
        ),
        "type", "tileId"
    )

    @Test
    fun insertionPositionAfterTileTravelsWithEveryField() = Contract.assertRoundTrip(
        AddTilesEventSchema.InsertionPosition.serializer(),
        AddTilesEventSchema.InsertionPosition.AfterTile(
            tileId = "tileId"
        ),
        "type", "tileId"
    )

    @Test
    fun insertionPositionAtIndexTravelsWithEveryField() = Contract.assertRoundTrip(
        AddTilesEventSchema.InsertionPosition.serializer(),
        AddTilesEventSchema.InsertionPosition.AtIndex(
            index = 3
        ),
        "type", "index"
    )
}
