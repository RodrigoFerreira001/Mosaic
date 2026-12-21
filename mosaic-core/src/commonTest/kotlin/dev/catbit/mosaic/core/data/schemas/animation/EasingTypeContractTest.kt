package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class EasingTypeContractTest {

    @Test
    fun easingTypeTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<EasingType>(),
        EasingType.entries,
        EasingType.LINEAR to "LINEAR",
        EasingType.EASE_IN to "EASE_IN",
        EasingType.EASE_OUT to "EASE_OUT",
        EasingType.EASE_IN_OUT to "EASE_IN_OUT",
        EasingType.FAST_OUT_SLOW_IN to "FAST_OUT_SLOW_IN",
        EasingType.FAST_OUT_LINEAR_IN to "FAST_OUT_LINEAR_IN",
        EasingType.LINEAR_OUT_SLOW_IN to "LINEAR_OUT_SLOW_IN"
    )
}
