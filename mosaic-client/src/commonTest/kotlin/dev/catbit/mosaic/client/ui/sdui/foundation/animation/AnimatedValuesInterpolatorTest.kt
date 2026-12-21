package dev.catbit.mosaic.client.ui.sdui.foundation.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AnimatedValuesInterpolatorTest {

    private val none = AnimatedValuesSchema()

    @Test
    fun aPropertyNoSetMentionsIsLeftUntouched() {
        val resolved = resolveTransform(none, none, null, 0.5f)

        assertNull(resolved.alpha)
        assertNull(resolved.rotationZ)
        assertNull(resolved.scaleX)
        assertNull(resolved.translationY)
    }

    @Test
    fun fromAndToInterpolateLinearly() {
        val resolved = resolveTransform(AnimatedValuesSchema(alpha = 0f), AnimatedValuesSchema(alpha = 1f), null, 0.25f)

        assertEquals(0.25f, resolved.alpha)
    }

    @Test
    fun aSideLeftOutTakesTheNeutralValue() {
        val onlyTo = resolveTransform(none, AnimatedValuesSchema(scaleX = 3f, alpha = 0f, rotationZ = 90f, translationX = 10f), null, 0.5f)
        val onlyFrom = resolveTransform(AnimatedValuesSchema(scaleY = 3f), none, null, 0.5f)

        assertEquals(2f, onlyTo.scaleX)
        assertEquals(0.5f, onlyTo.alpha)
        assertEquals(45f, onlyTo.rotationZ)
        assertEquals(5f, onlyTo.translationX)
        assertEquals(2f, onlyFrom.scaleY)
    }

    @Test
    fun aKeyframeBendsTheCurveAndAKeyframeIsReachedExactly() {
        val frames = listOf(AnimationKeyframeSchema(0.5f, AnimatedValuesSchema(scaleX = 1.5f)))
        val from = AnimatedValuesSchema(scaleX = 1f)
        val to = AnimatedValuesSchema(scaleX = 1f)

        assertEquals(1.5f, resolveTransform(from, to, frames, 0.5f).scaleX)
        assertEquals(1.25f, resolveTransform(from, to, frames, 0.25f).scaleX)
        assertEquals(1.25f, resolveTransform(from, to, frames, 0.75f).scaleX)
        assertEquals(1f, resolveTransform(from, to, frames, 1f).scaleX)
        assertEquals(1f, resolveTransform(from, to, frames, 0f).scaleX)
    }

    @Test
    fun keyframesAreAppliedInFractionOrderWhateverTheDeclarationOrder() {
        val frames = listOf(
            AnimationKeyframeSchema(0.7f, AnimatedValuesSchema(translationX = 0f)),
            AnimationKeyframeSchema(0.3f, AnimatedValuesSchema(translationX = 10f)),
        )
        val resolved = { p: Float -> resolveTransform(AnimatedValuesSchema(translationX = 0f), AnimatedValuesSchema(translationX = 0f), frames, p).translationX }

        assertEquals(10f, resolved(0.3f))
        assertEquals(0f, resolved(0.7f))
        assertEquals(5f, resolved(0.15f))
    }

    @Test
    fun keyframesOutsideTheOpenRangeAreIgnored() {
        val frames = listOf(
            AnimationKeyframeSchema(0f, AnimatedValuesSchema(alpha = 0.9f)),
            AnimationKeyframeSchema(1f, AnimatedValuesSchema(alpha = 0.9f)),
            AnimationKeyframeSchema(-0.5f, AnimatedValuesSchema(alpha = 0.9f)),
            AnimationKeyframeSchema(2f, AnimatedValuesSchema(alpha = 0.9f)),
        )

        val resolved = resolveTransform(AnimatedValuesSchema(alpha = 0f), AnimatedValuesSchema(alpha = 1f), frames, 0.5f)

        assertEquals(0.5f, resolved.alpha)
    }

    @Test
    fun aKeyframeThatLeavesAPropertyOutDoesNotConstrainIt() {
        val frames = listOf(AnimationKeyframeSchema(0.5f, AnimatedValuesSchema(scaleX = 2f)))
        val resolved = resolveTransform(
            AnimatedValuesSchema(alpha = 0f, scaleX = 1f),
            AnimatedValuesSchema(alpha = 1f, scaleX = 1f),
            frames,
            0.5f
        )

        assertEquals(0.5f, resolved.alpha)
        assertEquals(2f, resolved.scaleX)
    }

    @Test
    fun aKeyframeAloneAnimatesAPropertyAgainstItsNeutralValue() {
        val frames = listOf(AnimationKeyframeSchema(0.5f, AnimatedValuesSchema(translationY = 20f)))

        assertEquals(20f, resolveTransform(none, none, frames, 0.5f).translationY)
        assertEquals(10f, resolveTransform(none, none, frames, 0.25f).translationY)
    }

    @Test
    fun anOvershootingProgressExtrapolatesTheLastSegment() {
        val resolved = resolveTransform(AnimatedValuesSchema(rotationZ = 0f), AnimatedValuesSchema(rotationZ = 100f), null, 1.1f)
        val before = resolveTransform(AnimatedValuesSchema(rotationZ = 0f), AnimatedValuesSchema(rotationZ = 100f), null, -0.1f)

        assertEquals(110f, resolved.rotationZ!!, 0.001f)
        assertEquals(-10f, before.rotationZ!!, 0.001f)
    }
}
