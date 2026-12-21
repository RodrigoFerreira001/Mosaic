package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class UpdateTilesEventSchemaContractTest {

    @Test
    fun updateTilesEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        UpdateTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            updates = persistentListOf(UpdateTilesEventSchema.Update(
                tileId = "tileId",
                updateData = UpdateTilesEventSchema.Update.UpdateData.Incoming
            ))
        ),
        "type", "id", "trigger", "events", "updates"
    )

    @Test
    fun updateTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        UpdateTilesEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            updates = persistentListOf(UpdateTilesEventSchema.Update(
                tileId = "tileId",
                updateData = UpdateTilesEventSchema.Update.UpdateData.Incoming
            ))
        ),
        """{"type":"UpdateTiles","id":"id","trigger":{"type":"OnClick"},"updates":[{"tileId":"tileId","updateData":{"type":"Incoming"}}]}"""
    )

    @Test
    fun updateTravelsWithEveryField() = Contract.assertRoundTrip(
        UpdateTilesEventSchema.Update.serializer(),
        UpdateTilesEventSchema.Update(
            tileId = "tileId",
            updateData = UpdateTilesEventSchema.Update.UpdateData.Incoming
        ),
        "tileId", "updateData"
    )

    @Test
    fun updateUpdateDataInlineTravelsWithEveryField() = Contract.assertRoundTrip(
        UpdateTilesEventSchema.Update.UpdateData.serializer(),
        UpdateTilesEventSchema.Update.UpdateData.Inline(
            data = persistentMapOf("key" to "any-value")
        ),
        "type", "data"
    )

    @Test
    fun updateUpdateDataMappedTravelsWithEveryField() = Contract.assertRoundTrip(
        UpdateTilesEventSchema.Update.UpdateData.serializer(),
        UpdateTilesEventSchema.Update.UpdateData.Mapped(
            patterns = persistentMapOf("key" to "value")
        ),
        "type", "patterns"
    )
}
