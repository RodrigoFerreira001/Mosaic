package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class AnimationSpecSchemaContractTest {

    @Test
    fun tweenTravelsWithEveryField() = testCase {
        val schema = given {
            AnimationSpecSchema.Tween(
                durationMillis = 3,
                delayMillis = 4,
                easing = EasingType.LINEAR_OUT_SLOW_IN
            )
        }

        val wire = whenever { Contract.roundTrip(AnimationSpecSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "durationMillis", "delayMillis", "easing"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun tweenFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"tween"}""" }

        val decoded = whenever { Contract.decode(AnimationSpecSchema.serializer(), payload) }

        then {
            assertEquals(
                AnimationSpecSchema.Tween(
                    durationMillis = 300,
                    delayMillis = 0,
                    easing = EasingType.FAST_OUT_SLOW_IN
                ),
                decoded
            )
        }
    }

    @Test
    fun springTravelsWithEveryField() = testCase {
        val schema = given {
            AnimationSpecSchema.Spring(
                dampingRatio = 0.125f,
                stiffness = 0.25f
            )
        }

        val wire = whenever { Contract.roundTrip(AnimationSpecSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "dampingRatio", "stiffness"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun springFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"spring"}""" }

        val decoded = whenever { Contract.decode(AnimationSpecSchema.serializer(), payload) }

        then {
            assertEquals(
                AnimationSpecSchema.Spring(
                    dampingRatio = 1.0f,
                    stiffness = 1500.0f
                ),
                decoded
            )
        }
    }
}
