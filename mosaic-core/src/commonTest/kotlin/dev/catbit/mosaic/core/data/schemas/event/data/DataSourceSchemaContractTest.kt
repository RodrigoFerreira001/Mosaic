package dev.catbit.mosaic.core.data.schemas.event.data

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentMapOf

class DataSourceSchemaContractTest {

    @Test
    fun inlineTravelsWithEveryField() = Contract.assertRoundTrip(
        DataSourceSchema.serializer(),
        DataSourceSchema.Inline(
            data = persistentMapOf("key" to "any-value")
        ),
        "type", "data"
    )

    @Test
    fun applicationSegmentedDataTravelsWithEveryField() = Contract.assertRoundTrip(
        DataSourceSchema.serializer(),
        DataSourceSchema.ApplicationSegmentedData(
            segmentId = "segmentId"
        ),
        "type", "segmentId"
    )

    @Test
    fun segmentedDataBaseTravelsWithEveryField() = Contract.assertRoundTrip(
        DataSourceSchema.serializer(),
        DataSourceSchema.SegmentedDataBase(
            segmentId = "segmentId"
        ),
        "type", "segmentId"
    )

    @Test
    fun screenSegmentedDataTravelsWithEveryField() = Contract.assertRoundTrip(
        DataSourceSchema.serializer(),
        DataSourceSchema.ScreenSegmentedData(
            segmentId = "segmentId"
        ),
        "type", "segmentId"
    )

    @Test
    fun tileTravelsWithEveryField() = Contract.assertRoundTrip(
        DataSourceSchema.serializer(),
        DataSourceSchema.Tile(
            tileId = "tileId",
            dataKey = "dataKey"
        ),
        "type", "tileId", "dataKey"
    )
}
