package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class AnimationIterationsContractTest {

    @Test
    fun finiteTravelsWithEveryField() = Contract.assertRoundTrip(
        AnimationIterations.serializer(),
        AnimationIterations.Finite(
            count = 2
        ),
        "type", "count"
    )

    @Test
    fun finiteFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        AnimationIterations.serializer(),
        AnimationIterations.Finite(
            count = 1
        ),
        """{"type":"finite"}"""
    )
}
