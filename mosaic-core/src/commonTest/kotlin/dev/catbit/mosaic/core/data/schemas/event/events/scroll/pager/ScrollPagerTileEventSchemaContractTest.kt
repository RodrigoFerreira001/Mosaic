package dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ScrollPagerTileEventSchemaContractTest {

    @Test
    fun scrollPagerTileEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ScrollPagerTileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            tileId = "tileId",
            where = ScrollPagerTileEventSchema.Where.Begin,
            smoothly = true
        ),
        "type", "id", "trigger", "events", "tileId", "where", "smoothly"
    )

    @Test
    fun scrollPagerTileEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ScrollPagerTileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            tileId = "tileId",
            where = ScrollPagerTileEventSchema.Where.Begin,
            smoothly = true
        ),
        """{"type":"ScrollPager","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId","where":{"type":"Begin"},"smoothly":true}"""
    )
}
