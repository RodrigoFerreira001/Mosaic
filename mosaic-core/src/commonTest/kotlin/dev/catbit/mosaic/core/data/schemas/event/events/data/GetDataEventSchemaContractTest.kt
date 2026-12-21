package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class GetDataEventSchemaContractTest {

    @Test
    fun getDataEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        GetDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            readings = persistentListOf(GetDataEventSchema.Reading(
                dataSource = DataSourceSchema.ApplicationPlainData,
                accessMode = AccessModeSchema.Batch(
                    dataIds = persistentListOf("dataIds"),
                    allowMissingData = true,
                    unwrapValuesToList = true
                )
            ))
        ),
        "type", "id", "trigger", "events", "readings"
    )

    @Test
    fun getDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        GetDataEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            readings = persistentListOf(GetDataEventSchema.Reading(
                dataSource = DataSourceSchema.ApplicationPlainData,
                accessMode = AccessModeSchema.Batch(
                    dataIds = persistentListOf("dataIds"),
                    allowMissingData = true,
                    unwrapValuesToList = true
                )
            ))
        ),
        """{"type":"GetData","id":"id","trigger":{"type":"OnClick"},"readings":[{"dataSource":{"type":"ApplicationPlainData"},"accessMode":{"type":"Batch","dataIds":["dataIds"],"allowMissingData":true,"unwrapValuesToList":true}}]}"""
    )

    @Test
    fun readingTravelsWithEveryField() = Contract.assertRoundTrip(
        GetDataEventSchema.Reading.serializer(),
        GetDataEventSchema.Reading(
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
