package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class OffsetTypeContractTest {

    @Test
    fun fixedTravelsWithEveryField() = Contract.assertRoundTrip(
        OffsetType.serializer(),
        OffsetType.Fixed(
            px = 4
        ),
        "type", "px"
    )

    @Test
    fun fractionTravelsWithEveryField() = Contract.assertRoundTrip(
        OffsetType.serializer(),
        OffsetType.Fraction(
            factor = 0.25f
        ),
        "type", "factor"
    )
}
