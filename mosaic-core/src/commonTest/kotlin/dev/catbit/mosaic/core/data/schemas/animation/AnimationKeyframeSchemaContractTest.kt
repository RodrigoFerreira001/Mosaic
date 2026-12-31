package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class AnimationKeyframeSchemaContractTest {

    @Test
    fun animationKeyframeSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            AnimationKeyframeSchema(
                fraction = 0.5f,
                values = AnimatedValuesSchema(
                    alpha = 0.625f,
                    rotationX = 0.75f,
                    rotationY = 0.875f,
                    rotationZ = 0.125f,
                    scaleX = 0.25f,
                    scaleY = 0.375f,
                    translationX = 0.5f,
                    translationY = 0.625f
                )
            )
        }

        val wire = whenever { Contract.roundTrip(AnimationKeyframeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("fraction", "values"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
