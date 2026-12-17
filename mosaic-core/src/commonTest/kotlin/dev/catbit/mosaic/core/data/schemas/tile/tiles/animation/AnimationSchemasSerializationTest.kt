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
    fun aTransformWithEveryFieldRoundTrips() {
        val tile = transform(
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

        assertEquals(tile, tileRoundTrip(tile))
    }

    @Test
    fun aTransformKeepsItsDocumentedDefaultsWhenTheWireOmitsThem() {
        val wire = """{"type":"AnimatedTransform","id":"t","events":null,"style":${json.encodeToString(StyleSchema.serializer(), StyleSchema.default())},"searchableTerms":null,"visibility":"VISIBLE","tiles":[]}"""

        val decoded = json.decodeFromString(tileSerializer, wire) as AnimatedTransformTileSchema

        assertEquals(AnimationIterations.Finite(1), decoded.iterations)
        assertEquals(AnimationDirection.Normal, decoded.direction)
        assertEquals(false, decoded.autoPlay)
        assertEquals(0, decoded.delayMillis)
        assertEquals(0.5f, decoded.transformOriginX)
        assertEquals(AnimatedValuesSchema(), decoded.from)
    }

    @Test
    fun aVisibilityTileWithTheNewTransitionVariantsRoundTrips() {
        val tile = AnimatedVisibilityTileSchema(
            id = "v", events = null, style = StyleSchema.default(), searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE, visible = false,
            enter = persistentListOf(EnterTransitionSchema.ScaleIn(initialScale = 0.5f), EnterTransitionSchema.ExpandIn()),
            exit = persistentListOf(ExitTransitionSchema.ScaleOut(targetScale = 0.2f), ExitTransitionSchema.ShrinkOut()),
            tiles = persistentListOf()
        )

        assertEquals(tile, tileRoundTrip(tile))
    }

    @Test
    fun theAnimateSizeSpecRoundTripsOnBothTiles() {
        val spec = AnimationSpecSchema.Tween(durationMillis = 400, delayMillis = 0, easing = EasingType.LINEAR)
        val visibility = AnimatedVisibilityTileSchema(
            id = "v", events = null, style = StyleSchema.default(), searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE, enter = persistentListOf(), exit = persistentListOf(),
            animateSize = spec, tiles = persistentListOf()
        )
        val content = AnimatedContentTileSchema(
            id = "c", events = null, style = StyleSchema.default(), searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE, currentKey = "a", contents = persistentListOf(), animateSize = spec
        )

        assertEquals(visibility, tileRoundTrip(visibility))
        assertEquals(content, tileRoundTrip(content))
    }

    @Test
    fun aMissingAnimateSizeDecodesAsNull() {
        val tile = AnimatedVisibilityTileSchema(
            id = "v", events = null, style = StyleSchema.default(), searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE, enter = persistentListOf(), exit = persistentListOf(),
            tiles = persistentListOf()
        )
        val encoded = json.encodeToString(tileSerializer, tile)
        val withoutField = encoded.replace(Regex(""","animateSize":[^,}]*"""), "")

        assertEquals(null, (json.decodeFromString(tileSerializer, withoutField) as AnimatedVisibilityTileSchema).animateSize)
    }

    @Test
    fun aContentTileWithKeyedEntriesRoundTrips() {
        val tile = AnimatedContentTileSchema(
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

        assertEquals(tile, tileRoundTrip(tile))
    }

    @Test
    fun everyControlEventRoundTripsWithItsDefaults() {
        val trigger = EventTriggers.onClick()
        val events = listOf(
            PlayAnimationEventSchema("p", trigger, null, "t"),
            PlayAnimationEventSchema("p", trigger, null, "t", fromStart = false, reverse = true, speed = 2f),
            PauseAnimationEventSchema("p", trigger, null, "t"),
            ResumeAnimationEventSchema("p", trigger, null, "t"),
            StopAnimationEventSchema("p", trigger, null, "t", reset = false),
            SeekAnimationEventSchema("p", trigger, null, "t", fraction = 0.25f)
        )

        events.forEach { assertEquals(it, eventRoundTrip(it)) }
        assertEquals(true, (PlayAnimationEventSchema("p", trigger, null, "t")).fromStart)
        assertEquals(1f, (PlayAnimationEventSchema("p", trigger, null, "t")).speed)
        assertEquals(true, (StopAnimationEventSchema("p", trigger, null, "t")).reset)
    }

    @Test
    fun theFourAnimationTriggersRoundTrip() {
        val triggers = listOf(
            EventTriggers.onAnimationStart(), EventTriggers.onAnimationEnd(),
            EventTriggers.onAnimationRepeat(), EventTriggers.onAnimationCancel()
        )

        triggers.forEach { trigger ->
            val event = PauseAnimationEventSchema("p", trigger, null, "t")
            assertEquals(event, eventRoundTrip(event))
        }
        assertTrue(json.encodeToString(eventSerializer, PauseAnimationEventSchema("p", EventTriggers.onAnimationRepeat(), null, "t")).contains("OnAnimationRepeat"))
    }
}
