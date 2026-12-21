package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class WipeTilesEventSchemaContractTest {

    @Test
    fun wipeTilesEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        WipeTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            groupingTileId = "groupingTileId"
        ),
        "type", "id", "trigger", "events", "groupingTileId"
    )

    @Test
    fun wipeTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        WipeTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            groupingTileId = "groupingTileId"
        ),
        """{"type":"WipeTiles","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId"}"""
    )
}
