package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NestedNavigationGraphTileSchema
import dev.catbit.mosaic.server.builder.animation.fadeTransition
import dev.catbit.mosaic.server.builder.animation.slideHorizontalReverseTransition
import dev.catbit.mosaic.server.builder.animation.slideHorizontalTransition
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

class NestedNavigationGraphParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private val entries: NestedNavigationGraphEntryBuilderScope.() -> Unit = {
        entry(screenId = "feed")
        entry(screenId = "profile")
    }

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun aNestedGraphPutsEveryParameterInItsField() = testCase {
        val push = given { slideHorizontalTransition(AnimationSpecSchema.Tween(durationMillis = 101)) }
        val pop = given { slideHorizontalReverseTransition(AnimationSpecSchema.Tween(durationMillis = 102)) }

        val predictive = given { fadeTransition(AnimationSpecSchema.Tween(durationMillis = 103)) }

        val built = whenever {
            single {
                NestedNavigationGraph(
                    id = "t", events = events, style = style, visibility = gone(), searchableTerms = terms,
                    navigatorId = "tabs", startEntryId = "profile", defaultTransition = push,
                    defaultPopTransition = pop, defaultPredictivePopTransition = predictive, entries = entries
                )
            }
        }

        then {
            assertEquals(
                NestedNavigationGraphTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    navigatorId = "tabs",
                    entries = NestedNavigationGraphEntryBuilderScope().apply(entries).build(),
                    startEntryId = "profile",
                    defaultTransition = push,
                    defaultPopTransition = pop,
                    defaultPredictivePopTransition = predictive
                ),
                built
            )
        }
    }

    @Test
    fun aNestedGraphWithOnlyTheRequiredParametersHasNoDefaultTransitions() = testCase {
        val result = whenever { single { NestedNavigationGraph(id = "t", navigatorId = "tabs", startEntryId = "feed", entries = entries) } }

        then {
            assertEquals(NestedNavigationGraphTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    navigatorId = "tabs",
                    entries = NestedNavigationGraphEntryBuilderScope().apply(entries).build(),
                    startEntryId = "feed",
                    defaultTransition = null,
                    defaultPopTransition = null,
                    defaultPredictivePopTransition = null
                ), result)
        }
    }
}
