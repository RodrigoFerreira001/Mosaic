package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class AnimationIterationsContractTest {

    @Test
    fun finiteTravelsWithEveryField() = testCase {
        val schema = given {
            AnimationIterations.Finite(
                count = 2
            )
        }

        val wire = whenever { Contract.roundTrip(AnimationIterations.serializer(), schema) }

        then {
            assertEquals(setOf("type", "count"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun finiteFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"finite"}""" }

        val decoded = whenever { Contract.decode(AnimationIterations.serializer(), payload) }

        then {
            assertEquals(
                AnimationIterations.Finite(
                    count = 1
                ),
                decoded
            )
        }
    }
}
