package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RemoveDataEventSchemaContractTest {

    @Test
    fun removeDataEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        RemoveDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            deletions = persistentListOf(RemoveDataEventSchema.Deletion(
                dataSource = DataSourceSchema.ApplicationPlainData,
                accessMode = AccessModeSchema.Batch(
                    dataIds = persistentListOf("dataIds"),
                    allowMissingData = true,
                    unwrapValuesToList = true
                )
            ))
        ),
        "type", "id", "trigger", "events", "deletions"
    )

    @Test
    fun removeDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        RemoveDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            deletions = persistentListOf(RemoveDataEventSchema.Deletion(
                dataSource = DataSourceSchema.ApplicationPlainData,
                accessMode = AccessModeSchema.Batch(
                    dataIds = persistentListOf("dataIds"),
                    allowMissingData = true,
                    unwrapValuesToList = true
                )
            ))
        ),
        """{"type":"RemoveData","id":"id","trigger":{"type":"OnClick"},"deletions":[{"dataSource":{"type":"ApplicationPlainData"},"accessMode":{"type":"Batch","dataIds":["dataIds"],"allowMissingData":true,"unwrapValuesToList":true}}]}"""
    )

    @Test
    fun deletionTravelsWithEveryField() = Contract.assertRoundTrip(
        RemoveDataEventSchema.Deletion.serializer(),
        RemoveDataEventSchema.Deletion(
            dataSource = DataSourceSchema.ApplicationPlainData,
            accessMode = AccessModeSchema.Batch(
                dataIds = persistentListOf("dataIds"),
                allowMissingData = true,
                unwrapValuesToList = true
            )
        ),
        "dataSource", "accessMode"
    )
}
