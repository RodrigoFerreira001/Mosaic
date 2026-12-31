package dev.catbit.mosaic.server.builder.tile.builders.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PauseAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PlayAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.ResumeAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.SeekAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.StopAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedContentTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedTransformTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedVisibilityTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import dev.catbit.mosaic.server.builder.animation.animatedValues
import dev.catbit.mosaic.server.builder.animation.animationKeyframe
import dev.catbit.mosaic.server.builder.animation.alternateDirection
import dev.catbit.mosaic.server.builder.animation.fadeThrough
import dev.catbit.mosaic.server.builder.animation.finiteIterations
import dev.catbit.mosaic.server.builder.animation.infiniteIterations
import dev.catbit.mosaic.server.builder.animation.pulse
import dev.catbit.mosaic.server.builder.animation.shake
import dev.catbit.mosaic.server.builder.animation.spin
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.animation.PauseAnimation
import dev.catbit.mosaic.server.builder.event.builders.animation.PlayAnimation
import dev.catbit.mosaic.server.builder.event.builders.animation.ResumeAnimation
import dev.catbit.mosaic.server.builder.event.builders.animation.SeekAnimation
import dev.catbit.mosaic.server.builder.event.builders.animation.StopAnimation
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AnimationBuildersTest {

    private inline fun <reified T> buildTile(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    private inline fun <reified T> buildEvent(block: EventSchemaBuilderScope.() -> Unit) =
        EventSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun anUntouchedTransformUsesTheDocumentedDefaults() = testCase {
        val t = whenever { buildTile<AnimatedTransformTileSchema> { AnimatedTransform(id = "t") { SimpleText(text = "x") } } }

        then {
            assertEquals("t", t.id)
            assertEquals(AnimationIterations.Finite(1), t.iterations)
            assertEquals(AnimationDirection.Normal, t.direction)
            assertEquals(AnimationSpecSchema.Tween(), t.spec)
            assertEquals(0, t.delayMillis)
            assertEquals(false, t.autoPlay)
            assertEquals(0.5f, t.transformOriginX)
            assertEquals(0.5f, t.transformOriginY)
            assertNull(t.keyframes)
            assertEquals(1, t.tiles.size)
            assertTrue(t.tiles.single() is SimpleTextTileSchema)
        }
    }

    @Test
    fun everyTransformParameterReachesTheSchema() = testCase {
        val t = whenever {
            buildTile<AnimatedTransformTileSchema> {
                AnimatedTransform(
                    from = animatedValues(alpha = 0f, translationY = -8f),
                    to = animatedValues(alpha = 1f, translationY = 0f, rotationZ = 90f),
                    keyframes = listOf(animationKeyframe(0.5f, animatedValues(scaleX = 1.5f))),
                    spec = AnimationSpecSchema.Spring(0.5f, 400f),
                    iterations = infiniteIterations(),
                    direction = alternateDirection(),
                    delayMillis = 200,
                    autoPlay = true,
                    transformOriginX = 0f,
                    transformOriginY = 1f,
                ) { }
            }
        }

        then {
            assertEquals(animatedValues(alpha = 0f, translationY = -8f), t.from)
            assertEquals(animatedValues(alpha = 1f, translationY = 0f, rotationZ = 90f), t.to)
            assertEquals(1, t.keyframes?.size)
            assertEquals(AnimationSpecSchema.Spring(0.5f, 400f), t.spec)
            assertEquals(AnimationIterations.Infinite, t.iterations)
            assertEquals(AnimationDirection.Alternate, t.direction)
            assertEquals(200, t.delayMillis)
            assertEquals(true, t.autoPlay)
            assertEquals(0f, t.transformOriginX)
            assertEquals(1f, t.transformOriginY)
        }
    }

    @Test
    fun thePresetsFillTheAnimationParameters() = testCase {
        val pulse = given { buildTile<AnimatedTransformTileSchema> { AnimatedTransform(preset = pulse(maxScale = 1.3f)) { } } }
        val spin = given { buildTile<AnimatedTransformTileSchema> { AnimatedTransform(preset = spin(clockwise = false), autoPlay = true) { } } }

        val shake = whenever { buildTile<AnimatedTransformTileSchema> { AnimatedTransform(preset = shake(distance = 6f)) { } } }

        then {
            assertEquals(1.3f, pulse.to.scaleX)
            assertEquals(AnimationIterations.Infinite, pulse.iterations)
            assertEquals(AnimationDirection.Alternate, pulse.direction)
            assertEquals(AnimationSpecSchema.Tween(600, 0, EasingType.EASE_IN_OUT), pulse.spec)
            assertEquals(-360f, spin.to.rotationZ)
            assertEquals(true, spin.autoPlay)
            assertEquals(AnimationSpecSchema.Tween(1000, 0, EasingType.LINEAR), spin.spec)
            assertEquals(listOf(0.2f, 0.4f, 0.6f, 0.8f), shake.keyframes?.map { it.fraction })
            assertEquals(listOf(-6f, 6f, -6f, 6f), shake.keyframes?.map { it.values.translationX })
            assertEquals(AnimationIterations.Finite(1), shake.iterations)
        }
    }

    @Test
    fun aPresetWithoutKeyframesLeavesThemNull() = testCase {
        val result = whenever { buildTile<AnimatedTransformTileSchema> { AnimatedTransform(preset = spin()) { } }.keyframes }

        then { assertNull(result) }
    }

    @Test
    fun visibilityDefaultsToShownWithNoTransitions() = testCase {
        val t = whenever { buildTile<AnimatedVisibilityTileSchema> { AnimatedVisibility(id = "v") { } } }

        then {
            assertEquals(true, t.visible)
            assertEquals(0, t.enter.size)
            assertEquals(0, t.exit.size)
        }
    }

    @Test
    fun visibilityParametersReachTheSchema() = testCase {
        val t = whenever {
            buildTile<AnimatedVisibilityTileSchema> {
                AnimatedVisibility(
                    visible = false,
                    enter = listOf(EnterTransitionSchema.ScaleIn(), EnterTransitionSchema.FadeIn()),
                    exit = listOf(ExitTransitionSchema.ShrinkOut()),
                ) { SimpleText(text = "x") }
            }
        }

        then {
            assertEquals(false, t.visible)
            assertEquals(2, t.enter.size)
            assertEquals(1, t.exit.size)
            assertEquals(1, t.tiles.size)
        }
    }

    @Test
    fun animateSizeReachesBothSchemasAndDefaultsToNull() = testCase {
        val spec = given { AnimationSpecSchema.Tween(durationMillis = 300, delayMillis = 0, easing = EasingType.LINEAR) }
        val v = given { buildTile<AnimatedVisibilityTileSchema> { AnimatedVisibility(animateSize = spec) { } } }
        val c = given { buildTile<AnimatedContentTileSchema> { AnimatedContent(currentKey = "a", animateSize = spec) { content("a") { } } } }

        val plain = whenever { buildTile<AnimatedVisibilityTileSchema> { AnimatedVisibility { } } }

        then {
            assertEquals(spec, v.animateSize)
            assertEquals(spec, c.animateSize)
            assertEquals(null, plain.animateSize)
        }
    }

    @Test
    fun contentEntriesKeepTheirDeclarationOrderAndKeys() = testCase {
        val t = whenever {
            buildTile<AnimatedContentTileSchema> {
                AnimatedContent(currentKey = "b", transition = fadeThrough()) {
                    content("a") { SimpleText(text = "A") }
                    content("b") { SimpleText(text = "B1"); SimpleText(text = "B2") }
                    content("a") { }
                }
            }
        }

        then {
            assertEquals("b", t.currentKey)
            assertEquals(listOf("a", "b", "a"), t.contents.map { it.key })
            assertEquals(listOf(1, 2, 0), t.contents.map { it.tiles.size })
        }
    }

    @Test
    fun contentWithoutEntriesHasNone() = testCase {
        val t = whenever { buildTile<AnimatedContentTileSchema> { AnimatedContent(currentKey = "x") { } } }

        then {
            assertEquals(0, t.contents.size)
            assertEquals(0, t.transition.enter.size)
        }
    }

    @Test
    fun fadeThroughSplitsTheDurationBetweenTheOutAndTheIn() = testCase {
        val transition = whenever { fadeThrough(400) }

        then {
            val out = transition.exit.single() as ExitTransitionSchema.FadeOut
            val enter = transition.enter.single() as EnterTransitionSchema.FadeIn
            assertEquals(AnimationSpecSchema.Tween(durationMillis = 100), out.animationSpec)
            assertEquals(AnimationSpecSchema.Tween(durationMillis = 300, delayMillis = 100), enter.animationSpec)
        }
    }

    @Test
    fun theIterationHelpersBuildTheSealedValues() = testCase {
        val results = whenever { listOf(finiteIterations(3), infiniteIterations()) }

        then { assertEquals(listOf(AnimationIterations.Finite(3), AnimationIterations.Infinite), results) }
    }

    @Test
    fun playDefaultsAndParameters() = testCase {
        val d = given { buildEvent<PlayAnimationEventSchema> { PlayAnimation(trigger = EventTriggers.onClick(), tileId = "t") } }

        val e = whenever {
            buildEvent<PlayAnimationEventSchema> {
                PlayAnimation(trigger = EventTriggers.onClick(), tileId = "t", fromStart = false, reverse = true, speed = 2f)
            }
        }

        then {
            assertEquals(Triple(true, false, 1f), Triple(d.fromStart, d.reverse, d.speed))
            assertEquals(Triple(false, true, 2f), Triple(e.fromStart, e.reverse, e.speed))
            assertEquals("t", d.tileId)
        }
    }

    @Test
    fun theOtherControlEventsCarryTheirParameters() = testCase {
        val pause = given { buildEvent<PauseAnimationEventSchema> { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "t") } }
        val resume = given { buildEvent<ResumeAnimationEventSchema> { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "t") } }
        val stopDefault = given { buildEvent<StopAnimationEventSchema> { StopAnimation(trigger = EventTriggers.onClick(), tileId = "t") } }
        val stopKeep = given { buildEvent<StopAnimationEventSchema> { StopAnimation(trigger = EventTriggers.onClick(), tileId = "t", reset = false) } }

        val seek = whenever { buildEvent<SeekAnimationEventSchema> { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "t", fraction = 0.25f) } }

        then {
            assertEquals("t", pause.tileId)
            assertEquals("t", resume.tileId)
            assertEquals(true, stopDefault.reset)
            assertEquals(false, stopKeep.reset)
            assertEquals(0.25f, seek.fraction)
        }
    }

    @Test
    fun childEventsAreChainedOnTheControlEvents() = testCase {
        val play = whenever {
            buildEvent<PlayAnimationEventSchema> {
                PlayAnimation(trigger = EventTriggers.onClick(), tileId = "t", events = {
                    PauseAnimation(trigger = EventTriggers.onSuccess(), tileId = "t")
                })
            }
        }

        then { assertEquals(1, play.events?.size) }
    }
}
