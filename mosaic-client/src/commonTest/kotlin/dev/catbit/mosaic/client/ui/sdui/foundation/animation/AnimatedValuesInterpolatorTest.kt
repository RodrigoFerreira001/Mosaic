package dev.catbit.mosaic.client.ui.sdui.foundation.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AnimatedValuesInterpolatorTest {

    private val none = AnimatedValuesSchema()

    @Test
    fun aPropertyNoSetMentionsIsLeftUntouched() = testCase {
        val resolved = whenever { resolveTransform(none, none, null, 0.5f) }

        then {
            assertNull(resolved.alpha)
            assertNull(resolved.rotationZ)
            assertNull(resolved.scaleX)
            assertNull(resolved.translationY)
        }
    }

    @Test
    fun fromAndToInterpolateLinearly() = testCase {
        val resolved = whenever { resolveTransform(AnimatedValuesSchema(alpha = 0f), AnimatedValuesSchema(alpha = 1f), null, 0.25f) }

        then { assertEquals(0.25f, resolved.alpha) }
    }

    @Test
    fun aSideLeftOutTakesTheNeutralValue() = testCase {
        val onlyTo = given { resolveTransform(none, AnimatedValuesSchema(scaleX = 3f, alpha = 0f, rotationZ = 90f, translationX = 10f), null, 0.5f) }

        val onlyFrom = whenever { resolveTransform(AnimatedValuesSchema(scaleY = 3f), none, null, 0.5f) }

        then {
            assertEquals(2f, onlyTo.scaleX)
            assertEquals(0.5f, onlyTo.alpha)
            assertEquals(45f, onlyTo.rotationZ)
            assertEquals(5f, onlyTo.translationX)
            assertEquals(2f, onlyFrom.scaleY)
        }
    }

    @Test
    fun aKeyframeBendsTheCurveAndAKeyframeIsReachedExactly() = testCase {
        val frames = given { listOf(AnimationKeyframeSchema(0.5f, AnimatedValuesSchema(scaleX = 1.5f))) }
        val from = given { AnimatedValuesSchema(scaleX = 1f) }
        val to = given { AnimatedValuesSchema(scaleX = 1f) }

        val results = whenever {
            listOf(
                resolveTransform(from, to, frames, 0.5f).scaleX,
                resolveTransform(from, to, frames, 0.25f).scaleX,
                resolveTransform(from, to, frames, 0.75f).scaleX,
                resolveTransform(from, to, frames, 1f).scaleX,
                resolveTransform(from, to, frames, 0f).scaleX
            )
        }

        then { assertEquals(listOf(1.5f, 1.25f, 1.25f, 1f, 1f), results) }
    }

    @Test
    fun keyframesAreAppliedInFractionOrderWhateverTheDeclarationOrder() = testCase {
        val frames = given {
            listOf(
                AnimationKeyframeSchema(0.7f, AnimatedValuesSchema(translationX = 0f)),
                AnimationKeyframeSchema(0.3f, AnimatedValuesSchema(translationX = 10f)),
            )
        }

        val resolved = given {
            { p: Float -> resolveTransform(AnimatedValuesSchema(translationX = 0f), AnimatedValuesSchema(translationX = 0f), frames, p).translationX }
        }

        val results = whenever { listOf(resolved(0.3f), resolved(0.7f), resolved(0.15f)) }

        then { assertEquals(listOf(10f, 0f, 5f), results) }
    }

    @Test
    fun keyframesOutsideTheOpenRangeAreIgnored() = testCase {
        val frames = given {
            listOf(
                AnimationKeyframeSchema(0f, AnimatedValuesSchema(alpha = 0.9f)),
                AnimationKeyframeSchema(1f, AnimatedValuesSchema(alpha = 0.9f)),
                AnimationKeyframeSchema(-0.5f, AnimatedValuesSchema(alpha = 0.9f)),
                AnimationKeyframeSchema(2f, AnimatedValuesSchema(alpha = 0.9f)),
            )
        }

        val resolved = whenever { resolveTransform(AnimatedValuesSchema(alpha = 0f), AnimatedValuesSchema(alpha = 1f), frames, 0.5f) }

        then { assertEquals(0.5f, resolved.alpha) }
    }

    @Test
    fun aKeyframeThatLeavesAPropertyOutDoesNotConstrainIt() = testCase {
        val frames = given { listOf(AnimationKeyframeSchema(0.5f, AnimatedValuesSchema(scaleX = 2f))) }

        val resolved = whenever {
            resolveTransform(
                AnimatedValuesSchema(alpha = 0f, scaleX = 1f),
                AnimatedValuesSchema(alpha = 1f, scaleX = 1f),
                frames,
                0.5f
            )
        }

        then {
            assertEquals(0.5f, resolved.alpha)
            assertEquals(2f, resolved.scaleX)
        }
    }

    @Test
    fun aKeyframeAloneAnimatesAPropertyAgainstItsNeutralValue() = testCase {
        val frames = given { listOf(AnimationKeyframeSchema(0.5f, AnimatedValuesSchema(translationY = 20f))) }

        val results = whenever { listOf(resolveTransform(none, none, frames, 0.5f).translationY, resolveTransform(none, none, frames, 0.25f).translationY) }

        then { assertEquals(listOf(20f, 10f), results) }
    }

    @Test
    fun anOvershootingProgressExtrapolatesTheLastSegment() = testCase {
        val resolved = given { resolveTransform(AnimatedValuesSchema(rotationZ = 0f), AnimatedValuesSchema(rotationZ = 100f), null, 1.1f) }

        val before = whenever { resolveTransform(AnimatedValuesSchema(rotationZ = 0f), AnimatedValuesSchema(rotationZ = 100f), null, -0.1f) }

        then {
            assertEquals(110f, resolved.rotationZ!!, 0.001f)
            assertEquals(-10f, before.rotationZ!!, 0.001f)
        }
    }
}
