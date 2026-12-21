package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ReloadLazyTilesEventSchemaContractTest {

    @Test
    fun reloadLazyTilesEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ReloadLazyTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            lazyTileId = "lazyTileId"
        ),
        "type", "id", "trigger", "events", "lazyTileId"
    )

    @Test
    fun reloadLazyTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ReloadLazyTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            lazyTileId = "lazyTileId"
        ),
        """{"type":"ReloadLazyTiles","id":"id","trigger":{"type":"OnClick"},"lazyTileId":"lazyTileId"}"""
    )
}
