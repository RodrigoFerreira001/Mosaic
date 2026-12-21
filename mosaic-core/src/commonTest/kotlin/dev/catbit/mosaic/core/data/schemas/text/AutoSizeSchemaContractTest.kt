package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class AutoSizeSchemaContractTest {

    @Test
    fun stepBasedTravelsWithEveryField() = Contract.assertRoundTrip(
        AutoSizeSchema.serializer(),
        AutoSizeSchema.StepBased(
            minFontSize = 0.875f,
            maxFontSize = 0.125f,
            stepSize = 0.25f
        ),
        "type", "minFontSize", "maxFontSize", "stepSize"
    )
}
