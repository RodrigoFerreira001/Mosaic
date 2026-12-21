package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ExitTransitionSchemaContractTest {

    @Test
    fun fadeOutTravelsWithEveryField() = Contract.assertRoundTrip(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.FadeOut(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.125f,
                stiffness = 0.25f
            ),
            targetAlpha = 0.375f
        ),
        "type", "animationSpec", "targetAlpha"
    )

    @Test
    fun fadeOutFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.FadeOut(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            ),
            targetAlpha = 0.0f
        ),
        """{"type":"fadeOut"}"""
    )

    @Test
    fun slideOutHorizontallyTravelsWithEveryField() = Contract.assertRoundTrip(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.SlideOutHorizontally(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.5f,
                stiffness = 0.625f
            ),
            targetOffset = OffsetType.Fixed(
                px = 4
            )
        ),
        "type", "animationSpec", "targetOffset"
    )

    @Test
    fun slideOutHorizontallyFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.SlideOutHorizontally(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            ),
            targetOffset = OffsetType.NegativeFull
        ),
        """{"type":"slideOutHorizontally"}"""
    )

    @Test
    fun slideOutVerticallyTravelsWithEveryField() = Contract.assertRoundTrip(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.SlideOutVertically(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.875f,
                stiffness = 0.125f
            ),
            targetOffset = OffsetType.Fixed(
                px = 7
            )
        ),
        "type", "animationSpec", "targetOffset"
    )

    @Test
    fun slideOutVerticallyFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.SlideOutVertically(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            ),
            targetOffset = OffsetType.NegativeFull
        ),
        """{"type":"slideOutVertically"}"""
    )

    @Test
    fun scaleOutTravelsWithEveryField() = Contract.assertRoundTrip(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.ScaleOut(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.375f,
                stiffness = 0.5f
            ),
            targetScale = 0.625f
        ),
        "type", "animationSpec", "targetScale"
    )

    @Test
    fun scaleOutFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.ScaleOut(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            ),
            targetScale = 0.0f
        ),
        """{"type":"scaleOut"}"""
    )

    @Test
    fun shrinkOutTravelsWithEveryField() = Contract.assertRoundTrip(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.ShrinkOut(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.75f,
                stiffness = 0.875f
            )
        ),
        "type", "animationSpec"
    )

    @Test
    fun shrinkOutFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ExitTransitionSchema.serializer(),
        ExitTransitionSchema.ShrinkOut(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            )
        ),
        """{"type":"shrinkOut"}"""
    )
}
