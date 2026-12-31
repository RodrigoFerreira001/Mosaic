package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class AnimatedValuesSchemaContractTest {

    @Test
    fun animatedValuesSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            AnimatedValuesSchema(
                alpha = 0.25f,
                rotationX = 0.375f,
                rotationY = 0.5f,
                rotationZ = 0.625f,
                scaleX = 0.75f,
                scaleY = 0.875f,
                translationX = 0.125f,
                translationY = 0.25f
            )
        }

        val wire = whenever { Contract.roundTrip(AnimatedValuesSchema.serializer(), schema) }

        then {
            assertEquals(setOf("alpha", "rotationX", "rotationY", "rotationZ", "scaleX", "scaleY", "translationX", "translationY"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun animatedValuesSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(AnimatedValuesSchema.serializer(), payload) }

        then {
            assertEquals(
                AnimatedValuesSchema(
                    alpha = null,
                    rotationX = null,
                    rotationY = null,
                    rotationZ = null,
                    scaleX = null,
                    scaleY = null,
                    translationX = null,
                    translationY = null
                ),
                decoded
            )
        }
    }
}
