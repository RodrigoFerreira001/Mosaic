package dev.catbit.mosaic.server.builder.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema.SlideInHorizontally
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema.SlideInVertically
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema.SlideOutHorizontally
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema.SlideOutVertically
import dev.catbit.mosaic.core.data.schemas.animation.OffsetType
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class TransitionHelperTest {

    private val spec = AnimationSpecSchema.Tween(durationMillis = 120, delayMillis = 30)

    private fun transition(enter: List<EnterTransitionSchema>, exit: List<ExitTransitionSchema>) =
        ContentTransitionSchema(enter = enter.toPersistentList(), exit = exit.toPersistentList())

    @Test
    fun theSlideInTransitionsEnterFromTheirSideAndDoNotAnimateTheOutgoingScreen() {
        val none = listOf(ExitTransitionSchema.None)
        assertEquals(transition(listOf(SlideInHorizontally(spec, OffsetType.NegativeFull)), none), slideInFromLeftTransition(spec))
        assertEquals(transition(listOf(SlideInHorizontally(spec, OffsetType.Full)), none), slideInFromRightTransition(spec))
        assertEquals(transition(listOf(SlideInVertically(spec, OffsetType.Full)), none), slideInFromBottomTransition(spec))
        assertEquals(transition(listOf(SlideInVertically(spec, OffsetType.NegativeFull)), none), slideInFromTopTransition(spec))
    }

    @Test
    fun theSlideOutTransitionsLeaveTowardTheirSideAndDoNotAnimateTheIncomingScreen() {
        val none = listOf(EnterTransitionSchema.None)
        assertEquals(transition(none, listOf(SlideOutHorizontally(spec, OffsetType.NegativeFull))), slideOutToLeftTransition(spec))
        assertEquals(transition(none, listOf(SlideOutHorizontally(spec, OffsetType.Full))), slideOutToRightTransition(spec))
        assertEquals(transition(none, listOf(SlideOutVertically(spec, OffsetType.NegativeFull))), slideOutToTopTransition(spec))
        assertEquals(transition(none, listOf(SlideOutVertically(spec, OffsetType.Full))), slideOutToBottomTransition(spec))
    }

    @Test
    fun thePairedTransitionsMoveBothScreens() {
        assertEquals(
            transition(listOf(SlideInHorizontally(spec, OffsetType.Full)), listOf(SlideOutHorizontally(spec, OffsetType.NegativeFull))),
            slideHorizontalTransition(spec)
        )
        assertEquals(
            transition(listOf(SlideInHorizontally(spec, OffsetType.NegativeFull)), listOf(SlideOutHorizontally(spec, OffsetType.Full))),
            slideHorizontalReverseTransition(spec)
        )
        assertEquals(
            transition(listOf(SlideInVertically(spec, OffsetType.Full)), listOf(SlideOutVertically(spec, OffsetType.NegativeFull))),
            slideVerticalTransition(spec)
        )
        assertEquals(
            transition(listOf(EnterTransitionSchema.FadeIn(spec)), listOf(ExitTransitionSchema.FadeOut(spec))),
            fadeTransition(spec)
        )
        assertEquals(
            transition(
                listOf(EnterTransitionSchema.FadeIn(spec), SlideInHorizontally(spec, OffsetType.Full)),
                listOf(ExitTransitionSchema.FadeOut(spec), SlideOutHorizontally(spec, OffsetType.NegativeFull))
            ),
            fadeAndSlideHorizontalTransition(spec)
        )
        assertEquals(
            transition(listOf(SlideInHorizontally(spec, OffsetType.Full)), listOf(ExitTransitionSchema.KeepUntilTransitionsFinished)),
            slideOverTransition(spec)
        )
    }

    @Test
    fun everyTransitionUsesA300msTweenWhenNoSpecIsGiven() {
        val tween = AnimationSpecSchema.Tween(durationMillis = 300, delayMillis = 0)
        assertEquals(
            listOf(
                slideInFromLeftTransition(tween), slideInFromRightTransition(tween), slideInFromBottomTransition(tween), slideInFromTopTransition(tween),
                slideOutToLeftTransition(tween), slideOutToRightTransition(tween), slideOutToTopTransition(tween), slideOutToBottomTransition(tween),
                slideHorizontalTransition(tween), slideVerticalTransition(tween), slideHorizontalReverseTransition(tween), fadeTransition(tween),
                fadeAndSlideHorizontalTransition(tween), slideOverTransition(tween)
            ),
            listOf(
                slideInFromLeftTransition(), slideInFromRightTransition(), slideInFromBottomTransition(), slideInFromTopTransition(),
                slideOutToLeftTransition(), slideOutToRightTransition(), slideOutToTopTransition(), slideOutToBottomTransition(),
                slideHorizontalTransition(), slideVerticalTransition(), slideHorizontalReverseTransition(), fadeTransition(),
                fadeAndSlideHorizontalTransition(), slideOverTransition()
            )
        )
    }

    @Test
    fun theDirectionHelpersReturnTheirDirection() {
        assertEquals(
            listOf<AnimationDirection>(AnimationDirection.Normal, AnimationDirection.Reverse, AnimationDirection.Alternate),
            listOf(normalDirection(), reverseDirection(), alternateDirection())
        )
    }
}
