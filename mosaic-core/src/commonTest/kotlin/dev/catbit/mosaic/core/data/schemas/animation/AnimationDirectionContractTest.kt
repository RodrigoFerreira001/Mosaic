package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class AnimationDirectionContractTest {

    @Test
    fun animationDirectionTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<AnimationDirection>(),
        AnimationDirection.entries,
        AnimationDirection.Normal to "Normal",
        AnimationDirection.Reverse to "Reverse",
        AnimationDirection.Alternate to "Alternate"
    )
}
