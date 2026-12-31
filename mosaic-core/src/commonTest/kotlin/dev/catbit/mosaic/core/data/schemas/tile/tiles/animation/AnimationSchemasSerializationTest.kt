package dev.catbit.mosaic.core.data.schemas.tile.tiles.animation

import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PauseAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PlayAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.ResumeAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.SeekAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.StopAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AnimationSchemasSerializationTest {

    private val json = MosaicSerializer().json
    private val tileSerializer = PolymorphicSerializer(TileSchema::class)
    private val eventSerializer = PolymorphicSerializer(EventSchema::class)

    private fun tileRoundTrip(tile: TileSchema) =
        json.decodeFromString(tileSerializer, json.encodeToString(tileSerializer, tile))

    private fun eventRoundTrip(event: EventSchema) =
        json.decodeFromString(eventSerializer, json.encodeToString(eventSerializer, event))

    private fun transform(
        from: AnimatedValuesSchema = AnimatedValuesSchema(),
        to: AnimatedValuesSchema = AnimatedValuesSchema(),
    ) = AnimatedTransformTileSchema(
        id = "t", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, from = from, to = to, tiles = persistentListOf()
    )

    @Test
    fun aTransformWithEveryFieldRoundTrips() = testCase {
        val tile = given {
            transform(
                from = AnimatedValuesSchema(alpha = 0f, rotationZ = 0f, scaleX = 1f, translationY = -8f),
                to = AnimatedValuesSchema(alpha = 1f, rotationZ = 360f, scaleX = 1.2f, translationY = 0f)
            ).copy(
                keyframes = persistentListOf(AnimationKeyframeSchema(0.5f, AnimatedValuesSchema(scaleX = 1.5f))),
                spec = AnimationSpecSchema.Spring(0.5f, 400f),
                iterations = AnimationIterations.Infinite,
                direction = AnimationDirection.Alternate,
                delayMillis = 120,
                autoPlay = true,
                transformOriginX = 0f,
                transformOriginY = 1f
            )
        }

        val result = whenever { tileRoundTrip(tile) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun aTransformKeepsItsDocumentedDefaultsWhenTheWireOmitsThem() = testCase {
        val wire = given {
            """{"type":"AnimatedTransform","id":"t","events":null,"style":${json.encodeToString(StyleSchema.serializer(), StyleSchema.default())},"searchableTerms":null,"visibility":"VISIBLE","tiles":[]}"""
        }

        val decoded = whenever { json.decodeFromString(tileSerializer, wire) as AnimatedTransformTileSchema }

        then {
            assertEquals(AnimationIterations.Finite(1), decoded.iterations)
            assertEquals(AnimationDirection.Normal, decoded.direction)
            assertEquals(false, decoded.autoPlay)
            assertEquals(0, decoded.delayMillis)
            assertEquals(0.5f, decoded.transformOriginX)
            assertEquals(AnimatedValuesSchema(), decoded.from)
        }
    }

    @Test
    fun aVisibilityTileWithTheNewTransitionVariantsRoundTrips() = testCase {
        val tile = given {
            AnimatedVisibilityTileSchema(
                id = "v", events = null, style = StyleSchema.default(), searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE, visible = false,
                enter = persistentListOf(EnterTransitionSchema.ScaleIn(initialScale = 0.5f), EnterTransitionSchema.ExpandIn()),
                exit = persistentListOf(ExitTransitionSchema.ScaleOut(targetScale = 0.2f), ExitTransitionSchema.ShrinkOut()),
                tiles = persistentListOf()
            )
        }

        val result = whenever { tileRoundTrip(tile) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun theAnimateSizeSpecRoundTripsOnBothTiles() = testCase {
        val spec = given { AnimationSpecSchema.Tween(durationMillis = 400, delayMillis = 0, easing = EasingType.LINEAR) }

        val visibility = given {
            AnimatedVisibilityTileSchema(
                id = "v", events = null, style = StyleSchema.default(), searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE, enter = persistentListOf(), exit = persistentListOf(),
                animateSize = spec, tiles = persistentListOf()
            )
        }

        val content = given {
            AnimatedContentTileSchema(
                id = "c", events = null, style = StyleSchema.default(), searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE, currentKey = "a", contents = persistentListOf(), animateSize = spec
            )
        }

        val results = whenever { listOf(tileRoundTrip(visibility), tileRoundTrip(content)) }

        then { assertEquals(listOf(visibility, content), results) }
    }

    @Test
    fun aMissingAnimateSizeDecodesAsNull() = testCase {
        val tile = given {
            AnimatedVisibilityTileSchema(
                id = "v", events = null, style = StyleSchema.default(), searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE, enter = persistentListOf(), exit = persistentListOf(),
                tiles = persistentListOf()
            )
        }

        val encoded = given { json.encodeToString(tileSerializer, tile) }

        val withoutField = given { encoded.replace(Regex(""","animateSize":[^,}]*"""), "") }

        val result = whenever { (json.decodeFromString(tileSerializer, withoutField) as AnimatedVisibilityTileSchema).animateSize }

        then { assertEquals(null, result) }
    }

    @Test
    fun aContentTileWithKeyedEntriesRoundTrips() = testCase {
        val tile = given {
            AnimatedContentTileSchema(
                id = "c", events = null, style = StyleSchema.default(), searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE, currentKey = "b",
                contents = persistentListOf(
                    AnimatedContentTileSchema.Entry("a", persistentListOf()),
                    AnimatedContentTileSchema.Entry("b", persistentListOf())
                ),
                transition = ContentTransitionSchema(
                    enter = persistentListOf(EnterTransitionSchema.FadeIn()),
                    exit = persistentListOf(ExitTransitionSchema.FadeOut())
                )
            )
        }

        val result = whenever { tileRoundTrip(tile) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun everyControlEventRoundTripsWithItsDefaults() = testCase {
        val trigger = given { EventTriggers.onClick() }
        val events = given {
            listOf(
                PlayAnimationEventSchema("p", trigger, null, "t"),
                PlayAnimationEventSchema("p", trigger, null, "t", fromStart = false, reverse = true, speed = 2f),
                PauseAnimationEventSchema("p", trigger, null, "t"),
                ResumeAnimationEventSchema("p", trigger, null, "t"),
                StopAnimationEventSchema("p", trigger, null, "t", reset = false),
                SeekAnimationEventSchema("p", trigger, null, "t", fraction = 0.25f)
            )
        }

        forEachCase(events) { event ->
            val decoded = whenever { eventRoundTrip(event) }

            then { assertEquals(event, decoded) }
        }
    }

    @Test
    fun theFourAnimationTriggersRoundTrip() = testCase {
        val triggers = given {
            listOf(
                EventTriggers.onAnimationStart(), EventTriggers.onAnimationEnd(),
                EventTriggers.onAnimationRepeat(), EventTriggers.onAnimationCancel()
            )
        }

        forEachCase(triggers) { trigger ->
            val event = given { PauseAnimationEventSchema("p", trigger, null, "t") }

            val result = whenever { eventRoundTrip(event) }

            then { assertEquals(event, result, "$trigger") }
        }

        then {
            assertTrue(json.encodeToString(eventSerializer, PauseAnimationEventSchema("p", EventTriggers.onAnimationRepeat(), null, "t")).contains("OnAnimationRepeat"))
        }
    }
}
