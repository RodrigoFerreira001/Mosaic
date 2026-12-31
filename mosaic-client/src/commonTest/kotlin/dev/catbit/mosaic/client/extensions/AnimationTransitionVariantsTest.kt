package dev.catbit.mosaic.client.extensions

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class AnimationTransitionVariantsTest {

    @Test
    fun everyNewEnterVariantProducesARealTransition() = testCase {
        val variants = given {
            listOf(
                EnterTransitionSchema.ScaleIn(),
                EnterTransitionSchema.ScaleIn(AnimationSpecSchema.Spring(), 0.5f),
                EnterTransitionSchema.ExpandIn(),
                EnterTransitionSchema.ExpandIn(AnimationSpecSchema.Spring())
            )
        }

        forEachCase(variants) { variant ->
            val transition = whenever { variant.toEnterTransition() }

            then { assertNotEquals(EnterTransition.None, transition) }
        }
    }

    @Test
    fun everyNewExitVariantProducesARealTransition() = testCase {
        val variants = given {
            listOf(
                ExitTransitionSchema.ScaleOut(),
                ExitTransitionSchema.ScaleOut(AnimationSpecSchema.Spring(), 0.5f),
                ExitTransitionSchema.ShrinkOut(),
                ExitTransitionSchema.ShrinkOut(AnimationSpecSchema.Spring())
            )
        }

        forEachCase(variants) { variant ->
            val transition = whenever { variant.toExitTransition() }

            then { assertNotEquals(ExitTransition.None, transition) }
        }
    }

    @Test
    fun theNoneVariantsAndTheEmptyListsStillResolveToNone() = testCase {
        val (enter, exit) = whenever {
            listOf(EnterTransitionSchema.None.toEnterTransition(), emptyList<EnterTransitionSchema>().toCombinedEnterTransition()) to
                listOf(ExitTransitionSchema.None.toExitTransition(), emptyList<ExitTransitionSchema>().toCombinedExitTransition())
        }

        then {
            assertEquals(listOf(EnterTransition.None, EnterTransition.None), enter)
            assertEquals(listOf(ExitTransition.None, ExitTransition.None), exit)
        }
    }

    @Test
    fun theNewVariantsCombineWithTheExistingOnes() = testCase {
        val combined = whenever { listOf(EnterTransitionSchema.FadeIn(), EnterTransitionSchema.ScaleIn()).toCombinedEnterTransition() }

        then { assertNotEquals(EnterTransitionSchema.FadeIn().toEnterTransition(), combined) }
    }
}
