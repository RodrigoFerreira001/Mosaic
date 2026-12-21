package dev.catbit.mosaic.core.data.schemas.event.events.scroll.row

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ScrollRowTileEventSchemaContractTest {

    @Test
    fun scrollRowTileEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ScrollRowTileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            tileId = "tileId",
            where = ScrollRowTileEventSchema.Where.End,
            smoothly = true
        ),
        "type", "id", "trigger", "events", "tileId", "where", "smoothly"
    )

    @Test
    fun scrollRowTileEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ScrollRowTileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            tileId = "tileId",
            where = ScrollRowTileEventSchema.Where.End,
            smoothly = true
        ),
        """{"type":"ScrollRow","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId","where":{"type":"End"},"smoothly":true}"""
    )

    @Test
    fun whereToTravelsWithEveryField() = Contract.assertRoundTrip(
        ScrollRowTileEventSchema.Where.serializer(),
        ScrollRowTileEventSchema.Where.To(
            index = 2
        ),
        "type", "index"
    )
}
