package dev.catbit.mosaic.core.data.schemas.event.events.image

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class CompressionSchemeContractTest {

    @Test
    fun byQualityTravelsWithEveryField() = Contract.assertRoundTrip(
        CompressionScheme.serializer(),
        CompressionScheme.ByQuality(
            qualityPercent = 0.5f
        ),
        "type", "qualityPercent"
    )

    @Test
    fun byTargetSizeTravelsWithEveryField() = Contract.assertRoundTrip(
        CompressionScheme.serializer(),
        CompressionScheme.ByTargetSize(
            targetSizeKb = 5
        ),
        "type", "targetSizeKb"
    )
}
