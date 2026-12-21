package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class AnimationSpecSchemaContractTest {

    @Test
    fun tweenTravelsWithEveryField() = Contract.assertRoundTrip(
        AnimationSpecSchema.serializer(),
        AnimationSpecSchema.Tween(
            durationMillis = 3,
            delayMillis = 4,
            easing = EasingType.LINEAR_OUT_SLOW_IN
        ),
        "type", "durationMillis", "delayMillis", "easing"
    )

    @Test
    fun tweenFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        AnimationSpecSchema.serializer(),
        AnimationSpecSchema.Tween(
            durationMillis = 300,
            delayMillis = 0,
            easing = EasingType.FAST_OUT_SLOW_IN
        ),
        """{"type":"tween"}"""
    )

    @Test
    fun springTravelsWithEveryField() = Contract.assertRoundTrip(
        AnimationSpecSchema.serializer(),
        AnimationSpecSchema.Spring(
            dampingRatio = 0.125f,
            stiffness = 0.25f
        ),
        "type", "dampingRatio", "stiffness"
    )

    @Test
    fun springFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        AnimationSpecSchema.serializer(),
        AnimationSpecSchema.Spring(
            dampingRatio = 1.0f,
            stiffness = 1500.0f
        ),
        """{"type":"spring"}"""
    )
}
