package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class UpdateDataEventSchemaContractTest {

    @Test
    fun updateDataEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        UpdateDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            updates = persistentListOf(UpdateDataEventSchema.Update(
                dataSource = DataSourceSchema.ApplicationPlainData,
                updateData = UpdateDataEventSchema.Update.UpdateDate.Explicit(
                    dataId = "dataId",
                    value = UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Incoming
                )
            ))
        ),
        "type", "id", "trigger", "events", "updates"
    )

    @Test
    fun updateDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        UpdateDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            updates = persistentListOf(UpdateDataEventSchema.Update(
                dataSource = DataSourceSchema.ApplicationPlainData,
                updateData = UpdateDataEventSchema.Update.UpdateDate.Explicit(
                    dataId = "dataId",
                    value = UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Incoming
                )
            ))
        ),
        """{"type":"UpdateData","id":"id","trigger":{"type":"OnClick"},"updates":[{"dataSource":{"type":"ApplicationPlainData"},"updateData":{"type":"Explicit","dataId":"dataId","value":{"type":"Incoming"}}}]}"""
    )

    @Test
    fun updateTravelsWithEveryField() = Contract.assertRoundTrip(
        UpdateDataEventSchema.Update.serializer(),
        UpdateDataEventSchema.Update(
            dataSource = DataSourceSchema.ApplicationPlainData,
            updateData = UpdateDataEventSchema.Update.UpdateDate.Explicit(
                dataId = "dataId",
                value = UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Incoming
            )
        ),
        "dataSource", "updateData"
    )

    @Test
    fun updateUpdateDateInlineTravelsWithEveryField() = Contract.assertRoundTrip(
        UpdateDataEventSchema.Update.UpdateDate.serializer(),
        UpdateDataEventSchema.Update.UpdateDate.Inline(
            data = persistentMapOf("key" to "any-value")
        ),
        "type", "data"
    )

    @Test
    fun updateUpdateDateExplicitTravelsWithEveryField() = Contract.assertRoundTrip(
        UpdateDataEventSchema.Update.UpdateDate.serializer(),
        UpdateDataEventSchema.Update.UpdateDate.Explicit(
            dataId = "dataId",
            value = UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Incoming
        ),
        "type", "dataId", "value"
    )

    @Test
    fun updateUpdateDateExplicitExplicitValueInlineTravelsWithEveryField() = Contract.assertRoundTrip(
        UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.serializer(),
        UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Inline(
            value = "any-value"
        ),
        "type", "value"
    )

    @Test
    fun updateUpdateDateExplicitExplicitValueInlineFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.serializer(),
        UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue.Inline(
            value = null
        ),
        """{"type":"Inline"}"""
    )
}
