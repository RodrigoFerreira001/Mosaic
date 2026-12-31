package dev.catbit.mosaic.server.builder.tile.builders.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedVisibilityTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class AnimationTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun animatedVisibilityPutsEveryParameterInItsField() = testCase {
        val visibleValue = given { false }
        val enterValue = given { persistentListOf(EnterTransitionSchema.FadeIn(AnimationSpecSchema.Tween(durationMillis = 107))) }
        val exitValue = given { persistentListOf(ExitTransitionSchema.FadeOut(AnimationSpecSchema.Tween(durationMillis = 108))) }
        val animateSizeValue = given { AnimationSpecSchema.Tween(durationMillis = 109) }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
            single {
                    AnimatedVisibility(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        visible = visibleValue,
                        enter = enterValue,
                        exit = exitValue,
                        animateSize = animateSizeValue,
                        tiles = tiles
                    )
                }
        }

        then {
            assertEquals(AnimatedVisibilityTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    visible = visibleValue,
                    enter = enterValue,
                    exit = exitValue,
                    animateSize = animateSizeValue,
                    tiles = TileSchemaBuilderScope().apply(tiles).build()
                ), result)
        }
    }

    @Test
    fun animatedVisibilityWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { AnimatedVisibility(id = "t", tiles = tiles) } }

        then {
            assertEquals(AnimatedVisibilityTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    visible = true,
                    enter = persistentListOf(),
                    exit = persistentListOf(),
                    animateSize = null,
                    tiles = TileSchemaBuilderScope().apply(tiles).build()
                ), result)
        }
    }
}
