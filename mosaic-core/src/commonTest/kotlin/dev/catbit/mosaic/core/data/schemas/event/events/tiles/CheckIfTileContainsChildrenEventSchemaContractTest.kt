package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class CheckIfTileContainsChildrenEventSchemaContractTest {

    @Test
    fun checkIfTileContainsChildrenEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        CheckIfTileContainsChildrenEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            groupingTileId = "groupingTileId",
            childrenIds = persistentListOf("childrenIds")
        ),
        "type", "id", "trigger", "events", "groupingTileId", "childrenIds"
    )

    @Test
    fun checkIfTileContainsChildrenEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        CheckIfTileContainsChildrenEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            groupingTileId = "groupingTileId",
            childrenIds = persistentListOf("childrenIds")
        ),
        """{"type":"CheckIfTileContainsChildren","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId","childrenIds":["childrenIds"]}"""
    )
}
