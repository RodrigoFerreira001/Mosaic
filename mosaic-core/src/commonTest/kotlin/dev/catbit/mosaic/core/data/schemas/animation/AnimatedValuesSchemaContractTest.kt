package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class AnimatedValuesSchemaContractTest {

    @Test
    fun animatedValuesSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        AnimatedValuesSchema.serializer(),
        AnimatedValuesSchema(
            alpha = 0.25f,
            rotationX = 0.375f,
            rotationY = 0.5f,
            rotationZ = 0.625f,
            scaleX = 0.75f,
            scaleY = 0.875f,
            translationX = 0.125f,
            translationY = 0.25f
        ),
        "alpha", "rotationX", "rotationY", "rotationZ", "scaleX", "scaleY", "translationX", "translationY"
    )

    @Test
    fun animatedValuesSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        AnimatedValuesSchema.serializer(),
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
        """{}"""
    )
}
