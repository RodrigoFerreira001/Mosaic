package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ExitTransitionSchemaContractTest {

    @Test
    fun fadeOutTravelsWithEveryField() = testCase {
        val schema = given {
            ExitTransitionSchema.FadeOut(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.125f,
                    stiffness = 0.25f
                ),
                targetAlpha = 0.375f
            )
        }

        val wire = whenever { Contract.roundTrip(ExitTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec", "targetAlpha"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun fadeOutFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"fadeOut"}""" }

        val decoded = whenever { Contract.decode(ExitTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                ExitTransitionSchema.FadeOut(
                    animationSpec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    ),
                    targetAlpha = 0.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun slideOutHorizontallyTravelsWithEveryField() = testCase {
        val schema = given {
            ExitTransitionSchema.SlideOutHorizontally(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.5f,
                    stiffness = 0.625f
                ),
                targetOffset = OffsetType.Fixed(
                    px = 4
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ExitTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec", "targetOffset"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun slideOutHorizontallyFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"slideOutHorizontally"}""" }

        val decoded = whenever { Contract.decode(ExitTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                ExitTransitionSchema.SlideOutHorizontally(
                    animationSpec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    ),
                    targetOffset = OffsetType.NegativeFull
                ),
                decoded
            )
        }
    }

    @Test
    fun slideOutVerticallyTravelsWithEveryField() = testCase {
        val schema = given {
            ExitTransitionSchema.SlideOutVertically(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.875f,
                    stiffness = 0.125f
                ),
                targetOffset = OffsetType.Fixed(
                    px = 7
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ExitTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec", "targetOffset"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun slideOutVerticallyFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"slideOutVertically"}""" }

        val decoded = whenever { Contract.decode(ExitTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                ExitTransitionSchema.SlideOutVertically(
                    animationSpec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    ),
                    targetOffset = OffsetType.NegativeFull
                ),
                decoded
            )
        }
    }

    @Test
    fun scaleOutTravelsWithEveryField() = testCase {
        val schema = given {
            ExitTransitionSchema.ScaleOut(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.375f,
                    stiffness = 0.5f
                ),
                targetScale = 0.625f
            )
        }

        val wire = whenever { Contract.roundTrip(ExitTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec", "targetScale"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun scaleOutFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"scaleOut"}""" }

        val decoded = whenever { Contract.decode(ExitTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                ExitTransitionSchema.ScaleOut(
                    animationSpec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    ),
                    targetScale = 0.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun shrinkOutTravelsWithEveryField() = testCase {
        val schema = given {
            ExitTransitionSchema.ShrinkOut(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.75f,
                    stiffness = 0.875f
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ExitTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun shrinkOutFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"shrinkOut"}""" }

        val decoded = whenever { Contract.decode(ExitTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                ExitTransitionSchema.ShrinkOut(
                    animationSpec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    )
                ),
                decoded
            )
        }
    }
}
