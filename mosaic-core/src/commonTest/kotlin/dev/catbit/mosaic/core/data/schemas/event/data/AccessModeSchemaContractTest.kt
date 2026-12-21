package dev.catbit.mosaic.core.data.schemas.event.data

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf

class AccessModeSchemaContractTest {

    @Test
    fun batchTravelsWithEveryField() = Contract.assertRoundTrip(
        AccessModeSchema.serializer(),
        AccessModeSchema.Batch(
            dataIds = persistentListOf("dataIds"),
            allowMissingData = true,
            unwrapValuesToList = true
        ),
        "type", "dataIds", "allowMissingData", "unwrapValuesToList"
    )

    @Test
    fun singleTravelsWithEveryField() = Contract.assertRoundTrip(
        AccessModeSchema.serializer(),
        AccessModeSchema.Single(
            dataId = "dataId"
        ),
        "type", "dataId"
    )
}
