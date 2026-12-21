package dev.catbit.mosaic.client.extensions

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class AnimationTransitionVariantsTest {

    @Test
    fun everyNewEnterVariantProducesARealTransition() {
        listOf(
            EnterTransitionSchema.ScaleIn(),
            EnterTransitionSchema.ScaleIn(AnimationSpecSchema.Spring(), 0.5f),
            EnterTransitionSchema.ExpandIn(),
            EnterTransitionSchema.ExpandIn(AnimationSpecSchema.Spring()),
        ).forEach { assertNotEquals(EnterTransition.None, it.toEnterTransition(), it.toString()) }
    }

    @Test
    fun everyNewExitVariantProducesARealTransition() {
        listOf(
            ExitTransitionSchema.ScaleOut(),
            ExitTransitionSchema.ScaleOut(AnimationSpecSchema.Spring(), 0.5f),
            ExitTransitionSchema.ShrinkOut(),
            ExitTransitionSchema.ShrinkOut(AnimationSpecSchema.Spring()),
        ).forEach { assertNotEquals(ExitTransition.None, it.toExitTransition(), it.toString()) }
    }

    @Test
    fun theNoneVariantsAndTheEmptyListsStillResolveToNone() {
        assertEquals(EnterTransition.None, EnterTransitionSchema.None.toEnterTransition())
        assertEquals(ExitTransition.None, ExitTransitionSchema.None.toExitTransition())
        assertEquals(EnterTransition.None, emptyList<EnterTransitionSchema>().toCombinedEnterTransition())
        assertEquals(ExitTransition.None, emptyList<ExitTransitionSchema>().toCombinedExitTransition())
    }

    @Test
    fun theNewVariantsCombineWithTheExistingOnes() {
        val combined = listOf(EnterTransitionSchema.FadeIn(), EnterTransitionSchema.ScaleIn()).toCombinedEnterTransition()

        assertNotEquals(EnterTransitionSchema.FadeIn().toEnterTransition(), combined)
    }
}
