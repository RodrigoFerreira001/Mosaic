package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class AnimationDirectionContractTest {

    @Test
    fun animationDirectionTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<AnimationDirection>(), AnimationDirection.entries) }

        then {
            assertEquals(
                mapOf(
                    AnimationDirection.Normal to "Normal",
                    AnimationDirection.Reverse to "Reverse",
                    AnimationDirection.Alternate to "Alternate"
                ),
                wire.names
            )
            assertEquals(AnimationDirection.entries, wire.decoded)
        }
    }
}
