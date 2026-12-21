package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class EnterTransitionSchemaContractTest {

    @Test
    fun fadeInTravelsWithEveryField() = Contract.assertRoundTrip(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.FadeIn(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.125f,
                stiffness = 0.25f
            ),
            initialAlpha = 0.375f
        ),
        "type", "animationSpec", "initialAlpha"
    )

    @Test
    fun fadeInFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.FadeIn(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            ),
            initialAlpha = 0.0f
        ),
        """{"type":"fadeIn"}"""
    )

    @Test
    fun slideInHorizontallyTravelsWithEveryField() = Contract.assertRoundTrip(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.SlideInHorizontally(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.5f,
                stiffness = 0.625f
            ),
            initialOffset = OffsetType.Fixed(
                px = 8
            )
        ),
        "type", "animationSpec", "initialOffset"
    )

    @Test
    fun slideInHorizontallyFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.SlideInHorizontally(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            ),
            initialOffset = OffsetType.Full
        ),
        """{"type":"slideInHorizontally"}"""
    )

    @Test
    fun slideInVerticallyTravelsWithEveryField() = Contract.assertRoundTrip(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.SlideInVertically(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.875f,
                stiffness = 0.125f
            ),
            initialOffset = OffsetType.Fixed(
                px = 2
            )
        ),
        "type", "animationSpec", "initialOffset"
    )

    @Test
    fun slideInVerticallyFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.SlideInVertically(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            ),
            initialOffset = OffsetType.Full
        ),
        """{"type":"slideInVertically"}"""
    )

    @Test
    fun scaleInTravelsWithEveryField() = Contract.assertRoundTrip(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.ScaleIn(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.375f,
                stiffness = 0.5f
            ),
            initialScale = 0.625f
        ),
        "type", "animationSpec", "initialScale"
    )

    @Test
    fun scaleInFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.ScaleIn(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            ),
            initialScale = 0.0f
        ),
        """{"type":"scaleIn"}"""
    )

    @Test
    fun expandInTravelsWithEveryField() = Contract.assertRoundTrip(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.ExpandIn(
            animationSpec = AnimationSpecSchema.Spring(
                dampingRatio = 0.75f,
                stiffness = 0.875f
            )
        ),
        "type", "animationSpec"
    )

    @Test
    fun expandInFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        EnterTransitionSchema.serializer(),
        EnterTransitionSchema.ExpandIn(
            animationSpec = AnimationSpecSchema.Tween(
                durationMillis = 300,
                delayMillis = 0,
                easing = EasingType.FAST_OUT_SLOW_IN
            )
        ),
        """{"type":"expandIn"}"""
    )
}
