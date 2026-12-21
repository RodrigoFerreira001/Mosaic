package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class GridCellsSchemaContractTest {

    @Test
    fun fixedTravelsWithEveryField() = Contract.assertRoundTrip(
        GridCellsSchema.serializer(),
        GridCellsSchema.Fixed(
            count = 5
        ),
        "type", "count"
    )

    @Test
    fun adaptiveTravelsWithEveryField() = Contract.assertRoundTrip(
        GridCellsSchema.serializer(),
        GridCellsSchema.Adaptive(
            minSize = 6
        ),
        "type", "minSize"
    )

    @Test
    fun fixedSizeTravelsWithEveryField() = Contract.assertRoundTrip(
        GridCellsSchema.serializer(),
        GridCellsSchema.FixedSize(
            size = 7
        ),
        "type", "size"
    )
}
