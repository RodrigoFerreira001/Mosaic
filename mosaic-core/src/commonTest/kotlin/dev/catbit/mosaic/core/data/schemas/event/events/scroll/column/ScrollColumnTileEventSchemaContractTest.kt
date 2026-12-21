package dev.catbit.mosaic.core.data.schemas.event.events.scroll.column

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ScrollColumnTileEventSchemaContractTest {

    @Test
    fun scrollColumnTileEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ScrollColumnTileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            tileId = "tileId",
            where = ScrollColumnTileEventSchema.Where.Bottom,
            smoothly = true
        ),
        "type", "id", "trigger", "events", "tileId", "where", "smoothly"
    )

    @Test
    fun scrollColumnTileEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ScrollColumnTileEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            tileId = "tileId",
            where = ScrollColumnTileEventSchema.Where.Bottom,
            smoothly = true
        ),
        """{"type":"ScrollColumn","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId","where":{"type":"Bottom"},"smoothly":true}"""
    )

    @Test
    fun whereToTravelsWithEveryField() = Contract.assertRoundTrip(
        ScrollColumnTileEventSchema.Where.serializer(),
        ScrollColumnTileEventSchema.Where.To(
            index = 10
        ),
        "type", "index"
    )
}
