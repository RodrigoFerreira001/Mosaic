package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class EasingTypeContractTest {

    @Test
    fun easingTypeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<EasingType>(), EasingType.entries) }

        then {
            assertEquals(
                mapOf(
                    EasingType.LINEAR to "LINEAR",
                    EasingType.EASE_IN to "EASE_IN",
                    EasingType.EASE_OUT to "EASE_OUT",
                    EasingType.EASE_IN_OUT to "EASE_IN_OUT",
                    EasingType.FAST_OUT_SLOW_IN to "FAST_OUT_SLOW_IN",
                    EasingType.FAST_OUT_LINEAR_IN to "FAST_OUT_LINEAR_IN",
                    EasingType.LINEAR_OUT_SLOW_IN to "LINEAR_OUT_SLOW_IN"
                ),
                wire.names
            )
            assertEquals(EasingType.entries, wire.decoded)
        }
    }
}
