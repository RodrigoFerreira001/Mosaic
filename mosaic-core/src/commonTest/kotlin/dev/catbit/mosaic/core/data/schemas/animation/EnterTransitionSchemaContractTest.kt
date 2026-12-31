package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class EnterTransitionSchemaContractTest {

    @Test
    fun fadeInTravelsWithEveryField() = testCase {
        val schema = given {
            EnterTransitionSchema.FadeIn(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.125f,
                    stiffness = 0.25f
                ),
                initialAlpha = 0.375f
            )
        }

        val wire = whenever { Contract.roundTrip(EnterTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec", "initialAlpha"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun fadeInFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"fadeIn"}""" }

        val decoded = whenever { Contract.decode(EnterTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                EnterTransitionSchema.FadeIn(
                    animationSpec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    ),
                    initialAlpha = 0.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun slideInHorizontallyTravelsWithEveryField() = testCase {
        val schema = given {
            EnterTransitionSchema.SlideInHorizontally(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.5f,
                    stiffness = 0.625f
                ),
                initialOffset = OffsetType.Fixed(
                    px = 8
                )
            )
        }

        val wire = whenever { Contract.roundTrip(EnterTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec", "initialOffset"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun slideInHorizontallyFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"slideInHorizontally"}""" }

        val decoded = whenever { Contract.decode(EnterTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                EnterTransitionSchema.SlideInHorizontally(
                    animationSpec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    ),
                    initialOffset = OffsetType.Full
                ),
                decoded
            )
        }
    }

    @Test
    fun slideInVerticallyTravelsWithEveryField() = testCase {
        val schema = given {
            EnterTransitionSchema.SlideInVertically(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.875f,
                    stiffness = 0.125f
                ),
                initialOffset = OffsetType.Fixed(
                    px = 2
                )
            )
        }

        val wire = whenever { Contract.roundTrip(EnterTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec", "initialOffset"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun slideInVerticallyFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"slideInVertically"}""" }

        val decoded = whenever { Contract.decode(EnterTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                EnterTransitionSchema.SlideInVertically(
                    animationSpec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    ),
                    initialOffset = OffsetType.Full
                ),
                decoded
            )
        }
    }

    @Test
    fun scaleInTravelsWithEveryField() = testCase {
        val schema = given {
            EnterTransitionSchema.ScaleIn(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.375f,
                    stiffness = 0.5f
                ),
                initialScale = 0.625f
            )
        }

        val wire = whenever { Contract.roundTrip(EnterTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec", "initialScale"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun scaleInFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"scaleIn"}""" }

        val decoded = whenever { Contract.decode(EnterTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                EnterTransitionSchema.ScaleIn(
                    animationSpec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    ),
                    initialScale = 0.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun expandInTravelsWithEveryField() = testCase {
        val schema = given {
            EnterTransitionSchema.ExpandIn(
                animationSpec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.75f,
                    stiffness = 0.875f
                )
            )
        }

        val wire = whenever { Contract.roundTrip(EnterTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "animationSpec"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expandInFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"expandIn"}""" }

        val decoded = whenever { Contract.decode(EnterTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                EnterTransitionSchema.ExpandIn(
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
