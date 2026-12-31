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
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class TransitionHelperTest {

    private val spec = AnimationSpecSchema.Tween(durationMillis = 120, delayMillis = 30)

    private fun transition(enter: List<EnterTransitionSchema>, exit: List<ExitTransitionSchema>) =
        ContentTransitionSchema(enter = enter.toPersistentList(), exit = exit.toPersistentList())

    @Test
    fun theSlideInTransitionsEnterFromTheirSideAndDoNotAnimateTheOutgoingScreen() = testCase {
        val none = given { listOf(ExitTransitionSchema.None) }

        val results = whenever {
            listOf(
                slideInFromLeftTransition(spec),
                slideInFromRightTransition(spec),
                slideInFromBottomTransition(spec),
                slideInFromTopTransition(spec)
            )
        }

        then {
            assertEquals(
                listOf(
                    transition(listOf(SlideInHorizontally(spec, OffsetType.NegativeFull)), none),
                    transition(listOf(SlideInHorizontally(spec, OffsetType.Full)), none),
                    transition(listOf(SlideInVertically(spec, OffsetType.Full)), none),
                    transition(listOf(SlideInVertically(spec, OffsetType.NegativeFull)), none)
                ),
                results
            )
        }
    }

    @Test
    fun theSlideOutTransitionsLeaveTowardTheirSideAndDoNotAnimateTheIncomingScreen() = testCase {
        val none = given { listOf(EnterTransitionSchema.None) }

        val results = whenever {
            listOf(
                slideOutToLeftTransition(spec),
                slideOutToRightTransition(spec),
                slideOutToTopTransition(spec),
                slideOutToBottomTransition(spec)
            )
        }

        then {
            assertEquals(
                listOf(
                    transition(none, listOf(SlideOutHorizontally(spec, OffsetType.NegativeFull))),
                    transition(none, listOf(SlideOutHorizontally(spec, OffsetType.Full))),
                    transition(none, listOf(SlideOutVertically(spec, OffsetType.NegativeFull))),
                    transition(none, listOf(SlideOutVertically(spec, OffsetType.Full)))
                ),
                results
            )
        }
    }

    @Test
    fun thePairedTransitionsMoveBothScreens() = testCase {
        val results = whenever {
            listOf(
                slideHorizontalTransition(spec),
                slideHorizontalReverseTransition(spec),
                slideVerticalTransition(spec),
                fadeTransition(spec),
                fadeAndSlideHorizontalTransition(spec),
                slideOverTransition(spec)
            )
        }

        then {
            assertEquals(
                listOf(
                    transition(listOf(SlideInHorizontally(spec, OffsetType.Full)), listOf(SlideOutHorizontally(spec, OffsetType.NegativeFull))),
                    transition(listOf(SlideInHorizontally(spec, OffsetType.NegativeFull)), listOf(SlideOutHorizontally(spec, OffsetType.Full))),
                    transition(listOf(SlideInVertically(spec, OffsetType.Full)), listOf(SlideOutVertically(spec, OffsetType.NegativeFull))),
                    transition(listOf(EnterTransitionSchema.FadeIn(spec)), listOf(ExitTransitionSchema.FadeOut(spec))),
                    transition(
                            listOf(EnterTransitionSchema.FadeIn(spec), SlideInHorizontally(spec, OffsetType.Full)),
                            listOf(ExitTransitionSchema.FadeOut(spec), SlideOutHorizontally(spec, OffsetType.NegativeFull))
                        ),
                    transition(listOf(SlideInHorizontally(spec, OffsetType.Full)), listOf(ExitTransitionSchema.KeepUntilTransitionsFinished))
                ),
                results
            )
        }
    }

    @Test
    fun everyTransitionUsesA300msTweenWhenNoSpecIsGiven() = testCase {
        val tween = given { AnimationSpecSchema.Tween(durationMillis = 300, delayMillis = 0) }

        val result = whenever {
            listOf(
                    slideInFromLeftTransition(), slideInFromRightTransition(), slideInFromBottomTransition(), slideInFromTopTransition(),
                    slideOutToLeftTransition(), slideOutToRightTransition(), slideOutToTopTransition(), slideOutToBottomTransition(),
                    slideHorizontalTransition(), slideVerticalTransition(), slideHorizontalReverseTransition(), fadeTransition(),
                    fadeAndSlideHorizontalTransition(), slideOverTransition()
                )
        }

        then {
            assertEquals(listOf(
                    slideInFromLeftTransition(tween), slideInFromRightTransition(tween), slideInFromBottomTransition(tween), slideInFromTopTransition(tween),
                    slideOutToLeftTransition(tween), slideOutToRightTransition(tween), slideOutToTopTransition(tween), slideOutToBottomTransition(tween),
                    slideHorizontalTransition(tween), slideVerticalTransition(tween), slideHorizontalReverseTransition(tween), fadeTransition(tween),
                    fadeAndSlideHorizontalTransition(tween), slideOverTransition(tween)
                ), result)
        }
    }

    @Test
    fun theDirectionHelpersReturnTheirDirection() = testCase {
        val result = whenever { listOf(normalDirection(), reverseDirection(), alternateDirection()) }

        then {
            assertEquals(listOf<AnimationDirection>(AnimationDirection.Normal, AnimationDirection.Reverse, AnimationDirection.Alternate), result)
        }
    }
}
